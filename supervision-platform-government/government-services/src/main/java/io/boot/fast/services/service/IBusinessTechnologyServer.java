package io.boot.fast.services.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.BusinessTechnologyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.BusinessTechnologyDto;
import io.boot.fast.dao.domain.entity.BusinessTechnology;

public interface IBusinessTechnologyServer extends IService<BusinessTechnology>{
    /**
     * 合规业务表列表接口
     *
     * @param ComplianceTechnologyDto
     * @return
     */
    List<BusinessTechnology> selectList(BusinessTechnologyDto businessDto);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    BusinessTechnology detailsById(Long id);

    /*
     * 详情接口techCode
     */
    List<BusinessTechnology> detailsByTechCode(String techCode);

    /**
     * 详情接口busiCode
     */
    List<BusinessTechnology> detailsByBusinessCode(String busiCode);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 添加接口
     *
     * @param business
     * @return
     */
    R<BusinessTechnology> insert(BusinessTechnology business);

    /**
     * 更新接口
     *
     * @param business
     * @return
     */
    R<BusinessTechnology> update(BusinessTechnology business);

    /*
     * 批量添加和修改
     */
    R<Boolean> InsertUpdate(String businCode, List<BusinessTechnologyReq> inList);
}
