package io.boot.fast.web.controller.system;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.constant.UserConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.tree.TreeSelect;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.dao.domain.dto.SysMenuDto;
import io.boot.fast.dao.domain.entity.SysMenu;
import io.boot.fast.services.service.ISysMenuService;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 菜单信息
 *
 * @author admin
 */
@RestController
@RequestMapping("/system/menu")
@Api(tags = "菜单管理")
public class SysMenuController extends BaseController {
    @Autowired
    private ISysMenuService menuService;

    /**
     * 获取菜单列表
     */
    //@PreAuthorize("@ss.hasPermi('system:menu:list')")
    @GetMapping("/list")
    @ApiOperation("获取菜单列表")
    public R<List<SysMenu>> list(SysMenuDto menu) {
        List<SysMenu> menus = menuService.selectMenuList(menu, getUserId());
        return R.success(menus);
    }

    /**
     * 根据菜单编号获取详细信息
     */
    //@PreAuthorize("@ss.hasPermi('system:menu:query')")
    @GetMapping(value = "/{menuId}")
    @ApiOperation("根据菜单编号获取详细信息")
    public R<SysMenu> getInfo(@PathVariable Long menuId) {
        return R.success(menuService.selectMenuById(menuId));
    }

    /**
     * 获取菜单下拉树列表
     */
    @GetMapping("/treeselect")
    @ApiOperation("获取菜单下拉树列表")
    @PreAuthorize("@ss.hasPermi('system:menu')")
    public R<List<TreeSelect>> treeselect(SysMenuDto menu) {
        List<SysMenu> menus = menuService.selectMenuList(menu, getUserId());
        return R.success(menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 加载对应角色菜单列表树
     */
    @GetMapping(value = "/roleMenuTreeselect/{roleId}")
    @ApiOperation("加载对应角色菜单列表树")
    public R<?> roleMenuTreeselect(@PathVariable("roleId") Long roleId) {
        List<SysMenu> menus = menuService.selectMenuList(getUserId());
        Map<String, Object> ajax = Maps.newHashMap();
        ajax.put("checkedKeys", menuService.selectMenuListByRoleId(roleId));
        ajax.put("menus", menuService.buildMenuTreeSelect(menus));
        return R.success(ajax);
    }

    /**
     * 新增菜单
     */
    //@PreAuthorize("@ss.hasPermi('system:menu:add')")
    @Log(title = "菜单管理", businessType = OperateType.INSERT)
    @PostMapping
    @ApiOperation("新增菜单")
    public R<?> add(@Validated @RequestBody SysMenu menu) {
        String desc = "新增菜单";
        if (UserConstants.NOT_UNIQUE.equals(menuService.checkMenuNameUnique(menu))) {
            return R.error(desc + "'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
//        else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath())) {
//            return R.error(desc + "'" + menu.getMenuName() + "'失败，地址必须以http(s)://开头");
//        }
        menu.setCreator(getUsername());
        menu.setCreatorId(getUserId());
        return toResult(menuService.insertMenu(menu));
    }

    /**
     * 修改菜单
     */
    //@PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @Log(title = "菜单管理", businessType = OperateType.UPDATE)
    @PutMapping
    @ApiOperation("修改菜单")
    public R<?> edit(@Validated @RequestBody SysMenu menu) {
        String desc = "修改菜单";
        if (UserConstants.NOT_UNIQUE.equals(menuService.checkMenuNameUnique(menu))) {
            return R.error(desc + "'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
//        else if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StringUtils.ishttp(menu.getPath())) {
//            return R.error(desc + "'" + menu.getMenuName() + "'失败，地址必须以http(s)://开头");
//        }
        else if (menu.getId().equals(menu.getParentId())) {
            return R.error(desc + "'" + menu.getMenuName() + "'失败，上级菜单不能选择自己");
        }
        menu.setUpdater(getUsername());
        menu.setUpdaterId(getUserId());
        return toResult(menuService.updateMenu(menu));
    }

    /**
     * 删除菜单
     */
    @PreAuthorize("@ss.hasPermi('system:menu')")
    @Log(title = "菜单管理", businessType = OperateType.DELETE)
    @DeleteMapping("/{menuId}")
    @ApiOperation("删除菜单")
    public R<?> remove(@PathVariable("menuId") Long menuId) {
        if (menuService.hasChildByMenuId(menuId)) {
            return R.error("存在子菜单,不允许删除");
        }
        if (menuService.checkMenuExistRole(menuId)) {
            return R.error("菜单已分配,不允许删除");
        }
        return toResult(menuService.deleteMenuById(menuId));
    }
}