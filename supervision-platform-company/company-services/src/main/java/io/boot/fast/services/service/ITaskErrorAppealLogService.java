package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.TaskErrorAppealLogRes;
import io.boot.fast.dao.domain.entity.TaskErrorAppealLog;

import java.util.List;

/**
 * @author qq
 */
public interface ITaskErrorAppealLogService extends IService<TaskErrorAppealLog> {

    List<TaskErrorAppealLog> selectList(Long taskErrorBaseId);

    List<TaskErrorAppealLogRes> selectListRes(Long taskErrorBaseId);
}
