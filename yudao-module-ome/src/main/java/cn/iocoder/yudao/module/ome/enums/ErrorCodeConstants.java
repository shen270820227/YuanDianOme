package cn.iocoder.yudao.module.ome.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Ome 错误码枚举类
 *
 * ome 系统，使用 1-020-000-000 段
 */
public interface ErrorCodeConstants {

    ErrorCode HOME_NOT_EXISTS = new ErrorCode(1_020_000_000, "家庭空间不存在");
    ErrorCode HOME_FORBIDDEN = new ErrorCode(1_020_000_001, "无权访问该家庭空间");
    ErrorCode HOME_NAME_EXISTS = new ErrorCode(1_020_000_002, "家庭名称已存在");

    ErrorCode DEVICE_NOT_EXISTS = new ErrorCode(1_020_001_000, "设备不存在");
    ErrorCode DEVICE_FORBIDDEN = new ErrorCode(1_020_001_001, "无权访问该设备");
    ErrorCode DEVICE_INGEST_UNAUTHORIZED = new ErrorCode(1_020_001_002, "设备接入密钥无效");
    ErrorCode HOME_ALREADY_HAS_DEVICE = new ErrorCode(1_020_001_003, "该家庭已绑定设备，一个家庭只能绑定一个设备");
    ErrorCode DEVICE_SN_EXISTS = new ErrorCode(1_020_001_004, "设备序列号已存在");
    ErrorCode DEVICE_RELEASED = new ErrorCode(1_020_001_005, "设备已解绑，请重新配网");
    ErrorCode DEVICE_SN_ALREADY_BOUND = new ErrorCode(1_020_001_006, "该设备已绑定，请先解绑后再添加");

    ErrorCode FRIDGE_MODEL_NOT_EXISTS = new ErrorCode(1_020_002_001, "冰箱型号不存在");

    ErrorCode ORDER_NOT_EXISTS = new ErrorCode(1_020_003_000, "订单不存在");

    ErrorCode SESSION_NOT_EXISTS = new ErrorCode(1_020_004_000, "开门会话不存在");
    ErrorCode SESSION_ZONE_UNSUPPORTED = new ErrorCode(1_020_004_001, "冷冻区不采集、不识别");

    ErrorCode MEDIA_NOT_EXISTS = new ErrorCode(1_020_005_000, "媒体资产不存在");
    ErrorCode MEDIA_CHECKSUM_REQUIRED = new ErrorCode(1_020_005_001, "媒体校验和不能为空");
    ErrorCode MEDIA_PRESIGN_FAILED = new ErrorCode(1_020_005_002, "媒体上传地址签发失败");

    ErrorCode INVENTORY_NOT_EXISTS = new ErrorCode(1_020_006_000, "库存信念不存在");

    ErrorCode CLARIFICATION_NOT_EXISTS = new ErrorCode(1_020_007_000, "澄清任务不存在");
    ErrorCode CLARIFICATION_ALREADY_ANSWERED = new ErrorCode(1_020_007_001, "澄清任务已处理");

    ErrorCode ALERT_NOT_EXISTS = new ErrorCode(1_020_008_000, "设备告警不存在");
    ErrorCode CORRECTION_NOT_EXISTS = new ErrorCode(1_020_008_001, "纠错记录不存在");
    ErrorCode TICKET_NOT_EXISTS = new ErrorCode(1_020_008_002, "售后工单不存在");
    ErrorCode FIRMWARE_NOT_EXISTS = new ErrorCode(1_020_008_003, "固件版本不存在");
    ErrorCode PIPELINE_JOB_NOT_EXISTS = new ErrorCode(1_020_008_004, "识别任务不存在");
    ErrorCode PIPELINE_DLQ_NOT_EXISTS = new ErrorCode(1_020_008_005, "死信任务不存在");
    ErrorCode SUBSCRIPTION_NOT_EXISTS = new ErrorCode(1_020_008_006, "订阅不存在");

    ErrorCode ADMIN_ROLE_NOT_EXISTS = new ErrorCode(1_020_009_000, "角色不存在");
    ErrorCode ADMIN_ROLE_PROTECTED = new ErrorCode(1_020_009_001, "内置角色不允许在运营后台修改");
    ErrorCode ADMIN_ROLE_IN_USE = new ErrorCode(1_020_009_002, "角色仍被账号使用，请先调整账号角色");
    ErrorCode ADMIN_ROLE_NOT_ASSIGNABLE = new ErrorCode(1_020_009_003, "包含不可分配的角色");
    ErrorCode ADMIN_STAFF_NOT_EXISTS = new ErrorCode(1_020_009_004, "运营账号不存在");
    ErrorCode ADMIN_STAFF_PROTECTED = new ErrorCode(1_020_009_005, "超级管理员账号不允许在此修改或删除");
    ErrorCode ADMIN_STAFF_SELF_PROTECTED = new ErrorCode(1_020_009_006, "不能停用或删除当前登录账号");
}
