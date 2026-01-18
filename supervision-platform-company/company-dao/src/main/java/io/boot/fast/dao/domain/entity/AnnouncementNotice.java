package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@ApiModel(description = "公告通知")
@Table(name = "announcement_notice")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class AnnouncementNotice extends BaseEntity {
    /**
     * 公告ID
     */
    @ApiModelProperty("公告ID")
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    @ApiModelProperty("公告标题")
    private String title;
    @ApiModelProperty("公告内容")
    @Column(columnDefinition = "text")
    private String content;
    @ApiModelProperty("发布时间")
    private LocalDateTime publishTime;
    @ApiModelProperty("公告 1/通知 2")
    private Integer type;
    @ApiModelProperty("业务类型")
    private String businessType;
    @ApiModelProperty("阅读状态 0未读 1：已读")
    private Integer readStatus;
    @ApiModelProperty("附件地址")
    @Column(columnDefinition = "varchar(3000)")
    private String fileAddress;
    @ApiModelProperty("企业id")
    private String companyId;


    @Override
    public String cacheFormat() {
        return "";
    }

    public void createBaseInfo() {
        this.setCreateTime(LocalDateTime.now());
    }

    public void updateBaseInfo() {
        this.setUpdateTime(LocalDateTime.now());
    }
}