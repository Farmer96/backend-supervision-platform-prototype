package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.TaskSon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TaskSonMapper extends BaseMapper<TaskSon> {
    List<TaskSon> queryTaskStatisticsList(@Param("taskSon") TaskSon taskSon, @Param("startTime") LocalDateTime start, @Param("endTime") LocalDateTime end);
}
