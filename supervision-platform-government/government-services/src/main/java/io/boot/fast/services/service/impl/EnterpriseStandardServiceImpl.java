package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.EnterpriseStandardReq;
import io.boot.fast.dao.domain.entity.EnterpriseStandard;
import io.boot.fast.dao.mapper.EnterpriseStandardMapper;
import io.boot.fast.services.service.IEnterpriseStandardService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Service
public class EnterpriseStandardServiceImpl extends ServiceImpl<EnterpriseStandardMapper, EnterpriseStandard> implements IEnterpriseStandardService {
    @Resource
    private EnterpriseStandardMapper enterpriseStandardMapper;

    @Override
    public List<EnterpriseStandard> listWithRelation(EnterpriseStandardReq enterpriseStandardReq) {
        return enterpriseStandardMapper.listWithRelation(enterpriseStandardReq);
    }
}