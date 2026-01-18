package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_ERROR_CODE, typeName = "异常编码")
public enum TaskErrorCode implements EnumDict{
    TASK_ERROR1("C2", "地理围栏越界"),
    TASK_ERROR2("C1", "非法测绘采集"),
    TASK_ERROR3("C8", "坐标偏转违规"),
    TASK_ERROR4("C4", "设备参数篡改"),
    TASK_ERROR5("C3", "非必要性采集"),
    TASK_ERROR6("SH2", "共享粒度失控"),
    TASK_ERROR7("U2", "数据滥用"),
    TASK_ERROR8("C6", "时间窗口违规采集"),
    TASK_ERROR9("C11", "采集状态异常"),
    TASK_ERROR10("T6", "数据传输时间超时"),
    TASK_ERROR11("C5", "多设备绑定冲突"), //地信判断
    TASK_ERROR12("SH1", "第三方资质失效"),  //没有采集日志
    TASK_ERROR13("C10", "日志不全"), //没有采集日志
    TASK_ERROR14("E10", "异常处理超期"),
    TASK_ERROR15("E11", "同一异常多次整改"),
    TASK_ERROR16("E5", "超范围内容出境"),
    TASK_ERROR17("E2", "坐标系统规避"),
    TASK_ERROR18("E1", "隐蔽信道传输"),
    TASK_ERROR19("E6", "目的错配出境"),
    TASK_ERROR20("E3", "多跳规避"),
    TASK_ERROR21("E4", "非法主体传输"),
    TASK_ERROR22("S1", "境外镜像副本"),
    TASK_ERROR23("U3", "行为画像合成"),
    TASK_ERROR24("S3", "存储介质失效"),
    TASK_ERROR25("company_tech", "企业技术"),
    TASK_ERROR26("report", "结果上报"),
    TASK_ERROR27("AE1", "异常事件"),
    TASK_ERROR28("standard_relation", "标准制定"),

    ;

    private final String code;
    private final String text;

    TaskErrorCode(String code, String text) {
        this.code = code;
        this.text = text;
    }

    @Override
    public String getDictCode() {
        return this.code;
    }

    @Override
    public String getDictLabel() {
        return this.text;
    }
}
