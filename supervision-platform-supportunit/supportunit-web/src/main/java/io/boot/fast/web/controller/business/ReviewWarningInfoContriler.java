package io.boot.fast.web.controller.business;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.framework.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.boot.fast.dao.domain.entity.ReviewWarningInfo;
import io.boot.fast.dao.domain.dto.ReviewWarningInfoDto;
import io.boot.fast.services.service.IReviewWarningInfoService;


@RestController
@Api(tags = "审查预警表")
@RequestMapping("/business/ReviewWarningInfo")
@PreAuthorize("@ss.hasPermi('business:ReviewWarningInfo')")
public class ReviewWarningInfoContriler extends BaseController{

    @Autowired
    private IReviewWarningInfoService iReviewWarningInfoService;

    /**
     * 审查预警表
     * @ArchiverePortinfoDto
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("审查预警表接口")
    public R<PageResult<ReviewWarningInfo>> selectList(ReviewWarningInfoDto portinfo) {
        startPage();
        List<ReviewWarningInfo> list = iReviewWarningInfoService.selectList(portinfo);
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
    public R<ReviewWarningInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iReviewWarningInfoService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "审查预警表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<ReviewWarningInfo> insert(@RequestBody @Validated({InsertGroup.class}) ReviewWarningInfo portinfo) {
        portinfo.setCreateTime(LocalDateTime.now());
        portinfo.setCreatorId(getUserId());
        portinfo.setCreator(getUsername());
        return iReviewWarningInfoService.insert(portinfo);
    }

    /**
     * 修改接口
     *
     * @param ArchiverePortinfo 删除数据
     * @return 结果
     */
    @Log(title = "审查预警表", businessType = OperateType.UPDATE)
    @ApiOperation("企业修改接口")
    @PostMapping("/update")
    public R<ReviewWarningInfo> update(@RequestBody @Validated({UpdateGroup.class}) ReviewWarningInfo portinfo) {
        portinfo.setUpdateTime(LocalDateTime.now());
        portinfo.setUpdaterId(getUserId());
        portinfo.setUpdater(getUsername());
        return iReviewWarningInfoService.update(portinfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "审查预警表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iReviewWarningInfoService.deleteByIds(ids);
    }


}
