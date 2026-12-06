package com.shy.db.service.impl;

import com.shy.common.exception.BizException;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyInvoiceAgencyMapper;
import com.shy.db.dao.XhySignUpExpertMapper;
import com.shy.db.dto.ActivityExpertInvoiceCreateDto;
import com.shy.db.entity.XhyInvoiceAgency;
import com.shy.db.entity.XhySignUpExpert;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ActivityExpertInvoiceService;
import com.shy.db.service.ExpertService;
import com.shy.db.service.InvoiceAgencyService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.UserService;
import com.shy.db.vo.ActivityExpertInvoiceContextVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.Objects;

@Service
public class ActivityExpertInvoiceServiceImpl implements ActivityExpertInvoiceService {

    private static final int SOURCE_TYPE_ACTIVITY_EXPERT = 1;

    @Resource
    private XhySignUpExpertMapper signUpExpertMapper;
    @Resource
    private XhyInvoiceAgencyMapper invoiceAgencyMapper;
    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private ExpertService expertService;
    @Resource
    private UserService userService;
    @Resource
    private InvoiceAgencyService invoiceAgencyService;

    @Override
    public ActivityExpertInvoiceContextVo getContext(Integer shId, Long userId, Long signUpExpertId) {
        InvoiceAccess access = loadAndAssertAccess(shId, userId, signUpExpertId, false);
        XhyInvoiceAgency existing = findExistingAgency(access.signUpExpert);
        if (existing == null) {
            assertInvoiceRequired(access.signUpInfo);
        } else {
            assertExistingAgencyUsable(existing, access);
        }
        return buildContext(access, existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityExpertInvoiceContextVo create(Integer shId, Long userId, ActivityExpertInvoiceCreateDto createDto) {
        InvoiceAccess access = loadAndAssertAccess(shId, userId, createDto.getId(), true);
        XhyInvoiceAgency existing = findExistingAgency(access.signUpExpert);
        if (existing != null) {
            assertExistingAgencyUsable(existing, access);
            bindAgency(access.signUpExpert, existing.getId());
            return buildContext(access, existing);
        }

        assertInvoiceRequired(access.signUpInfo);
        String feeName = StringUtils.trimToNull(access.signUpExpert.getLaborFeeItem());
        if (feeName == null) {
            throw new BizException("劳务费用事项不能为空，请联系秘书处完善");
        }
        BigDecimal amount = access.signUpExpert.getLaborAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("发放劳务费必须大于0，请联系秘书处完善");
        }
        String businessContract = StringUtils.trimToNull(access.signUpExpert.getSignedContractUrl());
        if (Boolean.TRUE.equals(access.signUpInfo.getExpertContractEnabled())) {
            if (businessContract == null) {
                throw new BizException("请先完成劳务合同签署");
            }
        }

        XhyInvoiceAgency personalInfo = invoiceAgencyService.getAgencyInfoByUserId(userId);
        XhyInvoiceAgency agency = new XhyInvoiceAgency();
        agency.setId(SequenceUtils.getLongSequence());
        agency.setShId(shId);
        agency.setMatterName(StringUtils.trimToNull(access.signUpInfo.getTitle()));
        agency.setSourceType(SOURCE_TYPE_ACTIVITY_EXPERT);
        agency.setSourceId(access.signUpInfo.getSubjectId());
        agency.setSignUpExpertId(access.signUpExpert.getId());
        agency.setFeeName(feeName);
        agency.setUserId(userId);
        agency.setBank(personalInfo.getBank());
        agency.setBankNo(personalInfo.getBankNo());
        agency.setBusinessContract(businessContract);
        agency.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        agency.setInvoiceStatus(0);
        agency.setCreateTime(new Date());
        agency.setUpdateTime(new Date());
        agency.setDeleted(false);
        invoiceAgencyMapper.insertSelective(agency);
        bindAgency(access.signUpExpert, agency.getId());
        return buildContext(access, agency);
    }

    private InvoiceAccess loadAndAssertAccess(Integer shId, Long userId, Long signUpExpertId, boolean forUpdate) {
        if (shId == null || userId == null || signUpExpertId == null) {
            throw new BizException("参数错误");
        }
        XhySignUpExpert signUpExpert = forUpdate
                ? signUpExpertMapper.selectByIdForUpdate(signUpExpertId)
                : signUpExpertMapper.selectByPrimaryKey(signUpExpertId);
        if (signUpExpert == null || Boolean.TRUE.equals(signUpExpert.getDeleted())) {
            throw new BizException("未找到活动专家记录");
        }
        if (!Objects.equals(signUpExpert.getShId(), shId)) {
            throw new BizException("无权限访问该活动专家记录");
        }
        ZpExpertInfo expertInfo = expertService.getExpertById(signUpExpert.getExpertId());
        if (expertInfo == null || !Objects.equals(expertInfo.getUserId(), userId)) {
            throw new BizException("无权限访问该活动专家记录");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpExpert.getSuId());
        if (signUpInfo == null || !Objects.equals(signUpInfo.getShId(), shId)) {
            throw new BizException("未找到活动报名配置");
        }
        if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) {
            throw new BizException("请先提交专家表单");
        }
        XhyUser user = userService.getById(userId);
        if (user == null || !Objects.equals(user.getShId(), shId)) {
            throw new BizException("未找到专家用户信息");
        }
        return new InvoiceAccess(signUpExpert, signUpInfo, userId);
    }

