package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import io.boot.fast.dao.domain.entity.EnterpriseStandard;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EnterpriseStandardMapper extends BaseMapper<EnterpriseStandard> {
    List<EnterpriseStandard> selectListWithLatestDate(@Param(Constants.WRAPPER) Wrapper<EnterpriseStandard> wrapper);
}