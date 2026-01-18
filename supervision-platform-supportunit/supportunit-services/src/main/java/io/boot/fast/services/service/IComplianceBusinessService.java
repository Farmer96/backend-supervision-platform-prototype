package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.dao.domain.vo.ComplianceBusinessVo;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;
import java.util.Map;



public interface IComplianceBusinessService extends IService<ComplianceBusiness> {
    /**
     * 分页查询列表
     *
     * @return
     */
    List<ComplianceBusiness> selectList(ComplianceBusinessDto portinfo, String companyCode);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    ComplianceBusinessVo detailsById(Long id);

    R<String> isVerificationTaskRun(String businessCode, String companyCode);

    /*
     * 通过techCode查询详情
     */
    ComplianceBusinessVo detailsByBusinessCode(String techCode);

    ComplianceBusiness detailsByBusinessName(String businessName);
    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids, String companyCode);

    boolean deleteBusiness(String business, String companyCode);

    /**
     * 新增接口
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    R<ComplianceBusinessVo> insert(ComplianceBusinessVo portinfo,LoginUser loginUser);


    /*
     * 合规业务提交保存和修改
     */
    R<ComplianceBusinessVo> insertAndUpdate(ComplianceBusinessVo addBusinessDto,LoginUser loginUser);

    /**
     * 修改接口
     *
     * @param taskFence 删除数据
     * @return 结果
     */
    R<ComplianceBusinessVo> update(ComplianceBusinessVo portinfo,LoginUser loginUser);

    /*
     * 同步到政府端
     */
    R<Void> businessPush(ComplianceBusinessVo businessfo);

    /*
     * businessCode同步到政府端
     */
    R<Void> businessCodePush(String businessCode);

    /*
     * 合规业务提交审批
     */
    R<Void> submitFlowBusinessCode(String business, LoginUser loginUser);

    /**
     * 流程审批回调
     *
     * @return
     */
    R<Void> approveNotify(ApproveNotifyReq approveNotifyReq);


    /**
     * 定时批量更新履约状态
     *
     * @return
     */
    void  updatePerformanceStatus();


    /**
     * 定时批量更新合规状态
     *
     * @return
     */
    void  updateComplianceStatus();

    Map<String, Object> selectListWithChart(ComplianceBusinessDto portinfo);
}
