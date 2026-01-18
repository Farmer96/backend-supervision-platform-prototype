package io.boot.fast.web.controller.business;

import io.boot.fast.api.supportunit.CompanyTrainingApi;
import io.boot.fast.api.government.model.req.CompanyTrainingReq;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.CompanyTrainingDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CompanyTraining;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICompanyTrainingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "企业培训表")
@RequestMapping("/business/companyTraining")
public class CompanyTrainingController extends BaseController implements CompanyTrainingApi {

    @Autowired
    ICompanyTrainingService companyTrainingService;

    @Resource
    private ICompanyInfoService companyInfoService;

    @GetMapping("/selectList")
    @ApiOperation("获取企业培训列表")
    @PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<PageResult<CompanyTraining>> selectList(CompanyTrainingDto query)
    {
        startPage();
        query.setServiceCompanyId(getCompanyId());
        List<CompanyTraining> reslist = companyTrainingService.selectList(query);
        return toPage(reslist);
    }


    /**
     * 政府获取企业培训列表
     *
     * @param query 查询实体
     * @return
     */
    @Override
    @PostMapping("/selectListRes")
    @ApiOperation("政府获取企业培训列表")
    @PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<PageResult<CompanyTrainingRes>> selectListRes(@RequestBody CompanyTrainingReq query)
    {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(query.getPageSize());
        pageRequest.setPageNum(query.getPageNum());
        startPage(pageRequest);
        return companyTrainingService.selectListRes(query);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @Override
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    @PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<CompanyTrainingRes> detailsById(@RequestParam("id") Long id) {
        return R.success(companyTrainingService.detailsById(id,getLoginUser()));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "企业培训表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return companyTrainingService.deleteByIds(ids);
    }

    @Log(title = "企业培训表", businessType = OperateType.UPDATE)
    @ApiOperation("上报政府端")
    @GetMapping("/report")
    @PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<Boolean> report(@RequestParam("id") Long id) {
        return companyTrainingService.report(id);
    }

    /**
     * 新增接口
     *
     * @param training 新增数据
     * @return 结果
     */
    @Log(title = "企业培训表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<CompanyTraining> insert(@RequestBody @Validated({InsertGroup.class}) CompanyTraining training) {
        if (getLoginUser().getCompanyId() == null) {
            return R.error("超管没有企业关联信息，不能添加数据");
        }
        CompanyInfo companyInfo = companyInfoService.selectByCode(getLoginUser().getCooperativeCompanyCode());
        training.setServiceCompanyName(getLoginUser().getCompanyName());
        training.setServiceCompanyId(getLoginUser().getCompanyId());
        training.setCompanyId(companyInfo.getId());
        training.setCompanyCode(companyInfo.getCompanyCode());
        training.setCompanyName(companyInfo.getCompanyName());
        training.setCreateTime(LocalDateTime.now());
        training.setCreatorId(getUserId());
        training.setCreator(getUsername());
        return companyTrainingService.insert(training);
    }

    /**
     * 修改接口
     *
     * @param training 删除数据
     * @return 结果
     */
    @Log(title = "企业培训表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<CompanyTraining> update(@RequestBody @Validated({UpdateGroup.class}) CompanyTraining training) {
        training.setUpdateTime(LocalDateTime.now());
        training.setUpdaterId(getUserId());
        training.setUpdater(getUsername());
        return companyTrainingService.update(training);
    }

    /**
     * 流程审批回调
     *
     * @return
     */
    @PostMapping("/approveNotify")
    @Log(title = "企业培训流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("企业培训流程审批回调")
    public R<Void> companyAptitudeNotify(@RequestBody CompanyTrainingRes res) {
        return companyTrainingService.approveNotify(res);
    }

}
