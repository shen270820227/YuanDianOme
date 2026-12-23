#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""冰箱开关门视频：第一轮 MiniMax-M4 结构化测试。

用法:
    python3 analyze_fridge_video.py /path/to/video.mp4
    python3 analyze_fridge_video.py /path/to/video.mp4 --fps 3 --effort low

配置:
    - MINIMAX_API_KEY:  MiniMax M Plan 的「订阅 Key」（不是按量付费 API Key）
    - MINIMAX_BASE_URL: 默认 https://api.minimax.cn/v1（中国站；国际站用 https://api.minimax.io/v1）
    - 也可以把这些写进同目录的 .env 文件（模板见 .env.example）

说明:
    - ≤50MB 的视频直接 base64 内联发送；
    - 更大的视频用 Files API（purpose=video_understanding）上传，再用 mm_file://file_id 引用；
    - 官方 Chat Completions 文档目前没有列 response_format/json_schema，所以这里在提示词里
      要求模型只输出 JSON，再在本地做容错解析。
"""
from __future__ import annotations

import argparse
import base64
import json
import mimetypes
import os
import re
import sys
import time
from pathlib import Path

import requests

HERE = Path(__file__).resolve().parent
DEFAULT_BASE_URL = "https://api.minimax.cn/v1"
SIZE_LIMIT_INLINE = 50 * 1024 * 1024  # URL / base64 输入的视频上限：50 MB

PROMPT = """你是一名严谨的监控视频标注员。这段视频记录了人打开冰箱、向冰箱放入或从冰箱取出食物、再关上冰箱的过程。

任务：判断这段视频里有哪些食物被放入冰箱（put_in）、哪些食物被拿出冰箱（take_out）。只根据画面中可见的证据判断，例如手拿着某物越过冰箱门框/门口的那一刻。不要根据常识猜测冰箱里“应该”有什么。

只输出一个合法的 JSON 对象，不要用 Markdown 代码块，不要输出任何额外文字。格式如下：
{
  "put_in": ["食物名"],
  "take_out": ["食物名"],
  "events": [
    {"time": "mm:ss-mm:ss", "action": "put_in", "item": "食物名", "evidence": "画面里的证据"}
  ],
  "confidence": "high|medium|low",
  "notes": ""
}

规则：
- item 用简短的中文食物名；认不出的写“外观描述（不确定）”。
- 每次放入或拿出各占一条 event，按时间先后排列；没有就让 events 为空数组。
- 同一物品既放入又拿出时，put_in 和 take_out 两边都列出。
- 如果全程没有任何物品进出冰箱，put_in 和 take_out 都为空数组，并在 notes 里说明。
- 只写视频中实际看到的，不要补充没有出现过的物品。
"""


def load_dotenv(path: Path) -> None:
    """最小 .env 读取器：KEY=VALUE，一行一条。环境变量已存在时不覆盖。"""
    if not path.exists():
        return
    for raw in path.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        key = key.strip()
        value = value.strip().strip('"').strip("'")
        if key and key not in os.environ:
            os.environ[key] = value


def read_key() -> str:
    key = os.environ.get("MINIMAX_API_KEY", "").strip()
    if not key:
        sys.exit(
            "没有找到 MINIMAX_API_KEY。\n"
            "请把 MiniMax M Plan 的「订阅 Key」写进本目录的 .env（见 .env.example），\n"
            "或先在终端 export MINIMAX_API_KEY=... 再运行。"
        )
    return key


def base_url() -> str:
    return os.environ.get("MINIMAX_BASE_URL", DEFAULT_BASE_URL).rstrip("/")


def auth_headers(key: str) -> dict:
    return {"Authorization": f"Bearer {key}"}


def upload_video(video: Path, key: str) -> str:
    """通过 Files API 上传视频，返回 mm_file://file_id。"""
    url = f"{base_url()}/files/upload"
    print(f"[upload] {video.name}  {video.stat().st_size / 1024 / 1024:.1f} MB → {url}")
    with video.open("rb") as fh:
        resp = requests.post(
            url,
            headers=auth_headers(key),
            data={"purpose": "video_understanding"},
            files={"file": (video.name, fh, mimetypes.guess_type(video.name)[0] or "video/mp4")},
            timeout=600,
        )
    if resp.status_code != 200:
        sys.exit(f"上传失败 HTTP {resp.status_code}: {resp.text[:1000]}")
    data = resp.json()
    status = (data.get("base_resp") or {}).get("status_code")
    if status not in (0, None):
        sys.exit(f"上传失败: {json.dumps(data.get('base_resp'), ensure_ascii=False)}")
    file_id = (data.get("file") or {}).get("file_id")
    if not file_id:
        sys.exit(f"上传响应里没有 file_id: {json.dumps(data, ensure_ascii=False)[:1000]}")
    print(f"[upload] file_id={file_id}（video_understanding 文件保留 7 天）")
    return f"mm_file://{file_id}"


def video_url_for(video: Path, key: str, force_upload: bool) -> str:
    """小视频用 base64 data URI；大视频走 Files API。"""
    if not force_upload and video.stat().st_size <= SIZE_LIMIT_INLINE:
        mime = mimetypes.guess_type(video.name)[0] or "video/mp4"
        b64 = base64.b64encode(video.read_bytes()).decode("ascii")
        print(f"[input] base64 内联 {video.stat().st_size / 1024 / 1024:.1f} MB")
        return f"data:{mime};base64,{b64}"
    return upload_video(video, key)


