-- 元点 Ome 重构 v6：收货地址地图坐标 + 微信 openid 登录支持空手机号
-- 适用：已执行 sql/mysql/member.sql 的存量库
--
-- 口径：
--   1. member_address.latitude / longitude 保存小程序地图选点返回的经纬度，可为空（兼容旧地址）；
--   2. member_user.mobile 允许为空：个人主体小程序不支持手机号快速验证，
--      微信一键登录（openid）自动注册的账号暂无手机号，后续可在账号页绑定。

SET NAMES utf8mb4;

ALTER TABLE `member_address`
  ADD COLUMN `latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '纬度（地图选点）' AFTER `detail_address`,
  ADD COLUMN `longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '经度（地图选点）' AFTER `latitude`;

ALTER TABLE `member_user`
  MODIFY COLUMN `mobile` varchar(11) NULL DEFAULT NULL COMMENT '手机号（微信 openid 登录的账号可为空）';
