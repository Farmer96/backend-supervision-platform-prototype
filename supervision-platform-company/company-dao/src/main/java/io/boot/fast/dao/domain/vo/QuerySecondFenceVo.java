package io.boot.fast.dao.domain.vo;
import java.util.ArrayList;
import java.util.List;
import io.boot.fast.dao.domain.vo.QueryThreeFenceVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QuerySecondFenceVo {
    @ApiModelProperty("围栏类型")
    private String fencetype;
    @ApiModelProperty("围栏类型名称")
    private String fenceTypeName;
    @ApiModelProperty("围栏类型编码")
    private List<QueryThreeFenceVo> childList = new ArrayList<>();
}
