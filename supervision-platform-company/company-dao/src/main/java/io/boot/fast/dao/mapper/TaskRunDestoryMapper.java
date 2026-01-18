package io.boot.fast.dao.mapper;

import java.time.LocalDateTime;
import java.util.List;

import io.boot.fast.dao.domain.dto.DashboardBaseParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunDestoryDto;
import io.boot.fast.dao.domain.entity.TaskRunDestoryInfo;

@Mapper
public interface TaskRunDestoryMapper extends BaseMapper<TaskRunDestoryInfo> {
/**
     * 查询传输任务记录统计
     *
     * @param start
     * @param end
     * @return
     */
    Integer queryDestoryTaskRunCount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<TaskRunDestoryDto> listSupervision(SupervisionListParam param);

    Integer queryDestoryRunErrorCount(@Param("param") DashboardBaseParam param);
}
