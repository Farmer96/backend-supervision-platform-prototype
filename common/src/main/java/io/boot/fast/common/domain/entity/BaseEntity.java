package io.boot.fast.common.domain.entity;

import com.google.common.collect.Lists;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * @author qq on 2021/11/30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@MappedSuperclass
public abstract class BaseEntity extends IdBaseEntity {

    @CreatedBy
    //@Column(columnDefinition = "bigint(20) COMMENT '创建人Id'")
    private Long creatorId;

    //@Column(columnDefinition = "varchar(20) COMMENT '创建人'")
    private String creator;

    //@Column(columnDefinition = "varchar(20) COMMENT '是否已删除 0未删除 1已删除'")
    private Integer isDel = 0;

    @CreatedDate
    //@Column(columnDefinition = "datetime COMMENT '创建时间'")
    private LocalDateTime createTime;

    @LastModifiedBy
    //@Column(columnDefinition = "bigint(20) COMMENT '修改人Id'")
    private Long updaterId;

    //@Column(columnDefinition = "varchar(20) COMMENT '修改人'")
    private String updater;

    @LastModifiedDate
    //@Column(columnDefinition = "datetime COMMENT '修改时间'")
    private LocalDateTime updateTime;

    public static <T extends BaseEntity> void copyPrototype(T source, T target, String... ignoreProperties) {
        List<String> ignoreList = Lists.newArrayList("id", "creatorId", "creator", "createTime", "updaterId", "updater", "updateTime");
        if (ignoreProperties != null && ignoreProperties.length > 0) {
            ignoreList.addAll(Arrays.asList(ignoreProperties));
        }
        BeanUtils.copyProperties(source, target, ignoreList.toArray(new String[0]));
    }
}
