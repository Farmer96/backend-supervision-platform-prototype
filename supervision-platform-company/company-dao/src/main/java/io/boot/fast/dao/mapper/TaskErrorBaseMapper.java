package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.TimeCountDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TaskErrorBaseMapper extends BaseMapper<TaskErrorBase> {

    List<TimeCountDto> countProcessed(@Param("businessType") String businessType, @Param("startDate") LocalDate startDate, @Param("appealStatus") List<String> appealStatus);

    List<EventListDto> listEvent(EventListParam param);

    void updateIsFeedBack(@Param("id") Long id);

    List<TimeCountDto> countProcessedNew(@Param("startDate") LocalDate startDate);

    List<EventTaskErrorVo> getTaskErrorTextList();

    List<TimeCountDto> countErrorProcessed(@Param("businessType") String businessType, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("isProcessed") boolean b);

    Integer countErrorProcessedTotal(@Param("businessType") String businessType, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("isProcessed") boolean b);
}