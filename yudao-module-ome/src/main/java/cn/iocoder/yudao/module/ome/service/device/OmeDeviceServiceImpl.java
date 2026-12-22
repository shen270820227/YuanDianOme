package cn.iocoder.yudao.module.ome.service.device;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDevicePageReqVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.fridge.OmeFridgeModelDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.fridge.OmeFridgeModelMapper;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;

import java.time.LocalDateTime;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_NOT_EXISTS;

@Service
@Validated
public class OmeDeviceServiceImpl implements OmeDeviceService {

    @Resource
    private OmeDeviceMapper deviceMapper;
    @Resource
    private OmeFridgeModelMapper fridgeModelMapper;
    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeDeviceShadowService shadowService;

    @Override
    public PageResult<OmeDeviceDO> getDevicePage(OmeDevicePageReqVO reqVO) {
        return deviceMapper.selectPage(reqVO);
    }

    @Override
    public List<OmeDeviceDO> getDeviceListByUserId(Long userId) {
        List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
        if (CollUtil.isEmpty(homes)) {
            return Collections.emptyList();
        }
        return deviceMapper.selectListByHomeIds(convertList(homes, OmeHomeDO::getId));
    }

    @Override
    public OmeDeviceDO getDevice(Long id) {
        return deviceMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDevice(Long userId, AppOmeDeviceSaveReqVO reqVO) {
        OmeHomeDO home = homeService.getOrCreateDefaultHome(userId, reqVO.getHomeName());
        boolean fridge = Boolean.TRUE.equals(reqVO.getFridge())
                || StrUtil.containsIgnoreCase(reqVO.getName(), "ome")
                || StrUtil.contains(reqVO.getName(), "冰箱");
        Long modelId = null;
        if (fridge) {
            OmeFridgeModelDO model = fridgeModelMapper.selectBySkuCode("white");
            modelId = model != null ? model.getId() : null;
        }
        OmeDeviceDO device = OmeDeviceDO.builder()
                .homeId(home.getId())
                .name(reqVO.getName())
                .kind(fridge ? "ome" : "camera")
                .deviceType("fridge_module")
                .modelId(modelId)
                .room(StrUtil.blankToDefault(reqVO.getRoom(), "未分配"))
                .online(false)
                .homeDisplay(fridge)
                .boundAt(LocalDateTime.now())
                .status("bound")
                .build();
        deviceMapper.insert(device);
        shadowService.getOrCreateShadow(device.getId());
        return device.getId();
    }

    @Override
    public void updateDevice(Long userId, Long id, AppOmeDeviceSaveReqVO reqVO) {
        OmeDeviceDO device = validateDeviceAccess(userId, id);
        OmeDeviceDO update = new OmeDeviceDO();
        update.setId(device.getId());
        if (StrUtil.isNotBlank(reqVO.getName())) {
            update.setName(reqVO.getName());
        }
        if (StrUtil.isNotBlank(reqVO.getRoom())) {
            update.setRoom(reqVO.getRoom());
        }
        deviceMapper.updateById(update);
    }

    @Override
    public OmeDeviceDO validateDeviceAccess(Long userId, Long deviceId) {
        OmeDeviceDO device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        homeService.validateHomeAccess(userId, device.getHomeId());
        return device;
    }

}
