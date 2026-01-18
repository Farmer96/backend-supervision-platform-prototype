package io.boot.fast.services.domain.converter;

import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrReviewRes;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaskErrReviewConverter {

    TaskErrReviewConverter INSTANCE = Mappers.getMapper(TaskErrReviewConverter.class);

    // Req -> Entity：只忽略ID
    @Mapping(target = "id", ignore = true)
    TaskErrorReview reqToEntity(TaskErrReviewReq req);

    // Entity -> Res：完全自动映射
    TaskErrReviewRes entityToRes(TaskErrorReview entity);

    // 批量转换
    List<TaskErrReviewRes> entitiesToResList(List<TaskErrorReview> entities);

    // Res -> Entity（更新）：忽略null值
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRes(TaskErrReviewRes res, @MappingTarget TaskErrorReview entity);
}