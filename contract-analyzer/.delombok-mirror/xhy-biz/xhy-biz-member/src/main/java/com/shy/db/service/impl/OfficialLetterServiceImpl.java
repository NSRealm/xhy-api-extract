package com.shy.db.service.impl;

import com.shy.common.enums.Constants;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.CommonUtil;
import cn.hutool.core.date.DateUtil;
import com.shy.common.util.JsoupUtil;
import com.shy.db.dao.TKJobMapper;
import com.shy.db.dao.XhyOfficialLetterMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyOfficialLetter;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.ZpRole;
import com.shy.db.bo.JobNameFormatUtil;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.MemberFeeService;
import com.shy.db.service.RoleService;
import com.shy.db.service.UserQueryService;
import com.shy.db.vo.ZpMyJobMemShipList;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberService;
import com.shy.db.service.OfficialLetterService;
import com.shy.db.service.UserApplyService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.TextNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/17
 */
@Service
public class OfficialLetterServiceImpl implements OfficialLetterService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private XhyOfficialLetterMapper officialLetterMapper;
    @Resource
    private MemberService memberService;
    @Resource
    private UserApplyService userApplyService;
    @Resource
    private JobService jobService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private MemberFeeService memberFeeService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private RoleService roleService;

    @Override
    public void saveOrUpdate(XhyOfficialLetter officialLetter) {
        if (officialLetter.getId() == null) {
            officialLetterMapper.insertSelective(officialLetter);
        } else {
            // 编辑前按 id + 登录租户校验归属，避免仅凭 id 改到其他协会的公函
            XhyOfficialLetter exist = officialLetterMapper.selectByPrimaryKeyWithTenant(
                    officialLetter.getId(), officialLetter.getShId());
            if (exist == null || Boolean.TRUE.equals(exist.getDeleted())) {
                throw new ValidateException("未找到公函！");
            }
            officialLetterMapper.updateByPrimaryKeySelective(officialLetter);
        }
    }

    @Override
    public XhyOfficialLetter findByType(Integer shId, Integer type) {
        ZPExample example = new ZPExample(XhyOfficialLetter.class);
        example.and().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("deleted",false);
        return officialLetterMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyOfficialLetter findByMemberApply(Integer shId, Long applyId,
                                              String memberFeeOptionKey, Integer payYear) {
        XhyOfficialLetter officialLetter = findByType(shId, 1);
        //替换变量
        if(officialLetter != null){
            XhyMemberApply memberApply = userApplyService.getByIdAndShId(applyId, shId);
            if (memberApply == null || Boolean.TRUE.equals(memberApply.getDeleted())) {
                throw new ValidateException("未找到入会申请！");
            }
            officialLetter.setMemberType(memberApply.getMemberType());
            officialLetter.setApplyStatus(memberApply.getApplyStatus());
            officialLetter.setAuditStatus(memberApply.getAuditStatus());
            TKJob job = jobService.findById(memberApply.getApplyJob());
            XhyUser user = new XhyUser();
            user.setCompanyName(memberApply.getApplySubject());
            user.setJobName(job.getJobName());
            user.setUsername(memberApply.getApplySubject());
            BigDecimal memberFee;
            if (StringUtils.isNotBlank(memberFeeOptionKey)) {
                XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
                ZpRole role = roleService.getByRoleCode(shId, job.getRoleCode());
                if (role == null) {
                    throw new ValidateException("未找到会员等级角色！");
                }
                memberFee = memberFeeService.findMemberFeePriceOption(
                        memberApply, job, chamberSetting, role.getMemberModel(), memberFeeOptionKey).getAmount();
            } else if (payYear != null) {
                memberFee = memberFeeService.getMembershipPayFeeByApply(memberApply, job, payYear);
            } else {
                memberFee = memberService.getMembershipFeeByMemberApply(memberApply, job);
            }
            officialLetter.setContent(replaceVarIfNecessary(officialLetter.getContent(), user, memberFee));
        }
        return officialLetter;
    }

    @Override
    public XhyOfficialLetter findMemberFeeOfficialLetter(Integer shId, Long userId, Long memberId,
                                                         Integer orderSn, String memberFeeOptionKey, Integer payYear) {
        XhyOfficialLetter officialLetter = findByType(shId, 2);
        if (officialLetter != null && memberId != null && memberId > 0) {
            // 会费允许分享代缴，变量归属于缴费目标，不取经办人的任一关联会籍。
            XhyMember member = memberService.getMemberById(memberId);
            if (member == null || !Objects.equals(member.getShId(), shId)
                    || Boolean.TRUE.equals(member.getDeleted())) {
                throw new ValidateException("未找到缴费会员！");
            }
            TKJob job = jobService.findById(orderSn == null ? member.getJobId() : orderSn);
            if (job == null || !Objects.equals(job.getShId(), shId) || Objects.equals(job.getDeleted(), 1)) {
                throw new ValidateException("未找到缴费会员等级！");
            }
            XhyUser delegate = userQueryService.getById(member.getUserId());
            XhyUser variables = new XhyUser();
            if (delegate != null) {
                variables.setUsername(delegate.getUsername());
                variables.setCompanyName(delegate.getCompanyName());
            }
            if (member.getCompanyId() != null && member.getCompanyId() > 0) {
                XhyCompany company = companyQueryService.findById(member.getCompanyId(), false);
                if (company == null || !Objects.equals(company.getShId(), shId)
                        || Boolean.TRUE.equals(company.getDeleted())) {
                    throw new ValidateException("未找到缴费单位！");
                }
                variables.setCompanyName(company.getCompanyName());
            }
            Integer showType = member.getShowType() == null ? member.getMemberType() : member.getShowType();
            variables.setJobName(JobNameFormatUtil.reviseJobName(job.getJobName(), showType));
            XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
            boolean jobChanged = !Objects.equals(member.getJobId(), job.getId());
            if (jobChanged && !Boolean.TRUE.equals(chamberSetting.getMemberFeeChosen())) {
                throw new ValidateException("当前商会未开启会费职务选择！");
            }
            boolean selectedOption = StringUtils.isNotBlank(memberFeeOptionKey);
            BigDecimal memberFee;
            if (selectedOption) {
                memberFee = memberFeeService.resolveMemberFeePaymentPlan(
                        member, job, chamberSetting, memberFeeOptionKey, jobChanged).getAmount();
            } else if (payYear != null) {
                memberFee = memberFeeService.getMembershipPayFeeByMember(
                        member, job, payYear, jobChanged, chamberSetting);
            } else {
                memberFee = jobChanged ? job.getMembershipFees() : memberFeeService.getMembershipFeeByMemberId(member, job);
            }
            // 与续费下单一致：升级套餐抵扣结余，旧版仅按年缴费抵扣；V2 金额最低为零。
            if (jobChanged && (selectedOption || Objects.equals(job.getFeeType(), 1))) {
                ZpMyJobMemShipList jobMembership = memberService.getJobMembership(member.getId(), shId);
                if (jobMembership != null && jobMembership.getRemainFee() != null) {
                    memberFee = memberFee.subtract(jobMembership.getRemainFee());
                    if (selectedOption) {
                        memberFee = memberFee.max(BigDecimal.ZERO);
                    }
                }
            }
            officialLetter.setMemberType(member.getMemberType());
            officialLetter.setContent(replaceVarIfNecessary(officialLetter.getContent(), variables, memberFee));
            return officialLetter;
        }
        // 老版本没有缴费目标和套餐信息，保留原有参数与基础费用口径。
        //替换变量
        if(officialLetter != null && userId != null){
            XhyUser user = MemberUserService.getByIdWithMemberInfo(userId);
            if(user != null) {
                BigDecimal memberFee = null;
                if(!user.getMemberInfos().isEmpty()){
                    memberFee = memberService.getMembershipFeeByMemberId(user.getMemberInfos().get(0));
                }
                officialLetter.setContent(replaceVarIfNecessary(officialLetter.getContent(), user, memberFee));
            }
        }
        return officialLetter;
    }

    private String replaceVarIfNecessary(String content, XhyUser user, BigDecimal memberFee) {
        if (StringUtils.isNotBlank(content)) {
            //解析富文本
            Document document = Jsoup.parse(content);
            //找到文本节点
            List<TextNode> textNode = JsoupUtil.getTextNode(document);
            //遍历替换
            for (TextNode node : textNode) {
                if (node.text().contains(Constants.MSG_VAR_COMPANY)) {
                    node.text(node.text().replace(Constants.MSG_VAR_COMPANY, CommonUtil.ifBlank(user.getCompanyName(), "")));
                }
                if (node.text().contains(Constants.MSG_VAR_MEMBER_FEE)) {
                    if(memberFee == null && !user.getMemberInfos().isEmpty()){
                        memberFee = memberService.getMembershipFeeByMemberId(user.getMemberInfos().get(0));
                    }
                    node.text(node.text().replace(Constants.MSG_VAR_MEMBER_FEE, memberFee == null ? "暂无" : memberFee.toString()));
                }
                if (node.text().contains(Constants.MSG_VAR_JOB_NAME)) {
                    node.text(node.text().replace(Constants.MSG_VAR_JOB_NAME, CommonUtil.ifBlank(user.getJobName(), "")));
                }
                if (node.text().contains(Constants.MSG_VAR_USERNAME)) {
                    node.text(node.text().replace(Constants.MSG_VAR_USERNAME, CommonUtil.ifBlank(user.getUsername(), "")));
                }
                if (node.text().contains(Constants.MSG_VAR_CREATE_TIME)) {
                    node.text(node.text().replace(Constants.MSG_VAR_CREATE_TIME, DateUtil.format(new Date(), "yyyy年MM月dd日")));
                }
            }
            content = document.toString();
        }
        return content;
    }
}
