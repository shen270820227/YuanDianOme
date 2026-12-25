package cn.iocoder.yudao.module.ome.service.device;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDevicePageReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDeviceRespVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceSaveReqVO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceSettingDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.fridge.OmeFridgeModelDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceSettingMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceShadowMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.fridge.OmeFridgeModelMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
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
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_SN_ALREADY_BOUND;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.HOME_ALREADY_HAS_DEVICE;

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
    @Resource
    private OmeDeviceReleaseService deviceReleaseService;
    @Resource
    private OmeDeviceSettingMapper deviceSettingMapper;
    @Resource
    private OmeDeviceShadowMapper shadowMapper;
    @Resource
    private OmeHomeMapper homeMapper;
    @Resource
    private OmeFridgeSessionMapper sessionMapper;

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
        OmeHomeDO home = homeService.getOrCreateHomeByName(userId, reqVO.getHomeName());
        // 设备与家庭一一对应：一个家庭只能绑定一个设备
        List<OmeDeviceDO> existing = deviceMapper.selectListByHomeIds(Collections.singletonList(home.getId()));
        if (CollUtil.isNotEmpty(existing)) {
            throw exception(HOME_ALREADY_HAS_DEVICE);
        }
        // 产品只有冰箱设备，新增设备统一为 ome 类型（冰箱）
        Long modelId = reqVO.getModelId();
        if (modelId == null) {
            OmeFridgeModelDO model = fridgeModelMapper.selectBySkuCode("white");
            modelId = model != null ? model.getId() : null;
        }
        String sn = StrUtil.isBlank(reqVO.getSn()) ? null : reqVO.getSn().trim();
        String wifiSsid = StrUtil.isBlank(reqVO.getWifiSsid()) ? null : reqVO.getWifiSsid().trim();
        String provisionStatus = Boolean.TRUE.equals(reqVO.getProvisioned()) || wifiSsid != null
                ? "provisioned" : "unprovisioned";
        String room = StrUtil.blankToDefault(reqVO.getRoom(), "未分配");
        LocalDateTime now = LocalDateTime.now();

        // 同一硬件序列号解绑后再次添加：复用原设备记录，避免唯一键冲突与历史数据割裂
        OmeDeviceDO snDevice = sn == null ? null : deviceMapper.selectBySn(sn);
        Long deviceId;
        if (snDevice != null) {
            if (snDevice.getHomeId() != null || snDevice.getUserId() != null || "bound".equals(snDevice.getStatus())) {
                throw exception(DEVICE_SN_ALREADY_BOUND);
            }
            deviceMapper.update(null, new LambdaUpdateWrapper<OmeDeviceDO>()
                    .eq(OmeDeviceDO::getId, snDevice.getId())
                    .set(OmeDeviceDO::getHomeId, home.getId())
                    .set(OmeDeviceDO::getUserId, userId)
                    .set(OmeDeviceDO::getName, reqVO.getName())
                    .set(OmeDeviceDO::getKind, "ome")
                    .set(OmeDeviceDO::getDeviceType, "fridge_module")
                    .set(OmeDeviceDO::getModelId, modelId)
                    .set(OmeDeviceDO::getRoom, room)
                    .set(OmeDeviceDO::getWifiSsid, wifiSsid)
                    .set(OmeDeviceDO::getProvisionStatus, provisionStatus)
                    .set(OmeDeviceDO::getOnline, false)
                    .set(OmeDeviceDO::getHomeDisplay, true)
                    .set(OmeDeviceDO::getBoundAt, now)
                    .set(OmeDeviceDO::getUnbindAt, null)
                    .set(OmeDeviceDO::getStatus, "bound"));
            deviceId = snDevice.getId();
        } else {
            OmeDeviceDO device = OmeDeviceDO.builder()
                    .homeId(home.getId())
                    .userId(userId)
                    .name(reqVO.getName())
                    .kind("ome")
                    .deviceType("fridge_module")
                    .modelId(modelId)
                    .room(room)
                    .wifiSsid(wifiSsid)
                    .provisionStatus(provisionStatus)
                    .sn(sn)
                    .online(false)
                    .homeDisplay(true)
                    .boundAt(now)
                    .status("bound")
                    .build();
            deviceMapper.insert(device);
            deviceId = device.getId();
        }
        shadowService.getOrCreateShadow(deviceId);
        if (sn != null) {
            deviceReleaseService.clearRelease(sn);
            // 配网成功带 SN 添加的设备，直接以“刚完成配网”为首次在线心跳；
            // 后续由真实心跳续期，Watchdog 超过阈值没有心跳才会重新置离线。
            shadowService.markHeartbeat(deviceId, null, "wall_usb", null, null, null);
        }
        if (deviceSettingMapper.selectByDeviceId(deviceId) == null) {
            deviceSettingMapper.insert(OmeDeviceSettingDO.builder()
                    .deviceId(deviceId)
                    .broadcast("expiry")
                    .nightMute(true)
                    .alertDoor(true)
                    .alertPower(true)
                    .alertAbnormal(true)
                    .imageConsent(true)
                    .voiceConsent(false)
                    .roommateAck(false)
                    .build());
        }
        return deviceId;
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
        if (reqVO.getModelId() != null) {
            update.setModelId(reqVO.getModelId());
        }
        if (reqVO.getFridge() != null) {
            update.setHomeDisplay(reqVO.getFridge());
        }
        deviceMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindDevice(Long userId, Long id) {
        OmeDeviceDO device = validateDeviceAccess(userId, id);
        Long oldHomeId = device.getHomeId();
        String releasedSn = device.getSn();
        // 解绑时清空家庭归属并记录解绑时间，避免设备留下悬挂的 home_id
        // 注意：updateById 默认忽略 null 字段，因此使用 UpdateWrapper 显式置空 home_id
        deviceMapper.update(null, new LambdaUpdateWrapper<OmeDeviceDO>()
                .eq(OmeDeviceDO::getId, device.getId())
                .set(OmeDeviceDO::getStatus, "unbound")
                .set(OmeDeviceDO::getHomeDisplay, false)
                .set(OmeDeviceDO::getOnline, false)
                .set(OmeDeviceDO::getHomeId, null)
                .set(OmeDeviceDO::getUserId, null)
                .set(OmeDeviceDO::getUnbindAt, LocalDateTime.now()));
        // 解绑后同步设备影子离线，避免运营后台设备影子仍显示在线
        OmeDeviceShadowDO shadow = shadowService.getOrCreateShadow(device.getId());
        OmeDeviceShadowDO shadowUpdate = new OmeDeviceShadowDO();
        shadowUpdate.setId(shadow.getId());
        shadowUpdate.setOnline(false);
        shadowUpdate.setVersion(shadow.getVersion() == null ? 1 : shadow.getVersion() + 1);
        shadowMapper.updateById(shadowUpdate);
        deviceReleaseService.recordRelease(releasedSn, "user_unbind");
        // 设备与家庭对应：家庭中已没有其他绑定设备时，同步删除该家庭
        List<OmeDeviceDO> remaining = oldHomeId == null ? Collections.emptyList()
                : deviceMapper.selectListByHomeIds(Collections.singletonList(oldHomeId));
        if (oldHomeId != null && CollUtil.isEmpty(remaining)) {
            homeService.deleteHome(oldHomeId);
        }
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

    @Override
    public OmeDeviceRespVO toDeviceRespVO(OmeDeviceDO device) {
        if (device == null) {
            return null;
        }
        OmeDeviceRespVO vo = BeanUtils.toBean(device, OmeDeviceRespVO.class);
        // 城市归属家庭，设备不冗余存储
        OmeHomeDO home = device.getHomeId() == null ? null : homeMapper.selectById(device.getHomeId());
        vo.setCity(home == null ? null : home.getCity());
        // 展示字段由影子、型号、最近会话动态派生，兼容旧版 App / 小程序字段
        OmeDeviceShadowDO shadow = shadowMapper.selectByDeviceId(device.getId());
        boolean online = shadow != null && shadow.getOnline() != null ? shadow.getOnline()
                : Boolean.TRUE.equals(device.getOnline());
        vo.setOnline(online);
        if (shadow != null) {
            vo.setPowerLabel(displayPowerSource(shadow.getPowerSource()));
            vo.setWifi(displayWifi(shadow.getWifiRssi(), online));
            vo.setLens(displayLens(shadow.getLensStatus()));
            vo.setDoorLabel(displayDoorState(shadow.getDoorState()));
        } else {
            vo.setPowerLabel("USB 常供电");
            vo.setWifi(online ? "良好" : "离线");
            vo.setLens("洁净");
            vo.setDoorLabel("未知");
        }
        if (device.getModelId() != null) {
            OmeFridgeModelDO model = fridgeModelMapper.selectById(device.getModelId());
            if (model != null) {
                vo.setFridgeName(StrUtil.blankToDefault(model.getBrand() + " " + model.getDoorType(), device.getName()));
            }
        }
        OmeFridgeSessionDO latest = sessionMapper.selectLatestByDeviceId(device.getId());
        if (latest != null) {
            vo.setLastEventAt(latest.getOpenedAt());
        }
        return vo;
    }

    private String displayPowerSource(String powerSource) {
        if ("battery".equals(powerSource)) {
            return "电池供电";
        }
        if ("wall_usb".equals(powerSource)) {
            return "USB 常供电";
        }
        return "USB 常供电";
    }

    private String displayWifi(Integer rssi, boolean online) {
        if (!online) {
            return "离线";
        }
        if (rssi == null) {
            return "良好";
        }
        if (rssi >= -60) {
            return "良好";
        }
        if (rssi >= -75) {
            return "一般";
        }
        return "较差";
    }

    private String displayLens(String lensStatus) {
        if (lensStatus == null || lensStatus.isBlank()) {
            return "未知";
        }
        if ("slightly_dirty".equals(lensStatus)) {
            return "轻微油污";
        }
        if ("dirty".equals(lensStatus)) {
            return "重度污渍";
        }
        if ("unknown".equals(lensStatus)) {
            return "未知";
        }
        return "洁净";
    }

    private String displayDoorState(String doorState) {
        if ("open".equals(doorState)) {
            return "开启";
        }
        if ("closed".equals(doorState)) {
            return "已关闭";
        }
        return "未知";
    }

}
