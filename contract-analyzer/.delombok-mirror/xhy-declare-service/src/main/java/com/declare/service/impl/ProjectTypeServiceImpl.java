package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.declare.dao.*;
import com.declare.entity.bo.*;
import com.declare.entity.po.XhyProjectDeclaration;
import com.declare.service.ProjectTypeService;
import com.shy.common.bo.FormPageBo;
import com.shy.common.client.FormClient;
import com.shy.common.client.ProcessClient;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月22日 16:26:00
 */
@Service
public class ProjectTypeServiceImpl implements ProjectTypeService {

    @Autowired
    private XhyProjectDeclarationTypeDao projectDeclarationTypeDao;
    @Autowired
    private FormClient formClient;
    @Autowired
    private ProcessClient processClient;
    @Autowired
    private XhyProjectProcessFormDao processFormDao;
    @Autowired
    private XhyProjectDeclarationDao projectDeclarationDao;
    @Autowired
    private XhyProjectDeclarationTypePageDao typePageDao;
    @Autowired
    private XhyProjectDeclareRecordDao projectDeclareRecordDao;

    /**
     * 项目类型列表
     * @return
     */
    @Override
    public List<XhyProjectDeclarationTypeBo> getProjectType(Integer shId, Long declarationId) {
        return projectDeclarationTypeDao.getByDeclarationId(shId, declarationId);
    }

    @Override
    public List<XhyProjectDeclarationTypeBo> getProjectType(Integer shId, Long declarationId, Long recordId) {
        List<XhyProjectDeclarationTypeBo> typeBos = getProjectType(shId, declarationId);
        if (CollUtil.isEmpty(typeBos)) {
            return typeBos;
        }

        List<XhyProjectDeclarationTypeBo> publishTypes = typeBos.stream()
                .filter(typeBo -> !Boolean.FALSE.equals(typeBo.getPublishStatus()))
                .collect(Collectors.toList());
        if (recordId == null) {
            return publishTypes;
        }

        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        if (recordBo == null || !Objects.equals(recordBo.getDeclarationId(), declarationId) || recordBo.getProjectTypeId() == null) {
            return publishTypes;
        }

        boolean hasCurrentType = publishTypes.stream()
                .anyMatch(typeBo -> Objects.equals(typeBo.getId(), recordBo.getProjectTypeId()));
        if (hasCurrentType) {
            return publishTypes;
        }

        return typeBos.stream()
                .filter(typeBo -> !Boolean.FALSE.equals(typeBo.getPublishStatus())
                        || Objects.equals(typeBo.getId(), recordBo.getProjectTypeId()))
                .collect(Collectors.toList());
    }

    /**
     * 增加项目类型
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long addType(XhyProjectDeclarationTypeBo projectTypeBo){
        // 申报类型必须挂在当前登录协会的申报下，防止用其他协会的申报 id 建类型
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(projectTypeBo.getDeclarationId());
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), projectTypeBo.getShId()),
                "项目申报不存在或无操作权限");
        if (projectTypeBo.getPublishStatus() == null) {
            projectTypeBo.setPublishStatus(true);
        }
        projectTypeBo.create();
        projectDeclarationTypeDao.save(projectTypeBo);
        //申报表单存在开启类型分页的页 需要初始化新类型的页
        initTypePage(projectTypeBo.getDeclarationId(), null);
        return projectTypeBo.getId();
    }

    /**
     * 初始化默认项目类型
     * @return
     */
    @Override
    public Long initDefaultType(XhyProjectDeclarationBo declaration){
        XhyProjectDeclarationTypeBo projectTypeBo = new XhyProjectDeclarationTypeBo();
        projectTypeBo.setShId(declaration.getShId());
        projectTypeBo.setDeclarationId(declaration.getId());
        projectTypeBo.setName(declaration.getTitle());
        projectTypeBo.setPublishStatus(true);
        return addType(projectTypeBo);
    }

