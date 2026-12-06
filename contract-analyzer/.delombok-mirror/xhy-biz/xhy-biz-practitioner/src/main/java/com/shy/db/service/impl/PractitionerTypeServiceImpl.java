package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyPractitionerTypeConfigMapper;
import com.shy.db.dto.PractitionerTypeConfigDto;
import com.shy.db.entity.XhyActorType;
import com.shy.db.entity.XhyPractitionerTypeConfig;
import com.shy.db.service.ActorTypeService;
import com.shy.db.service.DynamicFieldShowService;
import com.shy.db.service.FormService;
import com.shy.db.service.PractitionerTypeService;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.vo.ActorTypeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 从业类型服务实现 —— 从业域，只管**从业**的事。
 * <p>
 * <b>职责边界</b>：
 * <ul>
 *   <li>类型自身（建类型 / 改名 / 软删 / 占用校验 / 类型列表）在主体域 {@link ActorTypeService}，
 *       对应 {@code admin/actorType/*}；</li>
 *   <li>本类只维护从业配置行（{@code xhy_practitioner_type_config}）与「类型 + 从业配置」的组装视图，
 *       对应 {@code admin/practitionerType/*}；</li>
 *   <li>本类会**读**类型表（拿 shId / subjectType / 建表单要的主体枚举），但**不写**它 —— 单向依赖，
 *       {@code xhy-biz-actor} 不认识从业。</li>
 * </ul>
 * 三个关键口径：
 * <ol>
 *   <li><b>「要不要登记」= 配置行存在且未软删</b>，没有独立开关列；接口返回的
 *       {@code registrationEnable} 是兼容字段（取真实值 = 该判据），不参与任何后端判断。</li>
 *   <li><b>「开启登记」是前提</b>：评价、证书、管理机构都挂在登记之下 —— 开启才建/保留配置行。</li>
 *   <li><b>旧数据全都建了配置行</b>（迁移时按宽口径建行），所以"关过登记"的类型也有行，
 *       只是 {@code deleted = 1}；再开启时**恢复同一行**，不新建表单、不割断历史答案。</li>
 * </ol>
 */
@Service
public class PractitionerTypeServiceImpl implements PractitionerTypeService {

    @Autowired
    private XhyPractitionerTypeConfigMapper configMapper;
    @Autowired
    private ActorTypeService actorTypeService;
    @Autowired
    private FormService formService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;

    @Override
    public List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType) {
        return getTypeList(shId, subjectType, null);
    }

    @Override
    public List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType, Integer manageBranchId) {
        // 从业域的类型列表一律是「当前要登记」的子集：全量类型走 ActorTypeService（类型维护页用那一份）
        return getTypeList(shId, subjectType, manageBranchId, true);
    }

    @Override
    public List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType, Integer manageBranchId,
                                           Boolean onlyRegistration) {
        // 类型列表从新表取 —— 基础类型（xhy_actor_type）左连从业配置（xhy_practitioner_type_config）
        // 并 join zp_cert 取证书名。行数由**基础类型**决定，"不用从业"的类型也会返回原始行。
        // onlyRegistration = true（从业域的默认口径）时由 SQL 过滤成"当前要登记"的子集。
        return configMapper.getTypeList(shId, subjectType, manageBranchId, Boolean.TRUE.equals(onlyRegistration));
    }

    @Override
    public List<ActorTypeResp> getClientTypeList(Integer shId, Integer subjectType) {
        // 端侧（小程序 / MMS）只给"当前要登记"的类型（有未软删配置行），
        // 保证"不用从业也能建类型"这个新能力不会漏进端侧的类型下拉；等价于旧库「只显示开了登记的类型」。
        // （接口的 registrationEnable 现在取真实值，端侧前端原有那几处按它过滤的逻辑照旧生效，两层一致。）
        return getTypeList(shId, subjectType, null, true);
    }

    @Override
    public ActorTypeVo getTypeInfo(Long practitionerType) {
        return getTypeInfo(practitionerType, null);
    }

    @Override
    public ActorTypeVo getTypeInfo(Long practitionerType, Integer shId) {
        if (practitionerType == null) {
            return null;
        }
        if (shId != null) {
            // 先按租户确认类型归属；类型不存在/不属于当前租户时不返回配置
            loadActorType(practitionerType, shId);
        }
        return configMapper.getTypeInfo(practitionerType);
    }

    /**
     * 保存从业配置（**本服务唯一的写入口**）：开关登记 / 年审、证书、管理机构、评价、基础分。
     * <p>
     * 只写 DTO 里给了值的列（null = 不动），所以"上一级"（个人/单位字段）那个只改开关的弹窗
     * 不会顺手把证书 / 管理机构 / 评价清空 —— 这也是把 DTO 拆成两个的直接收益。
     * <p>
     * 类型自身（名称、主体、表单）不在这里改：那是 {@code admin/actorType/*}（{@code ActorTypeService}）的事。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfig(PractitionerTypeConfigDto config, Integer currentAdminBranch) {
        AssertUtils.error(config.getId() == null, "类型 id 不能为空！");
        // 分支机构管理员只能维护本机构管理的类型（口径与旧实现逐字一致）
        normalizeAndCheckManageBranch(config, currentAdminBranch);
        // 类型自身的 shId / subjectType 从库里取：配置行的"登记表单主体枚举"要用它
        XhyActorType dbType = loadActorType(config.getId(), config.getShId());
        upsertConfigRow(config, dbType, new Date());
    }

    // ==================================================================================
    // 从业配置行的生命周期
    // ==================================================================================

    /**
     * 按需维护从业配置行（插入 / 恢复 / 软删 / 改配置），核心口径：
     * <ol>
     *   <li><b>只写调用方给了值的列</b>（DTO 里 null = 不动）：先把行**从库里读出来**，只覆盖本次要改的列，
     *       再用 selective 写回 —— 所以"上一级"只改开关的提交不会把证书 / 管理机构 / 评价清掉，
     *       也不存在"整行写回过期快照"的丢更新风险。</li>
     *   <li><b>「开启登记」是前提</b>：开启才建/保留配置行；评价、证书、管理机构
     *       都挂在登记之下（本方法不强制，只保证"没有配置行时不允许凭空写从业配置"）。</li>
     *   <li><b>deleted 表达"当前要不要登记"</b>：开启 → 0，关闭 → 1（只软删，**不覆盖任何列值**：
     *       表单 / 证书 / 管理机构 / 基础分全留着，列表里的证书列与管理机构列照常显示，再开启恢复同一行）。</li>
     *   <li><b>恢复而不是重插</b>：配置行主键与基础类型共享，曾软删过的行若再 insert 会主键冲突 
     *       所以按主键查（**含软删行**），有则改、无则插。</li>
     * </ol>
     * 登记 / 评价表单按需创建（已有表单一律复用，避免割断历史登记答案）。
     */
    private void upsertConfigRow(PractitionerTypeConfigDto config, XhyActorType type, Date now) {
        Long typeId = config.getId();
        // 按主键查（含软删行）：判断是"改已有行"还是"新建行"
        XhyPractitionerTypeConfig row = configMapper.selectByPrimaryKey(typeId);

        if (row == null) {
            // 还没有配置行 = 这个类型从来没开过登记
            if (!Boolean.TRUE.equals(config.getRegistrationEnable())) {
                // 没开登记、也没有任何从业配置要写 = 无事可做（"上一级"关着开关保存就是这种），直接返回；
                // 但若调用方在没开登记的情况下硬写证书 / 管理机构 / 评价，就是越过"登记是前提"，
                // 必须报错 —— 否则会造出"没有登记却有证书"的行。
                AssertUtils.error(config.getCertId() != null || config.getManageBranchId() != null
                                || config.getEvaluationEnable() != null || config.getBasePoint() != null,
                        "该类型尚未开启登记，请先开启登记再配置从业信息！");
                return;
            }
            row = new XhyPractitionerTypeConfig();
            row.setId(typeId);
            row.setShId(type.getShId());
            row.setCreateTime(now);
            // 新建行时把"没给值"的列补成中性默认值，避免 NOT NULL 列插不进去
            row.setCertId(config.getCertId());
            // 管理机构：空 / 0 统一落 0（= 总会直管），读取侧 0 与 null 同义
            row.setManageBranchId(config.getManageBranchId() == null ? 0 : config.getManageBranchId());
            row.setEvaluationEnable(Boolean.TRUE.equals(config.getEvaluationEnable()));
            row.setBasePoint(config.getBasePoint());
            row.setDeleted(false);
            fillRegistrationForm(row, type, now);
            fillEvaluationForm(row, type, now);
            configMapper.insertSelective(row);
            // 这一刻这个类型**才成为从业类型**（第一次开启登记）—— 从业能力相关的两块默认字段在这里初始化：
            // 「查询字段设置」（location 1/2）与「名片名录设置」（location 3/4）。
            // 放在这里而不是建类型时：不用从业的类型不该多出这两套字段配置。
            // 只在这种"第一次建配置行"的分支里调：initShowField 不幂等（重复调用会插重复行），
            // 而"关掉登记再开启"走的是下面已有行的分支（默认字段那会儿已经建好了）。
            initPractitionerShowField(type);
            return;
        }

        // ---- 已有行：逐列按"调用方给了才改"处理 ----
        if (config.getRegistrationEnable() != null) {
            boolean registration = config.getRegistrationEnable();
            // 开启登记：恢复行（列值都在）+ 保证登记表单存在；关闭登记：只软删，绝不覆盖列值
            row.setDeleted(!registration);
            if (registration) {
                fillRegistrationForm(row, type, now);
                // 行里本来就"启用评价"、却还没有评价表单的（历史数据/异常中断留下的组合），
                // 借这次开启登记补建：否则评价流程走到取表单那一步会拿不到表单
                fillEvaluationForm(row, type, now);
            }
        }
        if (config.getCertId() != null) {
            row.setCertId(config.getCertId());
        }
        if (config.getManageBranchId() != null) {
            // 空 / 0 同义（= 总会直管），统一落 0：0 不是 null，selective 能写进去，
            // 所以"改回总会直管"不需要额外补一条清空语句
            row.setManageBranchId(config.getManageBranchId());
        }
        if (config.getEvaluationEnable() != null) {
            row.setEvaluationEnable(config.getEvaluationEnable());
            if (config.getEvaluationEnable()) {
                fillEvaluationForm(row, type, now);
            }
        }
        if (config.getBasePoint() != null) {
            row.setBasePoint(config.getBasePoint());
        }
        row.setUpdateTime(now);

        // 选择性更新：row 是从库里读出来的，没动过的列写回的是原值 —— 等价于"只改这几列"
        configMapper.updateByPrimaryKeySelective(row);
    }

    /**
     * 初始化该类型的从业相关默认字段（**类型第一次开启登记时调一次**）：
     * <ul>
     *   <li>{@code initShowField}：查询字段设置（location=1 对外查询字段、2 对外查询可编辑字段）。</li>
     *   <li>{@code initDirectoryShowField}：名片名录设置（location=3 名片详情、4 名录列表）。</li>
     * </ul>
     * 两块都挂在**类型自身表单**（{@code xhy_actor_type.form_id}）上，与登记/评价表单无关 —— 与拆表前一致
     * （那时每个类型都是从业类型，所以在建类型时就初始化了等价于"从业类型才初始化"）。
     * <p>
     * ⚠️ {@code initShowField} **不是幂等的**（重复调用会给 location 1/2 插重复行），
     * 所以本方法只允许在"第一次建配置行"时调用；{@code initDirectoryShowField} 自带幂等（有记录就跳过）。
     */
    private void initPractitionerShowField(XhyActorType type) {
        if (type.getFormId() == null) {
            // 类型表单是建类型时必建的，理论上不会为空；真为空时跳过而不是把 null 传下去
            // （initShowField 内部没有 null 保护，会拿 null formId 去查字段）
            return;
        }
        dynamicFieldShowService.initShowField(type.getShId(), type.getFormId());
        dynamicFieldShowService.initDirectoryShowField(type.getShId(), type.getFormId());
    }

    /**
     * 登记表单：还没有表单时才建（已有表单一律复用，避免割断历史登记答案）。
     * 表单主体由配置表自己的 {@code registrationSubject} 给出（配置表没有 subject_type，不做反向依赖）。
     */
    private void fillRegistrationForm(XhyPractitionerTypeConfig row, XhyActorType type, Date now) {
        if (row.getRegistrationFormId() != null) {
            return;
        }
        row.setRegistrationFormId(formService.initForm(type.getShId(),
                XhyPractitionerTypeConfig.registrationSubject(type.getSubjectType()), 1));
        row.setUpdateTime(now);
    }

    /**
     * 评价表单：只有"启用评价"时才按需建（评价以登记为前提，所以不建类型时无条件预建）。
     */
    private void fillEvaluationForm(XhyPractitionerTypeConfig row, XhyActorType type, Date now) {
        if (!Boolean.TRUE.equals(row.getEvaluationEnable()) || row.getEvaluationFormId() != null) {
            return;
        }
        row.setEvaluationFormId(formService.initForm(type.getShId(), SubjectEnum.PRACTITIONER_EVALUATION, 1));
        row.setUpdateTime(now);
    }

    // ==================================================================================
    // 校验
    // ==================================================================================

    /**
     * 管理机构校验（**口径与旧实现逐字保持一致**，只把数据来源从类型表换成配置表）：
     * <p>
     * 总会管理员（currentAdminBranch 空 / ≤ 0）直接放行；分支机构管理员必须把管理机构设成本机构。
     * {@code manage_branch_id} 空 **或 0** = **总会直管**：校验时把 0 当 null 处理
     * （见下面的 targetBranchId），但**不改写调用方给的值** —— 落库就写 0。0 与 null 在读取侧同义：
     * 各处判定都是"与 currentAdminBranch 比较"（且都在 currentAdminBranch > 0 的分支里），
     * 0 不等于任何正数分支 id。
     * <p>
     * 本次没提交 {@code manageBranchId}（null = 不动这一列）时，仍要按库里已有的管理机构判断
     * 分支管理员有没有权限维护这个类型。
     */
    private void normalizeAndCheckManageBranch(PractitionerTypeConfigDto config, Integer currentAdminBranch) {
        if (currentAdminBranch == null || currentAdminBranch <= 0) {
            return;
        }
        Integer manageBranchId = config.getManageBranchId();
        Integer targetBranchId = (manageBranchId == null || manageBranchId == 0) ? null : manageBranchId;
        if (targetBranchId == null) {
            // 提交里没给管理机构（或给了 0 = 总会直管）：只能维护"本来就是本机构管"的类型
            Integer dbManageBranchId = loadManageBranchId(config.getId());
            if (dbManageBranchId != null && !currentAdminBranchEquals(dbManageBranchId, currentAdminBranch)) {
                throw new ValidateException("仅可维护本机构管理的从业类型！");
            }
            if (manageBranchId != null) {
                // 显式提交了 0 = 把管理机构改回总会直管：分支管理员没有这个权限
                throw new ValidateException("分支机构管理员仅可设置本机构为管理机构！");
            }
            return;
        }
        if (!targetBranchId.equals(currentAdminBranch)) {
            throw new ValidateException("分支机构管理员仅可设置本机构为管理机构！");
        }
    }

    /**
     * 读某个类型的管理机构（来自**从业配置表**）。
     * 没有配置行的类型视为总会直管 → 返回 null，分支管理员据此判定为无权限。
     */
    private Integer loadManageBranchId(Long typeId) {
        if (typeId == null) {
            return null;
        }
        XhyPractitionerTypeConfig config = configMapper.selectByPrimaryKey(typeId);
        return config == null ? null : config.getManageBranchId();
    }

    /**
     * 读类型自身（{@code xhy_actor_type}）：配置行的 shId 与"登记表单主体枚举"都要用它。
     * 类型不存在或不属于该协会时直接抛，避免跨租户写配置。
     */
    private XhyActorType loadActorType(Long typeId, Integer shId) {
        AssertUtils.error(typeId == null, "类型 id 不能为空！");
        AssertUtils.error(shId == null, "协会 id 不能为空！");
        // 租户条件下推 SQL，不再先按主键取回后在内存比对 shId
        XhyActorType dbType = actorTypeService.getById(typeId, shId);
        AssertUtils.error(dbType == null, "类型不存在！");
        return dbType;
    }

    private boolean currentAdminBranchEquals(Integer manageBranchId, Integer currentAdminBranch) {
        return manageBranchId != null && manageBranchId.equals(currentAdminBranch);
    }

}
