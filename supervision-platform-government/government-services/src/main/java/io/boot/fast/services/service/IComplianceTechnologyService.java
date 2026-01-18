package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.ComplianceTechnologyDto;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.res.ComplianceTechnologyRes;

import java.util.List;

public interface IComplianceTechnologyService extends IService<ComplianceTechnology>{
    /**
     * 合规业技术列表接口
     *
     * @param ComplianceTechnologyDto
     * @return
     */
    List<ComplianceTechnology> selectList(ComplianceTechnologyDto technologDto,LoginUser currentUser);
    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    ComplianceTechnology detailsById(Long id,LoginUser currentUser);


    /*
     * 详情接口techCode
     */
    ComplianceTechnology detailsByTechCode(String techCode,LoginUser currentUser);


    /**
     * 根据 合规业务code查询关联技术列表
     *
     * @param businessCode
     * @return
     */
    List<ComplianceTechnology> selectListBusinessCode(String businessCode);

    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<ComplianceTechnology> insert(ComplianceTechnology technolog);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<ComplianceTechnology> update(ComplianceTechnology technolog);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids, LoginUser loginUser);

    /**
     * 删除接口
     *
     * @param technology 主键
     * @return
     */
    Boolean deleteByTechnologyCode(String technology, LoginUser loginUser);

    /**
     * 校验是否有任务运行中
     *
     * @param technology 主键
     * @return
     */
    Boolean isVerificationTaskRun(String technology,Long companyId);

    Boolean isUsedTaskStatus(String techCode,Long companyId);

    String getTaskInfoByBusinessCodeAndCompanyId(String technology, Long companyId);
    /**
     * 更新和保存合规技术
     *
     * @param technolog
     * @return
     */
    R<Boolean> technologyPush(ComplianceTechnology technolog);



    List<ComplianceTechnologyRes> selectProcessByIds(List<Long> processIds, LoginUser currentUser);
}
