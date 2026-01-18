package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.req.TaskErrorInfoReq;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;

import java.util.List;

public interface ITaskErrorInfoService extends IService<TaskErrorInfo> {
    boolean syncData(List<TaskErrorInfoReq> reqList);

}
