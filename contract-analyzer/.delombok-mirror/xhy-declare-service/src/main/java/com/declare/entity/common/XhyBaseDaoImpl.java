package com.declare.entity.common;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.ReflectionKit;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.declare.entity.builder.EntityTransPlus;
import com.shy.common.util.CommonUtil;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class XhyBaseDaoImpl<M extends BaseMapper<T>, T, K extends T> extends ServiceImpl<M, T> implements XhyBaseDao<T, K> {

    @Resource
    protected EntityTransPlus entityTransPlus;
    protected Class<K> boClass = this.currentBoClass();

    protected Class<K> currentBoClass() {
        return (Class<K>) ReflectionKit.getSuperClassGenericType(this.getClass(), XhyBaseDaoImpl.class, 2);
    }

    @Override
    public LambdaQueryWrapper<T> getLambdaQueryWrapper() {
        return new LambdaQueryWrapper<>();
    }

    @Override
    public K findById(Serializable id) {
        T t = baseMapper.selectById(id);
        return entityTransPlus.trans(t, boClass);
    }

    @Override
    public K selectLimitOne(LambdaQueryWrapper<T> queryWrapper) {
        queryWrapper.last(" limit 1 ");
        T t = baseMapper.selectOne(queryWrapper);
        return entityTransPlus.trans(t, boClass);
    }

    @Override
    public List<K> findByIds(Collection<? extends Serializable> idList) {
        if (CollUtil.isEmpty(idList)) {
            return Collections.emptyList();
        }
        List<T> list = listByIds(idList);
        return entityTransPlus.listTrans(list, boClass);
    }

    @Override
    public XhyPage<K> selectPage(int page, int size, Wrapper<T> queryWrapper) {
        XhyPage<T> pageInfo = baseMapper.selectPage(new XhyPage<>(page, size), queryWrapper);
        return entityTransPlus.pageTrans(pageInfo, boClass);
    }

    @Override
    public List<K> selectList(Wrapper<T> queryWrapper){
        List<T> list = baseMapper.selectList(queryWrapper);
        return entityTransPlus.listTrans(list, boClass);
    }

    @Override
    public void batchInsert(List<K> list){
        if(CommonUtil.collectionIsNotNull(list)){
            List<T> poList = new ArrayList<>(list);
            saveBatch(poList, 1000);
        }
    }

    @Override
    public void batchUpdate(List<K> list) {
        if(CommonUtil.collectionIsNotNull(list)){
            List<T> poList = new ArrayList<>(list);
            updateBatchById(poList, 1000);
        }
    }

    @Override
    public void batchDelete(List<K> list) {
        if(CommonUtil.collectionIsNotNull(list)){
            List<T> poList = new ArrayList<>(list);
            removeBatchByIds(list, 1000);
        }
    }


}
