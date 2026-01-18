package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskHgComplanyTechRes {
    @ApiModelProperty("合规企业编码")
    private String complanyCode;

    @ApiModelProperty("合规企业名称")
    private String complanyName;

    @ApiModelProperty("合规企业状态")
    private String status;

    @ApiModelProperty("合规企业ID")
    private Long complanyId;

    @ApiModelProperty("合规业务编码")
    private String busineCode;

    @ApiModelProperty("合规业务名称")
    private String busineName;

    @ApiModelProperty("合规技术编码")
    private String techCode;

    /**
     * 技术版本号
     */
    @ApiModelProperty(value = "技术版本号")
    private String techVersion;

    @ApiModelProperty("合规企业名称")
    private String techName;

    @ApiModelProperty("合规业务状态")
    private String complanyModuleStatus;

    @ApiModelProperty("关联任务子类")
    private String taskSonCode;

    /**
     * 合规支持单位功能附件
     */
    @ApiModelProperty(value = "合规支持单位功能附件")
    private String attach;
}
