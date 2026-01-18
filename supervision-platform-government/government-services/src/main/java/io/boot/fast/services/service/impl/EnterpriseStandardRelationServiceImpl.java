package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.EnterpriseStandardRelation;
import io.boot.fast.dao.mapper.EnterpriseStandardRelationMapper;
import io.boot.fast.services.service.IEnterpriseStandardRelationService;
import org.springframework.stereotype.Service;

@Service
public class EnterpriseStandardRelationServiceImpl extends ServiceImpl<EnterpriseStandardRelationMapper, EnterpriseStandardRelation> implements IEnterpriseStandardRelationService {
}