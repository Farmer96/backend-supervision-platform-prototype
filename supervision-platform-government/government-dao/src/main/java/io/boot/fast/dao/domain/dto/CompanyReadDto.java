package io.boot.fast.dao.domain.dto;

import lombok.Data;

@Data
public class CompanyReadDto {
    private String companyId;
    private String companyName;
    private Integer readStatus;
    private Integer companyType;
}
