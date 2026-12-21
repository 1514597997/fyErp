package fy.erp.common.core.service;

import java.util.List;

public interface BaseService <T> {
    Boolean save(T entity);
    Boolean updateById(T entity);
    Boolean deleteById(T entity);
    T getById(T t, String id);

    List<T> list();
}
