package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.PolicyStandardsReq;
import io.boot.fast.api.government.model.res.PolicyStandardsRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.PolicyStandardsDto;
import io.boot.fast.dao.domain.entity.PolicyStandards;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;


public interface IPolicyStandardsService extends IService<PolicyStandards>
{
    /**
     * 列表接口
     *
     * @param standardsDto
     * @return
     */
    List<PolicyStandards> selectList(PolicyStandardsDto standardsDto);


    /**
     * 列表接口
     *
     * @param req
     * @return
     */
    R<PageResult<PolicyStandardsRes>> selectListRes(PolicyStandardsReq req);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    PolicyStandardsRes detailsById(Long id,LoginUser currentUser);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 发布接口
     *
     * @param id 主键
     * @return
     */
    R<Boolean>  updateStatus(Long id);


    /**
     * 添加接口
     *
     * @param standards
     * @return
     */
    R<PolicyStandards> insert(PolicyStandards standards);

    /**
     * 更新接口
     *
     * @param standards
     * @return
     */
    R<PolicyStandards> update(PolicyStandards standards);
}
