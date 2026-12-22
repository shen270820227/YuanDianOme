-- 元点 Ome 运营后台：补齐字段、运营表和菜单
-- 在 ruoyi-vue-pro.sql / quartz.sql / member.sql / ome.sql 之后执行

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ========== 扩展现有表 ==========
ALTER TABLE `ome_home`
  ADD COLUMN `city` varchar(32) NULL DEFAULT NULL COMMENT '城市' AFTER `owner_user_id`,
  ADD COLUMN `care_enabled` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否开启亲情守护' AFTER `city`;

ALTER TABLE `ome_device`
  ADD COLUMN `city` varchar(32) NULL DEFAULT NULL COMMENT '城市' AFTER `firmware`,
  ADD COLUMN `wifi` varchar(32) NULL DEFAULT NULL COMMENT 'WiFi 质量' AFTER `city`,
  ADD COLUMN `lens` varchar(32) NULL DEFAULT NULL COMMENT '镜头洁净度' AFTER `wifi`,
  ADD COLUMN `power_label` varchar(32) NULL DEFAULT NULL COMMENT '供电展示' AFTER `lens`,
  ADD COLUMN `door_label` varchar(32) NULL DEFAULT NULL COMMENT '门状态展示' AFTER `power_label`,
  ADD COLUMN `fridge_name` varchar(64) NULL DEFAULT NULL COMMENT '冰箱型号展示' AFTER `door_label`,
  ADD COLUMN `last_event_at` datetime NULL DEFAULT NULL COMMENT '最近事件时间' AFTER `fridge_name`;

ALTER TABLE `ome_device_shadow`
  ADD COLUMN `tof_cm` int NULL DEFAULT NULL COMMENT 'TOF 读数厘米' AFTER `version`,
  ADD COLUMN `storage_pct` int NULL DEFAULT NULL COMMENT '存储余量百分比' AFTER `tof_cm`,
  ADD COLUMN `camera_status` varchar(32) NULL DEFAULT NULL COMMENT '摄像头状态' AFTER `storage_pct`,
  ADD COLUMN `mic_status` varchar(32) NULL DEFAULT NULL COMMENT '麦克风状态' AFTER `camera_status`,
  ADD COLUMN `speaker_status` varchar(32) NULL DEFAULT NULL COMMENT '扬声器状态' AFTER `mic_status`,
  ADD COLUMN `install_label` varchar(32) NULL DEFAULT NULL COMMENT '安装状态展示' AFTER `speaker_status`;

ALTER TABLE `ome_install_check`
  ADD COLUMN `result_label` varchar(16) NULL DEFAULT NULL COMMENT '通过 / 未通过 / 需复检' AFTER `result_json`,
  ADD COLUMN `note` varchar(255) NULL DEFAULT NULL COMMENT '自检说明' AFTER `result_label`;

ALTER TABLE `ome_fridge_session`
  ADD COLUMN `media_status` varchar(32) NULL DEFAULT NULL COMMENT '媒体状态' AFTER `device_closed_at`,
  ADD COLUMN `observation_count` int NOT NULL DEFAULT 0 COMMENT '观测数' AFTER `media_status`,
  ADD COLUMN `model_version` varchar(64) NULL DEFAULT NULL COMMENT '识别模型' AFTER `observation_count`,
  ADD COLUMN `fail_reason` varchar(255) NULL DEFAULT NULL COMMENT '失败原因' AFTER `model_version`;

ALTER TABLE `ome_observation`
  ADD COLUMN `clip_status` varchar(32) NULL DEFAULT NULL COMMENT '片段状态' AFTER `model_version`,
  ADD COLUMN `display_name` varchar(128) NULL DEFAULT NULL COMMENT '识别结果展示' AFTER `clip_status`;

ALTER TABLE `ome_clarification`
  ADD COLUMN `device_id` bigint NULL DEFAULT NULL COMMENT '设备编号' AFTER `home_id`,
  ADD COLUMN `guess` varchar(64) NULL DEFAULT NULL COMMENT '当前判断' AFTER `question`,
  ADD COLUMN `candidates` varchar(255) NULL DEFAULT NULL COMMENT '候选展示' AFTER `guess`,
  ADD COLUMN `confidence` int NULL DEFAULT NULL COMMENT '置信度' AFTER `candidates`,
  ADD COLUMN `urged` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否已催办' AFTER `confidence`;