    /**
     * 更新项目类型
     * @return
     */
    @Override
    public boolean update(XhyProjectDeclarationTypeBo projectTypeBo){
        // 以库中记录的 shId 校验归属，不能只信请求体
        XhyProjectDeclarationTypeBo exist = projectDeclarationTypeDao.findById(projectTypeBo.getId());
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), projectTypeBo.getShId()),
                "申报类型不存在或无操作权限");
        projectTypeBo.update();
        return projectDeclarationTypeDao.updateById(projectTypeBo);
    }

    /**
     * 删除项目类型
     * @return
     */
    @Transactional
    @Override
    public boolean delete(Integer shId, Long typeId){
        // 删除前按 id 取库中记录确认归属，禁止跨协会删除申报类型
        XhyProjectDeclarationTypeBo exist = projectDeclarationTypeDao.findById(typeId);
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), shId),
                "申报类型不存在或无操作权限");
        //申报表单存在开启类型分页的页 需要删除关联关系
        typePageDao.deleteByTypeId(typeId);
        //删除项目类型
        return projectDeclarationTypeDao.removeById(typeId);
    }


    @Override
    public void formEnable(XhyProjectProcessFormBo processFormBo) {
        // 专属表单操作前先确认申报属于当前登录协会
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(processFormBo.getDeclareId());
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), processFormBo.getShId()),
                "项目申报不存在或无操作权限");
        XhyProjectProcessFormBo exist = processFormDao.getExist(processFormBo.getDeclareId(),
                processFormBo.getProcessNode(), processFormBo.getProjectType());
        if (exist != null) {
            if (exist.getFormId() == null) {
                Long form = formClient.addScoreForm(processFormBo.getShId(),  "专家评审表单");
                processFormBo.setFormId(form);
            }
            exist.setEnable(true);
            processFormDao.updateById(exist);
        } else {
            processFormBo.setId(SequenceUtils.getLongSequence());
            Long form = formClient.addScoreForm(processFormBo.getShId(),  "专家评审表单");
            processFormBo.setFormId(form);
            processFormBo.setEnable(true);
            processFormDao.save(processFormBo);
        }

    }

    @Override
    public Long getFormId(Integer shId, Long declareId, Long processNode, Long projectType, boolean needNodeForm) {
        // 读取专属表单前先确认申报属于当前登录协会
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), shId),
                "项目申报不存在或无操作权限");
        XhyProjectProcessFormBo exist = processFormDao.getExist(declareId, processNode, projectType);
        ProcessNodeBo processNodeBo = processClient.getNodeByNodeId(processNode);
        Long formId = needNodeForm ? processNodeBo.getFormId() : null;
        return exist == null || !exist.getEnable() ? formId : exist.getFormId();
    }

    @Override
    public List<XhyProjectProcessFormBo> getProcessFormByDeclareIdAndNode(Integer shId, Long declareId, Long processNode) {
        return processFormDao.getProcessFormByDeclareIdAndNode(shId, declareId, processNode);
    }

    @Override
    public void formDisable(XhyProjectProcessFormBo processFormBo) {
        // 关闭专属表单前同样校验申报归属，避免跨协会操作
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(processFormBo.getDeclareId());
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), processFormBo.getShId()),
                "项目申报不存在或无操作权限");
        XhyProjectProcessFormBo exist = processFormDao.getExist(processFormBo.getDeclareId(),
                processFormBo.getProcessNode(), processFormBo.getProjectType());
        if (exist == null) {
            return;
        }
        exist.setEnable(false);
        processFormDao.updateById(exist);
    }


    @Transactional
    @Override
    public void pageSplitByTypeEnable(Long declareId, Long pageId){
        //开启表单页按类型分页标识
        formClient.setPageSplitByType(pageId, true);
        //初始化表单页和项目类型的关联关系
        initTypePage(declareId, pageId);
    }

    /**
     * 初始化表单页和项目类型的关联关系
     */
    private void initTypePage(Long declareId, Long pageId){
        //获取申报信息
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        AssertUtils.error(declaration == null, "项目申报不存在，请检查提交信息！");
        Integer shId = declaration.getShId();

        List<FormPageBo> pages = new ArrayList<>();
        //未指定pageId，则从申报表单中获取所有开启了按类型分页的表单页
        if(pageId == null){
            List<FormPageBo> pageList = formClient.getPageList(shId, declaration.getFormId());
            pages = pageList.stream().filter(e -> e.getSplitByType() != null && e.getSplitByType() && e.getRefPageId() == null).collect(Collectors.toList());
        }else{
            FormPageBo pageBo = formClient.getPageById(pageId);
            AssertUtils.error(pageBo == null, "表单页不存在，请检查提交信息！");
            pages.add(pageBo);
        }

        if(CollUtil.isEmpty(pages)){
            return;
        }

        //获取所有项目类型
        List<XhyProjectDeclarationTypeBo> typeBos = projectDeclarationTypeDao.getByDeclarationId(shId, declareId);
        //获取现有的类型和表单页关联关系
        List<XhyProjectDeclarationTypePageBo> typePageBos = typePageDao.getTypePageBos(declareId, null, null);
        Map<Long, Map<Long, List<XhyProjectDeclarationTypePageBo>>> pageTypeMap = typePageBos.stream()
                .collect(Collectors.groupingBy(XhyProjectDeclarationTypePageBo::getOriginPageId, Collectors.groupingBy(XhyProjectDeclarationTypePageBo::getTypeId)));

        //遍历所有开启分页的表单页 补充缺失的申报类型关联关系
        List<XhyProjectDeclarationTypePageBo> addBos = new ArrayList<>();
        for (FormPageBo page : pages) {
            Map<Long, List<XhyProjectDeclarationTypePageBo>> typeMap = pageTypeMap.getOrDefault(page.getId(), Collections.emptyMap());
            //判断是否已存在关联 没有则需要新增
            List<XhyProjectDeclarationTypePageBo> bos = typeBos.stream()
                    .filter(e -> !typeMap.containsKey(e.getId()))
                    .map(typeBo -> {
                        XhyProjectDeclarationTypePageBo typePageBo = new XhyProjectDeclarationTypePageBo();
                        //初始化page 从默认页复制
                        Long newPageId = formClient.copyPage(page.getId(), true);
                        typePageBo.setShId(shId);
                        typePageBo.setDeclarationId(declareId);
                        typePageBo.setTypeId(typeBo.getId());
                        typePageBo.setOriginPageId(page.getId());
                        typePageBo.setPageId(newPageId);
                        typePageBo.create();
                        return typePageBo;
                    })
                    .collect(Collectors.toList());
            addBos.addAll(bos);
        }

        if(CollUtil.isNotEmpty(addBos)){
            typePageDao.batchInsert(addBos);
        }
    }

    @Override
    public void pageSplitByTypeDisable(Long declareId, Long pageId){
        //获取申报信息
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        AssertUtils.error(declaration == null, "项目申报不存在，请检查提交信息！");
        //获取表单页信息
        FormPageBo page = formClient.getPageById(pageId);
        AssertUtils.error(page == null, "表单页不存在，请检查提交信息！");
        //关闭表单页按类型分页
        formClient.setPageSplitByType(pageId, false);
    }

    /**
     * 复制申报类型 和表单页的关联关系
     */
    @Override
    public Map<Long, Long> copy(Integer shId, Long sourceDeclareId, Long newDeclareId, Map<Long, Long> pageIdMap){
        //获取之前的申报类型
        List<XhyProjectDeclarationTypeBo> projectTypes = getProjectType(shId, sourceDeclareId);
        if(CollUtil.isEmpty(projectTypes)){
            return Collections.emptyMap();
        }
        //复制申报类型 并构造id映射
        Map<Long, Long> typeIdMap = new HashMap<>();
        for (XhyProjectDeclarationTypeBo projectType : projectTypes) {
            Long oldTypeId = projectType.getId();
            projectType.setDeclarationId(newDeclareId);
            projectType.create();
            typeIdMap.put(oldTypeId, projectType.getId());
        }
        projectDeclarationTypeDao.batchInsert(projectTypes);
        //复制表单页的关联关系
        if(CollUtil.isEmpty(typeIdMap) || CollUtil.isEmpty(pageIdMap)){
            return typeIdMap;
        }
        List<XhyProjectDeclarationTypePageBo> typePageBos = typePageDao.getTypePageBos(sourceDeclareId, null, null);
        List<XhyProjectDeclarationTypePageBo> adds = new ArrayList<>();
        for (XhyProjectDeclarationTypePageBo typePageBo : typePageBos) {
            Long typeId = typeIdMap.get(typePageBo.getTypeId());
            Long originPageId = pageIdMap.get(typePageBo.getOriginPageId());
            Long pageId = pageIdMap.get(typePageBo.getPageId());
            if(typeId == null || originPageId == null || pageId == null){
                continue;
            }
            typePageBo.setTypeId(typeId);
            typePageBo.setOriginPageId(originPageId);
            typePageBo.setPageId(pageId);
            typePageBo.setDeclarationId(newDeclareId);
            typePageBo.create();
            adds.add(typePageBo);
        }
        typePageDao.batchInsert(adds);
        return typeIdMap;
    }

    /**
     * 更改申报类型
     * @param typeId 申报类型id
     * @param recordId 申报记录id
     * @return
     */
    @Override
    public boolean changeType(Integer shId, Long typeId, Long recordId){
        //校验
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(recordBo == null, "申报记录不存在！");
        // 申报记录必须属于当前登录协会，防止按 recordId 改其他协会的记录
        AssertUtils.error(!Objects.equals(recordBo.getShId(), shId), "无权修改其他协会的申报记录");
        AssertUtils.error(Objects.equals(typeId, recordBo.getProjectTypeId()), "与当前类型相同，无法修改！");
        XhyProjectDeclarationTypeBo typeBo = projectDeclarationTypeDao.findById(typeId);
        AssertUtils.error(typeBo == null, "申报类型不存在！");
        // 目标类型同样必须属于当前登录协会
        AssertUtils.error(!Objects.equals(typeBo.getShId(), shId), "无权使用其他协会的申报类型");
        //更新申报记录
        recordBo.setProjectTypeId(typeId);
        recordBo.setProjectType(typeBo.getName());
        recordBo.setUpdateTime(new Date());
        return projectDeclareRecordDao.updateById(recordBo);
    }

}
