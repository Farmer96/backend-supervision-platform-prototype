package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.TaskSchedulingInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskSchedulingInfoMapper extends BaseMapper<TaskSchedulingInfo> {
}