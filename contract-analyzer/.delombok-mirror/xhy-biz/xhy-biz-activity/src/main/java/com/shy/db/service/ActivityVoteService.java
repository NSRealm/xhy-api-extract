package com.shy.db.service;

import com.shy.db.dto.ActivityVoteGroupOptionDto;
import com.shy.db.dto.ActivityVoteLaunchDto;
import com.shy.db.vo.ActivityVoteLaunchResultVo;

import java.util.List;
import java.util.Map;

/**
 * 活动表决（活动 → 表决任务）服务。
 * <p>活动域负责：关联关系、名单快照、入口过滤；表决/任务/报名三个域通过 Service 与 SPI 提供能力。</p>
 */
public interface ActivityVoteService {

    /**
     * 活动表决页分页列表：只返回该活动发起的表决任务。
     */
    Map<String, Object> pageTasks(Integer shId, Integer activityId, Integer page, Integer size);

    /**
     * 发起页可选表决分组：表决域给出"未按组织架构限定 + 有未结束事项"的分组，
     * 活动域再剔除已被 Live 现场表决绑定的分组，避免两套链路互改时间/开关。
     */
    List<ActivityVoteGroupOptionDto> listGroupOptions(Integer shId, Integer activityId);

    /**
     * 发起表决任务：按已报名参会代表取名单快照 → 建任务 → 落活动关联；提交后给名单发通知。
     */
    ActivityVoteLaunchResultVo launch(Integer shId, ActivityVoteLaunchDto dto);

    /**
     * 同步参会代表：把发起后新报名的代表补进名单（只补不删），提交后只给新增的人补发通知。
     *
     * @param notify 是否给本次新增的人发通知（null 视为发，兼容老前端）
     */
    ActivityVoteLaunchResultVo syncAttendees(Integer shId, Long taskId, Boolean notify);

    /**
     * 任务详情页执行人列表（活动表决任务专用展示口径）：
     * 单位代表 → 执行主体=单位名称、会员身份=会员等级；个人会员 → 本人姓名 + 本人会员等级。
     * 会员等级统一按报名行 `member_id` 取，`member_id` 为空时按报名单位 `company_id` 反查兜底。
     *
     * @param executeStatus 0 未完成 / 1 已完成；null=全部
     * @param keyword       执行主体名称过滤
     */
    Map<String, Object> pageTaskExecutors(Integer shId, Long taskId, Integer executeStatus, String keyword,
                                          Integer page, Integer size);
}
