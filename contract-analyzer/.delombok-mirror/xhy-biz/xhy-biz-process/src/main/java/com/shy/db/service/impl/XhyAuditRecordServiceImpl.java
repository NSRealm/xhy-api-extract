package com.shy.db.service.impl;

import com.shy.db.dao.XhyAuditRecordMapper;
import com.shy.db.entity.XhyAuditRecord;
import com.shy.db.service.XhyAuditRecordService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Collections;
import java.util.List;

@Service
public class XhyAuditRecordServiceImpl implements XhyAuditRecordService {

    @Autowired
    private XhyAuditRecordMapper auditRecordMapper;

    /**
     * 获取协会及其分会所有待审核的文章数
     */
    @Override
    public Integer getNoAuditNum(Integer shId, int subjectType) {
        ZPExample example = new ZPExample(XhyAuditRecord.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("auditStatus", 0).andEqualTo("subjectType", subjectType);
        return auditRecordMapper.selectCountByExample(example);
    }

    @Override
    public XhyAuditRecord getById(Long auditId) {
        ZPExample example = new ZPExample(XhyAuditRecord.class);
        example.and().andEqualTo("id", auditId).andEqualTo("deleted", 0);
        return auditRecordMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyAuditRecord> getAuditRecords(Integer shId, Integer subjectType, Integer auditStatus) {
        ZPExample example = new ZPExample(XhyAuditRecord.class);
        // 集中处理审核
        Example.Criteria criteria = example.or()
                .andEqualTo("shId", shId)
                .andEqualTo("subjectType", subjectType)
                .andEqualTo("deleted", 0);

        // 过滤条件
        if (auditStatus != null) {
            criteria.andEqualTo("auditStatus", auditStatus);
        }

        example.setOrderByClause("create_time desc");
        return auditRecordMapper.selectByExample(example);
    }

    @Override
    public XhyAuditRecord getLatestAuditRecord(Integer shId, Long subjectId, Integer subjectType) {
        ZPExample example = new ZPExample(XhyAuditRecord.class);
        // 集中处理审核
        example.or().andEqualTo("shId", shId)
                .andEqualTo("subjectId", subjectId)
                .andEqualTo("subjectType", subjectType)
                .andEqualTo("deleted", 0);

        example.setOrderByClause("create_time desc");
        return auditRecordMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyAuditRecord> getByIds(List<Long> auditIds) {
        ZPExample example = new ZPExample(XhyAuditRecord.class);
        example.or().andIn("id", auditIds).andEqualTo("deleted", 0);
        return auditRecordMapper.selectByExample(example);
    }
}
