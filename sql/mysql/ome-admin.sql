-- 元点 Ome 运营后台：补齐字段、运营表和菜单
-- 在 ruoyi-vue-pro.sql / quartz.sql / member.sql / ome.sql 之后执行

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ========== 扩展现有表 ==========
ALTER TABLE `ome_home`
  ADD COLUMN `city` varchar(32) NULL DEFAULT NULL COMMENT '城市' AFTER `owner_user_id`,
  ADD COLUMN `care_enabled` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否开启亲情守护' AFTER `city`;

ALTER TABLE `ome_device_shadow`
  ADD COLUMN `tof_cm` int NULL DEFAULT NULL COMMENT 'TOF 读数厘米' AFTER `version`,
  ADD COLUMN `storage_pct` int NULL DEFAULT NULL COMMENT '存储余量百分比' AFTER `tof_cm`,
  ADD COLUMN `wifi_rssi` int NULL DEFAULT NULL COMMENT 'WiFi RSSI dBm' AFTER `storage_pct`,
  ADD COLUMN `lens_status` varchar(16) NULL DEFAULT NULL COMMENT '镜头洁净度：clean / slightly_dirty / dirty / unknown' AFTER `wifi_rssi`,
  ADD COLUMN `camera_status` varchar(16) NULL DEFAULT NULL COMMENT '摄像头状态：normal / dirty / abnormal / unknown' AFTER `lens_status`,
  ADD COLUMN `mic_status` varchar(16) NULL DEFAULT NULL COMMENT '麦克风状态：normal / abnormal / unknown' AFTER `camera_status`,
  ADD COLUMN `speaker_status` varchar(16) NULL DEFAULT NULL COMMENT '扬声器状态：normal / abnormal / unknown' AFTER `mic_status`;

ALTER TABLE `ome_install_check`
  ADD COLUMN `note` varchar(255) NULL DEFAULT NULL COMMENT '自检说明' AFTER `result`;

ALTER TABLE `ome_fridge_session`
  ADD COLUMN `media_status` varchar(16) NULL DEFAULT NULL COMMENT '媒体状态：none / uploading / uploaded / deleted' AFTER `device_closed_at`,
  ADD COLUMN `model_version` varchar(64) NULL DEFAULT NULL COMMENT '识别模型' AFTER `media_status`,
  ADD COLUMN `fail_reason` varchar(255) NULL DEFAULT NULL COMMENT '失败原因' AFTER `model_version`;

ALTER TABLE `ome_clarification`
  ADD COLUMN `device_id` bigint NULL DEFAULT NULL COMMENT '设备编号' AFTER `session_id`,
  ADD COLUMN `urge_count` int NOT NULL DEFAULT 0 COMMENT '催办次数' AFTER `question`,
  ADD COLUMN `last_urged_at` datetime NULL DEFAULT NULL COMMENT '最近催办时间' AFTER `urge_count`,
  ADD COLUMN `last_urged_by` bigint NULL DEFAULT NULL COMMENT '最近催办人' AFTER `last_urged_at`;

ALTER TABLE `ome_voice_interaction`
  ADD COLUMN `user_id` bigint NULL DEFAULT NULL COMMENT '发起账号编号' AFTER `session_id`,
  ADD COLUMN `result` varchar(32) NULL DEFAULT NULL COMMENT '处理结果：written_back / awaiting_confirm / list_updated / broadcast / quota_degraded / command_sent / delete_denied / timeout_fallback / failed' AFTER `confirmed`,
  ADD KEY `idx_user_id` (`user_id`);

ALTER TABLE `ome_order`
  ADD COLUMN `commission` decimal(10,2) NULL DEFAULT NULL COMMENT '佣金' AFTER `payload_json`,
  ADD COLUMN `jump_status` varchar(32) NOT NULL DEFAULT 'pending' COMMENT '跳转状态：pending / done / cancelled' AFTER `commission`,
  ADD COLUMN `verify_status` varchar(32) NOT NULL DEFAULT 'unverified' COMMENT '核销状态：unverified / pending_arrival / pending_ship / verified' AFTER `jump_status`,
  ADD COLUMN `verified_at` datetime NULL DEFAULT NULL COMMENT '核销时间' AFTER `verify_status`,
  ADD COLUMN `verified_by` bigint NULL DEFAULT NULL COMMENT '核销人' AFTER `verified_at`;

