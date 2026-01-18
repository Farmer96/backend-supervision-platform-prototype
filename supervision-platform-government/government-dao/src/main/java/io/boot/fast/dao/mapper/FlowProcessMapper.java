package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.QueryDataCountDto;
import io.boot.fast.dao.domain.dto.QueryDataDto;
import io.boot.fast.dao.domain.entity.FlowProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FlowProcessMapper extends BaseMapper<FlowProcess> {

    @Select("select nextval('flow_process_id_seq')")
    Long getNewId();

    /**
     * 查询工作流各业务待审批的数据条数
     *
     * @return
     */
    List<QueryDataDto> queryFlowBusinessType();

    /**
     * 查询月份的审批统计,key:month,valueOne:business_type,valueTwo:count
     *
     * @param year 指定年份
     * @return
     */
    List<QueryDataCountDto> queryMonthFlowList(@Param("year") Integer year);
}