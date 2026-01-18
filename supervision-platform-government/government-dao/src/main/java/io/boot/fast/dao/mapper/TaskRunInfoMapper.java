package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.TaskRunInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface TaskRunInfoMapper extends BaseMapper<TaskRunInfo> {
    Map<String, Object> sumTaskDataSize(@Param("areaCode") String areaCode);
}