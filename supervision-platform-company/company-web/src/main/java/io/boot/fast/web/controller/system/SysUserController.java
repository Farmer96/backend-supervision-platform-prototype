package io.boot.fast.web.controller.system;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Maps;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.constant.UserConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.DataStatus;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.PhoneUtil;
import io.boot.fast.common.utils.PwdUtil;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.poi.ExcelUtil;
import io.boot.fast.dao.domain.dto.SysUserDto;
import io.boot.fast.dao.domain.entity.SysConfig;
import io.boot.fast.dao.domain.entity.SysRole;
import io.boot.fast.dao.domain.entity.SysUser;
import io.boot.fast.dao.mapper.SysConfigMapper;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.ISysConfigService;
import io.boot.fast.services.service.ISysPostService;
import io.boot.fast.services.service.ISysRoleService;
import io.boot.fast.services.service.ISysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static io.boot.fast.common.constant.Constants.DEFAULT_PASSWORD;

/**
 * 用户信息
 *
 * @author admin
 */
@RestController
@RequestMapping("/system/user")
@Api(tags = "系统用户管理")
public class SysUserController extends BaseController {

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysPostService postService;

    @Autowired
    private ISysConfigService configService;

    @Resource
    private SysConfigMapper sysConfigMapper;

    /**
     * 获取用户列表
     */
    @PreAuthorize("@ss.hasPermi('system:user')")
    @GetMapping("/list")
    @ApiOperation("获取用户列表")
    public R<PageResult<SysUser>> list(SysUserDto user) {
        user.setIsAdmin(0);

        if (getUserId() == 1) { //  是否是admin
            user.setIsAdmin(1);
        }
        List<Long> roles = roleService.selectRoleListByUserId(getUserId());
        // 是否是超管
        user.setIsSuper(0);
        if (roles.get(0) == 1) {
            user.setIsSuper(1);
        }
        startPage();
        List<SysUser> list = userService.selectUserList(user);
        return toPage(list);
    }

