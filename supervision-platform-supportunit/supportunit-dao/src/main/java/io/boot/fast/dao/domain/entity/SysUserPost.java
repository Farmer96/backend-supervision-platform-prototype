package io.boot.fast.dao.domain.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 用户和岗位关联 sys_user_post
 *
 * @author admin
 */
@Data
@Entity
@Table(name = "sys_user_post")
//@org.hibernate.annotations.Table(appliesTo = "sys_user_post", comment = "用户和岗位关联")
public class SysUserPost implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 用户ID
     */
    @Id
    //@Column(columnDefinition = "bigint(20) COMMENT '用户ID'")
    private Long userId;

    /**
     * 岗位ID
     */
    @Id
    //@Column(columnDefinition = "bigint(20) COMMENT '岗位ID'")
    private Long postId;
}
