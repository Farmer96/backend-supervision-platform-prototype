package io.boot.fast.services.service;
import java.util.List;
import java.util.Map;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.dict.EnumDictInitType;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.boot.fast.dao.domain.vo.ComplianceTechnologyVo;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.dao.domain.dto.ComplianceTechnologyDto;
import io.boot.fast.services.domain.res.ComplianceTechnologyRes;


public interface IComplianceTechnologyService extends IService<ComplianceTechnology>{
    /**
     * 分页查询列表
     *
     * @return
     */
    List<ComplianceTechnology> selectList(ComplianceTechnologyDto portinfo, String companyCode);

    /**
     * 查询当前合规技术历史版本接口
     * @id
     * @return
     */
    List<ComplianceTechnology> selectHistoryListById(Long id);

    List<ComplianceTechnology> normalTechList(ComplianceTechnologyDto technologyDto);


    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    ComplianceTechnologyVo detailsById(Long id);

    /*
     * 通过techCode查询详情
     */
    ComplianceTechnology detailsByTechCode(String techCode);
    ComplianceTechnology detailsByTechName(String techName);

    List<ComplianceTechnology> complianceTechnologyListByBusinessCode(String businessCode);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids, String companyCode);
    
    //
    boolean deleteByTechCode(String techCode, String companyCode);

    R<String> isVerificationTaskRun(String techCode, String companyCode);

    /**
     * 新增接口
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    R<ComplianceTechnology> insert(ComplianceTechnology portinfo);


    /**
     * 新增版本
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    R<ComplianceTechnology> addVersion(ComplianceTechnology portinfo);


    /**
     * 查询历史本版审批数据
     *
     * @param techCode 查询历史本版审批数据
     * @param processStatus 流程状态
     * @return 结果
     */
    ComplianceTechnology historyBYTechCodeAndStatus(String techCode, Integer processStatus);

    /**
     * 修改接口
     *
     * @param taskFence 删除数据
     * @return 结果
     */
    R<ComplianceTechnology> update(ComplianceTechnology portinfo);

    /*
     * 合规技术提交审批
     */
    R<String> submitFlowTechCode(String techCode, LoginUser loginUser);

    /*
     * 合规技术提交保存和修改
     */
    R<ComplianceTechnology> insertAndUpdate(ComplianceTechnologyDto addTechInfoDto,LoginUser loginUser);


    /**
     * 流程审批回调
     *
     * @return
     */
    R<Void> approveNotify(ApproveNotifyReq approveNotifyReq);

    List<ComplianceTechnologyRes> selectProcessByIds(List<Long> processIds, LoginUser loginUser);

    Map<String,Object> selectListWithChart(ComplianceTechnologyDto portinfo);
}
