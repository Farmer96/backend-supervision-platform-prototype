package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.api.government.model.res.TaskHgComplanyBusinessRes;
import io.boot.fast.api.government.model.res.TaskHgComplanyRes;
import io.boot.fast.api.government.model.res.TaskHgComplanyTechRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.CooperationStatus;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.AddTaskHgComplanyDto;
import io.boot.fast.dao.domain.entity.CooperativeEnterpriseApply;
import io.boot.fast.dao.domain.entity.TaskHgComplany;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.mapper.TaskHgComplanyMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.TaskHgComplanyClient;
import io.boot.fast.services.service.ICooperativeEnterpriseApplyService;
import io.boot.fast.services.service.ITaskHgComplanyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskHgComplanyServiceImpl extends ServiceImpl<TaskHgComplanyMapper, TaskHgComplany> implements ITaskHgComplanyService {

    @Autowired
    private TaskHgComplanyMapper taskHgComplanyMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private TaskHgComplanyClient taskHgComplanyClient;
    @Autowired
    private ICooperativeEnterpriseApplyService iCooperativeEnterpriseApplyService;

    @Override
    public List<TaskHgComplany> selectList(TaskHgComplany hgComplany) {
        return taskHgComplanyMapper.selectList(getQW(hgComplany));
    }

    @Override
    public TaskHgComplany detailsById(Long id) {
        return taskHgComplanyMapper.selectById(id);
    }

    @Override
    public List<TaskHgComplany> detailsByTaskId(Long taskid) {
        if (taskid == null) {
            return null;
        }
        return taskHgComplanyMapper.selectList(Wrappers.lambdaQuery(TaskHgComplany.class)
                .in(TaskHgComplany::getTaskId, taskid));
    }

    @Override
    public List<TaskHgComplany> selectByTaskCode(String taskCode) {
        TaskHgComplany hgComplany = new TaskHgComplany();
        hgComplany.setTaskCode(taskCode);
        return taskHgComplanyMapper.selectList(getQW(hgComplany));
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<TaskHgComplany> taskHgComplanyList = Arrays.stream(ids)
                .map(id -> {
                    TaskHgComplany taskHgComplany = new TaskHgComplany();
                    taskHgComplany.setId(id);
                    taskHgComplany.setIsDel(DeleteStatus.DELETED.getCode());
                    return taskHgComplany;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(taskHgComplanyList)) {
            return R.error("删除失败");
        }

        return R.success();
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        TaskHgComplany taskHgComplany = new TaskHgComplany();
        taskHgComplany.setIsDel(DeleteStatus.DELETED.getCode());
        taskHgComplanyMapper.update(taskHgComplany, Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(TaskHgComplany::getTaskId, taskId));
    }

    @Override
    public void deleteByTaskCodes(Set<String> taskCodes) {
        for (String taskCode : taskCodes) {
            TaskHgComplany hgComplany = new TaskHgComplany();
            hgComplany.setTaskCode(taskCode);
            taskHgComplanyMapper.delete(getQW(hgComplany));
        }
    }

    @Override
    public R<Void> insert(TaskHgComplany hgComplany) {
        //判断该绑定关系是否已经存在
        int count = SqlHelper.retCount(taskHgComplanyMapper.selectCount(Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(TaskHgComplany::getTaskCode, hgComplany.getTaskCode())));
        if (count > 0) {
            return R.error("该围栏与当前任务已经绑定过了");
        }
        int insert = taskHgComplanyMapper.insert(hgComplany);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Void> update(TaskHgComplany hgComplany) {
        int count = SqlHelper.retCount(taskHgComplanyMapper.selectCount(Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(TaskHgComplany::getTaskCode, hgComplany.getTaskCode())
                .ne(TaskHgComplany::getId, hgComplany.getId())));
        if (count > 0) {
            return R.error("该围栏与当前任务已经绑定过了");
        }
        int i = taskHgComplanyMapper.updateById(hgComplany);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public List<TaskHgComplany> selectByTaskId(Long taskId) {
        List<TaskHgComplany> reslist = taskHgComplanyMapper.selectList(Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(TaskHgComplany::getTaskId, taskId));
        return reslist;
    }

    @Override
    public List<TaskHgComplany> selectByTaskId(String taskCode) {
        List<TaskHgComplany> reslist = taskHgComplanyMapper.selectList(Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(TaskHgComplany::getTaskCode, taskCode));
        return reslist;
    }

    private void DeleteForCodes(String taskcode) {
        do {
            List<TaskHgComplany> list = taskHgComplanyMapper.selectList(Wrappers.lambdaQuery(TaskHgComplany.class)
                    .eq(TaskHgComplany::getTaskCode, taskcode)
                    .orderByAsc(TaskHgComplany::getId));
            for (TaskHgComplany item : list) {
                taskHgComplanyMapper.deleteById(item.getId());
            }
        } while (false);
    }

    @Override
    public void insertAndUpdate(Long taskId, String taskCode, List<AddTaskHgComplanyDto> taskcomplaylist, LoginUser loginUser) {
        log.debug("批量保存和更新任务文件表数据,taskCode:{},taskcomplaylist:{},loginUser:{}", taskCode, JSON.toJSONString(taskcomplaylist), JSON.toJSONString(loginUser));
        if (CollectionUtils.isEmpty(taskcomplaylist)) {
            taskcomplaylist = new ArrayList<>();
        }
        Set<String> idSet = taskcomplaylist.stream().map(AddTaskHgComplanyDto::getTaskCode).filter(Objects::nonNull).collect(Collectors.toSet());
        List<TaskHgComplany> list = taskHgComplanyMapper.selectList(Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(TaskHgComplany::getTaskCode, taskCode)
                .orderByAsc(TaskHgComplany::getId));
        Map<String, TaskHgComplany> map = list.stream().collect(Collectors.toMap(TaskHgComplany::getTaskCode, t -> t, (t1, t2) -> t1));
        //需要删除的数据
        Set<String> deleteIdSet = new HashSet<>(map.keySet());
        deleteIdSet.removeAll(idSet);
        //需要新增的数据
        List<TaskHgComplany> addList = new ArrayList<>();
        //需要更新的数据
        List<TaskHgComplany> updateList = new ArrayList<>();
        //需要修改的数据
        taskcomplaylist.forEach(AddTaskComplanyDto -> {
            if (AddTaskComplanyDto.getId() == null || !map.containsKey(AddTaskComplanyDto.getTaskCode())) {
                TaskHgComplany addHgComplany = new TaskHgComplany();
                BeanUtils.copyProperties(AddTaskComplanyDto, addHgComplany);
                addHgComplany.setTaskId(taskId);
                addHgComplany.setTaskCode(taskCode);
                addHgComplany.setCreatorId(loginUser.getUserId());
                addHgComplany.setCreator(loginUser.getUsername());
                addHgComplany.setCreateTime(LocalDateTime.now());
                addList.add(addHgComplany);
            } else {
                TaskHgComplany updateHgComplany = new TaskHgComplany();
                BeanUtils.copyProperties(AddTaskComplanyDto, updateHgComplany);
                updateHgComplany.setUpdaterId(loginUser.getUserId());
                updateHgComplany.setUpdater(loginUser.getUsername());
                updateHgComplany.setUpdateTime(LocalDateTime.now());
                updateList.add(updateHgComplany);
            }
        });
        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            if (CollectionUtils.isNotEmpty(deleteIdSet)) {
                // taskHgComplanyMapper.deleteBatchIds(deleteIdSet);
                DeleteForCodes(taskCode);
            }
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
            if (CollectionUtils.isNotEmpty(updateList)) {
                updateList.forEach(hgComplany -> {
                    taskHgComplanyMapper.updateById(hgComplany);
                });
            }
        });
    }

    @Override
    public List<TaskHgComplany> getAllHgComplany(String cooperativeCompanyCode) {
        // 1. 参数校验
        if (StringUtils.isBlank(cooperativeCompanyCode)) {
            return Collections.emptyList();
        }

        // 2. 查询基础公司数据
        List<TaskHgComplanyRes> sourceList = taskHgComplanyClient.getHgComplanyInfo(cooperativeCompanyCode);
        if (CollectionUtils.isEmpty(sourceList)) {
            return Collections.emptyList();
        }

        // 3. 提取公司ID列表
        List<Long> companyIds = sourceList.stream()
                .map(TaskHgComplanyRes::getComplanyId)
                .collect(Collectors.toList());

        // 4. 批量查询申请记录
        CooperativeEnterpriseApplyReq applyReq = new CooperativeEnterpriseApplyReq();
        applyReq.setServiceCompanyIds(companyIds);
        applyReq.setCooperativeCompanyCode(cooperativeCompanyCode);

        List<CooperativeEnterpriseApply> applyList = iCooperativeEnterpriseApplyService.selectList(applyReq);

        // 5. 构建 Map: companyId -> 申请记录列表
        Map<Long, List<CooperativeEnterpriseApply>> applyMap = applyList.stream()
                .collect(Collectors.groupingBy(CooperativeEnterpriseApply::getServiceCompanyId));

        // 6. 组装结果
        LocalDateTime now = LocalDateTime.now();
        List<TaskHgComplany> resultList = new ArrayList<>(sourceList.size());

        for (TaskHgComplanyRes source : sourceList) {
            TaskHgComplany target = convertToTarget(source);

            List<CooperativeEnterpriseApply> applies = applyMap.get(source.getComplanyId());
            if (CollectionUtils.isNotEmpty(applies)) {
                // 核心优化：根据所有申请记录计算最终状态和时间
                calculateStatusAndTime(target, applies, now);
            }
            if (Objects.equals(target.getCooperativeStatus(), 1)) {
                resultList.add(target);
            }

        }
        return resultList;
    }

    /**
     * 将源对象转换为目标对象
     */
    private TaskHgComplany convertToTarget(TaskHgComplanyRes source) {
        TaskHgComplany target = new TaskHgComplany();
        target.setCompanyName(source.getComplanyName());
        Long companyId = source.getComplanyId();
        target.setId(companyId);
        target.setCompanyCode(source.getComplanyCode());
        target.setCompany(companyId.toString());
        return target;
    }

    /**
     * 根据申请列表计算最终的合作状态、开始时间和结束时间
     */
    private void calculateStatusAndTime(TaskHgComplany target, List<CooperativeEnterpriseApply> applies, LocalDateTime now) {
        // 假设默认状态为“已过期”或“未合作”
        int finalStatus = CooperationStatus.EXPIRED.getIntCode();
        LocalDateTime minStartTime = null;
        LocalDateTime maxEndTime = null;

        for (CooperativeEnterpriseApply apply : applies) {
            LocalDateTime start = apply.getStarttime();
            LocalDateTime end = apply.getEndtime();

            // 确定时间范围（取最早开始，最晚结束）
            if (minStartTime == null || start.isBefore(minStartTime)) {
                minStartTime = start;
            }
            if (maxEndTime == null || end.isAfter(maxEndTime)) {
                maxEndTime = end;
            }

            // 状态优先级判断：进行中 > 待生效 > 已过期
            // 如果当前有一条记录是进行中，则最终状态就是进行中
            if (now.isAfter(start) && now.isBefore(end)) {
                finalStatus = CooperationStatus.SUCCESS.getIntCode(); // 进行中
                // 这里不 break，是为了确保时间范围（minStartTime, maxEndTime）计算准确
            } else if (now.isBefore(start)) {
                // 如果是待生效，且目前状态还不是“进行中”，则标记为待生效
                // 保证“进行中”的优先级高于“待生效”
                finalStatus = CooperationStatus.PENDING_EFFECT.getIntCode();
            }
            // 已过期的情况不需要特殊处理，因为默认就是已过期
        }

        // 设置计算后的结果
        target.setCooperativeStatus(finalStatus);
        if (minStartTime != null) target.setStarttime(minStartTime);
        if (maxEndTime != null) target.setEndtime(maxEndTime);
    }

    @Override
    public List<TaskHgComplany> getHgComplanyBusiness(String[] complanys, Integer taskCycle) {
        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        int days = Objects.nonNull(taskCycle) ? taskCycle : 0;
        //获取任务周期

        List<TaskHgComplanyBusinessRes> templist = taskHgComplanyClient.getHgTaskComplanyBusiness(complanys);
        if (templist == null || templist.isEmpty()) return null;

        List<TaskHgComplany> reslist = new ArrayList<>();
        templist.stream()
                .filter(item -> {
                    if (item.getPerformanceStart() == null || item.getPerformanceEnd() == null) {
                        return false; // 排除null值
                    }

                    LocalDate startDate = item.getPerformanceStart().toLocalDate();
                    LocalDate endDate = item.getPerformanceEnd().toLocalDate();
                    LocalDate deadline = currentDate.plusDays(days);

                    // 判断开始日期是否在当前日期之前或等于当前日期
                    boolean startValid = currentDate.isAfter(startDate) || currentDate.isEqual(startDate);
                    // 判断截止日期是否在当前日期+days之前或等于
                    boolean endValid = deadline.isBefore(endDate) || deadline.isEqual(endDate);

                    return startValid && endValid;
                })
                .forEachOrdered(item -> {
                    TaskHgComplany newitem = new TaskHgComplany();
                    newitem.setCompany(item.getComplanyCode());
                    newitem.setCompanyName(item.getComplanyName());
                    newitem.setComplanyBusineCode(item.getBusineCode());
                    newitem.setComplanyBusineName(item.getBusineName());
                    if (null == item.getComplanyModuleStatus()) {
                        item.setComplanyModuleStatus("0");
                    }
                    newitem.setComplanyModuleStatus(item.getComplanyModuleStatus().equals("0") ? "合规" : "异常");
                    newitem.setTaskSonCode(item.getTaskSonCode());
                    reslist.add(newitem);
                });
        return reslist;
    }

    private TaskHgComplany GetHgTech(String strName, String strCode) {
        TaskHgComplany newitem = new TaskHgComplany();
        newitem.setCompany("hg_tenten");
        newitem.setCompanyName("腾讯地图");
        newitem.setComplanyBusineCode("cheihui_a1");
        newitem.setComplanyBusineName("测绘甲级");
        newitem.setComplanyTechCode(strCode);
        newitem.setComplanyTechName(strName);
        newitem.setComplanyModuleStatus("正常");
        return newitem;
    }

    @Override
    public List<TaskHgComplany> getHgTechForTaskSonCode(String taskSonCode) {
        List<TaskHgComplany> reslist = new ArrayList<>();
        if (taskSonCode.equals(1)) {
            TaskHgComplany newitem = GetHgTech("加密算法", "jimiCode1");
            newitem.setTaskSonCode("1");
            reslist.add(newitem);
        }
        if (taskSonCode.equals(2)) {
            TaskHgComplany newitem = GetHgTech("处理算法", "chuliCode1");
            newitem.setTaskSonCode("2");
            reslist.add(newitem);
        }
        if (taskSonCode.equals(3)) {
            TaskHgComplany newitem = GetHgTech("传输算法", "tansCode1");
            newitem.setTaskSonCode("3");
            reslist.add(newitem);
        }
        return reslist;
    }

    @Override
    public Integer getTaskInfoCount(String busineCode, String techCode, Long companyId, Integer status) {
        return taskHgComplanyMapper.getTaskInfoCount(busineCode, techCode, companyId, status);
    }

    @Override
    public Map<String, Object> getTaskInfoUseCount(String companyId, Integer status) {
        return taskHgComplanyMapper.getTaskInfoUseCount(companyId, status);
    }

    @Override
    public String getTaskInfoBybusineCodeqAndTechCode(String busineCode, String techCode, Long companyId, Integer status) {
        List<TaskInfo> taskInfoList = taskHgComplanyMapper.getTaskInfoBybusineCodeqAndTechCode(busineCode, techCode, companyId, status);

        if (taskInfoList == null || taskInfoList.isEmpty()) {
            return "";
        }

        StringBuilder taskNameBuilder = new StringBuilder();
        for (TaskInfo taskInfo : taskInfoList) {
            taskNameBuilder.append(taskInfo.getTaskName()).append("任务在进行中,");
        }

        // 删除最后一个多余的逗号
        taskNameBuilder.deleteCharAt(taskNameBuilder.length() - 1);
        return taskNameBuilder.toString();
    }

    @Override
    public List<TaskHgComplany> getHgBusinessTech(String[] complanys, String[] business) {
        List<TaskHgComplany> reslist = new ArrayList<>();
        List<TaskHgComplanyTechRes> templist = taskHgComplanyClient.getHgTaskComplanyTech(complanys, business);
        if (templist == null) return null;
        for (TaskHgComplanyTechRes item : templist) {
            TaskHgComplany newitem = new TaskHgComplany();
            newitem.setCompany(item.getComplanyCode());
            newitem.setCompanyName(item.getComplanyName());
            newitem.setTaskSonCode(item.getTaskSonCode());
            newitem.setComplanyTechCode(item.getTechCode());
            newitem.setComplanyTechVersion(item.getTechVersion());
            newitem.setComplanyTechName(item.getTechName());
            newitem.setComplanyBusineCode(item.getBusineCode());
            newitem.setComplanyBusineName(item.getBusineName());
            newitem.setAttach(item.getAttach());
            //if(null == item.getComplanyModuleStatus()) { item.setComplanyModuleStatus("0");}
            newitem.setComplanyModuleStatus(item.getComplanyModuleStatus().equals("0") ? "合规" : "异常");
            reslist.add(newitem);
        }
        return reslist;
    }

    /**
     * 构建查询参数 3个条件
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<TaskHgComplany> getQW(TaskHgComplany hgComplany) {
        if (hgComplany == null) {
            hgComplany = new TaskHgComplany();
        }
        LambdaQueryWrapper<TaskHgComplany> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(hgComplany.getId() != null, TaskHgComplany::getId, hgComplany.getId())
                .eq(TaskHgComplany::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(hgComplany.getTaskId() != null, TaskHgComplany::getTaskId, hgComplany.getTaskId())
                .eq(hgComplany.getTaskCode() != null, TaskHgComplany::getTaskCode, hgComplany.getTaskCode())
                .orderByDesc(TaskHgComplany::getId);
        return lambdaQueryWrapper;
    }
}
