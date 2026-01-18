package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.CompanyTrainingReq;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.CompanyTrainingDto;
import io.boot.fast.dao.domain.entity.CompanyTraining;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;


public interface ICompanyTrainingService extends IService<CompanyTraining>
{
    /**
     * 列表接口
     *
     * @param trainingDto
     * @return
     */
    List<CompanyTraining> selectList(CompanyTrainingDto trainingDto);


    /**
     * 列表接口
     *
     * @param req
     * @return
     */
    R<PageResult<CompanyTrainingRes>> selectListRes(CompanyTrainingReq req);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    CompanyTrainingRes detailsById(Long id,LoginUser currentUser);

    /**
     * 根据code获取详情
     *
     * @param trainingCode code
     * @return
     */
    CompanyTraining selectByCode(String trainingCode);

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
     * @param training
     * @return
     */
    R<CompanyTraining> insert(CompanyTraining training);

    /**
     * 更新接口
     *
     * @param training
     * @return
     */
    R<CompanyTraining> update(CompanyTraining training);

    /**
     * 审批回调
     *
     * @param training
     * @return
     */
    R<Void> approveNotify(CompanyTrainingRes training);
}
