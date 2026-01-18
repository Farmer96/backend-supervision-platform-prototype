package io.boot.fast.dao.domain.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 角色和部门关联 sys_role_dept
 *
 * @author admin
 */
@Data
@Entity
@Table(name = "sys_role_dept")
//@org.hibernate.annotations.Table(appliesTo = "sys_role_dept", comment = "角色和部门关联")
public class SysRoleDept implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 角色ID
     */
    @Id
    //@Column(columnDefinition = "bigint(20) COMMENT '角色ID'")
    private Long roleId;

    /**
     * 部门ID
     */
    @Id
    //@Column(columnDefinition = "bigint(20) COMMENT '部门ID'")
    private Long deptId;
}
