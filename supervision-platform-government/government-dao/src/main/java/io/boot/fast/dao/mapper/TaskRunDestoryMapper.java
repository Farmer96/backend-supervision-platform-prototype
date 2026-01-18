package io.boot.fast.dao.mapper;

import java.time.LocalDateTime;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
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
    Integer queryDestoryTaskRunCount(@Param("cpmponyid") Long cpmponyid,@Param("taskCode") String taskCode,@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    Map<String, Object> sumDestoryDataSize(@Param("areaCode") String areaCode);
}
