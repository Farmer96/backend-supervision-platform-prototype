package io.boot.fast.dao.domain.vo;
import javax.validation.constraints.NotBlank;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 自建围栏与政府下发围栏对比判断是否在政府下发围栏中
 */
@Data
public class FenceGeoCheckVo {
    /**
     * 围栏编号
     */
    @NotBlank(message = "围栏编号不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    @ApiModelProperty("围栏编号")
    private String fenceCode;
    @ApiModelProperty("围栏状态:100在政府围栏中,101没有在政府围栏中")
    private Integer status;
}
