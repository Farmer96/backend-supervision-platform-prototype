package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.FlowType;

public interface IFlowTypeService extends IService<FlowType> {

    // 启用流程类型
    R<Void> enableFlowType(Long id);

    // 禁用流程类型
    R<Void> disableFlowType(Long id);

    // 分页查询流程类型列表
    R<PageResult<FlowType>> getFlowTypePage(FlowType flowType);
}
