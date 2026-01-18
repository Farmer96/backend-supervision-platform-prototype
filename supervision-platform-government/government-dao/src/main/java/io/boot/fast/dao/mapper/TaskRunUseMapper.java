package io.boot.fast.dao.mapper;

import java.time.LocalDateTime;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.TaskRunUseInfo;

public interface TaskRunUseMapper extends BaseMapper<TaskRunUseInfo> {
    Integer queryUseTaskRunCount(@Param("cpmponyid") Long cpmponyid,@Param("taskCode") String taskCode,@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    Map<String, Object> sumFileDataSize(@Param("areaCode") String areaCode);
}
