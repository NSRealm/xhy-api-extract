package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectDeclarationDocTemplateDao;
import com.declare.dao.XhyProjectDeclarationDocTemplateNodeDao;
import com.declare.dao.XhyProjectDeclarationDocTemplateTypeDao;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateBo;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateNodeBo;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateTypeBo;
import com.declare.entity.po.XhyProjectDeclaration;
import com.declare.service.ProjectDeclarationDocTemplateService;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.FormTemplateCopyUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 项目申报导出模板关联表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-12-19
 */
@Service
public class ProjectDeclarationDocTemplateServiceImpl implements ProjectDeclarationDocTemplateService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProjectDeclarationDocTemplateServiceImpl.class);
    @Resource
    private XhyProjectDeclarationDocTemplateDao docTemplateDao;
    @Resource
    private XhyProjectDeclarationDocTemplateTypeDao docTemplateTypeDao;
    @Resource
    private XhyProjectDeclarationDocTemplateNodeDao docTemplateNodeDao;
    @Resource
    private XhyProjectDeclarationDao projectDeclarationDao;
    @Resource
    private COSClientUtils cosClientUtils;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long save(XhyProjectDeclarationDocTemplateBo templateBo) {
        //保存模板基础信息
        templateBo.create();
        docTemplateDao.save(templateBo);
        //保存模板和申报类型的关联信息
        if (CollUtil.isNotEmpty(templateBo.getTemplateTypeBoList())) {
            batchUpsertTemplateType(templateBo);
        }
        return templateBo.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long save(Integer shId, XhyProjectDeclarationDocTemplateBo templateBo) {
        AssertUtils.error(shId == null || shId <= 0, "登录信息异常，请重新登录！");
        // 管理端保存以登录协会为准，申报必须属于当前协会
        assertDeclarationInShId(shId, templateBo.getDeclarationId());
        templateBo.setShId(shId);
        return save(templateBo);
    }

    /**
     * 更新模板
     *
     * @param templateBo 模板对象
     * @return 保存后的模板对象
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(XhyProjectDeclarationDocTemplateBo templateBo) {
        //更新模板基础信息
        templateBo.update();
        docTemplateDao.updateById(templateBo);
        //保存模板和申报类型的关联信息
        if (CollUtil.isNotEmpty(templateBo.getTemplateTypeBoList())) {
            batchUpsertTemplateType(templateBo);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Integer shId, XhyProjectDeclarationDocTemplateBo templateBo) {
        AssertUtils.error(templateBo == null || templateBo.getId() == null, "模板id不能为空");
        XhyProjectDeclarationDocTemplateBo exist = docTemplateDao.findById(templateBo.getId());
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), shId), "导出模板不存在或无操作权限");
        // 未传申报id时沿用库中值，避免前端省略字段被误判
        Long declarationId = templateBo.getDeclarationId() != null ? templateBo.getDeclarationId() : exist.getDeclarationId();
        assertDeclarationInShId(shId, declarationId);
        templateBo.setShId(shId);
        templateBo.setDeclarationId(declarationId);
        update(templateBo);
    }

    /**
     * 批量新增/更新 模板和申报类型关联关系 已存在则更新
     * @param templateBo
     */
    private void batchUpsertTemplateType(XhyProjectDeclarationDocTemplateBo templateBo) {
        if (templateBo == null || templateBo.getId() == null || CollUtil.isEmpty(templateBo.getTemplateTypeBoList())) {
            return;
        }
        Long templateId = templateBo.getId();
        List<XhyProjectDeclarationDocTemplateTypeBo> templateTypeBos = templateBo.getTemplateTypeBoList();
        //查询已存在的模板-申报类型关联关系
        List<XhyProjectDeclarationDocTemplateTypeBo> existBos = docTemplateTypeDao.getByTemplateId(templateId);
        Map<Long, XhyProjectDeclarationDocTemplateTypeBo> existMap = existBos.stream().collect(Collectors.toMap(XhyProjectDeclarationDocTemplateTypeBo::getProjectTypeId, e -> e, (a, b) -> a));
        //筛选出需要更新/新增的数据
        List<XhyProjectDeclarationDocTemplateTypeBo> addBos = new ArrayList<>();
        List<XhyProjectDeclarationDocTemplateTypeBo> updateBos = new ArrayList<>();
        for (XhyProjectDeclarationDocTemplateTypeBo bo : templateTypeBos) {
            XhyProjectDeclarationDocTemplateTypeBo existBo = existMap.get(bo.getProjectTypeId());
            if (existBo == null) {
                bo.create(templateBo);
                addBos.add(bo);
            } else {
                bo.setId(existBo.getId());
                bo.update(templateBo);
                updateBos.add(bo);
            }
        }
        //未传的类型表示置空 需要删除
        List<Long> projectTypeIds = templateTypeBos.stream().map(XhyProjectDeclarationDocTemplateTypeBo::getProjectTypeId).collect(Collectors.toList());
        List<XhyProjectDeclarationDocTemplateTypeBo> delBos = existBos.stream().filter(e -> !projectTypeIds.contains(e.getProjectTypeId())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(addBos)) {
            docTemplateTypeDao.batchInsert(addBos);
        }
        if (CollUtil.isNotEmpty(updateBos)) {
            docTemplateTypeDao.batchUpdate(updateBos);
        }
        if (CollUtil.isNotEmpty(delBos)) {
            docTemplateTypeDao.batchDelete(delBos);
        }
    }

    /**
     * 补充模板和申报类型的关联关系 获取模板url
     */
    private void fillTemplateDetail(List<XhyProjectDeclarationDocTemplateBo> templateBos, Long projectTypeId) {
        if (CollUtil.isEmpty(templateBos)) {
            return;
        }
        List<Long> templateIds = templateBos.stream().map(XhyProjectDeclarationDocTemplateBo::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(templateIds)) {
            return;
        }
        //查询已存在的关联关系
        Map<Long, List<XhyProjectDeclarationDocTemplateTypeBo>> templateTyepMap = docTemplateTypeDao.getByTemplateIds(templateIds);
        for (XhyProjectDeclarationDocTemplateBo templateBo : templateBos) {
            if (templateBo == null || templateBo.getId() == null) {
                return;
            }
            //查询已存在的关联关系
            List<XhyProjectDeclarationDocTemplateTypeBo> existBos = templateTyepMap.get(templateBo.getId());
            if (CollUtil.isEmpty(existBos)) {
                continue;
            }
            templateBo.setTemplateTypeBoList(existBos);
            //设置当前的模板url
            if (projectTypeId != null) {
                XhyProjectDeclarationDocTemplateTypeBo curBo = existBos.stream().filter(e -> Objects.equals(e.getProjectTypeId(), projectTypeId)).findFirst().orElse(null);
                templateBo.setCurDocTemplateType(curBo);
            }
            //没有则获取默认模板
            if (templateBo.getCurDocTemplateType() == null) {
                XhyProjectDeclarationDocTemplateTypeBo curBo = existBos.stream().filter(e -> Objects.equals(e.getProjectTypeId(), 0L)).findFirst().orElse(null);
                templateBo.setCurDocTemplateType(curBo);
            }
        }
    }

    @Override
    public List<XhyProjectDeclarationDocTemplateBo> getByDeclarationIdAndType(Long declarationId, Integer type) {
        List<XhyProjectDeclarationDocTemplateBo> templateBos = docTemplateDao.getByDeclarationIdAndType(declarationId, type);
        fillTemplateDetail(templateBos, null);
        return templateBos;
    }

    @Override
    public List<XhyProjectDeclarationDocTemplateBo> getByDeclarationIdAndType(Integer shId, Long declarationId, Integer type) {
        assertDeclarationInShId(shId, declarationId);
        return getByDeclarationIdAndType(declarationId, type);
    }

    @Override
    public XhyProjectDeclarationDocTemplateBo getById(Long id, Long projectTypeId) {
        XhyProjectDeclarationDocTemplateBo templateBo = docTemplateDao.findById(id);
        fillTemplateDetail(Collections.singletonList(templateBo), projectTypeId);
        return templateBo;
    }

    @Override
    public List<XhyProjectDeclarationDocTemplateBo> getByIds(List<Long> ids, Long projectTypeId) {
        List<XhyProjectDeclarationDocTemplateBo> templateBos = docTemplateDao.findByIds(ids);
        fillTemplateDetail(templateBos, projectTypeId);
        return templateBos;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean removeById(Long id) {
        docTemplateTypeDao.removeByTemplateId(id);
        docTemplateNodeDao.removeByTemplateId(id);
        return docTemplateDao.removeById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean removeById(Integer shId, Long id) {
        XhyProjectDeclarationDocTemplateBo exist = docTemplateDao.findById(id);
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), shId), "导出模板不存在或无操作权限");
        return removeById(id);
    }

    /**
     * 校验申报是否属于当前协会，导出模板的申报归属不能只信前端
     */
    private void assertDeclarationInShId(Integer shId, Long declarationId) {
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declarationId);
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), shId), "项目申报不存在或无操作权限");
    }

    /**
     * 添加流程节点和模板的关联关系 如已存在则更新
     */
    @Override
    public void addNodeTemplateRelation(XhyProjectDeclarationDocTemplateNodeBo templateNodeBo) {
        Long nodeId = templateNodeBo.getNodeId();
        Long templateId = templateNodeBo.getTemplateId();
        //查询已存在的节点-模板关联关系
        XhyProjectDeclarationDocTemplateNodeBo existBo = docTemplateNodeDao.getByNodeId(nodeId);
        //不存在则添加
        if (existBo == null) {
            templateNodeBo.create();
            docTemplateNodeDao.save(templateNodeBo);
        } else {
            //已存在则更新
            existBo.setTemplateId(templateId);
            existBo.update();
            docTemplateNodeDao.updateById(existBo);
        }
    }

    /**
     * 删除流程节点和模板的关联关系
     */
    @Override
    public boolean removeNodeTemplateRelation(Long nodeId) {
        return docTemplateNodeDao.removeByNodeId(nodeId);
    }

    /**
     * 获取节点关联的模板
     */
    @Override
    public Map<Long, XhyProjectDeclarationDocTemplateBo> getByNodeIds(List<Long> nodeIds) {
        if (CollUtil.isEmpty(nodeIds)) {
            return Collections.emptyMap();
        }
        //查询所有节点-模板的关联关系
        List<XhyProjectDeclarationDocTemplateNodeBo> templateNodeBos = docTemplateNodeDao.getByNodeIds(nodeIds);
        if (CollUtil.isEmpty(templateNodeBos)) {
            return Collections.emptyMap();
        }
        //查询模板信息
        List<Long> templateIds = templateNodeBos.stream().map(XhyProjectDeclarationDocTemplateNodeBo::getTemplateId).distinct().collect(Collectors.toList());
        List<XhyProjectDeclarationDocTemplateBo> templateBos = getByIds(templateIds, null);
        //构造响应结果
        Map<Long, XhyProjectDeclarationDocTemplateBo> templateMap = templateBos.stream().collect(Collectors.toMap(XhyProjectDeclarationDocTemplateBo::getId, e -> e, (a, b) -> a));
        Map<Long, XhyProjectDeclarationDocTemplateBo> nodeTemplateMap = new HashMap<>();
        for (XhyProjectDeclarationDocTemplateNodeBo templateNodeBo : templateNodeBos) {
            XhyProjectDeclarationDocTemplateBo templateBo = templateMap.get(templateNodeBo.getTemplateId());
            if (templateBo != null) {
                nodeTemplateMap.put(templateNodeBo.getNodeId(), templateBo);
            }
        }
        return nodeTemplateMap;
    }

    /**
     * 根据节点id 获取当前节点对应的模板
     */
    @Override
    public XhyProjectDeclarationDocTemplateBo getByNodeId(Long nodeId, Long projectTypeId) {
        if (nodeId == null) {
            return null;
        }
        XhyProjectDeclarationDocTemplateNodeBo templateNodeBo = docTemplateNodeDao.getByNodeId(nodeId);
        if (templateNodeBo == null) {
            return null;
        }
        Long templateId = templateNodeBo.getTemplateId();
        return getById(templateId, projectTypeId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void copy(Integer shId, Long sourceDeclarationId, Long newDeclarationId, Map<Long, Long> fieldIdMap, Map<Long, Long> pageIdMap, Map<Long, Long> projectTypeIdMap, Map<Long, Long> nodeIdMap) {
        List<XhyProjectDeclarationDocTemplateBo> sourceTemplates = docTemplateDao.getByDeclarationIdAndType(sourceDeclarationId, null);
        if (CollUtil.isEmpty(sourceTemplates)) {
            return;
        }
        List<Long> sourceTemplateIds = sourceTemplates.stream().map(XhyProjectDeclarationDocTemplateBo::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(sourceTemplateIds)) {
            return;
        }
        Map<Long, List<XhyProjectDeclarationDocTemplateTypeBo>> sourceTemplateTypeMap = docTemplateTypeDao.getByTemplateIds(sourceTemplateIds);
        List<XhyProjectDeclarationDocTemplateNodeBo> sourceTemplateNodeBos = docTemplateNodeDao.getByTemplateIds(sourceTemplateIds);
        Map<Long, XhyProjectDeclarationDocTemplateBo> targetTemplateMap = new HashMap<>();
        Map<Long, Long> templateIdMap = new HashMap<>();
        List<XhyProjectDeclarationDocTemplateBo> targetTemplates = new ArrayList<>();
        for (XhyProjectDeclarationDocTemplateBo sourceTemplate : sourceTemplates) {
            XhyProjectDeclarationDocTemplateBo targetTemplate = new XhyProjectDeclarationDocTemplateBo();
            BeanUtils.copyProperties(sourceTemplate, targetTemplate);
            targetTemplate.create();
            targetTemplate.setShId(shId);
            targetTemplate.setDeclarationId(newDeclarationId);
            targetTemplates.add(targetTemplate);
            targetTemplateMap.put(sourceTemplate.getId(), targetTemplate);
            templateIdMap.put(sourceTemplate.getId(), targetTemplate.getId());
        }
        docTemplateDao.batchInsert(targetTemplates);
        List<XhyProjectDeclarationDocTemplateTypeBo> targetTemplateTypeBos = new ArrayList<>();
        for (XhyProjectDeclarationDocTemplateBo sourceTemplate : sourceTemplates) {
            List<XhyProjectDeclarationDocTemplateTypeBo> sourceTypeBos = sourceTemplateTypeMap.getOrDefault(sourceTemplate.getId(), Collections.emptyList());
            XhyProjectDeclarationDocTemplateBo targetTemplate = targetTemplateMap.get(sourceTemplate.getId());
            if (targetTemplate == null || CollUtil.isEmpty(sourceTypeBos)) {
                continue;
            }
            for (XhyProjectDeclarationDocTemplateTypeBo sourceTypeBo : sourceTypeBos) {
                Long targetProjectTypeId = remapProjectTypeId(sourceTypeBo.getProjectTypeId(), projectTypeIdMap);
                if (targetProjectTypeId == null) {
                    continue;
                }
                XhyProjectDeclarationDocTemplateTypeBo targetTypeBo = new XhyProjectDeclarationDocTemplateTypeBo();
                BeanUtils.copyProperties(sourceTypeBo, targetTypeBo);
                targetTypeBo.create(targetTemplate);
                targetTypeBo.setProjectTypeId(targetProjectTypeId);
                targetTypeBo.setDocUrl(copyTemplateDocUrl(shId, sourceTemplate.getDocName(), sourceTypeBo.getDocUrl(), fieldIdMap, pageIdMap));
                targetTemplateTypeBos.add(targetTypeBo);
            }
        }
        docTemplateTypeDao.batchInsert(targetTemplateTypeBos);
        if (CollUtil.isEmpty(sourceTemplateNodeBos)) {
            return;
        }
        List<XhyProjectDeclarationDocTemplateNodeBo> targetTemplateNodeBos = new ArrayList<>();
        for (XhyProjectDeclarationDocTemplateNodeBo sourceNodeBo : sourceTemplateNodeBos) {
            Long targetTemplateId = templateIdMap.get(sourceNodeBo.getTemplateId());
            Long targetNodeId = nodeIdMap.get(sourceNodeBo.getNodeId());
            if (targetTemplateId == null || targetNodeId == null) {
                continue;
            }
            XhyProjectDeclarationDocTemplateNodeBo targetNodeBo = new XhyProjectDeclarationDocTemplateNodeBo();
            BeanUtils.copyProperties(sourceNodeBo, targetNodeBo);
            targetNodeBo.create();
            targetNodeBo.setShId(shId);
            targetNodeBo.setDeclarationId(newDeclarationId);
            targetNodeBo.setTemplateId(targetTemplateId);
            targetNodeBo.setNodeId(targetNodeId);
            targetTemplateNodeBos.add(targetNodeBo);
        }
        docTemplateNodeDao.batchInsert(targetTemplateNodeBos);
    }

    private Long remapProjectTypeId(Long sourceProjectTypeId, Map<Long, Long> projectTypeIdMap) {
        if (sourceProjectTypeId == null) {
            return null;
        }
        if (Objects.equals(sourceProjectTypeId, 0L)) {
            return 0L;
        }
        return projectTypeIdMap.get(sourceProjectTypeId);
    }

    private String copyTemplateDocUrl(Integer shId, String docName, String sourceDocUrl, Map<Long, Long> fieldIdMap, Map<Long, Long> pageIdMap) {
        if (sourceDocUrl == null) {
            return null;
        }
        try {
            byte[] sourceBytes = cosClientUtils.getFileBytesFromUrl(sourceDocUrl);
            if (sourceBytes == null || sourceBytes.length == 0) {
                return sourceDocUrl;
            }
            byte[] targetBytes = replaceTemplatePlaceholdersInDocx(sourceBytes, fieldIdMap, pageIdMap);
            return cosClientUtils.uploadFile(targetBytes, shId, docName, CosFilePathEnum.WORD, FileSuffixEnum.DOCX);
        } catch (Exception e) {
            log.warn("复制项目申报模板文件失败，沿用原模板地址。docName:{}, sourceDocUrl:{}", docName, sourceDocUrl, e);
            return sourceDocUrl;
        }
    }

    private byte[] replaceTemplatePlaceholdersInDocx(byte[] sourceBytes, Map<Long, Long> fieldIdMap, Map<Long, Long> pageIdMap) throws Exception {
        // 主表与节点模板共用同一套占位符替换规则。
        return FormTemplateCopyUtils.replaceTemplatePlaceholdersInDocx(sourceBytes, fieldIdMap, pageIdMap);
    }
}
