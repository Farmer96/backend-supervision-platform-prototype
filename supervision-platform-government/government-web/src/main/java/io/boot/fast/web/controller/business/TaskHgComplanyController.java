package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.government.TaskHgComplanyApi;
import io.boot.fast.api.government.model.res.TaskHgComplanyBusinessRes;
import io.boot.fast.api.government.model.res.TaskHgComplanyRes;
import io.boot.fast.api.government.model.res.TaskHgComplanyTechRes;
import io.boot.fast.api.government.model.res.TaskInfoRes;
import io.boot.fast.common.enums.CompanyType;
import io.boot.fast.common.enums.ComplianceStatus;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.mapper.*;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@RestController
@Api(tags = "合规企业")
@RequestMapping("/business/taskHgComplanyInfo")
public class TaskHgComplanyController extends BaseController implements TaskHgComplanyApi {
    @Autowired
    private CompanyInfoMapper companyInfoMapper;
    @Autowired
    private ComplianceBusinessMapper complianceBusinessMapper;
    @Autowired
    private ComplianceTechnologyMapper complianceTechnologyMapper;
    @Autowired
    private ICompanyInfoService iCompanyInfoService;
    @Autowired
    private BusinessTechnologyMapper businessTechnologyMapper;

    @Autowired
    private TaskInfoMapper taskInfoMapper;

    @Override
    @GetMapping("/getHgComplanyInfo")
    @ApiOperation("获取合规企业列表")
    public List<TaskHgComplanyRes> getHgComplanyInfo(String cooperativeCompanyCode) {
       // CompanyInfo companyInfo = iCompanyInfoService.getById(getCompanyId());
        List<CompanyInfo> tempList = companyInfoMapper.selectList(Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(CompanyInfo::getCompanyType, CompanyType.SERVICE.getCode())
                .eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(CompanyInfo::getCooperativeCompanyCode, cooperativeCompanyCode)
                .orderByAsc(CompanyInfo::getId));

        if (tempList == null || tempList.isEmpty()) return null;
        List<TaskHgComplanyRes> reslist = new ArrayList<>();
        for (CompanyInfo item : tempList) {
            TaskHgComplanyRes newitem = new TaskHgComplanyRes();
            newitem.setComplanyCode(item.getCompanyCode());
            newitem.setComplanyName(item.getCompanyName());
            newitem.setStatus(item.getCompanyStats());
            newitem.setComplanyId(item.getId());
            reslist.add(newitem);
        }
        return reslist;
    }

    @Override
    @GetMapping("/getHgTaskComplanyBusiness")
    @ApiOperation("获取合规业务列表")
    public List<TaskHgComplanyBusinessRes> getHgTaskComplanyBusiness(@RequestParam("complayids") String[] complayids) {
        if (null == complayids)
            return null;
        List<Long> tmpquel = Arrays.stream(complayids)
                .map(Long::parseLong)
                .collect(Collectors.toList());
        List<Integer> processStatusList = new ArrayList<>();
        processStatusList.add(ProcessStatus.SQTG.getCode());
        processStatusList.add(ProcessStatus.SQZ.getCode());
        List<ComplianceBusiness> templist = complianceBusinessMapper.selectList(Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(ComplianceBusiness::getIsDel, DeleteStatus.ACTIVE.getCode())
                .in(ComplianceBusiness::getProcessStatus, processStatusList)
                .in(ComplianceBusiness::getServiceCompanyId, tmpquel));
        if (null == templist) return null;
        List<TaskHgComplanyBusinessRes> resList = new ArrayList<>();
        for (ComplianceBusiness item : templist) {
            TaskHgComplanyBusinessRes newitem = new TaskHgComplanyBusinessRes();
            newitem.setBusineCode(item.getBusinessCode());
            newitem.setBusineName(item.getBusinessName());
            newitem.setComplanyCode(item.getComplanyCode());
            newitem.setComplanyName(item.getComplanyName());
            newitem.setPerformanceEnd(item.getPerformanceEnd());
            newitem.setProcessStatus(item.getProcessStatus());
            newitem.setPerformanceStart(item.getPerformanceStart());
            resList.add(newitem);
        }
        return resList;
    }


    private List<TaskHgComplanyTechRes> getHgTaskComplanyTechForComplayIds(String[] complayids) {
        List<TaskHgComplanyTechRes> reslit = new ArrayList<>();
        List<Long> complist = new ArrayList<>();
        for (String str : complayids) complist.add(Long.valueOf(str));
        List<ComplianceTechnology> techbusin = complianceTechnologyMapper.selectList(Wrappers.lambdaQuery(ComplianceTechnology.class)
                .in(complayids != null, ComplianceTechnology::getServiceCompanyId, complist)
                .eq(ComplianceTechnology::getProcessStatus, ProcessStatus.SQTG.getCode())
               // .eq(ComplianceTechnology::getHistoryStatus, 0)
                .eq(ComplianceTechnology::getIsDel, DeleteStatus.ACTIVE.getCode())
        );
        for (ComplianceTechnology item : techbusin) {
            TaskHgComplanyTechRes newitem = new TaskHgComplanyTechRes();
            newitem.setTechCode(item.getTechCode());
            newitem.setTechVersion(item.getTechVersion());
            newitem.setTechName(item.getTechName());
            CompanyInfo company = iCompanyInfoService.getById(item.getServiceCompanyId());
            if (company != null) newitem.setComplanyName(company.getCompanyName());
            newitem.setComplanyCode(item.getServiceCompanyId().toString());
            newitem.setStatus(item.getStatus().toString());
            newitem.setTaskSonCode(item.getTaskSonCode().toString());
            newitem.setComplanyModuleStatus("1");
            if (!Objects.isNull(item.getProcessStatus())) {
                newitem.setComplanyModuleStatus(ProcessStatus.SQTG.getCode() == item.getProcessStatus() ? "0" : "1");
            }
            newitem.setAttach(item.getAttach());
            reslit.add(newitem);
        }
        return reslit;
    }


