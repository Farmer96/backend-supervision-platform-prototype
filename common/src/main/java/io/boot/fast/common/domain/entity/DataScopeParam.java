package io.boot.fast.common.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Transient;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据权限参数
 *
 * @author qq on 2022/6/27
 */
public class DataScopeParam {

    /**
     * 请求参数
     */
    @Transient
    @JsonIgnore
    private transient Map<String, Object> params;

    public Map<String, Object> getParams() {
        if (params == null) {
            params = new HashMap<>();
        }
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }
}
