package io.boot.fast.dao.domain.dto;

import javax.validation.constraints.NotNull;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BusinessTechnologyDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 业务编号
     */
    @ApiModelProperty(value = "业务编号")
    private String businessCode;


    /**
     * 业务名称
     */
    @ApiModelProperty(value = "业务名称")
    private String businessName;

    /**
     * 技术编码
     */
    @ApiModelProperty(value = "技术编码")
    private String techCode;

    /**
     * 技术名称
     */
    @ApiModelProperty(value = "技术名称")
    private String techName;

    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
}
