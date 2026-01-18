package io.boot.fast.dao.mapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Mapper
public interface ComplianceTechnologyMapper extends BaseMapper<ComplianceTechnology> {

    /**
     * 根据 合规业务code查询关联技术列表
     *
     * @param businessCode
     * @return
     */
    List<ComplianceTechnology> selectListBusinessCode(@Param("businessCode") String businessCode);

}
