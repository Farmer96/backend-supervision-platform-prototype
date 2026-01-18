package io.boot.fast.dao.domain.vo;

import java.time.LocalDateTime;
import java.util.List;

import cn.hutool.core.date.DateTime;
import io.boot.fast.dao.domain.entity.SysDictData;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/*
 *加分减分
 */

@Data
public class ComplanyFractionBaseVo {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("类型名称")
    private String typeName;

    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty("权重")
    private Integer weight;

    @ApiModelProperty("周期")
    private Integer cycleYears;
    
    @ApiModelProperty("风险等级")
    private List<SysDictData> riskLevels;

    @ApiModelProperty("合规等级")
    private List<SysDictData> complianceLevels;
}
