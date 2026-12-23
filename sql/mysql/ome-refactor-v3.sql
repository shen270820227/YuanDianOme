-- 元点 Ome 数据归属重构 v3：账号级数据去 home_id，所有归属显式记录 user_id
-- 适用：已执行 ome.sql + ome-admin.sql + ome-refactor-v2.sql 的存量库
--
-- 口径：
--   1. 家庭空间(ome_home)只承载家庭共享/硬件上下文数据（设备、会话、识别、库存、告警、配额等）；
--   2. 订单、消息、语音、纠错、工单属于账号行为，统一用 user_id 归属，不再冗余 home_id；
--   3. 设备、购物清单补充 user_id，运营后台展示账号时同时展示用户 ID。

SET NAMES utf8mb4;

-- ========== 1. 设备补充所属账号 user_id ==========
ALTER TABLE `ome_device`
  ADD COLUMN `user_id` bigint NULL DEFAULT NULL COMMENT '所属账号编号（绑定账号）；解绑后置空' AFTER `home_id`,
  ADD KEY `idx_user_id` (`user_id`);

UPDATE `ome_device` d
JOIN `ome_home` h ON h.`id` = d.`home_id`
SET d.`user_id` = h.`owner_user_id`
WHERE d.`user_id` IS NULL AND d.`home_id` IS NOT NULL;

-- ========== 2. 购物清单补充创建账号 user_id ==========
ALTER TABLE `ome_shopping_list`
  ADD COLUMN `user_id` bigint NULL DEFAULT NULL COMMENT '创建账号编号' AFTER `home_id`,
  ADD KEY `idx_user_id` (`user_id`);

UPDATE `ome_shopping_list` s
JOIN `ome_home` h ON h.`id` = s.`home_id`
SET s.`user_id` = h.`owner_user_id`
WHERE s.`user_id` IS NULL;

UPDATE `ome_shopping_list` s
SET s.`user_id` = (SELECT MIN(m.`user_id`) FROM `ome_home_member` m WHERE m.`home_id` = s.`home_id` AND m.`deleted` = b'0')
WHERE s.`user_id` IS NULL;

ALTER TABLE `ome_shopping_list`
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '创建账号编号';

-- ========== 3. 订单 / 消息 / 语音 / 纠错 / 工单 / 管道任务去 home_id ==========

-- 订单：user_id 已存在，直接去除 home_id
ALTER TABLE `ome_order` DROP COLUMN `home_id`;

-- 消息：user_id 已存在，去除关联家庭
ALTER TABLE `ome_message` DROP COLUMN `home_id`;

-- 语音交互：先补齐缺失的 user_id（回退到家庭户主），再去除 home_id
UPDATE `ome_voice_interaction` v
JOIN `ome_home` h ON h.`id` = v.`home_id`
SET v.`user_id` = h.`owner_user_id`
WHERE v.`user_id` IS NULL AND v.`home_id` IS NOT NULL;

ALTER TABLE `ome_voice_interaction`
  DROP INDEX `idx_home_id`,
  DROP COLUMN `home_id`;

-- 纠错：user_id 回填后改为非空，去除 home_id
UPDATE `ome_correction` c
JOIN `ome_home` h ON h.`id` = c.`home_id`
SET c.`user_id` = h.`owner_user_id`
WHERE c.`user_id` IS NULL AND c.`home_id` IS NOT NULL;

UPDATE `ome_correction` c
JOIN `ome_observation` o ON o.`id` = c.`observation_id`
JOIN `ome_home` h ON h.`id` = o.`home_id`
SET c.`user_id` = h.`owner_user_id`
WHERE c.`user_id` IS NULL;

UPDATE `ome_correction` c
JOIN `ome_inventory_belief` b ON b.`id` = c.`belief_id`
JOIN `ome_home` h ON h.`id` = b.`home_id`
SET c.`user_id` = h.`owner_user_id`
WHERE c.`user_id` IS NULL;

-- 仍无法归属的兜底挂到 0 号账号，避免 NOT NULL 约束失败
UPDATE `ome_correction` SET `user_id` = 0 WHERE `user_id` IS NULL;

ALTER TABLE `ome_correction`
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '提交账号编号',
  ADD KEY `idx_user_id` (`user_id`),
  DROP COLUMN `home_id`;

-- 工单：新增关联设备，reporter_user_id 收敛为 user_id，去除 home_id
ALTER TABLE `ome_ticket`
  ADD COLUMN `device_id` bigint NULL DEFAULT NULL COMMENT '关联设备编号' AFTER `ticket_no`;

UPDATE `ome_ticket` t
JOIN (
  SELECT `home_id`, MIN(`id`) AS device_id
  FROM `ome_device`
  WHERE `home_id` IS NOT NULL AND `deleted` = b'0'
  GROUP BY `home_id`
) d ON d.`home_id` = t.`home_id`
SET t.`device_id` = d.`device_id`
WHERE t.`device_id` IS NULL;

UPDATE `ome_ticket` t
JOIN `ome_home` h ON h.`id` = t.`home_id`
SET t.`reporter_user_id` = h.`owner_user_id`
WHERE t.`reporter_user_id` IS NULL;

UPDATE `ome_ticket` SET `reporter_user_id` = 0 WHERE `reporter_user_id` IS NULL;

ALTER TABLE `ome_ticket`
  CHANGE COLUMN `reporter_user_id` `user_id` bigint NOT NULL COMMENT '提单账号编号',
  ADD KEY `idx_user_id` (`user_id`),
  ADD KEY `idx_device_id` (`device_id`),
  DROP COLUMN `home_id`;

-- 识别管道任务/死信：会话已承载设备与家庭信息，去除冗余 home_id
ALTER TABLE `ome_pipeline_job` DROP COLUMN `home_id`;
ALTER TABLE `ome_pipeline_dlq` DROP COLUMN `home_id`;

SET FOREIGN_KEY_CHECKS = 1;
