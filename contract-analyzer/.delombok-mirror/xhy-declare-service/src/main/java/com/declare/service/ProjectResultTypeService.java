package com.declare.service;

import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.shy.common.dto.DeclareRecordResultLabelDto;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 项目申报-评选结果类型表 服务类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface ProjectResultTypeService {

    /**
     * 根据申报ID获取评选结果类型列表
     *
     * @param shId 协会ID
     * @param declarationId 申报ID
     * @param nodeId 关联的节点id
     * @return 评选结果类型列表
     */
    List<XhyProjectDeclarationResultTypeBo> getByDeclarationId(Integer shId, Long declarationId, Long nodeId);

    /**
     * 保存评选结果类型
     *
     * @param resultTypeBo 评选结果类型对象
     * @return 是否保存成功
     */
    boolean save(XhyProjectDeclarationResultTypeBo resultTypeBo);

    /**
     * 更新评选结果类型
     *
     * @param resultTypeBo 评选结果类型对象
     * @return 是否更新成功
     */
    boolean updateById(XhyProjectDeclarationResultTypeBo resultTypeBo);

    /**
     * 根据ID删除评选结果类型
     *
     * @param id 评选结果类型ID
     * @return 是否删除成功
     */
    boolean deleteById(Integer shId, Long id);

    /**
     * 初始化默认审批结果类型
     * @return
     */
    void initDefaultType(Integer shId, Long declareId, Long nodeId);


    XhyProjectDeclarationResultTypeBo findById(Long id);

    List<XhyProjectDeclarationResultTypeBo> findByIds(List<Long> ids);

    /**
     * 复制评审结果类型
     * @param sourceDeclareId 复制来源申报id
     * @param newDeclareId 新的申报id
     * @param nodeIdMap 新旧节点id的映射 用于复制关联了节点的评审结果类型
     */
    void copy(Integer shId, Long sourceDeclareId, Long newDeclareId, Map<Long, Long> nodeIdMap);

    /**
     * 获取申报记录关联的评审结果 Map<申报记录id, 结果类型对象>
     * @param recordIds
     * @param nodeId 不指定节点，nodeId 传 null
     * @return
     */
    Map<Long, XhyProjectDeclarationResultTypeBo> getRelResultType(List<Long> recordIds, Long nodeId);

    /**
     * 申报记录评审结果展示名：与列表页 declareResult 一致，优先节点日志，无则回落全局日志
     */
    List<DeclareRecordResultLabelDto> getDeclareResultDisplayNamesByRecordIds(List<Long> recordIds, Long processNodeId);

    Map<Long,String> getByIds(List<Long> resultTypeIds);
}
