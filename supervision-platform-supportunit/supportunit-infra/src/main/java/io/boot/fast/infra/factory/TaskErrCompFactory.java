package io.boot.fast.infra.factory;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.boot.fast.api.government.model.res.TaskErrReviewRes;
import io.boot.fast.infra.domain.res.TaskErrCompRes;
import io.boot.fast.services.domain.res.ComplianceTechnologyRes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TaskErrCompFactory {

    public TaskErrCompRes createCompRes(TaskErrReviewRes taskErr, ComplianceTechnologyRes complianceTech) {
        TaskErrCompRes compRes = new TaskErrCompRes();

        // 拷贝TaskErrReviewRes字段
        if (taskErr != null) {
            compRes.setId(taskErr.getId());
            compRes.setTaskErrorId(taskErr.getTaskErrorId());
            compRes.setCompanyId(taskErr.getCompanyId());
            compRes.setAbnormalProblem(taskErr.getAbnormalProblem());
            compRes.setCorrectiveMeasure(taskErr.getCorrectiveMeasure());
            compRes.setReviewType(taskErr.getReviewType());
            compRes.setRiskLevel(taskErr.getRiskLevel());
            compRes.setReviewTime(taskErr.getReviewTime());
            compRes.setReviewStatus(taskErr.getReviewStatus());
            compRes.setFileName(taskErr.getFileName());
            compRes.setFileUrl(taskErr.getFileUrl());
            compRes.setReviewResult(taskErr.getReviewResult());
            compRes.setTaskProcessId(taskErr.getTaskProcessId());
            compRes.setTaskProcessStatus(taskErr.getTaskProcessStatus());
            compRes.setReturnTime(taskErr.getReturnTime());
            compRes.setReturnReason(taskErr.getReturnReason());
        }

        // 设置合规技术信息
        compRes.setComplianceTechnologyRes(complianceTech);

        return compRes;
    }

    public List<TaskErrCompRes> createCompResList(
            List<TaskErrReviewRes> taskErrList,
            Map<Long, ComplianceTechnologyRes> techMap
    ) {
        if (CollectionUtils.isEmpty(taskErrList)) {
            return Collections.emptyList();
        }

        return taskErrList.stream()
                .map(taskErr -> {
                    ComplianceTechnologyRes tech = null;
                    if (techMap != null && taskErr.getTaskProcessId() != null) {
                        tech = techMap.get(taskErr.getTaskProcessId());
                    }
                    return createCompRes(taskErr, tech);
                })
                .collect(Collectors.toList());
    }
}