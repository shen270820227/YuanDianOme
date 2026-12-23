# 冰箱食物进出识别 · 模型评测

> 测试日期：2026-12-23 ~ 2026-12-24  
> 3 个模型、9 组配置、同一条 36 秒的冰箱开关门视频  
> **原始视频、转码视频、抽帧中间文件均未提交**；本目录只放报告、API 原始响应、脚本和 4 张精选抽帧证据图。

## 结论：MVP 优先用 MiniMax-M4，`reasoning_effort=low`

| 用途 | 配置 | 结果 | 耗时 | 按量费用 |
|---|---|---|---:|---:|
| **主力推荐** | **MiniMax-M4 · low** | ✅ 5 条 event、3 根香肠、`take_out: []` | 33.3s | ¥0.0904 |
| 低价备选 | qwen3.8-omni-flash · 开思考 | ✅ 5 条 event、3 根香肠 | 93.8s | ¥0.0333 |
| 不建议 | qwen3-vl-plus（思考开/关） | ❌ 说成 2 根 / 不报数量 | 14–31s | ¥0.025–0.040 |
| 不建议 | qwen3.8-omni-flash · 关思考 | ❌ 只说「多根」、不报数量 | 10.2s | ¥0.0179 |
| 不建议 | MiniMax-M4 · max | ⚠️ 多一条有争议的黄色瓶 `take_out` | 197.0s | ¥0.3618 |

- **为什么用 M4 low**：做食物管理，数量必须对。便宜模型最常错的就是数量（3 根说成 2 根，或只说「多根」）；M4 的 low / medium / high / xhigh 都答对了核心内容。
- **绝对成本很小**：按 36 秒视频、每天 2–3 次，M4 low 约 ¥8/月；纠结一次 ¥0.06 的差价不如选对结果。
- **不是思考越高越准**：M4 low → max 费用 ×4.0、耗时 ×5.9，但结果没有更好，max 反而多了一条有争议的 take_out。**M4 不能关闭思考**，最低档是 low。
- **低价模型过度自信**：两个 Qwen 在数错的情况下都给了 `confidence: high`，不能拿模型的 confidence 做自动兜底。
- Qwen 开/关思考的差别：`qwen3-vl-plus` 费用 +60% 但没改善；`qwen3.8-omni-flash` 费用 +86% 后从 3 条 event/不报数量 → 5 条 event/3 根正确。

## 报告

- **[全量对比报告（9 组总表）](冰箱食物进出视频_三模型对比报告.md)** ← 先看这个
- [MiniMax-M4 思考档位全测记录](MiniMax-M4思考档位测试_2026-12-24.md)
- [Qwen 初始实验记录（思考关）](Qwen视频分析_实验测试报告_2026-12-23.md)
- [Qwen 思考模式追加测试](Qwen思考模式追加测试_2026-12-24.md)
- [第一轮 MiniMax-M4 测试结果](冰箱食物进出视频_首次测试结果.md)

## 测试口径

- 视频：同一条 36.07 秒、1080×1920、30fps、H.264 SDR 的工作副本（16.4MB），同一提示词、`fps=2`，每个配置调用 1 次。
- 提示词在 `analyze_fridge_video.py` 的 `PROMPT` 变量里，`analyze_qwen_video.py` 直接 import 同一个 `PROMPT`。
- 人工抽帧参考真值：黄色瓶 1、浅紫色瓶 1、橙色/红橙色包装香肠 3 根，全部是 put_in，`take_out` 为 0。
- **一个待确认的口径**：M4 max 把 12–14 秒“手举黄瓶靠近搁架又拉回”拆成了 `put_in → take_out → put_in`。抽帧看瓶子全程在手、没松手，按“最终置留”语义算误报；按提示词里「越过门口那一刻」的字面定义则可能算对。详见全量对比报告第 6.4 节与 `preflight/yellow_fine_sheet.jpg`。
- **样本限制**：只有 1 条 36 秒、「只放不拿」的视频；未覆盖「拿」「又放又拿」「空手开关」「遮挡」等，不能当作准确率结论。

## 复现

```bash
cd docs/fridge-food-recognition
cp .env.example .env        # 填 MINIMAX_API_KEY / DASHSCOPE_API_KEY；.env 不要提交
chmod 600 .env
python3 -m pip install -U "dashscope>=2.0.1"

# MiniMax-M4
python3 analyze_fridge_video.py /path/to/video.mp4 --fps 2 --detail default --effort low

# Qwen（DashScope SDK，本地 file:// 路径）
python3 analyze_qwen_video.py /path/to/video.mp4 --model qwen3-vl-plus --fps 2
python3 analyze_qwen_video.py /path/to/video.mp4 --model qwen3.8-omni-flash --fps 2 --thinking
```

本目录没有视频文件。要得到同口径结果，请用自己录制的冰箱开关门视频；报告里的 `work/IMG_1967_normalized.mp4` 只是当时本地的工作副本路径。

## 目录

| 文件/目录 | 说明 |
|---|---|
| `results/*_raw.json` | DashScope / MiniMax HTTP API 的原始响应（含 usage、reasoning content） |
| `results/*_result.json` | 从模型输出解析出来的结构化 JSON |
| `results/20261223-231601_report.md` | 第一轮 M4 运行记录 |
| `preflight/*.jpg` | 4 张精选抽帧证据图（对应报告里的引用） |
| `analyze_fridge_video.py` | MiniMax-M4 调用脚本（含提示词 `PROMPT`） |
| `analyze_qwen_video.py` | 阿里云百炼 Qwen 调用脚本（DashScope SDK） |
| `.env.example` | 环境变量模板（无真实密钥） |
