package io.boot.fast.dao.mapper;

import java.time.LocalDateTime;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.TaskRunOutInfo;
public interface TaskRunOutMapper extends BaseMapper<TaskRunOutInfo> {
    Integer queryOutTaskRunCount(@Param("cpmponyid") Long cpmponyid,@Param("taskCode") String taskCode,@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    Map<String, Object> sumOutDataSize(@Param("areaCode") String areaCode);
}
