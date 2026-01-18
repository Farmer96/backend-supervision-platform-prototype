package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.AddTaskFileReq;
import io.boot.fast.dao.domain.entity.TaskFile;

import java.util.List;

/**
 * 任务文件接口
 */
public interface ITaskFileService extends IService<TaskFile> {

    List<TaskFile> getTaskFileByTaskId(Long taskId,Long complayid);

    List<TaskFile> getTaskFileByTaskCode(String taskCode,Long complayid);

    void deleteByTaskId(Long taskId);

    /**
     * 批量保存和更新任务文件表数据
     *
     * @param taskId       围栏编码
     * @param taskFileList 需要保存的任务文件表
     * @return
     */
    void insertAndUpdate(Long taskId, String taskCode, List<AddTaskFileReq> taskFileList);
}
