package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.DashboardBaseParam;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunUseDto;
import io.boot.fast.dao.domain.entity.TaskRunUseInfo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TaskRunUseMapper extends BaseMapper<TaskRunUseInfo> {
    /**
     * 查询使用任务记录统计
     *
     * @param start
     * @param end
     * @return
     */
    Integer queryUseTaskRunCount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /*
     * 任务数据列表
     */
    List<TaskRunUseDto> listSupervision(SupervisionListParam param);

    Integer selectErrorCountWithTaskErrorBase(@Param("carVim") String carVim,
                                              @Param("taskCode") String taskCode,
                                              @Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime,
                                              @Param("taskSonCode") String taskSonCode);

    Integer queryUseRunErrorCount(@Param("param") DashboardBaseParam param);
}
