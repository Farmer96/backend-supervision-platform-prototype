package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel("电子围栏文件上传请求")
public class FenceFileUploadRequest {
    @ApiModelProperty(value = "围栏名称", required = true, example = "首字母简拼")
    private String fenceName;

    @ApiModelProperty(value = "文件类型", required = true, example = "KML")
    @NotBlank(message = "文件类型不能为空")
    private String fileType;

    @ApiModelProperty(value = "区域名称", required = true, example = "北京市")
    private String areaName;

    @ApiModelProperty(value = "区域编码", required = true, example = "110000")
    private String areaCode;

    @ApiModelProperty(value = "电子围栏文件", required = true)
    @NotNull(message = "文件不能为空")
    private MultipartFile fencefile;
}
