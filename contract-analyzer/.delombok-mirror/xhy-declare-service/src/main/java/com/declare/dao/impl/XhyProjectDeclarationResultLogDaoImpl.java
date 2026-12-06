package com.declare.dao.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclarationResultLogDao;
import com.declare.dao.XhyProjectDeclarationResultTypeDao;
import com.declare.entity.bo.XhyProjectDeclarationResultLogBo;
import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclarationResultLog;
import com.declare.mapper.XhyProjectDeclarationResultLogMapper;
import com.shy.common.util.AssertUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评审结果记录 Dao 实现
 */
@Service
public class XhyProjectDeclarationResultLogDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclarationResultLogMapper, XhyProjectDeclarationResultLog, XhyProjectDeclarationResultLogBo>
        implements XhyProjectDeclarationResultLogDao {

    @Autowired
    private XhyProjectDeclarationResultTypeDao resultTypeDao;

    @Override
    public List<XhyProjectDeclarationResultLogBo> getResultLogs(List<Long> recordIds, Long nodeId) {
        if(CollUtil.isEmpty(recordIds)){
            return null;
        }
        LambdaQueryWrapper<XhyProjectDeclarationResultLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyProjectDeclarationResultLog::getRecordId, recordIds);
        if (nodeId == null) {
            wrapper.isNull(XhyProjectDeclarationResultLog::getNodeId);
        } else {
            wrapper.eq(XhyProjectDeclarationResultLog::getNodeId, nodeId);
        }
        List<XhyProjectDeclarationResultLogBo> resultLogBoList = selectList(wrapper);
        //填充审批类型名称
        fillResultTypeName(resultLogBoList);
        return resultLogBoList;
    }

    /**
     * 填充审批类型名称
     */
    private void fillResultTypeName(List<XhyProjectDeclarationResultLogBo> resultLogs){
        if(CollUtil.isEmpty(resultLogs)){
            return;
        }
        List<Long> resultTypeIds = resultLogs.stream().map(XhyProjectDeclarationResultLogBo::getResultTypeId).collect(Collectors.toList());
        Map<Long, String> resultTypeNameMap = resultTypeDao.findByIds(resultTypeIds)
                .stream().collect(Collectors.toMap(XhyProjectDeclarationResultTypeBo::getId, XhyProjectDeclarationResultTypeBo::getName, (a, b) -> a));
        for (XhyProjectDeclarationResultLogBo resultLog : resultLogs) {
            resultLog.setResultTypeName(resultTypeNameMap.get(resultLog.getResultTypeId()));
        }
    }

    @Override
    public boolean setDeclareResult(List<Long> recordIds, Long typeId, Long nodeId) {
        XhyProjectDeclarationResultTypeBo typeBo = resultTypeDao.findById(typeId);
        AssertUtils.error(typeBo == null, "评审结果类型不存在！请检查提交内容");
        //获取已存在的审批结果
        Map<Long, XhyProjectDeclarationResultLogBo> resultLogMap = getResultLogs(recordIds, nodeId)
                .stream().collect(Collectors.toMap(XhyProjectDeclarationResultLogBo::getRecordId, e->e, (a,b)->a));
        //已存在则更新 否则新增
        List<XhyProjectDeclarationResultLogBo> updates = new ArrayList<>();
        List<XhyProjectDeclarationResultLogBo> adds = new ArrayList<>();
        for (Long recordId : recordIds) {
            XhyProjectDeclarationResultLogBo resultLogBo = resultLogMap.get(recordId);
            if(resultLogBo == null){
                resultLogBo = new XhyProjectDeclarationResultLogBo();
                resultLogBo.setShId(typeBo.getShId());
                resultLogBo.setDeclarationId(typeBo.getDeclarationId());
                resultLogBo.setResultTypeId(typeId);
                resultLogBo.setNodeId(nodeId);
                resultLogBo.setRecordId(recordId);
                resultLogBo.create();
                adds.add(resultLogBo);
            }else{
                resultLogBo.setResultTypeId(typeId);
                resultLogBo.update();
                updates.add(resultLogBo);
            }
        }

        if(CollUtil.isNotEmpty(adds)){
            batchInsert(adds);
        }
        if(CollUtil.isNotEmpty(updates)){
            batchUpdate(updates);
        }

        return true;
    }

}

