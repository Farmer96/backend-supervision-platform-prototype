package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.enums.ElectronicFenceStatusEnum;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 电子围栏表
 *
 * @TableName electronic_fence
 */
@ApiModel(description = "电子围栏表")
@Table(name = "electronic_fence")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class ElectronicFence extends BaseEntity {
    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    /**
     * 围栏编号
     */
    @ApiModelProperty("围栏编号")
    @NotBlank(message = "围栏编号不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private String fenceCode;

    /**
     * 围栏名称
     */
    @ApiModelProperty("围栏名称")
    private String fenceName;

    /**
     * 围栏区域名称
     */
    @ApiModelProperty("围栏区域名称")
    private String fenceCityName;

    /**
     * 围栏区域编码
     */
    @ApiModelProperty("围栏区域编码")
    private String fenceCityCode;

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private Long fenceUserId;

    /**
     * 生效时间
     */
    @ApiModelProperty("生效开始时间")
    @TableField(updateStrategy = FieldStrategy.IGNORED) // 允许更新null
    private LocalDateTime fenceStartTime;

    /**
     * 生效时间
     */
    @ApiModelProperty("生效开始结束时间")
    @TableField(updateStrategy = FieldStrategy.IGNORED) // 允许更新null
    private LocalDateTime fenceEndTime;

    /**
     * 生效企业code集合  多个企业逗号分隔
     */
    @ApiModelProperty(value = "生效企业code集合，多个企业逗号分隔")
    private String companyCodes;

    /**
     * 围栏类型,字典:wl_type
     */
    @ApiModelProperty("围栏类型,字典:wl_type")
    private Integer fenceType;

    /**
     * 围栏类型1,字典:wl_type
     */
    @ApiModelProperty("围栏类型1,字典:wl_type1")
    private String fenceType1;

    /**
     * 围栏类型2,字典:wl_type
     */
    @ApiModelProperty("围栏类型2,字典:wl_type2")
    private String fenceType2;

    /**
     * 围栏类型3,字典:wl_type
     */
    @ApiModelProperty("围栏类型3,字典:wl_type3")
    private String fenceType3;

    /**
     * 有效期
     */
    @ApiModelProperty("有效期")
    private Integer fenceValidity;

    /**
     * 流程ID
     */
    @ApiModelProperty("流程ID")
    private Long fenceProcessId;

    /**
     * 流程状态:字典:process_status
     */
    @ApiModelProperty("流程状态:字典:process_status")
    private Integer fenceProcessStatus;

    /**
     * 状态，围栏状态:wl_status{@link ElectronicFenceStatusEnum}
     */
    @ApiModelProperty("状态，围栏状态:wl_status")
    @NotNull(message = "状态不能为空", groups = {UpdateGroup.class})
    private Integer status;

    /**
     * 围栏预先检查结果类型 add hb 20250514
     */
    @ApiModelProperty("围栏预检查结果")
    @TableField("fence_chk_type")
    private String fenceChkType;

    /**
     * 围栏面积
     */
    @ApiModelProperty("围栏面积")
    private BigDecimal fenceArea;
    /**
     * 围栏里程
     */
    @ApiModelProperty("围栏里程")
    private BigDecimal mileage;
    /**
     * 来源
     */
    @ApiModelProperty("来源")
    private String source;
    /**
     * 文件列表
     */
    @ApiModelProperty("文件列表")
    @TableField(exist = false)
    @Transient
    private List<ElectronicFenceFile> fenceFileList;
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    /**
     * 企业类型
     */
    @ApiModelProperty("企业类型")
    @TableField(exist = false)
    @Transient
    private String companyType;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    @TableField(exist = false)
    @Transient
    private String companyName;

    /**
     * 当前节点
     */
    @ApiModelProperty("当前审批节点")
    @TableField(exist = false)
    @Transient
    private CurrentNodeVo currentNode;

    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    @TableField(exist = false)
    @Transient
    private String returnReason;
    /**
     * 可用状态,0:关闭,1:开启
     */
    @ApiModelProperty("可用状态,0:关闭,1:开启")
    private Integer usableFlag;

    @Override
    public String cacheFormat() {
        return this.fenceCode;
    }
}