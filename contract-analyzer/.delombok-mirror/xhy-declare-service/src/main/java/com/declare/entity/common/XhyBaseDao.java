package com.declare.entity.common;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

public interface XhyBaseDao<T, K> extends IService<T> {

    LambdaQueryWrapper<T> getLambdaQueryWrapper();

    K findById(Serializable id);

    K selectLimitOne(LambdaQueryWrapper<T> queryWrapper);

    List<K> findByIds(Collection<? extends Serializable> idList);

    XhyPage<K> selectPage(int page, int size, Wrapper<T> queryWrapper);

    List<K> selectList(Wrapper<T> queryWrapper);

    void batchInsert(List<K> list);

    void batchUpdate(List<K> list);

    void batchDelete(List<K> list);
}
