package io.boot.fast.api.company;

import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.common.domain.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface NoticeGovApi {

    @PostMapping("/business/notice/noticeGovernment")
    R<?> noticeGovernment(@RequestBody AnnouncementNoticeReq announcementNotice);
}
