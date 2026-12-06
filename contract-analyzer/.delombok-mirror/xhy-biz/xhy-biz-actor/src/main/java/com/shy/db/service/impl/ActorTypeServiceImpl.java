package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyActorTypeMapper;
import com.shy.db.dto.ActorTypeBasicDto;
import com.shy.db.entity.XhyActorType;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.ActorTypeRefService;
import com.shy.db.service.ActorTypeService;
import com.shy.db.service.FormService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActorTypeBasicVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 基础类型服务实现。
 * <p>
 * 只操作 {@code xhy_actor_type}（+ 归属表做删除前的占用校验），全部走 tk-MyBatis
 * （{@code ZPExample} + 通用 Mapper 方法）。**从业配置的读写一概不在这里**：
 * 开关登记/年审、证书、管理机构、评价、登记/评价表单都在 {@code xhy-biz-practitioner} 的
 * {@code PractitionerTypeService}。
 */
@Service
public class ActorTypeServiceImpl implements ActorTypeService {

    @Autowired
    private XhyActorTypeMapper actorTypeMapper;
    @Autowired
    private ActorTypeRefService actorTypeRefService;
    @Autowired
    private FormService formService;

    @Override
    public List<ActorTypeBasicVo> listTypes(Integer shId, Integer subjectType) {
        List<XhyActorType> types = listBySubjectType(shId, subjectType);
        List<ActorTypeBasicVo> list = new ArrayList<>(types.size());
        for (XhyActorType type : types) {
            ActorTypeBasicVo vo = new ActorTypeBasicVo();
            vo.setId(type.getId());
            vo.setShId(type.getShId());
            vo.setTypeName(type.getTypeName());
            vo.setSubjectType(type.getSubjectType());
            vo.setFormId(type.getFormId());
            vo.setCreateTime(type.getCreateTime());
            vo.setUpdateTime(type.getUpdateTime());
            list.add(vo);
        }
        return list;
    }

    @Override
    public List<XhyActorType> listBySubjectType(Integer shId, Integer subjectType) {
        ZPExample example = new ZPExample(XhyActorType.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("subjectType", subjectType)
                .andEqualTo("deleted", 0);
        // 与旧类型列表一致的排序：新建的在前（原实现是 order by create_time desc）
        example.orderBy("createTime").desc();
        return actorTypeMapper.selectByExample(example);
    }

    @Override
    public XhyActorType getById(Long typeId) {
        if (typeId == null) {
            return null;
        }
        XhyActorType dbType = actorTypeMapper.selectByPrimaryKey(typeId);
        // 已软删视为不存在：软删行只用于"再开启时恢复"，不作为可用类型返回
        return dbType == null || Boolean.TRUE.equals(dbType.getDeleted()) ? null : dbType;
    }

    @Override
    public XhyActorType getById(Long typeId, Integer shId) {
        if (typeId == null || shId == null) {
            return null;
        }
        XhyActorType dbType = actorTypeMapper.selectByPrimaryKeyWithTenant(typeId, shId);
        // 已软删视为不存在，与单参 getById 口径一致
        return dbType == null || Boolean.TRUE.equals(dbType.getDeleted()) ? null : dbType;
    }

    @Override
    public void checkTypeName(XhyActorType type) {
        if (type.getTypeName() == null || type.getTypeName().trim().isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyActorType.class);
        Example.Criteria criteria = example.or()
                .andEqualTo("shId", type.getShId())
                .andEqualTo("subjectType", type.getSubjectType())
                .andEqualTo("typeName", type.getTypeName())
                .andEqualTo("deleted", 0);
        // 编辑场景排除自己，否则"改别的字段但名字没动"也会被判重名
        if (type.getId() != null) {
            criteria.andNotEqualTo("id", type.getId());
        }
        XhyActorType exist = actorTypeMapper.selectByExampleLimitOne(example);
        if (exist != null) {
            throw new ValidateException("类型名称已存在！");
        }
    }

    /**
     * 新建类型（类型自身的事一次做完：类型行 + 属人/属单位表单 + 字段池回填）。
     * <p>
     * **不建任何从业配置、也不初始化从业相关的默认字段**：新类型默认不开登记，要开登记是另一条路
     * （{@code admin/practitionerType/saveConfig}）。所以这里只有一个事务、只碰本域的表。
     * <p>
     * 「查询字段设置」「名片名录设置」两块默认字段**属于从业能力**，等这个类型真的开了登记时
     * （在从业域的 {@code saveConfig} 里）再初始化 —— 不用从业的类型不该多出这两套字段配置。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createType(ActorTypeBasicDto type) {
        // id 由应用层生成（非自增）：与归属表 / 从业记录同源，保证 id 不碰撞
        Long typeId = SequenceUtils.getLongSequence();

        Date now = new Date();
        XhyActorType actorType = new XhyActorType();
        actorType.setId(typeId);
        actorType.setShId(type.getShId());
        actorType.setTypeName(type.getTypeName());
        actorType.setSubjectType(type.getSubjectType());
        actorType.setCreateTime(now);
        actorType.setUpdateTime(now);
        actorType.setDeleted(false);
        // 类型自身的属人 / 属单位表单（与从业无关，建类型时必建）
        actorType.setFormId(initTypeForm(type.getShId(), actorType));
        checkTypeName(actorType);
        actorTypeMapper.insertSelective(actorType);
        // 把类型表单里与属人 / 属单位池同 key 的字段 ref 回池子
        formService.setFieldRefId(actorType.getFormId(), type.getShId(), actorType.refSubject());
        return typeId;
    }

    /**
     * 建类型时的表单初始化：**复制该主体"基本类型"的表单**（人员→从业人员表单，单位→执业机构表单），
     * 再把与「基本字段」同 key 的字段 ref 回池子（由调用方 {@code setFieldRefId} 完成）。
     * <p>
     * 为什么不直接按静态字段池生成：{@code xhy_static_form_field} 是产品预置模板，与协会后来在
     * 「基本字段 / 基本类型」里做的增删无关；复制基本类型表单能天然带上协会自己维护过的字段与页面结构，
     * 新类型建出来就能直接用，只需微调。
     * <p>
     * 基本类型表单缺失（新协会初始化顺序不确定）时回退 {@link FormService#initForm}，
     * 宁可给出厂字段，也不能建出一张空表单。
     */
    private Long initTypeForm(Integer shId, XhyActorType actorType) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        // 按主体取"基本类型"表单：1 人员 → 从业人员表单(user_form)，2 单位 → 执业机构表单(company_form)
        Long basicFormId = formConfig == null ? null
                : (Objects.equals(actorType.getSubjectType(), 1) ? formConfig.getUserForm() : formConfig.getCompanyForm());
        if (basicFormId == null || basicFormId <= 0
                || CollUtil.isEmpty(formService.getFields(shId, basicFormId, false))) {
            return formService.initForm(shId, actorType.formSubject(), 1);
        }
        // 普通复制（字段自持）；与基本字段同 key 的字段由 createType 里的 setFieldRefId 指回池子，
        // 其余字段（该主体特有的，如从业人员资料项）归类型表单自己所有
        return formService.copyForm(basicFormId, actorType.formSubject().getDesc());
    }

