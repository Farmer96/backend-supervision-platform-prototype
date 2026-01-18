package io.boot.fast.dao.domain.dto;

import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BusinessTechnologyDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 业务编号
     */
    @ApiModelProperty(value = "业务编号")
    private String businessCode;


    /**
     * 业务名称
     */
    @ApiModelProperty(value = "业务名称")
    private String businessName;

    /**
     * 技术编码
     */
    @ApiModelProperty(value = "技术编码")
    private String techCode;

    /**
     * 技术名称
     */
    @ApiModelProperty(value = "技术名称")
    private String techName;

    //任务环节、版本号、技术类型、应用范围、合规性信息
    @ApiModelProperty(value = "任务环节")
    private String taskSonCode;

    @ApiModelProperty(value = "版本号")
    private String techVersion;

    @ApiModelProperty(value = "技术类型")
    private String techType;

    @ApiModelProperty(value = "技术类型名称")
    private String techTypeName;

    @ApiModelProperty(value = "应用范围")
    private String range;

    @ApiModelProperty(value = "合规性信息")
    private String compliance;
}
