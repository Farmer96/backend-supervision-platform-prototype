package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.dict.EnumDictInitType;
import io.boot.fast.dao.domain.dto.BusinessTechnologyDto;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.entity.BusinessTechnology;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.services.domain.model.LoginUser;

public interface IBusinessTechnologyService extends IService<BusinessTechnology>{
    /**
     * 分页查询列表
     *
     * @return
     */
    List<BusinessTechnology> selectList(BusinessTechnologyDto portinfo);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    BusinessTechnology detailsById(Long id);


    /*
     * 通过businessCode查询详细信息
     */
    List<BusinessTechnology> detailsByBusinCode(String businessCode);


    /*
     *通过技术编码获取详情
     */
    List<BusinessTechnology> detailsByTechnologyCode(String businessCode);

    /**
     *通过技术编码获取详情
     */
    List<BusinessTechnology> detailsByTechCode(String techCode);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    //批量删除数据business
    boolean deleteByBusinessCode(String business);

    /**
     * 新增接口
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    R<BusinessTechnology> insert(BusinessTechnology portinfo);

    /**
     * 修改接口
     *
     * @param taskFence 删除数据
     * @return 结果
     */
    R<BusinessTechnology> update(BusinessTechnology portinfo);

    /*
     * 推送到政府端
     */
    R<BusinessTechnologyDto> insertAndUpdate(List<BusinessTechnologyDto> addBusinessDto,LoginUser loginUser);

    /*
     * 合规业务提交审批
     */
    R<Void> submitFlowTechnologyCode(String business, LoginUser loginUser);

    /**
     * 流程审批回调
     *
     * @return
     */
    R<Void> approveNotify(ApproveNotifyReq approveNotifyReq);
}
