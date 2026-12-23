-- 元点 Ome 数据归属重构 v4：清理可从父实体派生的冗余 home_id
-- 适用：已执行 ome.sql + ome-admin.sql + ome-refactor-v3.sql 的存量库
--
-- 口径：
--   1. 观测(ome_observation)、待确认(ome_clarification)、浪费流水(ome_waste_record)
--      属于会话/信念的从属明细，家庭归属可由 session_id / belief_id / device_id 派生；
--   2. 订阅(ome_subscription) 是购买账号的财务合同，用 user_id 归属，不再绑定 home_id；
--   3. 设备、会话、库存信念、待确认待办查询、告警、报表、购物清单、云配额、家庭权益
--      属于家庭共享/硬件上下文实体，保留 home_id。

SET NAMES utf8mb4;

-- 1. 观测：home_id 由 session_id -> ome_fridge_session.home_id 派生
ALTER TABLE `ome_observation`
  DROP INDEX `idx_home_id`,
  DROP COLUMN `home_id`;

-- 2. 待确认：home_id 由 session_id / belief_id / device_id 派生
ALTER TABLE `ome_clarification`
  DROP INDEX `idx_home_status`,
  DROP COLUMN `home_id`,
  ADD KEY `idx_session_id` (`session_id`),
  ADD KEY `idx_status` (`status`);

-- 3. 订阅：属于购买账号，去除 home_id
ALTER TABLE `ome_subscription`
  DROP INDEX `idx_home_id`,
  DROP COLUMN `home_id`;

-- 4. 浪费流水：home_id 由 belief_id -> ome_inventory_belief.home_id 派生
ALTER TABLE `ome_waste_record`
  DROP INDEX `idx_home_id`,
  DROP COLUMN `home_id`,
  ADD KEY `idx_belief_id` (`belief_id`);
