package io.boot.fast.web.controller.system;

import io.boot.fast.common.annotation.NoAuthRequited;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.SysMenu;
import io.boot.fast.dao.domain.entity.SysUser;
import io.boot.fast.framework.web.service.SysLoginService;
import io.boot.fast.framework.web.service.SysPermissionService;
import io.boot.fast.services.domain.model.ForgetPasswordSmsBody;
import io.boot.fast.services.domain.model.ForgetPasswordSubmitBody;
import io.boot.fast.services.domain.model.ForgetPasswordValidBody;
import io.boot.fast.services.domain.model.LoginBody;
import io.boot.fast.services.domain.vo.RouterVo;
import io.boot.fast.services.domain.vo.UserInfoVo;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.ISysMenuService;
import io.boot.fast.services.service.impl.ForgetPasswordService;
import io.boot.fast.web.config.MailProperties;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * 登录验证
 *
 * @author admin
 */
@RestController
@Api(tags = "登录验证")
public class SysLoginController {
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private ForgetPasswordService forgetPasswordService;

    @Resource
    private MailProperties mailProperties;

    /**
     * 登录方法
     *
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    @ApiOperation("登录")
    @NoAuthRequited(anonymous = true)
    public R<String> login(@RequestBody LoginBody loginBody) {
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                loginBody.getUuid());
        return R.success(token);
    }

    @GetMapping("/loginOut")
    @ApiOperation("退出登录")
    public R<?> loginOut() {
        String token = SecurityUtils.getLoginUser().getToken();
        loginService.loginOut(token);

        return R.success();
    }

    @PostMapping("/forget-password/send")
    @ApiOperation("忘记密码-发送验证码")
    @NoAuthRequited
    public R<?> forgetPasswordSend(@RequestBody ForgetPasswordSmsBody smsBody) {
        forgetPasswordService.sendMail(smsBody, mailProperties.toMailAccount());
        return R.success();
    }

    @PostMapping("/forget-password/valid")
    @ApiOperation("忘记密码-验证验证码")
    @NoAuthRequited
    public R<?> forgetPasswordValid(@RequestBody ForgetPasswordValidBody validBody) {
        forgetPasswordService.validMailCode(validBody);
        return R.success();
    }

    @PostMapping("/forget-password/submit")
    @ApiOperation("忘记密码-重置密码")
    @NoAuthRequited
    public R<?> forgetPasswordSubmit(@RequestBody ForgetPasswordSubmitBody submitBody) {
        forgetPasswordService.resetPassword(submitBody);
        return R.success();
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/getInfo")
    @ApiOperation("根据token获取登录用户信息")
    public R<UserInfoVo> getInfo() {
        SysUser user = SecurityUtils.getLoginUser().getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        UserInfoVo vo = new UserInfoVo();
        vo.setSysUser(user);
        vo.setRoles(roles);
        vo.setPermissions(permissions);
        return R.success(vo);
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @GetMapping("/getRouters")
    @ApiOperation("获取路由信息")
    public R<List<RouterVo>> getRouters() {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return R.success(menuService.buildMenus(menus));
    }
}
