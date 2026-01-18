package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.dto.AddTaskFileDto;
import io.boot.fast.dao.domain.entity.TaskFile;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;

/**
 * 任务文件接口
 */
public interface ITaskFileService extends IService<TaskFile> {

    List<TaskFile> getTaskFileByTaskId(Long taskId);

    void deleteByTaskId(Long taskId);

    /**
     * 批量保存和更新任务文件表数据
     *
     * @param taskid       围栏id
     * @param taskCode     围栏编码
     * @param taskFileList 需要保存的任务文件表
     * @param loginUser    当前操作人
     * @return
     */
    void insertAndUpdate(Long taskid, String taskCode, List<AddTaskFileDto> taskFileList, LoginUser loginUser);
}
