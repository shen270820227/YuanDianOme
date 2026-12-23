package cn.iocoder.yudao.module.ome.enums;

/**
 * 元点 Ome 运营后台权限标识常量
 *
 * 权限菜单树根编号为 {@link #MENU_ROOT_ID}，由 sql/mysql/ome-admin.sql 初始化，
 * 后端接口通过 @PreAuthorize("@ss.hasPermission(...)") 校验，前端按 permissions 集合控制菜单和按钮显隐。
 */
public interface OmeAdminPermissions {

    /**
     * 运营后台权限菜单树根编号
     */
    long MENU_ROOT_ID = 90100L;

    // ========== 内置角色编码 ==========

    String ROLE_OPERATOR = "ome_operator";
    String ROLE_SUPPORT = "ome_support";
    String ROLE_DEVICE_OPS = "ome_device_ops";

    // ========== 页面查询权限 ==========

    String DASHBOARD_QUERY = "ome:admin:dashboard:query";
    String DEVICE_QUERY = "ome:admin:device:query";
    String SHADOW_QUERY = "ome:admin:shadow:query";
    String ALERT_QUERY = "ome:admin:alert:query";
    String OTA_QUERY = "ome:admin:ota:query";
    String USER_QUERY = "ome:admin:user:query";
    String HOME_QUERY = "ome:admin:home:query";
    String SESSION_QUERY = "ome:admin:session:query";
    String EVENT_QUERY = "ome:admin:event:query";
    String CLARIFICATION_QUERY = "ome:admin:clarification:query";
    String BELIEF_QUERY = "ome:admin:belief:query";
    String VOICE_QUERY = "ome:admin:voice:query";
    String CORRECTION_QUERY = "ome:admin:correction:query";
    String QUOTA_QUERY = "ome:admin:quota:query";
    String PIPELINE_QUERY = "ome:admin:pipeline:query";
    String SUBSCRIPTION_QUERY = "ome:admin:subscription:query";
    String ORDER_QUERY = "ome:admin:order:query";
    String TICKET_QUERY = "ome:admin:ticket:query";
    String PRIVACY_QUERY = "ome:admin:privacy:query";
    String STAFF_QUERY = "ome:admin:staff:query";
    String ROLE_QUERY = "ome:admin:role:query";
    String LOG_QUERY = "ome:admin:log:query";
    String SETTING_QUERY = "ome:admin:setting:query";

    // ========== 操作权限 ==========

    String DEVICE_UPDATE = "ome:admin:device:update";
    String DEVICE_DELETE = "ome:admin:device:delete";
    String ALERT_UPDATE = "ome:admin:alert:update";
    String OTA_UPDATE = "ome:admin:ota:update";
    String USER_UPDATE = "ome:admin:user:update";
    String USER_DELETE = "ome:admin:user:delete";
    String SESSION_UPDATE = "ome:admin:session:update";
    String CLARIFICATION_UPDATE = "ome:admin:clarification:update";
    String CORRECTION_UPDATE = "ome:admin:correction:update";
    String PIPELINE_UPDATE = "ome:admin:pipeline:update";
    String SUBSCRIPTION_UPDATE = "ome:admin:subscription:update";
    String ORDER_UPDATE = "ome:admin:order:update";
    String TICKET_UPDATE = "ome:admin:ticket:update";
    String STAFF_UPDATE = "ome:admin:staff:update";
    String STAFF_DELETE = "ome:admin:staff:delete";
    String ROLE_CREATE = "ome:admin:role:create";
    String ROLE_UPDATE = "ome:admin:role:update";
    String ROLE_DELETE = "ome:admin:role:delete";
    String SETTING_UPDATE = "ome:admin:setting:update";

    /**
     * 运营台所有页面查询权限的 SpEL 参数列表（供快照接口 hasAnyPermissions 使用）
     */
    String PAGE_QUERY_EXPRESSION = "'" + DASHBOARD_QUERY + "', '"
            + DEVICE_QUERY + "', '"
            + SHADOW_QUERY + "', '"
            + ALERT_QUERY + "', '"
            + OTA_QUERY + "', '"
            + USER_QUERY + "', '"
            + HOME_QUERY + "', '"
            + SESSION_QUERY + "', '"
            + EVENT_QUERY + "', '"
            + CLARIFICATION_QUERY + "', '"
            + BELIEF_QUERY + "', '"
            + VOICE_QUERY + "', '"
            + CORRECTION_QUERY + "', '"
            + QUOTA_QUERY + "', '"
            + PIPELINE_QUERY + "', '"
            + SUBSCRIPTION_QUERY + "', '"
            + ORDER_QUERY + "', '"
            + TICKET_QUERY + "', '"
            + PRIVACY_QUERY + "', '"
            + STAFF_QUERY + "', '"
            + ROLE_QUERY + "', '"
            + LOG_QUERY + "', '"
            + SETTING_QUERY + "'";

}
