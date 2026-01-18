package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.CompanySubjectReq;
import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.CompanySubjectDto;
import io.boot.fast.dao.domain.entity.CompanySubject;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;


public interface ICompanySubjectService extends IService<CompanySubject>
{
    /**
     * 列表接口
     *
     * @param subjectDto
     * @return
     */
    List<CompanySubject> selectList(CompanySubjectDto subjectDto);


    /**
     * 列表接口
     *
     * @param req
     * @return
     */
    R<PageResult<CompanySubjectRes>> selectListRes(CompanySubjectReq req);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    CompanySubject detailsById(Long id,LoginUser currentUser);

    /**
     * 根据code获取详情
     *
     * @param subjectCode code
     * @return
     */
    CompanySubject selectByCode(String subjectCode);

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
    R<Boolean>  report(Long id);


    /**
     * 添加接口
     *
     * @param subject
     * @return
     */
    R<CompanySubject> insert(CompanySubject subject);

    /**
     * 更新接口
     *
     * @param subject
     * @return
     */
    R<CompanySubject> update(CompanySubject subject);

    /**
     * 审批回调
     *
     * @param subject
     * @return
     */
    R<Void> approveNotify(CompanySubjectRes subject);
}
