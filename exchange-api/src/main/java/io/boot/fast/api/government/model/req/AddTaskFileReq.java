package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 任务文件表
 */
@Data
public class AddTaskFileReq {
    /**
     * 任务ID
     */
    @ApiModelProperty("任务ID")
    private Long taskId;

    /**
     * 任务ID
     */
    @ApiModelProperty("任务Code")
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
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
    /**
     * 文件说明
     */
    @ApiModelProperty("文件说明")
    private String fileDesc;
}
