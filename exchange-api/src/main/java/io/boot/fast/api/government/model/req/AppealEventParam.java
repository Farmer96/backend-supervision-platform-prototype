package io.boot.fast.api.government.model.req;

import lombok.Data;

import java.util.List;

@Data
public class AppealEventParam {
    private Long id;
    private List<Long> ids;
    private String appealDesc;
    private String attach;
    private String source;
    private String reason;
}
