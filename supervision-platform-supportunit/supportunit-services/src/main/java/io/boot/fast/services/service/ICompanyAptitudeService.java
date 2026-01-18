package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.CompanyAptitudeVo;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.vo.CompanyAptitudeListVo;

import java.util.List;


public interface ICompanyAptitudeService extends IService<CompanyAptitude>{
     /**
     * 分页查询列表
     *
     * @return
     */
     PageResult<CompanyAptitudeListVo> selectList(CompanyAptitude portinfo);

    List<CompanyAptitudeListVo> complianceList(Long companyId);


    /*
     * 
     */
    List<CompanyAptitude> GetAptitudeForCode(String companyCode);

    /*
     * 
     */
    List<CompanyAptitudeVo> getCompanyPending(Long companyId);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    CompanyAptitude detailsById(Long id);

    CompanyAptitude detailsByCode(String aptitudeCode);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 新增接口
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    R<CompanyAptitude> insert(CompanyAptitude portinfo);

    /**
     * 修改接口
     *
     * @param portinfo 删除数据
     * @return 结果
     */
    R<CompanyAptitude> update(CompanyAptitude portinfo);

    /**
     * 企业资质状态统计
     *
     * @param companyId 删除数据
     * @return 结果
     */
    AptitudeCountVo aptitudeCountByCompanyId(Long companyId);

    /*
     * 推送到政府端
     */
    R<CompanyAptitude> insertAndUpdate(CompanyAptitude addBusinessDto,LoginUser loginUser);

    /*
     * 推送到政府端1
     */
    R<Void> submitFlowCompanyAptitude(Long tableid, LoginUser loginUser);

    /**
     * 流程审批回调
     *
     * @return
     */
    R<Void> approveNotify(ApproveNotifyReq approveNotifyReq);
}
