package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import io.boot.fast.api.company.model.req.EditTaskFenceReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.geo.ConvexHull;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.WktToPointsUtil;
import io.boot.fast.dao.domain.dto.AddTaskFenceDto;
import io.boot.fast.dao.domain.entity.TaskFence;
import io.boot.fast.dao.mapper.TaskFenceMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.helper.GeoHelper;
import io.boot.fast.services.service.ITaskFenceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static io.boot.fast.common.utils.WktToPointsUtil.convertPolygonToJson;

@Slf4j
@Service
public class TaskFenceServiceImpl extends ServiceImpl<TaskFenceMapper, TaskFence> implements ITaskFenceService {

    @Autowired
    private TaskFenceMapper taskFenceMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Override
    public List<TaskFence> selectList(TaskFence taskFence) {
        return taskFenceMapper.selectList(getQW(taskFence));
    }

    @Override
    public TaskFence detailsById(Long id) {
        return taskFenceMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<TaskFence> taskFenceList = Arrays.stream(ids)
                .map(id -> {
                    TaskFence taskFence = new TaskFence();
                    taskFence.setId(id);
                    taskFence.setIsDel(DeleteStatus.DELETED.getCode());
                    return taskFence;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(taskFenceList)) {
            return R.error("删除失败");
        }

        return R.success();
    }

    /*
     * 通过taskid查询详细信息
     */
    @Override
    public List<TaskFence> detailsByTaskId(Long taskid) {
        if (taskid == null) {
            return null;
        }
        return taskFenceMapper.selectList(Wrappers.lambdaQuery(TaskFence.class)
                .in(TaskFence::getTaskId, taskid));
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        if (taskId == null) {
            throw new BusinessException("任务编码不能为空");
        }
        TaskFence fence = new TaskFence();
        fence.setIsDel(DeleteStatus.DELETED.getCode());
        taskFenceMapper.update(fence, Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getTaskId, taskId));
    }

