package io.boot.fast.services.domain.converter;

import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaskErrorBaseConverter {

    TaskErrorBaseConverter INSTANCE = Mappers.getMapper(TaskErrorBaseConverter.class);

    // Entity -> Res：完全自动映射，包括企业信息
    TaskErrorBaseRes entityToRes(TaskErrorBase entity);
    TaskErrorBase resToEntity(TaskErrorBaseRes taskErrorBaseRes);

    // 批量转换
    List<TaskErrorBaseRes> entitiesToResList(List<TaskErrorBase> entities);

    // Res -> Entity（更新）：忽略null值
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRes(TaskErrorBaseRes res, @MappingTarget TaskErrorBase entity);

    // 如果需要 Entity -> 简单 DTO（只部分字段），可以单独加方法
    // @Mapping(target = "taskErrorText", ignore = true)
    // TaskErrorBaseRes simpleRes(TaskErrorBase entity);
}