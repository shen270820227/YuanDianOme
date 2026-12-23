package cn.iocoder.yudao.module.ome.controller.app.setting;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.app.setting.vo.AppOmeUserSettingSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.setting.OmeUserSettingDO;
import cn.iocoder.yudao.module.ome.dal.mysql.setting.OmeUserSettingMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 用户应用设置")
@RestController
@RequestMapping("/ome/user/setting")
@Validated
public class AppOmeUserSettingController {

    @Resource
    private OmeUserSettingMapper userSettingMapper;

    @GetMapping
    @Operation(summary = "获得用户应用设置")
    public CommonResult<OmeUserSettingDO> getSetting() {
        OmeUserSettingDO setting = userSettingMapper.selectByUserId(getLoginUserId());
        if (setting == null) {
            setting = defaultSetting(getLoginUserId());
        }
        return success(setting);
    }

    @PutMapping
    @Operation(summary = "更新用户应用设置")
    public CommonResult<OmeUserSettingDO> updateSetting(@Valid @RequestBody AppOmeUserSettingSaveReqVO reqVO) {
        Long userId = getLoginUserId();
        OmeUserSettingDO exists = userSettingMapper.selectByUserId(userId);
        OmeUserSettingDO save = exists != null ? exists : defaultSetting(userId);
        if (reqVO.getNotifyDevice() != null) save.setNotifyDevice(reqVO.getNotifyDevice());
        if (reqVO.getNotifyOrder() != null) save.setNotifyOrder(reqVO.getNotifyOrder());
        if (reqVO.getNotifySystem() != null) save.setNotifySystem(reqVO.getNotifySystem());
        if (reqVO.getWechatPush() != null) save.setWechatPush(reqVO.getWechatPush());
        if (reqVO.getVideoAutoplay() != null) save.setVideoAutoplay(reqVO.getVideoAutoplay());
        if (reqVO.getButtonSound() != null) save.setButtonSound(reqVO.getButtonSound());
        if (reqVO.getButtonVibrate() != null) save.setButtonVibrate(reqVO.getButtonVibrate());
        if (reqVO.getAutoDiscover() != null) save.setAutoDiscover(reqVO.getAutoDiscover());
        if (reqVO.getFamilyRecommend() != null) save.setFamilyRecommend(reqVO.getFamilyRecommend());
        if (reqVO.getLaunchPage() != null) save.setLaunchPage(reqVO.getLaunchPage());
        if (reqVO.getRegion() != null) save.setRegion(reqVO.getRegion());
        if (reqVO.getLanguage() != null) save.setLanguage(reqVO.getLanguage());
        if (reqVO.getOrderNoticeHidden() != null) save.setOrderNoticeHidden(reqVO.getOrderNoticeHidden());
        if (exists == null) {
            userSettingMapper.insert(save);
        } else {
            userSettingMapper.updateById(save);
        }
        return success(save);
    }

    private static OmeUserSettingDO defaultSetting(Long userId) {
        return OmeUserSettingDO.builder()
                .userId(userId)
                .notifyDevice(true)
                .notifyOrder(true)
                .notifySystem(true)
                .wechatPush(true)
                .videoAutoplay("wlan")
                .buttonSound(false)
                .buttonVibrate(false)
                .autoDiscover(true)
                .familyRecommend(true)
                .launchPage("home")
                .region("中国")
                .language("zh-CN")
                .orderNoticeHidden(false)
                .build();
    }

}
