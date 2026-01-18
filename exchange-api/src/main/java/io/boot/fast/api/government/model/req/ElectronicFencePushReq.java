package io.boot.fast.api.government.model.req;

import io.boot.fast.common.enums.ElectronicFenceStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 电子围栏推送接口参数
 */
@Data
public class ElectronicFencePushReq {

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
    @ApiModelProperty("围栏预检查结果")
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
     * 生效企业code集合  多个企业逗号分隔
     */
    @ApiModelProperty(value = "生效企业code集合，多个企业逗号分隔")
    private String companyCodes;

    /**
     * 状态，围栏状态:wl_status{@link ElectronicFenceStatusEnum}
     */
    @ApiModelProperty("状态，围栏状态:wl_status")
    private Integer status;
    /**
     * 可用状态,0:关闭,1:开启
     */
    @ApiModelProperty("可用状态,0:关闭,1:开启")
    private Integer usableFlag;

    /**
     * 围栏文件信息
     */
    @ApiModelProperty("围栏文件信息")
    private List<ElectronicFenceFilePushReq> fenceFileList;
}
