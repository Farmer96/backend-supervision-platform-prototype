package io.boot.fast.services.domain.vo.basearea;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AreaTree {

    @ApiModelProperty("区域编码")
    private String code;
    @ApiModelProperty("区域名称")
    private String name;
    @ApiModelProperty("上级区域编码")
    private String parentCode;
    @ApiModelProperty("下级区域")
    private List<AreaTree> children;

}
