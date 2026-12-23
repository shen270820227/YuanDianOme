-- 元点 Ome 数据模型重构迁移脚本（v1 -> v2）
-- 仅用于已部署 v1 结构的数据库迁移；全新环境直接执行 ome.sql + ome-admin.sql 即可。
-- 变更内容：
--   P0：设备解绑清空 home_id 并记录 unbind_at；序列号唯一；软删除唯一键改为仅约束未删除记录
--   P1：状态枚举统一为英文编码；补齐工单/告警/核销/管道/日志等审计字段
--   P2：剥离 *_label / *_text / display_name / candidates / 展示字段，改由服务层派生

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ========== 1. 软删除唯一键：仅约束未删除记录 ==========
ALTER TABLE `ome_home_member`
  ADD COLUMN `active_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', CONCAT(`home_id`, ':', `user_id`), NULL)) STORED COMMENT '未删除记录唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_home_user`,
  ADD UNIQUE KEY `uk_home_user_active` (`active_key`);

ALTER TABLE `ome_fridge_model`
  ADD COLUMN `sku_active` varchar(128) GENERATED ALWAYS AS (IF(`deleted` = b'0', `sku_code`, NULL)) STORED COMMENT '未删除记录唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_sku_code`,
  ADD UNIQUE KEY `uk_sku_active` (`sku_active`);

ALTER TABLE `ome_device`
  MODIFY COLUMN `home_id` bigint NULL DEFAULT NULL COMMENT '所属家庭编号；解绑后置空',
  ADD COLUMN `unbind_at` datetime NULL DEFAULT NULL COMMENT '解绑时间' AFTER `bound_at`,
  ADD COLUMN `sn_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0' AND `sn` IS NOT NULL, `sn`, NULL)) STORED COMMENT '未删除记录序列号唯一键' AFTER `tenant_id`,
  DROP INDEX `idx_sn`,
  ADD UNIQUE KEY `uk_sn_active` (`sn_active`);

ALTER TABLE `ome_device_shadow`
  ADD COLUMN `device_active` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `device_id`, NULL)) STORED COMMENT '未删除记录设备唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_device_id`,
  ADD UNIQUE KEY `uk_device_active` (`device_active`);

ALTER TABLE `ome_device_setting`
  ADD COLUMN `device_active` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `device_id`, NULL)) STORED COMMENT '未删除记录设备唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_device_id`,
  ADD UNIQUE KEY `uk_device_active` (`device_active`);

ALTER TABLE `ome_fridge_session`
  ADD COLUMN `session_no_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `session_no`, NULL)) STORED COMMENT '未删除记录会话号唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_session_no`,
  ADD UNIQUE KEY `uk_session_no_active` (`session_no_active`);

ALTER TABLE `ome_media_asset`
  ADD COLUMN `checksum_active` varchar(160) GENERATED ALWAYS AS (IF(`deleted` = b'0' AND `checksum` IS NOT NULL, CONCAT(`session_id`, ':', `checksum`), NULL)) STORED COMMENT '未删除记录唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_session_checksum`,
  ADD UNIQUE KEY `uk_session_checksum_active` (`checksum_active`);

ALTER TABLE `ome_shelf_life_rule`
  ADD COLUMN `rule_active` varchar(110) GENERATED ALWAYS AS (IF(`deleted` = b'0', CONCAT(`category`, ':', `storage_type`), NULL)) STORED COMMENT '未删除记录唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_category_storage`,
  ADD UNIQUE KEY `uk_category_storage_active` (`rule_active`);

ALTER TABLE `ome_order`
  ADD COLUMN `order_no_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `order_no`, NULL)) STORED COMMENT '未删除记录订单号唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_order_no`,
  ADD UNIQUE KEY `uk_order_no_active` (`order_no_active`);

ALTER TABLE `ome_domain_event`
  ADD COLUMN `event_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `event_id`, NULL)) STORED COMMENT '未删除记录事件号唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_event_id`,
  ADD UNIQUE KEY `uk_event_id_active` (`event_active`);

ALTER TABLE `ome_entitlement`
  ADD COLUMN `source_id` bigint NULL DEFAULT NULL COMMENT '来源订阅编号（source=subscription 时填写）' AFTER `source`,
  ADD COLUMN `entitlement_active` varchar(110) GENERATED ALWAYS AS (IF(`deleted` = b'0', CONCAT(`home_id`, ':', `feature_code`), NULL)) STORED COMMENT '未删除记录唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_home_feature`,
  ADD UNIQUE KEY `uk_home_feature_active` (`entitlement_active`);

