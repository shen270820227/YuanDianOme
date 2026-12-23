package cn.iocoder.yudao.module.ome.service.device;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDevicePageReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDeviceRespVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;

import java.util.List;

public interface OmeDeviceService {

    PageResult<OmeDeviceDO> getDevicePage(OmeDevicePageReqVO reqVO);

    List<OmeDeviceDO> getDeviceListByUserId(Long userId);

    OmeDeviceDO getDevice(Long id);

    Long createDevice(Long userId, AppOmeDeviceSaveReqVO reqVO);

    void updateDevice(Long userId, Long id, AppOmeDeviceSaveReqVO reqVO);

    void unbindDevice(Long userId, Long id);

    OmeDeviceDO validateDeviceAccess(Long userId, Long deviceId);

    /** 将设备 DO 转为兼容旧客户端的展示 VO（展示字段由影子/型号/家庭/会话动态派生） */
    OmeDeviceRespVO toDeviceRespVO(OmeDeviceDO device);

}
