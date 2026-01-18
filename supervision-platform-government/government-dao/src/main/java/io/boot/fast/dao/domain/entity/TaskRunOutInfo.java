package io.boot.fast.dao.domain.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 出境任务日志信息表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "出境任务日志信息表")
@TableName(value = "task_run_out_info")
@Entity
public class TaskRunOutInfo extends BaseEntity implements Serializable {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    private Long id;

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
    private Double outDataSize;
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
    @NotNull(message = "企业ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long companyId;

    /**
     * 违规原因说明
     */
    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;

    @ApiModelProperty(value = "异常信息详情列表")
    @TableField(exist = false)
    @Transient
    private List<TaskErrorInfoRes> taskErrorInfoResList;

    @ApiModelProperty(value = "状态")
    @TableField(exist = false)
    @Transient
    private String taskStatus;

    @ApiModelProperty(value = "异常关联codeList")
    private String exceptionCodes;

    @ApiModelProperty(value = "异常关联信息")
    @TableField(exist = false)
    @Transient
    private List<TaskErrorBaseRes> taskErrorBaseResList;

    @ApiModelProperty("企业日志ID")
    private String dataId;

    @Override
    public String cacheFormat() {
        return null;
    }
}
