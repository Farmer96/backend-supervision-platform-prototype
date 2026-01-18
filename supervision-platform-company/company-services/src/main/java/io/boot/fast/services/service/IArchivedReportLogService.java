package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.ArchivedReportLogRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.ArchivedReportLog;

import java.util.List;

public interface IArchivedReportLogService extends IService<ArchivedReportLog> {

    /**
     * 分页查询列表
     *
     * @return
     */
    List<ArchivedReportLog> selectList(ArchivedReportLog archivedReportLog);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    ArchivedReportLog detailsById(Long id);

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
     * @param reportId 报告ID
     * @return 结果
     */
    void deleteByReportId(Long reportId);

    /**
     * 新增接口
     *
     * @param archivedReportLog 新增数据
     * @return 结果
     */
    R<Void> insert(ArchivedReportLog archivedReportLog);

    /**
     * 修改接口
     *
     * @param archivedReportLog 删除数据
     * @return 结果
     */
    Boolean update(ArchivedReportLog archivedReportLog);

    List<ArchivedReportLogRes> selectByReportId(Long reportId);

}
