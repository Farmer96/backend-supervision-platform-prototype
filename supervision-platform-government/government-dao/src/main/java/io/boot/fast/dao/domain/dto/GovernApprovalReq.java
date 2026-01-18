package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class GovernApprovalReq {
    private Long id;
    private List<Long> ids;
    private Integer governReviewStatus;
    private String governReviewResult;
}
