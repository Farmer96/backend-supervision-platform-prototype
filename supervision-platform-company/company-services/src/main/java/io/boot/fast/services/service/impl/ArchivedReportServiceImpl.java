package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.government.model.req.ArchivedReportReq;
import io.boot.fast.api.government.model.res.ArchivedReportLogRes;
import io.boot.fast.api.government.model.res.ArchivedReportRes;
import io.boot.fast.api.government.model.res.ArchivedReportReviewRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.mapper.ArchivedReportMapper;
import io.boot.fast.dao.mapper.CompanyInfoMapper;
import io.boot.fast.dao.mapper.TaskErrorBaseMapper;
import io.boot.fast.dao.mapper.TaskErrorReviewMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.UnitAnnouncementClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.IArchivedReportLogService;
import io.boot.fast.services.service.IArchivedReportReviewService;
import io.boot.fast.services.service.IArchivedReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static io.boot.fast.common.utils.DateUtil.YYYY_MM_DD;
import static io.boot.fast.common.utils.uuid.IdUtils.generateIdFromUuid;

@Slf4j
@Service
public class ArchivedReportServiceImpl extends ServiceImpl<ArchivedReportMapper, ArchivedReport> implements IArchivedReportService {

    @Autowired
    private ArchivedReportMapper archivedReportMapper;

    @Autowired
    private TaskErrorBaseMapper taskErrorBaseMapper;

    @Resource
    private CompanyInfoMapper companyInfoMapper;

    @Resource
    private TaskErrorReviewMapper taskErrorReviewMapper;

    @Resource
    private IArchivedReportLogService reportLogService;

    @Resource
    private IArchivedReportReviewService reportReviewService;

    @Resource
    private UnitAnnouncementClient unitAnnouncementClient;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @Override
    public PageResult<ArchivedReportRes> selectList(ArchivedReportReq archivedReport) {
        int pageNum = archivedReport.getPageNum() != null ? archivedReport.getPageNum() : 1; // 默认第1页
        int pageSize = archivedReport.getPageSize() != null ? archivedReport.getPageSize() : 10; // 默认10条/页
        // 构造分页条件
        Page<ArchivedReport> page = new Page<>(pageNum, pageSize);
        Page<ArchivedReport> pageResult = archivedReportMapper.selectPage(page, getQW(archivedReport));

        // 转换为PageResult
        return PageResult.of(pageResult.getRecords(), obj -> {
            ArchivedReportRes res = convertToRes(obj);
            return res;
        });
    }

    private ArchivedReportRes convertToRes(ArchivedReport data) {
        if (Objects.isNull(data)) {
            return new ArchivedReportRes();
        }
        ArchivedReportRes res = new ArchivedReportRes();
        BeanUtils.copyProperties(data, res);
        // 日志列表
        List<ArchivedReportLogRes> logList = reportLogService.selectByReportId(data.getId());
        res.setReportLogRes(logList);
        // 关联列表
        List<ArchivedReportReviewRes> reportReviewRes = reportReviewService.selectByReportId(data.getId());
        res.setReportReviewRes(reportReviewRes);
        return res;
    }

