package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.FlowCustomConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FlowCustomConfigMapper extends BaseMapper<FlowCustomConfig> {


    /**
     * 根据应用类型编码查询流程配置列表
     */
    @Select("SELECT fcc.* FROM flow_custom_config fcc " +
            "WHERE EXISTS (SELECT 1 FROM flow_config_app fca WHERE fca.flow_config_id = fcc.id AND fca.type_code = #{typeCode}) " +
            "and fcc.status != 0 ORDER BY fcc.create_time DESC")
    List<FlowCustomConfig> selectByAppTypeCode(@Param("typeCode") String typeCode);
}
