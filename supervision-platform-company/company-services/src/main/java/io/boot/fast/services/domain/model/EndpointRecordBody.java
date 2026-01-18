package io.boot.fast.services.domain.model;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author qq
 */
@Data
public class EndpointRecordBody {
    @ApiModelProperty(value = "车辆vin码", required = true)
    private String carVim;
    @ApiModelProperty("车辆类型")
    private String carType;
    @ApiModelProperty(value = "围栏编码", required = true)
    private String fenceCode;
    @ApiModelProperty(value = "数据类型,300 轨迹,301 图片", required = true) //taskDataType
    private String taskDataType;
    @ApiModelProperty(value = "文件类型,100 数据流", required = true)
    private String taskDataFileType;
    @ApiModelProperty(value = "数据地址", required = true)
    private String taskDataFile;
    @ApiModelProperty(value = "文件名称", required = true)
    private String taskFileName;
    @ApiModelProperty(value = "文件名称1", required = true) //采集上传的附加文件1
    private String taskDataFile1;
    @ApiModelProperty(value = "当前位置", required = true)
    private String taskCoordinate;
    @ApiModelProperty(value = "数据大小（M）", required = true)
    private Double taskDataSize;
    @ApiModelProperty(value = "采集时长(秒)", required = true)
    private Integer dataDuration;
    @ApiModelProperty(value = "采集行驶里程（米）", required = true)
    private Integer dataMileage;
    @ApiModelProperty(value = "采集目的")
    private String taskContent;
    @ApiModelProperty(value = "采集人")
    private String taskUserName;
    @ApiModelProperty(value = "日志数据校验结果")
    private String dataValidation;
    @ApiModelProperty(value = "校验错误Code")
    private String taskErrorCode;
    @ApiModelProperty(value = "校验错误")
    private String taskErrorText;
    @ApiModelProperty(value = "任务编码",required = true)
    private String taskCode;
}
