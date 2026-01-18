package io.boot.fast.api.company.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.time.LocalDateTime;

@Data
public class AnnouncementNoticeReq {

    private Long id;

    private String title;

    private String content;

    private LocalDateTime publishTime;

    private Integer type;
    @ApiModelProperty("业务类型")
    private String businessType;

    private String fileAddress;

    private String companyId;
}
