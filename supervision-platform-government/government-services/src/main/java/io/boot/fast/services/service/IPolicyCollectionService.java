package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.PolicyCollectionRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.PolicyCollectionDto;
import io.boot.fast.dao.domain.entity.PolicyCollection;

import java.util.List;


public interface IPolicyCollectionService extends IService<PolicyCollection>
{
    /**
     * 列表接口
     *
     * @param collectionDto
     * @return
     */
    List<PolicyCollection> selectList(PolicyCollectionDto collectionDto);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    PolicyCollection detailsById(Long id);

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
     * @param collection
     * @return
     */
    R<PolicyCollection> insert(PolicyCollection collection);

    /**
     * 更新接口
     *
     * @param collection
     * @return
     */
    R<PolicyCollection> update(PolicyCollection collection);

    /**
     * 同步接口
     *
     * @param collectionRes
     * @return
     */
    R<PolicyCollection> collectionPush(PolicyCollectionRes collectionRes);

    PolicyCollection selectByCompanyIdAndDataId(Long companyId, String companyType, String dataId);

}
