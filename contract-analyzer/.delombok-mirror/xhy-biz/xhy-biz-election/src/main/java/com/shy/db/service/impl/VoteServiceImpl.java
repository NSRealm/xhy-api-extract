package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.TaskExecute;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.dto.*;
import com.shy.common.dto.export.VoteExportDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.*;
import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.bo.VoteExportBo;
import com.shy.db.bo.listener.VoteImportListener;
import com.shy.db.dao.XhyVoteGroupMapper;
import com.shy.db.dao.ZpVoteMapper;
import com.shy.db.dao.ZpVoteUserMapper;
import com.shy.db.dto.ActivityVoteGroupOptionDto;
import com.shy.db.dto.BatchVoteDto;
import com.shy.db.dto.VoteAddByGroupNameDto;
import com.shy.db.dto.VoteImportDto;
import com.shy.db.dto.VoteUserDto;
import com.shy.db.entity.*;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.enums.VoteStatusEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.*;
import com.shy.db.service.support.VoteNoticeSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.CompanyUserVo;
import com.shy.db.vo.AdminStatVoteVo;
import com.shy.db.vo.StatVoteVo;
import com.shy.db.vo.UserSimpleVo;
import com.shy.db.vo.VoteAddByGroupNameVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;
import com.shy.db.service.MemberUserService;
import com.shy.db.spi.activity.ActivityVoteLinkSpi;
import com.shy.db.spi.signup.VoteSignUpCheckSpi;
import com.shy.db.spi.signup.ActivityVoteParticipantSpi;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/11/28
 */
