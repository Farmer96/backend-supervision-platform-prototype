package io.boot.fast.common.utils;

import io.boot.fast.common.domain.page.PageResult;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PageResultUtils {

    public static <T, R> PageResult<R> convertPageResult(PageResult<T> sourcePage, List<R> convertedList) {
        PageResult<R> result = new PageResult<>();
        result.setList(convertedList);
        result.setTotalRows(sourcePage.getTotalRows());
        result.setTotalPages(sourcePage.getTotalPages());
        result.setPageNum(sourcePage.getPageNum());
        result.setPageSize(sourcePage.getPageSize());
        return result;
    }

    public static <T, R> PageResult<R> convertPageResult(PageResult<T> sourcePage, Function<T, R> converter) {
        List<R> convertedList = sourcePage.getList().stream()
                .map(converter)
                .collect(Collectors.toList());
        return convertPageResult(sourcePage, convertedList);
    }
}