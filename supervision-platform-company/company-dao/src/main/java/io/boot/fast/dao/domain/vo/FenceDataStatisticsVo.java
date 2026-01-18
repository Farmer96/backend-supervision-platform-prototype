package io.boot.fast.dao.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 围栏统计接口
 */
@Data
public class FenceDataStatisticsVo {

    //围栏数量
    private Integer fenceCount;

    //围栏面积
    private BigDecimal fenceAreaSum;

    //围栏里程
    private BigDecimal fenceMileageSum;

    //围栏启用占比
    private List<FenceEnableProportionVo> fenceEnableProportionList;


}
