package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.CompanySubject;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import org.apache.ibatis.annotations.Param;

/**
 * @author qq
 */
public interface CompanySubjectMapper extends BaseMapper<CompanySubject> {

    /**
     * 统计企业申请状态
     *
     * @param companyId 企业ID
     * @return 统计集合
     */
    AptitudeCountVo subjectCountByCompanyId(@Param("companyId") Long companyId);

}
