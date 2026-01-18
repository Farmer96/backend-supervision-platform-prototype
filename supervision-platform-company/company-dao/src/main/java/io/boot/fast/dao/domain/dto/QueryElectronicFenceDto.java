package io.boot.fast.dao.domain.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class QueryElectronicFenceDto {
    /**
     * 主键ID
     */
    @ApiModelProperty("围栏ID")
    private Long id;

    /**
     * 围栏编号
     */
    @ApiModelProperty("围栏编号")
    private String fenceCode;
    /**
     * 围栏区域编码
     */
    @ApiModelProperty("围栏区域编码")
    private String fenceCityCode;
    /**
     * 围栏区域列表
     */
    private Set<String> cityCodeSet;
    /**
     * 围栏名称
     */
    @ApiModelProperty("围栏名称")
    private String fenceName;
    /**
     * 围栏类型,字典:wl_type
     */
    @ApiModelProperty("围栏类型,字典:wl_type")
    private Integer fenceType;

    /**
     * 围栏类型1,字典:wl_type1
     */
    @ApiModelProperty("围栏类型1,字典:wl_type_1")
    private String fenceType1;

    @ApiModelProperty("围栏启用1/关闭0")
    private Integer usableFlag;
    /**
     * 围栏类型2,字典:wl_type2
     */
    @ApiModelProperty("围栏类型2,字典:wl_type_2")
    private String fenceType2;
    /**
     * 围栏预先检查结果类型 add hb 20250514
     */
    @ApiModelProperty("围栏预检查结果,字典:fence_chk_type")
    private String fenceChkType;

    /**
     * 状态，围栏状态:wl_status
     */
    @ApiModelProperty("状态，围栏状态:wl_status")
    private Integer status;
    /**
     * 流程状态:字典:process_status
     */
    @ApiModelProperty("流程状态:字典:process_status")
    private String fenceProcessStatus;
    /**
     * 创建时间开始条件,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("创建时间开始条件,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format="yyyy-MM-dd")
    @JsonFormat(pattern="yyyy-MM-dd",timezone="GMT+8")
    private LocalDateTime createTimeStart;

    /**
     * 创建时间结束条件,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("创建时间结束条件,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format="yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private LocalDateTime createTimeEnd;
}