ALTER TABLE `ome_subscription`
  ADD COLUMN `price` decimal(10,2) NULL DEFAULT NULL COMMENT '订阅价格（元）' AFTER `auto_renew`,
  ADD COLUMN `billing_cycle` varchar(16) NOT NULL DEFAULT 'none' COMMENT '计费周期：year / month / none' AFTER `price`;

ALTER TABLE `ome_alert_event`
  ADD COLUMN `alert_no` varchar(32) NULL DEFAULT NULL COMMENT '告警编号' AFTER `id`,
  ADD COLUMN `acked_at` datetime NULL DEFAULT NULL COMMENT '确认时间' AFTER `payload_json`,
  ADD COLUMN `acked_by` bigint NULL DEFAULT NULL COMMENT '确认人' AFTER `acked_at`,
  ADD COLUMN `closed_at` datetime NULL DEFAULT NULL COMMENT '关闭时间' AFTER `acked_by`,
  ADD COLUMN `closed_by` bigint NULL DEFAULT NULL COMMENT '关闭人' AFTER `closed_at`;

ALTER TABLE `ome_device_setting`
  ADD COLUMN `roommate_ack` bit(1) NOT NULL DEFAULT b'0' COMMENT '已告知同住人' AFTER `voice_consent`;

ALTER TABLE `member_user`
  ADD COLUMN `realname_verified` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否实名认证' AFTER `mark`,
  ADD COLUMN `child_account` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否儿童账号' AFTER `realname_verified`;

-- ========== 用户应用设置 ==========
CREATE TABLE IF NOT EXISTS `ome_user_setting` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `user_id` bigint NOT NULL COMMENT '用户编号',
  `notify_device` bit(1) NOT NULL DEFAULT b'1' COMMENT '设备消息提醒',
  `notify_order` bit(1) NOT NULL DEFAULT b'1' COMMENT '订单提醒',
  `notify_system` bit(1) NOT NULL DEFAULT b'1' COMMENT '系统通知',
  `wechat_push` bit(1) NOT NULL DEFAULT b'1' COMMENT '微信推送',
  `video_autoplay` varchar(16) NOT NULL DEFAULT 'wlan' COMMENT '视频自动播放：always/wlan/never',
  `button_sound` bit(1) NOT NULL DEFAULT b'0' COMMENT '按键音效',
  `button_vibrate` bit(1) NOT NULL DEFAULT b'0' COMMENT '按键振动',
  `auto_discover` bit(1) NOT NULL DEFAULT b'1' COMMENT '自动发现设备',
  `family_recommend` bit(1) NOT NULL DEFAULT b'1' COMMENT '家庭推荐',
  `launch_page` varchar(16) NOT NULL DEFAULT 'home' COMMENT '启动页：home/recommend/orders',
  `region` varchar(32) NOT NULL DEFAULT '中国' COMMENT '地区',
  `language` varchar(16) NOT NULL DEFAULT 'zh-CN' COMMENT '语言',
  `order_notice_hidden` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否隐藏订单提示条',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `user_active` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `user_id`, NULL)) STORED COMMENT '未删除记录用户唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_active` (`user_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户应用设置';

-- ========== 运营新表 ==========
DROP TABLE IF EXISTS `ome_correction`;
CREATE TABLE `ome_correction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `correction_no` varchar(32) NOT NULL COMMENT '纠错编号',
  `user_id` bigint NOT NULL COMMENT '提交账号编号',
  `observation_id` bigint NULL DEFAULT NULL COMMENT '关联识别观测编号',
  `belief_id` bigint NULL DEFAULT NULL COMMENT '关联食材库存编号',
  `from_name` varchar(64) NOT NULL COMMENT '原结果',
  `to_name` varchar(64) NOT NULL COMMENT '纠正后',
  `source` varchar(32) NOT NULL COMMENT '纠错来源：user / ops / voice',
  `used_status` varchar(16) NOT NULL DEFAULT 'pending' COMMENT '回流状态：pending / adopted',
  `audited_by` bigint NULL DEFAULT NULL COMMENT '审核人',
  `audited_at` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `correction_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `correction_no`, NULL)) STORED COMMENT '未删除记录纠错号唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_correction_no_active` (`correction_active`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='纠错回流';

