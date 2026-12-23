-- 元点 Ome 数据归属重构 v5：订阅按设备归属 + 订阅项目
-- 适用：已执行 ome.sql + ome-admin.sql + ome-refactor-v3.sql + ome-refactor-v4.sql 的存量库
--
-- 口径：
--   1. 订阅(ome_subscription) 挂靠设备(device_id)，订阅权益随设备走；
--      同一设备被多个账号添加（同一家庭/成员关系）时，每个账号都能使用该设备的订阅功能；
--   2. user_id 保留为订阅开启者（首次开通/购买该订阅的账号）；
--   3. 新增 ome_subscription_item 记录订阅项目（功能清单），每条订阅可启用/停用多个项目。

SET NAMES utf8mb4;

-- 1. 订阅增加设备字段
ALTER TABLE `ome_subscription`
  ADD COLUMN `device_id` bigint NULL DEFAULT NULL COMMENT '订阅设备编号（订阅按设备归属）' AFTER `id`,
  ADD KEY `idx_device_id` (`device_id`);

-- 2. 存量订阅回填设备：优先取开启者名下已绑定设备
UPDATE `ome_subscription` s
JOIN (
  SELECT `user_id`, MIN(`id`) AS `device_id`
  FROM `ome_device`
  WHERE `deleted` = b'0' AND `status` = 'bound' AND `user_id` IS NOT NULL
  GROUP BY `user_id`
) d ON d.`user_id` = s.`user_id`
SET s.`device_id` = d.`device_id`
WHERE s.`device_id` IS NULL AND s.`deleted` = b'0';

-- 3. 再按开启者作为户主的家庭回填设备
UPDATE `ome_subscription` s
JOIN `ome_home` h ON h.`owner_user_id` = s.`user_id` AND h.`deleted` = b'0'
JOIN (
  SELECT `home_id`, MIN(`id`) AS `device_id`
  FROM `ome_device`
  WHERE `deleted` = b'0' AND `status` = 'bound'
  GROUP BY `home_id`
) d ON d.`home_id` = h.`id`
SET s.`device_id` = d.`device_id`
WHERE s.`device_id` IS NULL AND s.`deleted` = b'0';

-- 4. 订阅项目表
CREATE TABLE IF NOT EXISTS `ome_subscription_item` (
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

-- 5. 存量订阅补齐默认订阅项目（首年含云 / 云服务年订均含完整云端功能清单）
INSERT INTO `ome_subscription_item` (`subscription_id`, `feature_code`, `feature_name`, `enabled`, `creator`, `updater`, `deleted`, `tenant_id`)
SELECT s.`id`, f.`feature_code`, f.`feature_name`, b'1', 'migration-v5', 'migration-v5', b'0', s.`tenant_id`
FROM `ome_subscription` s
JOIN (
  SELECT 'cloud_recog' AS `feature_code`, '云端识别' AS `feature_name`
  UNION ALL SELECT 'voice_asr', '语音开放句'
  UNION ALL SELECT 'recipe_gen', '菜谱生成'
  UNION ALL SELECT 'care', '亲情守护'
  UNION ALL SELECT 'alert', '异常告警'
  UNION ALL SELECT 'expiry', '临期提醒'
  UNION ALL SELECT 'report', '周报月报'
) f
WHERE s.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `ome_subscription_item` i
    WHERE i.`subscription_id` = s.`id` AND i.`deleted` = b'0'
  );
