package io.boot.fast.dao.domain.entity;

import java.io.Serializable;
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
 * 使用任务日志信息表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "使用任务日志信息表")
@TableName(value = "task_run_use_info")
@Entity
public class TaskRunUseInfo extends BaseEntity implements Serializable{

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 子任务编码
     */
    @ApiModelProperty(value = "子任务编码")
    @NotBlank(message = "任务编码不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private String taskCode;

    @ApiModelProperty(value = "车辆vim")
    private String carVim;

    /**
     * 文件路径
     */
    @ApiModelProperty(value = "文件名称")
    private String fileName;

    /**
     * 数据大小
     */
    @ApiModelProperty(value = "数据大小")
    private Double fileDataSize;

    /**
     * 存储文件的MD5码
     */
    @ApiModelProperty(value = "存储文件的MD5码")
    private String fileDataMd5;

    /**
     * 加密算法名称
     */
    @ApiModelProperty(value = "数据类型")
    private String fileDatType;

    /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private String fileType;

    /**
     * 文件的使用方
     */
    @ApiModelProperty(value = "文件的使用方")
    private String fileUseName;

    /*
     * 数据等级
     */
    @ApiModelProperty(value = "数据等级")
    private String fileGrade;

    /**
     * 文件使用目的
     */
    @ApiModelProperty(value = "文件使用目的")
    private String fileUseContent;

    /**
     * 本次使用环境说明
     */
    @ApiModelProperty(value = "本次使用环境说明")
    private String fileUseEnv;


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
