package io.boot.fast.dao.mapper;
import java.time.LocalDateTime;
import java.util.List;

import io.boot.fast.dao.domain.dto.DashboardBaseParam;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunShareDto;
import io.boot.fast.dao.domain.entity.TaskRunShareInfo;

public interface TaskRunShareMapper extends BaseMapper<TaskRunShareInfo> {
    /**
     * 查询共享任务记录统计
     *
     * @param start
     * @param end
     * @return
     */
    Integer queryshareTaskRunCount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    /*
     * 
     */
    List<TaskRunShareDto> listSupervision(SupervisionListParam param);

    Integer queryShareRunErrorCount(@Param("param") DashboardBaseParam param);
}
