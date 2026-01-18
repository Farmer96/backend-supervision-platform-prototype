package io.boot.fast.api.company.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class StandardTypeVO {

    @ApiModelProperty("类型编码")
    private Integer typeCode;

    @ApiModelProperty("类型名称")
    private String typeName;

    @ApiModelProperty("是否可自定义")
    private Boolean canCustom;
}