UPDATE `ome_entitlement` e
SET e.`source_id` = (
  SELECT MIN(s.`id`) FROM `ome_subscription` s
  WHERE s.`home_id` = e.`home_id` AND s.`deleted` = b'0'
)
WHERE e.`source` = 'subscription' AND e.`source_id` IS NULL;

-- ========== 2. 设备影子：移除展示列，补充结构化遥测 ==========
ALTER TABLE `ome_device_shadow`
  ADD COLUMN `wifi_rssi` int NULL DEFAULT NULL COMMENT 'WiFi RSSI dBm' AFTER `storage_pct`,
  ADD COLUMN `lens_status` varchar(16) NULL DEFAULT NULL COMMENT '镜头洁净度：clean / slightly_dirty / dirty / unknown' AFTER `wifi_rssi`,
  MODIFY COLUMN `camera_status` varchar(16) NULL DEFAULT NULL COMMENT '摄像头状态：normal / dirty / abnormal / unknown',
  MODIFY COLUMN `mic_status` varchar(16) NULL DEFAULT NULL COMMENT '麦克风状态：normal / abnormal / unknown',
  MODIFY COLUMN `speaker_status` varchar(16) NULL DEFAULT NULL COMMENT '扬声器状态：normal / abnormal / unknown';

UPDATE `ome_device_shadow` s
JOIN `ome_device` d ON d.`id` = s.`device_id`
SET s.`wifi_rssi` = CASE d.`wifi`
  WHEN '优秀' THEN -48
  WHEN '良好' THEN -55
  WHEN '一般' THEN -68
  ELSE NULL
END
WHERE s.`wifi_rssi` IS NULL;

UPDATE `ome_device_shadow`
SET `lens_status` = CASE `camera_status`
      WHEN '正常' THEN 'clean'
      WHEN '洁净' THEN 'clean'
      WHEN '轻微油污' THEN 'slightly_dirty'
      WHEN '较重油污' THEN 'dirty'
      ELSE 'unknown'
    END,
    `camera_status` = CASE `camera_status`
      WHEN '正常' THEN 'normal'
      WHEN '洁净' THEN 'normal'
      WHEN '轻微油污' THEN 'dirty'
      WHEN '较重油污' THEN 'dirty'
      WHEN '异常' THEN 'abnormal'
      ELSE 'unknown'
    END,
    `mic_status` = CASE `mic_status`
      WHEN '正常' THEN 'normal'
      WHEN '异常' THEN 'abnormal'
      ELSE 'unknown'
    END,
    `speaker_status` = CASE `speaker_status`
      WHEN '正常' THEN 'normal'
      WHEN '异常' THEN 'abnormal'
      ELSE 'unknown'
    END;

ALTER TABLE `ome_device_shadow`
  DROP COLUMN `install_label`;

-- ========== 3. 设备主表：移除展示列 ==========
ALTER TABLE `ome_device`
  DROP COLUMN `city`,
  DROP COLUMN `wifi`,
  DROP COLUMN `lens`,
  DROP COLUMN `power_label`,
  DROP COLUMN `door_label`,
  DROP COLUMN `fridge_name`,
  DROP COLUMN `last_event_at`;

-- ========== 4. 安装自检 ==========
ALTER TABLE `ome_install_check`
  ADD COLUMN `result` varchar(16) NULL DEFAULT NULL COMMENT 'pass / fail / recheck' AFTER `result_json`;

UPDATE `ome_install_check`
SET `result` = CASE `result_label`
  WHEN '通过' THEN 'pass'
  WHEN '未通过' THEN 'fail'
  WHEN '需复检' THEN 'recheck'
  ELSE NULL
END;

ALTER TABLE `ome_install_check`
  DROP COLUMN `result_label`;

-- ========== 5. 开门会话 ==========
UPDATE `ome_fridge_session`
SET `media_status` = CASE `media_status`
  WHEN '识别后已删除' THEN 'deleted'
  WHEN '直传对象存储' THEN 'uploading'
  WHEN '未上传' THEN 'none'
  WHEN '已上传' THEN 'uploaded'
  WHEN 'none' THEN 'none'
  WHEN 'uploading' THEN 'uploading'
  WHEN 'uploaded' THEN 'uploaded'
  WHEN 'deleted' THEN 'deleted'
  ELSE `media_status`