@Service
public class VoteServiceImpl implements VoteService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VoteServiceImpl.class);
    @Resource
    private ZpVoteMapper voteMapper;
    @Resource
    private ZpVoteUserMapper voteUserMapper;
    @Autowired
    private XhyVoteGroupMapper groupMapper;
    @Autowired
    private MemberUserService MemberUserService;
    @Resource
    private ReceiptMessageService receiptMessageService;
    @Resource
    private MessageService messageService;
    @Resource
    private UserService userService;
    @Resource
    private MemberService memberService;
    @Resource
    private ChamberService chamberService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private LoginService loginService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private VoteSignUpCheckSpi voteSignUpCheckSpi;
    @Autowired
    private ActivityVoteLinkSpi activityVoteLinkSpi;
    @Autowired
    private ActivityVoteParticipantSpi activityVoteParticipantSpi;
    @Autowired
    private TaskService taskService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Resource
    private UserQueryService userQueryService;
    @Resource
    private VoteNoticeSupport voteNoticeSupport;
    private static final int MAX_VOTE_ITEMS = 200;
    private static final int MAX_GROUP_NAME_LEN = 32;
    private static final int MAX_VOTE_TITLE_LEN = 200;
    private static final String RESERVED_GROUP_NAME = "其他";

    /**
     * 管理端表决入口统一按 id + 登录租户取数，避免只凭主键改到别的协会数据。
     */
    private ZpVote requireVote(Long id, Integer shId) {
        if (id == null) {
            throw new ValidateException("表决不存在！");
        }
        ZpVote vote = shId == null ? voteMapper.selectByPrimaryKey(id) : voteMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (vote == null || Boolean.TRUE.equals(vote.getDeleted())) {
            throw new ValidateException("表决不存在！");
        }
        return vote;
    }

    /**
     * 分组入口同样按 id + 登录租户取数，兼容内部旧调用（shId 为空时保持原主键查询）。
     */
    private XhyVoteGroup requireGroup(Long id, Integer shId) {
        if (id == null) {
            throw new ValidateException("表决分组不存在！");
        }
        XhyVoteGroup group = shId == null ? groupMapper.selectByPrimaryKey(id) : groupMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (group == null || Boolean.TRUE.equals(group.getDeleted())) {
            throw new ValidateException("表决分组不存在！");
        }
        return group;
    }

    @Override
    public ZpVote addVote(ZpVote vote) {
        return addVote(vote, null);
    }

    @Override
    public ZpVote addVote(ZpVote vote, Integer shId) {
        if (shId != null) {
            vote.setShId(shId);
        }
        XhyVoteGroup voteGroup = requireGroup(vote.getGroupId(), shId);
        vote.setStatus(VoteStatusEnum.PROCESSING.getKey());
        vote.setId(SequenceUtils.getLongSequence());
        vote.setSortOrder(getCount(voteGroup.getShId(), vote.getGroupId()) + 1);
        voteMapper.insertSelective(vote);
        return vote;
    }

    private Integer getCount(Integer shId, Long groupId) {
        ZPExample example = new ZPExample(ZpVote.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("groupId", groupId);
        return voteMapper.selectCountByExample(example);
    }

    @Override
    public void updateVote(ZpVote vote) {
        updateVote(vote, null);
    }

    @Override
    public void updateVote(ZpVote vote, Integer shId) {
        if (shId != null) {
            requireVote(vote.getId(), shId);
            // 表决所属分组也不能被改到其他租户，避免表决与分组跨租户错配
            if (vote.getGroupId() != null) {
                requireGroup(vote.getGroupId(), shId);
            }
            vote.setShId(shId);
        }
        voteMapper.updateByPrimaryKeySelective(vote);
    }

    @Override
    public void updateVoteUser(ZpVoteUser voteUser) {
        voteUserMapper.updateByPrimaryKeySelective(voteUser);
    }

    @Override
    public void deleteVote(Long id) {
        deleteVote(id, null);
    }

    @Override
    public void deleteVote(Long id, Integer shId) {
        if (shId != null) {
            requireVote(id, shId);
        }
        voteMapper.logicDeleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @TaskExecute(taskType = SystemMessageTypeEnum.MESSAGE_VOTE)
    public void addVoteUser(ZpVoteUser voteUser) {
        addVoteUserInternal(voteUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @TaskExecute(taskType = SystemMessageTypeEnum.MESSAGE_VOTE)
    public void addVoteUser(ZpVoteUser voteUser, XhyPrincipal principal) {
        voteUser.setUserId(principal.getUserId());
        voteUser.setMemberId(resolvePrincipalMemberId(principal));
        addVoteUserInternal(voteUser);
    }

    private void addVoteUserInternal(ZpVoteUser voteUser) {
        ZpVote vote = voteMapper.selectByPrimaryKey(voteUser.getVoteId());
        AssertUtils.error(vote == null, "表决不存在！");
        XhyVoteGroup voteGroup = groupMapper.selectByPrimaryKey(vote.getGroupId());
        AssertUtils.error(voteGroup == null, "表决分组不存在！");
        // 表决记录所属协会才是权威租户：忽略请求里的 shId，否则可伪造 shId 绕过"是否已投过"校验并跨协会落库
        voteUser.setShId(vote.getShId());
        //校验是否可以投票
        voteValid(voteUser, vote, voteGroup);
        voteUser.setId(SequenceUtils.getLongSequence());
        voteUserMapper.insertSelective(voteUser);
        //修改消息的处理状态
        receiptMessageService.dealReceipt(voteUser.getShId(), voteUser.getUserId(), vote.getGroupId());
        //修改任务完成状态（executeType=0 时 subject_id 为 userId，与「按会员」任务区分）
        if (voteGroup.getTaskId() != null && isAllVote(voteUser, vote)) {
            finishVoteTaskExecutor(voteGroup, voteUser.getMemberId(), voteUser.getUserId());
        }
    }

    private boolean isAllVote(ZpVoteUser voteUser, ZpVote vote) {
        List<ZpVote> voteList = getVoteListByGroupId(voteUser.getShId(), vote.getGroupId());
        if (voteList.isEmpty()) {
            return true;
        }
        List<Long> voteIds = voteList.stream().map(ZpVote::getId).collect(Collectors.toList());
        Integer votedCount = getGroupVoteRecord(voteUser.getShId(), voteIds, voteUser.getUserId(), voteUser.getMemberId());
        return votedCount >= voteList.size();
    }

    private Integer getGroupVoteRecord(Integer shId, List<Long> voteIds, Long userId, Long memberId) {
        ZPExample example = new ZPExample(ZpVoteUser.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("voteId", voteIds).andEqualTo("userId", userId);
        if (memberId != null && memberId > 0) {
            criteria.andEqualTo("memberId", memberId);
        }
        return voteUserMapper.selectCountByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @TaskExecute(taskType = SystemMessageTypeEnum.MESSAGE_VOTE)
    public void batchSubmit(BatchVoteDto batchVoteDto) {
        batchSubmitInternal(batchVoteDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @TaskExecute(taskType = SystemMessageTypeEnum.MESSAGE_VOTE)
    public void batchSubmit(BatchVoteDto batchVoteDto, XhyPrincipal principal) {
        batchVoteDto.setUserId(principal.getUserId());
        batchVoteDto.setMemberId(resolvePrincipalMemberId(principal));
        batchSubmitInternal(batchVoteDto);
    }

    private void batchSubmitInternal(BatchVoteDto batchVoteDto) {
        //校验批量表决
        List<XhyVoteGroup> voteGroups = batchVoteValid(batchVoteDto);
        //表决结果入库
        List<ZpVoteUser> voteUsers = batchVoteDto.getVoteUsers();
        Date now = new Date();
        voteUsers.forEach(e -> {
            e.setId(SequenceUtils.getLongSequence());
            // 租户/投票人一律以服务端为准：dto.shId 已通过 voteId 归属校验，行内的 shId、userId 都是客户端可伪造的
            e.setShId(batchVoteDto.getShId());
            e.setUserId(batchVoteDto.getUserId());
            e.setMemberId(batchVoteDto.getMemberId());
            e.setCreateTime(now);
            e.setUpdateTime(now);
        });
        voteUserMapper.batchInsertSelectiveWithoutGeneratedKeys(voteUsers);
        for (XhyVoteGroup voteGroup : voteGroups) {
            //修改消息的处理状态
            receiptMessageService.dealReceipt(batchVoteDto.getShId(), batchVoteDto.getUserId(), voteGroup.getId());
            //修改任务完成状态
            if (voteGroup.getTaskId() != null) {
                finishVoteTaskExecutor(voteGroup, batchVoteDto.getMemberId(), batchVoteDto.getUserId());
            }
        }
    }

    /**
     * 表决完成时更新任务执行人：用户任务 subjectId 为 userId，组织架构任务为 memberId
     */
    private void finishVoteTaskExecutor(XhyVoteGroup voteGroup, Long memberId, Long userId) {
        XhyTask task = taskService.taskDetail(voteGroup.getTaskId());
        if (task == null) {
            return;
        }
        if (Integer.valueOf(0).equals(task.getExecuteType()) || Integer.valueOf(4).equals(task.getExecuteType()) || Integer.valueOf(5).equals(task.getExecuteType())) {
            taskService.updateExecutorStatus(voteGroup.getTaskId(), userId, userId);
        } else {
            taskService.updateExecutorStatus(voteGroup.getTaskId(), memberId, userId);
        }
    }

    /**
     * 批量表决校验
     */
    private List<XhyVoteGroup> batchVoteValid(BatchVoteDto batchVoteDto) {
        List<ZpVoteUser> voteUsers = batchVoteDto.getVoteUsers();
        if (CollUtil.isEmpty(voteUsers)) {
            throw new ValidateException("表决列表为空！");
        }
        List<Long> voteIdList = voteUsers.stream().map(ZpVoteUser::getVoteId).distinct().collect(Collectors.toList());
        // 同一表决事项在请求体里重复出现时，后面按行统计会重复计入"本次赞成数"（可绕过区间校验），
        // 且批量插入没有唯一约束、会落下重复票污染统计，故在此直接拒绝
        if (voteIdList.size() != voteUsers.size()) {
            throw new ValidateException("表决事项重复，请检查提交信息！");
        }
        // 1. 获取提交人会员id
        Long memberId = batchVoteDto.getMemberId();
        if (memberId == null) {
            memberId = getLoginMember(batchVoteDto.getUserId());
            batchVoteDto.setMemberId(memberId);
        }
        // 2. 获取批量表决的表决信息
        List<ZpVote> voteList = getVoteByIds(batchVoteDto.getShId(), voteIdList);
        if (CollUtil.isEmpty(voteList) || voteList.size() != voteIdList.size()) {
            throw new ValidateException("表决信息有误，请检查提交信息！");
        }
        // 制作表决id 映射 活动表决
        Map<Long, ZpVote> voteIdMap = voteList.stream().collect(Collectors.toMap(ZpVote::getId, e -> e, (a, b) -> a));
        // Map<groupId, voteId集合>
        Map<Long, List<Long>> voteGroupMap = voteList.stream().collect(Collectors.groupingBy(ZpVote::getGroupId, Collectors.mapping(ZpVote::getId, Collectors.toList())));
        // 3. 获取已参与过表决的用户记录
        List<ZpVoteUser> existVoteUsers = getVoteUserList(batchVoteDto.getShId(), voteIdList);
        // 用表决id分组
        Map<Long, List<ZpVoteUser>> existVoteUserMap = existVoteUsers.stream().collect(Collectors.groupingBy(ZpVoteUser::getVoteId));
        // 4. 获取所有表决分组信息
        List<Long> groupIds = voteList.stream().map(ZpVote::getGroupId).distinct().collect(Collectors.toList());
        List<XhyVoteGroup> voteGroups = selectGroupByIds(groupIds);
        if (CollUtil.isEmpty(voteGroups) || voteGroups.size() != groupIds.size()) {
            throw new ValidateException("表决分组信息有误，请检查提交信息！");
        }
        //构造Map<groupId, group对象>
        Map<Long, XhyVoteGroup> groupMap = voteGroups.stream().collect(Collectors.toMap(XhyVoteGroup::getId, e -> e, (a, b) -> a));
        // 5. 校验表决各项目状态
        for (ZpVote vote : voteList) {
            //状态是否可表决
            if (vote.getStatus() == 0) {
                throw new ValidateException("提交失败，%s表决未开始！", vote.getTitle());
            }
            if (vote.getStatus() == -1 || vote.getStatus() == 2) {
                throw new ValidateException("提交失败，%s表决已结束！", vote.getTitle());
            }
            //是否超出应投票人数
            int voteUserNum = existVoteUserMap.getOrDefault(vote.getId(), new ArrayList<>()).size();
            int totalVoteNum = voteUserNum + vote.getPassTicketIncr() + vote.getRejectTicketIncr() + vote.getDropTicketIncr();
            Integer voteLimit = getVoteLimit(vote, groupMap.get(vote.getGroupId()));
            if (voteLimit != null && voteLimit != -1 && totalVoteNum + 1 > voteLimit) {
                throw new ValidateException("抱歉您无法投票表决, 当前表决人数已超过设定上限!");
            }
        }
        // 6. 校验分组信息
        for (XhyVoteGroup voteGroup : voteGroups) {
            // 分组是否设置了结束时间 时间是否已结束
            if (voteGroup.getEndTime() != null && voteGroup.getEndTime().getTime() < System.currentTimeMillis()) {
                throw new ValidateException(String.format("%s表决时间已结束！", voteGroup.getGroupName()));
            }
            if (voteGroup.getStartTime() != null && voteGroup.getStartTime().getTime() > System.currentTimeMillis()) {
                throw new ValidateException(String.format("%s表决未开始！", voteGroup.getGroupName()));
            }
            //如果表决关联了组织架构 则以表决的组织架构为准 不再使用关联活动的组织架构
            checkFinalCommentRoster(voteGroup, batchVoteDto.getUserId());
            if (isActivityVoteGroup(voteGroup)) {
                // 活动表决任务：只认"任务名单 + 仍是已报名代表"，与单条提交同一套口径
                checkActivityVoteRoster(voteGroup, batchVoteDto.getUserId());
            } else if (voteGroup.getOrgId() == null) {
                //表决关联活动的相关校验
                voteSignUpCheckSpi.checkIsCompanyDelegate(voteGroup.getShId(), voteGroup.getId(), batchVoteDto.getUserId(), memberId);
            } else {
                //判断提交人是否属于待表决人员 待表决人员以表决创建时的组织架构成员为准
                checkOrgVote(voteGroup.getOrgId(), voteGroup.getTaskId(), memberId, batchVoteDto.getUserId(), voteGroupMap.get(voteGroup.getId()));
            }
        }
        // 7. 校验用户是否已表决过
        final Long currentMemberId = memberId;
        final Long currentUserId = batchVoteDto.getUserId();
        for (ZpVoteUser voteUser : voteUsers) {
            Long voteId = voteUser.getVoteId();
            ZpVote zpVote = voteIdMap.get(voteId);
            if (zpVote == null) {
                throw new ValidateException("参数错误，表决不存在！");
            }
            List<ZpVoteUser> existVoteUserList = existVoteUserMap.getOrDefault(voteId, new ArrayList<>());
            // 该用户是否投过
            Optional<ZpVoteUser> existVoteUser = 
            //有会员身份时以会员身份为准，没有会员时用userId做筛选
            existVoteUserList.stream().filter(a -> currentMemberId > 0 ? Objects.equals(currentMemberId, a.getMemberId()) : Objects.equals(currentUserId, a.getUserId())).findAny();
            if (existVoteUser.isPresent() && groupMap.get(zpVote.getGroupId()).getOrgId() != null) {
                throw new BizException(String.format("您已参与%s表决，请勿重复表决！", zpVote.getTitle()));
            }
        }
        // 8. 分组要求手写签名时，每条表决记录须携带 signPic；开启填写表决意见时反对须填 voteNote
        for (ZpVoteUser voteUser : voteUsers) {
            ZpVote zpVote = voteIdMap.get(voteUser.getVoteId());
            if (zpVote == null) {
                continue;
            }
            XhyVoteGroup vg = groupMap.get(zpVote.getGroupId());
            if (vg != null && Boolean.TRUE.equals(vg.getHandSigned()) && StrUtil.isBlank(voteUser.getSignPic())) {
                throw new ValidateException("本表决须手写签名，请先完成签名后再提交");
            }
            checkNeedVoteNote(voteUser, vg);
        }
        // 9. 赞成数区间：按「本人本组累计赞成数」校验，仅批量表决且配了区间时生效
        validateGroupPassLimit(batchVoteDto, groupMap);
        return voteGroups;
    }

    /**
     * 批量提交的赞成数区间校验。口径 = 该投票人在本组「已投 + 本次」的累计赞成条数，
     * 与投票页顶部「赞成 X」一致；只对配了区间且按批量表决处理的分组生效，未配置的分组零影响。
     */
    private void validateGroupPassLimit(BatchVoteDto batchVoteDto, Map<Long, XhyVoteGroup> groupMap) {
        Map<Long, XhyVoteGroup> limitedGroupMap = groupMap.values().stream().filter(this::isBatchVoteGroup).filter(g -> g.getPassLimitMin() != null || g.getPassLimitMax() != null).collect(Collectors.toMap(XhyVoteGroup::getId, g -> g, (a, b) -> a));
        if (limitedGroupMap.isEmpty()) {
            return;
        }
        // 已投赞成票可能落在本次没提交的事项上，所以按"分组全部事项"取，不能只用本次提交的 voteId
        ZPExample groupVoteExample = new ZPExample(ZpVote.class);
        groupVoteExample.or().andEqualTo("shId", batchVoteDto.getShId()).andIn("groupId", new ArrayList<>(limitedGroupMap.keySet())).andEqualTo("deleted", false);
        Map<Long, Long> groupIdByVoteId = voteMapper.selectByExample(groupVoteExample).stream().filter(vote -> vote.getId() != null && vote.getGroupId() != null).collect(Collectors.toMap(ZpVote::getId, ZpVote::getGroupId, (a, b) -> a));
        // 本次提交里各分组的赞成条数
        Map<Long, Integer> currentPassMap = new HashMap<>();
        for (ZpVoteUser voteUser : batchVoteDto.getVoteUsers()) {
            Long groupId = groupIdByVoteId.get(voteUser.getVoteId());
            if (groupId != null && Objects.equals(voteUser.getVoteStatus(), 1)) {
                currentPassMap.merge(groupId, 1, Integer::sum);
            }
        }
        // 本人已投的赞成票一次查出，在内存按分组汇总（禁止逐组查库）
        List<ZpVoteUser> passedVotes = selectUserPassedVotes(batchVoteDto.getShId(), new ArrayList<>(groupIdByVoteId.keySet()), batchVoteDto.getUserId(), batchVoteDto.getMemberId());
        Map<Long, Integer> existPassMap = new HashMap<>();
        for (ZpVoteUser passedVote : passedVotes) {
            Long groupId = groupIdByVoteId.get(passedVote.getVoteId());
            if (groupId != null) {
                existPassMap.merge(groupId, 1, Integer::sum);
            }
        }
        for (XhyVoteGroup voteGroup : limitedGroupMap.values()) {
            int totalPass = existPassMap.getOrDefault(voteGroup.getId(), 0) + currentPassMap.getOrDefault(voteGroup.getId(), 0);
            Integer passLimitMax = voteGroup.getPassLimitMax();
            Integer passLimitMin = voteGroup.getPassLimitMin();
            if (passLimitMax != null && totalPass > passLimitMax) {
                throw new ValidateException(String.format("本表决最多选择%s个赞成，当前%s个", passLimitMax, totalPass));
            }
            if (passLimitMin != null && totalPass < passLimitMin) {
                throw new ValidateException(String.format("本表决至少选择%s个赞成，当前%s个", passLimitMin, totalPass));
            }
        }
    }

    /**
     * 单条提交的赞成上限校验（防绕过）：不拦的话可以绕开批量提交，逐条把事项全投赞成。
     * 只拦"本次投赞成且累计会超上限"，反对/弃权不增加赞成数、不拦；下限需要整组结果，单条判断不了。
     */
    private void validateSinglePassLimit(ZpVoteUser voteUser, ZpVote vote, XhyVoteGroup voteGroup) {
        if (!isBatchVoteGroup(voteGroup) || voteGroup.getPassLimitMax() == null || !Objects.equals(voteUser.getVoteStatus(), 1)) {
            return;
        }
        // 先取本组全部表决事项，再统计本人已投赞成数（各一次查询；单条提交频次低，可接受）
        ZPExample groupVoteExample = new ZPExample(ZpVote.class);
        groupVoteExample.or().andEqualTo("shId", vote.getShId()).andEqualTo("groupId", vote.getGroupId()).andEqualTo("deleted", false);
        List<Long> groupVoteIds = voteMapper.selectByExample(groupVoteExample).stream().map(ZpVote::getId).collect(Collectors.toList());
        int passedCount = selectUserPassedVotes(vote.getShId(), groupVoteIds, voteUser.getUserId(), voteUser.getMemberId()).size();
        if (passedCount + 1 > voteGroup.getPassLimitMax()) {
            throw new ValidateException(String.format("本表决最多选择%s个赞成，当前%s个", voteGroup.getPassLimitMax(), passedCount));
        }
    }

    /**
     * 分组开启「填写表决意见」时，反对票须填写 voteNote
     */
    private void checkNeedVoteNote(ZpVoteUser voteUser, XhyVoteGroup voteGroup) {
        if (voteGroup == null || voteUser == null) {
            return;
        }
        if (Boolean.TRUE.equals(voteGroup.getNeedVoteNote()) && Objects.equals(voteUser.getVoteStatus(), 2) && StrUtil.isBlank(voteUser.getVoteNote())) {
            throw new ValidateException("请填写表决意见");
        }
    }

    private List<ZpVote> getVoteByIds(Integer shId, List<Long> voteIdList) {
        ZPExample example = new ZPExample(ZpVote.class);
        example.or().andEqualTo("shId", shId).andIn("id", voteIdList).andEqualTo("deleted", false);
        return voteMapper.selectByExample(example);
    }

    private List<ZpVoteUser> getVoteUserList(Integer shId, List<Long> voteIdList) {
        if (CollUtil.isEmpty(voteIdList)) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(ZpVoteUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("voteId", voteIdList);
        return voteUserMapper.selectByExample(example);
    }

    /**
     * 校验是否可以投票表决
     */
    private void checkVoteLimit(ZpVote vote, XhyVoteGroup voteGroup) {
        List<ZpVoteUser> voteUsers = getVoteUsers(vote.getShId(), vote.getId());
        // 未做限制
        Integer voteLimit = getVoteLimit(vote, voteGroup);
        if (voteLimit == null || voteLimit == -1) {
            return;
        }
        // 超过设定上限
        int totalNum = voteUsers.size() + vote.getPassTicketIncr() + vote.getRejectTicketIncr() + vote.getDropTicketIncr();
        if (totalNum >= voteLimit) {
            throw new ValidateException("抱歉您无法投票表决, 当前表决人数已超过设定上限!");
        }
    }

    @Override
    public Map<String, Object> getVoteList(Integer shId, String keyword, Long groupId, Integer page, Integer size, Integer status) {
        //获取带结果的投票信息
        PageHelper.startPage(page, size);
        List<ZpVote> voteList = getVoteList(shId, keyword, groupId, status);
        if (voteList.isEmpty()) {
            return null;
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(voteList).getTotal()));
        map.put("list", voteList);
        map.put("showVoteAnswer", globalConfig.getShowVoteAnswer());
        return map;
    }

    @Override
    public List<ZpVote> getVoteList(Integer shId, String keyword, Long groupId, Integer status) {
        //获取投票信息
        List<ZpVote> voteList = getList(shId, keyword, groupId, status);
        if (voteList.isEmpty()) {
            return voteList;
        }
        // 计算投票数量（务须用 zp_vote 主键 id；voteId 为 @Transient，查询结果多为 null，会导致统计永远为空）
        List<Long> voteIds = voteList.stream().map(ZpVote::getId).collect(Collectors.toList());
        List<StatVoteVo> voList = voteUserMapper.statVotes(shId, voteIds);
        Map<Long, StatVoteVo> voMap = voList.stream().collect(Collectors.toMap(StatVoteVo::getVoteId, e -> e));
        fillVoteStats(voteList, voMap);
        return voteList;
    }

    public List<ZpVote> getList(Integer shId, String keyword, Long groupId, Integer status) {
        return voteMapper.getVoteList(shId, keyword, groupId, status);
    }

    @Override
    public String exportList(Integer shId, String keyword, Long groupId, Integer status) {
        XhyVoteGroup voteGroup = groupMapper.selectByPrimaryKey(groupId);
        List<ZpVote> voteList = getList(shId, keyword, groupId, status);
        AssertUtils.error(CollUtil.isEmpty(voteList), "暂无数据！");
        List<Long> voteIds = voteList.stream().map(ZpVote::getId).collect(Collectors.toList());
        List<StatVoteVo> voList = voteUserMapper.statVotes(shId, voteIds);
        Map<Long, StatVoteVo> voMap = voList.stream().collect(Collectors.toMap(StatVoteVo::getVoteId, e -> e));
        List<VoteExportBo> dtoList =  // 如果有 voteId
        //实际表决人数
        //设置的表决人数
        voteList.stream().map(e -> {
            StatVoteVo vo = voMap.get(e.getId());
            VoteExportBo dto = new VoteExportBo();
            dto.setVoteTitle(e.getTitle());
            if (vo == null) {
                vo = new StatVoteVo();
                vo.setVoteId(e.getId());
                vo.setRealCount(0);
                vo.setPassCount(0);
                vo.setRejectCount(0);
                vo.setDropCount(0);
            }
            int totalCount = vo.getRealCount();
            int voteLimit = getVoteLimit(e, voteGroup);
            totalCount = Math.max(totalCount, voteLimit);
            dto.setVoteTime(vo.getCreateTime());
            dto.setTotalCount(totalCount + e.getDropTicketIncr() + e.getPassTicketIncr() + e.getRejectTicketIncr());
            dto.setRealCount(vo.getRealCount() + e.getPassTicketIncr() + e.getRejectTicketIncr() + e.getDropTicketIncr());
            dto.setPassCount(vo.getPassCount() + e.getPassTicketIncr());
            dto.setRejectCount(vo.getRejectCount() + e.getRejectTicketIncr());
            dto.setDropCount(vo.getDropCount() + e.getDropTicketIncr());
            int notCount = dto.getTotalCount() - dto.getRealCount();
            dto.setNotCount(Math.max(notCount, 0));
            dto.setActRate(dto.getTotalCount() == 0 ? "0" : Math.round((float) dto.getRealCount() / dto.getTotalCount() * 100) + "%");
            dto.setPassRate(dto.getRealCount() == 0 ? "0" : Math.round((float) dto.getPassCount() / dto.getRealCount() * 100) + "%");
            VoteStatusEnum voteStatusEnum = VoteStatusEnum.getByKey(e.getStatus());
            dto.setResult(voteStatusEnum != null ? voteStatusEnum.getDesc() : "");
            return dto;
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(dtoList, voteGroup.getGroupName() + "-结果导出", null, VoteExportBo.class);
        return cosClientUtils.uploadFile(bytes, shId, voteGroup.getGroupName(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public Map<String, Object> getGroupList(Integer shId, String keyword, Integer page, Integer size) {
        ZPExample example = new ZPExample(XhyVoteGroup.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("outside", 0);
        if (StringUtils.isNotBlank(keyword)) {
            criteria.andLike("keyword", "%" + keyword + "%");
        }
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<XhyVoteGroup> voteGroups = groupMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>();
        map.put("list", voteGroups);
        map.put("total", ((int) PageInfo.of(voteGroups).getTotal()));
        return map;
    }

    /**
     * 批量更新表决项状态 仅限未完成的项目
     * @param groupId
     * @param status
     */
    @Override
    public void batchUpdateVoteStatus(Long groupId, int status) {
        ZPExample example = new ZPExample(ZpVote.class);
        example.or().andEqualTo("groupId", groupId).andEqualTo("deleted", false).andIn("status", Arrays.asList(VoteStatusEnum.NOT_STARTED.getKey(), VoteStatusEnum.PROCESSING.getKey()));
        ZpVote record = new ZpVote();
        record.setStatus(status);
        record.setUpdateTime(new Date());
        voteMapper.updateByExampleSelective(record, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addGroup(XhyVoteGroup group) {
        // 赞成数区间先校验：避免把 0 或 最少>最多 的配置存进去，等投票时才暴露
        validatePassLimit(group);
        // 组织归属先校验，避免分组已插入后才失败回滚
        TkOrganization organization = null;
        if (group.getOrgId() != null) {
            AssertUtils.error(group.getShId() == null, "协会ID不能为空");
            organization = organizationService.getById(group.getOrgId());
            // 组织架构必须属于当前租户，避免把表决任务挂到其他协会的组织上
            AssertUtils.error(organization == null || !Objects.equals(organization.getShId(), group.getShId()), "组织架构不存在！请检查提交数据");
        }
        // 1.创建表决分组
        group.setId(SequenceUtils.getLongSequence());
        group.setCreateTime(new Date());
        // 当 orgId 为空时不创建任务，因此 taskId 也应保持为空
        if (group.getOrgId() != null) {
            Long taskId = SequenceUtils.getLongSequence();
            group.setTaskId(taskId);
        } else {
            group.setTaskId(null);
        }
        groupMapper.insertSelective(group);
        // 2.根据关联的组织架构创建任务
        if (organization != null) {
            XhyTask task = new XhyTask();
            Long taskId = group.getTaskId();
            task.setId(taskId);
            task.setShId(group.getShId());
            task.setExecuteType(organization.getJobType());
            task.setOrgId(group.getOrgId());
            task.setStartTime(group.getStartTime());
            task.setEndTime(group.getEndTime());
            task.setTitle(group.getGroupName());
            task.setLinkId(group.getId());
            task.setLinkType(SystemMessageTypeEnum.MESSAGE_VOTE.getType());
            // 表决侧写入 source_biz_type 冗余字段（终评=finalCommentVote），task 域据此区分终评任务，无需反查表决域
            task.setSourceBizType(Boolean.TRUE.equals(group.getOutside()) ? TaskService.SOURCE_BIZ_FINAL_COMMENT_VOTE : TaskService.SOURCE_BIZ_NORMAL_VOTE);
            taskService.createTask(task);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addGroup(XhyVoteGroup group, Integer shId) {
        // 创建入口的租户只认登录态，body 里的 shId 不参与落库
        group.setShId(shId);
        addGroup(group);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(Long groupId) {
        XhyVoteGroup group = groupMapper.selectByPrimaryKey(groupId);
        if (group == null) {
            return;
        }
        if (group.getTaskId() != null) {
            taskService.deleteTask(Collections.singletonList(group.getTaskId()));
        }
        groupMapper.logicDeleteById(groupId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(Long groupId, Integer shId) {
        requireGroup(groupId, shId);
        deleteGroup(groupId);
    }

    @Override
    public List<ZpVote> getVoteListWithVoteInfo(Integer shId, Long groupId, Long userId) {
        return getVoteListWithVoteInfo(shId, groupId, userId, getLoginMember(userId));
    }

    @Override
    public List<ZpVote> getVoteListWithVoteInfo(Integer shId, Long groupId, XhyPrincipal principal) {
        return getVoteListWithVoteInfo(shId, groupId, principal.getUserId(), resolvePrincipalMemberId(principal));
    }

    private List<ZpVote> getVoteListWithVoteInfo(Integer shId, Long groupId, Long userId, Long memberId) {
        XhyVoteGroup voteGroup = groupMapper.selectByPrimaryKey(groupId);
        AssertUtils.error(voteGroup == null || voteGroup.getDeleted(), "未找到表决分组信息");
        return voteMapper.getGroupVoteListWithVoteInfo(shId, groupId, userId, memberId);
    }

    @Override
    public String freshVoteCode(Integer shId, Long groupId) {
        XhyVoteGroup voteGroup = requireGroup(groupId, shId);
        if (StringUtils.isNotBlank(voteGroup.getVoteCode())) {
            return voteGroup.getVoteCode();
        }
        String path = "package-vote/pages/batchResolve/batchResolve";
        TkChamber chamber = chamberService.findById(shId);
        //生成活动小程序码
        String code = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), groupId.toString(), false);
        groupMapper.updateById(groupId, "vote_code", code);
        return code;
    }

    @Override
    public XhyVoteGroup groupDetail(Integer shId, Long groupId) {
        XhyVoteGroup voteGroup = shId == null ? groupMapper.selectByPrimaryKey(groupId) : groupMapper.selectByPrimaryKeyWithTenant(groupId, shId);
        if (voteGroup == null || Boolean.TRUE.equals(voteGroup.getDeleted())) {
            return null;
        }
        Integer voteLimit = getVoteLimit(null, voteGroup);
        voteGroup.setVoteLimit(voteLimit);
        return voteGroup;
    }

    @Override
    public Map<String, Object> groupByExecutor(Integer shId, Long executorId, XhyPrincipal principal) {
        AssertUtils.check(executorId != null, "任务执行人id不能为空");
        XhyTaskExecutor executor = taskService.getExecutorById(executorId);
        AssertUtils.error(executor == null || !Objects.equals(executor.getShId(), shId) || Boolean.TRUE.equals(executor.getDeleted()), "表决任务不存在");
        XhyTask task = taskService.taskDetail(executor.getTaskId());
        AssertUtils.error(task == null || !Objects.equals(task.getShId(), shId), "表决任务不存在");
        AssertUtils.error(!Objects.equals(task.getLinkType(), SystemMessageTypeEnum.MESSAGE_VOTE.getType()) || task.getLinkId() == null, "非议事表决任务");
        Long groupId = task.getLinkId();
        XhyVoteGroup group = groupDetail(shId, groupId);
        AssertUtils.error(group == null, "表决已失效或不存在");
        List<ZpVote> votes = getVoteListWithVoteInfo(shId, groupId, principal);
        Map<String, Object> result = new HashMap<>(8);
        result.put("groupId", groupId);
        result.put("group", group);
        result.put("task", task);
        result.put("votes", votes);
        result.put("sourceBizType", taskService.getSourceBizType(task.getId()));
        result.put("executorId", executorId);
        result.put("executeStatus", executor.getExecuteStatus());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGroup(XhyVoteGroup group) {
        // 赞成数区间允许清空（空=不限制），但填了就必须是正整数且 最少 ≤ 最多
        validatePassLimit(group);
        Date now = new Date();
        // 先校验任务归属再落库，避免分组已更新后才失败回滚
        XhyTask existTask = null;
        if (group.getTaskId() != null) {
            existTask = taskService.taskDetail(group.getTaskId());
            // 任务必须属于当前分组租户，避免借 taskId 改到其他协会的任务
            AssertUtils.error(existTask == null || (group.getShId() != null && !Objects.equals(existTask.getShId(), group.getShId())), "任务不存在！");
        }
        group.setUpdateTime(now);
        groupMapper.updateByIdWithNull(group);
        //同步更新任务信息
        if (existTask != null) {
            XhyTask task = new XhyTask();
            task.setId(group.getTaskId());
            task.setStartTime(group.getStartTime());
            task.setEndTime(group.getEndTime());
            task.setTitle(group.getGroupName());
            task.setUpdateTime(now);
            taskService.updateTaskWithNull(task);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGroup(XhyVoteGroup group, Integer shId) {
        // 全量保存前先按 id + 登录租户校验，防止拿着别家分组 id 覆盖数据
        requireGroup(group.getId(), shId);
        group.setShId(shId);
        updateGroup(group);
    }

    @Override
    public void updateGroupSwitch(XhyVoteGroup group, XhyPrincipal principal, Integer shId) {
        AssertUtils.error(group == null || group.getId() == null, "表决分组id不能为空");
        // 租户显式传入时优先用 @RequestShId；不再信任请求体里的 shId
        Integer loginShId = shId != null ? shId : (principal == null ? null : principal.getShId());
        XhyVoteGroup exist = requireGroup(group.getId(), loginShId);
        // 只装三个开关：局部更新绝不能走 updateByIdWithNull（那里 null 即置空，会连带清掉表决时间与赞成数区间）
        XhyVoteGroup patch = new XhyVoteGroup();
        patch.setId(exist.getId());
        patch.setShId(exist.getShId());
        patch.setHandSigned(group.getHandSigned());
        patch.setNoAbstain(group.getNoAbstain());
        patch.setNeedVoteNote(group.getNeedVoteNote());
        patch.setUpdateTime(new Date());
        // selective 只更新非 null 字段：false 也是非 null，所以“关”能写进去；没传的开关保持库值
        groupMapper.updateByPrimaryKeySelective(patch);
    }

    /**
     * 校验赞成数区间：两端都可空（空=不限制），填了就必须是正整数且最少不大于最多。
     * 具体限制的判定在 batchVoteValid（整组批量提交）与 voteValid（单条提交，只拦上限）。
     */
    private void validatePassLimit(XhyVoteGroup group) {
        Integer passLimitMin = group.getPassLimitMin();
        Integer passLimitMax = group.getPassLimitMax();
        // 0 和负数没有业务含义，放行会被当成"限制 0 个赞成"，等于把分组锁死
        AssertUtils.error(passLimitMin != null && passLimitMin <= 0, "最少赞成数必须为正整数");
        AssertUtils.error(passLimitMax != null && passLimitMax <= 0, "最多赞成数必须为正整数");
        AssertUtils.error(passLimitMin != null && passLimitMax != null && passLimitMin > passLimitMax, "最少赞成数不能大于最多赞成数");
    }

    /**
     * 分组是否按「批量表决」处理：vote_style 库中可空，前端按 voteStyle || 2 展示，
     * 后端必须同样把空当批量，否则界面显示了区间限制、提交时却不校验
     */
    private boolean isBatchVoteGroup(XhyVoteGroup voteGroup) {
        return voteGroup != null && (voteGroup.getVoteStyle() == null || Objects.equals(voteGroup.getVoteStyle(), 2));
    }

    /**
     * 查询某人在指定表决事项里已投的赞成票（统计"本人本组已投赞成数"用）。
     * 批量与单次两个入口共用；由调用方按分组在内存汇总，调用方只在一次请求里调一次，避免循环查库。
     */
    private List<ZpVoteUser> selectUserPassedVotes(Integer shId, List<Long> voteIds, Long userId, Long memberId) {
        // 没有投票人身份时必须直接返回，否则条件里缺 user/member 会把全组所有人的赞成票都统计进来
        boolean hasIdentity = userId != null || (memberId != null && memberId > 0);
        if (CollUtil.isEmpty(voteIds) || !hasIdentity) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(ZpVoteUser.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("voteId", voteIds).andEqualTo("voteStatus", 1);
        // 与 getGroupVoteRecord 口径一致：有会员身份时同时限定会员，避免同一账号在不同单位间串票
        if (userId != null) {
            criteria.andEqualTo("userId", userId);
        }
        if (memberId != null && memberId > 0) {
            criteria.andEqualTo("memberId", memberId);
        }
        return voteUserMapper.selectByExample(example);
    }

    @Override
    public void updateProceedStatus(Long id) {
        updateProceedStatus(id, null);
    }

    @Override
    public void updateProceedStatus(Long id, Integer shId) {
        ZpVote vote = requireVote(id, shId);
        if (vote.getStatus() == 2 || vote.getStatus() == -1) {
            throw new ValidateException("表决已完成，无法修改状态！");
        }
        vote.setStatus(1);
        voteMapper.updateByPrimaryKeySelective(vote);
    }

    @Override
    public Map<String, Object> getVoteUserList(VoteExportDto exportDto) {
        PageHelper.startPage(exportDto.getPage(), exportDto.getSize());
        List<ZpVoteUser> voteUserList = voteUserMapper.getVoteUserList(exportDto.getShId(), exportDto.getVoteId(), exportDto.getVoteStatus(), exportDto.getMemberName());
        MemberUserService.disposeJobName(exportDto.getShId(), voteUserList);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(voteUserList).getTotal()));
        map.put("list", voteUserList);
        return map;
    }

    private List<ZpVoteUser> getVoteUsers(Integer shId, Long voteId) {
        ZPExample example = new ZPExample(ZpVoteUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("voteId", voteId);
        example.setOrderByClause("create_time desc");
        List<ZpVoteUser> voteUserList = voteUserMapper.selectByExample(example);
        MemberUserService.disposeJobName(shId, voteUserList);
        return voteUserList;
    }

    @Override
    public void deleteVoteUser(Long id) {
        deleteVoteUser(id, null);
    }

    @Override
    public void deleteVoteUser(Long id, Integer shId) {
        if (shId != null) {
            ZpVoteUser voteUser = voteUserMapper.selectByPrimaryKeyWithTenant(id, shId);
            if (voteUser == null || Boolean.TRUE.equals(voteUser.getDeleted())) {
                throw new ValidateException("表决结果不存在！");
            }
        }
        voteUserMapper.logicDeleteById(id);
    }

    @Override
    public StatVoteVo statVote(Integer shId, Long voteId) {
        ZpVote vote = requireVote(voteId, shId);
        StatVoteVo vo = voteUserMapper.statVote(shId, voteId);
        //投票总人数
        vo.setRealCount(vo.getRealCount() + vote.getPassTicketIncr() + vote.getRejectTicketIncr() + vote.getDropTicketIncr());
        //获取限制人数
        XhyVoteGroup voteGroup = groupMapper.selectByPrimaryKey(vote.getGroupId());
        Integer voteLimit = getVoteLimit(vote, voteGroup);
        //应表决人数 限制人数时取限制人数 不限制时取投票总人数
        Integer totalCount = voteLimit == null || voteLimit == -1 ? vo.getRealCount() : voteLimit;
        vo.setTotalCount(totalCount);
        vo.setPassCount(vo.getPassCount() + vote.getPassTicketIncr());
        vo.setRejectCount(vo.getRejectCount() + vote.getRejectTicketIncr());
        vo.setDropCount(vo.getDropCount() + vote.getDropTicketIncr());
        vo.setPassTicketIncr(vote.getPassTicketIncr());
        vo.setRejectTicketIncr(vote.getRejectTicketIncr());
        vo.setDropTicketIncr(vote.getDropTicketIncr());
        return vo;
    }

    @Override
    public AdminStatVoteVo statAdminVote(Integer shId, Long voteId, XhyPrincipal principal) {
        AssertUtils.error(principal == null || principal.getPrincipalType() != PrincipalType.ADMIN.getType() || principal.getShId() == null || !Objects.equals(principal.getShId(), shId), "无权访问该表决！");
        AdminStatVoteVo vo = voteMapper.selectAdminStatVote(principal.getShId(), voteId);
        AssertUtils.error(vo == null, "表决不存在或已删除！");
        BeanUtils.copyProperties(statVote(principal.getShId(), voteId), vo, "voteId", "createTime");
        return vo;
    }

    @Override
    public void saveSupervisorSign(Long voteId, String supervisorSignPic, XhyPrincipal principal) {
        saveSupervisorSign(voteId, supervisorSignPic, principal, principal == null ? null : principal.getShId());
    }

    @Override
    public void saveSupervisorSign(Long voteId, String supervisorSignPic, XhyPrincipal principal, Integer shId) {
        AssertUtils.error(principal == null || principal.getPrincipalType() != PrincipalType.ADMIN.getType() || shId == null || !Objects.equals(principal.getShId(), shId), "无权操作该表决！");
        AssertUtils.error(voteId == null, "表决id不能为空！");
        supervisorSignPic = StrUtil.trim(supervisorSignPic);
        AssertUtils.error(StrUtil.isBlank(supervisorSignPic) || supervisorSignPic.length() > 500 || !XhyStorageUrlUtils.isTrustedStorageUrl(supervisorSignPic), "签名图片地址不合法！");
        int updated = voteMapper.saveSupervisorSign(shId, voteId, supervisorSignPic);
        AssertUtils.error(updated != 1, "表决不存在、已删除或监票员已签名，不能修改！");
    }

    /**
     * 我的投票列表
     */
    @Override
    public Map<String, Object> getMyVoteList(Integer shId, Long userId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpVote> voteList = voteMapper.getMyVoteList(shId, userId);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(voteList).getTotal()));
        map.put("list", voteList);
        return map;
    }

    @Override
    public ZpVote findById(Long id) {
        return voteMapper.selectByPrimaryKey(id);
    }

    private ZpVoteUser getVoteRecord(Integer shId, Long voteId, Long userId, Long memberId) {
        ZPExample example = new ZPExample(ZpVoteUser.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("voteId", voteId).andEqualTo("userId", userId);
        if (memberId != null && memberId > 0) {
            criteria.andEqualTo("memberId", memberId);
        }
        return voteUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpVote findByUserId(Integer shId, Long voteId, Long userId, Long memberId) {
        // 管理端详情也走这里，必须按登录租户取表决，避免只凭 voteId 读到他租户数据
        ZpVote vote = shId == null ? voteMapper.selectByPrimaryKey(voteId) : voteMapper.selectByPrimaryKeyWithTenant(voteId, shId);
        if (vote == null) {
            return null;
        }
        // 人数限制、手签等已迁移至分组；后台详情不传 userId，也需回填分组配置
        fillVoteGroupConfig(vote);
        if (userId != null) {
            //表决意见
            ZpVoteUser voteUser = this.getVoteRecord(shId, voteId, userId, memberId);
            if (voteUser != null) {
                vote.setVoteStatus(voteUser.getVoteStatus());
                vote.setVoteNote(voteUser.getVoteNote());
                vote.setDealResult(voteUser.getDealResult());
            }
            //如果内容中包含变量，则进行替换
            if (CommonUtil.isNotBlank(vote.getContent()) && vote.getContent().contains("#{")) {
                XhyUser user = userService.getById(userId);
                if (user != null) {
                    XhyMember member = memberService.getMemberById(memberId);
                    String content = VarReplaceBo.builder().content(vote.getContent()).companyName(user.getCompanyName()).username(user.getUsername()).jobName(member == null ? null : member.getJobName()).build().formatContent();
                    vote.setContent(content);
                }
            }
        }
        return vote;
    }

    /**
     * 用分组配置覆盖表决详情中的手签、人数限制、反对意见、禁止弃权
     */
    private void fillVoteGroupConfig(ZpVote vote) {
        if (vote.getGroupId() == null) {
            return;
        }
        XhyVoteGroup voteGroup = groupMapper.selectByPrimaryKey(vote.getGroupId());
        if (voteGroup == null) {
            return;
        }
        vote.setVoteLimit(getVoteLimit(vote, voteGroup));
        vote.setHandSigned(voteGroup.getHandSigned());
        vote.setNeedVoteNote(voteGroup.getNeedVoteNote());
        vote.setNoAbstain(voteGroup.getNoAbstain());
    }

    @Override
    public ZpVote findByUserId(Integer shId, Long voteId, XhyPrincipal principal) {
        return findByUserId(shId, voteId, principal.getUserId(), resolvePrincipalMemberId(principal));
    }

    public void voteValid(ZpVoteUser voteUser, ZpVote vote, XhyVoteGroup voteGroup) {
        Long memberId = voteUser.getMemberId();
        if (memberId == null) {
            memberId = getLoginMember(voteUser.getUserId());
        }
        voteUser.setMemberId(memberId);
        if (vote.getStatus() == 0) {
            throw new ValidateException("表决未开始！");
        }
        if (vote.getStatus() == -1 || vote.getStatus() == 2) {
            throw new ValidateException("表决已结束！");
        }
        //分组是否设置了结束时间 时间是否已结束
        if (voteGroup.getEndTime() != null && voteGroup.getEndTime().getTime() < System.currentTimeMillis()) {
            throw new ValidateException("表决时间已结束！");
        }
        if (voteGroup.getStartTime() != null && voteGroup.getStartTime().getTime() > System.currentTimeMillis()) {
            throw new ValidateException(String.format("%s表决未开始！", voteGroup.getGroupName()));
        }
        ZpVoteUser user = this.getVoteRecord(voteUser.getShId(), voteUser.getVoteId(), voteUser.getUserId(), memberId);
        if (user != null) {
            throw new ValidateException("您已参与表决，请勿重复表决！");
        }
        if (Boolean.TRUE.equals(voteGroup.getHandSigned()) && StrUtil.isBlank(voteUser.getSignPic())) {
            throw new ValidateException("本表决须手写签名，请先完成签名后再提交");
        }
        checkNeedVoteNote(voteUser, voteGroup);
        //如果表决关联了组织架构 则以表决的组织架构为准 不再使用关联活动的组织架构
        checkFinalCommentRoster(voteGroup, voteUser.getUserId());
        if (isActivityVoteGroup(voteGroup)) {
            // 活动表决任务：名单=发起时的已报名参会代表快照，且投票时复核"仍是已报名代表"；
            // 需求明确表决人范围不按组织架构，故不再走 checkIsCompanyDelegate / checkOrgVote
            checkActivityVoteRoster(voteGroup, voteUser.getUserId());
        } else if (voteGroup.getOrgId() == null) {
            //表决关联活动的相关校验
            voteSignUpCheckSpi.checkIsCompanyDelegate(vote.getShId(), vote.getGroupId(), voteUser.getUserId(), memberId);
        } else {
            //判断提交人是否属于待表决人员 待表决人员以表决创建时的组织架构成员为准
            checkOrgVote(voteGroup.getOrgId(), voteGroup.getTaskId(), memberId, voteUser.getUserId(), Collections.singletonList(vote.getId()));
        }
        // 检测是否超过投票限制
        checkVoteLimit(vote, voteGroup);
        // 赞成数上限：单条提交也要拦，否则可逐条提交绕过批量提交的区间校验
        validateSinglePassLimit(voteUser, vote, voteGroup);
    }

    /**
     * 项目评审表决：提交人必须在本次投票任务的执行人名单中，且执行人未失效。
     * 被移出的投票人任务执行人置为 -1，即使拿到缓存页面/链接也不能再提交。
     */
    private void checkFinalCommentRoster(XhyVoteGroup voteGroup, Long userId) {
        if (voteGroup == null || voteGroup.getTaskId() == null || userId == null) {
            return;
        }
        XhyTask task = taskService.taskDetail(voteGroup.getTaskId());
        if (task == null || !Objects.equals(task.getSourceBizType(), TaskService.SOURCE_BIZ_FINAL_COMMENT_VOTE)) {
            return;
        }
        if (!Integer.valueOf(0).equals(task.getExecuteType())) {
            return;
        }
        List<TaskExecutorVo> executors = taskService.getTaskExecutorList(task.getShId(), task.getId());
        boolean active = executors.stream().anyMatch(executor -> Objects.equals(executor.getSubjectId(), userId) && !Integer.valueOf(-1).equals(executor.getExecuteStatusCode()));
        if (active) {
            return;
        }
        XhyTaskExecutor lastExecutor = taskService.getExecutorBySubjectId(task.getId(), userId);
        AssertUtils.error(lastExecutor != null && Integer.valueOf(-1).equals(lastExecutor.getExecuteStatus()), "表决已失效！");
        throw new ValidateException("无表决权限！");
    }

    /**
     * 是否「活动发起的表决任务」：分组当前任务由活动侧创建（source_biz_type=activityVote）。
     * <p>同一分组可分时段多次发起，task_id 指向最近一次任务，故按任务的冗余字段判定。</p>
     */
    private boolean isActivityVoteGroup(XhyVoteGroup voteGroup) {
        if (voteGroup == null || voteGroup.getTaskId() == null) {
            return false;
        }
        XhyTask task = taskService.taskDetail(voteGroup.getTaskId());
        return task != null && Objects.equals(task.getSourceBizType(), TaskService.SOURCE_BIZ_ACTIVITY_VOTE);
    }

    /**
     * 活动表决资格校验：① 在本次任务名单内且未失效；② 此刻仍是该活动**已报名**的参会代表。
     * <p>第②条是需求"表决人范围以参会代表为准"的落地：报名被取消/驳回后，即使还在名单里也不能再投。</p>
     */
    private void checkActivityVoteRoster(XhyVoteGroup voteGroup, Long userId) {
        XhyTask task = taskService.taskDetail(voteGroup.getTaskId());
        AssertUtils.error(task == null, "表决已失效！");
        List<TaskExecutorVo> executors = taskService.getTaskExecutorList(task.getShId(), task.getId());
        boolean inRoster = executors.stream().anyMatch(executor -> Objects.equals(executor.getSubjectId(), userId));
        if (!inRoster) {
            XhyTaskExecutor lastExecutor = taskService.getExecutorBySubjectId(task.getId(), userId);
            AssertUtils.error(lastExecutor != null && Integer.valueOf(-1).equals(lastExecutor.getExecuteStatus()), "表决已失效！");
            throw new ValidateException("无表决权限！");
        }
        // 任务未关联活动（异常数据）视为失效，避免名单脱离活动后仍可投票
        Long activityId = activityVoteLinkSpi.getActivityIdByTask(task.getShId(), task.getId());
        AssertUtils.error(activityId == null, "表决已失效！");
        if (!activityVoteParticipantSpi.isRegisteredAttendee(task.getShId(), activityId, userId)) {
            throw new ValidateException("您未报名，无法进行表决！");
        }
    }

    /**
     * 校验用户是否在表决任务的处理人列表 该主体是否未投票
     * @return 是否可以投票
     */
    private void checkOrgVote(Integer orgId, Long taskId, Long memberId, Long userId, List<Long> voteIds) {
        if (orgId == null || CollUtil.isEmpty(voteIds)) {
            return;
        }
        XhyTask task = taskService.taskDetail(taskId);
        if (task != null && (Integer.valueOf(0).equals(task.getExecuteType()) || Integer.valueOf(4).equals(task.getExecuteType()) || Integer.valueOf(5).equals(task.getExecuteType()))) {
            XhyTaskExecutor executor = taskService.getExecutorBySubjectId(taskId, userId);
            AssertUtils.error(executor == null, "无表决权限！");
            AssertUtils.error(executor.getExecuteStatus() == -1, "表决已失效！");
            AssertUtils.error(executor.getExecuteStatus() == 1, "您已完成表决，请勿重复表决！");
            if (isExistVoteRecord(voteIds, userId, true)) {
                throw new ValidateException("您已参与表决，请勿重复表决！");
            }
            return;
        }
        TkOrganization organization = organizationService.getById(orgId);
        AssertUtils.error(organization == null, "组织架构不存在！请检查提交数据");
        XhyTaskExecutor executor;
        if (organization.getJobType() == 2) {
            List<XhyMemberOffer> offerList = memberOfferService.getByUserId(organization.getShId(), userId);
            List<Long> offerIds = offerList.stream().map(XhyMemberOffer::getId).collect(Collectors.toList());
            executor = taskService.getExecutorBySubjectIds(taskId, offerIds);
        } else {
            executor = taskService.getExecutorBySubjectId(taskId, memberId);
        }
        //用户是否属于待表决人员
        AssertUtils.error(executor == null, "无表决权限！");
        AssertUtils.error(executor.getExecuteStatus() == -1, "表决已失效！");
        AssertUtils.error(executor.getExecuteStatus() == 1, "您已完成表决，请勿重复表决！");
        //该主体是否未投票
        if (isExistVoteRecord(voteIds, memberId, false)) {
            throw new ValidateException("您已参与表决，请勿重复表决！");
        }
    }

    /**
     * 判断会员是否存在已提交的记录
     * @param voteIds
     * @return
     */
    private boolean isExistVoteRecord(List<Long> voteIds, Long subjectId, boolean userSubject) {
        if (subjectId == null) {
            return false;
        }
        ZPExample example = new ZPExample(ZpVoteUser.class);
        Example.Criteria criteria = example.or().andEqualTo("deleted", 0).andIn("voteId", voteIds);
        if (userSubject) {
            criteria.andEqualTo("userId", subjectId);
        } else {
            criteria.andEqualTo("memberId", subjectId);
        }
        return voteUserMapper.selectCountByExample(example) > 0;
    }

    private Long getLoginMember(Long userId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null || login.getUserId() == 0) {
            throw new ValidateException("请先登录系统！");
        }
        if (login.getMemberId() > 0) {
            return login.getMemberId();
        }
        if (login.getMemberId() == 0) {
            XhyUser user = userService.getById(userId);
            if (user.getCompanyId() == 0) {
                return 0L;
            }
            XhyMember member = memberService.getByCompanyId(user.getCompanyId());
            if (member != null) {
                return member.getId();
            }
        }
        return 0L;
    }

    private Long resolvePrincipalMemberId(XhyPrincipal principal) {
        AssertUtils.error(principal == null || principal.getUserId() == 0L, "请先登录系统！");
        if (principal.getMemberId() != null && principal.getMemberId() > 0) {
            return principal.getMemberId();
        }
        return getCompatibleMemberId(principal.getUserId(), principal.getCompanyId());
    }

    private Long getCompatibleMemberId(Long userId, Long companyId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login != null && login.getUserId() != null && login.getUserId() > 0 && login.getMemberId() > 0) {
            return login.getMemberId();
        }
        if (companyId == null || companyId == 0) {
            XhyUser user = userService.getById(userId);
            if (user == null || user.getCompanyId() == null || user.getCompanyId() == 0) {
                return 0L;
            }
            companyId = user.getCompanyId();
        }
        XhyMember member = memberService.getByCompanyId(companyId);
        return member == null ? 0L : member.getId();
    }

    @Override
    public List<ZpVoteUser> findByVoteId(Integer shId, Long voteId) {
        ZPExample example = new ZPExample(ZpVoteUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("voteId", voteId).andEqualTo("deleted", false);
        return voteUserMapper.selectByExample(example);
    }

    @Override
    public void deploy(Long id) {
        deploy(id, null);
    }

    @Override
    public void deploy(Long id, Integer shId) {
        ZpVote vote = requireVote(id, shId);
        if (vote.getStatus() == 0 || vote.getStatus() == 1) {
            throw new ValidateException("表决结果还未统计！");
        }
        //向所有投票人员发送表决结果消息
        List<ZpVoteUser> voteUsers = this.findByVoteId(vote.getShId(), id);
        if (voteUsers != null && !voteUsers.isEmpty()) {
            List<Long> userIds = voteUsers.stream().map(ZpVoteUser::getUserId).collect(Collectors.toList());
            TkChamber chamber = chamberService.findById(vote.getShId());
            if (userIds.size() > chamber.getSmsNumber()) {
                throw new ValidateException("短信余额不足，无法发送！请先前往充值");
            }
            ZpReceiptMessage message = new ZpReceiptMessage();
            message.setSendType(ReceiptSendTypeEnum.WX.getId());
            message.setTitle(vote.getTitle() + "表决结果公布");
            message.setShId(vote.getShId());
            message.setLinkId(id);
            message.setType(SystemMessageTypeEnum.MESSAGE_VOTE_DEPLOY.getType());
            receiptMessageService.send(message, userIds, ReceiptSendTypeEnum.ALL.getId());
        }
        //修改公布状态
        vote.setDeployStatus(true);
        voteMapper.updateByPrimaryKeySelective(vote);
    }

    /**
     * 表决「发送」：本方法**刻意不持事务**——方法体内只有读校验，唯一的写操作在
     * {@code receiptMessageService.send(...)} 内部（它用编程式短事务写库、提交之后才推通知）。
     * 外层若再包事务，send 的内部事务会按 REQUIRED 加入，通知投递又回到事务里，长事务会拖住 undo purge
     * （2026-09-18 线上「事务未提交」现场即此类，见 docs/design/2026-09-28-回执消息发送事务边界治理.md §12）。
     * 将来若在本方法内新增写操作，请自行用 TransactionTemplate 开短事务，不要改成方法级 @Transactional。
     */
    @Override
    public void sendVote(Long id, List<Long> userIds) {
        sendVote(id, userIds, null);
    }

    @Override
    public void sendVote(Long id, List<Long> userIds, Integer shId) {
        XhyVoteGroup voteGroup = requireGroup(id, shId);
        if (userIds == null || userIds.isEmpty()) {
            throw new ValidateException("发送对象不能为空！");
        }
        TkChamber chamber = chamberService.findById(voteGroup.getShId());
        if (userIds.size() > chamber.getSmsNumber()) {
            throw new ValidateException("短信余额不足，无法发送！请先前往充值");
        }
        //更新表决状态
        ZpReceiptMessage receiptMessage = receiptMessageService.findByLinkId(voteGroup.getShId(), voteGroup.getId(), SystemMessageTypeEnum.MESSAGE_VOTE.getType());
        if (receiptMessage == null) {
            receiptMessage = new ZpReceiptMessage();
            receiptMessage.setSendType(ReceiptSendTypeEnum.ALL.getId());
            receiptMessage.setTitle(voteGroup.getGroupName());
            receiptMessage.setShId(voteGroup.getShId());
            receiptMessage.setLinkId(id);
            receiptMessage.setType(SystemMessageTypeEnum.MESSAGE_VOTE.getType());
        }
        receiptMessageService.send(receiptMessage, userIds, ReceiptSendTypeEnum.ALL.getId());
    }

    @Override
    public void dealResult(Long id, Integer shId, Long userId) {
        ZpLogin login = loginService.getByUserId(userId);
        ZpVoteUser voteUser = this.getVoteRecord(shId, id, userId, login.getMemberId());
        if (voteUser == null) {
            throw new ValidateException("表决不存在！");
        }
        voteUser.setDealResult(1);
        this.updateVoteUser(voteUser);
    }

    @Override
    public List<CompanyUserVo> getVoteMsgUsers(Long id) {
        return getVoteMsgUsers(id, null);
    }

    @Override
    public List<CompanyUserVo> getVoteMsgUsers(Long id, Integer shId) {
        ZpVote vote = requireVote(id, shId);
        List<XhyUserMessage> list = messageService.getByLinkId(vote.getShId(), vote.getGroupId(), null, null);
        List<Long> userIds = list.stream().map(XhyUserMessage::getUserId).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIdsWithMemberInfo(userIds);
        Map<Long, CompanyUserVo> map = new HashMap<>();
        for (XhyUser memberUser : userMap.values()) {
            if (memberUser.getMemberId() > 0) {
                if (map.containsKey(memberUser.getMemberId())) {
                    UserSimpleVo userSimpleVo = new UserSimpleVo();
                    BeanUtils.copyProperties(memberUser, userSimpleVo);
                    userSimpleVo.setUserId(memberUser.getId());
                    map.get(memberUser.getMemberId()).getMemberUsers().add(userSimpleVo);
                } else {
                    CompanyUserVo vo = genCompanyUserVo(memberUser);
                    map.put(memberUser.getMemberId(), vo);
                }
            } else {
                CompanyUserVo vo = genCompanyUserVo(memberUser);
                map.put(memberUser.getMemberId(), vo);
            }
        }
        return !map.isEmpty() ? new ArrayList<>(map.values()) : null;
    }

    @Override
    public String export(VoteExportDto exportDto) {
        Integer shId = exportDto.getShId();
        Long voteId = exportDto.getVoteId();
        // 先校验表决归属，避免无权限的 id 先触发列表查询和 COS 下载
        ZpVote vote = requireVote(voteId, shId);
        List<ZpVoteUser> voteUsers = voteUserMapper.getVoteUserList(shId, voteId, exportDto.getVoteStatus(), exportDto.getMemberName());
        MemberUserService.disposeJobName(shId, voteUsers);
        if (voteUsers.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }
        List<VoteUserDto> dtoList = 
        //获取手签图片
        voteUsers.stream().map(e -> {
            VoteUserDto dto = new VoteUserDto();
            BeanUtils.copyProperties(e, dto);
            dto.setVoteStatus(e.getVoteStatus() == 1 ? "通过" : e.getVoteStatus() == 2 ? "反对" : "弃权");
            if (StrUtil.isNotBlank(e.getSignPic())) {
                dto.setSignPic(cosClientUtils.getFileBytesFromUrl(e.getSignPic()));
            }
            return dto;
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(dtoList, vote.getTitle() + "-结果导出", null, VoteUserDto.class);
        return cosClientUtils.uploadFile(bytes, shId, vote.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitResult(Long id, Integer status) {
        submitResult(id, status, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitResult(Long id, Integer status, Integer shId) {
        if (status != 2 && status != -1) {
            throw new ValidateException("表决结果不合法！");
        }
        requireVote(id, shId);
        ZpVote vote = new ZpVote();
        vote.setId(id);
        vote.setStatus(status);
        updateVote(vote, shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StatVoteVo incrTicket(Integer shId, Long voteId, Integer passTicketIncr, Integer rejectTicketIncr, Integer dropTicketIncr) {
        //获取投票数据
        ZpVote vote = requireVote(voteId, shId);
        StatVoteVo statVoteVo = voteUserMapper.statVote(shId, voteId);
        //校验参数
        validTicketNum(passTicketIncr, rejectTicketIncr, dropTicketIncr, statVoteVo, vote);
        //更新增量数据
        vote.setPassTicketIncr(passTicketIncr);
        vote.setRejectTicketIncr(rejectTicketIncr);
        vote.setDropTicketIncr(dropTicketIncr);
        voteMapper.updateByPrimaryKeySelective(vote);
        //将增加后的票数返回后台
        return statVote(shId, voteId);
    }

    private void validTicketNum(Integer passTicketIncr, Integer rejectTicketIncr, Integer dropTicketIncr, StatVoteVo statVoteVo, ZpVote vote) {
        if ((statVoteVo.getPassCount() + passTicketIncr) < 0 || (statVoteVo.getRejectCount() + rejectTicketIncr) < 0 || (statVoteVo.getDropCount() + dropTicketIncr) < 0) {
            throw new ValidateException("投票数不能小于0！");
        }
        //获取限制人数
        XhyVoteGroup voteGroup = groupMapper.selectByPrimaryKey(vote.getGroupId());
        Integer voteLimit = getVoteLimit(vote, voteGroup);
        //加票总数+实际票数 不能大于 应投票人数
        if (voteLimit != null && voteLimit != -1 && passTicketIncr + rejectTicketIncr + dropTicketIncr + statVoteVo.getRealCount() > voteLimit) {
            throw new ValidateException("超出应表决人数！");
        }
    }

    @Override
    public void move(Long id, Integer sortOrder) {
        move(id, sortOrder, null);
    }

    @Override
    public void move(Long id, Integer sortOrder, Integer shId) {
        ZpVote vote = requireVote(id, shId);
        AssertUtils.error(vote.getGroupId() == 0, "表决事项尚未分组，无法排序！");
        List<ZpVote> voteList = getVoteListByGroupId(vote.getShId(), vote.getGroupId());
        arrangeSort(voteList, sortOrder, id);
        voteMapper.batchUpdateSelective(voteList);
    }

    @Override
    public List<ZpVote> getVoteListByGroupId(Integer shId, Long groupId) {
        if (groupId == null || groupId == 0) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(ZpVote.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        criteria.andEqualTo("groupId", groupId);
        example.setOrderByClause("sort_order");
        return voteMapper.selectByExample(example);
    }

    @Override
    public XhyVoteGroup getFinalCommentGroupForRead(Integer shId, Long groupId) {
        if (groupId == null || groupId == 0) {
            return null;
        }
        List<XhyVoteGroup> groups = selectGroupsByIds(shId, Collections.singletonList(groupId));
        XhyVoteGroup g = CollUtil.isNotEmpty(groups) ? groups.get(0) : null;
        if (g == null) {
            return null;
        }
        g.setVoteLimit(getVoteLimit(null, g));
        return g;
    }

    @Override
    public List<ZpVote> getFinalCommentVoteListWithStats(Integer shId, Long groupId) {
        List<ZpVote> voteList = selectVotesByGroupIds(shId, Collections.singletonList(groupId));
        if (voteList.isEmpty()) {
            return voteList;
        }
        List<Long> voteIds = voteList.stream().map(ZpVote::getId).collect(Collectors.toList());
        List<StatVoteVo> voList = voteUserMapper.statVotes(shId, voteIds);
        Map<Long, StatVoteVo> voMap = voList.stream().collect(Collectors.toMap(StatVoteVo::getVoteId, e -> e, (a, b) -> a));
        fillVoteStats(voteList, voMap);
        return voteList;
    }

    private List<XhyVoteGroup> selectGroupsByIds(Integer shId, List<Long> ids) {
        ZPExample example = new ZPExample(XhyVoteGroup.class);
        example.and().andEqualTo("shId", shId).andIn("id", ids);
        return groupMapper.selectByExample(example);
    }

    private List<ZpVote> selectVotesByGroupIds(Integer shId, List<Long> groupIds) {
        ZPExample example = new ZPExample(ZpVote.class);
        example.and().andEqualTo("shId", shId).andIn("groupId", groupIds).andEqualTo("deleted", 0);
        return voteMapper.selectByExample(example);
    }

    private void fillVoteStats(List<ZpVote> votes, Map<Long, StatVoteVo> statMap) {
        for (ZpVote v : votes) {
            StatVoteVo vo = statMap.get(v.getId());
            int passIncr = v.getPassTicketIncr() == null ? 0 : v.getPassTicketIncr();
            int rejIncr = v.getRejectTicketIncr() == null ? 0 : v.getRejectTicketIncr();
            int dropIncr = v.getDropTicketIncr() == null ? 0 : v.getDropTicketIncr();
            v.setPassCount(passIncr + (vo == null || vo.getPassCount() == null ? 0 : vo.getPassCount()));
            v.setRejectCount(rejIncr + (vo == null || vo.getRejectCount() == null ? 0 : vo.getRejectCount()));
            v.setDropCount(dropIncr + (vo == null || vo.getDropCount() == null ? 0 : vo.getDropCount()));
        }
    }

    @Override
    public List<FinalCommentVoteInfoDto> batchGetGroupInfos(Integer shId, List<Long> groupIds) {
        if (CollUtil.isEmpty(groupIds)) {
            return Collections.emptyList();
        }
        // 1. 批量查分组
        List<XhyVoteGroup> groups = selectGroupsByIds(shId, groupIds);
        // 2. 批量查表决事项
        List<ZpVote> allVotes = selectVotesByGroupIds(shId, groupIds);
        // 3. 批量统计
        Map<Long, StatVoteVo> statMap = new HashMap<>();
        if (CollUtil.isNotEmpty(allVotes)) {
            List<Long> voteIds = allVotes.stream().map(ZpVote::getId).collect(Collectors.toList());
            List<StatVoteVo> voList = voteUserMapper.statVotes(shId, voteIds);
            statMap = voList.stream().collect(Collectors.toMap(StatVoteVo::getVoteId, e -> e, (a, b) -> a));
        }
        // 4. 组装结果
        List<FinalCommentVoteInfoDto> result = new ArrayList<>();
        for (XhyVoteGroup g : groups) {
            FinalCommentVoteInfoDto dto = new FinalCommentVoteInfoDto();
            dto.setGroup(g.toGroupDto());
            List<ZpVote> groupVotes = allVotes.stream().filter(v -> v.getGroupId().equals(g.getId())).collect(Collectors.toList());
            fillVoteStats(groupVotes, statMap);
            List<FinalCommentVoteItemDto> items = groupVotes.stream().map(ZpVote::toItemDto).collect(Collectors.toList());
            dto.setVotes(items);
            result.add(dto);
        }
        return result;
    }

    @Override
    public List<ZpVote> getVoteListWithVoteInfo(Integer shId, Integer activityId, Long userId) {
        return voteMapper.getVoteListWithVoteInfo(shId, activityId, userId);
    }

    @Override
    public String genQrCode(Long id) {
        return genQrCode(id, null);
    }

    @Override
    public String genQrCode(Long id, Integer shId) {
        ZpVote vote = requireVote(id, shId);
        if (StringUtils.isNotBlank(vote.getQrCode())) {
            return vote.getQrCode();
        }
        TkChamber chamber = chamberService.findById(vote.getShId());
        String wxaCode = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), "package-vote/pages/resolveDetail/resolveDetail?msgType=51&id=" + vote.getId(), vote.getShId(), false);
        vote.setQrCode(wxaCode);
        voteMapper.updateByPrimaryKeySelective(vote);
        return wxaCode;
    }

    @Override
    public void batchDelete(List<Long> ids) {
        batchDelete(ids, null);
    }

    @Override
    public void batchDelete(List<Long> ids, Integer shId) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        // 批量删除只处理当前租户的 id，避免一条请求里混入别家表决
        List<Long> targetIds;
        if (shId == null) {
            targetIds = ids;
        } else {
            ZPExample example = new ZPExample(ZpVote.class);
            example.or().andIn("id", ids).andEqualTo("shId", shId);
            targetIds = voteMapper.selectByExample(example).stream().map(ZpVote::getId).collect(Collectors.toList());
        }
        if (targetIds.isEmpty()) {
            return;
        }
        List<ZpVote> votes = targetIds.stream().map(e -> {
            ZpVote vote = new ZpVote();
            vote.setId(e);
            vote.setDeleted(true);
            if (shId != null) {
                vote.setShId(shId);
            }
            return vote;
        }).collect(Collectors.toList());
        voteMapper.batchUpdateSelective(votes);
    }

    @Override
    public Map<String, Object> excelImport(Integer shId, MultipartFile file, Long groupId) throws IOException {
        // 导入前先校验分组归属，避免把本租户表决导入到其他租户的分组下
        requireGroup(groupId, shId);
        Integer count = getCount(shId, groupId);
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), VoteImportDto.class, new VoteImportListener(this, shId, groupId, 2, count));
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.headRowNumber(1);
        read.sheet().doReadSync();
        return Collections.emptyMap();
    }

    @Override
    public void batchAdd(List<ZpVote> voteList) {
        voteMapper.batchInsertSelectiveWithoutGeneratedKeys(voteList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VoteAddByGroupNameVo addVotesByGroupName(Integer shId, VoteAddByGroupNameDto dto) {
        // 先 trim/校验入参，避免空格导致对不上已有分组而被误新建
        String groupName = normalizeGroupName(dto == null ? null : dto.getGroupName());
        List<VoteAddByGroupNameDto.Item> items = normalizeVoteItems(dto == null ? null : dto.getItems());
        List<XhyVoteGroup> groups = selectNormalGroupsByName(shId, groupName);
        if (groups == null) {
            groups = Collections.emptyList();
        }
        boolean createdGroup = false;
        XhyVoteGroup group;
        if (groups.size() > 1) {
            // 多个同名不可用，且不把分组目录回给调用方
            throw new ValidateException("分组名称不可用");
        } else if (groups.size() == 1) {
            group = groups.get(0);
        } else {
            // 普通议事 0 个同名（终评同名不算）：先建批量表决分组再导入
            group = buildDefaultBatchVoteGroup(shId, groupName);
            addGroup(group);
            createdGroup = true;
        }
        // 相对 Excel 多出来的保护：组内已有同名标题则整批失败
        assertTitlesNotExistInGroup(shId, group.getId(), items);
        insertVotesLikeExcelImport(shId, group.getId(), items);
        VoteAddByGroupNameVo vo = new VoteAddByGroupNameVo();
        vo.setGroupName(groupName);
        vo.setCreatedGroup(createdGroup);
        vo.setCount(items.size());
        return vo;
    }

    /**
     * 分组名去空格并校验长度/保留名，匹配与入库都用处理后的名称。
     */
    private String normalizeGroupName(String groupName) {
        String name = StringUtils.trim(groupName);
        if (StringUtils.isBlank(name)) {
            throw new ValidateException("分组名称不能为空");
        }
        if (RESERVED_GROUP_NAME.equals(name)) {
            throw new ValidateException("分组名称不可用");
        }
        if (name.length() > MAX_GROUP_NAME_LEN) {
            throw new ValidateException("分组名称不能超过32字");
        }
        return name;
    }

    /**
     * 事项列表 trim、条数与请求内标题去重，失败整批不写。
     */
    private List<VoteAddByGroupNameDto.Item> normalizeVoteItems(List<VoteAddByGroupNameDto.Item> rawItems) {
        if (CollUtil.isEmpty(rawItems)) {
            throw new ValidateException("事项不能为空");
        }
        if (rawItems.size() > MAX_VOTE_ITEMS) {
            throw new ValidateException("一次最多创建200条");
        }
        List<VoteAddByGroupNameDto.Item> items = new ArrayList<>(rawItems.size());
        Set<String> titles = new HashSet<>();
        for (int i = 0; i < rawItems.size(); i++) {
            VoteAddByGroupNameDto.Item raw = rawItems.get(i);
            int index = i + 1;
            String title = raw == null ? null : StringUtils.trim(raw.getTitle());
            if (StringUtils.isBlank(title)) {
                throw new ValidateException("第{}条标题不能为空", index);
            }
            if (title.length() > MAX_VOTE_TITLE_LEN) {
                throw new ValidateException("标题不能超过200字");
            }
            if (!titles.add(title)) {
                throw new ValidateException("第{}条标题重复", index);
            }
            VoteAddByGroupNameDto.Item item = new VoteAddByGroupNameDto.Item();
            item.setTitle(title);
            // 内容可空，只去掉首尾空格，与 Excel autoTrim 一致
            item.setContent(raw == null ? null : StringUtils.trimToNull(raw.getContent()));
            items.add(item);
        }
        return items;
    }

    /**
     * 只查普通议事（outside=0），终评分组即使同名也不计入。
     */
    private List<XhyVoteGroup> selectNormalGroupsByName(Integer shId, String groupName) {
        ZPExample example = new ZPExample(XhyVoteGroup.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("outside", 0).andEqualTo("groupName", groupName);
        return groupMapper.selectByExample(example);
    }

    /**
     * 新建分组只带名称与批量表决默认值，投票人/时间仍回 Console 补。
     */
    private XhyVoteGroup buildDefaultBatchVoteGroup(Integer shId, String groupName) {
        XhyVoteGroup group = new XhyVoteGroup();
        group.setShId(shId);
        group.setGroupName(groupName);
        group.setVoteStyle(2);
        group.setVoteLimit(-1);
        group.setOutside(false);
        group.setHandSigned(false);
        group.setNoAbstain(false);
        group.setNeedVoteNote(false);
        group.setDeleted(false);
        return group;
    }

    /**
     * 组内已有同名标题则点名第一条冲突项，避免部分写入。
     */
    private void assertTitlesNotExistInGroup(Integer shId, Long groupId, List<VoteAddByGroupNameDto.Item> items) {
        List<String> titles = items.stream().map(VoteAddByGroupNameDto.Item::getTitle).collect(Collectors.toList());
        List<ZpVote> existed = selectVotesByGroupTitles(shId, groupId, titles);
        if (CollUtil.isEmpty(existed)) {
            return;
        }
        Set<String> existedTitles = existed.stream().map(ZpVote::getTitle).collect(Collectors.toSet());
        for (VoteAddByGroupNameDto.Item item : items) {
            if (existedTitles.contains(item.getTitle())) {
                throw new ValidateException("分组内已存在表决事项：{}", item.getTitle());
            }
        }
    }

    private List<ZpVote> selectVotesByGroupTitles(Integer shId, Long groupId, List<String> titles) {
        ZPExample example = new ZPExample(ZpVote.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("groupId", groupId).andIn("title", titles);
        return voteMapper.selectByExample(example);
    }

    /**
     * 落库字段与 Excel 导入 Listener 相同，不写 status=表决中。
     */
    private void insertVotesLikeExcelImport(Integer shId, Long groupId, List<VoteAddByGroupNameDto.Item> items) {
        AtomicInteger sort = new AtomicInteger(getCount(shId, groupId));
        List<ZpVote> voteList = items.stream().map(e -> {
            ZpVote vote = new ZpVote();
            vote.setId(SequenceUtils.getLongSequence());
            vote.setGroupId(groupId);
            vote.setSortOrder(sort.incrementAndGet());
            vote.setTitle(e.getTitle());
            vote.setContent(e.getContent());
            vote.setShId(shId);
            return vote;
        }).collect(Collectors.toList());
        batchAdd(voteList);
    }

    private CompanyUserVo genCompanyUserVo(XhyUser memberUser) {
        CompanyUserVo vo = new CompanyUserVo();
        vo.setJobName(memberUser.getJobName());
        vo.setCompanyName(memberUser.getCompanyName());
        vo.setMemberId(memberUser.getMemberId());
        vo.setMemberType(memberUser.getMemberType());
        UserSimpleVo userSimpleVo = new UserSimpleVo();
        BeanUtils.copyProperties(memberUser, userSimpleVo);
        userSimpleVo.setUserId(memberUser.getId());
        vo.getMemberUsers().add(userSimpleVo);
        return vo;
    }

    /**
     * 根据ids获取表决分组
     * @param ids
     * @return
     */
    @Override
    public List<XhyVoteGroup> selectGroupByIds(List<Long> ids) {
        ZPExample example = new ZPExample(XhyVoteGroup.class);
        example.or().andEqualTo("id", ids).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return groupMapper.selectByExample(example);
    }

    /**
     * 兼容旧代码 voteLimit配置已转移至group中 优先取group中配置
     * @param vote
     * @param group
     * @return
     */
    @ApiDeprecated(version = "4.7.0")
    private Integer getVoteLimit(ZpVote vote, XhyVoteGroup group) {
        // 终评议事表决（voteStyle=2）：发起时写入 group.voteLimit；旧数据未写入时 group.orgId 存的是流程「投票人分组」主键，不是组织架构 id
        if (group != null && Objects.equals(group.getVoteStyle(), 2)) {
            if (group.getVoteLimit() != null && group.getVoteLimit() != -1) {
                return group.getVoteLimit();
            }
            if (group.getOrgId() != null && group.getOrgId() > 0) {
                List<XhyProcessGroupUser> groupUsers = processTemplateService.findByGroupId(group.getShId(), group.getOrgId().longValue());
                if (CollUtil.isNotEmpty(groupUsers)) {
                    return (int) groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).filter(Objects::nonNull).distinct().count();
                }
            }
            if (vote != null && vote.getVoteLimit() != null && vote.getVoteLimit() != -1) {
                return vote.getVoteLimit();
            }
            return -1;
        }
        if (group != null && group.getOrgId() != null && group.getOrgId() > 0) {
            TkOrganization organization = organizationService.getById(group.getOrgId());
            // 组织架构必须属于当前租户，避免把表决任务挂到其他协会的组织上
            AssertUtils.error(organization == null || (group.getShId() != null && !Objects.equals(organization.getShId(), group.getShId())), "组织架构不存在！请检查提交数据");
            List<Integer> orgJobs = organizationService.getOrgJobs(group.getShId(), group.getOrgId());
            if (organization.getJobType() == 1) {
                List<XhyMember> memberList = memberService.getByJobIds(group.getShId(), orgJobs);
                return memberList.size();
            } else if (organization.getJobType() == 2) {
                List<XhyMemberOffer> memberOfferList = memberOfferService.getByJobIds(group.getShId(), orgJobs);
                return memberOfferList.size();
            }
        }
        if (group != null && group.getVoteLimit() != null && group.getVoteLimit() != -1) {
            return group.getVoteLimit();
        } else if (vote != null) {
            return vote.getVoteLimit();
        }
        return -1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cascadeDeleteFinalCommentGroup(Long groupId) {
        XhyVoteGroup group = groupMapper.selectByPrimaryKey(groupId);
        if (group == null) {
            return;
        }
        Integer shId = group.getShId();
        List<ZpVote> votes = getVoteListByGroupId(shId, groupId);
        List<Long> voteIds = votes.stream().map(ZpVote::getId).collect(Collectors.toList());
        if (voteIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(ZpVoteUser.class);
        example.or().andEqualTo("shId", shId).andIn("voteId", voteIds).andEqualTo("deleted", 0);
        ZpVoteUser record = new ZpVoteUser();
        record.setDeleted(true);
        voteUserMapper.updateByExampleSelective(record, example);
        votes.forEach(e -> e.setDeleted(true));
        voteMapper.batchUpdateSelective(votes);
        deleteGroup(groupId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveFinalCommentGroup(Integer shId, Long groupId) {
        XhyVoteGroup group = groupMapper.selectByPrimaryKey(groupId);
        AssertUtils.error(group == null || !Objects.equals(group.getShId(), shId) || Boolean.TRUE.equals(group.getDeleted()), "表决分组不存在");
        if (group.getTaskId() != null) {
            taskService.invalidateFinalCommentTask(shId, group.getTaskId());
        }
    }

    // =========================== 终评/会审议事表决发起 ===========================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinalCommentVoteGroupDto launchFinalComment(FinalCommentVoteLaunchReq req) {
        AssertUtils.error(req == null || req.getShId() == null, "协会不能为空");
        AssertUtils.error(CollUtil.isEmpty(req.getRecords()), "当前筛选下无可用申报记录，无法发起表决");
        if (req.getVoteGroupId() != null) {
            cascadeDeleteFinalCommentGroup(req.getVoteGroupId());
        }
        XhyVoteGroup group = new XhyVoteGroup();
        group.setShId(req.getShId());
        group.setVoteStyle(2);
        group.setGroupName(req.getGroupName());
        group.setOrgId(req.getOrgId());
        group.setStartTime(req.getStartTime());
        group.setEndTime(req.getEndTime());
        group.setOutside(true);
        group.setHandSigned(Boolean.TRUE.equals(req.getHandSigned()));
        group.setNoAbstain(Boolean.TRUE.equals(req.getNoAbstain()));
        group.setNeedVoteNote(Boolean.TRUE.equals(req.getNeedVoteNote()));
        // 等额表决的赞成数区间由发起方（项目申报终评/会审）透传，null=不限制；
        // 入参合法性交给 addGroup → validatePassLimit，与议事表决分组编辑共用同一套规则
        group.setPassLimitMin(req.getPassLimitMin());
        group.setPassLimitMax(req.getPassLimitMax());
        List<Long> directVoterUserIds = null;
        if (CollUtil.isNotEmpty(req.getVoterUserIds())) {
            directVoterUserIds = req.getVoterUserIds().stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
            AssertUtils.error(CollUtil.isEmpty(directVoterUserIds), "投票人列表暂无有效成员，无法发起表决");
            group.setVoteLimit(directVoterUserIds.size());
        } else if (req.getUserGroupId() != null) {
            List<XhyProcessGroupUser> members = processTemplateService.findByGroupId(req.getShId(), req.getUserGroupId());
            AssertUtils.error(CollUtil.isEmpty(members), "投票人分组下暂无成员，无法发起表决");
            int limit = (int) members.stream().map(XhyProcessGroupUser::getSubjectId).filter(Objects::nonNull).distinct().count();
            AssertUtils.error(limit <= 0, "投票人分组下暂无有效成员，无法发起表决");
            group.setVoteLimit(limit);
        }
        addGroup(group);
        for (FinalCommentVoteRecordDto record : req.getRecords()) {
            ZpVote vote = new ZpVote();
            vote.setShId(req.getShId());
            vote.setGroupId(group.getId());
            vote.setTitle(record.getTitle());
            vote.setOnline(true);
            addVote(vote);
            record.setVoteId(vote.getId());
        }
        // 创建投票任务（优先使用直接指定的用户ID列表）
        if (CollUtil.isNotEmpty(directVoterUserIds)) {
            createVoteTask(req.getShId(), group, directVoterUserIds, null);
        } else if (req.getUserGroupId() != null) {
            List<XhyProcessGroupUser> members = processTemplateService.findByGroupId(req.getShId(), req.getUserGroupId());
            if (CollUtil.isNotEmpty(members)) {
                List<Long> userIds = members.stream().map(XhyProcessGroupUser::getSubjectId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
                createVoteTask(req.getShId(), group, userIds, req.getUserGroupId());
            }
        }
        FinalCommentVoteGroupDto groupDto = group.toGroupDto();
        groupDto.setCreatedVotes(req.getRecords());
        return groupDto;
    }

    /**
     * 创建投票任务（合并原 createUserGroupVoteTask / createDirectUserVoteTask）
     */
    private void createVoteTask(Integer shId, XhyVoteGroup group, List<Long> userIds, Long userGroupId) {
        AssertUtils.error(CollUtil.isEmpty(userIds), "投票人列表暂无有效成员，无法发起表决");
        XhyTask task = new XhyTask();
        task.setShId(shId);
        task.setLinkType(SystemMessageTypeEnum.MESSAGE_VOTE.getType());
        // 终评议事表决（项目申报）：写入 source_biz_type=finalCommentVote，供 task 域直接使用
        task.setSourceBizType(TaskService.SOURCE_BIZ_FINAL_COMMENT_VOTE);
        task.setLinkId(group.getId());
        task.setTitle(group.getGroupName());
        task.setEndTime(group.getEndTime());
        task.setTargetId(userGroupId != null ? userGroupId : group.getId());
        task.setOrgId(group.getOrgId());
        taskService.createUserTask(task, userIds);
        group.setTaskId(task.getId());
        updateGroup(group);
        // 项目申报表决发起：事务提交后自动通知全部投票人（站内+微信，不发短信）
        voteNoticeSupport.notifyAfterCommit(shId, task.getId(), userIds);
    }

    // =========================== 表决投票用户明细查询 ===========================
    @Override
    public List<FinalCommentVoteUserDto> getFinalCommentVoteUsers(Integer shId, Long groupId) {
        List<ZpVote> votes = getFinalCommentVoteListWithStats(shId, groupId);
        if (CollUtil.isEmpty(votes)) {
            return Collections.emptyList();
        }
        // 批量查询所有表决的用户记录（不循环单条查）
        List<Long> voteIds = votes.stream().map(ZpVote::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(ZpVoteUser.class);
        example.and().andEqualTo("shId", shId).andIn("voteId", voteIds).andEqualTo("deleted", false);
        List<ZpVoteUser> allUsers = voteUserMapper.selectByExample(example);
        // 收集所有用户ID，批量获取用户名
        Set<Long> userIdSet = allUsers.stream().map(ZpVoteUser::getUserId).collect(Collectors.toSet());
        Map<Long, XhyUser> userMap = CollUtil.isEmpty(userIdSet) ? Collections.emptyMap() : userQueryService.getByIds(new ArrayList<>(userIdSet));
        List<FinalCommentVoteUserDto> result = new ArrayList<>();
        for (ZpVoteUser u : allUsers) {
            FinalCommentVoteUserDto dto = new FinalCommentVoteUserDto();
            dto.setVoteId(u.getVoteId());
            dto.setUserId(u.getUserId());
            dto.setVoteStatus(u.getVoteStatus());
            XhyUser user = userMap.get(u.getUserId());
            if (user != null) dto.setUsername(user.getUsername());
            result.add(dto);
        }
        return result;
    }

    // =========================== 活动表决任务（活动 → 表决） ===========================
    @Override
    public List<ActivityVoteGroupOptionDto> listActivityVoteGroupOptions(Integer shId) {
        AssertUtils.error(shId == null, "协会不能为空");
        ZPExample example = new ZPExample(XhyVoteGroup.class);
        // 未按组织架构限定才可用于活动表决：历史数据可能存 0，故 null / 0 都算未限定
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("outside", false).andCondition("(org_id is null or org_id = 0)");
        example.setOrderByClause("create_time desc");
        List<XhyVoteGroup> groups = groupMapper.selectByExample(example);
        if (CollUtil.isEmpty(groups)) {
            return Collections.emptyList();
        }
        // 一次查组内未结束事项并计数（避免按分组循环查库）
        List<Long> groupIds = groups.stream().map(XhyVoteGroup::getId).collect(Collectors.toList());
        ZPExample voteExample = new ZPExample(ZpVote.class);
        voteExample.and().andEqualTo("shId", shId).andIn("groupId", groupIds).andEqualTo("deleted", false).andIn("status", Arrays.asList(VoteStatusEnum.NOT_STARTED.getKey(), VoteStatusEnum.PROCESSING.getKey()));
        Map<Long, Long> itemCountMap = voteMapper.selectByExample(voteExample).stream().collect(Collectors.groupingBy(ZpVote::getGroupId, Collectors.counting()));
        // 已发起过表决任务的分组不再出现在下拉：投票记录没有轮次维度，同一分组只能投一轮，
        // 否则两轮票数会混在一起（已投过的人也会被判"已参与表决"而投不了）
        Set<Long> usedGroupIds = taskService.findTasksByLinkIds(shId, SystemMessageTypeEnum.MESSAGE_VOTE.getType(), groupIds).stream().map(XhyTask::getLinkId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<ActivityVoteGroupOptionDto> result = new ArrayList<>();
        for (XhyVoteGroup group : groups) {
            Long itemCount = itemCountMap.get(group.getId());
            // 没有可表决事项、或已经发起过任务的分组，选了也没用/不能选
            if (itemCount == null || itemCount <= 0 || usedGroupIds.contains(group.getId())) {
                continue;
            }
            ActivityVoteGroupOptionDto dto = new ActivityVoteGroupOptionDto();
            dto.setGroupId(group.getId());
            dto.setGroupName(group.getGroupName());
            dto.setItemCount(itemCount.intValue());
            result.add(dto);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long launchActivityVoteTask(Integer shId, Long groupId, String title, Date startTime, Date endTime, Boolean handSigned, Boolean noAbstain, Boolean needVoteNote, List<Long> userIds) {
        AssertUtils.error(shId == null || groupId == null, "协会或表决分组不能为空");
        AssertUtils.error(CollUtil.isEmpty(userIds), "当前活动暂无已报名的参会代表，无法发起表决");
        XhyVoteGroup group = groupMapper.selectByPrimaryKey(groupId);
        AssertUtils.error(group == null || Boolean.TRUE.equals(group.getDeleted()) || !Objects.equals(group.getShId(), shId), "表决分组不存在");
        AssertUtils.error(group.getOrgId() != null && group.getOrgId() > 0, "该表决分组已按组织架构限定，不能用于活动表决");
        // 同一分组只允许发起一次：投票记录（zp_vote_user）没有轮次维度，重复发起会把两轮的票混在一起，
        // 已投过的人也会因"已参与表决"而投不了。需要新一轮表决时请新建表决分组。
        boolean alreadyLaunched = !taskService.findTasksByLink(shId, SystemMessageTypeEnum.MESSAGE_VOTE.getType(), groupId).isEmpty();
        AssertUtils.error(alreadyLaunched, "该表决分组已发起过表决任务，请选择其他分组（新一轮表决请新建分组）");
        // 组内要有可表决事项；把"未开始"的置为"表决中"，否则投票时会报"表决未开始"
        List<ZpVote> votableVotes = getVoteListByGroupId(shId, groupId).stream().filter(vote -> Objects.equals(vote.getStatus(), VoteStatusEnum.NOT_STARTED.getKey()) || Objects.equals(vote.getStatus(), VoteStatusEnum.PROCESSING.getKey())).collect(Collectors.toList());
        AssertUtils.error(votableVotes.isEmpty(), "该表决分组下没有可表决的事项，无法发起表决");
        batchUpdateVoteStatus(groupId, VoteStatusEnum.PROCESSING.getKey());
        // 分组配置：起止时间与三个开关以发起页为准，应投人数=本次名单人数（后续同步会再回写）
        Date now = new Date();
        XhyVoteGroup groupPatch = new XhyVoteGroup();
        groupPatch.setId(groupId);
        groupPatch.setShId(shId);
        groupPatch.setStartTime(startTime);
        groupPatch.setEndTime(endTime);
        groupPatch.setHandSigned(Boolean.TRUE.equals(handSigned));
        groupPatch.setNoAbstain(Boolean.TRUE.equals(noAbstain));
        groupPatch.setNeedVoteNote(Boolean.TRUE.equals(needVoteNote));
        groupPatch.setVoteLimit(userIds.size());
        groupPatch.setUpdateTime(now);
        groupMapper.updateForActivityVote(groupPatch);
        // 建用户任务：执行人=已报名的参会代表，link_type/link_id 沿用议事表决，source_biz_type 标记活动表决
        XhyTask task = new XhyTask();
        task.setShId(shId);
        task.setLinkType(SystemMessageTypeEnum.MESSAGE_VOTE.getType());
        task.setLinkId(groupId);
        task.setSourceBizType(TaskService.SOURCE_BIZ_ACTIVITY_VOTE);
        task.setTitle(StringUtils.isBlank(title) ? group.getGroupName() : title);
        task.setStartTime(startTime);
        task.setEndTime(endTime);
        taskService.createUserTask(task, userIds);
        // 分组表只有一个 task_id（指向最近一次任务），详情/入口都按它取分组
        XhyVoteGroup taskPatch = new XhyVoteGroup();
        taskPatch.setId(groupId);
        taskPatch.setTaskId(task.getId());
        taskPatch.setUpdateTime(now);
        groupMapper.updateByPrimaryKeySelective(taskPatch);
        return task.getId();
    }

    @Override
    public void updateActivityVoteLimit(Integer shId, Long groupId, Integer voteLimit) {
        AssertUtils.error(shId == null || groupId == null || voteLimit == null, "协会、表决分组或应投人数不能为空");
        XhyVoteGroup group = groupMapper.selectByPrimaryKey(groupId);
        AssertUtils.error(group == null || Boolean.TRUE.equals(group.getDeleted()) || !Objects.equals(group.getShId(), shId), "表决分组不存在");
        // 只改应投人数：时间与开关是发起时写死的，同步名单不应该动它们
        XhyVoteGroup patch = new XhyVoteGroup();
        patch.setId(groupId);
        patch.setVoteLimit(voteLimit);
        patch.setUpdateTime(new Date());
        groupMapper.updateByPrimaryKeySelective(patch);
    }
}
