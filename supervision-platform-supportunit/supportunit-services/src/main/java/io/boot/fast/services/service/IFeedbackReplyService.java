package io.boot.fast.services.service;
import java.util.List;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.dict.EnumDictInitType;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.entity.FeedbackReply;
import io.boot.fast.dao.domain.dto.FeedbackReplyDto;



public interface IFeedbackReplyService extends IService<FeedbackReply>{
    /**
     * 分页查询列表
     *
     * @return
     */
    List<FeedbackReply> selectList(FeedbackReplyDto portinfo);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    FeedbackReply detailsById(Long id);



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
    R<FeedbackReply> insert(FeedbackReply portinfo);


    /**
     * 修改接口
     *
     * @param taskFence 删除数据
     * @return 结果
     */
    R<FeedbackReply> update(FeedbackReply portinfo);
}
