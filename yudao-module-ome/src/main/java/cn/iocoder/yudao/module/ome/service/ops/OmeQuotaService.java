package cn.iocoder.yudao.module.ome.service.ops;

import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeCloudQuotaDO;

/**
 * 云服务配额 Service：按家庭 + 账期维护默认配额、用量累加与超限降级。
 */
public interface OmeQuotaService {

    /**
     * 获得当前账期的家庭配额，不存在时按系统默认配额初始化
     */
    OmeCloudQuotaDO getOrCreateCurrentQuota(Long homeId);

    /**
     * 消耗一次云服务配额
     *
     * @param homeId   家庭编号
     * @param resource 资源类型：recog（识别）/ asr（语音开放句）/ recipe（菜谱生成）
     * @return true 表示配额可用且已扣减；false 表示已超限并触发降级
     */
    boolean consume(Long homeId, String resource);

    /**
     * 当前账期是否已处于降级状态
     */
    boolean isDegraded(Long homeId);
}
