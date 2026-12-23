package cn.iocoder.yudao.module.ome.service.guard;

import cn.iocoder.yudao.module.ome.dal.dataobject.guard.OmeAlertEventDO;

import java.util.Map;

/**
 * 设备/安全告警 Service，供设备事件接入、运营后台等场景统一产生和关闭告警。
 */
public interface OmeAlertService {

    /**
     * 产生告警；同一设备同类型已存在未关闭告警时直接复用，避免重复告警。
     *
     * @param homeId   家庭编号
     * @param deviceId 设备编号
     * @param type     告警类型：door_open_timeout / offline / lens_dirty / abnormal_open / expire
     * @param severity 级别：info / warn / critical
     * @param detail   告警说明
     * @param payload  附加载荷
     * @return 告警事件
     */
    OmeAlertEventDO raiseAlert(Long homeId, Long deviceId, String type, String severity,
                               String detail, Map<String, Object> payload);

    /**
     * 关闭指定设备指定类型的未关闭告警
     *
     * @return 关闭数量
     */
    int closeOpenAlerts(Long deviceId, String type);
}
