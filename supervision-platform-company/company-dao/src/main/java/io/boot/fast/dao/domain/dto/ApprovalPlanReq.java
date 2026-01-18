package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class ApprovalPlanReq {
    private List<Integer> ids;
    private Integer id;
    private Integer agree;
    private String reason;
}
