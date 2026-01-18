package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.dao.domain.dto.AppealEventParam;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.event.EvenDetailVo;
import io.boot.fast.services.domain.vo.event.EventCountVo;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.boot.fast.services.domain.vo.event.StatisticsEventVo;
import io.boot.fast.services.facade.EventFacade;
import io.boot.fast.services.feign.client.GovAnnouncementClient;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@RestController
@RequestMapping("/business/event")
@Api(tags = "异常管理")
public class EventController extends BaseController {

    @Resource
    private EventFacade eventFacade;

    @Resource
    private ICompanyInfoService iCompanyInfoService;

    @Resource
    private GovAnnouncementClient govAnnouncementClient;

    @Resource
    private ITaskErrorBaseService iTaskErrorBaseService;

    @GetMapping("/count")
    @ApiOperation("异常数量")
    @PreAuthorize("@ss.hasPermi('business:event')")
    public R<EventCountVo> countEvent() {
        return R.success(eventFacade.countEvent());
    }

    @GetMapping("/statistics")
    @ApiOperation("异常统计")
    @PreAuthorize("@ss.hasPermi('business:event')")
    @ApiImplicitParam(name = "dateType", value = "时间维度，0:周,1:月", dataTypeClass = String.class, allowableValues = "0,1", paramType = "query")
    public R<StatisticsEventVo> statisticsEvent(String dateType) {
        return R.success(eventFacade.statisticsEvent(dateType));
    }

    @GetMapping("/list")
    @ApiOperation("异常列表")
    @PreAuthorize("@ss.hasPermi('business:event')")
    public R<PageResult<EventListVo>> listEvent(EventListParam param) {
        startPage();
        return R.success(eventFacade.listEvent(param));
    }

    @GetMapping("/getTaskErrorTextList")
    @ApiOperation("获取异常原因列表去重数据")
    @PreAuthorize("@ss.hasPermi('business:event')")
    public R<List<EventTaskErrorVo>> getTaskErrorTextList() {
        return eventFacade.getTaskErrorTextList();
    }

    @PostMapping("/appeal")
    @ApiOperation("异常申诉")
    @PreAuthorize("@ss.hasPermi('business:event')")
    public R<Boolean> appealEvent(@RequestBody AppealEventParam appealEventParam) {
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        boolean res = eventFacade.appealEvent(appealEventParam.getId(), appealEventParam.getAppealDesc(), appealEventParam.getAttach(), companyInfo.getCompanyName());
        if (res) {
            // 发送消息通知
            String title = "预警审查待审批通知";
            // 查询异常编号
            TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(appealEventParam.getId());
            String content = "收到" + companyInfo.getCompanyName() + "发起的预警审查待审批，异常编号【" + taskErrorBase.getExceptionCode()+"】，请及时处理";
            govAnnouncementClient.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.EVENT_APPEAL.getBusinessType());
        }
        return R.success(res);
    }

    @PostMapping("/appealIds")
    @ApiOperation("批量异常申诉")
    @PreAuthorize("@ss.hasPermi('business:event')")
    public R<Boolean> appealEventIds(@RequestBody AppealEventParam appealEventParam) {
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        List<Long> ids = appealEventParam.getIds();
        if (CollectionUtils.isNotEmpty(ids)) {
            ids.forEach(id -> eventFacade.appealEvent(id, appealEventParam.getAppealDesc(), appealEventParam.getAttach(), companyInfo.getCompanyName()));
        }
        // 发送消息通知
        String title = "异常申诉待审批通知";
        // 查询异常编号
        List<TaskErrorBase> taskErrorBaseList = iTaskErrorBaseService.taskErrorBaseListByIds(ids);
        String codes = taskErrorBaseList.stream()
                .map(TaskErrorBase::getExceptionCode)
                .collect(Collectors.joining(", "));
        String content = "收到" + companyInfo.getCompanyName() + "发起的异常申诉待审批，异常编号【" + codes +"】，请及时处理";
        govAnnouncementClient.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.EVENT_APPEAL.getBusinessType());
        return R.success();
    }


    @GetMapping("/detail")
    @ApiOperation("异常原因详情")
    @PreAuthorize("@ss.hasPermi('business:event')")
    @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<EvenDetailVo> detailEvent(Long id) {
        return R.success(eventFacade.detailEvent(id));
    }

    @GetMapping("/geo")
    @ApiOperation("异常日志轨迹")
    @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<List<CaPoint>> geoEvent(Long id) {
        return R.success(eventFacade.geoEvent(id));
    }


    @PostMapping("/valid")
    @ApiOperation("异常校验")
    @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<?> validEvent(Long id) {
        //todo
        return R.success();
    }

}