DROP TABLE IF EXISTS `ome_cloud_quota`;
CREATE TABLE `ome_cloud_quota` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `period` varchar(16) NOT NULL COMMENT '账期，如 2026-12',
  `recog_used` int NOT NULL DEFAULT 0 COMMENT '识别已用',
  `recog_limit` int NOT NULL DEFAULT 60 COMMENT '识别配额',
  `asr_used` int NOT NULL DEFAULT 0 COMMENT '开放句已用',
  `asr_limit` int NOT NULL DEFAULT 60 COMMENT '开放句配额',
  `recipe_used` int NOT NULL DEFAULT 0 COMMENT '菜谱已用',
  `recipe_limit` int NOT NULL DEFAULT 25 COMMENT '菜谱配额',
  `cost` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '本月云成本',
  `degrade` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否降级',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `quota_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', CONCAT(`home_id`, ':', `period`), NULL)) STORED COMMENT '未删除记录唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_home_period_active` (`quota_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='云配额';

DROP TABLE IF EXISTS `ome_firmware`;
CREATE TABLE `ome_firmware` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `version` varchar(32) NOT NULL COMMENT '固件版本',
  `note` varchar(255) NULL DEFAULT NULL COMMENT '说明',
  `coverage_pct` int NULL DEFAULT NULL COMMENT '灰度覆盖率百分比（0-100）',
  `status` varchar(16) NOT NULL DEFAULT 'gray' COMMENT '状态：gray / full',
  `published_at` date NULL DEFAULT NULL COMMENT '发布时间',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `version_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `version`, NULL)) STORED COMMENT '未删除记录版本唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_version_active` (`version_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='固件版本';

DROP TABLE IF EXISTS `ome_ticket`;
CREATE TABLE `ome_ticket` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `ticket_no` varchar(32) NOT NULL COMMENT '工单号',
  `user_id` bigint NOT NULL COMMENT '提单账号编号',
  `device_id` bigint NULL DEFAULT NULL COMMENT '关联设备编号',
  `type` varchar(32) NOT NULL COMMENT '工单类型',
  `detail` varchar(255) NOT NULL COMMENT '问题说明',
  `status` varchar(16) NOT NULL DEFAULT 'open' COMMENT '状态：open / processing / done',
  `assignee` varchar(64) NULL DEFAULT NULL COMMENT '处理人',
  `resolved_at` datetime NULL DEFAULT NULL COMMENT '解决时间',
  `resolution` varchar(255) NULL DEFAULT NULL COMMENT '处理结论',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `ticket_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `ticket_no`, NULL)) STORED COMMENT '未删除记录工单号唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ticket_no_active` (`ticket_active`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后工单';

DROP TABLE IF EXISTS `ome_privacy_audit`;
CREATE TABLE `ome_privacy_audit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `audit_no` varchar(32) NOT NULL COMMENT '审计编号',
  `action` varchar(64) NOT NULL COMMENT '动作',
  `target_type` varchar(32) NOT NULL COMMENT '对象类型：session / device / user / home / console',
  `target_id` varchar(64) NULL DEFAULT NULL COMMENT '对象标识',
  `actor_id` bigint NULL DEFAULT NULL COMMENT '操作人编号',
  `ip` varchar(64) NULL DEFAULT NULL COMMENT '客户端 IP',
  `result` varchar(255) NOT NULL COMMENT '结果',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `audit_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `audit_no`, NULL)) STORED COMMENT '未删除记录审计号唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_audit_no_active` (`audit_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='隐私审计';

