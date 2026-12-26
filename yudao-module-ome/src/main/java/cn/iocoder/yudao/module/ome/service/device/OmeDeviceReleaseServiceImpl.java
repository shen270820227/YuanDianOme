package cn.iocoder.yudao.module.ome.service.device;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceReleaseDO;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceReleaseMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

@Service
@Validated
public class OmeDeviceReleaseServiceImpl implements OmeDeviceReleaseService {

    @Resource
    private OmeDeviceReleaseMapper releaseMapper;

    @Override
    public void recordRelease(String sn, String reason) {
        if (StrUtil.isBlank(sn)) {
            return;
        }
        releaseMapper.insert(OmeDeviceReleaseDO.builder()
                .sn(sn.trim())
                .reason(reason)
                .releasedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public boolean isReleased(String sn) {
        if (StrUtil.isBlank(sn)) {
            return false;
        }
        return releaseMapper.selectCount(new LambdaQueryWrapperX<OmeDeviceReleaseDO>()
                .eq(OmeDeviceReleaseDO::getSn, sn.trim())) > 0;
    }

    @Override
    public OmeDeviceReleaseDO getLatestRelease(String sn) {
        if (StrUtil.isBlank(sn)) {
            return null;
        }
        return releaseMapper.selectOne(new LambdaQueryWrapperX<OmeDeviceReleaseDO>()
                .eq(OmeDeviceReleaseDO::getSn, sn.trim())
                .orderByDesc(OmeDeviceReleaseDO::getId)
                .last("LIMIT 1"));
    }

    @Override
    public void clearRelease(String sn) {
        if (StrUtil.isBlank(sn)) {
            return;
        }
        releaseMapper.delete(new LambdaQueryWrapperX<OmeDeviceReleaseDO>()
                .eq(OmeDeviceReleaseDO::getSn, sn.trim()));
    }
}
