package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.AptitudeFlowListParam;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.AptitudeFlowListVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author qq
 */
public interface CompanyAptitudeMapper extends BaseMapper<CompanyAptitude> {

    List<AptitudeFlowListVo> flowList(AptitudeFlowListParam param);

    /**
     * 统计企业申请状态
     *
     * @param companyId 企业ID
     * @return 统计集合
     */
    AptitudeCountVo aptitudeCountByCompanyId(@Param("companyId") Long companyId);

}
