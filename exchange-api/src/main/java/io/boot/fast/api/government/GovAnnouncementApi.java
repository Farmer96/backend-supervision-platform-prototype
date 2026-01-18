package io.boot.fast.api.government;

import io.boot.fast.api.company.model.req.AnnouncementReaderReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface GovAnnouncementApi {

    @PostMapping("/business/announcement/updateReadRecord")
    @ApiOperation("修改阅读记录")
    R<Boolean> updateReadRecord(@RequestBody AnnouncementReaderReq req);

    @GetMapping("/business/announcement/sendNoticeMessage")
    @ApiOperation("发送通知消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "title", value = "消息标题", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "content", value = "消息内容", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "businessType", value = "业务类型", dataTypeClass = String.class, paramType = "query")
    })
    R<Boolean> sendNoticeMessage(@RequestParam(value = "title") String title,
                                                            @RequestParam(value = "content") String content,
                                                            @RequestParam(value = "businessType") String businessType);
}