END;

ALTER TABLE `ome_fridge_session`
  MODIFY COLUMN `media_status` varchar(16) NULL DEFAULT NULL COMMENT '媒体状态：none / uploading / uploaded / deleted',
  DROP COLUMN `observation_count`;

-- ========== 6. 识别观测 ==========
ALTER TABLE `ome_observation`
  DROP COLUMN `clip_status`,
  DROP COLUMN `display_name`;

-- ========== 7. 待确认澄清 ==========
ALTER TABLE `ome_clarification`
  ADD COLUMN `urge_count` int NOT NULL DEFAULT 0 COMMENT '催办次数' AFTER `question`,
  ADD COLUMN `last_urged_at` datetime NULL DEFAULT NULL COMMENT '最近催办时间' AFTER `urge_count`,
  ADD COLUMN `last_urged_by` bigint NULL DEFAULT NULL COMMENT '最近催办人' AFTER `last_urged_at`;

UPDATE `ome_clarification`
SET `urge_count` = 1, `last_urged_at` = `create_time`
WHERE `urged` = b'1';

ALTER TABLE `ome_clarification`
  DROP COLUMN `guess`,
  DROP COLUMN `candidates`,
  DROP COLUMN `confidence`,
  DROP COLUMN `urged`;

-- ========== 8. 语音交互 ==========
ALTER TABLE `ome_voice_interaction`
  ADD COLUMN `user_id` bigint NULL DEFAULT NULL COMMENT '发起用户编号' AFTER `session_id`,
  ADD COLUMN `result` varchar(32) NULL DEFAULT NULL COMMENT '处理结果编码' AFTER `confirmed`;

UPDATE `ome_voice_interaction`
SET `result` = CASE `result_text`
  WHEN '已写回食材状态' THEN 'written_back'
  WHEN '等待口头确认' THEN 'awaiting_confirm'
  WHEN '已播报库存' THEN 'broadcast'
  WHEN '已播报' THEN 'broadcast'
  WHEN '已更新清单' THEN 'list_updated'
  WHEN '配额降级' THEN 'quota_degraded'
  WHEN '已下发指令' THEN 'command_sent'
  WHEN '拒绝删除' THEN 'delete_denied'
  WHEN '超时兜底' THEN 'timeout_fallback'
  ELSE 'failed'
END;

ALTER TABLE `ome_voice_interaction`
  DROP COLUMN `confirm_text`,
  DROP COLUMN `result_text`;

-- ========== 9. 订单 ==========
ALTER TABLE `ome_order`
  ADD COLUMN `verified_at` datetime NULL DEFAULT NULL COMMENT '核销时间' AFTER `verify_status`,
  ADD COLUMN `verified_by` bigint NULL DEFAULT NULL COMMENT '核销人' AFTER `verified_at`;

UPDATE `ome_order`
SET `jump_status` = CASE `jump_status`
      WHEN '待跳转' THEN 'pending'
      WHEN '已跳转' THEN 'done'
      WHEN '已取消' THEN 'cancelled'
      ELSE COALESCE(`jump_status`, 'pending')
    END,
    `verify_status` = CASE `verify_status`
      WHEN '未核销' THEN 'unverified'
      WHEN '待到货' THEN 'pending_arrival'
      WHEN '待发货' THEN 'pending_ship'
      WHEN '已核销' THEN 'verified'
      ELSE COALESCE(`verify_status`, 'unverified')
    END;

ALTER TABLE `ome_order`
  DROP COLUMN `items_text`,
  MODIFY COLUMN `jump_status` varchar(32) NOT NULL DEFAULT 'pending' COMMENT '跳转状态：pending / done / cancelled',
  MODIFY COLUMN `verify_status` varchar(32) NOT NULL DEFAULT 'unverified' COMMENT '核销状态：unverified / pending_arrival / pending_ship / verified';

-- ========== 10. 订阅 ==========
ALTER TABLE `ome_subscription`
  ADD COLUMN `price` decimal(10,2) NULL DEFAULT NULL COMMENT '订阅价格（元）' AFTER `auto_renew`,
  ADD COLUMN `billing_cycle` varchar(16) NOT NULL DEFAULT 'none' COMMENT '计费周期：year / month / none' AFTER `price`;

