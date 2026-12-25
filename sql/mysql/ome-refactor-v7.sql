-- 元点 Ome 重构 v7：设备 AP 配网信息记录
-- 适用：已执行 ome.sql 及后续重构脚本的存量库
--
-- 口径：
--   1. ome_device 记录设备配网后接入的家庭 WiFi 名称与配网状态；
--   2. 小程序扫描硬件热点并完成 AP 配网后，添加设备时一并写入 sn / wifi_ssid / provision_status。

SET NAMES utf8mb4;

ALTER TABLE `ome_device`
  ADD COLUMN `wifi_ssid` varchar(64) NULL DEFAULT NULL COMMENT '配网接入的 WiFi 名称' AFTER `room`,
  ADD COLUMN `provision_status` varchar(16) NOT NULL DEFAULT 'unprovisioned' COMMENT '配网状态：unprovisioned / provisioned' AFTER `wifi_ssid`;
