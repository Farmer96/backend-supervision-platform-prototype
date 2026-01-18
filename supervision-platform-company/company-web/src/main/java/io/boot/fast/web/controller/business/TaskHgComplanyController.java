package io.boot.fast.web.controller.business;

import io.boot.fast.api.company.TaskHgComplanyApi;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.AddTaskHgComplanyDto;
import io.boot.fast.dao.domain.entity.TaskHgComplany;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.ITaskHgComplanyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


@RestController
@Api(tags = "任务合规支持单位表")
@RequestMapping("/business/taskHgComplany")
public class TaskHgComplanyController extends BaseController implements TaskHgComplanyApi {

    @Autowired
    private ITaskHgComplanyService iTaskHgComplanyService;

    /**
     * 分页查询任务子表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("任务数据列表接口")
    public R<PageResult<TaskHgComplany>> selectList(TaskHgComplany hgComplany) {
        startPage();
        List<TaskHgComplany> list = iTaskHgComplanyService.selectList(hgComplany);
        return toPage(list);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<TaskHgComplany> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskHgComplanyService.detailsById(id));
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsByTaskId")
    @ApiOperation("通过taskId查询详细信息")
    public R<List<TaskHgComplany>> detailsByTaskId(@RequestParam("taskId") Long taskId) {
        return R.success(iTaskHgComplanyService.detailsByTaskId(taskId));
    }


    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "合规表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskHgComplanyService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskFence 新增数据
     * @return 结果
     */
    @Log(title = "合规表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<Void> insert(@RequestBody @Validated({InsertGroup.class}) TaskHgComplany hgComplany) {
        hgComplany.setCreateTime(LocalDateTime.now());
        hgComplany.setCreatorId(getUserId());
        hgComplany.setCreator(getUsername());
        return iTaskHgComplanyService.insert(hgComplany);
    }

    /**
     * 修改接口
     *
     * @param hgComplany 删除数据
     * @return 结果
     */
    @Log(title = "合规表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Validated({UpdateGroup.class}) TaskHgComplany hgComplany) {
        hgComplany.setUpdateTime(LocalDateTime.now());
        hgComplany.setUpdaterId(getUserId());
        hgComplany.setUpdater(getUsername());
        return iTaskHgComplanyService.update(hgComplany);
    }


    /**
     * 获取所有合规支持单位包括本企业
     */
    @GetMapping("/getAllHgComplany")
    @ApiOperation("获取所有合规支持单位包括本企业")
    public R<List<TaskHgComplany>> getAllHgComplany() {
        LoginUser loginUser = getLoginUser();
        List<TaskHgComplany> allHgComplany = iTaskHgComplanyService.getAllHgComplany(loginUser.getCompanyCode());
        //添加企业端公司
        TaskHgComplany taskHgComplany = new TaskHgComplany();
        taskHgComplany.setCompanyName(loginUser.getCompanyName());
        taskHgComplany.setCompanyCode(loginUser.getCompanyCode());
        taskHgComplany.setId(loginUser.getCompanyId());
        taskHgComplany.setCompany(loginUser.getCompanyId().toString());
        //3表示本企业
        taskHgComplany.setCooperativeStatus(3);
        allHgComplany.add(taskHgComplany);
        return R.success(allHgComplany);
    }

    /**
     * 获取所有合规支持单位不包括本企业
     */
    @GetMapping("/getAllSupportCompany")
    @ApiOperation("获取所有合规支持单位不包括本企业")
    public R<List<TaskHgComplany>> getAllSupportCompany() {
        LoginUser loginUser = getLoginUser();
        List<TaskHgComplany> allHgComplany = iTaskHgComplanyService.getAllHgComplany(loginUser.getCompanyCode());
        return R.success(allHgComplany);
    }


    /**
     * 获取合规支持单位的业务
     *
     * @param complanys
     * @param taskCycle
     * @return
     */
    @GetMapping("/getHgComplanyBusiness")
    @ApiOperation("获取合规的业务")
    public R<List<TaskHgComplany>> getHgComplanyBusiness(@RequestParam("Complanys") String[] complanys, @RequestParam("taskCycle") Integer taskCycle) {
        return R.success(iTaskHgComplanyService.getHgComplanyBusiness(complanys, taskCycle));
    }

