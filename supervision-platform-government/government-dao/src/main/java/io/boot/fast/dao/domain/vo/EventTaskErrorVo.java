package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wzg
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventTaskErrorVo {
    @ApiModelProperty("异常原因")
    private String taskErrorText;
    @ApiModelProperty("异常code")
    private String taskErrorCode;
}
