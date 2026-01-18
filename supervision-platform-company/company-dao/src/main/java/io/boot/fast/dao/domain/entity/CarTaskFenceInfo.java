package io.boot.fast.dao.domain.entity;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "car_task_fenceInfo")
public class CarTaskFenceInfo extends BaseEntity{

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("企业ID")
    private Long companyId;
  
    @ApiModelProperty("企业code")
    private String companyCode;

    @ApiModelProperty("企业Name")
    private String companyName;

    @ApiModelProperty("类型")
    private String type;

    /**
     * 车架号
     */
    @Excel(name = "车架号", type = Excel.Type.IMPORT)
    @ApiModelProperty("车架号")
    private String carVin;
    /**
     * 车辆类型
     */
    @Excel(name = "车辆类型", type = Excel.Type.IMPORT)
    @ApiModelProperty("车辆类型,字典car_type")
    private String carType;

    @Excel(name = "围栏文件", type = Excel.Type.IMPORT)
    @ApiModelProperty("围栏文件")
    private String fileurl;

    @Override
    public String cacheFormat() {
        return null;
    }
}
