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
 * 传输任务日志信息表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "传输任务日志信息表")
@TableName(value = "task_run_trans_info")
@Entity
public class TaskRunTransInfo extends BaseEntity implements Serializable{
    private static final long serialVersionUID = 1L;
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

    @ApiModelProperty(value = "车辆vim")
    private String carVim;

    /**
     * 传输开始时间
     */
    @ApiModelProperty(value = "传输开始时间")
    private LocalDateTime transStartTime;

    /**
     * 传输开始时间
     */
    @ApiModelProperty(value = "传输结束时间")
    private LocalDateTime transEndTime;

    /*
     * source_ip 数据传输的起始设备IP地址 + 机房介绍
     */
    @ApiModelProperty(value = "数据传输方设备IP地址")
    private String sourceIp;

    /*
     * objective_ip 数据传输的起始设备IP地址 + 机房介绍
     */
    @ApiModelProperty(value = "数据接收方设备IP地址1")
    private String objectiveIp;

    /*
     * Trans_mode 传输方式 (https,http,ftp,硬盘拷贝,自研软件）
     */
    @ApiModelProperty(value = "传输方式")
    private String TransMode;

    /*
     * TransEncryptype 传输过程中数据流采用的加密技术
     */
    @ApiModelProperty(value = "传输过程中数据流采用的加密技术")
    private String TransEncryptype;

    /*
     * Trans_file_type 传输文件的类型 (压缩包，文件）
     */
    @ApiModelProperty(value = "传输文件的类型")
    private String TransFileType;

    /*
     * Trans_Data_Size 传输数据的大小bity
     */
    @ApiModelProperty(value = "传输数据的大小")
    private Double TransDataSize;

    /*
     * Trans_Data_Path 传输路径，中间经过的节点
     */
    @ApiModelProperty(value = "传输路径中间经过的节点")
    private String TransDataPath;

    /*
     * 传输时长
     */
    @ApiModelProperty(value = "传输时长")
    private double TransTimeLong;


    /*
     * Trans_Data_Status 数据传输的状态（成功，失败）
     */
    @ApiModelProperty(value = "数据传输的状态")
    private String TransDataStatus;

    /*
     * Trans_Data_Res 数据类型
     */
    @ApiModelProperty(value = "数据类型")
    private String TransDataType;

    /*
     * Trans_Data_MD5 用于验证数据在传输过程中是否被篡改
     */
    @ApiModelProperty(value = "用于验证数据在传输过程中是否被篡改")
    private String TransDataMd5;

    /*
     * Trans_Data_Chk 日志数据校验结果
     */
    @ApiModelProperty(value = "文件名称")
    private String TransFileName;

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
