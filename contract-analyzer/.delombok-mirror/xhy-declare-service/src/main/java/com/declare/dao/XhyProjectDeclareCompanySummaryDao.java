package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclareCompanySummaryBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclareCompanySummary;

import java.util.List;

/**
 * <p>
 * 项目申报单位审核盖章汇总表提交记录 数据访问
 * </p>
 *
 * @since 2026-11-25
 */
public interface XhyProjectDeclareCompanySummaryDao extends XhyBaseDao<XhyProjectDeclareCompanySummary, XhyProjectDeclareCompanySummaryBo> {

    /**
     * 按「申报主题 + 节点 + 单位」取唯一的一条提交记录
     *
     * @param shId          协会id
     * @param declarationId 项目申报id
     * @param nodeId        流程节点id
     * @param companyId     审核单位id
     * @return 提交记录，未提交时返回 null
     */
    XhyProjectDeclareCompanySummaryBo getByNodeAndCompany(Integer shId, Long declarationId, Long nodeId, Long companyId);

    /**
     * 按「申报主题 + 节点」批量取提交记录，供看板一次关联多单位
     *
     * @param shId          协会id
     * @param declarationId 项目申报id
     * @param nodeId        流程节点id
     * @param companyIds    单位id集合，为空时取该节点全部
     * @return 提交记录列表
     */
    List<XhyProjectDeclareCompanySummaryBo> findByNodeAndCompanies(Integer shId, Long declarationId, Long nodeId,
                                                                   List<Long> companyIds);

    /**
     * 按「申报主题 + 多个节点 + 单位」批量取提交记录，供 MMS 多环节配置一次查出
     *
     * @param shId          协会id
     * @param declarationId 项目申报id
     * @param nodeIds       流程节点id集合
     * @param companyId     审核单位id
     * @return 提交记录列表
     */
    List<XhyProjectDeclareCompanySummaryBo> findByNodesAndCompany(Integer shId, Long declarationId, List<Long> nodeIds,
                                                                  Long companyId);

}
