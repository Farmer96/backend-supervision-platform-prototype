package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.entity.CompanyScoreDetailsLog;
import io.boot.fast.dao.mapper.CompanyScoreDetailsLogMapper;
import io.boot.fast.services.service.ICompanyScoreDetailsLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CompanyScoreDetailsLogServiceImpl extends ServiceImpl<CompanyScoreDetailsLogMapper, CompanyScoreDetailsLog> implements ICompanyScoreDetailsLogService {
    @Autowired
    private CompanyScoreDetailsLogMapper scoreDetailsLogMapper;

    @Override
    public List<CompanyScoreDetailsLog> selectList(CompanyScoreDetailsLog scoreDetailsLog) {
        return scoreDetailsLogMapper.selectList(getQW(scoreDetailsLog));
    }

    @Override
    public R<Void> insert(CompanyScoreDetailsLog scoreDetailsLog) {
        scoreDetailsLogMapper.insert(scoreDetailsLog);
        return R.success();
    }

    @Override
    public R<Void> update(CompanyScoreDetailsLog scoreDetailsLog) {
        scoreDetailsLogMapper.updateById(scoreDetailsLog);
        return R.success();
    }

    /**
     * 企业信誉分日志详情表查询
     *
     * @param scoreDetailsLog
     * @return
     */
    private LambdaQueryWrapper<CompanyScoreDetailsLog> getQW(CompanyScoreDetailsLog scoreDetailsLog) {
        if (scoreDetailsLog == null) {
            scoreDetailsLog = new CompanyScoreDetailsLog();
        }
        return Wrappers.lambdaQuery(CompanyScoreDetailsLog.class)
                .eq(scoreDetailsLog.getCompanyId() != null, CompanyScoreDetailsLog::getCompanyId, scoreDetailsLog.getCompanyId())
                .like(scoreDetailsLog.getCompanyName() != null, CompanyScoreDetailsLog::getCompanyName, scoreDetailsLog.getCompanyName())
                .eq(scoreDetailsLog.getCompanyCode() != null, CompanyScoreDetailsLog::getCompanyCode, scoreDetailsLog.getCompanyCode())
                .eq(CompanyScoreDetailsLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByDesc(CompanyScoreDetailsLog::getId);
    }
}




