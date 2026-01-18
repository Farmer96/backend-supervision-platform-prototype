package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ComplanyfractionVo {

    

    @ApiModelProperty("类型")
    private Integer companyType;

    @ApiModelProperty("配置类别")
    private String configCategory;

    @ApiModelProperty("配置类别")
    private String unit;

    @ApiModelProperty("配置类别")
    private String value;

}
