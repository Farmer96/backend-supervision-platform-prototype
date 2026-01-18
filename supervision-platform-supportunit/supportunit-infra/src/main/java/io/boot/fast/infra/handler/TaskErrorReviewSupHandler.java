package io.boot.fast.infra.handler;


import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrReviewRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.utils.PageResultUtils;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.infra.domain.res.TaskErrCompRes;
import io.boot.fast.infra.factory.TaskErrCompFactory;
import io.boot.fast.services.domain.res.ComplianceTechnologyRes;
import io.boot.fast.services.feign.client.TaskErrorReviewClientSup;
import io.boot.fast.services.service.IComplianceTechnologyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.boot.fast.services.helper.SecurityUtils.getLoginUser;

@Component
@RequiredArgsConstructor
public class TaskErrorReviewSupHandler {

    private final TaskErrorReviewClientSup taskErrorReviewClientGovern;
    private final IComplianceTechnologyService iComplianceTechnologyService;
    private final TaskErrCompFactory taskErrCompFactory;

    public R<PageResult<TaskErrCompRes>> selectTaskErrorList(TaskErrReviewReq taskErrReviewReq) {
        // 1. 获取任务错误审查列表
        R<PageResult<TaskErrReviewRes>> pageResultR = taskErrorReviewClientGovern.selectTaskErrList(taskErrReviewReq);

        if (pageResultR == null || !pageResultR.isSuccess() || pageResultR.getData() == null) {
            return R.error("获取任务错误列表失败");
        }

        PageResult<TaskErrReviewRes> pageData = pageResultR.getData();
        List<TaskErrReviewRes> list = pageData.getList();

        if (CollectionUtils.isEmpty(list)) {
            PageResult<TaskErrCompRes> emptyResult = PageResult.empty(new ArrayList<>());
            return R.success(PageResultUtils.convertPageResult(pageData, Collections.emptyList()));
        }

        // 2. 提取流程ID列表
        List<Long> processIds = list.stream()
                .map(TaskErrReviewRes::getTaskProcessId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, ComplianceTechnologyRes> processIdToTechMap = Collections.emptyMap();

        if (!CollectionUtils.isEmpty(processIds)) {
            // 3. 根据流程ID获取合规技术信息
            List<ComplianceTechnologyRes> complianceTechList = iComplianceTechnologyService.selectProcessByIds(processIds, getLoginUser());

            // 4. 构建流程ID到合规技术信息的映射
            processIdToTechMap = complianceTechList.stream()
                    .filter(tech -> tech.getProcessId() != null)
                    .collect(Collectors.toMap(
                            ComplianceTechnologyRes::getProcessId,
                            Function.identity(),
                            (existing, replacement) -> existing
                    ));
        }

        // 5. 使用工厂创建合并结果
        List<TaskErrCompRes> mergedList = taskErrCompFactory.createCompResList(list, processIdToTechMap);

        // 6. 使用工具方法创建分页结果
        PageResult<TaskErrCompRes> result = PageResultUtils.convertPageResult(pageData, mergedList);

        return R.success(result);
    }

}