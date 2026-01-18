package io.boot.fast.dao.domain.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;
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
 * 处理任务日志信息表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "处理任务日志信息表")
@TableName(value = "task_run_complete_info")
@Entity
public class TaskRunCompleteInfo extends BaseEntity implements Serializable{
    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    /**
     * 任务Code
     */
    @ApiModelProperty(value = "任务编码")
    @NotBlank(message = "子任务编码不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private String taskCode;

    /**
     * 车辆VIM
     */
    @ApiModelProperty("车辆VIM")
    private String carVim;


    @ApiModelProperty(value = "文件名称")
    private String completeFileName;


    @ApiModelProperty(value = "文件类型")
    private String completeFileType;

    /**
     * 传输开始时间
     */
    @ApiModelProperty(value = "处理开始时间")
    private LocalDateTime completeStartTime;


    @ApiModelProperty(value = "数据流向")
    private String completeDestination;
    
    /**
     * 传输开始时间
     */
    @ApiModelProperty(value = "处理结束时间")
    private LocalDateTime completeEndTime;

    /**
     * 处理类型:如数据清洗、分析、挖掘等，明确处理操作的性质
     */
    @ApiModelProperty(value = "处理内容")
    private String completeContent;

    /**
     * 操作员
     */
    @ApiModelProperty(value = "操作员")
    private String completeUserName;

    /**
     * 处理数据类型（图像，视频，轨迹,混合）
     */
    @ApiModelProperty(value = "处理数据类型")
    private String completeDataType;

    /**
     * 数据大小
     */
    @ApiModelProperty(value = "数据大小")
    private double completeDataSize;

    /**
     * 处理时长
     */
    @ApiModelProperty(value = "处理时长")
    private String completeTileLong;

    /**
     * 处理环境
     */
    @ApiModelProperty(value = "处理环境")
    private String completeEnv;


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
