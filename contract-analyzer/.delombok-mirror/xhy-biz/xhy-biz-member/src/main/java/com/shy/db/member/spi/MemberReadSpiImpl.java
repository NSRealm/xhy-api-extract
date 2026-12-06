package com.shy.db.member.spi;

import com.shy.common.bo.MemberBo;
import com.shy.db.bo.UserAttendExportSearchBo;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.service.MemberCardService;
import com.shy.db.service.MemberSearchService;
import com.shy.db.spi.member.MemberCardInfoBo;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.vo.CompanyMemberCardInfoVo;
import com.shy.db.vo.MemberCardInfoVo;
import com.shy.db.vo.PersonalMemberCardInfoVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MemberReadSpiImpl implements MemberReadSpi {

    @Autowired
    private XhyMemberMapper xhyMemberMapper;
    // 不作为门面转发：直调真正的业务 Service（MemberServiceImpl 上这两个方法本来就是一行转发）。
    // 本 SPI 是对外域的只读适配层，若注入聚合的 MemberService 会把整个会员域图谱拉进调用方
    // （order 的 PayNotifyServiceImpl 创建期只读会员就成环，#4049 环3）
    @Autowired
    private MemberCardService memberCardService;
    @Autowired
    private MemberSearchService memberSearchService;

    @Override
    public List<MemberBo> getByIds(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return Collections.emptyList();
        }
        Example example = new Example(XhyMember.class);
        example.createCriteria().andIn("id", memberIds).andEqualTo("deleted", false);
        List<XhyMember> members = xhyMemberMapper.selectByExample(example);
        if (members == null || members.isEmpty()) {
            return Collections.emptyList();
        }
        return members.stream().map(this::toBo).collect(Collectors.toList());
    }

    @Override
    public MemberBo getById(Long memberId) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        // 主键直查不过滤 deleted：已退会会员的存量动态仍可查看/删除（与原装配层 getMemberById 语义一致）
        return toBo(xhyMemberMapper.selectByPrimaryKey(memberId));
    }

    @Override
    public Long getCompanyId(Long memberId) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        XhyMember member = xhyMemberMapper.selectByPrimaryKey(memberId);
        return member == null ? null : member.getCompanyId();
    }

    @Override
    public boolean isSameCompany(Long memberId, Long companyId) {
        if (memberId == null || memberId <= 0 || companyId == null || companyId <= 0) {
            return false;
        }
        XhyMember member = xhyMemberMapper.selectByPrimaryKey(memberId);
        return member != null && member.getCompanyId() != null && member.getCompanyId().equals(companyId);
    }

    @Override
    public List<MemberBo> getByJobIds(Integer shId, List<Integer> jobIds) {
        if (shId == null || jobIds == null || jobIds.isEmpty()) {
            return Collections.emptyList();
        }
        Example example = new Example(XhyMember.class);
        example.createCriteria().andEqualTo("shId", shId).andIn("jobId", jobIds).andEqualTo("deleted", false);
        List<XhyMember> members = xhyMemberMapper.selectByExample(example);
        if (members == null || members.isEmpty()) {
            return Collections.emptyList();
        }
        return members.stream().map(this::toBo).collect(Collectors.toList());
    }

    @Override
    public MemberCardInfoBo getMemberCardInfo(Integer shId, Long memberId) {
        MemberCardInfoVo card = memberCardService.getMemberCardInfo(shId, memberId);
        if (card == null) {
            return null;
        }
        // 名片 VO 单位/个人两类映射为跨域 BO：展示名与头像按子类取对应字段
        MemberCardInfoBo bo = new MemberCardInfoBo();
        bo.setJobName(card.getJobName());
        bo.setMemberType(card.getMemberType());
        if (card instanceof CompanyMemberCardInfoVo) {
            CompanyMemberCardInfoVo companyCard = (CompanyMemberCardInfoVo) card;
            bo.setMemberName(companyCard.getCompanyName());
            bo.setAvatar(companyCard.getLogoPic());
        } else if (card instanceof PersonalMemberCardInfoVo) {
            PersonalMemberCardInfoVo personalCard = (PersonalMemberCardInfoVo) card;
            bo.setMemberName(personalCard.getUsername());
            bo.setAvatar(personalCard.getOwnAvatar());
        }
        return bo;
    }

    @Override
    public Map<String, Object> searchMembers(UserAttendExportSearchBo params, Long userId) {
        // 与迁移前装配层直调语义一致：按 BO 内管理分支/层级筛选会员列表
        return memberSearchService.searchMembers(params, userId,
                params.getCurrentAdminBranch(), params.getCurrentAdminLevel());
    }

    private MemberBo toBo(XhyMember member) {
        MemberBo bo = new MemberBo();
        BeanUtils.copyProperties(member, bo);
        return bo;
    }
}
