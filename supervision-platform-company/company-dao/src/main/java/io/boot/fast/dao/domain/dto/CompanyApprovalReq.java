package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class CompanyApprovalReq {
    private List<Long> ids;
    private Long id;
    private Integer companyReviewStatus;
    private String companyResult;
}