    /**
     * 获取合规支持单位的业务
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/getHgBusinessTech")
    @ApiOperation("获取合规的业务功能")
    public R<List<TaskHgComplany>> getHgBusinessTash(@RequestParam("Complanys") String[] complanys,
                                                     @RequestParam(value = "Business", required = false) String[] business
    ) {
        return R.success(iTaskHgComplanyService.getHgBusinessTech(complanys, business));
    }

    @Log(title = "合规的业务表", businessType = OperateType.INSERT)
    @ApiOperation("新增/修改并上报接口")
    @PostMapping("/insertAndupdate")
    public R<Void> insertAndUpdate(@RequestBody @Validated({InsertGroup.class}) List<AddTaskHgComplanyDto> taskHgComplany) {
        if (taskHgComplany.isEmpty()) return R.error();
        String taskCode = taskHgComplany.get(0).getTaskCode();
        if (null == taskCode || taskCode.isEmpty()) return R.error();
        iTaskHgComplanyService.insertAndUpdate(Long.valueOf(0), taskCode, taskHgComplany, getLoginUser());
        return R.success();
    }

    /*任务环境获取技术支持 */
    @GetMapping("getHgTechForTaskSonCode")
    @ApiOperation("任务环境获取技术支持")
    public R<List<TaskHgComplany>> getHgTechForTaskSonCode(@RequestParam("taskSonCode") String taskSonCode) {
        return R.success(iTaskHgComplanyService.getHgTechForTaskSonCode(taskSonCode));
    }

    @Override
    @ApiOperation("根据业务code校验是否有任务运行中")
    @GetMapping("/isVerificationTaskRunBybusinessCode")
    @ApiImplicitParam(name = "businessCode", value = "合规业务code", dataTypeClass = String.class)
    public R<String> isVerificationTaskRunBybusinessCode(@RequestParam("businessCode") String businessCode) {
        return R.success(iTaskHgComplanyService.getTaskInfoBybusineCodeqAndTechCode(businessCode, null, null, null));
    }

    @Override
    @ApiOperation("根据业务code查询任务是否已使用")
    @GetMapping("/isUsedTaskStatus")
    @ApiImplicitParam(name = "businessCode", value = "合规业务code", dataTypeClass = String.class)
    public R<Boolean> isUsedTaskStatusBybusinessCode(@RequestParam("businessCode") String businessCode) {
        Integer count = iTaskHgComplanyService.getTaskInfoCount(businessCode, null, null, null);
        return R.success(count > 0);
    }

    @Override
    @ApiOperation("根据技术code校验是否有任务运行中")
    @GetMapping("/isVerificationTaskRunBytechCode")
    @ApiImplicitParam(name = "techCode", value = "合规技术code", dataTypeClass = String.class)
    public R<String> isVerificationTaskRunBytechCode(@RequestParam("techCode") String techCode) {
        return R.success(iTaskHgComplanyService.getTaskInfoBybusineCodeqAndTechCode(null, techCode, null, null));
    }

    @Override
    @ApiOperation("根据技术code查询任务是否已使用")
    @GetMapping("/isUsedTaskStatusByTechCode")
    @ApiImplicitParam(name = "techCode", value = "合规技术code", dataTypeClass = String.class)
    public R<Boolean> isUsedTaskStatusBytechCode(@RequestParam("techCode") String techCode) {
        Integer count = iTaskHgComplanyService.getTaskInfoCount(null, techCode, null, null);
        return R.success(count > 0);
    }

    @Override
    @ApiOperation("查询合规商合规技术合规业务使用统计")
    @GetMapping("/getTaskInfoUseCount")
    @ApiImplicitParam(name = "companyId", value = "合规商ID", dataTypeClass = Long.class)
    public R<Map<String, Object>> getTaskInfoUseCount(@RequestParam("companyId") Long companyId) {
        return R.success(iTaskHgComplanyService.getTaskInfoUseCount(companyId.toString(), null));
    }

}
