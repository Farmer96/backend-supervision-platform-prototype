package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.AptitudeFlowListParam;
import io.boot.fast.dao.domain.dto.CompanyAptitudeAuditDto;
import io.boot.fast.dao.domain.dto.CompanyTrainingAuditDto;
import io.boot.fast.dao.domain.dto.CompanyTrainingDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.entity.CompanyTraining;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.AptitudeFlowListVo;
import io.boot.fast.dao.domain.vo.CompanyTrainingFlowListVo;

/**
 * @author wzg
 */
public interface ICompanyTrainingService extends IService<CompanyTraining> {

    CompanyTraining selectByCompanyCodeAndDataID(String companyCode,String dataId);

    CompanyTraining selectByCompanyIdAndDataId(Long companyId,String dataId);

    CompanyTraining detailsById(Long Id);

    Boolean addOrUpdate(CompanyTraining companyTraining);

    void audit(CompanyTrainingAuditDto dto);

    PageResult<CompanyTrainingFlowListVo> flowList(CompanyTrainingDto param);

    /**
     * 企业培训状态统计
     *
     * @param companyId 删除数据
     * @return 结果
     */
    AptitudeCountVo trainingCountByCompanyId(Long companyId);

    Boolean trainingPush(CompanyTrainingRes res, Long companyId);
}
