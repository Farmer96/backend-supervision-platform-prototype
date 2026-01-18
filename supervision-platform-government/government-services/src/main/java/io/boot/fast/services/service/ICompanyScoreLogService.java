package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.CompanyScoreDetailsLog;
import io.boot.fast.dao.domain.entity.CompanyScoreLog;

import java.util.List;

/**
 * @author wzg
 * @description 企业信誉分日志表
 * @createDate 2025-12-21 17:53:45
 */
public interface ICompanyScoreLogService extends IService<CompanyScoreLog> {

    /**
     * 查询信誉分日志列表
     *
     * @param scoreLog
     * @return
     */
    List<CompanyScoreLog> selectList(CompanyScoreLog scoreLog);

    /**
     * 查询企业最新一条扣分日志
     *
     * @param companyId
     * @return
     */
    CompanyScoreLog getLastLogByCompanyId(Long companyId);

    /**
     * 查询企业最新一条扣分日志详情
     *
     * @param logId
     * @return
     */
    CompanyScoreDetailsLog getLastLogDetailsByLogIdId(Long logId);

    /**
     * 新增信誉分日志
     *
     * @param scoreLog
     */
    R<Void> insert(CompanyScoreLog scoreLog);

    /**
     * 修改信誉分日志
     *
     * @param scoreLog
     */
    R<Void> update(CompanyScoreLog scoreLog);

}
