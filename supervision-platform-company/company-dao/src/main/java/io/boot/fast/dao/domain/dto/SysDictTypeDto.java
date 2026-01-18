package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel("字典类型提交参数")
public class SysDictTypeDto {

    @ApiModelProperty("字典类型ID")
    private Long id;
    @ApiModelProperty("字典类型名称")
    private String dictName;
    @ApiModelProperty("字典类型Key")
    private String dictType;
    @ApiModelProperty("字典类型-状态（1正常 0停用）")
    private String status;
    @ApiModelProperty("备注")
    private String remark;

    private Long creatorId;
    private String creator;
    private Long updaterId;
    private String updater;
}
