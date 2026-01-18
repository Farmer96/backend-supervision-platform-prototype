package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.DashboardBaseParam;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunSaveDto;
import io.boot.fast.dao.domain.entity.TaskRunSaveInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TaskRunSaveMapper extends BaseMapper<TaskRunSaveInfo> {
    /**
     * 查询传输任务记录统计
     *
     * @param start
     * @param end
     * @return
     */
    Integer querySaveTaskRunCount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /*
     * 任务数据列表
     */
    List<TaskRunSaveDto> listSupervision(SupervisionListParam param);

    Integer querySaveRunErrorCount(@Param("param") DashboardBaseParam param);

    Integer selectErrorCountWithTaskErrorBase(@Param("carVim") String carVim,
                                              @Param("taskCode") String taskCode,
                                              @Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime,
                                              @Param("taskSonCode") String taskSonCode);

}
