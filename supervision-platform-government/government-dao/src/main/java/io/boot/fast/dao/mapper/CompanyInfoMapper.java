package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import io.boot.fast.dao.domain.vo.CompanyStatisticsVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author qq
 */
public interface CompanyInfoMapper extends BaseMapper<CompanyInfo> {

    List<CompanyListVo> selectPageList(CompanyListDto param);

    CompanyStatisticsVo companyCountStatistics(@Param("startTime") LocalDateTime startTime , @Param("endTime") LocalDateTime endTime);

    List<CompanyStatisticsVo> companyStatistics(@Param("year") Integer year);

    List<Map<String, Object>> companyOverview();
}
