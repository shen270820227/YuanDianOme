# 元点 Ome 服务端

元点 Ome / 小鲜管家后台服务。底座是 **芋道 yudao-boot-mini**（Spring Boot 3.5 + JDK 17/21），业务按《智能冰箱摄像头云服务端架构方案 v1.1》做成**模块化单体**。

## 架构对齐

云端按五层能力落地，四条通道分离：

| 通道 | 协议 | 当前框架落点 |
| --- | --- | --- |
| 控制面 | MQTT/TLS | 主题常量 + `OmeMqttGateway` 预留；MVP 用 `/app-api/ome/device/events` 接入归一化事件 |
| 数据面 | HTTPS 预签名直传 OSS | `POST /app-api/ome/media/upload-intent`，媒体不走业务处理链路 |
| 语音面 | WebSocket 流式 | 路径预留 `/ome/voice/ws`；文本入口为 `POST /app-api/ome/voice/text` |
| 应用面 | HTTPS REST | 家庭、影子、会话、信念库存、澄清、决策、清单、守护、订阅 |

核心领域对象：`FridgeSession`、`Observation`、`InventoryBelief`、`Clarification`、`MediaAsset`、`VoiceInteraction`、`DomainEvent`。

库存不是绝对账本，而是带置信度的信念状态：高置信度静默入库，中置信度开口确认，低置信度开放追问。接口会明确返回未覆盖区域，不承诺全箱盘点。冷冻区不采集。

事件总线 MVP 使用 Redis Stream + `ome_domain_event` 幂等表，后续可替换 Kafka / RocketMQ。

## 工程结构

```
yuandianome-backend
├── yudao-dependencies        Maven 依赖版本
├── yudao-framework           Web / Security / MyBatis / Redis / 租户等 starter
├── yudao-module-system       管理后台用户、角色、菜单、租户、字典
├── yudao-module-infra        文件、任务、代码生成、API 日志
├── yudao-module-member       C 端会员：手机号登录、微信小程序登录、地址
├── yudao-module-ome          小鲜管家业务模块化单体
├── yudao-server              启动入口
└── sql/mysql                 初始化脚本
```

`yudao-module-ome` 内部按架构分包：

- 用户 / 家庭、设备管理与影子
- 感知入口：会话、媒体上传意图
- 识别管道、状态估计、澄清与反馈
- 决策 / 菜谱、语音对话、执行与交易
- 安全守护、亲情守护、报表、订阅权益、领域事件

接口前缀：

- 管理后台：`/admin-api/**`
- 小程序 / App / 设备：`/app-api/**`

## 本地启动

环境要求：

- JDK 17 或 21
- Maven 3.8+
- MySQL 8
- Redis 6+

1. 创建空数据库 `ruoyi-vue-pro`。已有库不会自动清空演示数据，需要重建后再依次执行：

```text
sql/mysql/ruoyi-vue-pro.sql
sql/mysql/quartz.sql
sql/mysql/member.sql
sql/mysql/ome.sql
sql/mysql/ome-admin.sql
```

初始化脚本只包含表结构、菜单和运行必需配置，不含本地测试数据。

前后端联调需要后端提供打桩数据。打桩 SQL 只放在 `sql/local/`，该目录除 `.gitkeep` 外不会进入代码库。导入：

```text
sql/local/ome-local-test.sql
```

或执行 `powershell -File script/local/load-local-test.ps1`。

本地打桩约定：主键使用 `900000` 及以上号段，业务编号使用 `LOCAL-` 前缀，会员手机号使用 `19900001xxx`，写入标记为 `local-test`。脚本可重复执行。主联调账号 `19900001001 / admin123`，主家庭 `900201`，主设备 `900401`。运营台继续使用 `admin / admin123`。账号、编号和接口对照见本机文件 `sql/local/README.md`。

2. 按本机情况修改 `yudao-server/src/main/resources/application-local.yaml` 中的 MySQL、Redis 账号。默认：

- MySQL：`root / 123456`，库名 `ruoyi-vue-pro`
- Redis：`127.0.0.1:6379`，无密码

上线前还需要配置真实环境变量：

- `OME_DEVICE_INGEST_SECRET`：设备接入密钥
- `WX_MINIAPP_APPID` / `WX_MINIAPP_SECRET`：微信小程序
- `WX_MP_APP_ID` / `WX_MP_SECRET`：微信公众号
- 管理后台「文件配置」中的对象存储，媒体上传依赖预签名地址
- 短信渠道和模板：初始化库不再预置调试通道，短信登录需先配置真实短信
- 识别服务接入前，关门后的会话会标记为失败，不会写入占位观测

3. 编译并启动：

```bash
mvn clean install "-Dmaven.test.skip=true"
```

运行 `cn.iocoder.yudao.server.YudaoServerApplication`。启动成功后访问：

- 健康检查：http://127.0.0.1:48080/app-api/ome/health
- 接口文档：http://127.0.0.1:48080/swagger-ui
- 运营后台：http://127.0.0.1:48080/ome-admin/index.html
- 管理后台默认账号：`admin / admin123`（上线前必须修改）

请求头需要带租户：`tenant-id: 1`。登录后还需带 `Authorization: Bearer <token>`。

## 核心接口

小程序登录走会员模块：

- `POST /app-api/member/auth/login` 手机号 + 密码
- `POST /app-api/member/auth/sms-login` 短信登录
- `POST /app-api/member/auth/weixin-mini-app-login` 微信小程序登录

家庭与设备：

- `GET /app-api/ome/families/{id}/overview`
- `GET /app-api/ome/devices/{id}/shadow`
- `POST /app-api/ome/devices/{id}/install-check`
- `POST /app-api/ome/devices/{id}/commands`

感知与状态：

- `POST /app-api/ome/device/events` 设备事件，Header `X-Ome-Device-Secret`
- `POST /app-api/ome/media/upload-intent`
- `POST /app-api/ome/media/callback`
- `GET /app-api/ome/sessions/{id}`
- `GET /app-api/ome/inventory?filter=expiring|pending`
- `POST /app-api/ome/inventory/items`
- `POST /app-api/ome/clarifications/{id}/answer`

决策与执行：

- `GET /app-api/ome/recipes/daily-suggestions`
- `POST /app-api/ome/recipes/check-dish`
- `GET|POST /app-api/ome/shopping-list`
- `POST /app-api/ome/voice/text`

运营后台：

- 页面：工作台、设备中心 / 影子 / 告警 / OTA、用户家庭、开门会话、识别事件、待确认、家庭食材、语音、纠错回流、云配额、管道健康、订阅、补货订单、售后工单、隐私审计、运营账号、操作日志、系统设置
- `GET /admin-api/ome/admin/snapshot` 运营台全量数据
- `GET /admin-api/ome/admin/dashboard` 工作台指标
- 处理动作：关闭告警、催办待确认、审核纠错、续费提醒、到货核销、推送固件、完成工单、补偿会话、重试管道、安装自检、更新设置

场景与商业化：

- `GET /app-api/ome/care/summary`
- `GET /app-api/ome/alerts`
- `GET /app-api/ome/reports/weekly`
- `GET /app-api/ome/subscription`

## 后续可按需迁移的芋道模块

完整版仓库：[YunaiV/ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro) 的 `master-jdk17` 分支。

- 支付：`yudao-module-pay`
- 物联网：`yudao-module-iot`
- 微信公众号：`yudao-module-mp`

迁移方法见 [芋道迁移文档](https://doc.iocoder.cn/migrate-module/)。

## 开源协议

底座代码来自芋道 / ruoyi-vue-pro，遵循 MIT License。详见 [LICENSE](LICENSE)。
