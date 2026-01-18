package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.req.TaskErrorInfoReq;
import io.boot.fast.api.government.TaskErrorInfoApi;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.enums.TaskErrorClass;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.ComplanyFractionBase;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.domain.vo.ComplanyFractionBaseVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.TaskErrorInfoCompanyClient;
import io.boot.fast.services.feign.client.TaskErrorInfoSupportClient;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ITaskErrorInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@Api(tags = "异常关联数据表")
@RequestMapping("/business/taskErrorInfo")
public class TaskErrorInfoController extends BaseController implements TaskErrorInfoApi {
    @Autowired
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Autowired
    private TaskErrorInfoCompanyClient taskErrorInfoCompanyClient;

    @Autowired
    private TaskErrorInfoSupportClient taskErrorInfoSupportClient;

    @Autowired
    private ICompanyInfoService iCompanyInfoService;
    /**
     * 异常数据表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("异常关联数据表列表接口")
    public R<PageResult<TaskErrorInfo>> selectList(TaskErrorInfo taskErrorBase) {
        startPage();
        List<TaskErrorInfo> list = iTaskErrorInfoService.selectList(taskErrorBase);
        return toPage(list);
    }

    /**
     * 异常数据表列表
     *
     * @return
     */
    @GetMapping("/selectListByCode")
    @ApiOperation("异常关联数据表列表接口-提供给其他端查询")
    public List<TaskErrorInfoRes> selectListByCode(@RequestParam String companyType, @RequestParam(required = false) String taskErrorCode) {
        return iTaskErrorInfoService.selectListByCode(companyType, taskErrorCode);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<TaskErrorInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskErrorInfoService.detailsById(id));
    }

    /*
     * 获取加分减分的基础信息
     */
    @GetMapping("/getAllFractionBaseData")
    @ApiOperation("获取加分减分的基础信息")
    //@PreAuthorize("@ss.hasPermi('business:taskErrorInfo')")
    public R<PageResult<ComplanyFractionBaseVo>> getAllFractionBaseData(ComplanyFractionBase fraction) {
        startPage();
        List<ComplanyFractionBaseVo> reslist = iTaskErrorInfoService.SelectFractionBase(fraction);
        return toPage(reslist);
    }

    @GetMapping("/getFractionData")
    @ApiOperation("获取加分减分数据")
    //@PreAuthorize("@ss.hasPermi('business:taskErrorInfo')")
    public R<PageResult<TaskErrorInfo>> getFractionData(
            @RequestParam("bigtype") String bigtype,
            @RequestParam("subtype") String subtype) {
        startPage();
        TaskErrorInfo tmpitem = new TaskErrorInfo();
        tmpitem.setTaskSonCode(bigtype);
        tmpitem.setCompanyType(subtype);
        List<TaskErrorInfo> list = iTaskErrorInfoService.selectList(tmpitem);
        return toPage(list);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskErrorInfoService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskErrorBase 新增数据
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskErrorInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskErrorInfo taskErrorBase) {
        taskErrorBase.setCreateTime(LocalDateTime.now());
        taskErrorBase.setCreatorId(getUserId());
        taskErrorBase.setCreator(getUsername());
        return iTaskErrorInfoService.insert(taskErrorBase);
    }

    /**
     * 修改接口
     *
     * @param taskErrorBase 删除数据
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskErrorInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskErrorInfo taskErrorBase) {
        taskErrorBase.setUpdateTime(LocalDateTime.now());
        taskErrorBase.setUpdaterId(getUserId());
        taskErrorBase.setUpdater(getUsername());
        return iTaskErrorInfoService.update(taskErrorBase);
    }

    /**
     * 修改接口
     *
     * @param taskErrorBases 删除数据
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.UPDATE)
    @ApiOperation("批量修改接口")
    @PostMapping("/updateList")
    public List<TaskErrorInfo> updateList(@RequestBody @Validated({UpdateGroup.class}) List<TaskErrorInfo> taskErrorBases) {
        for (TaskErrorInfo item : taskErrorBases) {
            item.setUpdateTime(LocalDateTime.now());
            item.setUpdaterId(getUserId());
            item.setUpdater(getUsername());
            iTaskErrorInfoService.update(item);
        }
        return taskErrorBases;
    }

    @ApiOperation("同步数据到企业端")
    @GetMapping("/syncDataToCompany")
    public R<?> syncDataToCompany() {
        try {
            CompanyInfo companyInfo = iCompanyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            List<TaskErrorInfo> list = iTaskErrorInfoService.list();
            List<TaskErrorInfoReq> reqList = list.stream().map(item -> {
                TaskErrorInfoReq req = new TaskErrorInfoReq();
                BeanUtils.copyProperties(item, req);
                return req;
            }).collect(Collectors.toList());
            return taskErrorInfoCompanyClient.syncData(reqList);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("同步数据到合规端")
    @GetMapping("/syncDataToSupport")
    public R<?> syncDataToSupport() {
        try {
            CompanyInfo companyInfo = iCompanyInfoService.getById(2);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            List<TaskErrorInfo> list = iTaskErrorInfoService.list();
            List<TaskErrorInfoReq> reqList = list.stream().map(item -> {
                TaskErrorInfoReq req = new TaskErrorInfoReq();
                BeanUtils.copyProperties(item, req);
                return req;
            }).collect(Collectors.toList());
            return taskErrorInfoSupportClient.syncData(reqList);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("获取异常类别")
    @GetMapping("/getErrorCategoryList")
    public R<?> getErrorCategoryList(String errorTypeText) {
        List<TaskErrorInfo> list = iTaskErrorInfoService.list(Wrappers.lambdaQuery(TaskErrorInfo.class)
                .ne(TaskErrorInfo::getConfigClass, TaskErrorClass.ERROR_CLASS4.getIntCode())
                .like(StringUtils.isNotBlank(errorTypeText), TaskErrorInfo::getTaskErrorTypeText, errorTypeText));
        List<Map<String, Object>> mapList = list.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                TaskErrorInfo::getTaskErrorType,
                                item -> {
                                    Map<String, Object> map = new HashMap<>();
                                    map.put("key", item.getTaskErrorType());
                                    map.put("value", item.getTaskErrorTypeText());
                                    return map;
                                },
                                (first, second) -> first  // 去重逻辑
                        ),
                        map -> new ArrayList<>(map.values())
                ));
        return R.success(mapList);
    }
}
