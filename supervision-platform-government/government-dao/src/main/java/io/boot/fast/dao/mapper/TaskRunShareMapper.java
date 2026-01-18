package io.boot.fast.dao.mapper;
import java.time.LocalDateTime;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.TaskRunShareInfo;

public interface TaskRunShareMapper extends BaseMapper<TaskRunShareInfo> {
    Integer queryshareTaskRunCount(@Param("cpmponyid") Long cpmponyid,@Param("taskCode") String taskCode,@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    Map<String, Object> sumShareDataSize(@Param("areaCode") String areaCode);
}
