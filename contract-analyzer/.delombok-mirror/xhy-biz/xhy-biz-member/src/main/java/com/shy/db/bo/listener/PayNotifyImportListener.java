package com.shy.db.bo.listener;

import com.shy.db.service.MemberCompanyService;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.db.dto.PayNotifyImportDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.service.UserPointAutoGrantService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.BeanUtils;
import com.shy.db.service.MemberCompanyService;
import com.shy.db.service.MemberUserService;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

public class PayNotifyImportListener extends AnalysisEventListener<PayNotifyImportDto> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PayNotifyImportListener.class);
    private final MembershipPaymentService membershipPaymentService;
    private final Integer shId;
    private final Integer branchId;
    // 代管模式（非独立运营）：缴费职务取总会一套、会员匹配不限分支、支付单分支取会员所属分支
    private final boolean delegateMode;
    private final MemberService memberService;
    private final UserPointAutoGrantService userPointAutoGrantService;
    private final JobService jobService;
    private final List<PayNotifyImportDto> list = new ArrayList<>();
    //存放该行数据为非会员或手机号和姓名对应不上等会员信息错误的数据的行数
    private final List<Integer> memberErrors;
    //存放必填字段缺失的数据的行数
    private final List<Integer> noDataList;
    //存放日期，支付方式等与会员本身无关，是由于某些数据不合法导致的错误的的数据的行数
    private final List<Integer> otherErrors;
    private final UserService userService;
    private final CompanyService companyService;
    private final MemberUserService MemberUserService;
    private final MemberCompanyService MemberCompanyService;

    public PayNotifyImportListener(MembershipPaymentService membershipPaymentService, List<Integer> memberErrors, Integer shId, Integer branchId, boolean delegateMode, List<Integer> noDataList, List<Integer> otherErrors, UserService userService, MemberService memberService, UserPointAutoGrantService userPointAutoGrantService, JobService jobService, CompanyService companyService, MemberUserService MemberUserService, MemberCompanyService MemberCompanyService) {
        this.membershipPaymentService = membershipPaymentService;
        this.shId = shId;
        this.branchId = branchId;
        this.delegateMode = delegateMode;
        this.memberService = memberService;
        this.companyService = companyService;
        this.userService = userService;
        this.userPointAutoGrantService = userPointAutoGrantService;
        this.jobService = jobService;
        this.noDataList = noDataList;
        this.otherErrors = otherErrors;
        this.memberErrors = memberErrors;
        this.MemberUserService = MemberUserService;
        this.MemberCompanyService = MemberCompanyService;
    }

    @Override
    public void invoke(PayNotifyImportDto data, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex() + 1;
        Date now = new Date();
        //缴费日期，已缴费至，缴费金额，手机号必填
        if (checkNull(data)) {
            noDataList.add(rowIndex);
            return;
        }
        String type = data.getPayTypeStr();
        int payType = getPayType(type);
        //支付类型不存在payType为0
        if (payType == 0) {
            otherErrors.add(rowIndex);
            return;
        }
        if (!NumberUtil.isDouble(data.getTotalFee()) && !NumberUtil.isInteger(data.getTotalFee())) {
            otherErrors.add(rowIndex);
            return;
        }
        //缴费日期大于当前时间或缴费日期大于已缴费至等数据都有误  或已缴费至小于当前时间或已缴费至小于过期时间(特殊情况合法)
        if (data.getTime().after(now) || data.getStartTime().after(data.getEndTime())) {
            otherErrors.add(rowIndex);
            return;
        }
        // 代管模式会员等级只有总会一套（branch_id=0），独立运营仍按所选分支机构匹配职务
        TKJob job = jobService.getIdByShIdAndJobName(shId, data.getPayDuty(), delegateMode ? 0 : branchId, 1, 1);
        if (job == null) {
            otherErrors.add(rowIndex);
            return;
        }
        // 分支不再在逐行校验阶段固定：代管模式要等会员解析完才知道这笔会费属于哪个分支
        //当数据无误时，再copy属性值进行入库操作
        //在用户必填字段填写完整，通过手机号和姓名能正确查询到会员信息，支付信息填写无误的情况下，进行数据库操作
        data.setPayType(payType);
        data.setRowIdx(rowIndex);
        //导入，将支付状态设置成已审核
        data.setJobId(job.getId());
        list.add(data);
    }

    /**
     * 检验是否有null值
     *
     * @return boolean
     */
    private boolean checkNull(PayNotifyImportDto data) {
        Field[] fields = ReflectUtil.getFields(data.getClass());
        try {
            for (Field field : fields) {
                if (field.isAnnotationPresent(ExcelIgnore.class)) {
                    continue;
                }
                field.setAccessible(true);
                Object val = field.get(data);
                if (val == null || StringUtils.isBlank(val.toString())) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return true;
        }
        return false;
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        List<String> mobile = list.stream().map(PayNotifyImportDto::getSubjectName).filter(e -> e.matches("\\d+")).collect(Collectors.toList());
        List<String> companyName = list.stream().map(PayNotifyImportDto::getSubjectName).filter(e -> !e.matches("\\d+")).collect(Collectors.toList());
        // 会员匹配范围：独立运营按所选分支机构；代管模式不限分支（会员散落各分会，靠手机号/单位名全协会识别）
        Integer memberBranchId = delegateMode ? null : branchId;
        Map<String, XhyUser> userMap = MemberUserService.getExistMobileMapWithMember(shId, memberBranchId, mobile);
        Map<String, XhyCompany> companyMap = MemberCompanyService.getExistCompanyMapWithMember(shId, memberBranchId, companyName);
        for (PayNotifyImportDto data : list) {
            if (data.getSubjectName().matches("\\d+")) {
                //手机号
                XhyUser memberUser = userMap.get(data.getSubjectName());
                if (memberUser == null) {
                    memberErrors.add(data.getRowIdx());
                    return;
                }
                data.setUserId(memberUser.getId());
                data.setMemberId(memberUser.getMemberId());
            } else {
                //单位名称
                XhyCompany company = companyMap.get(data.getSubjectName());
                if (company == null) {
                    memberErrors.add(data.getRowIdx());
                    return;
                }
                data.setUserId(company.getUserId());
                data.setMemberId(company.getMemberId());
            }
        }
        // 落库分支：代管模式同一次导入可跨分支机构，取每个会员自己的所属分支；
        // 独立运营下会员本就匹配在所选分支内，直接用所选分支、不额外查库（与改造前逐行一致）
        if (delegateMode) {
            // 一次批量取会员，避免在循环里逐个查库
            List<Long> memberIds = list.stream().map(PayNotifyImportDto::getMemberId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, XhyMember> memberMap = memberService.getByIds(memberIds).stream().collect(Collectors.toMap(XhyMember::getId, e -> e, (a, b) -> a));
            for (PayNotifyImportDto data : list) {
                XhyMember member = memberMap.get(data.getMemberId());
                // 批量查不到（如解析后被并发删除）按行报会员错误，走「任一错误即整份不导入」的既有口径，不能静默落本会
                if (member == null) {
                    memberErrors.add(data.getRowIdx());
                    continue;
                }
                // branch_id 列可空、默认 0：为空时按本会落库，避免写 null 后列表/统计按分支筛不到
                data.setBranchId(member.getBranchId() == null ? 0 : member.getBranchId());
            }
        } else {
            list.forEach(data -> data.setBranchId(branchId));
        }
        //当全部数据没问题的时候才能入库
        if (!memberErrors.isEmpty() || !noDataList.isEmpty() || !otherErrors.isEmpty()) {
            return;
        }
        membershipPaymentService.batchInsert(shId, list);
        for (PayNotifyImportDto importDto : list) {
            //更新member表里面的过期时间
            updateExpireTime(importDto.getMemberId(), importDto.getEndTime());
            // 添加会员的积分值
            XhyMembershipPayment membershipPayment = importDto.trans2Payment(shId);
            userPointAutoGrantService.addMemberFeePoint(membershipPayment.getShId(), membershipPayment.getMemberId(), membershipPayment.getUserId(), membershipPayment.getId().longValue(), membershipPayment.getStartTime(), membershipPayment.getCreateTime());
        }
    }

    private void updateExpireTime(Long memberId, Date expireTime) {
        XhyMember member = memberService.getMemberById(memberId);
        if (member.getPayedTo() == null || member.getPayedTo().before(expireTime)) {
            if (member.getExpireTime() != null && member.getExpireTime().before(expireTime)) {
                member.setExpireTime(expireTime);
            }
            member.setPayedTo(expireTime);
            MemberFormDto memberFormDto = new MemberFormDto();
            memberFormDto.setMemberId(memberId);
            BeanUtils.copyProperties(member, memberFormDto);
            memberService.updateWithFields(member.getShId(), memberFormDto);
        }
    }

    private int getPayType(String type) {
        int payType = 0;
        if (type != null) {
            switch (type) {
            case "小程序支付": 
                payType = 1;
                break;
            case "支付宝转账": 
                payType = 2;
                break;
            case "对公转账": 
                payType = 3;
                break;
            case "其他": 
                payType = 4;
                break;
            default: 
                payType = 5;
                break;
            }
        }
        return payType;
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        Throwable rootCause = ExceptionUtil.getRootCause(exception);
        log.error("读取excel出错！", rootCause);
        throw new ValidateException(rootCause.getMessage());
    }
}
