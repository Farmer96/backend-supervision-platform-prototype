package io.boot.fast.dao.domain.entity;
import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;



@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "car_info_log")
public class CarInfoLog extends BaseEntity{
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 车架号
     */
    @Excel(name = "车架号")
    @NotBlank(message = "车架号不能为空")
    @ApiModelProperty("车架号")
    private String carVin;
    
    /**
     * 车辆SDK版本号
     */
    @Excel(name = "车辆SDK版本号")
    @ApiModelProperty("车辆SDK版本号")
    private String sdkver;

    /**
     * 初始化时间
     */
    @Excel(name = "初始化时间")
    @ApiModelProperty("初始化时间")
    private String initTime;

    /**
     * 日志类型
     */
    @Excel(name = "日志类型")
    @ApiModelProperty("日志类型")
    private Integer type;

    /**
     * 日志类型内容
     */
    @Excel(name = "日志类型内容")
    @ApiModelProperty("日志类型内容")
    private String typetext;

    /**
     * 采集状态
     */
    @Excel(name = "采集状态")
    @ApiModelProperty("采集状态")
    private Integer status;

    /**
     * 错误码
     */
    @Excel(name = "错误码")
    @ApiModelProperty("错误码")
    private String errorcode;

    /**
     * 错误内容
     */
    @Excel(name = "错误内容")
    @ApiModelProperty("错误内容")
    private String errortext;

    /**
     * 围栏配置Url
     */
    @Excel(name = "围栏配置Url")
    @ApiModelProperty("围栏配置Url")
    private String fenceurl;

    @Override
    public String cacheFormat() {
        return null;
    }
}
