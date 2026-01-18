package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.AnnouncementReader;
import io.boot.fast.dao.mapper.AnnouncementReaderMapper;
import io.boot.fast.services.service.IAnnouncementReaderService;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementReaderServiceImpl extends ServiceImpl<AnnouncementReaderMapper, AnnouncementReader> implements IAnnouncementReaderService {
}
