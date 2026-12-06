package com.declare.service;

import com.declare.entity.bo.XhyProjectDeclarationDocTemplateBo;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateNodeBo;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateTypeBo;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 项目申报导出模板关联表 服务类
 * </p>
 *
 * @author
 * @since 2024-12-19
 */
public interface ProjectDeclarationDocTemplateService {

    /**
     * 保存模板
     *
     * @param templateBo 模板对象
     * @return 保存后的模板对象
     */
    Long save(XhyProjectDeclarationDocTemplateBo templateBo);

    /**
     * 保存模板（管理端）：以登录协会为准，并校验申报归属
     *
     * @param shId 登录协会 id
     * @param templateBo 模板对象
     * @return 保存后的模板 id
     */
    Long save(Integer shId, XhyProjectDeclarationDocTemplateBo templateBo);

    /**
     * 更新模板
     *
     * @param templateBo 模板对象
     * @return 保存后的模板对象
     */
    void update(XhyProjectDeclarationDocTemplateBo templateBo);

    /**
     * 更新模板（管理端）：以登录协会为准，并校验模板/申报归属
     *
     * @param shId 登录协会 id
     * @param templateBo 模板对象
     */
    void update(Integer shId, XhyProjectDeclarationDocTemplateBo templateBo);

    /**
     * 根据项目申报id获取模板列表
     *
     * @param declarationId 项目申报id
     * @param type 模板类型
     * @return 模板列表
     */
    List<XhyProjectDeclarationDocTemplateBo> getByDeclarationIdAndType(Long declarationId, Integer type);

    /**
     * 根据项目申报id获取模板列表（管理端）：先校验申报归属
     *
     * @param shId 登录协会 id
     * @param declarationId 项目申报id
     * @param type 模板类型
     * @return 模板列表
     */
    List<XhyProjectDeclarationDocTemplateBo> getByDeclarationIdAndType(Integer shId, Long declarationId, Integer type);


    /**
     * 根据id获取模板
     *
     * @param id 模板id
     * @return 模板
     */
    XhyProjectDeclarationDocTemplateBo getById(Long id, Long projectTypeId);

    List<XhyProjectDeclarationDocTemplateBo> getByIds(List<Long> ids, Long projectTypeId);

    /**
     * 根据id删除模板
     *
     * @param id 模板id
     * @return 是否删除成功
     */
    boolean removeById(Long id);

    /**
     * 根据id删除模板（管理端）：先校验模板归属
     *
     * @param shId 登录协会 id
     * @param id 模板id
     * @return 是否删除成功
     */
    boolean removeById(Integer shId, Long id);

    /**
     * 添加流程节点和模板的关联关系 如已存在则更新
     */
    void addNodeTemplateRelation(XhyProjectDeclarationDocTemplateNodeBo templateNodeBo);

    /**
     * 删除流程节点和模板的关联关系
     */
    boolean removeNodeTemplateRelation(Long nodeId);

    /**
     * 获取节点关联的模板
     */
    Map<Long, XhyProjectDeclarationDocTemplateBo> getByNodeIds(List<Long> nodeIds);

    /**
     * 根据节点id 获取当前节点对应的模板
     */
    XhyProjectDeclarationDocTemplateBo getByNodeId(Long nodeId, Long projectTypeId);

    /**
     * 复制项目申报导出模板，并重建字段/页面/类型/节点映射
     */
    void copy(Integer shId, Long sourceDeclarationId, Long newDeclarationId, Map<Long, Long> fieldIdMap,
              Map<Long, Long> pageIdMap, Map<Long, Long> projectTypeIdMap, Map<Long, Long> nodeIdMap);

}
