package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.AnnouncementNotice;
import io.boot.fast.dao.mapper.AnnouncementNoticeMapper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

import static io.boot.fast.common.utils.uuid.IdUtils.generateIdFromUuid;

@Service
public class AnnouncementNoticeServiceImpl extends ServiceImpl<AnnouncementNoticeMapper, AnnouncementNotice> implements IAnnouncementNoticeService {

    @Resource
    private AnnouncementNoticeMapper announcementNoticeMapper;

    @Override
    public void sendNoticeMessage(String title, String content, String businessType) {
        // 发送通知消息
        AnnouncementNotice announcementNotice = new AnnouncementNotice();
        announcementNotice.setTitle(title);
        announcementNotice.setContent(content);
        announcementNotice.setCompanyId(SecurityUtils.getLoginUser().getCompanyId().toString());
        announcementNotice.setPublishTime(LocalDateTime.now());
        announcementNotice.setReadStatus(0);
        Long nextId = announcementNoticeMapper.getNextIdFromSequence();
        announcementNotice.setId(nextId);
        announcementNotice.createBaseInfo();
        announcementNotice.setType(2);
        announcementNotice.setBusinessType(businessType);
        announcementNoticeMapper.insert(announcementNotice);
    }
}
