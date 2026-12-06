package com.shy.db.service;

import com.shy.common.annotation.TaskExecute;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.FinalCommentVoteGroupDto;
import com.shy.common.dto.FinalCommentVoteInfoDto;
import com.shy.common.dto.FinalCommentVoteLaunchReq;
import com.shy.common.dto.FinalCommentVoteUserDto;
import com.shy.common.dto.export.VoteExportDto;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.dto.ActivityVoteGroupOptionDto;
import com.shy.db.dto.BatchVoteDto;
import com.shy.db.dto.VoteAddByGroupNameDto;
import com.shy.db.entity.XhyVoteGroup;
import com.shy.db.entity.ZpVote;
import com.shy.db.entity.ZpVoteUser;
import com.shy.db.vo.CompanyUserVo;
import com.shy.db.vo.AdminStatVoteVo;
import com.shy.db.vo.StatVoteVo;
import com.shy.db.vo.VoteAddByGroupNameVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/11/28
 */
public interface VoteService {

    ZpVote addVote(ZpVote vote);

    /**
     * 管理端创建表决：租户以当前登录态为准，并校验表决分组归属。
     */
    ZpVote addVote(ZpVote vote, Integer shId);

    void updateVote(ZpVote vote);

    /**
     * 管理端编辑表决：先按 id + shId 校验表决归属。
     */
    void updateVote(ZpVote vote, Integer shId);

    void updateVoteUser(ZpVoteUser voteUser);

    void deleteVote(Long Id);

    /**
     * 管理端删除表决：先按 id + shId 校验表决归属。
     */
    void deleteVote(Long id, Integer shId);

    void addVoteUser(ZpVoteUser voteUser);

    void addVoteUser(ZpVoteUser voteUser, XhyPrincipal principal);

    void batchSubmit(BatchVoteDto batchVoteDto);

    void batchSubmit(BatchVoteDto batchVoteDto, XhyPrincipal principal);

    Map<String, Object> getVoteList(Integer shId, String keyword, Long groupId, Integer page, Integer size, Integer status);

    Map<String, Object> getVoteUserList(VoteExportDto exportDto);

    void deleteVoteUser(Long id);

    /**
     * 管理端删除表决结果：先按 id + shId 校验投票记录归属。
     */
    void deleteVoteUser(Long id, Integer shId);

    StatVoteVo statVote(Integer shId, Long voteId);

    /** 管理员统计：校验登录协会，仅该响应包含监票员签名。 */
    AdminStatVoteVo statAdminVote(Integer shId, Long voteId, XhyPrincipal principal);

    /** 按登录协会保存监票员签名，首次保存成功后禁止覆盖。 */
    void saveSupervisorSign(Long voteId, String supervisorSignPic, XhyPrincipal principal);

    /**
     * 管理端保存监票员签名：租户从 @RequestShId 显式传入，避免只依赖 principal。
     */
    void saveSupervisorSign(Long voteId, String supervisorSignPic, XhyPrincipal principal, Integer shId);

    Map<String, Object> getMyVoteList(Integer shId, Long userId, Integer page, Integer size);

    ZpVote findById(Long id);

    ZpVote findByUserId(Integer shId, Long voteId, Long userId, Long memberId);

    ZpVote findByUserId(Integer shId, Long voteId, XhyPrincipal principal);

    List<ZpVoteUser> findByVoteId(Integer shId, Long voteId);

    void deploy(Long id);

    /**
     * 管理端公布表决：先按 id + shId 校验表决归属。
     */
    void deploy(Long id, Integer shId);

    void sendVote(Long id, List<Long> userIds);

    /**
     * 管理端发送表决消息：先按分组 id + shId 校验归属。
     */
    void sendVote(Long id, List<Long> userIds, Integer shId);

    void dealResult(Long id, Integer shId, Long userId);

    List<CompanyUserVo> getVoteMsgUsers(Long id);

    /**
     * 管理端查看表决消息接收人：先按 id + shId 校验表决归属。
     */
    List<CompanyUserVo> getVoteMsgUsers(Long id, Integer shId);

    String export(VoteExportDto voteExportDto);

    void submitResult(Long id, Integer status);

    /**
     * 管理端提交表决结果：先按 id + shId 校验表决归属。
     */
    void submitResult(Long id, Integer status, Integer shId);

    StatVoteVo incrTicket(Integer shId, Long voteId, Integer passTicketIncr, Integer rejectTicketIncr, Integer dropTicketIncr);

    void move(Long id, Integer sortOrder);

    /**
     * 管理端调整表决排序：先按 id + shId 校验表决归属。
     */
    void move(Long id, Integer sortOrder, Integer shId);

    List<ZpVote> getVoteListByGroupId(Integer shId, Long groupId);

    List<ZpVote> getVoteListWithVoteInfo(Integer shId, Integer activityId, Long userId);

    String genQrCode(Long id);

    /**
     * 管理端生成单个表决小程序码：先按 id + shId 校验表决归属。
     */
    String genQrCode(Long id, Integer shId);

    void batchDelete(List<Long> ids);

    /**
     * 管理端批量删除表决：只处理当前租户的表决 id。
     */
    void batchDelete(List<Long> ids, Integer shId);

