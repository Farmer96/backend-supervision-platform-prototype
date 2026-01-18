package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import io.boot.fast.dao.domain.dto.FenceAreaCountDto;
import io.boot.fast.dao.domain.dto.QueryElectronicFenceDto;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import io.boot.fast.dao.domain.vo.QueryFenceTypeVo;
import io.boot.fast.dao.domain.vo.QueryFenceVo;
import io.boot.fast.dao.domain.vo.ReqFenceTreeAllVo;
import io.boot.fast.dao.domain.vo.ReqFenceTreeVo;
import io.boot.fast.dao.domain.vo.FenceAreaItem;
import java.time.LocalDateTime;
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
     * @param fenceType 围栏类型
     * @return
     */
    FenceAreaCountDto fenceStatisticsByAreaCode(@Param("areaCode") String areaCode,@Param("fenceType") Integer fenceType);

    /**
     * 查询围栏列表
     *
     * @param status
     * @return
     */
    List<ElectronicFence> selectElectronicFenceList(@Param("status") Integer status,@Param(Constants.WRAPPER) LambdaQueryWrapper<ElectronicFence> queryWrapper);

    /**
     * 查询围栏中使用的围栏列表
     *
     * @param fenceCodeSet
     * @return
     */
    Set<String> queryUseFenceSet(@Param("fenceCodeSet") Set<String> fenceCodeSet);

    /**
     * 根据区域编码统计使用的围栏数量
     *
     * @param areaCode
     * @return
     */
    Integer useFenceCount(@Param("areaCode") String areaCode,@Param("fenceType") Integer fenceType);

    /**
     * 围栏省市区域面积数量统计
     *
     * @return
     */
    List<FenceAreaCountDto> fenceProvinceAreaCountList(
        @Param("areaCode") String areaCode,
        @Param("fenceType") Integer fenceType,
        @Param("level") Integer level,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime);
    /*
     * 根据区域编码获取围栏
     */
    List<ElectronicFence> selectFenceListForEares(@Param("areaCodes") Set<String> areaCodes);

    /*
     * 获取围栏类型的目录树
     */
    List<FenceAreaItem> selectfenceTree(@Param("areaCode") String areaCode);

    /**
     * 多类型查询围栏数据
     * @param fenceType 围栏类型
     * @param fenceType1 围栏类型
     * @param fenceType2 围栏类型
     * @param fenceType3 围栏类型
     * @return
     */
    List<ReqFenceTreeVo> fenceTreeDataList(
        @Param("fencetype") String fenceType,
        @Param("fencetype1") String fenceType1,
        @Param("fencetype2") String fenceType2,
        @Param("fencetype3") String fenceType3
        );
    /**
     * 多类型查询围栏数据
     * @param fenceType 围栏类型
     * @param fenceType1 围栏类型
     * @param fenceType2 围栏类型
     * @param fenceType3 围栏类型
     * @return
     */
    List<ReqFenceTreeVo> fenceTreeDataListNotNull(
            @Param("fencetype") String fenceType,
            @Param("fencetype1") String fenceType1,
            @Param("fencetype2") String fenceType2,
            @Param("fencetype3") String fenceType3
            );

    /**
     * 多类型查询围栏数据EX
     * @param fenceType 围栏类型
     * @return
     */
    List<QueryFenceTypeVo> fenceTreeDataListEx();

    /**
     * 多类型查询围栏数据从围栏大类
     */
    List<QueryFenceTypeVo> fenceTreeDataForCode(@Param("fencetype") String fenceType);

    /**
     * 多类型查询围栏数据从围栏大类1
     */
    List<QueryFenceTypeVo> fenceTreeDataForCode1(@Param("fencetype") String fenceType,@Param("fencetype1") String fenceType1);
}




