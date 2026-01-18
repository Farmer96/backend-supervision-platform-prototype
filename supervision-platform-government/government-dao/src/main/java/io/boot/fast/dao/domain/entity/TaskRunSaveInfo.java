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
 * 存储任务日志信息表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "存储任务日志信息表")
@TableName(value = "task_run_save_info")
@Entity
public class TaskRunSaveInfo extends BaseEntity implements Serializable{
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
    private Double storageDataSize;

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
