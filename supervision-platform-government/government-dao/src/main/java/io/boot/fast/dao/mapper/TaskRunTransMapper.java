package io.boot.fast.dao.mapper;

import java.time.LocalDateTime;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import io.boot.fast.dao.domain.entity.TaskRunTransInfo;

@Mapper
public interface TaskRunTransMapper extends BaseMapper<TaskRunTransInfo>{

    Integer queryTransRunCount(@Param("cpmponyid") Long cpmponyid, @Param("taskCode") String taskCode,
    @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    Map<String, Object> sumTransDataSize(@Param("areaCode") String areaCode);
}
