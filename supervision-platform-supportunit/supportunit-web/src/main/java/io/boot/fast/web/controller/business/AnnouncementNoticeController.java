package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.CompanyAnnouncementApi;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.company.model.req.AnnouncementReaderReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.AnnouncementNotice;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.GovAnnouncementClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static io.boot.fast.common.utils.uuid.IdUtils.generateIdFromUuid;

@Slf4j
@RestController
@Api(tags = "公告通知")
@RequestMapping("/business/announcement")
public class AnnouncementNoticeController extends BaseController implements CompanyAnnouncementApi {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @Resource
    private GovAnnouncementClient govAnnouncementClient;

    @ApiOperation("新增公告通知")
    @PostMapping("/receive")
    public R<Long> receive(@RequestBody AnnouncementNoticeReq announcementNoticeReq) {
        try {
            AnnouncementNotice announcementNotice = new AnnouncementNotice();
            BeanUtils.copyProperties(announcementNoticeReq, announcementNotice);
            announcementNotice.setReadStatus(0);
            announcementNotice.createBaseInfo();
            if (Objects.isNull(announcementNotice.getId())) {
                announcementNotice.setId(generateIdFromUuid());
            }
            boolean isSuccess = announcementNoticeService.save(announcementNotice);
            if (isSuccess) {
                log.info("企业端接收公告通知成功，ID: {}", announcementNotice.getId());
                return R.success("企业端接收公告通知成功", announcementNotice.getId());
            } else {
                log.warn("企业端接收公告通知失败");
                return R.error("企业端接收公告通知失败");
            }
        } catch (Exception e) {
            log.error("企业端接收公告通知异常: {}", e.getMessage(), e);
            return R.error("企业端接收失败: " + e.getMessage());
        }
    }


    @ApiOperation("查询公告详情")
    @GetMapping("/detail")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<AnnouncementNotice> detail(@NotNull(message = "ID不能为空") Long id) {
        try {
            Long companyId = getLoginUser().getCompanyId();
            AnnouncementNotice announcementNotice = announcementNoticeService.getOne(
                    Wrappers.lambdaQuery(AnnouncementNotice.class)
                            .eq(companyId !=null, AnnouncementNotice::getCompanyId, companyId.toString())
                            .eq(AnnouncementNotice::getId, id));
            if (Objects.isNull(announcementNotice)) {
                return R.error("公告不存在");
            }
            if (announcementNotice.getIsDel() == 1) {
                return R.error("公告已删除");
            }
            if (Objects.equals(announcementNotice.getReadStatus(), 0)) {
                announcementNotice.setReadStatus(1);
                announcementNotice.setUpdateTime(LocalDateTime.now());
                announcementNotice.setUpdaterId(getLoginUser().getCompanyId());
                announcementNoticeService.updateById(announcementNotice);

                AnnouncementReaderReq req = new AnnouncementReaderReq();
                req.setAnnouncementId(announcementNotice.getId());
                req.setReaderId(getLoginUser().getCompanyId().toString());
                //更新阅读记录
                govAnnouncementClient.updateReadRecord(req);
            }
            return R.success(announcementNotice);
        } catch (Exception e) {
            log.error("查询公告详情异常，ID: {}, 错误: {}", id, e.getMessage(), e);
            return R.error("查询失败: " + e.getMessage());
        }
    }

    @ApiOperation("分页查询公告列表")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermi('business:announcement')")
    public R<PageResult<AnnouncementNotice>> page(AnnouncementNotice announcementNotice) {
        try {
            startPage();
            Long companyId = getLoginUser().getCompanyId();
            if (companyId == null) {
                return R.success("暂无数据", PageResult.of(new ArrayList<>()));
            }
            List<AnnouncementNotice> result = announcementNoticeService.list(
                    Wrappers.lambdaQuery(AnnouncementNotice.class)
                            .eq(Objects.nonNull(announcementNotice.getReadStatus()), AnnouncementNotice::getReadStatus, announcementNotice.getReadStatus())
                            .eq(AnnouncementNotice::getIsDel, 0)
                            .eq(Objects.nonNull(announcementNotice.getType()), AnnouncementNotice::getType, announcementNotice.getType())
                            .eq(companyId !=null, AnnouncementNotice::getCompanyId, companyId.toString())
                            .orderByAsc(AnnouncementNotice::getReadStatus)      // 状态：未读在前
                            .orderByDesc(AnnouncementNotice::getPublishTime) // 发布时间倒序
            );

            if (CollectionUtils.isEmpty(result)) {
                return R.success("暂无数据", PageResult.of(new ArrayList<>()));
            }

            return toPage(result);
        } catch (Exception e) {
            log.error("分页查询公告列表异常: {}", e.getMessage(), e);
            return R.error("查询失败: " + e.getMessage());
        }
    }


}