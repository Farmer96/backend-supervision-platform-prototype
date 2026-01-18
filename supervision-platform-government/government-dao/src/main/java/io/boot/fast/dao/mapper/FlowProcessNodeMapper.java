package io.boot.fast.dao.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.FlowProcessNode;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FlowProcessNodeMapper extends BaseMapper<FlowProcessNode> {

    /**
     * 批量插入流程节点记录表数据
     *
     * @param list
     * @return
     */
    int insertList(@Param("list") List<FlowProcessNode> list);


}