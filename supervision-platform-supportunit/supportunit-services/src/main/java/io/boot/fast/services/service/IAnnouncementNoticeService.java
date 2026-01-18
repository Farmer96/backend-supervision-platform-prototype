package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.entity.AnnouncementNotice;

public interface IAnnouncementNoticeService extends IService<AnnouncementNotice> {
    /**
     *  发送通知消息
     *  title 标题
     *  content 内容
     *  businessType 业务类型
     *  companyId 企业ID
     * */
    void sendNoticeMessage(String title, String content, String businessType, Long companyId);
}
