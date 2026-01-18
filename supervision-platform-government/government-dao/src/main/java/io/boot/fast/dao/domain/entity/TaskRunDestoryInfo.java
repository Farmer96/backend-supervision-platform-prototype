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
 * 销毁任务日志信息表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "销毁任务日志信息表")
@TableName(value = "task_run_destory_info")
@Entity
public class TaskRunDestoryInfo extends BaseEntity implements Serializable {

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

    /**
     * 数据大小
     */
    @ApiModelProperty(value = "数据大小")
    private double destoryDataSize;

    /**
     * 数据类型
     */
    @ApiModelProperty(value = "数据类型")
    private String destoryDataType;

    /**
     * 存储文件的MD5码
     */
    @ApiModelProperty(value = "存储文件的MD5码")
    private String destoryDataMd5;

    /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private String destoryFileType;

    /**
     * 文件列表
     */
    @ApiModelProperty(value = "文件列表")
    private String destoryFileList;

    /**
     * 销毁文件环境
     */
    @ApiModelProperty(value = "销毁文件环境")
    private String destoryEnvInfo;

    /**
     * 销毁人
     */
    @ApiModelProperty(value = "销毁人")
    private String destoryUsename;


    /**
     * 销毁原因
     */
    @ApiModelProperty(value = "销毁原因")
    private String destoryCause;

    /**
     * 销毁时间
     */
    @ApiModelProperty(value = "销毁时间")
    private LocalDateTime destoryTime;
    /**
     * 数据等级
     */
    @ApiModelProperty(value = "数据等级")
    private String destoryDataGrade;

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