    @Override
    public R<Void> insert(TaskFence taskFence) {
        //判断该绑定关系是否已经存在
        int count = SqlHelper.retCount(taskFenceMapper.selectCount(Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getTaskId, taskFence.getTaskId())
                .eq(TaskFence::getFenceId, taskFence.getFenceId())));
        if (count > 0) {
            return R.error("该围栏与当前任务已经绑定过了");
        }
        int insert = taskFenceMapper.insert(taskFence);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Void> update(TaskFence taskFence) {
        int count = SqlHelper.retCount(taskFenceMapper.selectCount(Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getTaskId, taskFence.getTaskId())
                .eq(TaskFence::getFenceId, taskFence.getFenceId())
                .ne(TaskFence::getId, taskFence.getId())));
        if (count > 0) {
            return R.error("该围栏与当前任务已经绑定过了");
        }
        int i = taskFenceMapper.updateById(taskFence);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public List<TaskFence> selectByTaskId(Long taskId) {
        List<TaskFence> list = taskFenceMapper.selectList(Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getTaskId, taskId)
                .orderByAsc(TaskFence::getId));
        return list;
    }

    private void DeleteForCodes(String taskcode) {
        do {
            List<TaskFence> list = taskFenceMapper.selectList(Wrappers.lambdaQuery(TaskFence.class)
                    .eq(TaskFence::getTaskCode, taskcode)
                    .orderByAsc(TaskFence::getId));
            for (TaskFence item : list) {
                taskFenceMapper.deleteById(item.getId());
            }
        } while (false);
    }

    @Override
    public void insertAndUpdate(Long taskId, String taskCode, List<AddTaskFenceDto> taskFenceList, LoginUser loginUser) {
        log.debug("批量保存和更新任务围栏数据,taskId:{},taskFenceList:{},loginUser:{}", taskCode, JSON.toJSONString(taskFenceList), JSON.toJSONString(loginUser));
        if (CollectionUtils.isEmpty(taskFenceList)) {
            taskFenceList = new ArrayList<>();
        }
        // 查询数据库中该任务的所有围栏
        List<TaskFence> list = taskFenceMapper.selectList(Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getTaskCode, taskCode)
                .orderByAsc(TaskFence::getId));

        // 创建组合键的 Map: taskCode + ":" + fenceCode -> TaskFence
        Map<String, TaskFence> map = list.stream()
                .collect(Collectors.toMap(
                        t -> t.getTaskCode() + ":" + t.getFenceCode(),
                        t -> t,
                        (t1, t2) -> t1
                ));
        //需要删除的数据
        Set<String> deleteKeySet = new HashSet<>(map.keySet());
        // 构建传入数据的组合键
        Set<String> inputKeySet = taskFenceList.stream()
                .filter(dto -> dto.getFenceCode() != null)
                .map(dto -> taskCode + ":" + dto.getFenceCode())
                .collect(Collectors.toSet());
        deleteKeySet.removeAll(inputKeySet);
        //需要新增的数据
        List<TaskFence> addList = new ArrayList<>();
        //需要更新的数据
        List<TaskFence> updateList = new ArrayList<>();
        //需要修改的数据
        taskFenceList.forEach(addTaskFenceDto -> {
            if (addTaskFenceDto.getFenceCode() == null) {
                log.warn("围栏数据缺少 fenceCode，跳过处理: {}", JSON.toJSONString(addTaskFenceDto));
                return;
            }
            String compositeKey = taskCode + ":" + addTaskFenceDto.getFenceCode();
            if (!map.containsKey(compositeKey)) {
                TaskFence addTaskFence = new TaskFence();
                BeanUtils.copyProperties(addTaskFenceDto, addTaskFence);
                if (StringUtils.isBlank(addTaskFenceDto.getEareCode())) {
                    addTaskFence.setEareCode("500300");
                }
                if (StringUtils.isBlank(addTaskFenceDto.getEareName())) {
                    addTaskFence.setEareName("重庆市两江新区");
                }
                addTaskFence.setTaskCode(taskCode);
                addTaskFence.setTaskId(taskId);
                addTaskFence.setCreatorId(loginUser.getUserId());
                addTaskFence.setCreator(loginUser.getUsername());
                addTaskFence.setCreateTime(LocalDateTime.now());
                addTaskFence.setFenceType1(addTaskFenceDto.getFenceType1());
                addTaskFence.setFenceData(addTaskFenceDto.getFenceData());
                calFenceArea(addTaskFence, addTaskFence.getFenceData());
                addList.add(addTaskFence);
            } else {
                // 更新数据：数据库中已存在该 taskCode + fenceCode 的组合
                TaskFence existingFence = map.get(compositeKey);
                TaskFence updateTaskFence = new TaskFence();

                // 复制传入的数据
                BeanUtils.copyProperties(addTaskFenceDto, updateTaskFence);

                // 保留原有的ID
                updateTaskFence.setId(existingFence.getId());

                // 保留原有的任务信息
                updateTaskFence.setTaskCode(taskCode);
                updateTaskFence.setTaskId(taskId);

                // 设置更新信息
                updateTaskFence.setUpdaterId(loginUser.getUserId());
                updateTaskFence.setUpdater(loginUser.getUsername());
                updateTaskFence.setUpdateTime(LocalDateTime.now());

                // 如果围栏数据有变化，重新处理
                if (addTaskFenceDto.getFenceData() != null) {
                    updateTaskFence.setFenceData(addTaskFenceDto.getFenceData());
                    calFenceArea(updateTaskFence, updateTaskFence.getFenceData());
                }

                updateList.add(updateTaskFence);
            }
        });
        // 开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            // 删除数据库中多余的数据
            if (CollectionUtils.isNotEmpty(deleteKeySet)) {
                List<Long> deleteIds = deleteKeySet.stream()
                        .map(key -> map.get(key).getId())
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                if (CollectionUtils.isNotEmpty(deleteIds)) {
                    taskFenceMapper.deleteBatchIds(deleteIds);
                }
            }

            // 新增数据
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }

            // 更新数据
            if (CollectionUtils.isNotEmpty(updateList)) {
                this.updateBatchById(updateList);
            }
        });
    }

    private void calFenceArea(TaskFence taskFence, String pointsData) {
        if (StringUtils.isBlank(pointsData)) {
            return;
        }
        //更新围栏表数据
        double mEare = 0.0, mLength = 0.0;
        List<List<CaPoint>> geolists = WktToPointsUtil.parsePolygonRings(pointsData);
        if (!geolists.isEmpty()) {
            // 计算面积
            mEare = ConvexHull.calculatePolygonArea(geolists);
            // 计算里程
            mLength = ConvexHull.calculateTotalPerimeter(geolists);
        }
        taskFence.setFenceArea(new BigDecimal(mEare).setScale(2, RoundingMode.HALF_UP));
        taskFence.setMileage(new BigDecimal(mLength).setScale(2, RoundingMode.HALF_UP));
    }

    @Override
    public Set<Long> getTaskIdsByFenceCode(String fenceCode) {
        if (StringUtils.isEmpty(fenceCode)) {
            return Collections.emptySet();
        }
        List<TaskFence> taskFenceList = taskFenceMapper.selectList(Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getFenceCode, fenceCode)
                .select(TaskFence::getTaskId));
        Set<Long> set = taskFenceList.stream().map(TaskFence::getTaskId).collect(Collectors.toSet());
        return set;
    }

    @Override
    public void editTaskFence(Map<Long, List<EditTaskFenceReq>> editTaskFenceReqMap) {
        transactionTemplate.executeWithoutResult(status -> {
            editTaskFenceReqMap.forEach((taskId, taskFenceList) -> {
                taskFenceList.stream().forEach(editTaskFenceReq -> {
                    switch (editTaskFenceReq.getActionFlag()) {
                        //操作状态,0:更新状态,1:删除数据 2审核退回
                        case 0: {
                            if (editTaskFenceReq.getVerifyStatus() == null) {
                                throw new BusinessException("围栏[" + editTaskFenceReq.getFenceCode() + "]的校验状态不能为空");
                            }
                            taskFenceMapper.update(null, Wrappers.lambdaUpdate(TaskFence.class)
                                    .eq(TaskFence::getTaskId, taskId)
                                    .eq(TaskFence::getFenceCode, editTaskFenceReq.getFenceCode())
                                    .set(TaskFence::getVerifyStatus, editTaskFenceReq.getVerifyStatus())
                                    .set(TaskFence::getUpdateTime, LocalDateTime.now()));
                            break;
                        }
                        case 1: {
                            taskFenceMapper.delete(Wrappers.lambdaQuery(TaskFence.class)
                                    .eq(TaskFence::getTaskId, taskId)
                                    .eq(TaskFence::getFenceCode, editTaskFenceReq.getFenceCode()));
                            break;
                        }
                        case 2: {
                            if (editTaskFenceReq.getVerifyStatus() == null) {
                                throw new BusinessException("围栏[" + editTaskFenceReq.getFenceCode() + "]的校验状态不能为空");
                            }
                            taskFenceMapper.update(null, Wrappers.lambdaUpdate(TaskFence.class)
                                    .eq(TaskFence::getTaskId, taskId)
                                    .eq(TaskFence::getFenceCode, editTaskFenceReq.getFenceCode())
                                    .set(TaskFence::getVerifyStatus, editTaskFenceReq.getVerifyStatus())
                                    .set(TaskFence::getUpdateTime, LocalDateTime.now()));
                            break;
                        }
                        default: {
                            throw new BusinessException("围栏[" + editTaskFenceReq.getFenceCode() + "]的操作状态无法识别");
                        }
                    }
                });
            });
        });
    }

    @Override
    public void taskApprovedUpdateVerifyStatus(Long taskId) {
        log.debug("任务审批通过时更新围栏审核状态:{}", taskId);
        //将审核状态不为异常或者为空的数据变为正常
        taskFenceMapper.update(null, Wrappers.lambdaUpdate(TaskFence.class)
                .eq(TaskFence::getTaskId, taskId)
                .and(q -> q.isNull(TaskFence::getVerifyStatus).or().ne(TaskFence::getVerifyStatus, 0))
                .set(TaskFence::getVerifyStatus, 1));
    }

    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<TaskFence> getQW(TaskFence taskFence) {
        if (taskFence == null) {
            taskFence = new TaskFence();
        }
        LambdaQueryWrapper<TaskFence> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskFence.class)
                .eq(taskFence.getId() != null, TaskFence::getId, taskFence.getId())
                .eq(TaskFence::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(taskFence.getTaskId() != null, TaskFence::getTaskId, taskFence.getTaskId())
                .orderByDesc(TaskFence::getId);
        return lambdaQueryWrapper;
    }
}