DROP TABLE IF EXISTS `ome_ops_log`;
CREATE TABLE `ome_ops_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `actor` varchar(64) NOT NULL COMMENT '操作人',
  `actor_id` bigint NULL DEFAULT NULL COMMENT '操作人编号',
  `action` varchar(64) NOT NULL COMMENT '动作',
  `detail` varchar(255) NULL DEFAULT NULL COMMENT '详情',
  `result` varchar(16) NOT NULL DEFAULT 'success' COMMENT 'success / fail',
  `ip` varchar(64) NULL DEFAULT NULL COMMENT '客户端 IP',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='运营操作日志';

DROP TABLE IF EXISTS `ome_ops_setting`;
CREATE TABLE `ome_ops_setting` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `door_alert` bit(1) NOT NULL DEFAULT b'1' COMMENT '忘关门提醒',
  `power_alert` bit(1) NOT NULL DEFAULT b'1' COMMENT '停电告警',
  `lens_alert` bit(1) NOT NULL DEFAULT b'1' COMMENT '镜头洁净度提醒',
  `night_quiet` bit(1) NOT NULL DEFAULT b'1' COMMENT '夜间静音',
  `clip_delete` bit(1) NOT NULL DEFAULT b'1' COMMENT '识别后删除片段',
  `care_signal_only` bit(1) NOT NULL DEFAULT b'1' COMMENT '亲情守护仅结构化信号',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='运营系统设置';

DROP TABLE IF EXISTS `ome_pipeline_job`;
CREATE TABLE `ome_pipeline_job` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `job_no` varchar(32) NOT NULL COMMENT '任务号',
  `session_id` bigint NULL DEFAULT NULL COMMENT '会话编号',
  `session_no` varchar(64) NULL DEFAULT NULL COMMENT '会话号',
  `stage` varchar(64) NOT NULL COMMENT '当前阶段编码：format_check / frame_extract / detect / classify / frame_fusion / state_diff',
  `status` varchar(16) NOT NULL DEFAULT 'queued' COMMENT '状态：queued / processing / done / retry / failed',
  `model_version` varchar(64) NULL DEFAULT NULL COMMENT '模型版本',
  `duration_ms` int NULL DEFAULT NULL COMMENT '处理耗时（毫秒）',
  `started_at` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `finished_at` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `attempts` int NOT NULL DEFAULT 0 COMMENT '已尝试次数',
  `error_code` varchar(64) NULL DEFAULT NULL COMMENT '失败错误码',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `job_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `job_no`, NULL)) STORED COMMENT '未删除记录任务号唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_job_no_active` (`job_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='识别管道任务';