UPDATE `ome_subscription`
SET `price` = CASE
      WHEN `price_text` LIKE '%元%' THEN CAST(SUBSTRING_INDEX(TRIM(`price_text`), ' ', 1) AS DECIMAL(10,2))
      ELSE NULL
    END,
    `billing_cycle` = CASE
      WHEN `price_text` LIKE '%年%' THEN 'year'
      WHEN `price_text` LIKE '%月%' THEN 'month'
      ELSE 'none'
    END;

ALTER TABLE `ome_subscription`
  DROP COLUMN `price_text`;

-- ========== 11. 告警事件 ==========
ALTER TABLE `ome_alert_event`
  ADD COLUMN `acked_at` datetime NULL DEFAULT NULL COMMENT '确认时间' AFTER `payload_json`,
  ADD COLUMN `acked_by` bigint NULL DEFAULT NULL COMMENT '确认人' AFTER `acked_at`,
  ADD COLUMN `closed_at` datetime NULL DEFAULT NULL COMMENT '关闭时间' AFTER `acked_by`,
  ADD COLUMN `closed_by` bigint NULL DEFAULT NULL COMMENT '关闭人' AFTER `closed_at`;

UPDATE `ome_alert_event`
SET `payload_json` = JSON_SET(COALESCE(`payload_json`, JSON_OBJECT()), '$.detail', `detail`)
WHERE `detail` IS NOT NULL AND `detail` <> '';

UPDATE `ome_alert_event`
SET `closed_at` = `create_time`
WHERE `status` = 'closed' AND `closed_at` IS NULL;

ALTER TABLE `ome_alert_event`
  DROP COLUMN `detail`;

-- ========== 12. 纠错回流 ==========
ALTER TABLE `ome_correction`
  ADD COLUMN `user_id` bigint NULL DEFAULT NULL COMMENT '提交用户编号' AFTER `home_id`,
  ADD COLUMN `observation_id` bigint NULL DEFAULT NULL COMMENT '关联识别观测编号' AFTER `user_id`,
  ADD COLUMN `belief_id` bigint NULL DEFAULT NULL COMMENT '关联食材库存编号' AFTER `observation_id`,
  ADD COLUMN `audited_by` bigint NULL DEFAULT NULL COMMENT '审核人' AFTER `used_status`,
  ADD COLUMN `audited_at` datetime NULL DEFAULT NULL COMMENT '审核时间' AFTER `audited_by`,
  ADD COLUMN `correction_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `correction_no`, NULL)) STORED COMMENT '未删除记录纠错号唯一键' AFTER `tenant_id`;

UPDATE `ome_correction`
SET `used_status` = CASE `used_status`
      WHEN '待审核' THEN 'pending'
      WHEN '已回流训练集' THEN 'adopted'
      ELSE COALESCE(`used_status`, 'pending')
    END,
    `source` = CASE `source`
      WHEN '用户点选确认' THEN 'user'
      WHEN '运营修正' THEN 'ops'
      WHEN '语音纠错' THEN 'voice'
      ELSE `source`
    END;

ALTER TABLE `ome_correction`
  MODIFY COLUMN `used_status` varchar(16) NOT NULL DEFAULT 'pending' COMMENT '回流状态：pending / adopted',
  DROP INDEX `uk_correction_no`,
  ADD UNIQUE KEY `uk_correction_no_active` (`correction_active`);

-- ========== 13. 云配额 ==========
ALTER TABLE `ome_cloud_quota`
  ADD COLUMN `quota_active` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', CONCAT(`home_id`, ':', `period`), NULL)) STORED COMMENT '未删除记录唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_home_period`,
  ADD UNIQUE KEY `uk_home_period_active` (`quota_active`);

