package io.boot.fast.dao.domain.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 查询车辆管理列表
 */
@Data
public class QueryCarManageDto {
    /**
     * 围栏编码
     */
    @ApiModelProperty("围栏编码")
    private String electronicFenceCode;
    /**
     * 车辆vim码
     */
    @ApiModelProperty("车辆vim码")
    private String carVim;
    /**
     * 车辆状态,0:异常,1:正常
     */
    @ApiModelProperty("车辆状态,0:异常,1:正常")
    private Integer errorStatus;
    /**
     * 进入围栏时间开始,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("进入围栏时间开始,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTimeStart;
    /**
     * 进入围栏时间结束,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("进入围栏时间结束,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTimeEnd;
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
    /**
     * 车辆型号
     */
    @ApiModelProperty("车辆型号")
    private String carParam;
    /**
     * 收集状态,0:关闭,1:开启
     */
    @ApiModelProperty("收集状态,0:关闭,1:开启")
    private Integer collectStatus;

    /**
     * 车辆类型
     */
    @ApiModelProperty("车辆类型")
    private String carType;

    @ApiModelProperty("空闲时间")
    private Integer IdleMinute;

    @ApiModelProperty("闲置状态 0闲置中  1采集中")
    private String workStatus;
}