    @Override
    @GetMapping("/getHgTaskComplanyTech")
    @ApiOperation("获取合规技术列表")
    public List<TaskHgComplanyTechRes> getHgTaskComplanyTech(@RequestParam("complayids") String[] complayids,
                                                             @RequestParam(value = "business", required = false) String[] business
    ) {
        List<Long> tmpquel = new ArrayList<>();
        for (String str : complayids) tmpquel.add(Long.valueOf(str));
        if (business == null)
            return getHgTaskComplanyTechForComplayIds(complayids);
        //
        List<String> tmpque2 = new ArrayList<>(Arrays.asList(business));
        List<BusinessTechnology> tmplist1 = businessTechnologyMapper.selectList(Wrappers.lambdaQuery(BusinessTechnology.class)
                .in(BusinessTechnology::getServiceCompanyId, tmpquel)
                .eq(BusinessTechnology::getIsDel, DeleteStatus.ACTIVE.getCode())
                .in(BusinessTechnology::getBusinessCode, tmpque2)
        );
        if (null == tmplist1 || tmplist1.isEmpty())
            return null;
        List<TaskHgComplanyTechRes> reslit = new ArrayList<>();
        List<Integer> processStatusList = new ArrayList<>();
        processStatusList.add(ProcessStatus.SQTG.getCode());
        processStatusList.add(ProcessStatus.SQZ.getCode());
        for (BusinessTechnology item : tmplist1) {
            ComplianceTechnology techbusin = complianceTechnologyMapper.selectOne(Wrappers.lambdaQuery(ComplianceTechnology.class)
                    .eq(item.getTechCode() != null, ComplianceTechnology::getTechCode, item.getTechCode())
                    .in(ComplianceTechnology::getProcessStatus, processStatusList)
                    .eq(ComplianceTechnology::getIsDel, DeleteStatus.ACTIVE.getCode())
                    //.eq(ComplianceTechnology::getHistoryStatus, 0)
                    .last(" limit 1 ")
            );
            if (null == techbusin) continue;

            ComplianceBusiness buissitem = complianceBusinessMapper.selectOne(Wrappers.lambdaQuery(ComplianceBusiness.class)
                    .eq(ComplianceBusiness::getBusinessCode, item.getBusinessCode())
                    .eq(ComplianceBusiness::getIsDel, DeleteStatus.ACTIVE.getCode())
                    .in(ComplianceBusiness::getProcessStatus, processStatusList));
            TaskHgComplanyTechRes newitem = new TaskHgComplanyTechRes();
            newitem.setTaskSonCode(techbusin.getTaskSonCode().toString());
            newitem.setAttach(techbusin.getAttach());
            if (null != buissitem) {
                if (null == buissitem.getStatus()) buissitem.setStatus("0");
                newitem.setComplanyModuleStatus(ProcessStatus.SQTG.getCode() == buissitem.getProcessStatus() ? "0" : "1");
                newitem.setBusineCode(buissitem.getBusinessCode());
                newitem.setBusineName(buissitem.getBusinessName());
            }
            newitem.setTechCode(item.getTechCode());
            newitem.setTechName(item.getTechName());
            newitem.setTechVersion(techbusin.getTechVersion());
            CompanyInfo company = iCompanyInfoService.getById(item.getServiceCompanyId());
            if (company != null) newitem.setComplanyName(company.getCompanyName());
            newitem.setComplanyCode(item.getServiceCompanyId().toString());
            newitem.setComplanyId(item.getServiceCompanyId());
            newitem.setComplanyModuleStatus("0");
            reslit.add(newitem);
        }
        return reslit;
    }


    @Override
    @GetMapping("/getHgTaskList")
    @ApiOperation("获取任务列表")
    public List<TaskInfoRes> getHgTaskInfoList(@RequestParam(value = "busineCode", required = true) String busineCode) {
        List<TaskInfoRes> taskInfoResList = new ArrayList<>();
        List<TaskInfo> taskInfoList = taskInfoMapper.selectListByBusineCode(busineCode);
        if (taskInfoList != null && !taskInfoList.isEmpty()) {
            for (TaskInfo taskInfo : taskInfoList) {
                TaskInfoRes taskInfoRes = new TaskInfoRes();
                BeanUtils.copyProperties(taskInfo, taskInfoRes);
                taskInfoResList.add(taskInfoRes);
            }
        }
        return taskInfoResList;
    }
}
