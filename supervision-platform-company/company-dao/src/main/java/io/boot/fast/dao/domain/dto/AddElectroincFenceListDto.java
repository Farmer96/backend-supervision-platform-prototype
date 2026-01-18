package io.boot.fast.dao.domain.dto;
import java.math.BigDecimal;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AddElectroincFenceListDto {
    /*
     * 任务编码
     */
    @ApiModelProperty("围栏编码")
    private String fenceCode;
    
    /*
     * 任务名称
     */
    @ApiModelProperty("围栏名称")
    private String fenceName;

    @ApiModelProperty("区域编码")
    private String FenceCityCode;

    @ApiModelProperty("区域名称")
    private String FenceCityName;

    /**
     * 围栏面积
     */
    @ApiModelProperty("围栏面积")
    private BigDecimal fenceArea;

    /**
     * 围栏里程
     */
    @ApiModelProperty("围栏里程")
    private BigDecimal mileage;

    /**
     * 围栏区域点
     */
    @ApiModelProperty("围栏区域点")
    private String fenceAreaPoint;

    /**
     * 围栏类型,字典:wl_type
     */
    @ApiModelProperty("围栏类型,字典:101政府,102自建")
    private Integer fenceType;

    /**
     * 围栏类型1,字典:wl_type
     */
    @ApiModelProperty("围栏类型1,字典:wl_type1")
    private String fenceType1;

    /**
     * 围栏类型2,字典:wl_type
     */
    @ApiModelProperty("围栏类型2,字典:wl_type2")
    private String fenceType2;

    /**
     * 围栏类型3,字典:wl_type
     */
    @ApiModelProperty("围栏类型3,字典:wl_type3")
    private String fenceType3;

    /**
     * 围栏预先检查结果类型 add hb 20250514
     */
    @ApiModelProperty("围栏预检查结果,字典:fence_chk_type")
    private String fenceChkType;

}
