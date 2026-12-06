package com.shy.db.service.impl;

import com.shy.db.dao.XhyMemberApplyMapper;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.enums.ApplyStatusEnum;
import com.shy.db.service.UserApplyQueryService;
import com.shy.db.util.ZPExample;
import cn.hutool.core.exceptions.ValidateException;
import tk.mybatis.mapper.entity.Example;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserApplyQueryServiceImpl implements UserApplyQueryService {

    @Autowired
    private XhyMemberApplyMapper memberApplyMapper;

    /**
     * 仅按主键取申请主体（不做装配）：与 {@code UserApplyService.getById} 同名但语义不同，
     * 后者还会回填 applySubject / formId / practitionerFormId（三者均为 @Transient）。
     * 环内调用方（MemberOfferApplySpiImpl 等）只用 DB 字段，故走这里；需要装配请用 UserApplyService.getById。
     */
    @Override
    public XhyMemberApply getById(Long applyId) {
        if (applyId == null) {
            return null;
        }
        return memberApplyMapper.selectByPrimaryKey(applyId);
    }

    @Override
    public XhyMemberApply getByIdAndShId(Long applyId, Integer shId) {
        if (applyId == null || shId == null) {
            return null;
        }
        return memberApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
    }

    @Override
    public void checkApplyExist(XhyMemberApply memberApply, Integer branchId) {
        // 仅新建申请需要校验（已有 id 说明是再次提交，允许存在自己的进行中记录）
        if (memberApply.getId() == null) {
            ZPExample example = new ZPExample(XhyMemberApply.class);
            Example.Criteria criteria = example.and().andEqualTo("subjectId", memberApply.getSubjectId()).andEqualTo("shId", memberApply.getShId())
                    .andEqualTo("memberType", memberApply.getMemberType())
                    .andLessThan("applyStatus", ApplyStatusEnum.COMPLETE.getStatus())
                    .andEqualTo("applyType", memberApply.getApplyType()).andEqualTo("deleted", false);
            if (branchId != null) {
                criteria.andEqualTo("branchId", memberApply.getBranchId());
            }
            XhyMemberApply exist = memberApplyMapper.selectByExampleLimitOne(example);
            if (exist != null) {
                throw new ValidateException("当前主体正在申请中！");
            }
        }
    }

    @Override
    public XhyMemberApply getLastRecord(Integer shId, Long opUser) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.or().andEqualTo("shId", shId).andEqualTo("opUser", opUser)
                .andEqualTo("deleted", 0).andNotEqualTo("applyStatus", ApplyStatusEnum.COMPLETE.getStatus());
        example.setOrderByClause("create_time desc");
        return memberApplyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyMemberApply getByPractitionerType(Integer shId, Long practitionerType) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.or().andEqualTo("shId", shId).andEqualTo("practitionerType", practitionerType)
                .andEqualTo("deleted", 0);
        return memberApplyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyMemberApply> getByIds(List<Long> applyIds) {
        if (applyIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andIn("id", applyIds);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public List<XhyMemberApply> getByPayId(Integer shId, Integer payId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.or().andEqualTo("shId", shId).andEqualTo("payId", payId);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public List<XhyMemberApply> findByPayId(Integer payId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andEqualTo("payId", payId).andEqualTo("deleted", false);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public List<XhyMemberApply> findByPayIds(List<Integer> payIds) {
        if (payIds == null || payIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andIn("payId", payIds).andEqualTo("deleted", false);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public XhyMemberApply getPassedJoinApplyByMemberId(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("memberId", memberId)
                .andEqualTo("applyType", 11)
                .andEqualTo("auditStatus", 1)
                .andEqualTo("deleted", false);
        example.setOrderByClause("id asc");
        return memberApplyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyMemberApply> findPassedByMemberId(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("memberId", memberId)
                .andEqualTo("auditStatus", 1)
                .andGreaterThan("payId", 0)
                .andEqualTo("deleted", false);
        return memberApplyMapper.selectByExample(example);
    }

}
