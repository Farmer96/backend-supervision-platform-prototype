package io.boot.fast.web.controller.business;

import io.boot.fast.api.supportunit.CompanySubjectApi;
import io.boot.fast.api.government.model.req.CompanySubjectReq;
import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.CompanySubjectDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CompanySubject;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICompanySubjectService;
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
@Api(tags = "企业课题表")
@RequestMapping("/business/companySubject")
public class CompanySubjectController extends BaseController implements CompanySubjectApi {

    @Autowired
    ICompanySubjectService companySubjectService;

    @Resource
    private ICompanyInfoService companyInfoService;

    @GetMapping("/selectList")
    @ApiOperation("获取企业课题列表")
    @PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<PageResult<CompanySubject>> selectList(CompanySubjectDto query)
    {
        startPage();
        query.setServiceCompanyId(getCompanyId());
        List<CompanySubject> reslist = companySubjectService.selectList(query);
        return toPage(reslist);
    }


    /**
     * 政府获取企业课题列表
     *
     * @param query 查询实体
     * @return
     */
    @Override
    @PostMapping("/selectListRes")
    @ApiOperation("政府获取企业课题列表")
    @PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<PageResult<CompanySubjectRes>> selectListRes(@RequestBody CompanySubjectReq query)
    {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(query.getPageSize());
        pageRequest.setPageNum(query.getPageNum());
        startPage(pageRequest);
        return companySubjectService.selectListRes(query);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    @PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<CompanySubject> detailsById(@RequestParam("id") Long id) {
        return R.success(companySubjectService.detailsById(id,getLoginUser()));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "企业课题表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return companySubjectService.deleteByIds(ids);
    }

    @Log(title = "企业课题表", businessType = OperateType.UPDATE)
    @ApiOperation("上报政府端")
    @GetMapping("/report")
    @PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<Boolean> report(@RequestParam("id") Long id) {
        return companySubjectService.report(id);
    }

    /**
     * 新增接口
     *
     * @param subject 新增数据
     * @return 结果
     */
    @Log(title = "企业课题表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<CompanySubject> insert(@RequestBody @Validated({InsertGroup.class}) CompanySubject subject) {
        if (getLoginUser().getCompanyId() == null) {
            return R.error("超管没有企业关联信息，不能添加数据");
        }
        CompanyInfo companyInfo = companyInfoService.selectByCode(getLoginUser().getCooperativeCompanyCode());
        subject.setServiceCompanyName(getLoginUser().getCompanyName());
        subject.setServiceCompanyId(getLoginUser().getCompanyId());
        subject.setCompanyId(companyInfo.getId());
        subject.setCompanyCode(companyInfo.getCompanyCode());
        subject.setCompanyName(companyInfo.getCompanyName());
        subject.setCreateTime(LocalDateTime.now());
        subject.setCreatorId(getUserId());
        subject.setCreator(getUsername());
        return companySubjectService.insert(subject);
    }

    /**
     * 修改接口
     *
     * @param subject 内容
     * @return 结果
     */
    @Log(title = "企业课题表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<CompanySubject> update(@RequestBody @Validated({UpdateGroup.class}) CompanySubject subject) {
        subject.setUpdateTime(LocalDateTime.now());
        subject.setUpdaterId(getUserId());
        subject.setUpdater(getUsername());
        return companySubjectService.update(subject);
    }

    /**
     * 流程审批回调
     *
     * @return
     */
    @PostMapping("/approveNotify")
    @Log(title = "企业课题流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("企业课题流程审批回调")
    public R<Void> companyAptitudeNotify(@RequestBody CompanySubjectRes res) {
        return companySubjectService.approveNotify(res);
    }

}
