package io.boot.fast.api.government.model;

import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskRunOutReportBody {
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

     /**
     *  出境的原始企业
     */
    @ApiModelProperty(value = "出境的原始企业")
    private String outSrcCompany;

    /**
     * 出境的目的企业名称
     */
    @ApiModelProperty(value = "出境的目的企业名称")
    private String outDrcCompanyname;

    /**
     * 出境的目的企业编码
     */
    @ApiModelProperty(value = "出境的目的企业编码")
    private String outDrcCompanycode;
    /**
     * 出境数据类型
     */
    @ApiModelProperty(value = "出境数据类型")
    private String outDataType;

     /**
     * 文件列表
     */
    @ApiModelProperty(value = "文件列表")
    private String outFileList;
     /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private String outFileType;
    /**
     * 文件校验码
     */
    @ApiModelProperty(value = "文件校验码")
    private String outFileMd5;
    /**
     * 出境时间
     */
    @ApiModelProperty(value = "出境时间")
    private LocalDateTime outTime;
    /**
     * 数据等级
     */
    @ApiModelProperty(value = "数据等级")
    private String outDataGrade;
    /**
     * 数据的大小
     */
    @ApiModelProperty(value = "数据的大小")
    private double outDataSize;
    /**
     * 出境目的
     */
    @ApiModelProperty(value = "出境目的")
    private String outDataContent;
    /**
     * 出境数据传输方式
     */
    @ApiModelProperty(value = "出境数据传输方式")
    private String outDatatransType;
    /**
     * 数据出境的协议
     */
    @ApiModelProperty(value = "数据出境的协议")
    private String outDataAgreement;

    /**
     * 操作员
     */
    @ApiModelProperty(value = "操作员")
    private String outUserName;

    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;

    @ApiModelProperty(value = "异常关联codeList")
    private String exceptionCodes;

    /**
     * 企业ID
     */
    private Long companyId;
}