    @Override
    public ArchivedReportRes detailsById(Long id) {
        return convertToRes(archivedReportMapper.selectById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> deleteByIds(Long[] ids) {
        // 1. 参数校验
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }

        // 2. 批量更新主表状态
        List<ArchivedReport> reportUpdates = Arrays.stream(ids)
                .map(id -> {
                    ArchivedReport report = new ArchivedReport();
                    report.setId(id);
                    report.setIsDel(DeleteStatus.DELETED.getCode());
                    return report;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(reportUpdates)) {
            return R.error("主表删除失败");
        }

        // 3. 批量更新关联表状态（使用Lambda和字段常量）
        LambdaUpdateWrapper<ArchivedReportLog> logUpdate = new LambdaUpdateWrapper<>();
        logUpdate.in(ArchivedReportLog::getReportId, (Object[]) ids)
                .set(ArchivedReportLog::getIsDel, DeleteStatus.DELETED.getCode());
        reportLogService.update(logUpdate);

        LambdaUpdateWrapper<ArchivedReportReview> reviewUpdate = new LambdaUpdateWrapper<>();
        reviewUpdate.in(ArchivedReportReview::getReportId, (Object[]) ids)
                .set(ArchivedReportReview::getIsDel, DeleteStatus.DELETED.getCode());
        reportReviewService.update(reviewUpdate);

        return R.success();
    }

    @Override
    public void deleteByReportId(Long ReportId) {
        if (ReportId == null) {
            throw new BusinessException("报告ID不能为空");
        }
        archivedReportMapper.delete(Wrappers.lambdaQuery(ArchivedReport.class)
                .eq(ArchivedReport::getId, ReportId));
    }

    @Override
    public R<Void> insert(ArchivedReport archivedReport) {
        int insert = archivedReportMapper.insert(archivedReport);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public Boolean update(ArchivedReport archivedReport, List<ArchivedReportReviewRes> reviewResList) {
        // 更新主报告
        int affectedRows = archivedReportMapper.updateById(archivedReport);

        // 处理审查报告详情
        if (reviewResList != null && !reviewResList.isEmpty()) {
            // 使用Stream转换对象类型
            List<ArchivedReportReview> reviews = reviewResList.stream()
                    .map(res -> {
                        ArchivedReportReview review = new ArchivedReportReview();
                        BeanUtils.copyProperties(res, review);
                        review.setUpdateStatus(1);
                        return review;
                    })
                    .collect(Collectors.toList());

            // 批量更新（内部会检查空集合）
            reportReviewService.updateBatchById(reviews);
        }

        return affectedRows > 0;
    }

    @Override
    public List<ArchivedReport> selectByTaskId(Long id) {
        List<ArchivedReport> list = archivedReportMapper.selectList(Wrappers.lambdaQuery(ArchivedReport.class)
                .eq(ArchivedReport::getId, id)
                .orderByAsc(ArchivedReport::getId));
        return list;
    }

    private String GetReportCode(Integer type) {
        String code = "QYBG";
        if (type == FeedBackType.SUPPORT_UNIT.getCode()) {
            code = "HGBG";
        }
        return archivedReportMapper.generateTaskCode(code);
    }

    @Override
    @Transactional
    public void generateCompanyReport() {
        // 获取当前时间和最近7天时间
        Date currentTime = DateUtil.getNowDate();
        Date startDate = DateUtil.getSevenDaysAgo();

        // 查询审查表数据
        List<TaskErrorReview> errorReviewList = taskErrorReviewMapper.selectList(Wrappers.lambdaQuery(TaskErrorReview.class)
                .eq(TaskErrorReview::getProcessStatus, ErrorHandleStatus.YCL.getCode())
                .eq(TaskErrorReview::getReviewType, FeedBackType.COMPANY.getCode())
                .ge(TaskErrorReview::getReviewTime, startDate)
                .eq(TaskErrorReview::getIsDel, DeleteStatus.ACTIVE.getCode())
                .le(TaskErrorReview::getReviewTime, currentTime)
                .orderByAsc(TaskErrorReview::getId));

        //数据去重
        List<TaskErrorReview> distinctList = errorReviewList.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(() ->
                                new TreeSet<>(Comparator.comparing(TaskErrorReview::getAbnormalProblem)) // 根据id排序并去重
                        ),
                        ArrayList::new
                ));
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        List<ArchivedReport> reportList = new ArrayList<>();

        if (!distinctList.isEmpty()) {
            // 分组并构建报告数据
            Map<String, List<TaskErrorReview>> groupedByReportType = distinctList.stream()
                    .collect(Collectors.groupingBy(TaskErrorReview::getTaskSonCode));

            groupedByReportType.forEach((taskSonCode, taskErrorReviews) -> {
                // 查询企业信息
                Long companyId = taskErrorReviews.get(0).getCompanyId();
                CompanyInfo companyInfo = companyInfoMapper.selectById(companyId);

                ArchivedReport archivedReport = new ArchivedReport();
                archivedReport.setReportTitle("报告周期-" + DateUtil.dateTimeToStr(startDate, YYYY_MM_DD) + "-" + DateUtil.dateTimeToStr(currentTime, YYYY_MM_DD));
                archivedReport.setCreateTime(LocalDateTime.now());
                archivedReport.setUpdateTime(LocalDateTime.now());
                archivedReport.setStartTime(currentTime);
                archivedReport.setEndTime(startDate);
                archivedReport.setReportCode(GetReportCode(FeedBackType.COMPANY.getCode()));
                archivedReport.setCreatorId(1L);
                archivedReport.setSourceType(FeedBackType.COMPANY.getCode());
                archivedReport.setCreator("admin");
                archivedReport.setArchiveStatus(0);
                archivedReport.setCompanyReviewStatus(4);
                archivedReport.setGovernReviewStatus(3);
                archivedReport.setCompanyId(companyId);
                archivedReport.setSourceCompany(companyInfo.getCompanyName());
                if (companyInfo != null) {
                    archivedReport.setCompanyIdCode(companyInfo.getCompanyCode());
                    archivedReport.setCompanyIdName(companyInfo.getCompanyName());
                }
                archivedReport.setReportType(Integer.valueOf(taskSonCode));
                archivedReport.setReportTypeName(businessTypeMap.get(taskSonCode));

                // 构建审查预警关联表数据
                List<ArchivedReportReview> reportReviews = taskErrorReviews.stream().map(taskErrorReview -> {
                    ArchivedReportReview reportReview = new ArchivedReportReview();
                    reportReview.setReviewId(taskErrorReview.getId());
                    reportReview.setUpdateStatus(0);
                    reportReview.setCreateTime(LocalDateTime.now());
                    reportReview.setSourceType(archivedReport.getSourceType());
                    reportReview.setAbnormalProblem(taskErrorReview.getAbnormalProblem());
                    return reportReview;
                }).collect(Collectors.toList());

                archivedReport.setReportReviews(reportReviews);
                reportList.add(archivedReport);
            });

            // 插入报告和关联数据
            reportList.forEach(report -> {
                int insertResult = archivedReportMapper.insert(report);
                if (insertResult > 0) {
                    report.getReportReviews().forEach(reportReview -> reportReview.setReportId(report.getId()));
                    reportReviewService.saveBatch(report.getReportReviews());

                    // 添加日志
                    ArchivedReportLog archivedReportLog = new ArchivedReportLog();
                    archivedReportLog.setReportId(report.getId());
                    archivedReportLog.setCompanyId(report.getCompanyId());
                    archivedReportLog.setLogTitle("生成审查报告");
                    archivedReportLog.setServiceCompanyId(report.getServiceCompanyId());
                    if (report.getServiceCompanyId() !=null) {
                        archivedReportLog.setCompanyName(report.getServiceCompanyName());
                    } else {
                        archivedReportLog.setCompanyName(report.getCompanyIdName());
                    }
                    archivedReportLog.setLogType(ReportLogType.NEW_ADD.getIntCode());
                    archivedReportLog.setCreateTime(LocalDateTime.now());
                    archivedReportLog.setUpdateTime(LocalDateTime.now());
                    archivedReportLog.setCreator("admin");
                    reportLogService.save(archivedReportLog);

                    // 生成通知消息
                    AnnouncementNotice announcementNotice = new AnnouncementNotice();
                    announcementNotice.setReadStatus(0);
                    announcementNotice.createBaseInfo();
                    announcementNotice.setCompanyId(report.getCompanyId().toString());
                    announcementNotice.setTitle("生成审查报告通知");
                    announcementNotice.setType(2);
                    announcementNotice.setBusinessType(NoticeBusinessTypeEnum.REPORT.getBusinessType());
                    announcementNotice.setId(generateIdFromUuid());
                    announcementNotice.setContent(DateUtil.dateTimeToStr(currentTime, YYYY_MM_DD) + "，已生成上周异常事件结果上报，请分析填报");
                    announcementNotice.setPublishTime(LocalDateTime.now());
                    announcementNoticeService.save(announcementNotice);

                }
            });


        }
    }

    @Override
    public boolean companyApproval(Long id, Integer companyReviewStatus, String companyResult, LoginUser loginUser) {
        ArchivedReport report = this.getById(id);
        if (report == null) {
            return false;
        }
        ArchivedReport archivedReport = new ArchivedReport();
        LocalDateTime now = LocalDateTime.now();
        archivedReport.setUpdateTime(now);
        archivedReport.setUpdaterId(loginUser.getUserId());
        archivedReport.setUpdater(loginUser.getUsername());
        archivedReport.setId(id);
        archivedReport.setReviewTime(now);
        archivedReport.setCompanyReviewStatus(companyReviewStatus);
        archivedReport.setCompanyResult(companyResult);
        if (companyReviewStatus == 1) {
            archivedReport.setGovernReviewStatus(0);
        }
        Boolean res = this.update(archivedReport, new ArrayList<>());
        if (res) {
            //添加操作日志
            ArchivedReportLog reportLog = new ArchivedReportLog();
            reportLog.setLogTitle("企业审批");
            reportLog.setLogType(ReportLogType.COMPANY_APPROVAL.getIntCode());
            reportLog.setReportId(id);
            reportLog.setReviewResult(companyResult);
            reportLog.setCompanyId(report.getCompanyId());
            reportLog.setServiceCompanyId(report.getServiceCompanyId());
            reportLog.setCompanyName(report.getCompanyIdName());
            reportLog.setReviewStatus(companyReviewStatus);
            reportLog.setCreator(report.getCompanyIdName());
            reportLog.setCreateTime(LocalDateTime.now());
            reportLogService.insert(reportLog);
        }
        return true;
    }

    @Override
    public List<ArchivedReport> reportListByIds(List<Long> ids) {
        // 如果 ids 为空或长度为 0，返回空集合，而不是报错
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        // 使用 Arrays.asList 更直观，无需强转 Object
        return archivedReportMapper.selectList(Wrappers.lambdaQuery(ArchivedReport.class)
                .in(ArchivedReport::getId, Collections.singletonList(ids)));
    }

    @Override
    @Transactional
    public void generateUnitReport() {
        // 获取当前时间和最近7天时间
        Date currentTime = DateUtil.getNowDate();
        Date startDate = DateUtil.getSevenDaysAgo();

        // 查询审查表数据
        List<TaskErrorReview> errorReviewList = taskErrorReviewMapper.selectList(Wrappers.lambdaQuery(TaskErrorReview.class)
                .eq(TaskErrorReview::getProcessStatus, ErrorHandleStatus.YCL.getCode())
                .eq(TaskErrorReview::getReviewType, FeedBackType.SUPPORT_UNIT.getCode())
                .ge(TaskErrorReview::getReviewTime, startDate)
                .eq(TaskErrorReview::getIsDel, DeleteStatus.ACTIVE.getCode())
                .le(TaskErrorReview::getReviewTime, currentTime)
                .isNotNull(TaskErrorReview::getAbnormalProblem)
                .orderByAsc(TaskErrorReview::getId));

        //数据去重
        List<TaskErrorReview> distinctList = errorReviewList.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(() ->
                                new TreeSet<>(Comparator.comparing(TaskErrorReview::getAbnormalProblem)) // 根据id排序并去重
                        ),
                        ArrayList::new
                ));
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        List<ArchivedReport> reportList = new ArrayList<>();

