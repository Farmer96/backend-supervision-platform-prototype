package io.boot.fast.dao.domain.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 添加围栏类型数据
 */
@Data
public class AddElectronicFenceDto {

    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;

    /**
     * 围栏编号
     */
    @ApiModelProperty("围栏编号")
    @NotBlank(message = "围栏编码不能为空")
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
    private LocalDateTime fenceStartTime;

    /**
     * 生效时间
     */
    @ApiModelProperty("生效开始结束时间")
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
     * 围栏预先检查结果类型 add hb 20250514
     */
    @ApiModelProperty("围栏预检查结果,字典:fence_chk_type")
    private String fenceChkType;

    /**
     * 有效期
     */
    @ApiModelProperty("有效期")
    private Integer fenceValidity;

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

    @ApiModelProperty("坐标数据")
    private String fenceData;
    /**
     * 围栏文件信息
     */
    @ApiModelProperty("围栏文件信息")
    private List<AddElectronicFenceFileDto> fenceFileList;
}
