package io.boot.fast.services.domain.vo.basearea;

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
public class AreaVo {

    @ApiModelProperty("区域编码")
    private String code;
    @ApiModelProperty("区域名称")
    private String name;
}