    Map<String, Object> excelImport(Integer shId, MultipartFile file, Long groupId) throws IOException;

    /**
     * 开放接口：按已确定的分组名称批量创建普通议事表决事项。
     * 精确匹配 0 个则先建批量表决分组，1 个则写入该组，多个则名称不可用。
     */
    VoteAddByGroupNameVo addVotesByGroupName(Integer shId, VoteAddByGroupNameDto dto);

    void batchAdd(List<ZpVote> voteList);

    List<ZpVote> getVoteList(Integer shId, String keyword, Long groupId, Integer status);

    /**
     * 终评历史 / 管理端：按分组拉表决事项并填充统计（不依赖表决分组是否逻辑删除，只要 zp_vote 仍在）
     */
    List<ZpVote> getFinalCommentVoteListWithStats(Integer shId, Long groupId);

    /**
     * 管理端只读：按主键读表决分组（含已删），校验 shId
     */
    XhyVoteGroup getFinalCommentGroupForRead(Integer shId, Long groupId);

    /**
     * 批量读表决分组 + 带统计的表决事项
     */
    List<FinalCommentVoteInfoDto> batchGetGroupInfos(Integer shId, List<Long> groupIds);

    String exportList(Integer shId, String keyword, Long groupId, Integer status);

    Map<String, Object> getGroupList(Integer shId, String keyword, Integer page, Integer size);

    /**
     * 批量更新表决项状态 仅限未完成的项目
     * @param groupId
     * @param status
     */
    void batchUpdateVoteStatus(Long groupId, int status);

    void addGroup(XhyVoteGroup group);

    /**
     * 管理端创建表决分组：租户以当前登录态为准。
     */
    void addGroup(XhyVoteGroup group, Integer shId);

    void deleteGroup(Long groupId);

    /**
     * 管理端删除表决分组：先按 id + shId 校验分组归属。
     */
    void deleteGroup(Long groupId, Integer shId);

    List<ZpVote> getVoteListWithVoteInfo(Integer shId, Long groupId, Long userId);

    List<ZpVote> getVoteListWithVoteInfo(Integer shId, Long groupId, XhyPrincipal principal);

    String freshVoteCode(Integer shId, Long groupId);

    XhyVoteGroup groupDetail(Integer shId, Long groupId);

    /**
     * 按任务执行人id获取表决信息（表决分组+事项+执行状态），供任务列表跳转表决页使用
     */
    Map<String, Object> groupByExecutor(Integer shId, Long executorId, XhyPrincipal principal);

    void updateGroup(XhyVoteGroup group);

    /**
     * 管理端全量保存表决分组：先按 id + shId 校验分组归属。
     */
    void updateGroup(XhyVoteGroup group, Integer shId);

    /**
     * 管理端局部更新分组开关：租户从 @RequestShId 显式传入，再校验分组归属。
     */
    void updateGroupSwitch(XhyVoteGroup group, XhyPrincipal principal, Integer shId);

    void updateProceedStatus(Long id);

    /**
     * 管理端修改现场表决进行状态：先按 id + shId 校验表决归属。
     */
    void updateProceedStatus(Long id, Integer shId);

    List<XhyVoteGroup> selectGroupByIds(List<Long> ids);

    /**
     * 终评重新发起：逻辑删除组内表决事项、表决人记录，并删除分组与任务
     */
    void cascadeDeleteFinalCommentGroup(Long groupId);

    /** 结束表决任务但保留分组、票据和投票记录。 */
    void archiveFinalCommentGroup(Integer shId, Long groupId);

    /**
     * 发起/重新发起终评/会审议事表决（含分组创建、表决项创建、投票任务创建）
     */
    FinalCommentVoteGroupDto launchFinalComment(FinalCommentVoteLaunchReq req);

    /**
     * 查询表决分组下所有投票用户的投票明细（含用户名）
     */
    List<FinalCommentVoteUserDto> getFinalCommentVoteUsers(Integer shId, Long groupId);

    /**
     * 活动表决：可选表决分组（未按组织架构限定、未删除、组内存在未结束的表决事项）。
     * 是否已被 Live 现场表决绑定由活动域再过滤，表决域不感知活动。
     */
    List<ActivityVoteGroupOptionDto> listActivityVoteGroupOptions(Integer shId);

    /**
     * 活动表决：按到场参会代表发起表决任务。
     * <p>一个事务内完成：分组时间/开关/应投人数落库、组内"未开始"事项置表决中、
     * 创建用户任务（执行人=传入名单）、回写分组 task_id。</p>
     *
     * @param userIds 到场参会代表 userId（调用方已按会员去重）
     * @return 新建的任务 id
     */
    Long launchActivityVoteTask(Integer shId, Long groupId, String title, Date startTime,
                                Date endTime, Boolean handSigned, Boolean noAbstain,
                                Boolean needVoteNote, List<Long> userIds);

    /**
     * 活动表决：同步名单后回写分组应投人数（只更新 vote_limit，不动时间与开关）。
     */
    void updateActivityVoteLimit(Integer shId, Long groupId, Integer voteLimit);
}
