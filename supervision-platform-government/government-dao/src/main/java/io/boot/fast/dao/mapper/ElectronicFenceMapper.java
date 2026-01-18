package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import io.boot.fast.dao.domain.dto.FenceAreaCountDto;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * @author PC
 * @description 针对表【electronic_fence(电子围栏表)】的数据库操作Mapper
 * @createDate 2025-03-21 16:34:42
 * @Entity ElectronicFence
 */
@Mapper
public interface ElectronicFenceMapper extends BaseMapper<ElectronicFence> {

    /**
     * 根据区域编码统计围栏数据
     *
     * @param areaCode 区域编码,不传默认查询所有区域
     * @return
     */
    FenceAreaCountDto fenceStatisticsByAreaCode(@Param("companyId") Long companyId, @Param("areaCode") String areaCode, @Param("fenceType") Integer fenceType);

    /**
     * 根据区域编码统计使用的围栏数量
     *
     * @param areaCode
     * @return
     */
    Integer useFenceCount(@Param("companyId") Long companyId, @Param("areaCode") String areaCode,@Param("fenceType") Integer fenceType);

    /**
     * 查询围栏中使用的围栏列表
     *
     * @param fenceCodeSet
     * @return
     */
    Set<String> queryUseFenceSet(@Param("companyId") Long companyId, @Param("fenceCodeSet") Set<String> fenceCodeSet);

    /**
     * 查询围栏列表
     *
     * @param status
     * @return
     */
    List<ElectronicFence> selectElectronicFenceList(@Param("companyId") Long companyId, @Param("status") Integer status, @Param(Constants.WRAPPER) LambdaQueryWrapper<ElectronicFence> queryWrapper);

    /**
     * 围栏省市区域面积数量统计
     *
     * @return
     */
    List<FenceAreaCountDto> fenceProvinceAreaCountList(
        @Param("companyId") Long companyId, 
        @Param("areaCode") String areaCode, 
        @Param("fenceType") Integer fenceType,
        @Param("level") Integer level,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * 查询使用的围栏数量
     *
     * @param companyId 企业ID
     * @return
     */
    Integer queryUseFenceCount(@Param("companyId") Long companyId, @Param("fenceType") Integer fenceType);

    /**
     * 查询围栏总里程
     *
     * @param companyId 企业ID
     * @return
     */
    BigDecimal queryEffectiveFenceSumMileage(@Param("companyId") Long companyId, @Param("fenceType") Integer fenceType);

    /**
     * 查询围栏总面积
     *
     * @param companyId 企业ID
     * @return
     */
    BigDecimal queryEffectiveFenceSumArea(@Param("companyId") Long companyId, @Param("fenceType") Integer fenceType);
}




