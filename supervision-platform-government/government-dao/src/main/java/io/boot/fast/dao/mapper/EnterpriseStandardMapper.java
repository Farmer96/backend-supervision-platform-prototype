package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.api.government.model.req.EnterpriseStandardReq;
import io.boot.fast.dao.domain.entity.EnterpriseStandard;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EnterpriseStandardMapper extends BaseMapper<EnterpriseStandard> {

    List<EnterpriseStandard> listWithRelation(@Param("req") EnterpriseStandardReq req);
}