def find_json(text: str):
    """从模型输出里找出 JSON 对象（容忍 Markdown 代码块和前后多余文字）。"""
    text = (text or "").strip()
    if not text:
        raise ValueError("模型 content 为空")

    # 1) 去掉 ```json ... ``` 围栏后尝试整体解析
    fence = re.search(r"```(?:json)?\s*(.*?)```", text, flags=re.S | re.I)
    if fence:
        try:
            return json.loads(fence.group(1).strip())
        except json.JSONDecodeError:
            pass

    # 2) 直接整体解析
    try:
        return json.loads(text)
    except json.JSONDecodeError:
        pass

    # 3) 扫描第一个 {...}（处理字符串里的花括号）
    start = text.find("{")
    while start != -1:
        depth = 0
        in_str = False
        esc = False
        for i in range(start, len(text)):
            c = text[i]
            if in_str:
                if esc:
                    esc = False
                elif c == "\\":
                    esc = True
                elif c == '"':
                    in_str = False
            else:
                if c == '"':
                    in_str = True
                elif c == "{":
                    depth += 1
                elif c == "}":
                    depth -= 1
                    if depth == 0:
                        try:
                            return json.loads(text[start : i + 1])
                        except json.JSONDecodeError:
                            break
        start = text.find("{", start + 1)
    raise ValueError("无法从模型输出里解析出 JSON")


def call_model(video: Path, args, key: str) -> dict:
    url = video_url_for(video, key, args.upload)
    payload = {
        "model": args.model,
        "reasoning_effort": args.effort,
        "max_completion_tokens": args.max_completion_tokens,
        "messages": [
            {
                "role": "user",
                "content": [
                    {"type": "text", "text": PROMPT},
                    # 注意：fps 放在 video_url 对象里面（官方字段说明/社区实现均如此）
                    {"type": "video_url", "video_url": {"url": url, "detail": args.detail, "fps": args.fps}},
                ],
            }
        ],
    }
    endpoint = f"{base_url()}/chat/completions"
    print(f"[call] {args.model}  fps={args.fps}  detail={args.detail}  effort={args.effort}")
    print(f"[call] {endpoint}")
    t0 = time.time()
    resp = requests.post(endpoint, headers={**auth_headers(key), "Content-Type": "application/json"},
                         data=json.dumps(payload, ensure_ascii=False).encode("utf-8"), timeout=1800)
    elapsed = time.time() - t0
    try:
        data = resp.json()
    except ValueError:
        sys.exit(f"API 返回了非 JSON (HTTP {resp.status_code}): {resp.text[:2000]}")
    if resp.status_code != 200:
        sys.exit(f"API HTTP {resp.status_code}: {json.dumps(data, ensure_ascii=False)[:2000]}")
    status = (data.get("base_resp") or {}).get("status_code")
    if status not in (0, None):
        sys.exit(f"API 业务错误: {json.dumps(data.get('base_resp'), ensure_ascii=False)}")

    data["_meta_debug"] = {"elapsed_s": round(elapsed, 1)}
    return data


def main() -> None:
    p = argparse.ArgumentParser(description="用 MiniMax-M4 分析一段冰箱开关门视频（第一轮验证）")
    p.add_argument("video", type=Path, help="视频文件路径（MP4/MOV/AVI/MKV）")
    p.add_argument("--fps", type=float, default=2.0, help="抽帧率 0.2–5，默认 2（先默认，漏判再提高）")
    p.add_argument("--detail", choices=["low", "default", "high"], default="default")
    p.add_argument("--effort", choices=["low", "medium", "high", "xhigh", "max"], default="low",
                   help="模型思考深度，默认 low（先省额度；效果不好再提高）")
    p.add_argument("--model", default=os.environ.get("MINIMAX_MODEL", "MiniMax-M4"))
    p.add_argument("--max-completion-tokens", type=int, default=8192)
    p.add_argument("--upload", action="store_true", help="强制走 Files API 上传（>50MB 时自动走）")
    args = p.parse_args()

    load_dotenv(HERE / ".env")
    key = read_key()

    video = args.video.expanduser().resolve()
    if not video.is_file():
        sys.exit(f"找不到视频: {video}")
    if video.suffix.lower() not in {".mp4", ".mov", ".avi", ".mkv"}:
        sys.exit(f"不支持的视频格式: {video.suffix}（支持 mp4/mov/avi/mkv）")

    data = call_model(video, args, key)

    stamp = time.strftime("%Y%m%d-%H%M%S")
    out_dir = HERE / "results"
    out_dir.mkdir(exist_ok=True)
    raw_path = out_dir / f"{stamp}_{video.stem}_raw.json"
    raw_path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")

    try:
        choice = data["choices"][0]
        msg = choice["message"]
        content = msg.get("content") or ""
    except (KeyError, IndexError, TypeError):
        sys.exit(f"无法解析响应结构，原始响应已保存: {raw_path}")

    print(f"[usage] {json.dumps(data.get('usage'), ensure_ascii=False)}")
    print(f"[finish] {choice.get('finish_reason')}")
    print(f"[raw] {raw_path}")

    if not content:
        print("模型没有返回 content（可能思考 token 用尽）。可提高 --max-completion-tokens 后重试。")
        print("reasoning:", (msg.get("reasoning_content") or "")[:1000])
        return

    try:
        result = find_json(content)
    except ValueError as e:
        print(f"JSON 解析失败: {e}")
        print("模型原文：\n", content[:3000])
        return

    parsed_path = out_dir / f"{stamp}_{video.stem}_result.json"
    parsed_path.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    print("\n===== 解析结果 =====")
    print(json.dumps(result, ensure_ascii=False, indent=2))
    print(f"\n[result] {parsed_path}")
    print("\n人工核对：你自己知道这段视频里放了/拿了什么，把真实答案和上面结果对一下。")


if __name__ == "__main__":
    main()
