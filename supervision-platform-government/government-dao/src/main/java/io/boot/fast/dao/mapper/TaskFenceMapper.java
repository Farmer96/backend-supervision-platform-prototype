package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.TaskFence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TaskFenceMapper extends BaseMapper<TaskFence> {
    @Select({
            "<script>",
            "SELECT DISTINCT fence_code FROM task_fence WHERE task_code IN ",
            "<foreach collection='taskCodes' item='taskCode' open='(' separator=',' close=')'>",
            "#{taskCode}",
            "</foreach>",
            "</script>"
    })
    List<String> selectFenceCodesByTaskCodes(@Param("taskCodes") List<String> taskCodes);
}