ALTER TABLE `ome_voice_interaction`
  ADD COLUMN `confirm_text` varchar(64) NULL DEFAULT NULL COMMENT '确认状态展示' AFTER `confirmed`,
  ADD COLUMN `result_text` varchar(64) NULL DEFAULT NULL COMMENT '处理结果展示' AFTER `confirm_text`;

ALTER TABLE `ome_order`
  ADD COLUMN `items_text` varchar(255) NULL DEFAULT NULL COMMENT '商品摘要' AFTER `payload_json`,
  ADD COLUMN `commission` decimal(10,2) NULL DEFAULT NULL COMMENT '佣金' AFTER `items_text`,
  ADD COLUMN `jump_status` varchar(32) NULL DEFAULT NULL COMMENT '跳转状态' AFTER `commission`,
  ADD COLUMN `verify_status` varchar(32) NULL DEFAULT NULL COMMENT '核销状态' AFTER `jump_status`;

ALTER TABLE `ome_subscription`
  ADD COLUMN `price_text` varchar(64) NULL DEFAULT NULL COMMENT '价格展示' AFTER `auto_renew`;

ALTER TABLE `ome_alert_event`
  ADD COLUMN `alert_no` varchar(32) NULL DEFAULT NULL COMMENT '告警编号' AFTER `id`,
  ADD COLUMN `detail` varchar(255) NULL DEFAULT NULL COMMENT '告警说明' AFTER `payload_json`;

