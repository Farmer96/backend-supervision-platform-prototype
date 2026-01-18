package io.boot.fast.dao.mapper;

import java.time.LocalDateTime;
import java.util.List;

import io.boot.fast.dao.domain.dto.DashboardBaseParam;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunOutDto;
import io.boot.fast.dao.domain.entity.TaskRunOutInfo;
public interface TaskRunOutMapper extends BaseMapper<TaskRunOutInfo> {
/**
     * 查询出境任务记录统计
     *
     * @param start
     * @param end
     * @return
     */
    Integer queryOutTaskRunCount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /*
     * 任务数据列表
     */
    List<TaskRunOutDto> listSupervision(SupervisionListParam param);

    Integer queryOutRunErrorCount(@Param("param") DashboardBaseParam param);
}
