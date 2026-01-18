package io.boot.fast.web.controller.system;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.constant.UserConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.poi.ExcelUtil;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.framework.web.service.SysPermissionService;
import io.boot.fast.framework.web.service.TokenService;
import io.boot.fast.dao.domain.dto.SysRoleDto;
import io.boot.fast.dao.domain.entity.SysRole;
import io.boot.fast.dao.domain.entity.SysUser;
import io.boot.fast.dao.domain.entity.SysUserRole;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.ISysRoleService;
import io.boot.fast.services.service.ISysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色信息
 *
 * @author admin
 */
@RestController
@RequestMapping("/system/role")
@Api(tags = "角色管理")
public class SysRoleController extends BaseController {
    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private ISysUserService userService;

    @PreAuthorize("@ss.hasPermi('system:role')")
    @GetMapping("/list")
    @ApiOperation("角色列表")
    public R<PageResult<SysRole>> list(SysRoleDto role) {
        // 1. 获取当前用户的角色权限
        Long userId = getLoginUser().getUserId();
        Set<String> rolesOfCurrentUser = roleService.selectRolePermissionByUserId(userId);
        // 2. 分页查询
        startPage();
        // 3. 查询所有角色
        List<SysRole> allRoles = roleService.selectRoleList(role);

        // 4. 根据权限过滤角色
        List<SysRole> filteredRoles;
        if (rolesOfCurrentUser.contains("admin")) {
            // 管理员可以看到所有角色
            filteredRoles = allRoles;
        } else {
            // 非管理员只能查看非管理员角色
            filteredRoles = allRoles.stream()
                    .filter(r -> !"admin".equals(r.getRoleKey())) // 假设角色有roleKey字段标识是否为admin
                    .collect(Collectors.toList());
        }

        return toPage(filteredRoles);
    }

    @Log(title = "角色管理", businessType = OperateType.EXPORT)
    //@PreAuthorize("@ss.hasPermi('system:role:export')")
    @GetMapping("/export")
    @ApiOperation("导出角色")
    public R<String> export(SysRoleDto role) {
        List<SysRole> list = roleService.selectRoleList(role);
        ExcelUtil<SysRole> util = new ExcelUtil<SysRole>(SysRole.class);
        return util.exportExcel(list, "角色数据");
    }

    /**
     * 根据角色编号获取详细信息
     */
    //@PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping(value = "/{roleId}")
    @ApiOperation("根据角色编号获取详细信息")
    public R<SysRole> getInfo(@PathVariable Long roleId) {
        roleService.checkRoleDataScope(roleId);
        return R.success(roleService.selectRoleById(roleId));
    }

    /**
     * 新增角色
     */
    @PreAuthorize("@ss.hasPermi('system:role')")
    @Log(title = "角色管理", businessType = OperateType.INSERT)
    @PostMapping
    @ApiOperation("新增角色")
    public R<?> add(@Validated @RequestBody SysRole role) {
        if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleNameUnique(role))) {
            return R.error("新增角色'" + role.getRoleName() + "'失败，角色名称已存在");
        }
        else if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleKeyUnique(role))) {
            return R.error("新增角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setCreator(getUsername());
        role.setCreatorId(getUserId());
        role.setDelFlag("0");
        return toResult(roleService.insertRole(role));

    }

    /**
     * 修改保存角色
     */
    @PreAuthorize("@ss.hasPermi('system:role')")
    @Log(title = "角色管理", businessType = OperateType.UPDATE)
    @PutMapping
    @ApiOperation("修改保存角色")
    public R<?> edit(@Validated @RequestBody SysRole role) {
        String desc = "修改角色";
        roleService.checkRoleAllowed(role);
        if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleNameUnique(role))) {
            return R.error(desc + "'" + role.getRoleName() + "'失败，角色名称已存在");
        }
