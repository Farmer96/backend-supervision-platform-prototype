package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.SysDictDataDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.ComplanyFractionBase;
import io.boot.fast.dao.domain.entity.SysDictData;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.domain.vo.ComplanyFractionBaseVo;
import io.boot.fast.dao.mapper.TaskErrorInfoMapper;
import io.boot.fast.services.service.ITaskErrorInfoService;
import io.boot.fast.services.service.IComplanyFractionBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import io.boot.fast.services.service.ISysDictDataService;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class TaskErrorInfoServiceImpl extends ServiceImpl<TaskErrorInfoMapper, TaskErrorInfo> implements ITaskErrorInfoService {

    @Autowired
    private TaskErrorInfoMapper taskErrorInfoMapper;
    @Autowired
    private ISysDictDataService iSysDictDataService;
    @Autowired
    private IComplanyFractionBaseService iComplanyfractionBaseService;

    @Override
    public List<TaskErrorInfo> selectList(TaskErrorInfo taskErrorBase) {
        return taskErrorInfoMapper.selectList(getQW(taskErrorBase));
    }

    @Override
    public TaskErrorInfo detailsById(Long id) {
        return taskErrorInfoMapper.selectById(id);
    }

    @Override
    public R<TaskErrorInfo> insert(TaskErrorInfo taskErrorBase) {
        // 查询编码是否已存在
        TaskErrorInfo taskErrorInfo = selectByErrorCode(taskErrorBase.getTaskErrorCode(), taskErrorBase.getCompanyType());
        if (taskErrorInfo != null) {
            return R.error("异常编码已存在");
        }

        int i = taskErrorInfoMapper.insert(taskErrorBase);
        if (i > 0) {
            return R.success(detailsById(taskErrorBase.getId()));
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public TaskErrorInfo selectByErrorCode(String taskErrorCode, String companyType) {
        LambdaQueryWrapper<TaskErrorInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotNull(taskErrorCode), TaskErrorInfo::getTaskErrorCode, taskErrorCode)
                .eq(StringUtils.isNotBlank(companyType), TaskErrorInfo::getCompanyType, companyType);
        List<TaskErrorInfo> taskErrorInfos = taskErrorInfoMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(taskErrorInfos)) {
            return null;
        }
        return taskErrorInfos.get(0);
    }

    @Override
    public List<TaskErrorInfoRes> selectListByCode(String companyType, String taskErrorCode) {
        List<String> taskErrorCodeList = new ArrayList<>();
        if (StringUtils.isNotEmpty(taskErrorCode)) {
            taskErrorCodeList = Arrays.asList(taskErrorCode.split(","));
        }

        List<TaskErrorInfo> list = taskErrorInfoMapper.selectList(Wrappers.lambdaQuery(TaskErrorInfo.class)
                .eq(TaskErrorInfo::getCompanyType, companyType)
                .in(com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isNotEmpty(taskErrorCodeList), TaskErrorInfo::getTaskErrorCode, taskErrorCodeList));
        List<TaskErrorInfoRes> taskErrorInfoResList = new ArrayList<>();
        list.forEach(taskErrorInfo -> {
            TaskErrorInfoRes taskErrorInfoRes = new TaskErrorInfoRes();
            BeanUtils.copyProperties(taskErrorInfo, taskErrorInfoRes);
            taskErrorInfoResList.add(taskErrorInfoRes);
        });
        return taskErrorInfoResList;
    }

    @Override
    public R<TaskErrorInfo> update(TaskErrorInfo taskErrorBase) {
        int i = taskErrorInfoMapper.updateById(taskErrorBase);
        if (i > 0) {
            return R.success(detailsById(taskErrorBase.getId()));
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = taskErrorInfoMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public List<ComplanyFractionBaseVo> SelectFractionBase(ComplanyFractionBase fractionbase) {
        List<ComplanyFractionBaseVo> outlist = new ArrayList<>();
        List<ComplanyFractionBase> reslist = iComplanyfractionBaseService.selectList(fractionbase);
        if (null == reslist || reslist.isEmpty()) {
            ComplanyFractionBase newitem = new ComplanyFractionBase();
            reslist.add(newitem);
        }
        SysDictDataDto finditem = new SysDictDataDto();
        finditem.setDictType(DictTypeConstants.RiskLevel);//风险等级
        List<SysDictData> rsileve = iSysDictDataService.selectDictDataList(finditem);
        SysDictDataDto finditem1 = new SysDictDataDto();
        finditem1.setDictType(DictTypeConstants.ComplianceLevel);//合格等级
        List<SysDictData> rsileve1 = iSysDictDataService.selectDictDataList(finditem1);
        if (null == rsileve && null == rsileve1) return outlist;
        for (ComplanyFractionBase item : reslist) {
            ComplanyFractionBaseVo newitem = new ComplanyFractionBaseVo();
            newitem.setStartTime(item.getStartTime());
            newitem.setEndTime(item.getEndTime());
            newitem.setCycleYears(item.getCycleYears());
            newitem.setTypeName(item.getTypeName());
            newitem.setId(item.getId());
            if (rsileve.size() > 0) {
                newitem.setType(DictTypeConstants.RiskLevel);
                //添加基础数据//风险等级
                newitem.setRiskLevels(rsileve);
            }
            if (rsileve1.size() > 0) {
                newitem.setType(DictTypeConstants.ComplianceLevel);
                //添加基础数据//合规等级
                newitem.setComplianceLevels(rsileve1);
            }
            outlist.add(newitem);
        }
        return outlist;
    }

    @Override
    public List<TaskErrorInfo> getFractionData(String bigtype, String subType) {
        TaskErrorInfo finditem = new TaskErrorInfo();
        finditem.setCompanyType(subType);
        //List<TaskErrorInfo> outlist = "";
        return null;
    }

    /**
     * 构建查询参数
     *
     * @param taskErrorBase
     * @return
     */
    private LambdaQueryWrapper<TaskErrorInfo> getQW(TaskErrorInfo taskErrorBase) {
        if (taskErrorBase == null) {
            taskErrorBase = new TaskErrorInfo();
        }
        LambdaQueryWrapper<TaskErrorInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskErrorInfo.class)
                .eq(taskErrorBase.getId() != null, TaskErrorInfo::getId, taskErrorBase.getId())
                .eq(taskErrorBase.getFractionBaseId() != null, TaskErrorInfo::getFractionBaseId, taskErrorBase.getFractionBaseId())
                .eq(taskErrorBase.getCompanyType() != null, TaskErrorInfo::getCompanyType, taskErrorBase.getCompanyType())
                .eq(taskErrorBase.getConfigCategory() != null, TaskErrorInfo::getConfigCategory, taskErrorBase.getConfigCategory())
                .eq(taskErrorBase.getUpgradeValue() != null, TaskErrorInfo::getUpgradeValue, taskErrorBase.getUpgradeValue())
                .eq(taskErrorBase.getUnit() != null, TaskErrorInfo::getUnit, taskErrorBase.getUnit())
                .eq(taskErrorBase.getCompanyId() != null, TaskErrorInfo::getCompanyId, taskErrorBase.getCompanyId())
                .eq(taskErrorBase.getTaskErrorCode() != null, TaskErrorInfo::getTaskErrorCode, taskErrorBase.getTaskErrorCode())
                .eq(taskErrorBase.getTaskErrorType() != null, TaskErrorInfo::getTaskErrorType, taskErrorBase.getTaskErrorType())
                .eq(taskErrorBase.getConfigClass() != null, TaskErrorInfo::getConfigClass, taskErrorBase.getConfigClass())
                .eq(taskErrorBase.getTaskErrorlevel() != null, TaskErrorInfo::getTaskErrorlevel, taskErrorBase.getTaskErrorlevel())
                .eq(taskErrorBase.getTaskSonCode() != null, TaskErrorInfo::getTaskSonCode, taskErrorBase.getTaskSonCode()
                ).orderByAsc(TaskErrorInfo::getTaskErrorType).orderByAsc(TaskErrorInfo::getTaskErrorCode).orderByDesc(TaskErrorInfo::getId);
        return lambdaQueryWrapper;
    }
}
