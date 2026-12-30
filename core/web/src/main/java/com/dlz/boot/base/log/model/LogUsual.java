package com.dlz.boot.base.log.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 业务主动发布的普通日志。logData 由调用方提供脱敏后的内容。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LogUsual extends LogAbstract {
    private static final long serialVersionUID = 1L;
    private String logLevel;
    private String logId;
    private String logData;
}