//        else if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleKeyUnique(role))) {
//            return R.error(desc + "'" + role.getRoleName() + "'失败，角色权限已存在");
//        }
        role.setUpdater(getUsername());
        role.setUpdaterId(getUserId());

        if (roleService.updateRole(role) > 0) {
            // 更新缓存用户权限
            LoginUser loginUser = getLoginUser();
            if (StringUtils.isNotNull(loginUser.getUser()) && !loginUser.getUser().isAdmin()) {
                loginUser.setPermissions(permissionService.getMenuPermission(loginUser.getUser()));
                loginUser.setUser(userService.selectUserByUserName(loginUser.getUser().getUserName()));
                tokenService.setLoginUser(loginUser);
            }
            return R.success();
        }
        return R.error(desc + "'" + role.getRoleName() + "'失败，请联系管理员");
    }

    /**
     * 修改保存数据权限
     */
    @PreAuthorize("@ss.hasPermi('system:role')")
    @Log(title = "角色管理", businessType = OperateType.UPDATE)
    @PutMapping("/dataScope")
    @ApiOperation("修改保存数据权限")
    @Deprecated
    public R<?> dataScope(@RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        return toResult(roleService.authDataScope(role));
    }

    /**
     * 状态修改
     */
    //@PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = OperateType.UPDATE)
    @PutMapping("/changeStatus")
    @ApiOperation("状态修改")
    public R<?> changeStatus(@RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        role.setUpdater(getUsername());
        role.setUpdaterId(getUserId());
        return toResult(roleService.updateRoleStatus(role));
    }

    /**
     * 删除角色
     */
    @PreAuthorize("@ss.hasPermi('system:role')")
    @Log(title = "角色管理", businessType = OperateType.DELETE)
    @DeleteMapping("/{roleIds}")
    @ApiOperation("删除角色")
    public R<?> remove(@PathVariable Long[] roleIds) {
        return toResult(roleService.deleteRoleByIds(roleIds));
    }

    /**
     * 获取角色选择框列表
     */
    //@PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping("/optionselect")
    @ApiOperation("获取角色选择框列表")
    public R<List<SysRole>> optionselect() {
        // 2. 获取当前用户的角色权限
        Long userId = getLoginUser().getUserId();
        Set<String> rolesOfCurrentUser = roleService.selectRolePermissionByUserId(userId);

        // 3. 查询所有角色
        List<SysRole> allRoles = roleService.selectRoleAll();

        // 4. 根据权限过滤角色
        List<SysRole> filteredRoles;
        if (rolesOfCurrentUser.contains("admin")) {
            // 管理员可以看到所有角色
            filteredRoles = allRoles;
        } else {
            // 非管理员只能查看非管理员角色
            filteredRoles = allRoles.stream()
                    .filter(r -> !"admin".equals(r.getRoleKey())) // 假设角色有roleKey字段标识是否为admin
                    .collect(Collectors.toList());
        }
        return R.success(filteredRoles);
    }

    /**
     * 查询已分配用户角色列表
     */
    //@PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/authUser/allocatedList")
    @ApiOperation("查询已分配用户角色列表")
    public R<PageResult<SysUser>> allocatedList(SysUser user) {
        startPage();
        List<SysUser> list = userService.selectAllocatedList(user);
        return toPage(list);
    }

    /**
     * 查询未分配用户角色列表
     */
    //@PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/authUser/unallocatedList")
    @ApiOperation("查询未分配用户角色列表")
    public R<PageResult<SysUser>> unallocatedList(SysUser user) {
        startPage();
        List<SysUser> list = userService.selectUnallocatedList(user);
        return toPage(list);
    }

    /**
     * 取消授权用户
     */
    //@PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = OperateType.GRANT)
    @PutMapping("/authUser/cancel")
    @ApiOperation("取消授权用户")
    public R<?> cancelAuthUser(@RequestBody SysUserRole userRole) {
        return toResult(roleService.deleteAuthUser(userRole));
    }

    /**
     * 批量取消授权用户
     */
    //@PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = OperateType.GRANT)
    @PutMapping("/authUser/cancelAll")
    @ApiOperation("批量取消授权用户")
    public R<?> cancelAuthUserAll(Long roleId, Long[] userIds) {
        return toResult(roleService.deleteAuthUsers(roleId, userIds));
    }

    /**
     * 批量选择用户授权
     */
    //@PreAuthorize("@ss.hasPermi('system:role:edit')")
    @Log(title = "角色管理", businessType = OperateType.GRANT)
    @PutMapping("/authUser/selectAll")
    @ApiOperation("批量选择用户授权")
    public R<?> selectAuthUserAll(Long roleId, Long[] userIds) {
        return toResult(roleService.insertAuthUsers(roleId, userIds));
    }
}
