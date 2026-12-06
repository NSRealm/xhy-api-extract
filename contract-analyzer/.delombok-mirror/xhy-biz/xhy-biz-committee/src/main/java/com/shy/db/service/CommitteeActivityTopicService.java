package com.shy.db.service;

import com.shy.db.bo.CommitteeActivityTopicSaveBo;
import com.shy.db.entity.XhyCommitteeActivityTopic;
import com.shy.db.vo.CommitteeActivityTopicDetailVo;
import com.shy.db.vo.CommitteeActivityTopicPageVo;

/**
 * 专委会活动-申报主题业务层：主题的增删改查、上下线、申请数量统计，以及台账侧复用的「可发起主题」校验。
 * <p>
 * 权限与数据范围（不信任前端传参）：
 * ① 写操作（新增/编辑/上下线/删除）仅总会秘书处；
 * ② 列表：总会看全部；分支机构**只看到已上线主题**（下线即不可见，不看是否有申请记录）；
 * ③ 主题列表在业务侧看不到任何租户信息，shId 一律取登录上下文。
 * <p>
 * 与通用阶段引擎的关系：主题 id 即阶段配置的「配置归属」（{@code xhy_stage.config_owner_id}）；
 * 申请表单不落主题表，由"第一个阶段的第一张任务"派生（避免两份事实来源）。
 */
public interface CommitteeActivityTopicService {

    /**
     * 主题分页列表（GET /admin/committeeActivityTopic/list）。
     * 总会：可按上下线筛选；分支机构：强制只返回已上线主题，忽略 publishStatus 入参。
     * applyCount 为本页批量统计（总会 = 全量、分支 = 本会），canApply 由后端算。
     */
    CommitteeActivityTopicPageVo getTopicPage(Integer shId, String keyword, Integer publishStatus, int page, int size);

    /**
     * 主题详情（GET /admin/committeeActivityTopic/detail）：基础信息 + 申请表单定位 + 申请数量 + 配置状态。
     * 分支机构只能看已上线主题（下线后即使带着旧链接也拒绝）。
     */
    CommitteeActivityTopicDetailVo getTopicDetail(Integer shId, Long topicId);

    /**
     * 新增/编辑主题（POST /admin/committeeActivityTopic/save，仅总会）：id 为空 = 新增（默认下线）。
     * 主题名称同租户未删除范围内不可重复；已上线主题的截止时间不能早于当前时间。
     *
     * @return 主题id
     */
    Long save(Integer shId, CommitteeActivityTopicSaveBo bo, Long userId);

    /**
     * 上下线（POST /admin/committeeActivityTopic/publish，仅总会）：
     * 上线前校验阶段配置已初始化且申请表单已配字段，上线时自动写 publish_time；下线不校验在途数据。
     */
    void publish(Integer shId, Long topicId, Integer publishStatus, Long userId);

    /**
     * 删除主题（仅总会）：已有未删除申请记录时拒绝（只能下线）；否则软删主题并同事务软删其阶段配置。
     */
    void delete(Integer shId, Long topicId);

    /**
     * 按 id 取本租户主题（不带上下线校验）：供台账侧在"查看申请记录/详情"时取主题名等展示信息。
     * 主题不存在/已删除/不属于本租户时抛业务异常。
     */
    XhyCommitteeActivityTopic getTopicOfTenant(Integer shId, Long topicId);

    /**
     * 台账「发起」用的主题校验（供 {@code CommitteeActivityService#add} 复用）：
     * 主题存在且属于本租户、已上线、未过截止时间，否则抛业务异常。
     *
     * @return 主题实体（调用方继续用其 id / 名称）
     */
    XhyCommitteeActivityTopic assertTopicApplyable(Integer shId, Long topicId);
}
