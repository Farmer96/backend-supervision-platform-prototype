package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.CompanyTraining;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author wzg
 */
public interface CompanyTrainingMapper extends BaseMapper<CompanyTraining> {

    @Select("SELECT next_task_code(#{taskTypeCode})")
    String generateTaskCode(@Param("taskTypeCode") String taskTypeCode);
}
