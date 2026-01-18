package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("字典提交参数")
public class    SysDictDataDto {

    @ApiModelProperty("字典id")
    private Long id;
    @ApiModelProperty("字典排序")
    private Long dictSort;
    @ApiModelProperty("字典标签")
    private String dictLabel;
    @ApiModelProperty("字典值")
    private String dictValue;
    @ApiModelProperty("字典类型")
    private String dictType;

    private String cssClass;
    private String listClass;
    private String remark;

    /**
     * 是否默认（Y是 N否）
     */
    @ApiModelProperty("是否默认")
    private String isDefault;
    @ApiModelProperty("状态{0:禁用,1:启用}")
    private Integer status;

    private Long creatorId;
    private String creator;
    private Long updaterId;
    private String updater;
}