    private XhyInvoiceAgency findExistingAgency(XhySignUpExpert signUpExpert) {
        if (signUpExpert.getInvoiceAgencyId() != null) {
            XhyInvoiceAgency linked = invoiceAgencyMapper.selectByPrimaryKey(signUpExpert.getInvoiceAgencyId());
            if (linked == null) {
                throw new BizException("劳务代开记录关联异常，请联系秘书处");
            }
            return linked;
        }
        return invoiceAgencyMapper.selectBySignUpExpertId(signUpExpert.getId());
    }

    private void assertExistingAgencyUsable(XhyInvoiceAgency agency, InvoiceAccess access) {
        if (Boolean.TRUE.equals(agency.getDeleted())) {
            throw new BizException("劳务代开记录已删除，请联系秘书处处理");
        }
        if (!Objects.equals(agency.getShId(), access.signUpExpert.getShId())
                || !Objects.equals(agency.getUserId(), access.userId)
                || (agency.getSignUpExpertId() != null
                && !Objects.equals(agency.getSignUpExpertId(), access.signUpExpert.getId()))) {
            throw new BizException("劳务代开记录关联异常，请联系秘书处");
        }
    }

    private void bindAgency(XhySignUpExpert signUpExpert, Long invoiceAgencyId) {
        if (signUpExpert.getInvoiceAgencyId() != null) {
            return;
        }
        XhySignUpExpert update = new XhySignUpExpert();
        update.setId(signUpExpert.getId());
        update.setInvoiceAgencyId(invoiceAgencyId);
        update.setUpdateTime(new Date());
        if (signUpExpertMapper.updateInvoiceAgencyId(update) != 1) {
            throw new BizException("劳务代开记录关联状态已变更，请重新进入");
        }
        signUpExpert.setInvoiceAgencyId(invoiceAgencyId);
    }

    private void assertInvoiceRequired(XhySignUpInfo signUpInfo) {
        if (!Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled())) {
            throw new BizException("当前活动无需申请劳务发票代开");
        }
    }

    private ActivityExpertInvoiceContextVo buildContext(InvoiceAccess access, XhyInvoiceAgency agency) {
        ActivityExpertInvoiceContextVo context = new ActivityExpertInvoiceContextVo();
        context.setId(access.signUpExpert.getId());
        context.setActivityName(access.signUpInfo.getTitle());
        context.setProjectItem(access.signUpExpert.getLaborFeeItem());
        context.setAmount(access.signUpExpert.getLaborAmount());
        context.setInvoiceAgencyId(agency == null ? null : agency.getId());
        context.setCreated(agency != null);
        return context;
    }

    private static final class InvoiceAccess {
        private final XhySignUpExpert signUpExpert;
        private final XhySignUpInfo signUpInfo;
        private final Long userId;

        private InvoiceAccess(XhySignUpExpert signUpExpert, XhySignUpInfo signUpInfo, Long userId) {
            this.signUpExpert = signUpExpert;
            this.signUpInfo = signUpInfo;
            this.userId = userId;
        }
    }
}
