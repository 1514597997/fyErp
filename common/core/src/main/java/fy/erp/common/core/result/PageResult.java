package fy.erp.common.core.result;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页结果
 * @param records 数据列表
 * @param total 总页数
 * @param current 当前页
 * @param size 页大小
 * @param <T> 数据类型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record PageResult<T>(List<T> records, long total, long current, long size) implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 总页数
     * @return 总页数
     */
    public long totalPage() {
        return size == 0 ? 0 : (total + size - 1) / size;
    }

    /**
     * 是否有下一页
     * @return 是否有下一页
     */
    public boolean hasNextPage() {
        return current < totalPage();
    }

    /**
     * 是否有上一页
     * @return 是否有上一页
     */
    public boolean hasPreviousPage() {
        return current > 1;
    }

    public static <T> PageResult<T> of(List<T> records, long total, long current, long size) {
        return new PageResult<>(
                records == null ? List.of() : records,
                Math.max(total, 0),
                Math.max(current, 1),
                Math.max(size, 1)
        );
    }


}
