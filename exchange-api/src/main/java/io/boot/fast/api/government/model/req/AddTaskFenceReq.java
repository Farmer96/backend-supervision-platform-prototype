package io.boot.fast.api.government.model.req;

import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 添加任务车辆表
 */
@Data
public class AddTaskFenceReq {
    /**
     * 任务ID
     */
    @ApiModelProperty(value = "任务ID")
    private Long taskId;

    /**
     * 任务Code
     */
    @ApiModelProperty(value = "任务Code")
    private String taskCode;

    /**
     * 围栏ID
     */
    @ApiModelProperty(value = "围栏ID")
    @NotNull(message = "围栏ID不能为空")
    private Long fenceId;
    /**
     * 围栏编码
     */
    @ApiModelProperty(value = "围栏编码")
    @NotBlank(message = "围栏编码不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private String fenceCode;

    /*
     * 围栏区域名称
     */
    @ApiModelProperty(value = "围栏区域名称")
    private String eareName;

    /*
     * 围栏区域编码
     */
    @ApiModelProperty(value = "围栏区域编码")
    private String eareCode;

    /**
     *
     */
    @ApiModelProperty(value = "")
    private Short status;
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
    /**
     * 围栏类型,字典:wl_type
     */
    @ApiModelProperty(value = "围栏类型,字典:wl_type")
    private Integer fenceType;

    @ApiModelProperty(value = "围栏子类")
    private String fenceType1;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private Integer remark;
    /**
     * 校验状态,0:异常,1:正常
     */
    @ApiModelProperty(value = "校验状态,0:异常,1:正常")
    private Integer verifyStatus;

    @ApiModelProperty(value = "围栏面积")
    private BigDecimal fenceArea;

    @ApiModelProperty(value = "围栏公里")
    private BigDecimal mileage;

    @ApiModelProperty(value = "围栏数据")
    private String fenceData;
}
