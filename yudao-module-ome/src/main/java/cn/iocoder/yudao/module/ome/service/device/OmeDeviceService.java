package cn.iocoder.yudao.module.ome.service.device;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDevicePageReqVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;

import java.util.List;

public interface OmeDeviceService {

    PageResult<OmeDeviceDO> getDevicePage(OmeDevicePageReqVO reqVO);

    List<OmeDeviceDO> getDeviceListByUserId(Long userId);

    OmeDeviceDO getDevice(Long id);

    Long createDevice(Long userId, AppOmeDeviceSaveReqVO reqVO);

    void updateDevice(Long userId, Long id, AppOmeDeviceSaveReqVO reqVO);

    OmeDeviceDO validateDeviceAccess(Long userId, Long deviceId);

}