-- ========== 14. 固件 ==========
ALTER TABLE `ome_firmware`
  ADD COLUMN `coverage_pct` int NULL DEFAULT NULL COMMENT '灰度覆盖率百分比（0-100）' AFTER `note`,
  ADD COLUMN `version_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `version`, NULL)) STORED COMMENT '未删除记录版本唯一键' AFTER `tenant_id`;

UPDATE `ome_firmware`
SET `coverage_pct` = CAST(REPLACE(`coverage`, '%', '') AS UNSIGNED),
    `status` = CASE `status`
      WHEN '灰度中' THEN 'gray'
      WHEN '已全量' THEN 'full'
      ELSE `status`
    END;

ALTER TABLE `ome_firmware`
  DROP COLUMN `coverage`,
  MODIFY COLUMN `status` varchar(16) NOT NULL DEFAULT 'gray' COMMENT '状态：gray / full',
  DROP INDEX `uk_version`,
  ADD UNIQUE KEY `uk_version_active` (`version_active`);

-- ========== 15. 售后工单 ==========
ALTER TABLE `ome_ticket`
  ADD COLUMN `reporter_user_id` bigint NULL DEFAULT NULL COMMENT '提单用户编号' AFTER `home_id`,
  ADD COLUMN `assignee` varchar(64) NULL DEFAULT NULL COMMENT '处理人' AFTER `status`,
  ADD COLUMN `resolved_at` datetime NULL DEFAULT NULL COMMENT '解决时间' AFTER `assignee`,
  ADD COLUMN `resolution` varchar(255) NULL DEFAULT NULL COMMENT '处理结论' AFTER `resolved_at`,
  ADD COLUMN `ticket_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `ticket_no`, NULL)) STORED COMMENT '未删除记录工单号唯一键' AFTER `tenant_id`;

UPDATE `ome_ticket` t
JOIN `ome_home` h ON h.`id` = t.`home_id`
SET t.`reporter_user_id` = h.`owner_user_id`
WHERE t.`reporter_user_id` IS NULL;

UPDATE `ome_ticket`
SET `status` = CASE `status`
      WHEN '待处理' THEN 'open'
      WHEN '处理中' THEN 'processing'
      WHEN '已完成' THEN 'done'
      ELSE COALESCE(`status`, 'open')
    END;

ALTER TABLE `ome_ticket`
  MODIFY COLUMN `status` varchar(16) NOT NULL DEFAULT 'open' COMMENT '状态：open / processing / done',
  DROP INDEX `uk_ticket_no`,
  ADD UNIQUE KEY `uk_ticket_no_active` (`ticket_active`);

-- ========== 16. 隐私审计 ==========
ALTER TABLE `ome_privacy_audit`
  ADD COLUMN `target_type` varchar(32) NOT NULL DEFAULT '' COMMENT '对象类型：session / device / user / home / console' AFTER `action`,
  ADD COLUMN `target_id` varchar(64) NULL DEFAULT NULL COMMENT '对象标识' AFTER `target_type`,
  ADD COLUMN `actor_id` bigint NULL DEFAULT NULL COMMENT '操作人编号' AFTER `target_id`,
  ADD COLUMN `ip` varchar(64) NULL DEFAULT NULL COMMENT '客户端 IP' AFTER `actor_id`,
  ADD COLUMN `audit_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `audit_no`, NULL)) STORED COMMENT '未删除记录审计号唯一键' AFTER `tenant_id`;

UPDATE `ome_privacy_audit`
SET `target_type` = CASE
      WHEN `target` LIKE '%SES%' THEN 'session'
      WHEN `target` LIKE '%DEV%' THEN 'device'
      ELSE 'console'
    END,
    `target_id` = CASE
      WHEN `target` LIKE '%SES%' OR `target` LIKE '%DEV%' THEN `target`
      ELSE NULL
    END;

ALTER TABLE `ome_privacy_audit`
  MODIFY COLUMN `target_type` varchar(32) NOT NULL COMMENT '对象类型：session / device / user / home / console',
  DROP COLUMN `target`,
  DROP INDEX `uk_audit_no`,
  ADD UNIQUE KEY `uk_audit_no_active` (`audit_active`);

-- ========== 17. 运营操作日志 ==========
ALTER TABLE `ome_ops_log`
  ADD COLUMN `actor_id` bigint NULL DEFAULT NULL COMMENT '操作人编号' AFTER `actor`,
  ADD COLUMN `result` varchar(16) NOT NULL DEFAULT 'success' COMMENT 'success / fail' AFTER `detail`,
  ADD COLUMN `ip` varchar(64) NULL DEFAULT NULL COMMENT '客户端 IP' AFTER `result`;

-- ========== 18. 用户应用设置 ==========
ALTER TABLE `ome_user_setting`
  ADD COLUMN `user_active` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `user_id`, NULL)) STORED COMMENT '未删除记录用户唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_user_id`,
  ADD UNIQUE KEY `uk_user_active` (`user_active`);

