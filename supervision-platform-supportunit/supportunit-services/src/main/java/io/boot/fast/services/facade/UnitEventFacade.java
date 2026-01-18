package io.boot.fast.services.facade;


import io.boot.fast.api.government.TaskErrorBaseApi;
import io.boot.fast.api.government.model.TaskErrorBaseAppealBody;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.EventAppealStatus;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.vo.event.EventListVo;
import io.boot.fast.services.feign.client.TaskErrorBaseExchangeSupClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.ITaskErrorBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author qq
 */
@Slf4j
@Service
public class UnitEventFacade {

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Resource
    private TaskErrorBaseExchangeSupClient taskErrorBaseExchangeSupClient;



    /**
     * 异常详情
     */
    public PageResult<EventListVo> listEvent(EventListParam param) {
        List<EventListDto> list = taskErrorBaseService.listEvent(param);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        Map<String, String> dataTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
        Map<String, String> reportStatusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_REPORT_STATUS);
        Map<String, String> statusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_STATUS);
        Map<String, String> appealMap = DictHelper.getDictMap(DictTypeConstants.EVENT_APPEAL_STATUS);
        Map<String, String> errorTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_LOG_ERROR_TYPE);
        list.sort(Comparator.comparing(
                EventListDto::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return PageResult.of(list, x -> {
            EventListVo vo = new EventListVo();
            BeanUtils.copyProperties(x,vo);
            vo.setId(x.getId());
            vo.setTaskName(x.getTaskName());
            vo.setTaskCode(x.getTaskCode());
            vo.setTaskType(x.getTaskType());
            vo.setTaskTypeText(taskTypeMap.get(x.getTaskType()));
            vo.setBusinessType(x.getBusinessType());
            vo.setBusinessTypeText(businessTypeMap.get(x.getBusinessType()));
            vo.setVin(x.getVin());
            vo.setDataType(x.getDataType());
            vo.setDataTypeText(dataTypeMap.get(x.getDataType()));
            vo.setCreateTime(x.getCreateTime());
            vo.setReportStatus(x.getReportStatus());
            vo.setReportStatusText(reportStatusMap.get(x.getReportStatus()));
            vo.setStatus(x.getStatus());
            vo.setStatusText(statusMap.get(x.getStatus()));
            String errorCode = x.getErrorCode();
            vo.setErrorCode(errorCode);
            vo.setErrorText(x.getErrorText());
            if (null != errorCode && errorCode.length() > 2) {
                String[] strList1 = errorCode.split(",");
                List<String> templist1 = new ArrayList<>();
                if (strList1.length < 1) {
                    templist1.add(errorCode);
                } else {
                    Collections.addAll(templist1, strList1);
                }
                StringBuilder strErrorText = new StringBuilder();
                StringBuilder strErrorCode = new StringBuilder();
                for (String str : templist1) {
                    if (null == str) continue;
                    if (str.isEmpty()) continue;
                    String strTempCode = str.substring(0, 2);
                    String strError = errorTypeMap.get(strTempCode);
                    if (null != strError) {
                        if (strErrorText.length() > 1) {
                            strErrorText.append(",");
                            strErrorText.append(strError);
                            strErrorCode.append(",");
                        } else {
                            strErrorText.append(strError);
                        }
                        strErrorCode.append(strTempCode);
                    }
                }
                vo.setErrorTypeCode(strErrorCode.toString());
                vo.setErrorTypeText(strErrorText.toString());
            }
            vo.setAppealStatus(x.getAppealStatus());
            vo.setAppealStatusText(appealMap.get(x.getAppealStatus()));
            return vo;
        });

    }
    /**
     * 异常申诉
     */
    public Boolean appealEvent(Long id, String appealDesc) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.getById(id);
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("日志不存在");
        }
        if (EventAppealStatus.SUBMIT.getCode().equals(taskErrorBase.getAppealStatus())) {
            throw new BusinessException("日志已提交申诉");
        }
        if (EventAppealStatus.SUCCEED.getCode().equals(taskErrorBase.getAppealStatus())) {
            throw new BusinessException("日志已申诉");
        }
        R<Boolean> appeal = taskErrorBaseExchangeSupClient.appeal(
                new TaskErrorBaseAppealBody(id.toString(), appealDesc, taskErrorBase.getAttach(), taskErrorBase.getTaskSonCode()));
        if (appeal.isSuccess()) {
            taskErrorBase.setAppealDesc(appealDesc);
            taskErrorBase.setAppealTime(LocalDateTime.now());
            taskErrorBase.setAppealStatus(EventAppealStatus.SUBMIT.getCode());
            return taskErrorBaseService.updateById(taskErrorBase);
        }
        return false;
    }

    public List<EventListVo> getList(EventListParam param) {
        List<EventListDto> list = taskErrorBaseService.listEvent(param);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        Map<String, String> dataTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
        Map<String, String> reportStatusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_REPORT_STATUS);
        Map<String, String> statusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_STATUS);
        Map<String, String> appealMap = DictHelper.getDictMap(DictTypeConstants.EVENT_APPEAL_STATUS);
        Map<String, String> errorTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_LOG_ERROR_TYPE);
        list.sort(Comparator.comparing(
                EventListDto::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        List<EventListVo> eventListVos = new ArrayList<>();
        list.forEach(x -> {
            EventListVo vo = new EventListVo();
            vo.setId(x.getId());
            vo.setTaskName(x.getTaskName());
            vo.setTaskCode(x.getTaskCode());
            vo.setTaskType(x.getTaskType());
            vo.setTaskTypeText(taskTypeMap.get(x.getTaskType()));
            vo.setBusinessType(x.getBusinessType());
            vo.setBusinessTypeText(businessTypeMap.get(x.getBusinessType()));
            vo.setVin(x.getVin());
            vo.setDataType(x.getDataType());
            vo.setDataTypeText(dataTypeMap.get(x.getDataType()));
            vo.setCreateTime(x.getCreateTime());
            vo.setReportStatus(x.getReportStatus());
            vo.setReportStatusText(reportStatusMap.get(x.getReportStatus()));
            vo.setStatus(x.getStatus());
            vo.setStatusText(statusMap.get(x.getStatus()));
            String errorCode = x.getErrorCode();
            vo.setErrorCode(errorCode);
            vo.setErrorText(x.getErrorText());
            if (null != errorCode && errorCode.length() > 2) {
                String[] strList1 = errorCode.split(",");
                List<String> templist1 = new ArrayList<>();
                if (strList1.length < 1) {
                    templist1.add(errorCode);
                } else {
                    Collections.addAll(templist1, strList1);
                }
                StringBuilder strErrorText = new StringBuilder();
                StringBuilder strErrorCode = new StringBuilder();
                for (String str : templist1) {
                    if (null == str) continue;
                    if (str.isEmpty()) continue;
                    String strTempCode = str.substring(0, 2);
                    String strError = errorTypeMap.get(strTempCode);
                    if (null != strError) {
                        if (strErrorText.length() > 1) {
                            strErrorText.append(",");
                            strErrorText.append(strError);
                            strErrorCode.append(",");
                        } else {
                            strErrorText.append(strError);
                        }
                        strErrorCode.append(strTempCode);
                    }
                }
                vo.setErrorTypeCode(strErrorCode.toString());
                vo.setErrorTypeText(strErrorText.toString());
            }
            vo.setAppealStatus(x.getAppealStatus());
            vo.setAppealStatusText(appealMap.get(x.getAppealStatus()));
            eventListVos.add(vo);
        });
        return eventListVos;
    }


}
