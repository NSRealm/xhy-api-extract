package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclareRecordCompanyDao;
import com.declare.entity.bo.XhyProjectDeclareRecordCompanyBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclareRecordCompany;
import com.declare.mapper.XhyProjectDeclareRecordCompanyMapper;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CallerStackUtil;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author
 * @since 2024-02-22
 */
@Service
public class XhyProjectDeclareRecordCompanyDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclareRecordCompanyMapper, XhyProjectDeclareRecordCompany, XhyProjectDeclareRecordCompanyBo> implements XhyProjectDeclareRecordCompanyDao {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XhyProjectDeclareRecordCompanyDaoImpl.class);

    @Override
    public List<XhyProjectDeclareRecordCompanyBo> findByFormAnswer(Long recordId, int answerType) {
        LambdaQueryWrapper<XhyProjectDeclareRecordCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecordCompany::getRecordId, recordId).eq(XhyProjectDeclareRecordCompany::getAnswerType, answerType);
        return this.selectList(wrapper);
    }

    @Override
    public Map<Long, List<XhyProjectDeclareRecordCompanyBo>> findByRecordIds(List<Long> recordIds, int answerType) {
        LambdaQueryWrapper<XhyProjectDeclareRecordCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyProjectDeclareRecordCompany::getRecordId, recordIds).eq(XhyProjectDeclareRecordCompany::getAnswerType, answerType);
        List<XhyProjectDeclareRecordCompanyBo> recordCompanyBos = this.selectList(wrapper);
        return recordCompanyBos.stream().collect(Collectors.groupingBy(XhyProjectDeclareRecordCompanyBo::getRecordId));
    }

    @Override
    public void deleteRecordCompany(Integer shId, Long recordId) {
        LambdaQueryWrapper<XhyProjectDeclareRecordCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecordCompany::getRecordId, recordId).eq(XhyProjectDeclareRecordCompany::getShId, shId);
        this.remove(wrapper);
    }

    @Override
    public Map<Long, String> getNameMapByRecordIds(Integer shId, List<Long> recordIds) {
        List<XhyProjectDeclareRecordCompanyBo> companies = BatchExecutor.batch(log, recordIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            LambdaQueryWrapper<XhyProjectDeclareRecordCompany> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(XhyProjectDeclareRecordCompany::getRecordId, batch).eq(XhyProjectDeclareRecordCompany::getShId, shId);
            wrapper.orderByAsc(XhyProjectDeclareRecordCompany::getSortOrder);
            return this.selectList(wrapper);
        });
        return companies.stream().collect(Collectors.groupingBy(XhyProjectDeclareRecordCompany::getRecordId, Collectors.mapping(XhyProjectDeclareRecordCompany::getCompanyName, Collectors.joining(","))));
    }

    @Override
    public Map<Long, String> getFirstNameMapByRecordIds(Integer shId, List<Long> recordIds) {
        List<XhyProjectDeclareRecordCompanyBo> companies = BatchExecutor.batch(log, recordIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            LambdaQueryWrapper<XhyProjectDeclareRecordCompany> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(XhyProjectDeclareRecordCompany::getRecordId, batch).eq(XhyProjectDeclareRecordCompany::getShId, shId);
            wrapper.orderByAsc(XhyProjectDeclareRecordCompany::getSortOrder);
            return this.selectList(wrapper);
        });
        // 查询已按 sort_order 升序；重复记录保留首项，保持原“每条记录取第一单位”的业务语义。
        return companies.stream().collect(Collectors.toMap(XhyProjectDeclareRecordCompany::getRecordId, XhyProjectDeclareRecordCompany::getCompanyName, (a, b) -> a));
    }

    @Override
    public void updateCompanyName(Long recordId, Long answerId, String companyName) {
        LambdaQueryWrapper<XhyProjectDeclareRecordCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecordCompany::getRecordId, recordId).eq(XhyProjectDeclareRecordCompany::getFormAnswerId, answerId);
        XhyProjectDeclareRecordCompany recordCompany = new XhyProjectDeclareRecordCompany();
        recordCompany.setCompanyName(companyName);
        update(recordCompany, wrapper);
    }

    @Override
    public List<Long> findRecordIdsByCompanyKeyword(Integer shId, String keyword) {
        LambdaQueryWrapper<XhyProjectDeclareRecordCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecordCompany::getShId, shId).like(XhyProjectDeclareRecordCompany::getCompanyName, keyword).eq(XhyProjectDeclareRecordCompany::getAnswerType, 1);
        wrapper.select(XhyProjectDeclareRecordCompany::getRecordId);
        return this.selectList(wrapper).stream().map(XhyProjectDeclareRecordCompany::getRecordId).distinct().collect(Collectors.toList());
    }
}
