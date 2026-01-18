package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.EnterpriseTechnology;
import io.boot.fast.services.domain.model.LoginUser;

public interface IEnterpriseTechnologyService extends IService<EnterpriseTechnology> {
    R<Void> submitFlow(Long id, LoginUser loginUser);

    R<Void> approveNotify(ApproveNotifyReq approveNotifyReq);
}