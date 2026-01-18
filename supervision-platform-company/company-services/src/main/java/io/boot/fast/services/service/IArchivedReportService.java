package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.ArchivedReportReq;
import io.boot.fast.api.government.model.res.ArchivedReportRes;
import io.boot.fast.api.government.model.res.ArchivedReportReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.ArchivedReport;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;

public interface IArchivedReportService extends IService<ArchivedReport> {

    /**
     * 分页查询列表
     *
     * @return
     */
    PageResult<ArchivedReportRes> selectList(ArchivedReportReq archivedReport);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    ArchivedReportRes detailsById(Long id);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 根据任务ID删除数据
     *
     * @param taskId 任务ID
     * @return 结果
     */
    void deleteByReportId(Long taskId);

    /**
     * 新增接口
     *
     * @param archivedReport 新增数据
     * @return 结果
     */
    R<Void> insert(ArchivedReport archivedReport);

    /**
     * 修改接口
     *
     * @param archivedReport 删除数据
     * @return 结果
     */
    Boolean update(ArchivedReport archivedReport, List<ArchivedReportReviewRes> reviewResList);

    List<ArchivedReport> selectByTaskId(Long taskId);


    /**
     * 生成合规服务商报告
     *
     * @return 结果
     */
    void generateUnitReport();

    /**
     * 生成企业报告
     *
     * @return 结果
     */
    void generateCompanyReport();

    boolean companyApproval(Long id, Integer companyReviewStatus, String companyResult, LoginUser loginUser );

    /**
     * 根据IDs批量查询
     *
     * @param ids 主键
     * @return
     */
    List<ArchivedReport> reportListByIds(List<Long> ids);
}
