package io.boot.fast.dao.domain.entity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.persistence.Entity;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 异常关联数据表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "异常关联数据表")
@TableName(value = "task_error_info")
@Entity
public class TaskErrorInfo extends BaseEntity implements Serializable{
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    @ApiModelProperty(value = "权重")
    private Integer weight;

    @ApiModelProperty(value = "异常编号")
    private String taskErrorCode;

    @ApiModelProperty(value = "异常名称")
    private String taskErrorText;

    @ApiModelProperty(value = "任务子类")
    private String taskSonCode;

    @ApiModelProperty(value = "事项")
    private String taskErrorType;

    @ApiModelProperty(value = "事项名称")
    private String taskErrorTypeText;

    @ApiModelProperty(value = "风险等级")
    private String taskErrorlevel;

    @ApiModelProperty(value = "扣分值")
    private double taskErrorCount;

    @ApiModelProperty(value = "对应能力")
    private String abilityText;

    //-----新增的--字段---
    @ApiModelProperty(value = "加分减分配置表Id")
    private Long fractionBaseId;

    @ApiModelProperty(value = "企业类型")
    private String companyType;

    @ApiModelProperty(value = "配置分组")
    private Integer configClass;

    @ApiModelProperty(value = "配置能力类别")
    private Integer configCategory;

    @ApiModelProperty(value = "配置单元")
    private String unit;

    @ApiModelProperty(value = "配置值")
    private Integer value;

    @ApiModelProperty(value = "是否升级风险")
    private String isUpgrade;

    @ApiModelProperty(value = "频次")
    private Integer upgradeCount;

    @ApiModelProperty(value = "扣分单位")
    private String deductUnit;

    @ApiModelProperty(value = "扣分值")
    private Integer deductValue;

    @ApiModelProperty(value = "状态 0正常 1停用")
    private Integer status;

    @ApiModelProperty(value = "详细描述")
    private String readme;

    @ApiModelProperty(value = "规则描述")
    private String description;

    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty(value = "详细描述")
    private String upgradeValue;

    @Override
    public String cacheFormat() {
        return null;
    }
}
