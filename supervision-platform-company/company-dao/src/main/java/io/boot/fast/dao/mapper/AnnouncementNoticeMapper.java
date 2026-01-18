package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.AnnouncementNotice;
import org.apache.ibatis.annotations.Select;

public interface AnnouncementNoticeMapper extends BaseMapper<AnnouncementNotice> {

    @Select("SELECT nextval('announcement_notice_id_seq')")
    Long getNextIdFromSequence();
}