    /**
     * 改类型名称：只改 {@code type_name}，主体类型与表单都不动（改了主体等于换一种主体，
     * 配套表单与已有归属全会错位）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateType(ActorTypeBasicDto type) {
        XhyActorType dbType = getById(type.getId());
        if (dbType == null || !Objects.equals(dbType.getShId(), type.getShId())) {
            throw new ValidateException("类型不存在！");
        }
        XhyActorType update = new XhyActorType();
        update.setId(dbType.getId());
        // shId / subjectType 取库里的值参与重名校验：这两个值创建后不可改
        update.setShId(dbType.getShId());
        update.setSubjectType(dbType.getSubjectType());
        update.setTypeName(type.getTypeName());
        update.setUpdateTime(new Date());
        checkTypeName(update);
        actorTypeMapper.updateByPrimaryKeySelective(update);
    }

    /**
     * 软删类型：先做占用校验（该类型下还有未软删的归属行就不许删），再置 {@code deleted = 1}。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteType(Long typeId, Integer shId) {
        XhyActorType dbType = getById(typeId);
        if (dbType == null || !Objects.equals(dbType.getShId(), shId)) {
            throw new ValidateException("类型不存在！");
        }
        if (countActorTypeRef(typeId, shId) > 0) {
            throw new ValidateException("无法删除，该类型下仍有人员或单位！");
        }
        logicDelete(typeId);
    }

    /**
     * 数该类型下还有多少**未软删**的主体归属。
     * <p>
     * 为什么用归属表（{@code xhy_actor_type_ref}）而不是从业记录：语义更准 —— 不只"有从业记录"算占用，
     * "不用从业但被归到该类型"的人/单位也算，删掉类型会让这些归属变成悬空引用。
     */
    private int countActorTypeRef(Long typeId, Integer shId) {
        return actorTypeRefService.countActiveByType(shId, typeId);
    }

    @Override
    public void insert(XhyActorType type) {
        actorTypeMapper.insertSelective(type);
    }

    @Override
    public void updateSelective(XhyActorType type) {
        actorTypeMapper.updateByPrimaryKeySelective(type);
    }

    @Override
    public void logicDelete(Long typeId) {
        // 只置 deleted = 1，其余列不动：保留数据便于恢复，也便于事后追溯
        actorTypeMapper.logicDeleteById(typeId);
    }
}
