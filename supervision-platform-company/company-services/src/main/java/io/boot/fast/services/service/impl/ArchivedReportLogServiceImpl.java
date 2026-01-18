package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.ArchivedReportLogRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.entity.ArchivedReportLog;
import io.boot.fast.dao.mapper.ArchivedReportLogMapper;
import io.boot.fast.services.service.IArchivedReportLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ArchivedReportLogServiceImpl extends ServiceImpl<ArchivedReportLogMapper, ArchivedReportLog> implements IArchivedReportLogService {

    @Autowired
    private ArchivedReportLogMapper archivedReportLogMapper;

    @Override
    public List<ArchivedReportLog> selectList(ArchivedReportLog archivedReportLog) {
        return archivedReportLogMapper.selectList(getQW(archivedReportLog))
                .stream()
                .map(this::convertToRes)
                .collect(Collectors.toList());
    }

    private ArchivedReportLog convertToRes(ArchivedReportLog data) {
        if(Objects.isNull(data)){
            return new ArchivedReportLog();
        }
        ArchivedReportLog res = new ArchivedReportLog();
        BeanUtils.copyProperties(data, res);
        return res;
    }

    @Override
    public ArchivedReportLog detailsById(Long id) {
        return convertToRes(archivedReportLogMapper.selectById(id));
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        int i = archivedReportLogMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public void deleteByReportId(Long reportId) {
        if (reportId == null) {
            throw new BusinessException("报告ID不能为空");
        }
        archivedReportLogMapper.delete(Wrappers.lambdaQuery(ArchivedReportLog.class)
                .eq(ArchivedReportLog::getReportId, reportId));
    }

    @Override
    public R<Void> insert(ArchivedReportLog archivedReportLog) {
        int insert = archivedReportLogMapper.insert(archivedReportLog);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public Boolean update(ArchivedReportLog archivedReportLog) {
        int i = archivedReportLogMapper.updateById(archivedReportLog);
        return i > 0;
    }

    @Override
    public List<ArchivedReportLogRes> selectByReportId(Long reportId) {
        // 根据报告ID查询所有相关的归档日志记录
        List<ArchivedReportLog> logList = archivedReportLogMapper.selectList(
                Wrappers.lambdaQuery(ArchivedReportLog.class)
                        .eq(ArchivedReportLog::getReportId, reportId)
                        .eq(ArchivedReportLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                        .orderByAsc(ArchivedReportLog::getId));

        // 创建一个新的列表来存储转换后的结果对象
        List<ArchivedReportLogRes> logResList = new ArrayList<>();

        // 如果日志列表不为空，则开始转换每个日志条目到结果对象
        if (!logList.isEmpty()) {  // 更改条件为非空判断
            for (ArchivedReportLog archivedReportLog : logList) {
                // 创建一个新的结果对象并使用BeanUtils复制属性
                ArchivedReportLogRes reportLogRes = new ArchivedReportLogRes();
                BeanUtils.copyProperties(archivedReportLog, reportLogRes);
                // 将结果对象添加到结果列表中
                logResList.add(reportLogRes);
            }
        }

        // 返回转换后的结果列表
        return logResList;
    }

    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<ArchivedReportLog> getQW(ArchivedReportLog archivedReportLog) {
        if (archivedReportLog == null) {
            archivedReportLog = new ArchivedReportLog();
        }
        LambdaQueryWrapper<ArchivedReportLog> lambdaQueryWrapper = Wrappers.lambdaQuery(ArchivedReportLog.class)
                .eq(ArchivedReportLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(archivedReportLog.getId() != null, ArchivedReportLog::getId, archivedReportLog.getId())
                .eq(archivedReportLog.getReportId() != null, ArchivedReportLog::getReportId, archivedReportLog.getReportId())
                .orderByDesc(ArchivedReportLog::getId);
        return lambdaQueryWrapper;
    }
}
