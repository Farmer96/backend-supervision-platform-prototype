package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 导入电子围栏文件请求DTO
 */
@Data
@ApiModel("导入电子围栏文件请求")
public class ImportFenceFilesRequest {

    @ApiModelProperty(value = "文件URL列表", required = true)
    @NotEmpty(message = "文件列表不能为空")
    private List<String> fenceFiles;

    @ApiModelProperty(value = "区域编码", required = true)
    private String areaCode;

    @ApiModelProperty(value = "区域名称", required = true)
    private String areaName;

}