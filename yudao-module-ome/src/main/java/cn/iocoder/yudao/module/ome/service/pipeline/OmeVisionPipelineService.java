package cn.iocoder.yudao.module.ome.service.pipeline;

public interface OmeVisionPipelineService {

    /**
     * 视觉管道：validate → sample_frames → detect → classify/OCR → track_fuse → diff → 置信度分流。
     * 识别结果必须来自真实模型，不再写入占位观测。
     */
    void processSession(Long sessionId);
}
