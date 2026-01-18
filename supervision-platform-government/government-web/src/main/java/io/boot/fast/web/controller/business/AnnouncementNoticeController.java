package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.company.model.req.AnnouncementReaderReq;
import io.boot.fast.api.government.GovAnnouncementApi;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.CompanyReadDto;
import io.boot.fast.dao.domain.entity.AnnouncementNotice;
import io.boot.fast.dao.domain.entity.AnnouncementReader;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.AnnouncementNoticeCompanyClient;
import io.boot.fast.services.feign.client.AnnouncementNoticeSupportClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.IAnnouncementReaderService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@Api(tags = "公告通知")
@RequestMapping("/business/announcement")
public class AnnouncementNoticeController extends BaseController implements GovAnnouncementApi {

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @Resource
    private IAnnouncementReaderService announcementReaderService;

    @Resource
    private AnnouncementNoticeCompanyClient announcementNoticeCompanyClient;

    @Resource
    private AnnouncementNoticeSupportClient announcementNoticeSupportClient;

    @Resource
    private ICompanyInfoService iCompanyInfoService;

    @ApiOperation("新增公告通知")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<Long> insert(@Valid @RequestBody AnnouncementNotice announcementNotice) {
        try {
            // 参数校验
            if (Objects.isNull(announcementNotice.getTitle())) {
                return R.error("公告标题不能为空");
            }
            if (Objects.isNull(announcementNotice.getContent())) {
                return R.error("公告内容不能为空");
            }

            // 设置默认值
            if (Objects.isNull(announcementNotice.getStatus())) {
                announcementNotice.setStatus(0);
            }
            if (Objects.isNull(announcementNotice.getType())) {
                announcementNotice.setType(1);
            }
            announcementNotice.setBusinessType(NoticeBusinessTypeEnum.SYSTEM.getBusinessType());
            announcementNotice.createBaseInfo();
            boolean isSuccess = announcementNoticeService.save(announcementNotice);
            if (isSuccess) {
                log.info("新增公告成功，ID: {}", announcementNotice.getId());
                return R.success("新增成功", announcementNotice.getId());
            } else {
                log.warn("新增公告失败");
                return R.error("新增失败");
            }
        } catch (Exception e) {
            log.error("新增公告异常: {}", e.getMessage(), e);
            return R.error("新增失败: " + e.getMessage());
        }
    }

    @ApiOperation("修改公告通知")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<Long> update(@Valid @RequestBody AnnouncementNotice announcementNotice) {
        try {
            // 参数校验
            if (Objects.isNull(announcementNotice.getId())) {
                return R.error("ID不能为空");
            }
            // 检查数据是否存在
            AnnouncementNotice existing = announcementNoticeService.getById(announcementNotice.getId());
            if (Objects.isNull(existing)) {
                log.warn("修改公告失败，公告不存在，ID: {}", announcementNotice.getId());
                return R.error("公告不存在");
            }
            if (existing.getIsDel() == 1) {
                log.warn("修改公告失败，公告已删除，ID: {}", announcementNotice.getId());
                return R.error("公告已删除");
            }
            announcementNotice.updateBaseInfo();
            boolean isSuccess = announcementNoticeService.updateById(announcementNotice);
            if (isSuccess) {
                log.info("修改公告成功，ID: {}", announcementNotice.getId());
                return R.success("修改成功", announcementNotice.getId());
            } else {
                log.warn("修改公告失败，ID: {}", announcementNotice.getId());
                return R.error("修改失败");
            }
        } catch (Exception e) {
            log.error("修改公告异常，ID: {}, 错误: {}", announcementNotice.getId(), e.getMessage(), e);
            return R.error("修改失败: " + e.getMessage());
        }
    }

