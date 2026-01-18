package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.StatisticsDataDto;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.entity.TaskSon;
import io.boot.fast.dao.domain.vo.TaskFencePz;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Mapper
public interface TaskInfoMapper extends BaseMapper<TaskInfo> {

    @Select("select nextval('task_info_id_seq')")
    Long getNewId();

    @Select("SELECT next_task_code(#{taskTypeCode})")
    String generateTaskCode(@Param("taskTypeCode") String taskTypeCode);

    /**
     * 查询围栏,车辆统计
     *
     * @param taskIdSet
     * @return
     */
    List<TaskInfo> selectFenceCarStatisticsByTaskIdSet(@Param("taskCodeSet") Set<String> taskCodeSet);

    /**
     * 顶级区域里程统计
     *
     * @return
     */
    List<StatisticsDataDto> topAreaSumMileage(@Param("areaCode") String areaCode);

    /**
     * 查询使用的围栏数量
     *
     * @return
     */
    Integer queryUseFenceCount(@Param("areaCodeList") List<String> areaCodeList);

    /**
     * 查询任务记录统计
     *
     * @param start
     * @param end
     * @return
     */
    Integer queryTaskRunCount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 查询子任务的数量
     *
     * @param start
     * @param end
     * @return
     */
    List<StatisticsDataDto> queryTaskSonCountList(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 查询子任务是否异常
     *
     * @param taskId
     * @return
     */
    List<TaskSon> selectSonStatusList(@Param("taskCode") String taskCode);

    /*
    查询正在运行任务的所有围栏
    */
    List<TaskFencePz> selectTaskFencePzs(@Param("date") LocalDateTime date);
}
