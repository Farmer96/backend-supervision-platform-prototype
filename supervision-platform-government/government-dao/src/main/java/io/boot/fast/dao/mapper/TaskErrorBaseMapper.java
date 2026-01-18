package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.EventStatisticsDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TaskErrorBaseMapper extends BaseMapper<TaskErrorBase> {

    List<EventStatisticsDto> statisticsEventByMonth(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    List<TaskErrorBase> listEventByAreaCode(@Param("last") LocalDateTime last, @Param("areaCode") String areaCode);

    List<EventListDto> listEvent(EventListParam param);

    List<EventTaskErrorVo> getTaskErrorTextList();
}