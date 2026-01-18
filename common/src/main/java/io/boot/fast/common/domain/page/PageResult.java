package io.boot.fast.common.domain.page;

import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author qq on 2022/1/4
 */
@Data
@ApiModel("分页结果")
@NoArgsConstructor
public class PageResult<T> {
    @ApiModelProperty("数据总数")
    private long totalRows;
    @ApiModelProperty("分页总数")
    private int totalPages;
    @ApiModelProperty("当前页码")
    private int pageNum;
    @ApiModelProperty("每页条数")
    private int pageSize;
    @ApiModelProperty("数据")
    private List<T> list;

    public PageResult(PageInfo<T> pageInfo) {
        this.totalRows = pageInfo.getTotal();
        this.totalPages = pageInfo.getPages();
        this.pageNum = pageInfo.getPageNum();
        this.pageSize = pageInfo.getPageSize();
        this.list = pageInfo.getList();
    }

    public <E> PageResult(PageInfo<E> pageInfo, Function<E, T> function) {
        this.totalRows = pageInfo.getTotal();
        this.totalPages = pageInfo.getPages();
        this.pageNum = pageInfo.getPageNum();
        this.pageSize = pageInfo.getPageSize();
        this.list = pageInfo.getList().stream().map(function).collect(Collectors.toList());
    }

    public PageResult(List<T> list) {
        this(new PageInfo<>(list));
    }

    public static <T> PageResult<T> empty(List<?> list) {
        PageInfo<?> pageInfo = new PageInfo<>(list);
        PageResult<T> tPageResult = new PageResult<>();
        tPageResult.setPageNum(pageInfo.getPageNum());
        tPageResult.setPageSize(pageInfo.getPageSize());
        tPageResult.setTotalRows(pageInfo.getTotal());
        tPageResult.setTotalPages(pageInfo.getPages());
        tPageResult.setList(new ArrayList<>());
        return tPageResult;
    }

    public static <T> PageResult<T> of(List<T> list) {
        return new PageResult<>(new PageInfo<>(list));
    }

    public static <E, T> PageResult<T> of(List<E> list, Function<E, T> function) {
        return new PageResult<>(new PageInfo<>(list), function);
    }
}
