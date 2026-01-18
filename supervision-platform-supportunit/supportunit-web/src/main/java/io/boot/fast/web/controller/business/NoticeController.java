package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.AnnouncementNotice;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@Api(tags = "消息通知")
@RequestMapping("/business/notice")
//@PreAuthorize("@ss.hasPermi('business:notice')")
public class NoticeController extends BaseController {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @ApiOperation("消息通知")
    @GetMapping("/list")
    public R<Map<String, Object>> list() {
        Map<String, Object> map = new HashMap<>();
        Long companyId = getLoginUser().getCompanyId();
        if(companyId == null){
            return R.success(map);
        }
        int count = announcementNoticeService.count(Wrappers.lambdaQuery(AnnouncementNotice.class)
                .eq(AnnouncementNotice::getReadStatus, 0)
                .eq(AnnouncementNotice::getIsDel, 0)
                .eq(AnnouncementNotice::getCompanyId, companyId.toString())
        );
        map.put("announcement", count);
        return R.success(map);
    }

}
