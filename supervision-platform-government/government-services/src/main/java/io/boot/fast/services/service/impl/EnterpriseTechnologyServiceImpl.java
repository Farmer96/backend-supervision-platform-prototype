package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.EnterpriseTechnology;
import io.boot.fast.dao.mapper.EnterpriseTechnologyMapper;
import io.boot.fast.services.service.IEnterpriseTechnologyService;
import org.springframework.stereotype.Service;

@Service
public class EnterpriseTechnologyServiceImpl extends ServiceImpl<EnterpriseTechnologyMapper, EnterpriseTechnology> implements IEnterpriseTechnologyService {
}