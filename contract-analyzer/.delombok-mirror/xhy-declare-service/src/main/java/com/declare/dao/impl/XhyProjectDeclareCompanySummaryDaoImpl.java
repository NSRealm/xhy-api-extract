package com.declare.dao.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclareCompanySummaryDao;
import com.declare.entity.bo.XhyProjectDeclareCompanySummaryBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclareCompanySummary;
import com.declare.mapper.XhyProjectDeclareCompanySummaryMapper;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 项目申报单位审核盖章汇总表提交记录 数据访问实现
 * </p>
 *
 * @since 2026-11-25
 */
@Service
public class XhyProjectDeclareCompanySummaryDaoImpl
        extends XhyBaseDaoImpl<XhyProjectDeclareCompanySummaryMapper, XhyProjectDeclareCompanySummary, XhyProjectDeclareCompanySummaryBo>
        implements XhyProjectDeclareCompanySummaryDao {

    @Override
    public XhyProjectDeclareCompanySummaryBo getByNodeAndCompany(Integer shId, Long declarationId, Long nodeId, Long companyId) {
        LambdaQueryWrapper<XhyProjectDeclareCompanySummary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareCompanySummary::getShId, shId)
                .eq(XhyProjectDeclareCompanySummary::getDeclarationId, declarationId)
                .eq(XhyProjectDeclareCompanySummary::getNodeId, nodeId)
                .eq(XhyProjectDeclareCompanySummary::getCompanyId, companyId);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public List<XhyProjectDeclareCompanySummaryBo> findByNodeAndCompanies(Integer shId, Long declarationId, Long nodeId,
                                                                          List<Long> companyIds) {
        LambdaQueryWrapper<XhyProjectDeclareCompanySummary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareCompanySummary::getShId, shId)
                .eq(XhyProjectDeclareCompanySummary::getDeclarationId, declarationId)
                .eq(XhyProjectDeclareCompanySummary::getNodeId, nodeId);
        if (CollUtil.isNotEmpty(companyIds)) {
            wrapper.in(XhyProjectDeclareCompanySummary::getCompanyId, companyIds);
        }
        if (CollUtil.isEmpty(companyIds) && companyIds != null) {
            // 显式传空集合表示「没有任何单位命中」，避免退化成查全节点
            return Collections.emptyList();
        }
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyProjectDeclareCompanySummaryBo> findByNodesAndCompany(Integer shId, Long declarationId, List<Long> nodeIds,
                                                                         Long companyId) {
        if (CollUtil.isEmpty(nodeIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyProjectDeclareCompanySummary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareCompanySummary::getShId, shId)
                .eq(XhyProjectDeclareCompanySummary::getDeclarationId, declarationId)
                .in(XhyProjectDeclareCompanySummary::getNodeId, nodeIds)
                .eq(XhyProjectDeclareCompanySummary::getCompanyId, companyId);
        return this.selectList(wrapper);
    }

}
