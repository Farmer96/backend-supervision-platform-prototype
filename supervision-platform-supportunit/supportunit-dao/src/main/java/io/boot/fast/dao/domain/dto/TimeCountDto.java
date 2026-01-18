package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * @author qq
 */
@Data
public class TimeCountDto {
    private LocalDate countTime;
    private Integer countNumber;
}
