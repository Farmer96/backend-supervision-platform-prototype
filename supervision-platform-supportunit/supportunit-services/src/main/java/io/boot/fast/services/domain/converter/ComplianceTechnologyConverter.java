package io.boot.fast.services.domain.converter;

import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.boot.fast.services.domain.req.ComplianceTechnologyReq;
import io.boot.fast.services.domain.res.ComplianceTechnologyRes;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ComplianceTechnologyConverter {

    ComplianceTechnologyConverter INSTANCE = Mappers.getMapper(ComplianceTechnologyConverter.class);

    // Req -> Entity
    @Mapping(target = "id", ignore = true)
    ComplianceTechnology reqToEntity(ComplianceTechnologyReq req);

    // Entity -> Res
    @Mapping(target = "currentNode", ignore = true) // 如果需要特殊处理可以单独映射
    ComplianceTechnologyRes entityToRes(ComplianceTechnology entity);

    // Req -> Entity (用于更新)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntityFromReq(ComplianceTechnologyReq req, @MappingTarget ComplianceTechnology entity);

    // Res -> Entity (用于更新)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "currentNode", ignore = true)
    void updateEntityFromRes(ComplianceTechnologyRes res, @MappingTarget ComplianceTechnology entity);

    // 批量转换：List<Entity> -> List<Res>
    List<ComplianceTechnologyRes> entitiesToResList(List<ComplianceTechnology> entities);

    // 批量转换：List<Req> -> List<Entity>
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "currentNode", ignore = true)
    @Mapping(target = "processId", ignore = true)
    @Mapping(target = "processStatus", ignore = true)
    @Mapping(target = "prostartTime", ignore = true)
    @Mapping(target = "companyId", ignore = true)
    List<ComplianceTechnology> reqsToEntities(List<ComplianceTechnologyReq> reqs);
}