    /**
     * 导出用户列表
     */
    @Log(title = "用户管理", businessType = OperateType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:user')")
    @GetMapping("/export")
    @ApiOperation("导出用户列表")
    public R<String> export(SysUserDto user) {
        List<SysUser> list = userService.selectUserList(user);
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        return util.exportExcel(list, "用户数据");
    }

    /**
     * 导入用户
     */
    @Log(title = "用户管理", businessType = OperateType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:user')")
    @PostMapping("/importData")
    @ApiOperation("导入用户")
    public R<String> importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        List<SysUser> userList = util.importExcel(file);
        String operName = getUsername();
        String message = userService.importUser(userList, updateSupport, operName);
        return R.success(message);
    }

    @GetMapping("/importTemplate")
    @ApiOperation("模板下载")
    public R<String> importTemplate(HttpServletResponse response, HttpServletRequest request) {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        return util.importTemplateExcel("用户数据");
    }

    /**
     * 根据用户编号获取详细信息
     */
    //@PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping(value = {"/", "/{userId}"})
    @ApiOperation("根据用户编号获取详细信息")
    public R<?> getInfo(@PathVariable(value = "userId", required = false) Long userId) {
        userService.checkUserDataScope(userId);
        Map<String, Object> ajax = Maps.newHashMap();
        List<SysRole> roles = roleService.selectRoleAll();
        ajax.put("roles", SysUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        ajax.put("posts", postService.selectPostAll());
        if (StringUtils.isNotNull(userId)) {
            ajax.put("user", userService.selectUserById(userId));
            ajax.put("postIds", postService.selectPostListByUserId(userId));
            ajax.put("roleIds", roleService.selectRoleListByUserId(userId));
        }
        return R.success(ajax);
    }

    /**
     * 新增用户
     */
    @PreAuthorize("@ss.hasPermi('system:user')")
    @Log(title = "用户管理", businessType = OperateType.INSERT)
    @PostMapping
    @ApiOperation("新增用户")
    public R<?> add(@Validated @RequestBody SysUser user) {
        String desc = "新增用户";
        if (UserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(user.getUserName()))) {
            return R.error(desc + "'" + user.getUserName() + "'失败，登录账号已存在");
        }
        else if (StringUtils.isNotEmpty(user.getPhonenumber())) {
            if (!PhoneUtil.isMobilePhone(user.getPhonenumber())) {
                return R.error(desc + "'" + user.getUserName() + "'失败，手机号码格式错误");
            }else if(PhoneUtil.isMobilePhone(user.getPhonenumber()) &&
                    UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
                return R.error(desc + "'" + user.getUserName() + "'失败，手机号码已存在");
            }
        }
//        else if (StringUtils.isNotEmpty(user.getPhonenumber())
//                && UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
//            return R.error(desc + "'" + user.getUserName() + "'失败，手机号码已存在");
//        } else if (StringUtils.isNotEmpty(user.getEmail())
//                && UserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user))) {
//            return R.error(desc + "'" + user.getUserName() + "'失败，邮箱账号已存在");
//        }
        user.setCreator(getUsername());
        user.setCreatorId(getUserId());
        String password = user.getPassword();

        if (StringUtils.isEmpty(password)) {
            password = configService.selectConfigByKey("sys.user.initPassword");
        }
        // 判断密码是否弱密码
        if (PwdUtil.isWeakPwd(password)) {
            return R.error("密码必须包含大小写字母数字特殊符号！");
        }
        user.setPassword(SecurityUtils.encryptPassword(password));
        user.setDelFlag(DataStatus.OK.getCode());
        user.setStatus("0");
        //user.setRoleIds(new Long[]{user.getRoleId()});
        return toResult(userService.insertUser(user));
    }


    /**
     * 修改用户
     */
    @PreAuthorize("@ss.hasPermi('system:user')")
    @Log(title = "用户管理", businessType = OperateType.UPDATE)
    @PutMapping
    @ApiOperation("修改用户")
    public R<?> edit(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        if (StringUtils.isNotEmpty(user.getNewPhonenumber())) {
            user.setPhonenumber(user.getNewPhonenumber());
            if (!PhoneUtil.isMobilePhone(user.getNewPhonenumber())) {
                return R.error("修改用户" + user.getUserName() + "'失败，手机号码格式错误");
            }else if(PhoneUtil.isMobilePhone(user.getNewPhonenumber()) &&
                    UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
                return R.error("修改用户" + user.getUserName() + "'失败，手机号码已存在");
            }
        }
//        if (StringUtils.isNotEmpty(user.getPhonenumber())
//                && UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
//            return R.error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
//        } else if (StringUtils.isNotEmpty(user.getEmail())
//                && UserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user))) {
//            return R.error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
//        }
        SysUser dbUser = userService.selectUserById(user.getId());
        if (Objects.isNull(dbUser)) {
            return R.error("修改用户失败，用户不存在");
        }
//        if (StringUtils.isNotBlank(user.getPassword()) && !user.getPassword().equals(dbUser.getPassword())) {
//            user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
//        }
        user.setUpdater(getUsername());
        user.setUpdaterId(getUserId());
        return toResult(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @PreAuthorize("@ss.hasPermi('system:user')")
    @Log(title = "用户管理", businessType = OperateType.DELETE)
    @DeleteMapping("/{userIds}")
    @ApiOperation("删除用户")
    public R<?> remove(@PathVariable Long[] userIds) {
        if (ArrayUtils.contains(userIds, getUserId())) {
            return R.error("当前用户不能删除");
        }
        return toResult(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
    @PreAuthorize("@ss.hasPermi('system:user')")
    @Log(title = "用户管理", businessType = OperateType.UPDATE)
    @PutMapping("/resetPwd")
    @ApiOperation("重置密码")
    public R<?> resetPwd(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        String password = user.getPassword();
        if (PwdUtil.isWeakPwd(password)) {
            return R.error("弱密码，请输入8位以上数字、大写字母、小写字母和特俗字符的组合");
        }
        user.setPassword(SecurityUtils.encryptPassword(password));
        user.setUpdater(getUsername());
        user.setUpdaterId(getUserId());
        return toResult(userService.resetPwd(user));
    }


    @Log(title = "用户管理", businessType = OperateType.UPDATE)
    @PutMapping("/resetPassword")
    @ApiOperation("重置为默认密码")
    public R<?> resetPassword(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        SysConfig initPasswordConfig = sysConfigMapper.selectOne(Wrappers.lambdaQuery(SysConfig.class).eq(SysConfig::getConfigKey, "sys.user.initPassword"));
        if (Objects.equals(initPasswordConfig.getConfigType(), "Y")) {
            user.setPassword(SecurityUtils.encryptPassword(initPasswordConfig.getConfigValue()));
        } else {
            user.setPassword(SecurityUtils.encryptPassword(DEFAULT_PASSWORD));
        }
        user.setUpdater(getUsername());
        user.setUpdaterId(getUserId());
        return toResult(userService.resetPwd(user));
    }


    //@PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @Log(title = "用户管理", businessType = OperateType.OTHER)
    @PostMapping("/verificationpsd")
    @ApiOperation("校验原密码")
    private R<?> verificationpsd(@RequestBody Map<String, String> map) {
        LoginUser loginUser = getLoginUser();
        String pwd = loginUser.getPassword();
        if (!SecurityUtils.matchesPassword(map.get("passWord"), pwd)) {
            return R.error("校验失败，原密码错误");
        }
        return R.success();
    }

    /**
     * 状态修改
     */
    //@PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = OperateType.UPDATE)
    @PutMapping("/changeStatus")
    @ApiOperation("状态修改")
    public R<?> changeStatus(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        user.setUpdater(getUsername());
        user.setUpdaterId(getUserId());
        return toResult(userService.updateUserStatus(user));
    }

    /**
     * 根据用户编号获取授权角色
     */
    //@PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping("/authRole/{userId}")
    @ApiOperation("根据用户编号获取授权角色")
    public R<?> authRole(@PathVariable("userId") Long userId) {
        Map<String, Object> ajax = Maps.newHashMap();
        SysUser user = userService.selectUserById(userId);
        List<SysRole> roles = roleService.selectRolesByUserId(userId);
        ajax.put("user", user);
        ajax.put("roles", SysUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return R.success(ajax);
    }

    /**
     * 用户授权角色
     */
    //@PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = OperateType.GRANT)
    @PutMapping("/authRole")
    @ApiOperation("用户授权角色")
    public R<?> insertAuthRole(Long userId, Long[] roleIds) {
        userService.insertUserAuth(userId, roleIds);
        return R.success();
    }
}
