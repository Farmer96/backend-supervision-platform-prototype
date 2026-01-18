package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.QueryDataDto;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.entity.TaskSon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

@Mapper
public interface TaskInfoMapper extends BaseMapper<TaskInfo> {

    @Select("select nextval('task_info_id_seq')")
    Long getNewId();

    /**
     * 查询围栏,车辆统计
     *
     * @param taskIdSet
     * @return
     */
    List<TaskInfo> selectFenceCarStatisticsByTaskIdSet(@Param("taskIdSet") Set<Long> taskIdSet);

    /**
     * 根据任务列表查询围栏数量
     *
     * @param taskIdSet 任务列表
     * @return
     */
    List<QueryDataDto> getTaskFenceCountByTaskId(@Param("taskIdSet") Set<Long> taskIdSet);

    /**
     * 获取任务下的车辆数量
     *
     * @param taskIdSet 任务ID
     * @return
     */
    List<QueryDataDto> getTaskCarCountByTaskId(@Param("taskIdSet") Set<Long> taskIdSet);

    /**
     * 查询子任务是否异常
     *
     * @param taskId
     * @return
     */
    List<TaskSon> selectSonStatusList(@Param("taskId") Long taskId);

    /**
     * 查询子任务是否异常
     *
     * @param busineCode
     * @return
     */
    List<TaskInfo> selectListByBusineCode(@Param("busineCode") String busineCode);
}
