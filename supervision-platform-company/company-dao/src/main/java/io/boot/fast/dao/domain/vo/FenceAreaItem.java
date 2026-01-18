package io.boot.fast.dao.domain.vo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
@Data
public class FenceAreaItem {
    @ApiModelProperty("区域编码")
    private String code;
    @ApiModelProperty("区域名称")
    private String name;
    @ApiModelProperty("level")
    private Integer level;
}
