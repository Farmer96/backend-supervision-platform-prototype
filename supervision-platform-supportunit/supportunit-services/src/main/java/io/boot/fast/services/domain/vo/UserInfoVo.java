package io.boot.fast.services.domain.vo;

import io.boot.fast.dao.domain.entity.SysUser;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * 用户信息集合
 *
 * @author qq on 2022/5/12
 */
@Data
public class UserInfoVo implements Serializable {
    /**
     * 用户信息
     */
    private SysUser sysUser;

    /**
     * 权限列表
     */
    private Set<String> permissions;

    /**
     * 角色列表
     */
    private Set<String> roles;

}
