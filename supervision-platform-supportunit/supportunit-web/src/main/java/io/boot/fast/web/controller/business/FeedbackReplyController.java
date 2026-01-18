package io.boot.fast.web.controller.business;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.framework.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.boot.fast.dao.domain.entity.FeedbackReply;
import io.boot.fast.dao.domain.dto.FeedbackReplyDto;
import io.boot.fast.services.service.IFeedbackReplyService;


@RestController
@Api(tags = "反馈信息回复表")
@RequestMapping("/business/feedbackReply")
@PreAuthorize("@ss.hasPermi('business:feedbackReply')")
public class FeedbackReplyController extends BaseController{
    @Autowired
    private IFeedbackReplyService iFeedbackReplyService;

    /**
     * 反馈信息回复表
     * @ArchiverePortinfoDto
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("反馈信息回复表接口")
    public R<PageResult<FeedbackReply>> selectList(FeedbackReplyDto portinfo) {
        startPage();
        List<FeedbackReply> list = iFeedbackReplyService.selectList(portinfo);
        return toPage(list);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<FeedbackReply> detailsById(@RequestParam("id") Long id) {
        return R.success(iFeedbackReplyService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "反馈信息回复表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<FeedbackReply> insert(@RequestBody @Validated({InsertGroup.class}) FeedbackReply portinfo) {
        portinfo.setCreateTime(LocalDateTime.now());
        portinfo.setCreatorId(getUserId());
        portinfo.setCreator(getUsername());
        return iFeedbackReplyService.insert(portinfo);
    }

    /**
     * 修改接口
     *
     * @param ArchiverePortinfo 删除数据
     * @return 结果
     */
    @Log(title = "反馈信息回复表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<FeedbackReply> update(@RequestBody @Validated({UpdateGroup.class}) FeedbackReply portinfo) {
        portinfo.setUpdateTime(LocalDateTime.now());
        portinfo.setUpdaterId(getUserId());
        portinfo.setUpdater(getUsername());
        return iFeedbackReplyService.update(portinfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "反馈信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iFeedbackReplyService.deleteByIds(ids);
    }
}
