package io.boot.fast.common.constant;

/**
 * @author qq
 */
public class ConfigConstants {

    /**
     * 政府大屏平台资源统计间隔
     */
    public static final String GOVERNMENT_DASHBOARD_RESOURCE_DURATION = "government:dashboard:duration:resource";
    /**
     * 政府大屏统计概览统计间隔
     */
    public static final String GOVERNMENT_DASHBOARD_OVERVIEW_DURATION = "government:dashboard:duration:overview";
    /**
     * 政府大屏待办事项统计间隔
     */
    public static final String GOVERNMENT_DASHBOARD_TODO_DURATION = "government:dashboard:duration:todo";
    /**
     * 政府大屏事件列表统计间隔
     */
    public static final String GOVERNMENT_DASHBOARD_EVENT_DURATION = "government:dashboard:duration:event";
    /**
     * 政府大屏监管统计年份
     */
    public static final String GOVERNMENT_DASHBOARD_SUPERVISION_YEAR = "government:dashboard:supervisionYear";
    /**
     * 政府大屏围栏列表统计间隔
     */
    @Deprecated
    public static final String GOVERNMENT_DASHBOARD_FENCE_DURATION = "government:dashboard:duration:fence";
    /**
     * 政府大屏车辆列表统计间隔
     */
    public static final String GOVERNMENT_DASHBOARD_CAR_DURATION = "government:dashboard:duration:car";
    /**
     * 车辆采集最大空闲时间（分，即超过这个时间段没有上报日志即为空闲）
     */
    public static final String CAR_WORK_MAX_IDLE_MINUTE = "car:work:maxIdleMinute";
    /**
     * 严格控制终端采集日志
     */
    public static final String ENDPOINT_STRICT_RECORD = "endpoint:strictRecord";

}