    @ApiOperation("删除公告")
    @GetMapping("/remove")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<?> remove(@NotNull(message = "ID不能为空") Long id) {
        try {
            AnnouncementNotice announcementNotice = announcementNoticeService.getById(id);
            if (Objects.isNull(announcementNotice)) {
                log.warn("删除公告失败，公告不存在，ID: {}", id);
                return R.error("公告不存在");
            }
            if (announcementNotice.getIsDel() == 1) {
                log.warn("删除公告失败，公告已删除，ID: {}", id);
                return R.error("公告已删除");
            }

            announcementNotice.setIsDel(1);
            boolean isSuccess = announcementNoticeService.updateById(announcementNotice);
            if (isSuccess) {
                log.info("删除公告成功，ID: {}", id);
                return R.success("删除成功");
            } else {
                log.warn("删除公告失败，ID: {}", id);
                return R.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除公告异常，ID: {}, 错误: {}", id, e.getMessage(), e);
            return R.error("删除失败: " + e.getMessage());
        }
    }

    @ApiOperation("查询公告详情")
    @GetMapping("/detail")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<AnnouncementNotice> detail(@NotNull(message = "ID不能为空") Long id) {
        try {
            AnnouncementNotice announcementNotice = announcementNoticeService.getById(id);
            if (Objects.isNull(announcementNotice)) {
                return R.error("公告不存在");
            }
            if (announcementNotice.getIsDel() == 1) {
                return R.error("公告已删除");
            }
            if (Objects.equals(announcementNotice.getType(), 2)) {
                if (!Objects.equals(announcementNotice.getReadStatus(), "1")) {
                    announcementNotice.setReadStatus("1");
                    announcementNoticeService.updateById(announcementNotice);
                }
            } else {
                // 查询读者列表
                List<AnnouncementReader> readerList = announcementReaderService.list(
                        Wrappers.lambdaQuery(AnnouncementReader.class)
                                .eq(AnnouncementReader::getAnnouncementId, id)
                );

                Map<Integer, List<CompanyReadDto>> groupedReaders = readerList.stream()
                        .map(this::convertToCompanyReadDto)
                        .filter(Objects::nonNull)
                        .collect(Collectors.groupingBy(CompanyReadDto::getCompanyType));
                announcementNotice.setCompanyReadList(groupedReaders.getOrDefault(1, new ArrayList<>()));
                announcementNotice.setSupportReadList(groupedReaders.getOrDefault(2, new ArrayList<>()));
            }
            return R.success(announcementNotice);
        } catch (Exception e) {
            log.error("查询公告详情异常，ID: {}, 错误: {}", id, e.getMessage(), e);
            return R.error("查询失败: " + e.getMessage());
        }
    }


    private CompanyReadDto convertToCompanyReadDto(AnnouncementReader reader) {
        if (reader == null) return null;

        CompanyReadDto dto = new CompanyReadDto();
        dto.setCompanyName(reader.getReaderName());
        dto.setCompanyId(reader.getReaderId());
        dto.setReadStatus(reader.getReadStatus());
        dto.setCompanyType(reader.getCompanyType());
        return dto;
    }

    @ApiOperation("分页查询公告列表")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<PageResult<AnnouncementNotice>> page(Integer type) {
        try {
            startPage();
            List<AnnouncementNotice> result = announcementNoticeService.list(
                    Wrappers.lambdaQuery(AnnouncementNotice.class)
                            .eq(AnnouncementNotice::getIsDel, 0)
                            .eq(AnnouncementNotice::getType, type)
                            .orderByAsc(AnnouncementNotice::getStatus)      // 状态：未发布在前
                            .orderByDesc(AnnouncementNotice::getCreateTime) // 创建时间倒序
                            .orderByDesc(AnnouncementNotice::getPublishTime) // 发布时间倒序
            );

            result.forEach(obj -> {
                if (Objects.equals(obj.getType(), 1)) {
                    // 查询读者列表
                    List<AnnouncementReader> readerList = announcementReaderService.list(
                            Wrappers.lambdaQuery(AnnouncementReader.class)
                                    .eq(AnnouncementReader::getAnnouncementId, obj.getId())
                    );
                    Map<Integer, List<CompanyReadDto>> groupedReaders = readerList.stream()
                            .map(this::convertToCompanyReadDto)
                            .filter(Objects::nonNull)
                            .collect(Collectors.groupingBy(CompanyReadDto::getReadStatus));
                    int readCount = groupedReaders.getOrDefault(1, new ArrayList<>()).size();
                    int unReadCount = groupedReaders.getOrDefault(0, new ArrayList<>()).size();
                    obj.setReadStatus("已读" + readCount + "/未读" + unReadCount);
                } else {
                    obj.setReadStatus(Objects.equals(obj.getReadStatus(), "1") ? "已读" : "未读");
                }
            });
            if (CollectionUtils.isEmpty(result)) {
                return R.success("暂无数据", PageResult.of(new ArrayList<>()));
            }

            return toPage(result);
        } catch (Exception e) {
            log.error("分页查询公告列表异常: {}", e.getMessage(), e);
            return R.error("查询失败: " + e.getMessage());
        }
    }

    @ApiOperation("批量删除公告")
    @PostMapping("/batchRemove")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<?> batchRemove(@RequestBody @NotNull List<Long> ids) {
        try {
            if (CollectionUtils.isEmpty(ids)) {
                return R.error("ID列表不能为空");
            }

            List<AnnouncementNotice> noticeList = announcementNoticeService.listByIds(ids);
            if (CollectionUtils.isEmpty(noticeList)) {
                return R.error("未找到对应的公告");
            }

            // 过滤出未删除的公告
            List<AnnouncementNotice> toUpdateList = noticeList.stream()
                    .filter(notice -> notice.getIsDel() == 0)
                    .peek(notice -> notice.setIsDel(1))
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(toUpdateList)) {
                return R.error("所选公告均已删除");
            }

            boolean isSuccess = announcementNoticeService.updateBatchById(toUpdateList);
            if (isSuccess) {
                log.info("批量删除公告成功，IDs: {}", ids);
                return R.success("批量删除成功");
            } else {
                log.warn("批量删除公告失败，IDs: {}", ids);
                return R.error("批量删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除公告异常，IDs: {}, 错误: {}", ids, e.getMessage(), e);
            return R.error("批量删除失败: " + e.getMessage());
        }
    }

    @ApiOperation("发布公告通知")
    @GetMapping("/publish")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<?> publish(@RequestParam @NotNull(message = "ID不能为空") Long id) {
        try {
            if (id <= 0) {
                return R.error("ID参数不合法");
            }

            AnnouncementNotice announcementNotice = announcementNoticeService.getById(id);
            if (Objects.isNull(announcementNotice)) {
                log.warn("发布公告通知失败，公告不存在，ID: {}", id);
                return R.error("公告通知不存在");
            }

            if (announcementNotice.getIsDel() == 1) {
                log.warn("发布公告通知失败，公告已删除，ID: {}", id);
                return R.error("公告通知已删除，无法发布");
            }

            if (announcementNotice.getStatus() == 1) {
                log.warn("发布公告通知失败，公告已发布，ID: {}", id);
                return R.error("公告通知已发布，无需重复发布");
            }

            announcementNotice.publish();
            boolean isSuccess = announcementNoticeService.updateById(announcementNotice);

            if (!isSuccess) {
                log.warn("发布公告通知失败，更新数据库异常，ID: {}", id);
                return R.error("发布失败");
            }

            boolean companyReaderSaved = createAnnouncementReaders(announcementNotice, announcementNotice.getCompanyIds(), 1);
            if (!companyReaderSaved) {
                log.warn("创建企业阅读记录失败，但公告已发布，ID: {}", id);
            }
            boolean supportReaderSaved = createAnnouncementReaders(announcementNotice, announcementNotice.getSupportUnitIds(), 2);
            if (!supportReaderSaved) {
                log.warn("创建合规服务商阅读记录失败，但公告已发布，ID: {}", id);
            }

            log.info("发布公告通知成功，ID: {}", id);
            return R.success("发布成功");

        } catch (Exception e) {
            log.error("发布公告通知异常，ID: {}, 错误: {}", id, e.getMessage(), e);
            return R.error("发布失败: " + e.getMessage());
        }
    }

    /**
     * 发送通知消息
     *
     */
    @Override
    @GetMapping("/sendNoticeMessage")
    @ApiOperation("发送通知消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "title", value = "消息标题", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "content", value = "消息内容", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "businessType", value = "业务类型", dataTypeClass = String.class, paramType = "query")
    })
    public R<Boolean> sendNoticeMessage(@RequestParam(value = "title") String title,
                                                              @RequestParam(value = "content") String content,
                                                              @RequestParam(value = "businessType") String businessType) {
        announcementNoticeService.sendNoticeMessage(title, content, businessType);
        return R.success(true);
    }

