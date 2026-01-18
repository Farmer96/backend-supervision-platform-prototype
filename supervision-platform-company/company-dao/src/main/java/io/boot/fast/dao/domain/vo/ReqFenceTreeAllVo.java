package io.boot.fast.dao.domain.vo;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import io.swagger.annotations.ApiModelProperty;

@Data
public class ReqFenceTreeAllVo {
    @ApiModelProperty("围栏ID")
    private Long fenceid;
    @ApiModelProperty("围栏类型")
    private String fencetype;
    @ApiModelProperty("围栏类型")
    private String fencetype1;
    @ApiModelProperty("上级围栏类型")
    private String parfencetype;
    @ApiModelProperty("围栏类型名称")
    private String fencetypeName;
    @ApiModelProperty("围栏名称")
    private String fenceName;
    @ApiModelProperty("围栏编码")
    private String fenceCode;
    @ApiModelProperty("区域编码")
    private String eareCode;
    @ApiModelProperty("区域名称")
    private String eareName;
    @ApiModelProperty("围栏数据")
    private String fenceData;
    @ApiModelProperty("围栏数据下级")
    private List<ReqFenceTreeAllVo> children = new ArrayList<>();
}
