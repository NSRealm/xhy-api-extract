package com.declare.service;

import com.declare.entity.bo.*;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月22日 12:00:00
 */
public interface ProjectTypeService {

    /**
     * 项目类型列表
     * @return
     */
    List<XhyProjectDeclarationTypeBo> getProjectType(Integer shId, Long declareId);

    /**
     * 前台项目类型列表
     * 新申报仅返回已上线类型；编辑记录时额外保留当前记录所属类型
     */
    List<XhyProjectDeclarationTypeBo> getProjectType(Integer shId, Long declareId, Long recordId);

    /**
     * 增加项目类型
     * @return
     */
    Long addType(XhyProjectDeclarationTypeBo projectTypeBo);

    /**
     * 初始化默认项目类型
     * @return
     */
    Long initDefaultType(XhyProjectDeclarationBo declaration);

    /**
     * 更新项目类型
     * @return
     */
    boolean update(XhyProjectDeclarationTypeBo projectTypeBo);

    /**
     * 删除项目类型
     * @return
     */
    boolean delete(Integer shId, Long typeId);

    /**
     * 专家评审单独表单操作
     */
    void formEnable(XhyProjectProcessFormBo processFormBo);

    Long getFormId(Integer shId, Long declareId, Long processNode, Long projectType, boolean needNodeForm);

    List<XhyProjectProcessFormBo> getProcessFormByDeclareIdAndNode(Integer shId, Long declareId, Long processNode);

    void formDisable(XhyProjectProcessFormBo processFormBo);

    /**
     * 表单页类型分页操作
     */
    void pageSplitByTypeEnable(Long declareId, Long pageId);

    void pageSplitByTypeDisable(Long declareId, Long pageId);

    /**
     * 复制申报类型 和表单页的关联关系
     * @param sourceDeclareId 来源申报id
     * @param newDeclareId 新申报id
     * @param pageIdMap 新旧表单页关联关系
     */
    Map<Long, Long> copy(Integer shId, Long sourceDeclareId, Long newDeclareId, Map<Long, Long> pageIdMap);


    /**
     * 更改申报类型
     * @param typeId 申报类型id
     * @param recordId 申报记录id
     * @return
     */
    boolean changeType(Integer shId, Long typeId, Long recordId);

}
