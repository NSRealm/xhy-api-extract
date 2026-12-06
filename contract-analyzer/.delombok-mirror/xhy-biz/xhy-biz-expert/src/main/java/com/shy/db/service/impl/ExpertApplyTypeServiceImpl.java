package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyExpertApplyTypeMapper;
import com.shy.db.dao.ZpExpertApplyMapper;
import com.shy.db.entity.XhyActorType;
import com.shy.db.entity.XhyExpertApplyType;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.ZpExpertApply;
import com.shy.db.service.ActorTypeRefService;
import com.shy.db.service.ActorTypeService;
import com.shy.db.service.ExpertApplyTypeService;
import com.shy.db.service.FormService;
import com.shy.db.service.support.ExpertApplyTypeSupport;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 专家申请类型：只落 {@code xhy_expert_apply_type} 这张配置表。
 * <p>
 * 依赖方向：本服务在专家库域，读主体域（{@code ActorTypeService} 拿人员类型与它的表单、
 * {@code ActorTypeRefService} 判断该类型下还有没有人）与表单域（{@code FormService} 取页签、校验模板占位符），
 * 反向不被依赖。
 */
@Service
public class ExpertApplyTypeServiceImpl implements ExpertApplyTypeService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertApplyTypeServiceImpl.class);
    /**
     * 主体类型：1 人员（对应 {@code xhy_actor_type_ref.subject_type}）
     */
    private static final Integer SUBJECT_TYPE_PERSON = 1;
    @Resource
    private XhyExpertApplyTypeMapper expertApplyTypeMapper;
    @Resource
    private ZpExpertApplyMapper expertApplyMapper;
    @Resource
    private ActorTypeService actorTypeService;
    @Resource
    private ActorTypeRefService actorTypeRefService;
    @Resource
    private FormService formService;
    @Resource
    private ExpertApplyTypeSupport expertApplyTypeSupport;

    @Override
    public List<XhyExpertApplyType> getList(Integer shId, Boolean enable) {
        // 只读：默认类型的补建在新建协会时完成（见 initDefaultType），查询接口不再写库
        return selectList(shId, enable);
    }

    @Override
    public List<XhyExpertApplyType> getEnabledList(Integer shId) {
        return selectList(shId, Boolean.TRUE);
    }

    @Override
    public XhyExpertApplyType getById(Integer shId, Long id) {
        if (id == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyExpertApplyType.class);
        example.or().andEqualTo("shId", shId).andEqualTo("id", id).andEqualTo("deleted", 0);
        List<XhyExpertApplyType> list = expertApplyTypeMapper.selectByExample(example);
        return list == null || list.isEmpty() ? null : list.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(Integer shId, String typeName, Long actorTypeId) {
        AssertUtils.error(StringUtils.isBlank(typeName), "请填写专家类型名称");
        checkActorType(shId, actorTypeId);
        List<XhyExpertApplyType> exists = selectList(shId, null);
        boolean duplicated = exists.stream().anyMatch(e -> Objects.equals(actorTypeId, e.getActorTypeId()));
        AssertUtils.error(duplicated, "该人员类型已存在专家类型，请勿重复添加！");
        // 名称也要求唯一：导入是按"类型名称"匹配的，重名会让同一行数据对不准类型
        String trimmedName = typeName.trim();
        boolean nameDuplicated = exists.stream().anyMatch(e -> Objects.equals(trimmedName, e.getTypeName()));
        AssertUtils.error(nameDuplicated, "该专家类型名称已存在，请换一个名称！");
        XhyExpertApplyType applyType = new XhyExpertApplyType();
        applyType.setShId(shId);
        applyType.setActorTypeId(actorTypeId);
        applyType.setTypeName(trimmedName);
        applyType.setEnable(true);
        // 排序号取当前最大 + 1：新增的类型排在最后，默认类型恒为最小
        applyType.setSortOrder(exists.stream().map(XhyExpertApplyType::getSortOrder).filter(Objects::nonNull).max(Integer::compareTo).orElse(0) + 1);
        applyType.setDeleted(false);
        applyType.setCreateTime(new Date());
        applyType.setUpdateTime(new Date());
        expertApplyTypeMapper.insertSelective(applyType);
        return applyType.getId();
    }

    /**
     * 改类型名称 / 启停 / 软删 / 存模板。
     * <p>
     * <b>不开事务</b>：模板占位符校验要下载模板文件（COS 调用），按"外部调用不进事务"的约定放在写库之前，
     * 写库本身只有一条 UPDATE，不需要事务包裹。
     */
    @Override
    public void update(Integer shId, XhyExpertApplyType applyType) {
        AssertUtils.error(applyType == null || applyType.getId() == null, "未找到专家类型！");
        // 按 (协会, id) 查：只传 id 会改到别的协会的行
        XhyExpertApplyType exist = getById(shId, applyType.getId());
        AssertUtils.error(exist == null, "未找到专家类型！");
        // 协会与关联的人员类型创建后不可改：改了等于换一种人，已有专家与资料全部错位
        applyType.setShId(exist.getShId());
        applyType.setActorTypeId(exist.getActorTypeId());
        boolean isDefault = DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId());
        if (Boolean.TRUE.equals(applyType.getDeleted())) {
            // 只有默认专家类型不可删：它是"不额外增加类型"的兜底项
            AssertUtils.error(isDefault, "默认专家类型无法删除！");
            // 有专家或申请记录的类型不能删：删除会让这些数据失去类型归属，只能停用
            if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) {
                List<Long> subjectIds = actorTypeRefService.listSubjectIdsByType(exist.getShId(), SUBJECT_TYPE_PERSON, exist.getActorTypeId());
                AssertUtils.error(CollUtil.isNotEmpty(subjectIds), "该专家类型下已有专家，不能删除，请改为停用！");
                ZPExample applyExample = new ZPExample(ZpExpertApply.class);
                applyExample.or().andEqualTo("shId", exist.getShId()).andEqualTo("actorTypeId", exist.getActorTypeId()).andEqualTo("deleted", false);
                long applyCount = expertApplyMapper.selectCountByExample(applyExample);
                AssertUtils.error(applyCount > 0, "该专家类型下已有专家申请记录，不能删除，请改为停用！");
            }
            log.info("删除空专家类型。shId={}, actorTypeId={}", exist.getShId(), exist.getActorTypeId());
        }
        if (Boolean.FALSE.equals(applyType.getEnable())) {
            // 默认类型被停用会让存量专家从所有 tab 消失，申请页也没有兜底选项
            AssertUtils.error(isDefault, "默认专家类型无法停用！");
        }
        if (StringUtils.isNotBlank(applyType.getDocTemplate())) {
            validateDocTemplate(exist, applyType.getDocTemplate());
        }
        applyType.setUpdateTime(new Date());
        expertApplyTypeMapper.updateByPrimaryKeySelective(applyType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer shId, Long id, Integer sortOrder) {
        AssertUtils.error(id == null || sortOrder == null, "参数错误");
        XhyExpertApplyType current = getById(shId, id);
        AssertUtils.error(current == null, "未找到专家类型！");
        // 默认类型恒排第一，不参与重排
        AssertUtils.error(DEFAULT_ACTOR_TYPE_ID.equals(current.getActorTypeId()), "默认专家类型不可调整顺序！");
        List<XhyExpertApplyType> list = selectList(current.getShId(), null);
        list.removeIf(e -> Objects.equals(id, e.getId()));
        // 默认类型恒占第 1 位，其它类型只能从第 2 位开始排
        int target = Math.max(1, Math.min(sortOrder - 1, list.size()));
        list.add(target, current);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setSortOrder(i + 1);
        }
        expertApplyTypeMapper.batchUpdateSelective(list);
    }

    @Override
    public Long getTypeFormId(Integer shId, Long actorTypeId) {
        if (actorTypeId == null || DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
            // 默认专家类型：没有额外资料，页面原样用全局专家表单
            return null;
        }
        XhyActorType actorType = actorTypeService.getById(actorTypeId);
        if (actorType == null || !Objects.equals(shId, actorType.getShId())) {
            log.warn("专家类型关联的人员类型不存在或不属于该协会，按默认类型处理。shId={}, actorTypeId={}", shId, actorTypeId);
            return null;
        }
        return actorType.getFormId();
    }

    /**
     * 存该专家类型的申请表模板。与 {@link #update} 一样不开事务：占位符校验要下载模板文件（COS 调用）。
     */
    @Override
    public void saveDocTemplate(Integer shId, Long actorTypeId, String docTemplate) {
        AssertUtils.error(StringUtils.isBlank(docTemplate), "请先上传模板文件");
        AssertUtils.error(actorTypeId == null, "请选择专家类型");
        // 按人员类型 id 定位配置行：调用方手上只有人员类型 id，配置行 id 是列表自己的东西
        XhyExpertApplyType exist = findByActorTypeId(shId, actorTypeId);
        AssertUtils.error(exist == null, "未找到专家类型！");
        XhyExpertApplyType update = new XhyExpertApplyType();
        update.setId(exist.getId());
        update.setDocTemplate(docTemplate);
        // 复用改名/启停那一套：协会与关联类型回写成库里的值，模板走占位符校验
        update(shId, update);
    }

    @Override
    public Set<Long> selectableActorTypeIds(Integer shId) {
        Set<Long> actorTypeIds = new HashSet<>();
        // 默认专家类型恒可选（它不关联人员类型，值为 0）
        actorTypeIds.add(DEFAULT_ACTOR_TYPE_ID);
        selectList(shId, Boolean.TRUE).forEach(e -> actorTypeIds.add(e.getActorTypeId()));
        return actorTypeIds;
    }

    /**
     * 该协会"已被归到某个启用中的非默认专家类型"的人员 id 集合。
     * <p>
     * 循环只在"专家的类型"这一层（每协会个位数），不是按人循环；要按人查的是
     * {@code xhy_actor_type_ref} 的一次 {@code IN} 查询（由 {@code listSubjectIdsByType} 完成）。
     */
    @Override
    public List<Long> listTypedSubjectIds(Integer shId) {
        Set<Long> subjectIds = new HashSet<>();
        // 停用只影响新申请入口，已有专家仍归属原类型：这里必须包含停用类型，
        // 否则停用后这些专家会被默认 tab 的“排除所有已归类人员”口径漏掉/错位
        for (XhyExpertApplyType type : selectList(shId, null)) {
            if (type.getActorTypeId() == null || DEFAULT_ACTOR_TYPE_ID.equals(type.getActorTypeId())) {
                continue;
            }
            subjectIds.addAll(actorTypeRefService.listSubjectIdsByType(shId, SUBJECT_TYPE_PERSON, type.getActorTypeId()));
        }
        return new ArrayList<>(subjectIds);
    }

    @Override
    public String getDocTemplate(Integer shId, Long actorTypeId) {
        // 没传类型按默认专家类型（0）取：老版本小程序、会员管理系统、以及 actor_type_id 为空的老申请记录
        // 都不带类型，而默认专家类型自己也能单独上传模板，直接跳过它新传的模板就不生效了
        Long resolvedTypeId = actorTypeId == null ? DEFAULT_ACTOR_TYPE_ID : actorTypeId;
        XhyExpertApplyType applyType = findByActorTypeId(shId, resolvedTypeId);
        if (applyType != null && StringUtils.isNotBlank(applyType.getDocTemplate())) {
            return applyType.getDocTemplate();
        }
        // 该类型没单独配模板（老协会可能还没有默认行）：回退全局专家表单上的那一份
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long expertFormId = formConfig == null ? null : formConfig.getExpertForm();
        return expertFormId == null ? null : formService.getDocTemplate(expertFormId);
    }

    /**
     * 按人员类型 id 查该协会的专家类型配置行（未软删）；没有则返回 null。
     * <p>
     * 人员类型 id 是这条业务线的通用键（申请、导出、小程序、字段替换都用它），
     * 配置行 id 只有列表页自己知道，所以对外一律按前者定位。
     */
    private XhyExpertApplyType findByActorTypeId(Integer shId, Long actorTypeId) {
        ZPExample example = new ZPExample(XhyExpertApplyType.class);
        example.or().andEqualTo("shId", shId).andEqualTo("actorTypeId", actorTypeId).andEqualTo("deleted", 0);
        List<XhyExpertApplyType> list = expertApplyTypeMapper.selectByExample(example);
        return list == null || list.isEmpty() ? null : list.get(0);
    }

    /**
     * 新建协会时初始化一条默认专家类型。
     * <p>
     * 默认专家类型是"不额外增加类型的协会体验不变"的落点：缺了它，导入会逐行报"专家类型不存在"、
     * 申请配置页也没有可改名的默认项。初始化与建协会同一个事务，建完就不会再缺；读接口只读，
     * 否则每次查询都可能写库，并发下还会插出重复行。老协会由发布脚本回刷（见 publish/todo-after.sql）。
     * 幂等：已有任意类型行就什么都不做。
     */
    @EventListener(ChamberInitEvent.class)
    @Transactional(rollbackFor = Exception.class)
    public void initDefaultType(ChamberInitEvent event) {
        Integer shId = event.getChamberBo().getId();
        if (shId == null || !selectList(shId, null).isEmpty()) {
            return;
        }
        XhyExpertApplyType applyType = new XhyExpertApplyType();
        applyType.setShId(shId);
        applyType.setActorTypeId(DEFAULT_ACTOR_TYPE_ID);
        applyType.setTypeName("默认专家");
        applyType.setEnable(true);
        applyType.setSortOrder(0);
        applyType.setDeleted(false);
        applyType.setCreateTime(new Date());
        applyType.setUpdateTime(new Date());
        expertApplyTypeMapper.insertSelective(applyType);
        log.info("新建协会，已初始化默认专家类型。shId={}", shId);
    }

    /**
     * 校验模板里的字段占位符：把该专家类型的完整字段集合（全局专家表单的申请页签 + 该类型的资料字段）
     * 交给表单域检查，避免同一个占位符对应到多个字段、申请表的导出对不上号。
     */
    private void validateDocTemplate(XhyExpertApplyType applyType, String docTemplate) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(applyType.getShId());
        Long expertFormId = formConfig == null ? null : formConfig.getExpertForm();
        if (expertFormId == null) {
            // 还没配专家表单时无从校验，留到导出阶段
            return;
        }
        List<FormPageBo> pages = new ArrayList<>(formService.getApplyPageFields(applyType.getShId(), expertFormId, true));
        Long typeFormId = getTypeFormId(applyType.getShId(), applyType.getActorTypeId());
        List<FormFieldBo> typeFields = expertApplyTypeSupport.loadTypeFields(applyType.getShId(), typeFormId);
        if (!typeFields.isEmpty()) {
            // 非默认类型：申请页的「个人信息」是人员类型表单那批字段，专家表单原来的个人信息字段不会再出现，
            // 校验时把原页去掉，否则"占位符填成默认类型字段 id"的模板会被误放行
            pages.removeIf(page -> Objects.equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType(), page.getFlag()));
            pages.add(buildTypePage(applyType.getShId(), typeFormId, typeFields));
        }
        formService.validateDocTemplateAliases(pages, docTemplate);
        // 再核一遍"模板里的占位符在不在这批字段里"：拿错类型（或默认类型）的字段 id 上传，
        // 导出时那些位置只会空着，所以保存模板时就拦下来
        formService.validateDocTemplatePlaceholders(pages, docTemplate);
    }

    private FormPageBo buildTypePage(Integer shId, Long typeFormId, List<FormFieldBo> typeFields) {
        PageFieldBo pageField = new PageFieldBo();
        pageField.setShId(shId);
        pageField.setFormId(typeFormId);
        pageField.setIdx(1);
        pageField.setFields(typeFields);
        FormPageBo page = new FormPageBo();
        page.setShId(shId);
        page.setFormId(typeFormId);
        page.setFlag(SubjectEnum.PERSON_FIELD_FORM.getSubjectType());
        page.setPageFieldAnswers(Collections.singletonList(pageField));
        return page;
    }

    /**
     * 校验待关联的人员类型：必须存在、属于该协会、且是人员类型（单位类型不能作为专家类型）。
     */
    private void checkActorType(Integer shId, Long actorTypeId) {
        AssertUtils.error(actorTypeId == null || DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId), "请选择人员类型");
        XhyActorType actorType = actorTypeService.getById(actorTypeId);
        AssertUtils.error(actorType == null || !Objects.equals(shId, actorType.getShId()), "人员类型不存在！");
        AssertUtils.error(!Objects.equals(1, actorType.getSubjectType()), "只能关联人员类型！");
    }

    private List<XhyExpertApplyType> selectList(Integer shId, Boolean enable) {
        ZPExample example = new ZPExample(XhyExpertApplyType.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (enable != null) {
            criteria.andEqualTo("enable", enable);
        }
        // 默认类型恒排最前，其余按排序号
        example.setOrderByClause("sort_order asc, id asc");
        List<XhyExpertApplyType> list = expertApplyTypeMapper.selectByExample(example);
        return list == null ? new ArrayList<>(0) : list;
    }
}
