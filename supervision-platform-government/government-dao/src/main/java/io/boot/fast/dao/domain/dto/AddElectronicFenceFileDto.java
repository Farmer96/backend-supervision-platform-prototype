package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 围栏文件数据
 */
@Data
public class AddElectronicFenceFileDto {
    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;
    /**
     * 文件类型,围栏文件类型:wl_file_type
     */
    @ApiModelProperty("文件类型,围栏文件类型:wl_file_type")
    @NotNull(message = "文件类型不能为空")
    private Integer fenceFileType;

    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    @NotBlank(message = "文件地址不能为空")
    private String fenceFileAddr;

    /**
     * 文件MD5
     */
    @ApiModelProperty("文件MD5")
    @NotBlank(message = "文件MD5不能为空")
    private String fenceFileMd5;

    /**
     * 围栏区域点
     */
    @ApiModelProperty("围栏区域点")
    private String fenceAreaPoint;
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
}
