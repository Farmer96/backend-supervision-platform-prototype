package io.boot.fast.api.supportunit;

import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.common.domain.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface SupportAnnouncementApi {

    @PostMapping("/business/announcement/receive")
    R<Long> receive(@RequestBody AnnouncementNoticeReq announcementNotice);
}
