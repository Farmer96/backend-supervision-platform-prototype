package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.TaskErrorInfoReq;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.mapper.TaskErrorInfoMapper;
import io.boot.fast.services.service.ITaskErrorInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
public class TaskErrorInfoServiceImpl extends ServiceImpl<TaskErrorInfoMapper, TaskErrorInfo> implements ITaskErrorInfoService {
    @Override
    public boolean syncData(List<TaskErrorInfoReq> reqList) {
        if (CollectionUtils.isEmpty(reqList)) {
            return true;
        }
        Map<Long, TaskErrorInfo> existingMap = new HashMap<>();
        List<Long> incomingIds = reqList.stream().map(TaskErrorInfoReq::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(incomingIds)) {
            List<TaskErrorInfo> existingList = this.listByIds(incomingIds);
            existingMap = existingList.stream().collect(Collectors.toMap(TaskErrorInfo::getId, entity -> entity));
            QueryWrapper<TaskErrorInfo> wrapper = new QueryWrapper<>();
            wrapper.notIn("id", incomingIds);
            this.baseMapper.delete(wrapper);
        }
        List<TaskErrorInfo> toInsert = new ArrayList<>();
        List<TaskErrorInfo> toUpdate = new ArrayList<>();
        for (TaskErrorInfoReq req : reqList) {
            TaskErrorInfo entity = new TaskErrorInfo();
            BeanUtils.copyProperties(req, entity);

            if (req.getId() != null && existingMap.containsKey(req.getId())) {
                // 数据库中存在，更新
                toUpdate.add(entity);
            } else {
                // 数据库中不存在，插入
                toInsert.add(entity);
            }
        }

        if (!toInsert.isEmpty()) {
            this.saveBatch(toInsert);
            log.info("批量插入 {} 条新数据", toInsert.size());
        }

        if (!toUpdate.isEmpty()) {
            this.updateBatchById(toUpdate);
            log.info("批量更新 {} 条已存在数据", toUpdate.size());
        }
        return true;
    }
}