    /**
     * 创建读者记录
     */
    private boolean createAnnouncementReaders(AnnouncementNotice announcementNotice, String ids, Integer type) {
        try {

            if (StringUtils.isEmpty(ids)) {
                log.warn("公告通知没有指定企业，ID: {}", announcementNotice.getId());
                return true; // 没有指定企业不算错误
            }

            // 处理企业ID列表
            List<String> companyIdList = Arrays.stream(ids.split(","))
                    .map(String::trim)
                    .filter(id -> !id.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(companyIdList)) {
                log.warn("公告通知企业ID列表为空，ID: {}", announcementNotice.getId());
                return true;
            }

            Map<Long, CompanyInfo> companyMap = iCompanyInfoService.getCompanyMap();

            // 批量创建读者记录
            List<AnnouncementReader> readers = companyIdList.stream()
                    .map(companyId -> {
                        AnnouncementReader reader = new AnnouncementReader();
                        reader.setAnnouncementId(announcementNotice.getId());
                        reader.setReaderId(companyId);
                        reader.setReadStatus(0); // 未读
                        reader.setIsDel(0);
                        reader.createBaseInfo(companyId); // 设置基础信息
                        reader.setCompanyType(type);
                        reader.setReaderName(companyMap.getOrDefault(Long.valueOf(companyId), new CompanyInfo()).getCompanyName());
                        return reader;
                    })
                    .collect(Collectors.toList());

            // 批量保存读者记录
            boolean saveResult = announcementReaderService.saveBatch(readers);
            if (saveResult) {
                log.info("成功创建{}条读者记录，公告ID: {}", readers.size(), announcementNotice.getId());
            } else {
                log.error("保存读者记录失败，公告ID: {}", announcementNotice.getId());
            }

            AnnouncementNoticeReq announcementNoticeReq = new AnnouncementNoticeReq();
            BeanUtils.copyProperties(announcementNotice, announcementNoticeReq);
            if (type == 1) {
                try {
                    //企业端接收公告
                    companyIdList.forEach(companyId -> {
                        CompanyInfo companyInfo = iCompanyInfoService.getById(Long.valueOf(companyId));
                        CompanyInfoContext.setCompanyInfo(companyInfo);
                        announcementNoticeReq.setCompanyId(companyId);
                        announcementNoticeCompanyClient.receive(announcementNoticeReq);
                    });
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
            }
            if (type == 2) {
                try {
                    //服务商端接收公告
                    companyIdList.forEach(companyId -> {
                        CompanyInfo companyInfo = iCompanyInfoService.getById(Long.valueOf(companyId));
                        CompanyInfoContext.setCompanyInfo(companyInfo);
                        announcementNoticeReq.setCompanyId(companyId);
                        announcementNoticeSupportClient.receive(announcementNoticeReq);
                    });
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
            }

            return saveResult;

        } catch (Exception e) {
            log.error("创建读者记录异常，公告ID: {}, 错误: {}", announcementNotice.getId(), e.getMessage(), e);
            return false;
        }
    }

    @ApiOperation("修改阅读记录")
    @PostMapping("/updateReadRecord")
    @Override
    public R<Boolean> updateReadRecord(@RequestBody AnnouncementReaderReq req) {
        AnnouncementReader announcementReader = announcementReaderService.getOne(Wrappers.lambdaQuery(AnnouncementReader.class)
                .eq(AnnouncementReader::getAnnouncementId, req.getAnnouncementId())
                .eq(AnnouncementReader::getReaderId, req.getReaderId()));
        announcementReader.setReadStatus(1);
        announcementReaderService.updateById(announcementReader);
        return R.success(Boolean.TRUE);
    }
}