package io.boot.fast.api.government;

import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.common.domain.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface NoticeCompanyApi {

    @PostMapping("/business/notice/noticeCompany")
    R<?> noticeCompany(@RequestBody AnnouncementNoticeReq announcementNotice);
}
