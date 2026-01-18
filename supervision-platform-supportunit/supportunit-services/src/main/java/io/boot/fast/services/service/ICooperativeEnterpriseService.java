package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.CooperativeEnterpriseDto;
import io.boot.fast.dao.domain.entity.CooperativeEnterprise;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;


public interface ICooperativeEnterpriseService extends IService<CooperativeEnterprise> {


    /**
     * 获取政府端企业列表
     *
     * @return
     */
    R<List<CompanyInfoReq>> selectAllList();

    /**
     * 分页查询列表
     *
     * @return
     */
    List<CooperativeEnterprise> selectList(CooperativeEnterpriseDto portinfo, LoginUser user);

    /**
     * 分页查询列表
     *
     * @return
     */
    List<CooperativeEnterprise> enterpriseList(CooperativeEnterpriseDto portinfo, LoginUser user);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    CooperativeEnterprise detailsById(Long id);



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
    R<CooperativeEnterprise> insert(CooperativeEnterprise portinfo);

    /**
     * 通过企业code查询合作企业信息
     *
     * @param companyCode 企业code
     * @return 结果
     */
    CooperativeEnterprise getEnterpriseByCompanyCode(String companyCode);

    /**
     * 修改接口
     *
     * @param taskFence 删除数据
     * @return 结果
     */
    R<CooperativeEnterprise> update(CooperativeEnterprise portinfo);


}
