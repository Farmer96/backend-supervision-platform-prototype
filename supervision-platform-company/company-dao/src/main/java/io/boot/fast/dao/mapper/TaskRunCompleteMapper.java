package io.boot.fast.dao.mapper;
import java.time.LocalDateTime;
import java.util.List;

import io.boot.fast.dao.domain.dto.DashboardBaseParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunCompleteDto;
import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;


@Mapper
public interface TaskRunCompleteMapper  extends BaseMapper<TaskRunCompleteInfo>{
    /**
     * 查询传输任务记录统计
     *
     * @param start
     * @param end
     * @return
     */
    Integer queryCompleteTaskRunCount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);


    List<TaskRunCompleteDto> listSupervision(SupervisionListParam param);

    Integer selectErrorCountWithTaskErrorBase(@Param("carVim") String carVim,
                                              @Param("taskCode") String taskCode,
                                              @Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime,
                                              @Param("taskSonCode") String taskSonCode);

    Integer queryCompleteRunErrorCount(@Param("param") DashboardBaseParam param);
}
