//package io.boot.fast.web.controller.system;
//
//import io.boot.fast.common.annotation.Log;
//import io.boot.fast.common.constant.UserConstants;
//import io.boot.fast.common.domain.R;
//import io.boot.fast.common.domain.tree.TreeSelect;
//import io.boot.fast.common.enums.BusinessType;
//import io.boot.fast.common.utils.StringUtils;
//import io.boot.fast.framework.web.controller.BaseController;
//import io.boot.fast.dao.domain.entity.SysDept;
//import io.boot.fast.services.service.ISysDeptService;
//import com.google.common.collect.Maps;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.apache.commons.lang3.ArrayUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Iterator;
//import java.util.List;
//import java.util.Map;
//
///**
// * 部门信息
// *
// * @author admin
// */
//@RestController
//@RequestMapping("/system/dept")
//@Api(tags = "部门管理")
//public class SysDeptController extends BaseController {
//    @Autowired
//    private ISysDeptService deptService;
//
//    /**
//     * 获取部门列表
//     */
//    //@PreAuthorize("@ss.hasPermi('system:dept:list')")
//    @GetMapping("/list")
//    @ApiOperation("获取部门列表")
//    public R<List<SysDept>> list(SysDept dept) {
//        List<SysDept> depts = deptService.selectDeptList(dept);
//        return R.success(depts);
//    }
//
//    /**
//     * 查询部门列表（排除节点）
//     */
//    //@PreAuthorize("@ss.hasPermi('system:dept:list')")
//    @GetMapping("/list/exclude/{deptId}")
//    @ApiOperation("查询部门列表（排除节点）")
//    public R<List<SysDept>> excludeChild(@PathVariable(value = "deptId", required = false) Long deptId) {
//        List<SysDept> depts = deptService.selectDeptList(new SysDept());
//        Iterator<SysDept> it = depts.iterator();
//        while (it.hasNext()) {
//            SysDept d = (SysDept) it.next();
//            if (d.getId().intValue() == deptId
//                    || ArrayUtils.contains(StringUtils.split(d.getAncestors(), ","), deptId + "")) {
//                it.remove();
//            }
//        }
//        return R.success(depts);
//    }
//
//    /**
//     * 根据部门编号获取详细信息
//     */
//    //@PreAuthorize("@ss.hasPermi('system:dept:query')")
//    @GetMapping(value = "/{deptId}")
//    @ApiOperation("根据部门编号获取详细信息")
//    public R<SysDept> getInfo(@PathVariable Long deptId) {
//        deptService.checkDeptDataScope(deptId);
//        return R.success(deptService.selectDeptById(deptId));
//    }
//
//    /**
//     * 获取部门下拉树列表
//     */
//    @GetMapping("/treeselect")
//    @ApiOperation("获取部门下拉树列表")
//    public R<List<TreeSelect>> treeselect(SysDept dept) {
//        List<SysDept> depts = deptService.selectDeptList(dept);
//        return R.success(deptService.buildDeptTreeSelect(depts));
//    }
//
//    /**
//     * 加载对应角色部门列表树
//     */
//    @GetMapping(value = "/roleDeptTreeselect/{roleId}")
//    @ApiOperation("加载对应角色部门列表树")
//    public R<?> roleDeptTreeselect(@PathVariable("roleId") Long roleId) {
//        List<SysDept> depts = deptService.selectDeptList(new SysDept());
//        Map<String, Object> ajax = Maps.newHashMap();
//        ajax.put("checkedKeys", deptService.selectDeptListByRoleId(roleId));
//        ajax.put("depts", deptService.buildDeptTreeSelect(depts));
//        return R.success(ajax);
//    }
//
//    /**
//     * 新增部门
//     */
//    //@PreAuthorize("@ss.hasPermi('system:dept:add')")
//    @Log(title = "部门管理", businessType = BusinessType.INSERT)
//    @PostMapping
//    @ApiOperation("新增部门")
//    public R<?> add(@Validated @RequestBody SysDept dept) {
//        if (UserConstants.NOT_UNIQUE.equals(deptService.checkDeptNameUnique(dept))) {
//            return R.error("新增部门'" + dept.getDeptName() + "'失败，部门名称已存在");
//        }
//        dept.setCreator(getUsername());
//        dept.setCreatorId(getUserId());
//        return toResult(deptService.insertDept(dept));
//    }
//
//    /**
//     * 修改部门
//     */
//    //@PreAuthorize("@ss.hasPermi('system:dept:edit')")
//    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
//    @PutMapping
//    @ApiOperation("修改部门")
//    public R<?> edit(@Validated @RequestBody SysDept dept) {
//        if (UserConstants.NOT_UNIQUE.equals(deptService.checkDeptNameUnique(dept))) {
//            return R.error("修改部门'" + dept.getDeptName() + "'失败，部门名称已存在");
//        } else if (dept.getParentId().equals(dept.getId())) {
//            return R.error("修改部门'" + dept.getDeptName() + "'失败，上级部门不能是自己");
//        } else if (StringUtils.equals(UserConstants.DEPT_DISABLE, dept.getStatus())
//                && deptService.selectNormalChildrenDeptById(dept.getId()) > 0) {
//            return R.error("该部门包含未停用的子部门！");
//        }
//        dept.setUpdater(getUsername());
//        dept.setUpdaterId(getUserId());
//        return toResult(deptService.updateDept(dept));
//    }
//
//    /**
//     * 删除部门
//     */
//    //@PreAuthorize("@ss.hasPermi('system:dept:remove')")
//    @Log(title = "部门管理", businessType = BusinessType.DELETE)
//    @DeleteMapping("/{deptId}")
//    @ApiOperation("删除部门")
//    public R<?> remove(@PathVariable Long deptId) {
//        if (deptService.hasChildByDeptId(deptId)) {
//            return R.error("存在下级部门,不允许删除");
//        }
//        if (deptService.checkDeptExistUser(deptId)) {
//            return R.error("部门存在用户,不允许删除");
//        }
//        return toResult(deptService.deleteDeptById(deptId));
//    }
//}
