package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 电子围栏推送接口参数
 */
@Data
public class ElectronicFencePushRes {
    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;

    /**
     * 围栏编号
     */
    @ApiModelProperty("围栏编号")
    private String fenceCode;

    /**
     * 围栏名称
     */
    @ApiModelProperty("围栏名称")
    private String fenceName;

    /**
     * 围栏区域名称
     */
    @ApiModelProperty("围栏区域名称")
    private String fenceCityName;

    /**
     * 围栏区域编码
     */
    @ApiModelProperty("围栏区域编码")
    private String fenceCityCode;

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private Long fenceUserId;

    /**
     * 生效时间
     */
    @ApiModelProperty("生效时间")
    private LocalDateTime fenceStartTime;

    /**
     * 围栏类型,字典:wl_type
     */
    @ApiModelProperty("围栏类型,字典:wl_type")
    private Integer fenceType;

    /**
     * 有效期
     */
    @ApiModelProperty("有效期")
    private Integer fenceValidity;

    /**
     * 流程ID
     */
    @ApiModelProperty("流程ID")
    private String fenceProcessId;

    /**
     * 流程状态:字典:process_status
     */
    @ApiModelProperty("流程状态:字典:process_status")
    private String fenceProcessStatus;

    /**
     * 状态，围栏状态:wl_status
     */
    @ApiModelProperty("状态，围栏状态:wl_status")
    private Integer status;

    /**
     * 围栏面积
     */
    @ApiModelProperty("围栏面积")
    private BigDecimal fenceArea;

    /**
     * 文件列表
     */
    @ApiModelProperty("文件列表")
    private List<ElectronicFenceFilePushRes> fenceFileList;
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
}
