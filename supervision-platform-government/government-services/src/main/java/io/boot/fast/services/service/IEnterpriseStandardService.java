package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.EnterpriseStandardReq;
import io.boot.fast.dao.domain.entity.EnterpriseStandard;

import java.util.List;

public interface IEnterpriseStandardService extends IService<EnterpriseStandard> {
    List<EnterpriseStandard> listWithRelation(EnterpriseStandardReq enterpriseStandardReq);
}