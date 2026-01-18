package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.domain.entity.IdBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "base_area")
public class BaseArea extends IdBaseEntity {
    private static final long serialVersionUID = 1L;

    private String areaCode;
    //0 为根
    private String parentCode;
    //逗号分割的所有code
    private String rootPath;
    private String areaName;
    //行政级别 1 省 2 地市 3 区县
    private Integer level;
    private String province;
    private String city;
    private String county;


    @Override
    public String cacheFormat() {
        return null;
    }

    public String concatAddress() {
        StringBuilder sb = new StringBuilder();
        if (this.province != null) {
            sb.append(this.province);
        }
        if (this.city != null) {
            sb.append(this.city);
        }
        if (this.county != null) {
            sb.append(this.county);
        }
        return sb.toString();
    }
}
