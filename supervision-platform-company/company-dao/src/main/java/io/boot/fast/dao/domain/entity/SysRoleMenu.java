package io.boot.fast.dao.domain.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 角色和菜单关联 sys_role_menu
 *
 * @author admin
 */
@Data
@Entity
@Table(name = "sys_role_menu")
//@org.hibernate.annotations.Table(appliesTo = "sys_role_menu", comment = "角色和菜单关联")
public class SysRoleMenu implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 角色ID
     */
    @Id
    //@Column(columnDefinition = "bigint(20) COMMENT '角色ID'")
    private Long roleId;

    /**
     * 菜单ID
     */
    @Id
    //@Column(columnDefinition = "bigint(20) COMMENT '菜单ID'")
    private Long menuId;
}
