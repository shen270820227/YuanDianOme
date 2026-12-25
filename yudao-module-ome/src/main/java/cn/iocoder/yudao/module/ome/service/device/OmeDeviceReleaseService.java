package cn.iocoder.yudao.module.ome.service.device;

public interface OmeDeviceReleaseService {

    void recordRelease(String sn, String reason);

    boolean isReleased(String sn);

    void clearRelease(String sn);
}
