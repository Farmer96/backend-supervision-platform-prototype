package io.boot.fast.dao.domain.dto;

import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskRunOutDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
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
    private Integer outDataSize;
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
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
}
