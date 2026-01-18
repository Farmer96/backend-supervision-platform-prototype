package io.boot.fast.common.domain.page;

import io.boot.fast.common.utils.ServletUtils;

/**
 * 表格数据处理
 *
 * @author admin
 */
public class PageSupport {
    /**
     * 当前记录起始索引
     */
    public static final String PAGE_NUM = "pageNum";

    /**
     * 每页显示记录数
     */
    public static final String PAGE_SIZE = "pageSize";

    /**
     * 排序列
     */
    public static final String ORDER_BY_COLUMN = "orderByColumn";

    /**
     * 排序的方向 "desc" 或者 "asc".
     */
    public static final String IS_ASC = "isAsc";

    /**
     * 分页参数合理化
     */
    public static final String REASONABLE = "reasonable";

    /**
     * 封装分页对象
     */
    public static PageRequest getPageRequest() {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageNum(ServletUtils.getParameterToInt(PAGE_NUM));
        pageRequest.setPageSize(ServletUtils.getParameterToInt(PAGE_SIZE));
        pageRequest.setOrderByColumn(ServletUtils.getParameter(ORDER_BY_COLUMN));
        pageRequest.setIsAsc(ServletUtils.getParameter(IS_ASC));
        pageRequest.setReasonable(ServletUtils.getParameterToBool(REASONABLE));
        return pageRequest;
    }

    public static PageRequest buildPageRequest() {
        return getPageRequest();
    }
}
