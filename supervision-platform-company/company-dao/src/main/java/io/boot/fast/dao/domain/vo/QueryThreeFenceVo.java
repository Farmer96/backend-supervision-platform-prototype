package io.boot.fast.dao.domain.vo;
import io.boot.fast.dao.domain.vo.ReqFenceTreeVo;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import lombok.Data;
import java.util.List;

@Data
public class QueryThreeFenceVo {
    @ApiModelProperty("围栏类型")
    private String fencetype;
    @ApiModelProperty("围栏类型名称")
    private String fenceTypeName;
    @ApiModelProperty("围栏类型编码")
    private List<ReqFenceTreeVo> childList = new ArrayList<>();
}
