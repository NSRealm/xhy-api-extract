package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyMemberOfferVoteMapper;
import com.shy.db.dto.MemberOfferVoteLaunchDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.XhyMemberOfferCandidate;
import com.shy.db.entity.XhyMemberOfferVote;
import com.shy.db.entity.XhyOrgSession;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberOfferCandidateService;
import com.shy.db.service.MemberOfferVoteService;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.service.OrganizationService;
import com.shy.db.service.UserQueryService;
import com.shy.db.spi.vote.OfferVoteSpi;
import com.shy.db.spi.vote.VoteGroupBriefBo;
import com.shy.db.spi.vote.VoteGroupCreateBo;
import com.shy.db.spi.vote.VoteItemCreateBo;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemberOfferVoteLaunchVo;
import com.shy.db.vo.MemberOfferVotePageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.util.HtmlUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 任职候选投票评选实现：只维护「机构+届数 ↔ 投票组」关联，
 * 分组/事项/小程序码都通过 {@link OfferVoteSpi} 交给通用表决域，票数看通用表决结果页。
 */
@Service
public class MemberOfferVoteServiceImpl implements MemberOfferVoteService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberOfferVoteServiceImpl.class);
    /**
     * 投票名称上限，与通用表决分组名称口径一致
     */
    private static final int MAX_GROUP_NAME_LEN = 32;
    @Autowired
    private XhyMemberOfferVoteMapper voteMapper;
    @Autowired
    private MemberOfferCandidateService memberOfferCandidateService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private JobService jobService;
    // xhy-super-admin 等应用依赖 member 但不依赖 election；这里保持可选注入，避免其启动失败
    @Autowired(required = false)
    private OfferVoteSpi offerVoteSpi;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;

    @Override
    public Map<String, Object> pageList(Integer shId, Integer branchId, Integer page, Integer size) {
        // 分会管理员只能看本机构投票组：未传按本机构，传了别的机构直接无访问权限
        branchId = branchScopeGuard.scopeBranch(branchId);
        ZPExample example = new ZPExample(XhyMemberOfferVote.class);
        example.and().andEqualTo("shId", shId).andEqualTo("branchId", branchId).andEqualTo("deleted", false);
        example.setOrderByClause("create_time desc, id desc");
        PageHelper.startPage(page, size);
        List<XhyMemberOfferVote> rows = voteMapper.selectByExample(example);
        Map<String, Object> result = new HashMap<>(2);
        if (CollUtil.isEmpty(rows)) {
            result.put("list", Collections.emptyList());
            result.put("count", 0);
            return result;
        }
        // 分组名称/截止时间/事项数一次批量读取，避免按行调表决域
        List<Long> groupIds = rows.stream().map(XhyMemberOfferVote::getGroupId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, VoteGroupBriefBo> briefMap = offerVoteSpi.getGroupBriefs(shId, groupIds).stream().collect(Collectors.toMap(VoteGroupBriefBo::getGroupId, brief -> brief, (a, b) -> a));
        List<MemberOfferVotePageVo> voList = new ArrayList<>(rows.size());
        for (XhyMemberOfferVote row : rows) {
            VoteGroupBriefBo brief = briefMap.get(row.getGroupId());
            MemberOfferVotePageVo vo = new MemberOfferVotePageVo();
            vo.setVoteId(row.getId());
            vo.setGroupId(row.getGroupId());
            vo.setSessionNum(row.getSessionNum());
            vo.setCreateTime(row.getCreateTime());
            // 分组被物理清理时兜底展示，避免整行空白
            vo.setGroupName(brief == null ? "（表决分组已删除）" : brief.getGroupName());
            vo.setEndTime(brief == null ? null : brief.getEndTime());
            vo.setItemCount(brief == null ? 0 : brief.getItemCount());
            voList.add(vo);
        }
        result.put("list", voList);
        result.put("count", (int) PageInfo.of(rows).getTotal());
        return result;
    }

    @Override
    public MemberOfferVoteLaunchVo launch(MemberOfferVoteLaunchDto dto) {
        Integer shId = dto.getShId();
        Integer branchId = dto.getBranchId();
        branchScopeGuard.assertBranch(branchId);
        List<XhyMemberOfferCandidate> candidates = memberOfferCandidateService.listPending(shId, branchId);
        AssertUtils.error(CollUtil.isEmpty(candidates), "当前机构暂无待候选人员，无法发起投票");
        Date now = new Date();
        Date endTime = parseEndTime(dto.getEndTime());
        AssertUtils.error(endTime != null && !endTime.after(now), "投票截止时间必须晚于当前时间");
        // 届数在发起时快照，后续机构换届不影响本轮展示
        XhyOrgSession currentSession = organizationService.getCurrentOrgSession(shId, branchId);
        String groupName = buildGroupName(dto.getGroupName(), shId, branchId, currentSession);
        // 候选人姓名/职务一次批量取全，禁止循环查库
        List<Long> userIds = candidates.stream().map(XhyMemberOfferCandidate::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Integer> jobIds = candidates.stream().map(XhyMemberOfferCandidate::getJobId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userQueryService.getByIds(userIds);
        Map<Integer, TKJob> jobMap = jobService.getByIds(jobIds);
        List<VoteItemCreateBo> items = buildVoteItems(candidates, userMap, jobMap);
        // 任职候选人数量发起时已确定：最少赞成数超过候选人数时本轮投票无法满足下限，提前拦截
        AssertUtils.error(dto.getPassLimitMin() != null && dto.getPassLimitMin() > items.size(), "最少赞成数不能大于候选人数");
        XhyMemberOfferVote record = new XhyMemberOfferVote();
        record.setId(SequenceUtils.getLongSequence());
        record.setShId(shId);
        record.setBranchId(branchId);
        record.setSessionId(currentSession == null ? null : currentSession.getId());
        record.setSessionNum(currentSession == null ? null : currentSession.getSessionNum());
        record.setCreateTime(now);
        record.setUpdateTime(now);
        record.setDeleted(false);
        // 事务只装 DB 写；小程序码生成（外部 HTTP）放到事务外，失败不回滚投票组
        transactionTemplate.executeWithoutResult(status -> {
            VoteGroupCreateBo bo = new VoteGroupCreateBo();
            bo.setShId(shId);
            bo.setGroupName(groupName);
            bo.setVoteStyle(2);
            bo.setHandSigned(Boolean.TRUE.equals(dto.getHandSigned()));
            // 等额表决默认禁止弃权：只有显式传 false 才允许弃权
            bo.setNoAbstain(!Boolean.FALSE.equals(dto.getNoAbstain()));
            bo.setNeedVoteNote(Boolean.TRUE.equals(dto.getNeedVoteNote()));
            // 赞成数区间：null=不限制；合法性由通用表决 addGroup → validatePassLimit 统一校验
            bo.setPassLimitMin(dto.getPassLimitMin());
            bo.setPassLimitMax(dto.getPassLimitMax());
            // 业务侧发起：不绑定组织架构（投票人不固定），也不进议事表决分组列表
            bo.setOutside(true);
            bo.setStartTime(now);
            bo.setEndTime(endTime);
            bo.setItems(items);
            record.setGroupId(offerVoteSpi.createVoteGroup(bo));
            voteMapper.insertSelective(record);
        });
        String qrCode = null;
        try {
            qrCode = offerVoteSpi.getGroupQrCode(shId, record.getGroupId());
        } catch (Exception e) {
            // 二维码失败不影响投票组创建，前端可稍后通过 qrCode 接口重试
            log.warn("生成任职投票二维码失败, shId={}, voteId={}, groupId={}", shId, record.getId(), record.getGroupId(), e);
        }
        MemberOfferVoteLaunchVo vo = new MemberOfferVoteLaunchVo();
        vo.setVoteId(record.getId());
        vo.setGroupId(record.getGroupId());
        vo.setQrCode(qrCode);
        vo.setItemCount(items.size());
        vo.setSessionNum(record.getSessionNum());
        vo.setCreateTime(record.getCreateTime());
        return vo;
    }

    @Override
    public String getQrCode(Integer shId, Long voteId) {
        XhyMemberOfferVote record = voteId == null ? null : voteMapper.selectByPrimaryKey(voteId);
        AssertUtils.error(record == null || Boolean.TRUE.equals(record.getDeleted()), "投票记录不存在");
        AssertUtils.error(!Objects.equals(record.getShId(), shId), "投票记录不存在");
        branchScopeGuard.assertBranch(record.getBranchId());
        return offerVoteSpi.getGroupQrCode(shId, record.getGroupId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer shId, Long voteId) {
        XhyMemberOfferVote record = voteId == null ? null : voteMapper.selectByPrimaryKey(voteId);
        AssertUtils.error(record == null || Boolean.TRUE.equals(record.getDeleted()), "投票记录不存在");
        AssertUtils.error(!Objects.equals(record.getShId(), shId), "投票记录不存在");
        branchScopeGuard.assertBranch(record.getBranchId());
        // 关联记录逻辑删除：列表不再展示；分组同时结束，避免已删除的二维码还能继续投票
        XhyMemberOfferVote update = new XhyMemberOfferVote();
        update.setId(record.getId());
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        voteMapper.updateByPrimaryKeySelective(update);
        offerVoteSpi.endVoteGroup(shId, record.getGroupId());
    }

    /**
     * 一张候选人一条表决事项：标题=姓名，内容=拟任职/单位（小程序展开可见，不放手机号）。
     */
    private List<VoteItemCreateBo> buildVoteItems(List<XhyMemberOfferCandidate> candidates, Map<Long, XhyUser> userMap, Map<Integer, TKJob> jobMap) {
        List<VoteItemCreateBo> items = new ArrayList<>(candidates.size());
        for (XhyMemberOfferCandidate candidate : candidates) {
            XhyUser user = userMap.get(candidate.getUserId());
            TKJob job = jobMap.get(candidate.getJobId());
            String username = user == null || StrUtil.isBlank(user.getUsername()) ? "候选人" : user.getUsername().trim();
            VoteItemCreateBo item = new VoteItemCreateBo();
            item.setTitle(username);
            // 内容按 HTML 片段拼接，动态值先转义，避免姓名/单位里的特殊字符破坏小程序渲染
            StringBuilder content = new StringBuilder();
            content.append("拟任职：").append(HtmlUtils.htmlEscape(job == null ? "-" : job.getJobName()));
            if (user != null && StrUtil.isNotBlank(user.getCompanyName())) {
                content.append("<br>单位：").append(HtmlUtils.htmlEscape(user.getCompanyName()));
            }
            item.setContent(content.toString());
            items.add(item);
        }
        return items;
    }

    /**
     * 投票名称：优先用调用方传的（≤32 字）；为空时按「机构名 + 第N届 + 任职候选投票-yyyyMMdd」生成后截断。
     */
    private String buildGroupName(String input, Integer shId, Integer branchId, XhyOrgSession session) {
        String name = input == null ? null : input.trim();
        if (StrUtil.isNotBlank(name)) {
            AssertUtils.error(name.length() > MAX_GROUP_NAME_LEN, "投票名称不能超过32个字");
            return name;
        }
        String orgName = null;
        if (branchId != null && branchId > 0) {
            TkChamberBranch branch = chamberBranchService.getById(branchId);
            orgName = branch == null ? null : branch.getBranchName();
        } else {
            TkChamber chamber = chamberService.findById(shId);
            orgName = chamber == null ? null : chamber.getName();
        }
        StringBuilder builder = new StringBuilder();
        if (StrUtil.isNotBlank(orgName)) {
            builder.append(orgName.trim());
        }
        if (session != null && session.getSessionNum() != null) {
            builder.append('第').append(session.getSessionNum()).append('届');
        }
        builder.append("任职候选投票-").append(DateUtil.format(new Date(), "yyyyMMdd"));
        String generated = builder.toString();
        return generated.length() > MAX_GROUP_NAME_LEN ? generated.substring(0, MAX_GROUP_NAME_LEN) : generated;
    }

    /**
     * 截止时间允许 yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd；空表示不设截止。
     */
    private Date parseEndTime(String endTime) {
        if (StrUtil.isBlank(endTime)) {
            return null;
        }
        try {
            return DateUtil.parse(endTime.trim());
        } catch (Exception e) {
            throw new ValidateException("投票截止时间格式不正确");
        }
    }
}
