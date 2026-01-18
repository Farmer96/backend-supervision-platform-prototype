package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class AppealEventParam {
    private Long id;
    private String appealDesc;
    private String attach;
    private String source;
    private List<Long> ids;
}
