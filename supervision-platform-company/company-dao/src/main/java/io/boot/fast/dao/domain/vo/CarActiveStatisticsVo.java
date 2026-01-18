package io.boot.fast.dao.domain.vo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 车辆活跃度统计
 */
@ApiModel("车辆活跃度统计")
@Data
public class CarActiveStatisticsVo {
    /**
     * 统计的时间
     */
    @ApiModelProperty("统计的时间,格式:yyyy-MM-dd")
//    @JSONField(format = "yyyy-MM-dd")
//    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private String startTime;
    /**
     * 车辆数量
     */
    @ApiModelProperty("车辆数量")
    private Integer carCount;
}
