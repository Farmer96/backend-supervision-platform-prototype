package io.boot.fast.services.service.impl;


import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.FlowType;
import io.boot.fast.dao.mapper.FlowTypeMapper;
import io.boot.fast.services.service.IFlowTypeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FlowTypeServiceImpl extends ServiceImpl<FlowTypeMapper, FlowType>
        implements IFlowTypeService {

    @Override
    public R<Void> enableFlowType(Long id) {
        FlowType flowType = this.getById(id);
        if (flowType == null) {
            return R.error("流程类型不存在");
        }

        flowType.setStatus(1);
        flowType.setUpdateTime(LocalDateTime.now());
        this.updateById(flowType);

        return R.success();
    }

    @Override
    public R<Void> disableFlowType(Long id) {
        FlowType flowType = this.getById(id);
        if (flowType == null) {
            return R.error("流程类型不存在");
        }

        flowType.setStatus(0);
        flowType.setUpdateTime(LocalDateTime.now());
        this.updateById(flowType);

        return R.success();
    }

    @Override
    public R<PageResult<FlowType>> getFlowTypePage(FlowType flowType) {
        List<FlowType> typeList = this.list(
                Wrappers.<FlowType>lambdaQuery()
                        .like(StringUtils.hasText(flowType.getFlowTypeName()),
                                FlowType::getFlowTypeName, flowType.getFlowTypeName())
                        .like(StringUtils.hasText(flowType.getModuleName()),
                                FlowType::getModuleName, flowType.getModuleName())
                        .eq(flowType.getStatus() != null, FlowType::getStatus, flowType.getStatus())
                        .orderByDesc(FlowType::getCreateTime)
        );

        return R.success(PageResult.of(typeList));
    }
}
