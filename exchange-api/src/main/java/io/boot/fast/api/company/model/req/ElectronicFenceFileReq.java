package io.boot.fast.api.company.model.req;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ElectronicFenceFileReq {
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
     * 文件类型,围栏文件类型:wl_file_type
     */
    @ApiModelProperty("文件类型,围栏文件类型:wl_file_type")
    private Integer fenceFileType;

    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String fenceFileAddr;

    /**
     * 文件MD5
     */
    @ApiModelProperty("文件MD5")
    private String fenceFileMd5;

    /**
     * 提交时间
     */
    @ApiModelProperty("提交时间")
    private LocalDateTime fenceCreateTime;

    /**
     * 围栏面积M2米
     */
    @ApiModelProperty("围栏面积")
    private double fenceArea;

    /**
     * 围栏长度米
     */
    @ApiModelProperty("围栏长度")
    private double fenceLength;

    /**
     * 是否需要审批
     */
    @ApiModelProperty("是否需要审批true:不用审批")
    private Integer bApprove;

    /**
     * 围栏区域点
     */
    @ApiModelProperty("围栏区域点")
    private String fenceAreaPoint;

}
