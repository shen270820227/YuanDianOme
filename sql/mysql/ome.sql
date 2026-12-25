-- 元点 Ome 业务表
-- 对齐《智能冰箱摄像头云服务端架构方案 v1.1》：
-- Family / Device Shadow / FridgeSession / Observation / InventoryBelief / Clarification / MediaAsset / VoiceInteraction / DomainEvent

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ========== 用户与家庭 ==========
DROP TABLE IF EXISTS `ome_home`;
CREATE TABLE `ome_home` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(64) NOT NULL COMMENT '家庭名称',
  `owner_user_id` bigint NOT NULL COMMENT '户主会员编号',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_owner_user_id` (`owner_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家庭空间';

DROP TABLE IF EXISTS `ome_home_member`;
CREATE TABLE `ome_home_member` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `user_id` bigint NOT NULL COMMENT '会员编号',
  `role` varchar(32) NOT NULL DEFAULT 'member' COMMENT '角色：owner / member',
  `care_relation` varchar(32) NULL DEFAULT NULL COMMENT '亲情关系：self / parent / child / other',
  `status` varchar(16) NOT NULL DEFAULT 'active' COMMENT 'active / invited / disabled',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `active_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', CONCAT(`home_id`, ':', `user_id`), NULL)) STORED COMMENT '未删除记录唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_home_user_active` (`active_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家庭成员';

-- ========== 设备与影子 ==========
DROP TABLE IF EXISTS `ome_fridge_model`;
CREATE TABLE `ome_fridge_model` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `sku_code` varchar(128) NOT NULL COMMENT '型号编码',
  `brand` varchar(32) NOT NULL COMMENT '品牌',
  `door_type` varchar(32) NOT NULL COMMENT '门体类型',
  `color` varchar(32) NOT NULL COMMENT '颜色',
  `capacity` varchar(32) NOT NULL COMMENT '总容量',
  `fridge_capacity` varchar(32) NULL DEFAULT NULL COMMENT '冷藏容量',
  `freezer_capacity` varchar(32) NULL DEFAULT NULL COMMENT '冷冻容量',
  `size` varchar(64) NULL DEFAULT NULL COMMENT '外形尺寸',
  `open_type` varchar(32) NOT NULL COMMENT '开门方式',
  `image_url` varchar(255) NULL DEFAULT NULL COMMENT '展示图',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `sku_active` varchar(128) GENERATED ALWAYS AS (IF(`deleted` = b'0', `sku_code`, NULL)) STORED COMMENT '未删除记录唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sku_active` (`sku_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='冰箱型号';

DROP TABLE IF EXISTS `ome_device`;
CREATE TABLE `ome_device` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `home_id` bigint NULL DEFAULT NULL COMMENT '所属家庭编号；解绑后置空',
  `user_id` bigint NULL DEFAULT NULL COMMENT '所属账号编号（绑定账号）；解绑后置空',
  `name` varchar(64) NOT NULL COMMENT '设备名称',
  `kind` varchar(32) NOT NULL DEFAULT 'ome' COMMENT '设备类型：ome / fridge / camera / cabinet',
  `device_type` varchar(32) NOT NULL DEFAULT 'fridge_module' COMMENT '架构设备类型：fridge_module / cabinet',
  `model_id` bigint NULL DEFAULT NULL COMMENT '冰箱型号编号',
  `room` varchar(32) NULL DEFAULT '未分配' COMMENT '摆放位置',
  `wifi_ssid` varchar(64) NULL DEFAULT NULL COMMENT '配网接入的 WiFi 名称',
  `provision_status` varchar(16) NOT NULL DEFAULT 'unprovisioned' COMMENT '配网状态：unprovisioned / provisioned',
  `online` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否在线',
  `home_display` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否首页展示',
  `sn` varchar(64) NULL DEFAULT NULL COMMENT '设备序列号',
  `firmware` varchar(32) NULL DEFAULT NULL COMMENT '固件版本',
  `cert_fingerprint` varchar(128) NULL DEFAULT NULL COMMENT '证书指纹',
  `bound_at` datetime NULL DEFAULT NULL COMMENT '绑定时间',
  `unbind_at` datetime NULL DEFAULT NULL COMMENT '解绑时间',
  `status` varchar(16) NOT NULL DEFAULT 'bound' COMMENT 'bound / unbound / revoked',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `sn_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0' AND `sn` IS NOT NULL, `sn`, NULL)) STORED COMMENT '未删除记录序列号唯一键',
  PRIMARY KEY (`id`),
  KEY `idx_home_id` (`home_id`),
  KEY `idx_user_id` (`user_id`),
  UNIQUE KEY `uk_sn_active` (`sn_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家庭设备';

DROP TABLE IF EXISTS `ome_device_shadow`;
CREATE TABLE `ome_device_shadow` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `device_id` bigint NOT NULL COMMENT '设备编号',
  `online` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否在线',
  `door_state` varchar(16) NOT NULL DEFAULT 'unknown' COMMENT 'open / closed / unknown',
  `install_status` varchar(16) NOT NULL DEFAULT 'pending' COMMENT 'pending / ok / fail',
  `power_source` varchar(16) NULL DEFAULT NULL COMMENT 'wall_usb / battery',
  `battery` int NULL DEFAULT NULL COMMENT '电量百分比',
  `last_heartbeat_at` datetime NULL DEFAULT NULL COMMENT '最近心跳（服务端时间）',
  `last_session_id` bigint NULL DEFAULT NULL COMMENT '最近一次会话',
  `desired_json` json NULL COMMENT '期望状态 / 离线指令队列',
  `reported_json` json NULL COMMENT '设备上报状态',
  `version` int NOT NULL DEFAULT 0 COMMENT '影子版本，乐观锁',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `device_active` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `device_id`, NULL)) STORED COMMENT '未删除记录设备唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device_active` (`device_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备影子';

DROP TABLE IF EXISTS `ome_install_check`;
CREATE TABLE `ome_install_check` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `device_id` bigint NOT NULL COMMENT '设备编号',
  `camera_ok` bit(1) NULL DEFAULT NULL COMMENT '摄像头视野',
  `tof_ok` bit(1) NULL DEFAULT NULL COMMENT 'TOF 门状态',
  `mic_ok` bit(1) NULL DEFAULT NULL COMMENT '麦克风',
  `speaker_ok` bit(1) NULL DEFAULT NULL COMMENT '扬声器',
  `network_ok` bit(1) NULL DEFAULT NULL COMMENT '网络',
  `result_json` json NULL COMMENT '自检明细',
  `result` varchar(16) NULL DEFAULT NULL COMMENT 'pass / fail / recheck',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='安装自检';

DROP TABLE IF EXISTS `ome_device_setting`;
CREATE TABLE `ome_device_setting` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `device_id` bigint NOT NULL COMMENT '设备编号',
  `broadcast` varchar(32) NOT NULL DEFAULT 'expiry' COMMENT '播报模式',
  `night_mute` bit(1) NOT NULL DEFAULT b'1' COMMENT '夜间静音',
  `alert_door` bit(1) NOT NULL DEFAULT b'1' COMMENT '开门提醒',
  `alert_power` bit(1) NOT NULL DEFAULT b'1' COMMENT '电源提醒',
  `alert_abnormal` bit(1) NOT NULL DEFAULT b'1' COMMENT '异常提醒',
  `image_consent` bit(1) NOT NULL DEFAULT b'1' COMMENT '图像识别授权',
  `voice_consent` bit(1) NOT NULL DEFAULT b'0' COMMENT '语音授权',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `device_active` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `device_id`, NULL)) STORED COMMENT '未删除记录设备唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device_active` (`device_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备功能设置';

-- ========== 会话与媒体 ==========
DROP TABLE IF EXISTS `ome_fridge_session`;
CREATE TABLE `ome_fridge_session` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `session_no` varchar(64) NOT NULL COMMENT '会话号，全链路主键',
  `device_id` bigint NOT NULL COMMENT '设备编号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `zone` varchar(32) NOT NULL DEFAULT 'cold_front' COMMENT 'cold_front / cold_back / freezer',
  `status` varchar(32) NOT NULL DEFAULT 'CAPTURING' COMMENT 'CAPTURING / UPLOADING / PROCESSING / DONE / FAILED / UPLOAD_TIMEOUT',
  `opened_at` datetime NOT NULL COMMENT '开门时间（服务端）',
  `closed_at` datetime NULL DEFAULT NULL COMMENT '关门时间（服务端）',
  `device_opened_at` datetime NULL DEFAULT NULL COMMENT '设备端开门时间，仅诊断',
  `device_closed_at` datetime NULL DEFAULT NULL COMMENT '设备端关门时间，仅诊断',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `session_no_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `session_no`, NULL)) STORED COMMENT '未删除记录会话号唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_session_no_active` (`session_no_active`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_home_id` (`home_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='开门会话 FridgeSession';

DROP TABLE IF EXISTS `ome_media_asset`;
CREATE TABLE `ome_media_asset` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `session_id` bigint NOT NULL COMMENT '会话编号',
  `device_id` bigint NOT NULL COMMENT '设备编号',
  `media_type` varchar(32) NOT NULL COMMENT 'event_clip / keyframe / package_photo',
  `oss_key` varchar(512) NOT NULL COMMENT '对象存储路径',
  `mime` varchar(64) NULL DEFAULT NULL COMMENT 'MIME',
  `duration_ms` int NULL DEFAULT NULL COMMENT '时长毫秒',
  `size` bigint NULL DEFAULT NULL COMMENT '字节大小',
  `checksum` varchar(128) NULL DEFAULT NULL COMMENT '校验和',
  `status` varchar(16) NOT NULL DEFAULT 'intent' COMMENT 'intent / uploaded / expired',
  `expires_at` datetime NULL DEFAULT NULL COMMENT '预签名过期时间',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `checksum_active` varchar(160) GENERATED ALWAYS AS (IF(`deleted` = b'0' AND `checksum` IS NOT NULL, CONCAT(`session_id`, ':', `checksum`), NULL)) STORED COMMENT '未删除记录唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_session_checksum_active` (`checksum_active`),
  KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='媒体资产 MediaAsset';

DROP TABLE IF EXISTS `ome_observation`;
CREATE TABLE `ome_observation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `session_id` bigint NOT NULL COMMENT '会话编号',
  `device_id` bigint NOT NULL COMMENT '设备编号',
  `zone` varchar(32) NOT NULL DEFAULT 'cold_front' COMMENT '观测区域',
  `type` varchar(32) NOT NULL COMMENT 'detect / ocr / voice / user',
  `name` varchar(64) NULL DEFAULT NULL COMMENT '候选名称',
  `category` varchar(64) NULL DEFAULT NULL COMMENT '食材分类',
  `raw_json` json NULL COMMENT '原始识别结果',
  `confidence` int NOT NULL DEFAULT 0 COMMENT '置信度 0-100',
  `model_version` varchar(64) NULL DEFAULT NULL COMMENT '模型版本',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='观测 Observation';

-- ========== 状态估计 ==========
DROP TABLE IF EXISTS `ome_inventory_belief`;
CREATE TABLE `ome_inventory_belief` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `device_id` bigint NULL DEFAULT NULL COMMENT '设备编号',
  `zone` varchar(32) NOT NULL DEFAULT 'cold_front' COMMENT 'cold_front / cold_back / freezer',
  `category` varchar(64) NULL DEFAULT NULL COMMENT '食材分类',
  `name` varchar(64) NOT NULL COMMENT '食材名称',
  `quantity_min` decimal(10,2) NULL DEFAULT NULL COMMENT '数量下限',
  `quantity_max` decimal(10,2) NULL DEFAULT NULL COMMENT '数量上限',
  `unit` varchar(16) NULL DEFAULT NULL COMMENT '单位',
  `confidence` int NOT NULL DEFAULT 0 COMMENT '置信度 0-100',
  `added_at` datetime NULL DEFAULT NULL COMMENT '放入时间',
  `expire_at` datetime NULL DEFAULT NULL COMMENT '预估到期',
  `expire_source` varchar(32) NULL DEFAULT NULL COMMENT 'ocr / rule / user',
  `last_seen_session_id` bigint NULL DEFAULT NULL COMMENT '最后观测会话',
  `last_seen_at` datetime NULL DEFAULT NULL COMMENT '最后观测时间',
  `status` varchar(32) NOT NULL DEFAULT 'pending_confirm' COMMENT 'active / pending_confirm / consumed / removed / expired',
  `source` varchar(32) NOT NULL DEFAULT 'vision' COMMENT 'vision / ocr / voice / user / order_delivery',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_home_status` (`home_id`, `status`),
  KEY `idx_expire_at` (`expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存信念 InventoryBelief';

DROP TABLE IF EXISTS `ome_shelf_life_rule`;
CREATE TABLE `ome_shelf_life_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `category` varchar(64) NOT NULL COMMENT '食材分类',
  `storage_type` varchar(32) NOT NULL DEFAULT 'cold' COMMENT 'cold / freeze / room',
  `days` int NOT NULL COMMENT '建议保存天数',
  `note` varchar(255) NULL DEFAULT NULL COMMENT '说明',
  `source` varchar(32) NULL DEFAULT 'builtin' COMMENT '来源',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `rule_active` varchar(110) GENERATED ALWAYS AS (IF(`deleted` = b'0', CONCAT(`category`, ':', `storage_type`), NULL)) STORED COMMENT '未删除记录唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_storage_active` (`rule_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='保质期规则';

-- ========== 澄清与语音 ==========
DROP TABLE IF EXISTS `ome_clarification`;
CREATE TABLE `ome_clarification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `session_id` bigint NULL DEFAULT NULL COMMENT '会话编号',
  `belief_id` bigint NULL DEFAULT NULL COMMENT '信念编号',
  `question` varchar(255) NOT NULL COMMENT '澄清问题',
  `options_json` json NULL COMMENT '候选选项',
  `channel` varchar(16) NOT NULL DEFAULT 'app' COMMENT 'voice / app',
  `status` varchar(16) NOT NULL DEFAULT 'pending' COMMENT 'pending / answered / skipped / expired',
  `answer_json` json NULL COMMENT '用户回答',
  `answered_at` datetime NULL DEFAULT NULL COMMENT '回答时间',
  `answered_by` bigint NULL DEFAULT NULL COMMENT '回答人',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='澄清任务 Clarification';

DROP TABLE IF EXISTS `ome_voice_interaction`;
CREATE TABLE `ome_voice_interaction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `device_id` bigint NULL DEFAULT NULL COMMENT '设备编号',
  `session_id` bigint NULL DEFAULT NULL COMMENT '会话编号',
  `asr_text` varchar(512) NULL DEFAULT NULL COMMENT 'ASR 文本',
  `intent` varchar(64) NULL DEFAULT NULL COMMENT '意图',
  `tools_json` json NULL COMMENT '工具调用',
  `response_text` varchar(1024) NULL DEFAULT NULL COMMENT '回复文本',
  `latency_ms` int NULL DEFAULT NULL COMMENT '时延毫秒',
  `confirmed` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否确认',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='语音交互 VoiceInteraction';

-- ========== 执行与交易 ==========
DROP TABLE IF EXISTS `ome_shopping_list`;
CREATE TABLE `ome_shopping_list` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `home_id` bigint NOT NULL COMMENT '所属家庭编号',
  `user_id` bigint NOT NULL COMMENT '创建账号编号',
  `status` varchar(16) NOT NULL DEFAULT 'open' COMMENT 'open / done / cancelled',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_home_id` (`home_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物清单';

DROP TABLE IF EXISTS `ome_shopping_item`;
CREATE TABLE `ome_shopping_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `list_id` bigint NOT NULL COMMENT '清单编号',
  `name` varchar(64) NOT NULL COMMENT '商品名称',
  `category` varchar(64) NULL DEFAULT NULL COMMENT '分类',
  `quantity` decimal(10,2) NULL DEFAULT NULL COMMENT '数量',
  `unit` varchar(16) NULL DEFAULT NULL COMMENT '单位',
  `source` varchar(32) NULL DEFAULT NULL COMMENT 'dish / expire / user / voice',
  `checked` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否勾选',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_list_id` (`list_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物清单项';

DROP TABLE IF EXISTS `ome_order`;
CREATE TABLE `ome_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `user_id` bigint NOT NULL COMMENT '下单账号编号',
  `order_no` varchar(64) NOT NULL COMMENT '订单号',
  `platform` varchar(32) NOT NULL COMMENT '买菜平台 / 渠道',
  `channel` varchar(32) NULL DEFAULT NULL COMMENT '采购渠道',
  `external_order_id` varchar(64) NULL DEFAULT NULL COMMENT '外部订单号',
  `status` varchar(32) NOT NULL COMMENT '状态：unpaid / shipping / receiving / done / cancelled',
  `amount` decimal(10,2) NULL DEFAULT NULL COMMENT '金额',
  `freight` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '运费',
  `address_id` bigint NULL DEFAULT NULL COMMENT '收货地址',
  `payload_json` json NULL COMMENT '渠道回执',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `order_no_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `order_no`, NULL)) STORED COMMENT '未删除记录订单号唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no_active` (`order_no_active`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='买菜订单';

DROP TABLE IF EXISTS `ome_order_item`;
CREATE TABLE `ome_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `order_id` bigint NOT NULL COMMENT '订单编号',
  `name` varchar(64) NOT NULL COMMENT '商品名称',
  `spec` varchar(64) NULL DEFAULT NULL COMMENT '规格',
  `qty` int NOT NULL DEFAULT 1 COMMENT '数量',
  `price` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
  `icon` varchar(255) NULL DEFAULT NULL COMMENT '图标',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单商品';

DROP TABLE IF EXISTS `ome_product_catalog`;
CREATE TABLE `ome_product_catalog` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `category` varchar(64) NULL DEFAULT NULL COMMENT '食材分类',
  `name` varchar(64) NOT NULL COMMENT '商品名称',
  `channel` varchar(32) NOT NULL COMMENT '渠道',
  `sku` varchar(64) NULL DEFAULT NULL COMMENT 'SKU',
  `price` decimal(10,2) NULL DEFAULT NULL COMMENT '价格',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品目录';

DROP TABLE IF EXISTS `ome_coupon`;
CREATE TABLE `ome_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `user_id` bigint NOT NULL COMMENT '会员编号',
  `platform` varchar(32) NOT NULL COMMENT '适用平台',
  `title` varchar(64) NOT NULL COMMENT '券名称',
  `amount` decimal(10,2) NOT NULL COMMENT '优惠金额',
  `threshold` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '使用门槛',
  `status` varchar(16) NOT NULL DEFAULT 'unused' COMMENT 'unused / used / expired',
  `expire_date` date NULL DEFAULT NULL COMMENT '过期日期',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券';

-- ========== 场景、商业化与报表 ==========
DROP TABLE IF EXISTS `ome_subscription`;
CREATE TABLE `ome_subscription` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `device_id` bigint NULL DEFAULT NULL COMMENT '订阅设备编号（订阅按设备归属）',
  `user_id` bigint NOT NULL COMMENT '订阅开启者（首次开通/购买该订阅的账号）',
  `plan_code` varchar(32) NOT NULL COMMENT '套餐编码',
  `plan_name` varchar(64) NOT NULL COMMENT '套餐名称',
  `status` varchar(16) NOT NULL DEFAULT 'active' COMMENT 'active / expired / cancelled',
  `start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `auto_renew` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否自动续费',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备订阅';

DROP TABLE IF EXISTS `ome_subscription_item`;
CREATE TABLE `ome_subscription_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `subscription_id` bigint NOT NULL COMMENT '订阅编号',
  `feature_code` varchar(64) NOT NULL COMMENT '订阅项目编码：cloud_recog / voice_asr / recipe_gen / care / alert / expiry / report',
  `feature_name` varchar(64) NOT NULL COMMENT '订阅项目名称',
  `enabled` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否启用',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_subscription_id` (`subscription_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订阅项目';

DROP TABLE IF EXISTS `ome_entitlement`;
CREATE TABLE `ome_entitlement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `feature_code` varchar(64) NOT NULL COMMENT '权益编码：care / alert / expiry / report',
  `enabled` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否开通',
  `source` varchar(32) NULL DEFAULT NULL COMMENT 'subscription / trial / gift',
  `source_id` bigint NULL DEFAULT NULL COMMENT '来源订阅编号（source=subscription 时填写）',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `entitlement_active` varchar(110) GENERATED ALWAYS AS (IF(`deleted` = b'0', CONCAT(`home_id`, ':', `feature_code`), NULL)) STORED COMMENT '未删除记录唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_home_feature_active` (`entitlement_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订阅权益';

DROP TABLE IF EXISTS `ome_alert_event`;
CREATE TABLE `ome_alert_event` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `device_id` bigint NULL DEFAULT NULL COMMENT '设备编号',
  `type` varchar(32) NOT NULL COMMENT 'door_open_timeout / offline / abnormal_open / expire',
  `severity` varchar(16) NOT NULL DEFAULT 'info' COMMENT 'info / warn / critical',
  `payload_json` json NULL COMMENT '告警载荷',
  `status` varchar(16) NOT NULL DEFAULT 'open' COMMENT 'open / acked / closed',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_home_id` (`home_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警事件';

DROP TABLE IF EXISTS `ome_report`;
CREATE TABLE `ome_report` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `home_id` bigint NOT NULL COMMENT '家庭编号',
  `period` varchar(32) NOT NULL COMMENT '周期，如 2026-W51 / 2026-12',
  `type` varchar(16) NOT NULL COMMENT 'weekly / monthly',
  `payload_json` json NULL COMMENT '报表内容',
  `generated_at` datetime NOT NULL COMMENT '生成时间',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_home_type` (`home_id`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='周报月报';

DROP TABLE IF EXISTS `ome_waste_record`;
CREATE TABLE `ome_waste_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `belief_id` bigint NULL DEFAULT NULL COMMENT '信念编号',
  `action` varchar(32) NOT NULL COMMENT 'consumed / discarded / expired',
  `estimated_amount` decimal(10,2) NULL DEFAULT NULL COMMENT '估算金额',
  `reason` varchar(255) NULL DEFAULT NULL COMMENT '原因',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_belief_id` (`belief_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消耗与浪费流水';

DROP TABLE IF EXISTS `ome_message`;
CREATE TABLE `ome_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `user_id` bigint NOT NULL COMMENT '接收账号编号',
  `type` varchar(32) NOT NULL COMMENT '类型：device / platform / assistant / order',
  `title` varchar(128) NOT NULL COMMENT '标题',
  `summary` varchar(512) NULL DEFAULT NULL COMMENT '摘要',
  `device_id` bigint NULL DEFAULT NULL COMMENT '关联设备',
  `unread` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否未读',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户消息';

DROP TABLE IF EXISTS `ome_domain_event`;
CREATE TABLE `ome_domain_event` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `event_id` varchar(64) NOT NULL COMMENT '幂等事件号',
  `topic` varchar(64) NOT NULL COMMENT '事件主题',
  `payload_json` json NULL COMMENT '事件载荷，大文件只放引用',
  `status` varchar(16) NOT NULL DEFAULT 'published' COMMENT 'published / consumed / dlq',
  `creator` varchar(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `event_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `event_id`, NULL)) STORED COMMENT '未删除记录事件号唯一键',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_event_id_active` (`event_active`),
  KEY `idx_topic` (`topic`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='领域事件 DomainEvent';

INSERT INTO `ome_shelf_life_rule` (`category`, `storage_type`, `days`, `note`, `source`, `creator`, `updater`, `deleted`, `tenant_id`) VALUES
('leafy', 'cold', 3, '绿叶菜冷藏建议尽快食用', 'builtin', '1', '1', b'0', 1),
('dairy', 'cold', 7, '乳品开封后按包装日期优先', 'builtin', '1', '1', b'0', 1),
('meat', 'cold', 2, '鲜肉冷藏短期保存', 'builtin', '1', '1', b'0', 1),
('egg', 'cold', 21, '鸡蛋冷藏', 'builtin', '1', '1', b'0', 1);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(90000, '元点业务', '', 1, 40, 0, '/ome', 'ep:refrigerator', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90001, '家庭空间', '', 2, 1, 90000, 'home', 'ep:house', 'ome/home/index', 'OmeHome', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90002, '家庭查询', 'ome:home:query', 3, 1, 90001, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90003, '设备管理', '', 2, 2, 90000, 'device', 'ep:monitor', 'ome/device/index', 'OmeDevice', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90004, '设备查询', 'ome:device:query', 3, 1, 90003, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90005, '设备更新', 'ome:device:update', 3, 2, 90003, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90006, '库存信念', '', 2, 3, 90000, 'inventory', 'ep:food', 'ome/inventory/index', 'OmeInventory', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90007, '库存查询', 'ome:inventory:query', 3, 1, 90006, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90008, '订单管理', '', 2, 4, 90000, 'order', 'ep:list', 'ome/order/index', 'OmeOrder', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90009, '订单查询', 'ome:order:query', 3, 1, 90008, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90010, '开门会话', '', 2, 5, 90000, 'session', 'ep:video-camera', 'ome/session/index', 'OmeSession', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90011, '会话查询', 'ome:session:query', 3, 1, 90010, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90012, '澄清任务', '', 2, 6, 90000, 'clarification', 'ep:chat-dot-round', 'ome/clarification/index', 'OmeClarification', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
(90013, '澄清查询', 'ome:clarification:query', 3, 1, 90012, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET FOREIGN_KEY_CHECKS = 1;
