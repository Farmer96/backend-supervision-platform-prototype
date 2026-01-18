package io.boot.fast.api.government.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskRunSaveReportBody implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    // @TableId(value = "id", type = IdType.AUTO)
    // @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    // @ApiModelProperty(value = "主键ID")
    // private Long id;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    @NotBlank(message = "任务编码不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private String taskCode;

    @ApiModelProperty(value = "车辆vim")
    private String carVim;

    @ApiModelProperty(value = "文件名称")
    private String storageFileName;

    /**
     * 数据存储的物理或逻辑位置标识
     */
    @ApiModelProperty(value = "数据存储的物理位置")
    private String storageAddr;

    /**
     * 数据被存入存储介质的时间
     */
    @ApiModelProperty(value = "存储介质的时间")
    private LocalDateTime storageTime;

    /**
     * 数据类型:如视频、音频、位置信息等，明确数据的类别
     */
    @ApiModelProperty(value = "数据类型(视频、音频、位置)")
    private String storageDataType;

    /**
     * 数据类型:如视频、音频、位置信息等，明确数据的类别
     */
    @ApiModelProperty(value = "数据类型(视频、音频、位置)")
    private String storageDataContent;

    /**
     * 存储环境
     */
    @ApiModelProperty(value = "存储环境:如SSD、HDD、磁带等，明确存储设备类型。合规云、私有云")
    private String storageDataEnv;

    /**
     * 数据大小
     */
    @ApiModelProperty(value = "数据大小")
    private double storageDataSize;

    /**
     * 存储文件类型 （压缩包，源文件）
     */
    @ApiModelProperty(value = "存储文件类型")
    private String storageFileType;
    /**
     * 存储文件的MD5码
     */
    @ApiModelProperty(value = "存储文件的MD5码")
    private String storageDataMd5;
    /**
     * 操作员
     */
    @ApiModelProperty(value = "操作员")
    private String storageUser;

    @ApiModelProperty(value = "异常关联codeList")
    private String exceptionCodes;

    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;
    /**
     * 企业ID
     */
    private Long companyId;
}
