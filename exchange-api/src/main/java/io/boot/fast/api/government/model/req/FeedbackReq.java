package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FeedbackReq {

    @ApiModelProperty(value = "问题类型1：企业端 2：合规端")
    private Integer exceptionType;

    @ApiModelProperty(value = "优先级")
    private Integer priorityLevel;

    @ApiModelProperty(value = "异常日志id")
    private Integer taskErrorId;

    @ApiModelProperty(value = "任务子类编码")
    private String taskSonCode;

    @ApiModelProperty(value = "合规企业id")
    private Long companyId;

    @ApiModelProperty(value = "合规企业名称")
    private String serviceCompanyName;


    @ApiModelProperty(value = "拒绝原因")
    private String rejectReason;

    @ApiModelProperty(value = "问题描述")
    private String problemDesc;

    /**
     * 整改措施
     */
    @ApiModelProperty(value = "整改措施")
    private String correctiveMeasure;

    @ApiModelProperty(value = "附件名")
    private String fileName;

    @ApiModelProperty(value = "附件地址")
    private String fileUrl;

    @ApiModelProperty(value = "异常发起方")
    private String errorSource;

    @ApiModelProperty(value = "异常ids")
    private List<Integer> taskErrorIds;
}
