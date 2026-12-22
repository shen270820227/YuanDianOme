package cn.iocoder.yudao.module.ome.service.admin;

import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminRegisterReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminSettingSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;

import java.util.Map;

public interface OmeAdminService {

    Map<String, Object> getSnapshot();

    Map<String, Object> getDashboard();

    Map<String, Object> getSettings();

    void updateSetting(OmeAdminSettingSaveReqVO reqVO);

    AuthLoginRespVO register(OmeAdminRegisterReqVO reqVO);

    void closeAlert(String id);

    void urgeClarification(String id);

    void reviewCorrection(String id);

    void remindSubscription(String id);

    void verifyOrder(String id);

    void pushOta(String version);

    void closeTicket(String id);

    void retrySession(String id);

    void retryJob(String id);

    void requeueDlq(String id);

    void recheckInstall(String deviceSn);
}