        if (!distinctList.isEmpty()) {
            // 按合规商分组
            Map<Long, List<TaskErrorReview>> groupedByServiceId = distinctList.stream()
                    .collect(Collectors.groupingBy(TaskErrorReview::getServiceCompanyId));
            groupedByServiceId.forEach((serviceId, taskErrorReviews) -> {
                // 分组并构建报告数据
                Map<String, List<TaskErrorReview>> groupedByReportType = taskErrorReviews.stream()
                        .collect(Collectors.groupingBy(TaskErrorReview::getTaskSonCode));

                groupedByReportType.forEach((taskSonCode, taskServiceErrorReviews) -> {
                    // 查询企业信息
                    Long companyId = taskServiceErrorReviews.get(0).getCompanyId();
                    CompanyInfo companyInfo = companyInfoMapper.selectById(companyId);

                    ArchivedReport archivedReport = new ArchivedReport();
                    archivedReport.setReportTitle("报告周期-" + DateUtil.dateTimeToStr(startDate, YYYY_MM_DD) + "-" + DateUtil.dateTimeToStr(currentTime, YYYY_MM_DD));
                    archivedReport.setCreateTime(LocalDateTime.now());
                    archivedReport.setUpdateTime(LocalDateTime.now());
                    archivedReport.setStartTime(currentTime);
                    archivedReport.setEndTime(startDate);
                    archivedReport.setReportCode(GetReportCode(FeedBackType.SUPPORT_UNIT.getCode()));
                    archivedReport.setCreatorId(1L);
                    archivedReport.setSourceType(FeedBackType.SUPPORT_UNIT.getCode());
                    archivedReport.setCreator("admin");
                    archivedReport.setArchiveStatus(0);
                    archivedReport.setCompanyReviewStatus(3);
                    archivedReport.setGovernReviewStatus(3);
                    archivedReport.setCompanyId(companyId);
                    archivedReport.setServiceCompanyId(taskServiceErrorReviews.get(0).getServiceCompanyId());
                    archivedReport.setServiceCompanyName(taskServiceErrorReviews.get(0).getServiceCompanyName());
                    archivedReport.setSourceCompany(taskServiceErrorReviews.get(0).getServiceCompanyName());
                    if (companyInfo != null) {
                        archivedReport.setCompanyIdCode(companyInfo.getCompanyCode());
                        archivedReport.setCompanyIdName(companyInfo.getCompanyName());
                    }
                    archivedReport.setReportType(Integer.valueOf(taskSonCode));
                    archivedReport.setReportTypeName(businessTypeMap.get(taskSonCode));

                    // 构建审查预警关联表数据
                    List<ArchivedReportReview> reportReviews = taskServiceErrorReviews.stream().map(taskErrorReview -> {
                        ArchivedReportReview reportReview = new ArchivedReportReview();
                        reportReview.setReviewId(taskErrorReview.getId());
                        reportReview.setUpdateStatus(0);
                        reportReview.setCreateTime(LocalDateTime.now());
                        reportReview.setSourceType(archivedReport.getSourceType());
                        reportReview.setAbnormalProblem(taskErrorReview.getAbnormalProblem());
                        return reportReview;
                    }).collect(Collectors.toList());

                    archivedReport.setReportReviews(reportReviews);
                    archivedReport.setReportReviews(reportReviews);
                    reportList.add(archivedReport);
                });

                // 插入报告和关联数据
                reportList.forEach(report -> {
                    int insertResult = archivedReportMapper.insert(report);
                    if (insertResult > 0) {
                        report.getReportReviews().forEach(reportReview -> reportReview.setReportId(report.getId()));
                        reportReviewService.saveBatch(report.getReportReviews());

                        // 添加日志
                        ArchivedReportLog archivedReportLog = new ArchivedReportLog();
                        archivedReportLog.setReportId(report.getId());
                        archivedReportLog.setCompanyId(report.getCompanyId());
                        archivedReportLog.setLogTitle("生成审查报告");
                        archivedReportLog.setServiceCompanyId(report.getServiceCompanyId());
                        if (report.getServiceCompanyId() !=null) {
                            archivedReportLog.setCompanyName(report.getServiceCompanyName());
                        } else {
                            archivedReportLog.setCompanyName(report.getCompanyIdName());
                        }
                        archivedReportLog.setLogType(ReportLogType.NEW_ADD.getIntCode());
                        archivedReportLog.setCreateTime(LocalDateTime.now());
                        archivedReportLog.setUpdateTime(LocalDateTime.now());
                        archivedReportLog.setCreator("admin");
                        reportLogService.save(archivedReportLog);

                        // 生成通知消息
                        AnnouncementNoticeReq noticeReq = new AnnouncementNoticeReq();
                        noticeReq.setCompanyId(report.getServiceCompanyId().toString());
                        noticeReq.setBusinessType(NoticeBusinessTypeEnum.REPORT.getBusinessType());
                        noticeReq.setTitle("生成审查报告通知");
                        noticeReq.setType(2);
                        noticeReq.setContent(DateUtil.dateTimeToStr(currentTime, YYYY_MM_DD) + "，已生成上周异常事件结果上报，请分析填报");
                        noticeReq.setPublishTime(LocalDateTime.now());
                        unitAnnouncementClient.receive(noticeReq);
                    }
                });
            });

        }
    }

    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<ArchivedReport> getQW(ArchivedReportReq archivedReport) {
        if (archivedReport == null) {
            archivedReport = new ArchivedReportReq();
        }
        LambdaQueryWrapper<ArchivedReport> lambdaQueryWrapper = Wrappers.lambdaQuery(ArchivedReport.class)
                .eq(archivedReport.getId() != null, ArchivedReport::getId, archivedReport.getId())
                .like(archivedReport.getCompanyIdName() != null, ArchivedReport::getCompanyIdName, archivedReport.getCompanyIdName())
                .like(archivedReport.getSourceCompany() != null, ArchivedReport::getSourceCompany, archivedReport.getSourceCompany())
                .eq(archivedReport.getArchiveStatus() != null, ArchivedReport::getArchiveStatus, archivedReport.getArchiveStatus())
                .eq(archivedReport.getReportCode() != null, ArchivedReport::getReportCode, archivedReport.getReportCode())
                .eq(archivedReport.getSourceType() != null, ArchivedReport::getSourceType, archivedReport.getSourceType())
                .eq(archivedReport.getReportType() != null, ArchivedReport::getReportType, archivedReport.getReportType())
                .eq(archivedReport.getGovernReviewStatus() != null, ArchivedReport::getGovernReviewStatus, archivedReport.getGovernReviewStatus())
                .eq(archivedReport.getCompanyReviewStatus() != null, ArchivedReport::getCompanyReviewStatus, archivedReport.getCompanyReviewStatus())
                .eq(archivedReport.getCompanyId() != null, ArchivedReport::getCompanyId, archivedReport.getCompanyId())
                .eq(archivedReport.getServiceCompanyId() != null, ArchivedReport::getServiceCompanyId, archivedReport.getServiceCompanyId())
                .eq(ArchivedReport::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByDesc(ArchivedReport::getId);
        return lambdaQueryWrapper;
    }
}
