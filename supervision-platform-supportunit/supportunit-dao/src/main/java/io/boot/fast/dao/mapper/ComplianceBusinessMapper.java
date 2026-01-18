package io.boot.fast.dao.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;

public interface ComplianceBusinessMapper extends BaseMapper<ComplianceBusiness> {
    @Select("select nextval('compliance_business_id_seq')")
    Long getNewId();

    @Select("SELECT next_task_code(#{taskTypeCode})")
    String generateTaskCode(@Param("taskTypeCode") String taskTypeCode);
}
