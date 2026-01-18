package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.PolicyCollectionDto;
import io.boot.fast.dao.domain.entity.PolicyCollection;

import java.util.List;


public interface IPolicyCollectionService extends IService<PolicyCollection>{
    /**
     * 分页查询列表
     *
     * @return
     */
    List<PolicyCollection> selectList(PolicyCollectionDto portinfo);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    PolicyCollection detailsById(Long id);

    /**
     * 发布接口
     *
     * @param id 主键
     * @return
     */
    R<Boolean>  updateStatus(Long id);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);


    /**
     * 新增接口
     *
     * @param collection 新增数据
     * @return 结果
     */
    R<PolicyCollection> insert(PolicyCollection collection);


    /**
     * 修改接口
     *
     * @param collection 修改数据
     * @return 结果
     */
    R<PolicyCollection> update(PolicyCollection collection);
}
