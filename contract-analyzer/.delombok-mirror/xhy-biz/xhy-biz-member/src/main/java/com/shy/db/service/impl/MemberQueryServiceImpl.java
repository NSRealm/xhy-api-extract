package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.shy.common.bo.MemberBo;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.vo.MemberListItem;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.dto.ChamberInfoCountDto;
import com.shy.db.dto.CompanyMemberSignUpInfo;
import com.shy.db.dto.PersonalMemberSignUpInfo;
import com.shy.db.dto.SimpleMemberInfoDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.ZpMemberSession;
import com.shy.db.service.MemberQueryService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 会员只读查询服务实现
 *
 * <p>该实现只依赖 Mapper，不允许引入任何业务 Service，以保证可被
 * {@code MemberService} / {@code UserService} / {@code MemberUserService}
 * 等上层服务安全注入，避免循环依赖。</p>
 *
 * @author : lxl
 * @version : 1.0
 */
@Service
public class MemberQueryServiceImpl implements MemberQueryService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberQueryServiceImpl.class);
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private XhyMemberOfferMapper memberOfferMapper;

    @Override
    public List<XhyMember> getByIds(List<Long> memberIds) {
        // 超大 IN 列表会超出 range_optimizer_max_mem_size 退化成全表扫，用 BatchExecutor 分批查后合并；
        // 内部自动去重、超阈值(WARN)告警定位传入超大列表的调用方；实测 2000/批 走主键 range 依旧很快，故局部放宽（不动全局 DEFAULT_BATCH_SIZE）
        return BatchExecutor.batch(log, memberIds, 2000, batch -> {
            ZPExample example = new ZPExample(XhyMember.class);
            example.or().andIn("id", batch).andEqualTo("deleted", 0);
            return memberMapper.selectByExample(example);
        });
    }

    @Override
    public List<XhyMember> getByCompanyId(Integer shId, Long companyId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
        return memberMapper.selectByExample(example);
    }

    @Override
    public Map<Long, List<XhyMember>> getByCompanyIds(Integer shId, List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("isSettle", 0).andIn("companyId", companyIds);
        return memberMapper.selectByExample(example).stream().collect(Collectors.groupingBy(XhyMember::getCompanyId));
    }

    @Override
    public XhyMember getNotExpiredMemberId(List<XhyMember> memberInfos) {
        if (CollUtil.isNotEmpty(memberInfos)) {
            for (XhyMember member : memberInfos) {
                if (isNotExpired(member)) {
                    return member;
                }
            }
        }
        return null;
    }

    @Override
    public Boolean memberNotExpired(List<XhyMember> memberInfos) {
        if (CollUtil.isNotEmpty(memberInfos)) {
            for (XhyMember member : memberInfos) {
                if (isNotExpired(member)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean isNotExpired(XhyMember member) {
        return member != null && (member.getExpireTime() == null || member.getExpireTime().after(new Date()));
    }

    @Override
    public boolean isNotExpired(MemberBo member) {
        return member != null && (member.getExpireTime() == null || member.getExpireTime().after(new Date()));
    }

    @Override
    public XhyMember getById(Long memberId) {
        return memberMapper.selectByPrimaryKey(memberId);
    }

    @Override
    public XhyMember getByIdAndShId(Long memberId, Integer shId) {
        if (memberId == null) {
            return null;
        }
        return memberMapper.selectByPrimaryKeyWithTenant(memberId, shId);
    }

    @Override
    public List<XhyMember> getByUserId(Long userId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andEqualTo("userId", userId).andEqualTo("deleted", 0);
        return memberMapper.selectByExample(example);
    }

    @Override
    public List<XhyMember> getByUserIds(List<Long> userIds) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andIn("userId", userIds).andEqualTo("deleted", 0);
        return memberMapper.selectByExample(example);
    }

    @Override
    public List<XhyMember> getByAdminId(Integer shId, Long adminId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("adminId", adminId).andEqualTo("deleted", 0);
        return memberMapper.selectByExample(example);
    }

    @Override
    public XhyMember getByCompanyId(Long companyId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
        return memberMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyMember getByCompanyId(Long companyId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("companyId", companyId).andEqualTo("branchId", branchId).andEqualTo("deleted", 0);
        return memberMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyMember> getByCompanyIds(Integer shId, Integer branchId, List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("isSettle", 0).andIn("companyId", companyIds);
        if (branchId != null) {
            example.and().andEqualTo("branchId", branchId);
        }
        return memberMapper.selectByExample(example);
    }

    @Override
    public XhyMember getMemberByMcId(Long mcId, Integer shId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("mcId", mcId).andEqualTo("shId", shId);
        return memberMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyMember> getByShIdAndBranchId(Integer shId, Integer branchId, Integer jobId) {
        return memberMapper.getByShIdAnBranchId(shId, branchId, jobId);
    }

    @Override
    public XhyMember getExistByJobId(Integer shId, Integer jobId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.and().orEqualTo("jobId", jobId).orEqualTo("job2", jobId).orEqualTo("job3", jobId);
        return memberMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyMember getExistByShIdAndBranchId(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("branchId", branchId).andEqualTo("deleted", 0);
        return memberMapper.selectByExampleLimitOne(example);
    }

    @Override
    public boolean existMemberByCompanyIdAndBranchId(Integer shId, Integer branchId, Long companyId) {
        ZPExample example = new ZPExample(XhyMember.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        return memberMapper.selectByExampleLimitOne(example) != null;
    }

    @Override
    public boolean existPersonMember(Integer shId, Long userId, Integer branchId) {
        return memberMapper.getExistPersonalMemberByUserId(shId, userId, branchId) != null;
    }

    @Override
    public List<XhyMember> getByJobIds(Integer shId, List<Integer> jobIds) {
        if (CollUtil.isEmpty(jobIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andIn("jobId", jobIds).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return memberMapper.selectByExample(example);
    }

    @Override
    public List<XhyMember> getByMemberIds(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return new ArrayList<>();
        }
        return memberMapper.getByMemberIds(memberIds);
    }

    @Override
    public List<MemberListItem> getMemberOffers(Integer shId, Long memberId) {
        return memberMapper.getMemberOffers(shId, memberId);
    }

    @Override
    public List<Integer> getJobIdsByShIdAndBranchId(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("branchId", branchId);
        List<XhyMember> members = memberMapper.selectByExample(example);
        return members.stream().flatMap(e -> Stream.of(e.getJob3(), e.getJob2(), e.getJobId()).filter(j -> j != null && j > 0)).distinct().collect(Collectors.toList());
    }

    @Override
    public List<XhyMember> getByJobNameLikeBranch(Integer shId, String branchName) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("jobName", "%" + branchName + "%");
        return memberMapper.selectByExample(example);
    }

    @Override
    public List<Integer> getBranchIdsByShId(Integer shId, Boolean isOffer) {
        if (Boolean.TRUE.equals(isOffer)) {
            return memberOfferMapper.getBranchIdsByShId(shId);
        }
        return memberMapper.getBranchIdsByShId(shId);
    }

    @Override
    public List<ZpMemberSession> getCurrentMembers(Integer shId) {
        return memberMapper.getCurrentMembers(shId);
    }

    @Override
    public Long getMemberIdByCompanyName(Integer shId, String companyName) {
        return memberMapper.getMemberIdByCompanyName(shId, companyName);
    }

    @Override
    public Long getPrimaryMemberIdByCompanyId(Integer shId, Long companyId) {
        if (companyId == null || companyId <= 0) {
            return null;
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("branchId", 0).andEqualTo("companyId", companyId);
        XhyMember member = memberMapper.selectByExampleLimitOne(example);
        return member == null ? null : member.getId();
    }

    @Override
    public List<MemberListItem> getMemberOffersByMemberIds(Integer shId, List<Long> memberIds) {
        if (CollUtil.isEmpty(memberIds)) {
            return Collections.emptyList();
        }
        return memberMapper.getMemberOffersByMemberIds(shId, memberIds);
    }

    @Override
    public List<MemberWithUserVo> getSettleUserList(Integer shId, Integer branchId, String keyword, String field) {
        return memberMapper.getSettleUserList(shId, branchId, keyword, field);
    }

    @Override
    public List<MemberExpireInfo> getExpiredMembers(Integer shId, Integer branchId, Date expireTime, String keyword, Boolean expired, Long adminId, String sort, String regionCode, Integer jobId) {
        return memberMapper.getExpiredMembers(shId, branchId, expireTime, keyword, expired, adminId, sort, regionCode, jobId);
    }

    @Override
    public List<SimpleMemberInfoDto> getAllMember(Integer shId, Integer branchId, Integer memberType) {
        return memberMapper.getAllMember(shId, branchId, memberType);
    }

    @Override
    public List<SimpleMemberInfoDto> getImportCandidates(Integer shId, Integer memberType, List<String> tags) {
        if (CollUtil.isEmpty(tags)) {
            return new ArrayList<>(0);
        }
        // 键数量随文件行数增长，按批查询避免超长 IN 退化（批量口径与仓库其它查询一致）
        return BatchExecutor.batch(log, tags, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> memberMapper.getImportCandidates(shId, memberType, batch));
    }

    @Override
    public List<MemberExpireInfo> getMembersByCompanyNameOrUsername(Integer shId, String keyword) {
        return memberMapper.getMembersByCompanyNameOrUsername(shId, keyword);
    }

    @Override
    public List<CompanyMemberSignUpInfo> getCompanyMembers(Integer shId, Integer branchId) {
        return memberMapper.getCompanyMembers(shId, branchId);
    }

    @Override
    public List<PersonalMemberSignUpInfo> getPersonalMembers(Integer shId, Integer branchId) {
        return memberMapper.getPersonalMembers(shId, branchId);
    }

    @Override
    public XhyMember getByCompanyUser(Integer shId, Long userId) {
        return memberMapper.getByCompanyUser(shId, userId);
    }

    @Override
    public List<XhyMember> getByMemberNos(Integer shId, Integer branchId, List<String> memberNos) {
        if (CollUtil.isEmpty(memberNos)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyMember.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andIn("memberNo", memberNos).andEqualTo("deleted", 0);
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        return memberMapper.selectByExample(example);
    }

    @Override
    public List<HonestyMember> getListByShIdAndPartake(Integer shId, Boolean partake, String mobile, String username) {
        return memberMapper.getListByShIdAndPartake(shId, partake, mobile, username);
    }

    @Override
    public int countActiveMembers(Integer shId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("isSettle", 0);
        return memberMapper.selectCountByExample(example);
    }

    @Override
    public List<ZpMyJobList> selectJobList(Long memberId, Integer shId) {
        return memberMapper.selectJobList(memberId, shId);
    }

    @Override
    public ZpMyJobMemShipList getJobMembership(Long memberId, Integer shId) {
        return memberMapper.getJobMembership(memberId, shId);
    }

    @Override
    public List<ZpPhoneList> getPhoneListByOrg(Integer shId, Integer branchId, String username, Integer jobId, List<Integer> notShownJobIds, Integer orgId, String memberRegions, String nativeCodes, String nativeCode, Integer sort, List<Long> companyIds, Integer companyRegion) {
        return memberMapper.getPhoneListByOrg(shId, branchId, username, jobId, notShownJobIds, orgId, memberRegions, nativeCodes, nativeCode, sort, companyIds, companyRegion);
    }

    @Override
    public List<ZpUserListForMap> getCompanyMap(Integer shId, String keyword, String regionCode) {
        return memberMapper.getCompanyMap(shId, keyword, regionCode);
    }

    @Override
    public List<String> getDistinctMemberRegionCodes(Integer shId, boolean personalOnly) {
        ZPExample example = new ZPExample(XhyMember.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (personalOnly) {
            criteria.andEqualTo("memberType", 2);
        }
        example.selectProperties("memberRegionCode");
        example.setDistinct(true);
        return memberMapper.selectByExample(example).stream().map(XhyMember::getMemberRegionCode).filter(StringUtils::isNotBlank).collect(Collectors.toList());
    }

    @Override
    public Map<Integer, Map<Integer, Integer>> countMemberByType(List<Integer> shIds) {
        return memberMapper.countMemberByType(shIds).stream().collect(Collectors.groupingBy(ChamberInfoCountDto::getShId, Collectors.toMap(ChamberInfoCountDto::getMemberType, ChamberInfoCountDto::getMemberCount)));
    }

    @Override
    public List<StaffVo> getPersonalMembersByCompanyId(Integer shId, Long companyId, String keyword) {
        return memberMapper.getPersonalMembersByCompanyId(shId, companyId, keyword);
    }

    @Override
    public List<StaffVo> getStaffListWithApplyInfo(Integer shId, Long companyId, String keyword) {
        return memberMapper.getStaffListWithApplyInfo(shId, companyId, keyword);
    }

    @Override
    public List<XhyMember> listNeedEsSync(Integer shId, Integer memberType, int limit) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("hasSync", 0).andEqualTo("shId", shId).andEqualTo("memberType", memberType);
        example.setOrderByClause("id limit " + limit);
        return memberMapper.selectByExample(example);
    }

    @Override
    public List<XhyMember> getByBranchId(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("branchId", branchId).andEqualTo("deleted", 0);
        return memberMapper.selectByExample(example);
    }

    @Override
    public List<XhyMember> listCompanyMembers(Integer shId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andGreaterThan("companyId", 0).andEqualTo("deleted", 0);
        return memberMapper.selectByExample(example);
    }

    @Override
    public List<TKJob> getJobListWithCompany(Integer shId) {
        return memberMapper.getJobListWithCompany(shId);
    }

    @Override
    public PageRespVo<MemberProcessListVo> getMemberProcessList(Integer shId, Long memberId, Integer page, Integer size) {
        if (shId == null || memberId == null || memberId <= 0) {
            return PageRespVo.page(Collections.emptyList());
        }
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : Math.min(size, 50);
        PageHelper.startPage(pageNum, pageSize);
        List<MemberProcessListVo> list = memberMapper.getMemberProcessList(shId, memberId);
        return PageRespVo.page(list);
    }
}
