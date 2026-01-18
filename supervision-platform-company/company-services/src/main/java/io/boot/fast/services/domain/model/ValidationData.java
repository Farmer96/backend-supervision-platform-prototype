package io.boot.fast.services.domain.model;

import io.boot.fast.dao.domain.entity.CarInfo;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.entity.TaskInfo;
import lombok.Data;

@Data
public class ValidationData {
    private CompanyInfo companyInfo;
    private CarInfo carInfo;
    private ElectronicFence electronicFence;
    private TaskInfo taskInfo;
}
