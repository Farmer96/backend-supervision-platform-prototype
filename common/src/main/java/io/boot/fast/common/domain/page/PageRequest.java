package io.boot.fast.common.domain.page;

import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.sql.SqlUtil;
import com.github.pagehelper.PageHelper;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 分页数据
 *
 * @author admin
 */
@ApiModel("分页对象")
public class PageRequest {
    /**
     * 当前记录起始索引
     */
    @ApiModelProperty(value = "当前记录起始索引", required = true)
    private Integer pageNum;

    /**
     * 每页显示记录数
     */
    @ApiModelProperty(value = "每页显示记录数", required = true)
    private Integer pageSize;

    /**
     * 排序列
     */
    @ApiModelProperty("排序列")
    private String orderByColumn;

    /**
     * 排序的方向desc或者asc
     */
    @ApiModelProperty("排序的方向desc或者asc")
    private String isAsc = "asc";

    /**
     * 分页参数合理化
     */
    @ApiModelProperty("分页参数合理化")
    private Boolean reasonable = true;

    public String getOrderBy() {
        if (StringUtils.isEmpty(orderByColumn)) {
            return "";
        }
        return StringUtils.toUnderScoreCase(orderByColumn) + " " + isAsc;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getOrderByColumn() {
        return orderByColumn;
    }

    public void setOrderByColumn(String orderByColumn) {
        this.orderByColumn = orderByColumn;
    }

    public String getIsAsc() {
        return isAsc;
    }

    public void setIsAsc(String isAsc) {
        if (StringUtils.isNotEmpty(isAsc)) {
            // 兼容前端排序类型
            if ("ascending".equals(isAsc)) {
                isAsc = "asc";
            } else if ("descending".equals(isAsc)) {
                isAsc = "desc";
            }
            this.isAsc = isAsc;
        }
    }

    public Boolean getReasonable() {
        if (StringUtils.isNull(reasonable)) {
            return Boolean.TRUE;
        }
        return reasonable;
    }

    public void setReasonable(Boolean reasonable) {
        this.reasonable = reasonable;
    }

    /**
     * 开启分页
     */
    public void startPage() {
        if (StringUtils.isNotNull(pageNum) && StringUtils.isNotNull(pageSize)) {
            String orderBy = SqlUtil.escapeOrderBySql(this.getOrderBy());
            boolean reason = !StringUtils.isNull(reasonable) && reasonable;
            PageHelper.startPage(pageNum, pageSize, orderBy).setReasonable(reason);
        }
    }

    /**
     * 开启效率保证分页
     * 最大页码：200
     * 每页最大数据：500
     */
    public void startEfficientPage() {
        this.pageNum = this.pageNum == null ? 1 : Math.min(this.pageNum, 200);
        this.pageSize = this.pageSize == null ? 20 : Math.min(this.pageSize, 500);
        String order = SqlUtil.escapeOrderBySql(this.getOrderBy());
        boolean reason = !StringUtils.isNull(reasonable) && reasonable;
        PageHelper.startPage(this.pageNum, this.pageSize, order).setReasonable(reason);
    }

    /**
     * 开启效率保证分页
     * 最大页码：200
     * 每页最大数据：500
     */
    public void startEfficientPage(PageRequest pageRequest) {
        // 设置默认值并应用上限约束
        this.pageNum = calculatePageNum(pageRequest);
        this.pageSize = calculatePageSize(pageRequest);

        // 生成安全的 SQL 排序语句
        String orderBy = StringUtils.isNotBlank(this.getOrderBy())
                ? SqlUtil.escapeOrderBySql(this.getOrderBy())
                : "";

        // 启动分页（默认启用合理化）
        boolean reasonable = this.reasonable != null && this.reasonable;
        PageHelper.startPage(this.pageNum, this.pageSize, orderBy).setReasonable(reasonable);
    }

    private int calculatePageNum(PageRequest request) {
        int num = (request != null && request.getPageNum() != null)
                ? request.getPageNum()
                : (this.pageNum != null ? this.pageNum : 1);
        return Math.min(Math.max(num, 1), 200); // 确保在1-200之间
    }

    private int calculatePageSize(PageRequest request) {
        int size = (request != null && request.getPageSize() != null)
                ? request.getPageSize()
                : (this.pageSize != null ? this.pageSize :
                (request != null ? 10 : 20)); // 区分空请求的默认值
        return Math.min(Math.max(size, 1), 500); // 确保在1-500之间
    }
}
