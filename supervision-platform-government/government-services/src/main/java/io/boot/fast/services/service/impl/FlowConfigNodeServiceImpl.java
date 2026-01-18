package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.FlowConfigNode;
import io.boot.fast.dao.mapper.FlowConfigNodeMapper;
import io.boot.fast.services.service.IFlowConfigNodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FlowConfigNodeServiceImpl extends ServiceImpl<FlowConfigNodeMapper, FlowConfigNode> implements IFlowConfigNodeService {

}
