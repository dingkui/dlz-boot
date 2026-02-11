package com.dlz.boot.app.sys.system.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class DictDto implements Serializable {

    /**
     * 字典值
     */
    @ApiModelProperty(value = "字典值")
    private String value;
    /**
     * 字典名称
     */
    @ApiModelProperty(value = "字典名称")
    private String label;
}
