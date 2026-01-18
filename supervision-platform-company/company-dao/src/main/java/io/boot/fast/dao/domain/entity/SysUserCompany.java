package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 用户 合作商关联表 sys_user_company
 *
 * @author admin
 */
@Data
@Entity
@Table(name = "sys_user_company")
public class SysUserCompany implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId
    private Long userId;

    /**
     * 合作商ID
     */
    @Id
    private Long companyId;
}
