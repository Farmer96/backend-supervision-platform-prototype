package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.CompanySubject;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author wzg
 */
public interface CompanySubjectMapper extends BaseMapper<CompanySubject> {

    @Select("SELECT next_task_code(#{taskTypeCode})")
    String generateTaskCode(@Param("taskTypeCode") String taskTypeCode);
}
