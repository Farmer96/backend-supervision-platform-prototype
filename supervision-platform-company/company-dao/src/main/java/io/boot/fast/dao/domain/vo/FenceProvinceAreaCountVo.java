package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 围栏省市区域面积数量统计
 */
@ApiModel("围栏省市区域面积数量统计")
@Data
public class FenceProvinceAreaCountVo {
    /**
     * 省名称列表
     */
    @ApiModelProperty("省名称列表")
    private List<String> provinceList;
    /**
     * 面积列表
     */
    @ApiModelProperty("面积列表")
    private List<BigDecimal> areaList;

    /**
     * 面积列表
     */
    @ApiModelProperty("里程列表")
    private List<BigDecimal> mileageList;

    /**
     * 数量列表
     */
    @ApiModelProperty("数量列表")
    private List<Integer> countList;
}
