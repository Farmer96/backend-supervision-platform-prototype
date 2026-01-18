package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@ApiModel(description = "公告读取信息")
@Table(name = "announcement_reader")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class AnnouncementReader extends BaseEntity {
    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;
    @ApiModelProperty("公告ID")
    private Long announcementId;
    @ApiModelProperty("读者ID")
    private String readerId;        //
    @ApiModelProperty("读者名称")
    private String readerName;      //
    @ApiModelProperty("阅读状态0未读 1已读")
    private Integer readStatus;  // 阅读状态
    @ApiModelProperty("企业1 合规2")
    private Integer companyType;

    @Override
    public String cacheFormat() {
        return "";
    }

    public void createBaseInfo(String companyId) {
        this.setReaderId(companyId);
        this.setReadStatus(0);
        this.setCreateTime(LocalDateTime.now());
    }
}
