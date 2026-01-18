package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.ArchivedReportReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.ArchivedReportReview;

import java.util.List;

public interface IArchivedReportReviewService extends IService<ArchivedReportReview> {

    /**
     * 分页查询列表
     *
     * @return
     */
    List<ArchivedReportReview> selectList(ArchivedReportReview archivedReportReview);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    ArchivedReportReview detailsById(Long id);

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
     * @param archivedReportReview 新增数据
     * @return 结果
     */
    R<Void> insert(ArchivedReportReview archivedReportReview);

    /**
     * 修改接口
     *
     * @param archivedReportReview 删除数据
     * @return 结果
     */
    Boolean update(ArchivedReportReview archivedReportReview);

    List<ArchivedReportReviewRes> selectByReportId(Long reportId);

}
