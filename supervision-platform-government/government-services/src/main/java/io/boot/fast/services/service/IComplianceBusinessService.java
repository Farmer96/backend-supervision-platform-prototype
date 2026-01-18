package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.ComplianceBusinessReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;


public interface IComplianceBusinessService extends IService<ComplianceBusiness>
{
    /**
     * 合规业务表列表接口
     *
     * @param ComplianceTechnologyDto
     * @return
     */
    List<ComplianceBusiness> selectList(ComplianceBusinessDto businessDto,LoginUser currentUser);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    ComplianceBusiness detailsById(Long id,LoginUser currentUser);

    Boolean isUsedTaskStatus(String businessCode,Long companyId);

    String getTaskInfoByBusinessCodeAndCompanyId(String businessCode, Long companyId);

    /*
     * 详情接口busiCode
     */
    ComplianceBusiness detailsByBusinessCode(String busiCode,LoginUser currentUser);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 删除接口
     *
     * @param bussiness 主键
     * @return
     */
    Boolean deleteByBussinesCode(String bussiness,Long complayid);


    /**
     * 修改合规状态
     *
     * @param bussiness 主键
     * @param complianceStatus 合规状态
     * @return
     */
    Boolean updateBusinessyStatus(String bussiness,Integer complianceStatus,Long companyId);


    /**
     * 添加接口
     *
     * @param business
     * @return
     */
    R<ComplianceBusiness> insert(ComplianceBusiness business);

    /**
     * 更新接口
     *
     * @param business
     * @return
     */
    R<ComplianceBusiness> update(ComplianceBusiness business);

    /**
     * 更新和保存合规业务
     *
     * @param technolog
     * @return
     */
    R<Boolean> businessPush(ComplianceBusinessReq technolog);
}
