package io.boot.fast.dao.mapper;

import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface ComplianceTechnologyMapper extends BaseMapper<ComplianceTechnology> {
    @Select("select nextval('compliance_technology_id_seq')")
    Long getNewId();

    @Select("SELECT next_task_code(#{taskTypeCode})")
    String generateTaskCode(@Param("taskTypeCode") String taskTypeCode);

    List<ComplianceBusiness> complianceBusinessListByTechCode(String techCode);

    List<ComplianceTechnology> complianceTechnologyListByBusinessCode(String businessCode);
}
