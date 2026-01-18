package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.CompanyFlowConfigSubmitReq;
import io.boot.fast.api.government.model.res.FlowCustomConfigRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.FlowCustomConfigDTO;
import io.boot.fast.dao.domain.entity.FlowCustomConfig;
import io.boot.fast.dao.domain.vo.FlowCustomConfigVO;
import io.boot.fast.services.domain.model.LoginUser;

public interface IFlowCustomConfigService extends IService<FlowCustomConfig> {

    // 保存流程配置
    R<Long> saveFlowConfig(FlowCustomConfigDTO flowCustomConfigDTO, LoginUser loginUser);

    // 更新流程配置
    R<Void> updateFlowConfig(FlowCustomConfigDTO flowCustomConfigDTO, LoginUser loginUser);

    // 删除流程配置
    R<Void> deleteFlowConfig(Long id);

    // 获取流程配置详情
    R<FlowCustomConfigVO> getFlowConfigDetail(Long id);

    // 分页查询流程配置列表
    R<PageResult<FlowCustomConfigVO>> getFlowConfigPage(FlowCustomConfig flowCustomConfig);

    /**
     * 根据应用类型编码查询流程配置列表（包含所有层级）
     */
    R<PageResult<FlowCustomConfigRes>> getFlowConfigList(String typeCode, Long companyId);

    // 启用流程配置
    R<Void> enableFlowConfig(Long id, LoginUser loginUser);

    // 停用流程配置
    R<Void> disableFlowConfig(Long id, LoginUser loginUser);

    R<Void> submitCompanyFlowConfig(CompanyFlowConfigSubmitReq submitReq);

    R<Void> releaseFlowConfig(Long id, LoginUser loginUser);
}
