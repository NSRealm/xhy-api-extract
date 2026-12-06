package com.shy.db.service;

import com.shy.db.bo.StageBo;
import com.shy.db.vo.StageInitResultVo;
import com.shy.db.vo.StageTemplateListVo;

import java.util.List;

/**
 * 通用阶段任务引擎-配置层：阶段与任务定义的查询/整单保存、初始化默认配置、删除阶段。
 * <p>
 * 权限口径（与 {@link StagePermissionChecker} 一致）：
 * ① <b>只读</b>的 {@link #getTemplateList} —— 总会身份与"业务归属方"均可读（分支机构发起活动时需要读配置定位申请表单，
 *    故不校验总会身份，只校验 shId 与登录上下文一致）；
 * ② <b>写</b>的 {@link #initDefault} / {@link #saveStages} / {@link #deleteStage} —— 仅总会身份（实现内 assertHq）。
 * shId 由接口传入但必须与登录上下文一致（实现内校验），多租户隔离不依赖前端传参的可信度。
 */
public interface StageTemplateService {

    /**
     * 查询某业务类型 + 指定配置归属的阶段与任务配置（按 sort 升序），并标出哪个任务是"申请表单"
     * （= 第一个阶段 sort 最小的任务，发起活动时填的就是它）。
     * <p>
     * 只读接口，权限口径：总会身份与业务归属方（如分支机构发起活动读配置）均可调用；
     * 出参 {@code {initialized, stages}} 由本方法直接产出（initialized = 该 shId + bizType + 配置归属 是否已有阶段配置）。
     *
     * @param shId          协会id（须与登录上下文一致）
     * @param bizType       业务类型（StageBizTypeEnum）
     * @param configOwnerId 配置归属id（中性维度；专委会活动 = 申报主题 id；null 按 0 处理）
     */
    StageTemplateListVo getTemplateList(Integer shId, Integer bizType, Long configOwnerId);

    /**
     * 初始化默认配置（配置页空态按钮触发）：同一事务内按 StageDefaultTemplate 建阶段 → 建任务
     * → 每个任务调 FormService.initFormWithFields 建一张专属表单（含预置字段）→ 回填 form_id。
     * <p>
     * 幂等：该 shId + bizType + 配置归属 已存在任何未删除阶段时直接抛业务异常「已存在阶段配置，不能重复初始化」，
     * 不做补齐、不做覆盖；失败整体回滚，不会留半套数据。
     */
    StageInitResultVo initDefault(Integer shId, Integer bizType, Long configOwnerId);

    /**
     * 整单保存整张配置（配置页唯一的「保存配置」入口）：阶段改名 + 新增 + 排序 + **每个阶段的任务清单**
     * 一次提交、同一事务落库。
     * <p>
     * 入参 {@link StageBo#getTasks()} 语义：每个阶段都要带上该阶段的完整任务清单（可空数组 = 该阶段暂无任务），
     * 字段缺失即报错（不静默跳过）；未出现在清单里的旧任务连同其专属表单同事务软删；
     * id 为空的任务即新增（后端自动建一张专属空表单）。
     * 只对之后新建的实例生效（在途实例按创建时的快照展示与推进）。
     */
    void saveStages(Integer shId, Integer bizType, Long configOwnerId, List<StageBo> stages);

    /**
     * 软删阶段及其任务定义，同事务软删这些任务的专属表单（沿用 FormService.deleteForm 的既有软删口径）。
     * 只对之后新建的实例生效。
     */
    void deleteStage(Integer shId, Long stageId);

    /**
     * 软删**某配置归属下的整份阶段配置**（阶段 + 任务 + 任务专属表单）：业务侧删除"主题"等配置载体时清理用。
     * 仅总会可调用；调用方须保证该配置下没有需要保留的在途实例（通用侧不做业务判断）。
     */
    void deleteTemplate(Integer shId, Integer bizType, Long configOwnerId);
}
