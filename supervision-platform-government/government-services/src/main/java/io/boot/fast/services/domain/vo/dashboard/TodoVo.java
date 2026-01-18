package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoVo {

    @ApiModelProperty("业务环节")
    private String business;
    @ApiModelProperty("业务code")
    private String businessType;
    @ApiModelProperty("申请情况")
    private String applyStatus;
    @ApiModelProperty("申请情况code")
    private String applyStatusCode;
    @ApiModelProperty("申请时间")
    private LocalDateTime applyTime;
}
