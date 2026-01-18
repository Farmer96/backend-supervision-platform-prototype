package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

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
    @ApiModelProperty("生效时间")
    private LocalDateTime fenceStartTime;

    /**
     * 围栏类型,字典:wl_type
     */
    @ApiModelProperty("围栏类型,字典:wl_type")
    @NotNull(message = "围栏类型不能为空")
    private Integer fenceType;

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
    @NotNull(message = "围栏面积不能为空")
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
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    /**
     * 围栏文件信息
     */
    @ApiModelProperty("围栏文件信息")
    private List<AddElectronicFenceFileDto> fenceFileList;
}
