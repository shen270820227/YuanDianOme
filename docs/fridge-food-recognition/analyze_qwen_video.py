#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""冰箱开关门视频：阿里云百炼 Qwen 视频对比测试。

为什么用 DashScope SDK：它支持直接传本地文件路径（file://...），
视频 ≤100MB；OpenAI 兼容方式要公网 URL，或 base64（编码后 <10MB，我们这个 16.4MB 不行）。

准备:
    python3 -m pip install -U "dashscope>=2.0.1"
    在 .env 里填 DASHSCOPE_API_KEY（华北2（北京）地域的百炼 API Key）

用法:
    python3 analyze_qwen_video.py work/IMG_1967_normalized.mp4
    python3 analyze_qwen_video.py work/IMG_1967_normalized.mp4 --model qwen3.8-omni-flash
"""
from __future__ import annotations

import argparse
import json
import os
import time
from pathlib import Path

from analyze_fridge_video import PROMPT, find_json, load_dotenv

HERE = Path(__file__).resolve().parent


def main() -> None:
    p = argparse.ArgumentParser(description="用阿里云百炼 Qwen 分析冰箱视频（与 MiniMax-M4 做对照）")
    p.add_argument("video", type=Path)
    p.add_argument("--model", default=os.environ.get("QWEN_MODEL", "qwen3-vl-plus"),
                   help="qwen3-vl-plus（视觉专用）或 qwen3.8-omni-flash（更便宜）")
    p.add_argument("--fps", type=float, default=2.0, help="抽帧率 [0.1, 10]，默认 2")
    p.add_argument("--max-tokens", type=int, default=4096)
    p.add_argument("--thinking", action="store_true", help="开启思考模式（Qwen3-VL-Plus 默认关）")
    args = p.parse_args()

    load_dotenv(HERE / ".env")
    api_key = os.environ.get("DASHSCOPE_API_KEY", "").strip()
    if not api_key:
        raise SystemExit("没有 DASHSCOPE_API_KEY。请在 .env 里填阿里云百炼的 API Key（华北2 北京地域）。")

    try:
        import dashscope
    except ImportError:
        raise SystemExit('没有安装 SDK。请先运行: python3 -m pip install -U "dashscope>=2.0.1"')

    video = args.video.expanduser().resolve()
    if not video.is_file():
        raise SystemExit(f"找不到视频: {video}")

    kwargs = {"api_key": api_key}
    if os.environ.get("DASHSCOPE_WORKSPACE"):
        kwargs["workspace"] = os.environ["DASHSCOPE_WORKSPACE"]
    if os.environ.get("DASHSCOPE_REGION"):
        kwargs["region"] = os.environ["DASHSCOPE_REGION"]
    client = dashscope.Client(**kwargs)

    messages = [{
        "role": "user",
        "content": [
            # DashScope SDK 的本地视频写法：{"video": "file:///绝对路径", "fps": 2}
            {"video": video.as_uri(), "fps": args.fps},
            {"text": PROMPT},
        ],
    }]

    print(f"[call] {args.model}  fps={args.fps}  file={video}")
    t0 = time.time()
    try:
        resp = client.multimodal.chat.create(
            model=args.model, messages=messages,
            max_tokens=args.max_tokens, enable_thinking=args.thinking,
        )
    except Exception as e:
        raise SystemExit(f"调用失败: {type(e).__name__}: {e}")
    elapsed = time.time() - t0

    data = resp.model_dump()
    stamp = time.strftime("%Y%m%d-%H%M%S")
    out_dir = HERE / "results"
    out_dir.mkdir(exist_ok=True)
    raw_path = out_dir / f"{stamp}_{video.stem}_{args.model.replace('.', '_')}_raw.json"
    raw_path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"[usage] {json.dumps(data.get('usage'), ensure_ascii=False)}  elapsed={elapsed:.1f}s")

    content = resp.output_text or ""
    if not content:
        print("没有 output_text。完整响应：", raw_path)
        return
    try:
        result = find_json(content)
    except ValueError as e:
        print("JSON 解析失败：", e)
        print(content[:3000])
        return

    result_path = out_dir / f"{stamp}_{video.stem}_{args.model.replace('.', '_')}_result.json"
    result_path.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(result, ensure_ascii=False, indent=2))
    print(f"[result] {result_path}")


if __name__ == "__main__":
    main()
