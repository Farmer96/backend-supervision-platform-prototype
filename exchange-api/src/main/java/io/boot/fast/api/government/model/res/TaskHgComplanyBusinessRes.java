package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskHgComplanyBusinessRes {

    @ApiModelProperty("合规企业编码")
    private String complanyCode;

   @ApiModelProperty("合规企业名称")
    private String complanyName;

    @ApiModelProperty("合规企业状态")
    private String status;

    @ApiModelProperty("合规企业ID")
    private Long complanyId;

    @ApiModelProperty("合规业务编码")
    private String busineCode;

    @ApiModelProperty("合规业务名称")
    private String busineName;

    @ApiModelProperty("合规业务状态")
    private String complanyModuleStatus;

    @ApiModelProperty("关联任务子类")
    private String taskSonCode;

    @ApiModelProperty("履约结束时间")
    private LocalDateTime performanceEnd;

    @ApiModelProperty("流程状态")
    private Integer processStatus;

    /**
     * 履约开始时间
     */
    @ApiModelProperty(value = "履约开始时间")
    private LocalDateTime performanceStart;
}

