package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Transient;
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
@TableName(value = "task_run_car_info")
@Entity
public class TaskRunCarInfo extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    @ApiModelProperty(value = "开始时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime taskStartTIme;

    /**
     * 采集数据类型
     */
    @ApiModelProperty(value = "采集数据类型 字典task_file_type") //300 轨迹,301 图片
    private String taskDataType;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址")
    private String taskDataFile;

    @ApiModelProperty(value = "文件地址1")
    private String taskDataFile1;

    @ApiModelProperty(value = "文件名称")
    private String taskFileName;

    @ApiModelProperty(value = "文件类型")
    private String taskFileType;

    @ApiModelProperty(value = "操作人")
    private String taskUserName;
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

    /**
     * 异常上报
     */
    @ApiModelProperty(value = "异常上报 0 未上报 1 已上报")
    // @Deprecated
    // @Transient
    private Integer taskDataErrorUp;

    @ApiModelProperty(value = "任务编码")
    private String taskCode;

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

    @ApiModelProperty(value = "起点坐标")
    private String taskCoordinate;

    @ApiModelProperty(value = "采集目的")
    private String taskContent;

    @ApiModelProperty(value = "文件地址")
    @TableField(exist = false)
    @Transient
    private String taskFileAddr;

    /**
     * 采集行驶里程
     */
    @ApiModelProperty(value = "采集行驶里程（米）")
    private Integer taskDataMileage;

    @ApiModelProperty(value = "围栏code")
    private String electronicFenceCode;

    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;

    @ApiModelProperty(value = "结束时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime endTime;

    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_REPORT_STATUS}
     */
    @ApiModelProperty(value = "上报状态 字典event_report_status")
    private String reportStatus;

    @ApiModelProperty(value = "查询时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime queryTime;

    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;

    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;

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