package com.shy.db.service.impl;

import com.google.common.collect.Maps;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.entity.*;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberCompanyQueryService;
import com.shy.db.service.MemberCompanyService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberUserQueryService;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.vo.CompanyPartyVo;
import com.shy.db.vo.IndustryMemberCompanyVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MemberCompanyServiceImpl implements MemberCompanyService {

    @Autowired
    private MemberCompanyQueryService memberCompanyQueryService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private FormService formService;
    @Autowired
    private XhyUserMapper userMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberUserQueryService memberUserQueryService;

    @Override
    public XhyCompany getExistCompanyByBranchId(Integer shId, String companyName, Integer branchId) {
        return memberCompanyQueryService.getExistCompanyByBranchId(shId, companyName, branchId);
    }

    @Override
    public Map<String, XhyCompany> getExistCompanyMapWithMember(Integer shId, Integer branchId, List<String> companyName) {
        return memberCompanyQueryService.getExistCompanyMapWithMember(shId, branchId, companyName);
    }

    @Override
    public XhyCompany getExistCompanyMemberByCompanyName(Integer shId, String companyName) {
        return memberCompanyQueryService.getExistCompanyMemberByCompanyName(shId, companyName);
    }

    @Override
    public List<XhyCompany> getExistCompanyMemberByCompanyNames(Integer shId, List<String> companyNames) {
        return memberCompanyQueryService.getExistCompanyMemberByCompanyNames(shId, companyNames);
    }

    @Override
    public List<XhyCompany> getCompanyMembers(Integer shId, String company, Integer orgId) {
        return getCompanyMembers(shId, company, orgId, false);
    }

    @Override
    public List<XhyCompany> getCompanyMembers(Integer shId, String company, Integer orgId, Boolean includeNonMember) {
        return memberCompanyQueryService.getCompanyMembers(shId, company, orgId, includeNonMember);
    }

    @Override
    public List<SearchResultVO> searchCompany(Integer shId, String keyword) {
        return memberCompanyQueryService.searchCompany(shId, keyword);
    }

    @Override
    public List<Long> findCompanyIdByUser(Integer shId, Long userId, Long memberId) {
        return memberCompanyQueryService.findCompanyIdByUser(shId, userId, memberId);
    }

    @Override
    public Map<String, Object> getCompanyListByIndustryId(Integer shId, Integer industryId, Integer pageNum, Integer pageSize) {
        return memberCompanyQueryService.getCompanyListByIndustryId(shId, industryId, pageNum, pageSize);
    }

    @Override
    public List<IndustryMemberCompanyVo> getMemberCompany(Integer shId, Integer pageSize, String filterField) {
        return memberCompanyQueryService.getMemberCompany(shId, pageSize, filterField);
    }

    @Override
    public Map<String, Object> getMemberCompanyByIndustry(Integer shId, Integer industryId, Integer pageNum, Integer pageSize) {
        return memberCompanyQueryService.getMemberCompanyByIndustry(shId, industryId, pageNum, pageSize);
    }

    @Override
    public List<IndustryMemberCompanyVo> getMemberIndustry(Integer shId) {
        return memberCompanyQueryService.getMemberIndustry(shId);
    }

    @Override
    public List<IndustryMemberCompanyVo> getIndustryCompany(Integer shId, Integer pageSize, String filterField, boolean isMember) {
        return memberCompanyQueryService.getIndustryCompany(shId, pageSize, filterField, isMember);
    }

    @Override
    public Map<String, Object> getCompanyList(Integer shId, String companyName, Integer tagId, Integer page, Integer size) {
        return memberCompanyQueryService.getCompanyList(shId, companyName, tagId, page, size);
    }

    @Override
    public List<XhyClassification> getUsedTags(Integer mappingShId) {
        return memberCompanyQueryService.getUsedTags(mappingShId);
    }

    @Override
    public List<CompanyPartyVo> statPartyNum(Integer shId) {
        return memberCompanyQueryService.statPartyNum(shId);
    }

    @Override
    public List<TKJob> getJobList(Integer shId) {
        return memberQueryService.getJobListWithCompany(shId);
    }

    @Override
    public List<IndustryMemberCompanyVo> getJobCompany(Integer shId, Integer pageSize, String filterField) {
        return memberCompanyQueryService.getJobCompany(shId, pageSize, filterField);
    }

    @Override
    public List<IndustryMemberCompanyVo> getRoleCompany(Integer shId, Integer pageSize, String filterField) {
        return memberCompanyQueryService.getRoleCompany(shId, pageSize, filterField);
    }

    @Override
    public Map<String, Object> getCompanyByJob(Integer shId, Integer jobId, Integer pageNum, Integer pageSize) {
        return memberCompanyQueryService.getCompanyByJob(shId, jobId, pageNum, pageSize);
    }

    @Override
    public Map<String, Object> getCompanyByRole(Integer shId, Integer roleCode, Integer pageNum, Integer pageSize) {
        return memberCompanyQueryService.getCompanyByRole(shId, roleCode, pageNum, pageSize);
    }

    @Override
    public List<Long> getAdminIds(Integer shId, Long companyId) {
        return memberCompanyQueryService.getAdminIds(shId, companyId);
    }

    @Override
    public Map<Long, Object> bringFieldAnswers(Integer shId, Long userId, String companyName, Long formId, Long companyId, Long memberId) {
        XhyCompany company = companyQueryService.getExistByCompanyName(shId, companyName);
        if (company == null) {
            return new HashMap<>();
        }
        return buildAnswersWithMemberPool(shId, formId, company, userId, companyId);
    }

    @Override
    public XhyCompany getCompanyByMemberId(Long memberId) {
        return memberCompanyQueryService.getCompanyByMemberId(memberId);
    }

    public Map<Long, Object> buildAnswersWithMemberPool(Integer shId, Long formId, XhyCompany company,
                                                        Long userId, Long loginCompanyId) {
        // 只认服务端数据判归属：前端传的 loginCompanyId 来自登录身份缓存，可能与 xhy_user.company_id 不同步，
        // 也不能拿客户端参数当权限依据（单位池里有信用代码、法人手机号等敏感字段）
        if (!isLoginUserOfCompany(shId, userId, company)) {
            return Maps.newHashMap();
        }
        List<XhyFormField> fields = formService.getFields(shId, formId, true);
        Map<Long, Object> result = new HashMap<>();
        mergeGlobalCompanyAndMemberFormFieldAnswers(shId, fields, company, result);
        return result;
    }

    /**
     * 判断登录用户是否属于该单位：优先 xhy_user.company_id，其次单位管理员（xhy_company.admin_id），
     * 再次单位会员的代表人/联络人（xhy_member_user 关联）。后两者不依赖 user.company_id，
     * 用于兼容「单位管理员/联络人的 user.company_id 未同步到管理单位」的老数据。
     */
    private boolean isLoginUserOfCompany(Integer shId, Long userId, XhyCompany company) {
        if (userId == null || company == null) {
            return false;
        }
        XhyUser loginUser = userMapper.selectByPrimaryKey(userId);
        if (loginUser != null && Objects.equals(loginUser.getCompanyId(), company.getId())) {
            return true;
        }
        XhyCompany adminCompany = companyQueryService.getAdminExist(shId, userId);
        if (adminCompany != null && Objects.equals(adminCompany.getId(), company.getId())) {
            return true;
        }
        // 单位会员的代表人/联络人：走 xhy_member_user 关联（含 member.type=2），不要求 user.company_id 已同步；
        // 不能用 getByCompanyUser——它的 SQL 里带 m.company_id = u.company_id，同步不了的老数据永远查不到
        List<XhyMember> companyMembers = memberUserQueryService.getMemberInfoByUserId(userId,
                MemberTypeEnum.COMPANY.getMemberType());
        return companyMembers != null && companyMembers.stream()
                .anyMatch(member -> Objects.equals(member.getShId(), shId)
                        && Objects.equals(member.getCompanyId(), company.getId()));
    }

    private void mergeGlobalCompanyAndMemberFormFieldAnswers(Integer shId, List<XhyFormField> fields, XhyCompany company,
                                                             Map<Long, Object> result) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getCompanyPool(), company.getId());
        if (formAnswer != null && formAnswer.getAnswer() != null) {
            Map<String, String> ansMap = formAnswer.getAnswers().stream()
                    .collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswer, (a, b) -> a));
            fields.stream().filter(e -> ansMap.containsKey(e.getAnswerMapKey()))
                    .forEach(e -> result.put(e.getId(), ansMap.get(e.getAnswerMapKey())));
        }
        XhyMember member = memberQueryService.getByCompanyId(company.getId());
        if (member != null) {
            XhyFormAnswer memberAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), member.getId());
            if (memberAnswer != null && memberAnswer.getAnswer() != null) {
                Map<String, String> memberAnsMap = memberAnswer.getAnswers().stream()
                        .collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswer, (a, b) -> a));
                fields.stream().filter(e -> memberAnsMap.containsKey(e.getAnswerMapKey()) && !result.containsKey(e.getId()))
                        .forEach(e -> result.put(e.getId(), memberAnsMap.get(e.getAnswerMapKey())));
            }
        }
    }
}
