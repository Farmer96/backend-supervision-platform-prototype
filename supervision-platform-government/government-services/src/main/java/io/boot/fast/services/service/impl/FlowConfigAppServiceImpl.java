package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.FlowConfigApp;
import io.boot.fast.dao.mapper.FlowConfigAppMapper;
import io.boot.fast.services.service.IFlowConfigAppService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FlowConfigAppServiceImpl extends ServiceImpl<FlowConfigAppMapper, FlowConfigApp> implements IFlowConfigAppService {

}
