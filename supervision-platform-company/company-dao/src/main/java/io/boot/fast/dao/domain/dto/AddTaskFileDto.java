package io.boot.fast.dao.domain.dto;

import javax.validation.constraints.NotBlank;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 任务文件表
 */
@Data
public class AddTaskFileDto {

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 任务ID
     */
    @ApiModelProperty("任务ID")
    private Long taskId;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    private String fileType;

    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String fileAddr;

    /**
     * 文件MD5
     */
    @ApiModelProperty("文件MD5")
    private String fileMd5;
    /**
     * 文件说明
     */
    @ApiModelProperty("文件说明")
    private String fileDesc;
}
