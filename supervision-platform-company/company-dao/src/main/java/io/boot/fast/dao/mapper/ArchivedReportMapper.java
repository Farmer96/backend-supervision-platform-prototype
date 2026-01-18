package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.ArchivedReport;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author wzg
 */
public interface ArchivedReportMapper extends BaseMapper<ArchivedReport> {
    @Select("select nextval('archived_report_id_seq')")
    Long getNewId();

    @Select("SELECT next_task_code(#{taskTypeCode})")
    String generateTaskCode(@Param("taskTypeCode") String taskTypeCode);
}
