package io.boot.fast.web.controller.exchange;

import io.boot.fast.api.government.CompanyAptiudeZZApi;
import io.boot.fast.api.government.model.CompanyAptitudeBody;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.handler.CompanyAptitudeGovHandler;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
public class CompanyAptitudeZzController extends BaseController implements CompanyAptiudeZZApi{

    private final CompanyAptitudeGovHandler companyAptitudeGovHandler;

    private final IAnnouncementNoticeService announcementNoticeService;
    
    @Override
    public R<Boolean> companyAptitudezz(@Validated @RequestBody CompanyAptitudeBody body)
    {
        boolean res = companyAptitudeGovHandler.companyAptitudezz(body,getCompanyId());
        if (res){
            // 发送通知消息
            String title = "企业资质待审批通知";
            String content = "收到" + body.getCompanyName() + "发起的资质申请待审批，资质编号【" + body.getAptitudeCode() + "】，请及时处理!";
            announcementNoticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.COMPANY_ZZ.getBusinessType());
        }
        return R.success(res);
    }
}
