package io.boot.fast.dao.domain.dto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class InputTaskFenceDto {
    /**
     * 任务ID
     */
    @ApiModelProperty(value = "任务ID")
    private Long taskId;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 围栏ID
     */
    @ApiModelProperty(value = "围栏ID")
    private Long fenceId;
    /**
     * 围栏编码
     */
    @ApiModelProperty(value = "围栏编码")
    private String fenceCode;

    /*
     * 区域名称
     */
    @ApiModelProperty(value = "区域名称")
    private String eareName;

    /*
     *区域编码
     */
    @ApiModelProperty(value = "区域编码")
    private String eareCode;

    /**
     *状态
     */
    @ApiModelProperty(value = "状态")
    private Short status;
    /**
     * 围栏类型
     */
    @ApiModelProperty(value = "围栏类型:wl_type")
    private Integer fenceType;

    private String fenceType1;
    /**
     * 说明
     */
    @ApiModelProperty(value = "说明")
    private Integer remark;
    /**
     * 效验状态
     */
    @ApiModelProperty(value = "效验状态,0:失败,1:通过")
    private Integer verifyStatus;

    /**
     * 围栏数据
     */
    @ApiModelProperty(value = "围栏数据")
    private String fenceData;

    /**
     * 使用状态
     */
    @ApiModelProperty(value = "使用状态:0 未使用 1：已使用")
    private Integer useStatus;
}