-- ========== 19. 识别管道 ==========
ALTER TABLE `ome_pipeline_job`
  ADD COLUMN `duration_ms` int NULL DEFAULT NULL COMMENT '处理耗时（毫秒）' AFTER `model_version`,
  ADD COLUMN `started_at` datetime NULL DEFAULT NULL COMMENT '开始时间' AFTER `duration_ms`,
  ADD COLUMN `finished_at` datetime NULL DEFAULT NULL COMMENT '完成时间' AFTER `started_at`,
  ADD COLUMN `attempts` int NOT NULL DEFAULT 0 COMMENT '已尝试次数' AFTER `finished_at`,
  ADD COLUMN `error_code` varchar(64) NULL DEFAULT NULL COMMENT '失败错误码' AFTER `attempts`,
  ADD COLUMN `job_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `job_no`, NULL)) STORED COMMENT '未删除记录任务号唯一键' AFTER `tenant_id`;

UPDATE `ome_pipeline_job`
SET `stage` = CASE `stage`
      WHEN '格式校验' THEN 'format_check'
      WHEN '抽帧' THEN 'frame_extract'
      WHEN '目标检测' THEN 'detect'
      WHEN '分类与包装识别' THEN 'classify'
      WHEN '跨帧融合' THEN 'frame_fusion'
      WHEN '状态对比' THEN 'state_diff'
      WHEN '等待媒体上传' THEN 'media_upload'
      WHEN '媒体上传' THEN 'media_upload'
      WHEN '等待重试' THEN 'wait_retry'
      ELSE `stage`
    END,
    `status` = CASE `status`
      WHEN '排队中' THEN 'queued'
      WHEN '处理中' THEN 'processing'
      WHEN '已完成' THEN 'done'
      WHEN '失败待重试' THEN 'retry'
      WHEN '失败' THEN 'failed'
      ELSE `status`
    END,
    `duration_ms` = CASE
      WHEN `cost_text` REGEXP '^[0-9]+(\\.[0-9]+)? ?秒$' THEN ROUND(CAST(SUBSTRING_INDEX(TRIM(`cost_text`), ' ', 1) AS DECIMAL(10,2)) * 1000)
      ELSE NULL
    END,
    `attempts` = CASE WHEN `status` IN ('失败待重试', 'retry', '失败', 'failed') THEN 1 ELSE `attempts` END,
    `error_code` = CASE WHEN `cost_text` IN ('超时', 'timeout') OR `status` IN ('失败待重试', 'retry') THEN 'timeout' ELSE `error_code` END;

ALTER TABLE `ome_pipeline_job`
  DROP COLUMN `cost_text`,
  MODIFY COLUMN `stage` varchar(64) NOT NULL COMMENT '当前阶段编码：format_check / frame_extract / detect / classify / frame_fusion / state_diff',
  MODIFY COLUMN `status` varchar(16) NOT NULL DEFAULT 'queued' COMMENT '状态：queued / processing / done / retry / failed',
  DROP INDEX `uk_job_no`,
  ADD UNIQUE KEY `uk_job_no_active` (`job_active`);

ALTER TABLE `ome_pipeline_dlq`
  ADD COLUMN `error_code` varchar(64) NULL DEFAULT NULL COMMENT '失败错误码' AFTER `reason`,
  ADD COLUMN `last_retry_at` datetime NULL DEFAULT NULL COMMENT '最近重试时间' AFTER `retry_count`,
  ADD COLUMN `dlq_active` varchar(32) GENERATED ALWAYS AS (IF(`deleted` = b'0', `dlq_no`, NULL)) STORED COMMENT '未删除记录死信号唯一键' AFTER `tenant_id`,
  DROP INDEX `uk_dlq_no`,
  ADD UNIQUE KEY `uk_dlq_no_active` (`dlq_active`);

ALTER TABLE `ome_pipeline_stage`
  ADD COLUMN `code` varchar(64) NULL DEFAULT NULL COMMENT '阶段编码' AFTER `id`;

UPDATE `ome_pipeline_stage`
SET `code` = CASE `name`
  WHEN '格式校验' THEN 'format_check'
  WHEN '抽帧' THEN 'frame_extract'
  WHEN '目标检测' THEN 'detect'
  WHEN '分类与包装识别' THEN 'classify'
  WHEN '跨帧融合' THEN 'frame_fusion'
  WHEN '状态对比' THEN 'state_diff'
  ELSE CONCAT('stage_', `id`)
END;

ALTER TABLE `ome_pipeline_stage`
  MODIFY COLUMN `code` varchar(64) NOT NULL COMMENT '阶段编码';

SET FOREIGN_KEY_CHECKS = 1;