-- ========== 运营新表 ==========
DROP TABLE IF EXISTS `ome_correction`;
CREATE TABLE `ome_correction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `correction_no` varchar(32) NOT NULL COMMENT '纠错编号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `from_name` varchar(64) NOT NULL COMMENT '原结果',
  `to_name` varchar(64) NOT NULL COMMENT '纠正后',
  `source` varchar(32) NOT NULL COMMENT '纠错来源',
  `used_status` varchar(32) NOT NULL DEFAULT '待审核' COMMENT '回流状态',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_correction_no` (`correction_no`, `deleted`)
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
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_home_period` (`home_id`, `period`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='云配额';

DROP TABLE IF EXISTS `ome_firmware`;
CREATE TABLE `ome_firmware` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `version` varchar(32) NOT NULL COMMENT '固件版本',
  `note` varchar(255) NULL DEFAULT NULL COMMENT '说明',
  `coverage` varchar(16) NULL DEFAULT NULL COMMENT '覆盖率',
  `status` varchar(16) NOT NULL DEFAULT '灰度中' COMMENT '灰度中 / 已全量',
  `published_at` date NULL DEFAULT NULL COMMENT '发布时间',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_version` (`version`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='固件版本';

DROP TABLE IF EXISTS `ome_ticket`;
CREATE TABLE `ome_ticket` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `ticket_no` varchar(32) NOT NULL COMMENT '工单号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `type` varchar(32) NOT NULL COMMENT '工单类型',
  `detail` varchar(255) NOT NULL COMMENT '问题说明',
  `status` varchar(16) NOT NULL DEFAULT '待处理' COMMENT '待处理 / 处理中 / 已完成',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ticket_no` (`ticket_no`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后工单';

DROP TABLE IF EXISTS `ome_privacy_audit`;
CREATE TABLE `ome_privacy_audit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `audit_no` varchar(32) NOT NULL COMMENT '审计编号',
  `action` varchar(64) NOT NULL COMMENT '动作',
  `target` varchar(64) NOT NULL COMMENT '对象',
  `result` varchar(255) NOT NULL COMMENT '结果',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_audit_no` (`audit_no`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='隐私审计';

DROP TABLE IF EXISTS `ome_ops_log`;
CREATE TABLE `ome_ops_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `actor` varchar(64) NOT NULL COMMENT '操作人',
  `action` varchar(64) NOT NULL COMMENT '动作',
  `detail` varchar(255) NULL DEFAULT NULL COMMENT '详情',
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
  `home_id` bigint NULL DEFAULT NULL COMMENT '家庭编号',
  `stage` varchar(64) NOT NULL COMMENT '当前阶段',
  `status` varchar(32) NOT NULL COMMENT '排队中 / 处理中 / 已完成 / 失败待重试',
  `model_version` varchar(64) NULL DEFAULT NULL COMMENT '模型版本',
  `cost_text` varchar(32) NULL DEFAULT NULL COMMENT '耗时展示',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_job_no` (`job_no`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='识别管道任务';

DROP TABLE IF EXISTS `ome_pipeline_dlq`;
CREATE TABLE `ome_pipeline_dlq` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `dlq_no` varchar(32) NOT NULL COMMENT '死信编号',
  `session_id` bigint NULL DEFAULT NULL COMMENT '会话编号',
  `session_no` varchar(64) NULL DEFAULT NULL COMMENT '会话号',
  `home_id` bigint NULL DEFAULT NULL COMMENT '家庭编号',
  `reason` varchar(255) NOT NULL COMMENT '原因',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT '已重试次数',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dlq_no` (`dlq_no`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='识别死信队列';

DROP TABLE IF EXISTS `ome_pipeline_stage`;
CREATE TABLE `ome_pipeline_stage` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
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

INSERT INTO `ome_pipeline_stage` (`name`, `ok_count`, `fail_count`, `note`, `sort`, `creator`, `updater`, `deleted`, `tenant_id`) VALUES
('格式校验', 0, 0, '校验时长、大小、签名', 1, '1', '1', b'0', 1),
('抽帧', 0, 0, '去掉模糊帧和重复帧', 2, '1', '1', b'0', 1),
('目标检测', 0, 0, '仅冷藏门和前区', 3, '1', '1', b'0', 1),
('分类与包装识别', 0, 0, '品名、保质期、品牌', 4, '1', '1', b'0', 1),
('跨帧融合', 0, 0, '同一物品去重', 5, '1', '1', b'0', 1),
('状态对比', 0, 0, '与上次食材状态做差量', 6, '1', '1', b'0', 1);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(90014, '运营工作台', 'ome:admin:query', 2, 0, 90000, 'dashboard', 'ep:data-analysis', 'ome/dashboard/index', 'OmeDashboard', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90015, '运营查询', 'ome:admin:query', 3, 1, 90014, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90016, '运营处理', 'ome:admin:update', 3, 2, 90014, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90017, '设备影子', '', 2, 7, 90000, 'shadow', 'ep:copy-document', 'ome/shadow/index', 'OmeShadow', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90018, '影子查询', 'ome:device:query', 3, 1, 90017, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90019, '设备告警', '', 2, 8, 90000, 'alert', 'ep:warning', 'ome/alert/index', 'OmeAlert', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90020, '告警处理', 'ome:admin:update', 3, 1, 90019, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90021, '固件 OTA', '', 2, 9, 90000, 'ota', 'ep:upload', 'ome/ota/index', 'OmeOta', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90022, 'OTA 推送', 'ome:admin:update', 3, 1, 90021, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90023, '用户账号', '', 2, 10, 90000, 'member', 'ep:user', 'ome/member/index', 'OmeMember', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90024, '识别事件', '', 2, 11, 90000, 'observation', 'ep:view', 'ome/observation/index', 'OmeObservation', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90025, '语音记录', '', 2, 12, 90000, 'voice', 'ep:microphone', 'ome/voice/index', 'OmeVoice', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90026, '纠错回流', '', 2, 13, 90000, 'correction', 'ep:refresh', 'ome/correction/index', 'OmeCorrection', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90027, '云配额', '', 2, 14, 90000, 'quota', 'ep:coin', 'ome/quota/index', 'OmeQuota', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90028, '管道健康', '', 2, 15, 90000, 'pipeline', 'ep:cpu', 'ome/pipeline/index', 'OmePipeline', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90029, '订阅管理', '', 2, 16, 90000, 'subscription', 'ep:ticket', 'ome/subscription/index', 'OmeSubscription', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90030, '售后工单', '', 2, 17, 90000, 'ticket', 'ep:service', 'ome/ticket/index', 'OmeTicket', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90031, '隐私审计', '', 2, 18, 90000, 'privacy', 'ep:lock', 'ome/privacy/index', 'OmePrivacy', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90032, '运营设置', '', 2, 19, 90000, 'setting', 'ep:setting', 'ome/setting/index', 'OmeSetting', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

SET FOREIGN_KEY_CHECKS = 1;
