package com.info.entity.common;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

public interface XhyBaseDao<T, K> extends IService<T> {

    K findById(Serializable id);

    K findByIdAndShId(Serializable id, Integer shId);

    void removeByIdAndShId(Serializable id, Integer shId);

    K selectLimitOne(LambdaQueryWrapper<T> queryWrapper);

    List<K> findByIds(Collection<? extends Serializable> idList);

    List<K> findAll();

    List<K> findByIdsAndShId(Collection<? extends Serializable> idList, Integer shId);

    Page<K> selectPage(int page, int size, Wrapper<T> queryWrapper);

    List<K> selectList(Wrapper<T> queryWrapper);

    void batchInsert(List<K> list);

    void batchUpdate(List<K> list);

    void batchDelete(List<K> list);
}
