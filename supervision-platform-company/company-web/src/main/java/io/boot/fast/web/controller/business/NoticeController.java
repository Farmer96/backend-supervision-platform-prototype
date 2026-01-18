package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.government.NoticeCompanyApi;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.dao.domain.entity.AnnouncementNotice;
import io.boot.fast.dao.mapper.AnnouncementNoticeMapper;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@Api(tags = "消息通知")
@RequestMapping("/business/notice")
public class NoticeController extends BaseController implements NoticeCompanyApi {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @Resource
    private AnnouncementNoticeMapper announcementNoticeMapper;

    @ApiOperation("消息通知显示")
    @GetMapping("/list")
    public R<Map<String, Object>> list() {
        Map<String, Object> map = new HashMap<>();
        Long companyId = getLoginUser().getCompanyId();
        int count = announcementNoticeService.count(Wrappers.lambdaQuery(AnnouncementNotice.class)
                .eq(AnnouncementNotice::getReadStatus, 0)
                .eq(AnnouncementNotice::getIsDel, 0)
                .eq(AnnouncementNotice::getCompanyId, companyId.toString())
        );
        map.put("announcement", count);
        return R.success(map);
    }


    @ApiOperation("消息通知企业端")
    @PostMapping("/noticeCompany")
    @Override
    public R<?> noticeCompany(AnnouncementNoticeReq req) {
        AnnouncementNotice announcementNotice = new AnnouncementNotice();
        BeanUtils.copyProperties(req, announcementNotice);
        Long nextId = announcementNoticeMapper.getNextIdFromSequence();
        announcementNotice.setReadStatus(0);
        announcementNotice.setPublishTime(LocalDateTime.now());
        announcementNotice.setCreateTime(LocalDateTime.now());
        announcementNotice.setId(nextId);
        announcementNoticeService.save(announcementNotice);
        return R.success();
    }


}
