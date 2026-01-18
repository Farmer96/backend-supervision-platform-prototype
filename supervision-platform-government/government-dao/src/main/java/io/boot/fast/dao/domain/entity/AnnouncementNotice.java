package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.CompanyReadDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@ApiModel(description = "公告通知")
@Table(name = "announcement_notice")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class AnnouncementNotice extends BaseEntity {
    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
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
    @ApiModelProperty("状态 ：0 未发布  1 已发布")
    private Integer status;
    @ApiModelProperty("阅读状态")
    private String readStatus;
    @ApiModelProperty("附件地址")
    @Column(columnDefinition = "varchar(3000)")
    private String fileAddress;
    @ApiModelProperty("车企列表")
    private String companyIds;
    @ApiModelProperty("服务商企业列表")
    private String supportUnitIds;

    /**
     * 车企阅读情况
     */
    @ApiModelProperty("车企阅读情况")
    @TableField(exist = false)
    @Transient
    private List<CompanyReadDto> companyReadList;

    /**
     * 服务商阅读情况
     */
    @ApiModelProperty("服务商阅读情况")
    @TableField(exist = false)
    @Transient
    private List<CompanyReadDto> supportReadList;
    /**
     * 发布公告/通知
     */
    public void publish() {
        this.status = 1;
        this.publishTime = LocalDateTime.now();
    }

    @Override
    public String cacheFormat() {
        return "";
    }

    public void createBaseInfo(){
        this.setCreateTime(LocalDateTime.now());
    }

    public void updateBaseInfo() {

        this.setUpdateTime(LocalDateTime.now());

    }
}