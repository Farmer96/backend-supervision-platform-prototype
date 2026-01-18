package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.enums.ScoreType;
import io.boot.fast.dao.domain.entity.CompanyScoreDetailsLog;
import io.boot.fast.dao.domain.entity.CompanyScoreLog;
import io.boot.fast.dao.mapper.CompanyScoreDetailsLogMapper;
import io.boot.fast.dao.mapper.CompanyScoreLogMapper;
import io.boot.fast.services.service.ICompanyScoreLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CompanyScoreLogServiceImpl extends ServiceImpl<CompanyScoreLogMapper, CompanyScoreLog> implements ICompanyScoreLogService {
    @Autowired
    private CompanyScoreLogMapper scoreLogMapper;

    @Autowired
    private CompanyScoreDetailsLogMapper scoreDetailsLogMapper;

    @Override
    public List<CompanyScoreLog> selectList(CompanyScoreLog scoreLog) {
        return scoreLogMapper.selectList(getQW(scoreLog));
    }

    @Override
    public CompanyScoreLog getLastLogByCompanyId(Long companyId) {

        return scoreLogMapper.selectOne(Wrappers.lambdaQuery(CompanyScoreLog.class)
                .eq(companyId != null, CompanyScoreLog::getCompanyId, companyId)
                .eq(CompanyScoreLog::getScoreType, ScoreType.DEDUCT.getCode())
                .eq(CompanyScoreLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                .last(" limit 1 ")
                .orderByDesc(CompanyScoreLog::getId));
    }

    @Override
    public CompanyScoreDetailsLog getLastLogDetailsByLogIdId(Long logId) {

        return scoreDetailsLogMapper.selectOne(Wrappers.lambdaQuery(CompanyScoreDetailsLog.class)
                .eq(logId != null, CompanyScoreDetailsLog::getCompanyScoreLogId, logId)
                .eq(CompanyScoreDetailsLog::getScoreType, ScoreType.DEDUCT.getCode())
                .eq(CompanyScoreDetailsLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                .last(" limit 1 ")
                .orderByDesc(CompanyScoreDetailsLog::getId));
    }

    @Override
    public R<Void> insert(CompanyScoreLog scoreLog) {
        scoreLogMapper.insert(scoreLog);
        return R.success();
    }

    @Override
    public R<Void> update(CompanyScoreLog scoreLog) {
        scoreLogMapper.updateById(scoreLog);
        return R.success();
    }

    /**
     * 企业信誉分日志表查询
     *
     * @param scoreLog
     * @return
     */
    private LambdaQueryWrapper<CompanyScoreLog> getQW(CompanyScoreLog scoreLog) {
        if (scoreLog == null) {
            scoreLog = new CompanyScoreLog();
        }
        return Wrappers.lambdaQuery(CompanyScoreLog.class)
                .eq(scoreLog.getCompanyId() != null, CompanyScoreLog::getCompanyId, scoreLog.getCompanyId())
                .like(scoreLog.getCompanyName() != null, CompanyScoreLog::getCompanyName, scoreLog.getCompanyName())
                .eq(scoreLog.getCompanyCode() != null, CompanyScoreLog::getCompanyCode, scoreLog.getCompanyCode())
                .eq(CompanyScoreLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByDesc(CompanyScoreLog::getId);
    }
}




