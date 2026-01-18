package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author qq
 */
public interface CompanyAptitudeMapper extends BaseMapper<CompanyAptitude> {
    @Select("select nextval('company_aptitude_id_seq')")
    Long getNewId();

    @Select("SELECT next_task_code(#{taskTypeCode})")
    String generateTaskCode(@Param("taskTypeCode") String taskTypeCode);

    /**
     * 统计企业申请状态
     *
     * @param companyId 企业ID
     * @return 统计集合
     */
    AptitudeCountVo aptitudeCountByCompanyId(@Param("companyId") Long companyId);
}
