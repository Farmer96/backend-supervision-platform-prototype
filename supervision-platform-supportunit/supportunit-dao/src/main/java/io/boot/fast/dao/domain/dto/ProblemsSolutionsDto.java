package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ProblemsSolutionsDto {

    /**
     * 问题
     */
    @ApiModelProperty(value = "问题")
    private String problem;

    /**
     * 解决方案
     */
    @ApiModelProperty(value = "解决方案")
    private String solution;

}
