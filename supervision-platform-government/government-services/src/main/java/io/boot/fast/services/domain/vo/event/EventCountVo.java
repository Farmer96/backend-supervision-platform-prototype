package io.boot.fast.services.domain.vo.event;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventCountVo {
    @ApiModelProperty("异常总数")
    private Integer total;
    @ApiModelProperty("申诉成功数")
    private Integer processed;
    @ApiModelProperty("申诉失败数")
    private Integer rejected;
    @ApiModelProperty("申诉中数")
    private Integer submit;
    @ApiModelProperty("未申诉数")
    private Integer waiting;

}
