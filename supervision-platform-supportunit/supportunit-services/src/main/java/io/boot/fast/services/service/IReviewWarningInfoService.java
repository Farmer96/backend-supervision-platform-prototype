package io.boot.fast.services.service;
import java.util.List;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.dict.EnumDictInitType;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.entity.ReviewWarningInfo;
import io.boot.fast.dao.domain.dto.ReviewWarningInfoDto;


public interface IReviewWarningInfoService extends IService<ReviewWarningInfo> {
    /**
     * 分页查询列表
     *
     * @return
     */
    List<ReviewWarningInfo> selectList(ReviewWarningInfoDto portinfo);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    ReviewWarningInfo detailsById(Long id);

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
     * @param portinfo 新增数据
     * @return 结果
     */
    R<ReviewWarningInfo> insert(ReviewWarningInfo portinfo);

    /**
     * 修改接口
     *
     * @param taskFence 删除数据
     * @return 结果
     */
    R<ReviewWarningInfo> update(ReviewWarningInfo portinfo);
}
