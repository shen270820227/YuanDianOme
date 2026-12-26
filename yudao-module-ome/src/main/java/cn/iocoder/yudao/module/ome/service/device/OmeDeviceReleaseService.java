package cn.iocoder.yudao.module.ome.service.device;

import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceReleaseDO;

public interface OmeDeviceReleaseService {

    void recordRelease(String sn, String reason);

    boolean isReleased(String sn);

    /** 获得 SN 最新的一条释放记录；释放记录用来区分多次解绑/删除。 */
    OmeDeviceReleaseDO getLatestRelease(String sn);

    void clearRelease(String sn);
}
