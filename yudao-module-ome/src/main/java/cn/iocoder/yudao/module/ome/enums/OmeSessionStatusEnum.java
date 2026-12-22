package cn.iocoder.yudao.module.ome.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OmeSessionStatusEnum {

    CAPTURING("CAPTURING"),
    UPLOADING("UPLOADING"),
    PROCESSING("PROCESSING"),
    DONE("DONE"),
    FAILED("FAILED"),
    UPLOAD_TIMEOUT("UPLOAD_TIMEOUT");

    private final String status;
}
