package io.boot.fast.dao.mapper;

import java.time.LocalDateTime;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;

@Mapper
public interface TaskRunCompleteMapper extends BaseMapper<TaskRunCompleteInfo>{
    Integer queryCompleteTaskRunCount(@Param("cpmponyid") Long cpmponyid,@Param("taskCode") String taskCode,@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);


    Map<String, Object> sumCompleteDataSize(@Param("areaCode") String areaCode);
}
