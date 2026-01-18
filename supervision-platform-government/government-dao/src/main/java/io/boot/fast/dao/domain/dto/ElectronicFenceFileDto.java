package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ElectronicFenceFileDto {
    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;

    /**
     * 围栏编号
     */
    @ApiModelProperty("围栏编号")
    private String fenceCode;

    /**
     * 文件类型,围栏文件类型:wl_file_type
     */
    @ApiModelProperty("文件类型,围栏文件类型:wl_file_type")
    private Integer fenceFileType;

    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String fenceFileAddr;

    /**
     * 文件MD5
     */
    @ApiModelProperty("文件MD5")
    private String fenceFileMd5;
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
}
