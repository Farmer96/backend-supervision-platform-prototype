package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采集车辆日志表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "采集车辆日志表")
//@TableName(value = "task_run_car_info")
@Entity
@Table(name = "task_run_car_info", uniqueConstraints = {
        @UniqueConstraint(name = "uidx_task_run_car_info_company_data", columnNames = {"companyId", "dataId"}),
})
public class TaskRunCarInfo extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 任务类型
     */
    @ApiModelProperty(value = "任务类型 字典task_type")
    private String taskType;

    /**
     * 数据类型
     */
    @ApiModelProperty(value = "数据类型 字典task_file_type")
    private String taskDataType;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址")
    private String taskDataFile;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址1")
    private String taskDataFile1;

    /**
     * 文件状态
     */
    @ApiModelProperty(value = "文件状态")
    private Integer taskDataFileStatus;

    /**
     * 数据大小(M)
     */
    @ApiModelProperty(value = "数据大小(M)")
    private Double taskDataSize;

    /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private String taskDataFileType;


    @ApiModelProperty(value = "开始时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime taskStartTIme;

    @ApiModelProperty(value="文件地址")
    @TableField(exist = false)
    @Transient
    private String taskFileAddr;

    @ApiModelProperty(value = "文件名称")
    private String  TaskFileName;

    /**
     * 异常上报
     */
    @ApiModelProperty(value = "异常上报 0 未上报 1 已上报")
    // @Deprecated
    // @Transient
    private Integer taskDataErrorUp;
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    @NotNull(message = "企业ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long companyId;

    @ApiModelProperty("企业日志ID")
    private String dataId;
    /**
     * 车辆VIM
     */
    @ApiModelProperty("车辆VIM")
    private String carVim;
    /**
     * 车辆类型
     */
    @ApiModelProperty("车辆类型")
    private String carType;

    /**
     * 采集时长
     */
    @ApiModelProperty(value = "采集时长(秒)")
    private Integer taskDataDuration;

    @ApiModelProperty(value="起点坐标")
    private String taskCoordinate;
    /**
     * 采集行驶里程
     */
    @ApiModelProperty(value = "采集行驶里程（米）")
    private Integer taskDataMileage;

    @ApiModelProperty(value = "围栏code")
    private String electronicFenceCode;

    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;

    @ApiModelProperty(value = "任务ID")
    private Long taskId;
    @ApiModelProperty(value = "结束时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime endTime;
    @ApiModelProperty(value = "查询时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime queryTime;

    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;

    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;

    @ApiModelProperty(value="采集目的")
    private String taskContent;

    @ApiModelProperty(value="采集员")
    private String taskUserName;

    /**
     * 违规原因说明,task_data_validation
     */
    @ApiModelProperty("违规原因说明,task_data_validation")
    @TableField(exist = false)
    @Transient
    private String reason;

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

    @Override
    public String cacheFormat() {
        return null;
    }
}