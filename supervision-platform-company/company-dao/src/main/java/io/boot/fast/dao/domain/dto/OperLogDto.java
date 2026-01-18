package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("操作日志提交参数")
public class OperLogDto {
    @ApiModelProperty("操作账号")
    String userName;

    @ApiModelProperty("操作模块")
    String title;

    @ApiModelProperty("0=其它,1=新增,2=修改,3=删除,4=授权,5=导出,6=导入,7=强退,8=生成代码,9=清空数据")
    private Integer businessType;

    @ApiModelProperty("业务类型数组")
    private Integer[] businessTypes;

    @ApiModelProperty("操作人员")
    private String operName;

    @ApiModelProperty("开始时间")
    private String beginTime;

    @ApiModelProperty("结束时间")
    private String endTime;
}