DROP TABLE IF EXISTS `ome_pipeline_dlq`;
CREATE TABLE `ome_pipeline_dlq` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `dlq_no` varchar(32) NOT NULL COMMENT '死信编号',
  `session_id` bigint NULL DEFAULT NULL COMMENT '会话编号',
  `session_no` varchar(64) NULL DEFAULT NULL COMMENT '会话号',
  `reason` varchar(255) NOT NULL COMMENT '原因',
  `error_code` varchar(64) NULL DEFAULT NULL COMMENT '失败错误码',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT '已重试次数',
  `last_retry_at` datetime NULL DEFAULT NULL COMMENT '最近重试时间',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `dlq_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `dlq_no`, NULL)) STORED COMMENT '未删除记录死信号唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dlq_no_active` (`dlq_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='识别死信队列';

DROP TABLE IF EXISTS `ome_pipeline_stage`;
CREATE TABLE `ome_pipeline_stage` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` varchar(64) NOT NULL COMMENT '阶段编码',
  `name` varchar(64) NOT NULL COMMENT '阶段名称',
  `ok_count` int NOT NULL DEFAULT 0 COMMENT '成功数',
  `fail_count` int NOT NULL DEFAULT 0 COMMENT '失败数',
  `note` varchar(255) NULL DEFAULT NULL COMMENT '说明',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='识别管道阶段统计';

-- ========== 运营基础配置 ==========
INSERT INTO `ome_ops_setting` (`id`, `door_alert`, `power_alert`, `lens_alert`, `night_quiet`, `clip_delete`, `care_signal_only`, `creator`, `updater`, `deleted`, `tenant_id`) VALUES
(1, b'1', b'1', b'1', b'1', b'1', b'1', '1', '1', b'0', 1)
ON DUPLICATE KEY UPDATE `door_alert` = VALUES(`door_alert`);

INSERT INTO `ome_pipeline_stage` (`code`, `name`, `ok_count`, `fail_count`, `note`, `sort`, `creator`, `updater`, `deleted`, `tenant_id`) VALUES
('format_check', '格式校验', 0, 0, '校验时长、大小、签名', 1, '1', '1', b'0', 1),
('frame_extract', '抽帧', 0, 0, '去掉模糊帧和重复帧', 2, '1', '1', b'0', 1),
('detect', '目标检测', 0, 0, '仅冷藏门和前区', 3, '1', '1', b'0', 1),
('classify', '分类与包装识别', 0, 0, '品名、保质期、品牌', 4, '1', '1', b'0', 1),
('frame_fusion', '跨帧融合', 0, 0, '同一物品去重', 5, '1', '1', b'0', 1),
('state_diff', '状态对比', 0, 0, '与上次食材状态做差量', 6, '1', '1', b'0', 1);

-- ========== 运营后台权限菜单 ==========
-- 清理旧版运营后台菜单（原 90014-90032），统一使用 90100 号段权限树
DELETE FROM `system_role_menu` WHERE `menu_id` BETWEEN 90014 AND 90032;
DELETE FROM `system_menu` WHERE `id` BETWEEN 90014 AND 90032;

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(90100, '元点运营台', '', 1, 40, 0, '/ome-admin', 'ep:monitor', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90101, '总览', '', 1, 1, 90100, 'overview', '#', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90102, '设备运营', '', 1, 2, 90100, 'device-ops', '#', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90103, '用户与识别', '', 1, 3, 90100, 'user-recognition', '#', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90104, '云服务与商业', '', 1, 4, 90100, 'business', '#', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90105, '系统管理', '', 1, 5, 90100, 'system', '#', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90110, '工作台', 'ome:admin:dashboard:query', 2, 1, 90101, 'dashboard', 'ep:data-analysis', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90111, '设备中心', 'ome:admin:device:query', 2, 1, 90102, 'devices', 'ep:monitor', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90112, '设备影子', 'ome:admin:shadow:query', 2, 2, 90102, 'shadows', 'ep:copy-document', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90113, '设备告警', 'ome:admin:alert:query', 2, 3, 90102, 'alerts', 'ep:warning', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90114, '固件 OTA', 'ome:admin:ota:query', 2, 4, 90102, 'ota', 'ep:upload', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90115, '用户账号', 'ome:admin:user:query', 2, 1, 90103, 'users', 'ep:user', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90116, '家庭空间', 'ome:admin:home:query', 2, 2, 90103, 'families', 'ep:house', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90117, '开门会话', 'ome:admin:session:query', 2, 3, 90103, 'sessions', 'ep:video-camera', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90118, '识别事件', 'ome:admin:event:query', 2, 4, 90103, 'events', 'ep:view', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90119, '待确认队列', 'ome:admin:clarification:query', 2, 5, 90103, 'pending', 'ep:chat-dot-round', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90120, '家庭食材', 'ome:admin:belief:query', 2, 6, 90103, 'beliefs', 'ep:food', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90121, '语音记录', 'ome:admin:voice:query', 2, 7, 90103, 'voices', 'ep:microphone', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90122, '纠错回流', 'ome:admin:correction:query', 2, 8, 90103, 'corrections', 'ep:refresh', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90123, '云配额', 'ome:admin:quota:query', 2, 1, 90104, 'quotas', 'ep:coin', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90124, '管道健康', 'ome:admin:pipeline:query', 2, 2, 90104, 'pipeline', 'ep:cpu', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90125, '订阅管理', 'ome:admin:subscription:query', 2, 3, 90104, 'subscriptions', 'ep:ticket', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90126, '补货订单', 'ome:admin:order:query', 2, 4, 90104, 'orders', 'ep:list', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90127, '售后工单', 'ome:admin:ticket:query', 2, 5, 90104, 'tickets', 'ep:service', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90128, '隐私审计', 'ome:admin:privacy:query', 2, 1, 90105, 'privacy', 'ep:lock', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90129, '运营账号', 'ome:admin:staff:query', 2, 2, 90105, 'staff', 'ep:avatar', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90130, '角色权限', 'ome:admin:role:query', 2, 3, 90105, 'roles', 'ep:key', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90131, '操作日志', 'ome:admin:log:query', 2, 4, 90105, 'logs', 'ep:document-copy', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90132, '系统设置', 'ome:admin:setting:query', 2, 5, 90105, 'settings', 'ep:setting', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90140, '设备更新与自检', 'ome:admin:device:update', 3, 1, 90111, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90141, '设备删除', 'ome:admin:device:delete', 3, 2, 90111, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90142, '告警处理', 'ome:admin:alert:update', 3, 1, 90113, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90143, 'OTA 推送', 'ome:admin:ota:update', 3, 1, 90114, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90144, '用户更新', 'ome:admin:user:update', 3, 1, 90115, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90145, '用户删除', 'ome:admin:user:delete', 3, 2, 90115, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90146, '会话补偿', 'ome:admin:session:update', 3, 1, 90117, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90147, '催办确认', 'ome:admin:clarification:update', 3, 1, 90119, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90148, '审核回流', 'ome:admin:correction:update', 3, 1, 90122, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90149, '管道重试', 'ome:admin:pipeline:update', 3, 1, 90124, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90150, '续费提醒', 'ome:admin:subscription:update', 3, 1, 90125, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90151, '订单核销', 'ome:admin:order:update', 3, 1, 90126, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90152, '完成工单', 'ome:admin:ticket:update', 3, 1, 90127, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90153, '账号更新', 'ome:admin:staff:update', 3, 1, 90129, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90154, '账号删除', 'ome:admin:staff:delete', 3, 2, 90129, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90155, '角色新增', 'ome:admin:role:create', 3, 1, 90130, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90156, '角色修改与授权', 'ome:admin:role:update', 3, 2, 90130, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90157, '角色删除', 'ome:admin:role:delete', 3, 3, 90130, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90158, '设置更新', 'ome:admin:setting:update', 3, 1, 90132, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`), `permission` = VALUES(`permission`), `type` = VALUES(`type`),
  `sort` = VALUES(`sort`), `parent_id` = VALUES(`parent_id`), `path` = VALUES(`path`),
  `icon` = VALUES(`icon`), `status` = VALUES(`status`), `deleted` = b'0';

-- ========== 运营后台内置角色 ==========
INSERT INTO `system_role` (`id`, `name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`, `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(90101, '运营', 'ome_operator', 10, 1, '', 0, 2, '运营后台-业务运营', '1', NOW(), '1', NOW(), b'0', 1),
(90102, '客服', 'ome_support', 11, 1, '', 0, 2, '运营后台-客服', '1', NOW(), '1', NOW(), b'0', 1),
(90103, '设备运维', 'ome_device_ops', 12, 1, '', 0, 2, '运营后台-设备运维', '1', NOW(), '1', NOW(), b'0', 1)
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`), `code` = VALUES(`code`), `sort` = VALUES(`sort`),
  `status` = VALUES(`status`), `type` = VALUES(`type`), `remark` = VALUES(`remark`), `deleted` = b'0';

-- ========== 运营后台角色默认菜单权限 ==========
DELETE FROM `system_role_menu` WHERE `role_id` IN (90101, 90102, 90103);

-- 运营：全部业务页面与业务操作，系统管理只读
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(90101, 90100, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90101, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90102, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90103, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90104, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90105, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90110, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90111, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90112, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90113, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90114, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90115, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90116, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90117, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90118, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90119, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90120, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90121, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90122, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90123, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90124, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90125, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90126, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90127, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90128, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90131, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90132, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90140, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90141, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90142, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90143, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90144, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90145, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90146, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90147, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90148, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90149, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90150, '1', NOW(), '1', NOW(), b'0', 1), (90101, 90151, '1', NOW(), '1', NOW(), b'0', 1),
(90101, 90152, '1', NOW(), '1', NOW(), b'0', 1);

-- 客服：用户家庭、识别与售后只读 + 客服处理动作
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(90102, 90100, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90101, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90102, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90103, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90104, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90110, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90111, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90112, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90113, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90115, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90116, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90117, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90119, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90120, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90121, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90122, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90125, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90126, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90127, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90142, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90147, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90148, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90150, '1', NOW(), '1', NOW(), b'0', 1),
(90102, 90151, '1', NOW(), '1', NOW(), b'0', 1), (90102, 90152, '1', NOW(), '1', NOW(), b'0', 1);

-- 设备运维：设备、告警、OTA、会话与识别管道
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(90103, 90100, '1', NOW(), '1', NOW(), b'0', 1), (90103, 90101, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90102, '1', NOW(), '1', NOW(), b'0', 1), (90103, 90103, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90104, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90110, '1', NOW(), '1', NOW(), b'0', 1), (90103, 90111, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90112, '1', NOW(), '1', NOW(), b'0', 1), (90103, 90113, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90114, '1', NOW(), '1', NOW(), b'0', 1), (90103, 90117, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90118, '1', NOW(), '1', NOW(), b'0', 1), (90103, 90123, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90124, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90140, '1', NOW(), '1', NOW(), b'0', 1), (90103, 90142, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90143, '1', NOW(), '1', NOW(), b'0', 1), (90103, 90146, '1', NOW(), '1', NOW(), b'0', 1),
(90103, 90149, '1', NOW(), '1', NOW(), b'0', 1);

SET FOREIGN_KEY_CHECKS = 1;
