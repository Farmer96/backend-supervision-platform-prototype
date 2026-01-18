package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.EnterpriseStandardRelation;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IEnterpriseStandardRelationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@Slf4j
@RestController
@Api(tags = "企业标准关联关系")
@RequestMapping("/business/standard-relation")
public class EnterpriseStandardRelationController extends BaseController {

    @Resource
    private IEnterpriseStandardRelationService enterpriseStandardRelationService;

    @ApiOperation("查询关联关系详情")
    @GetMapping("/detail")
    public R<EnterpriseStandardRelation> detail(Long id) {
        EnterpriseStandardRelation relation = enterpriseStandardRelationService.getById(id);
        return R.success(relation);
    }

    @ApiOperation("分页查询关联关系列表")
    @GetMapping("/page")
    public R<PageResult<EnterpriseStandardRelation>> page(EnterpriseStandardRelation enterpriseStandardRelation) {
        startPage();
        return R.success(PageResult.of(enterpriseStandardRelationService.list(Wrappers.query(enterpriseStandardRelation))));
    }

    @ApiOperation("新增关联关系")
    @PostMapping("/add")
    public R<?> add(@Valid @RequestBody EnterpriseStandardRelation enterpriseStandardRelation) {
        // 设置基础信息
        enterpriseStandardRelation.createBaseInfo();

        boolean success = enterpriseStandardRelationService.save(enterpriseStandardRelation);
        if (success) {
            log.info("新增企业标准关联关系成功，企业名称：{}", enterpriseStandardRelation.getCompanyName());
            return R.success("新增成功");
        } else {
            log.error("新增企业标准关联关系失败，企业名称：{}", enterpriseStandardRelation.getCompanyName());
            return R.error("新增失败");
        }
    }

    @ApiOperation("修改关联关系")
    @PostMapping("/update")
    public R<?> update(@Valid @RequestBody EnterpriseStandardRelation enterpriseStandardRelation) {
        if (enterpriseStandardRelation.getId() == null) {
            return R.error("ID不能为空");
        }

        // 设置更新信息
        enterpriseStandardRelation.updateBaseInfo();

        boolean success = enterpriseStandardRelationService.updateById(enterpriseStandardRelation);
        if (success) {
            log.info("修改企业标准关联关系成功，ID：{}", enterpriseStandardRelation.getId());
            return R.success("修改成功");
        } else {
            log.error("修改企业标准关联关系失败，ID：{}", enterpriseStandardRelation.getId());
            return R.error("修改失败");
        }
    }

    @ApiOperation("删除关联关系")
    @GetMapping("/delete")
    public R<?> delete(Long id) {
        if (id == null) {
            return R.error("ID不能为空");
        }
        EnterpriseStandardRelation relation = enterpriseStandardRelationService.getById(id);
        relation.setIsDel(1);
        boolean success = enterpriseStandardRelationService.updateById(relation);
        if (success) {
            log.info("删除企业标准关联关系成功，ID：{}", id);
            return R.success("删除成功");
        } else {
            log.error("删除企业标准关联关系失败，ID：{}", id);
            return R.error("删除失败");
        }
    }
}