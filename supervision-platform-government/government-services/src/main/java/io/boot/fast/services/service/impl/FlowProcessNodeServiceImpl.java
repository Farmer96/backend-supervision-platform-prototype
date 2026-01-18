package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.FlowProcessNode;
import io.boot.fast.dao.mapper.FlowProcessNodeMapper;
import io.boot.fast.services.service.IFlowProcessNodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FlowProcessNodeServiceImpl extends ServiceImpl<FlowProcessNodeMapper, FlowProcessNode> implements IFlowProcessNodeService {

}
