package io.boot.fast.dao.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeatMapDto {
    private String province;
    private String city;
    private String county;
    private Integer countNumber;
    private Integer fenceCount;
}
