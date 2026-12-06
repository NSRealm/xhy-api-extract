package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.export.OfferPayStatExportDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.ZpStatMemberFeeMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.XhyMembershipPayment;
import com.shy.db.entity.XhyOrgSession;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.MemberOfferPayStatService;
import com.shy.db.service.MemberOfferService;
import com.shy.db.service.MembershipPaymentQueryService;
import com.shy.db.service.OrganizationService;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.vo.OfferPayStatPageVo;
import com.shy.db.vo.OfferPayStatPaymentVo;
import com.shy.db.vo.OfferPayStatRowVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * 任职缴费统计实现（task4160）。
 *
 * <p>会费年度口径见 {@link MemberOfferPayStatService}；这里只做编排：取当前届年限 →
 * 一次性查「任职 + 按年金额」→ 组装年份列/合计/非会员空值，全程不逐行查库。</p>
 *
 * @author chengzhihui
 * @date 2026/11/26
 */
@Service
public class MemberOfferPayStatServiceImpl implements MemberOfferPayStatService {

    /** 年份列上限：届次时间异常（跨度超过 20 年）直接提示修正，避免表格爆炸 */
    private static final int MAX_YEAR_COLUMNS = 20;

    @Resource
    private ZpStatMemberFeeMapper statMemberFeeMapper;
    @Resource
    private OrganizationService organizationService;
    @Resource
    private ChamberBranchService chamberBranchService;
    @Resource
    private TkChamberMapper chamberMapper;
    @Resource
    private MembershipPaymentQueryService membershipPaymentQueryService;
    @Resource
    private MemberOfferService memberOfferService;
    @Resource
    private MemberBranchScopeGuard branchScopeGuard;
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    public OfferPayStatPageVo page(Integer shId, Integer branchId, String keyword, Integer page, Integer size) {
        // 读接口：分会管理员未传机构按本机构，传了别的机构由 Guard 抛无访问权限
        Integer scopedBranchId = branchScopeGuard.scopeBranch(branchId);
        int targetBranchId = scopedBranchId == null ? 0 : scopedBranchId;

        OfferPayStatPageVo result = new OfferPayStatPageVo();
        result.setBranchId(targetBranchId);
        result.setBranchName(resolveBranchName(shId, targetBranchId));

        XhyOrgSession session = getUsableSession(shId, targetBranchId);
        if (session == null) {
            // 没有当前届就没有年份列，前端据 sessionNum=null 提示「请先设置当前届」
            result.setList(new ArrayList<>());
            result.setTotal(0);
            return result;
        }
        int startYear = DateUtil.year(session.getStartTime());
        int endYear = DateUtil.year(session.getEndTime());
        assertYearRange(startYear, endYear);
        List<String> statYears = buildYears(startYear, endYear);

        PageHelper.startPage(page == null || page < 1 ? 1 : page, size == null || size < 1 ? 20 : size);
        List<Map<String, Object>> rows = statMemberFeeMapper.statOfferFeeByYears(
                shId, targetBranchId, StringUtils.trimToNull(keyword), statYears);
        PageInfo<Map<String, Object>> pageInfo = new PageInfo<>(rows);

        List<OfferPayStatRowVo> list = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            list.add(toRowVo(row, statYears));
        }
        result.setSessionId(session.getId());
        result.setSessionNum(session.getSessionNum());
        result.setStartYear(startYear);
        result.setEndYear(endYear);
        result.setList(list);
        result.setTotal((int) pageInfo.getTotal());
        return result;
    }

    @Override
    public List<OfferPayStatPaymentVo> paymentList(Integer shId, Long offerId) {
        XhyMemberOffer offer = offerId == null ? null : memberOfferService.getById(offerId);
        AssertUtils.error(offer == null || Boolean.TRUE.equals(offer.getDeleted())
                || !Objects.equals(offer.getShId(), shId), "任职不存在");
        // 读接口同样按机构收口：跨机构直接无访问权限
        branchScopeGuard.assertBranch(offer.getBranchId());
        // 非会员任职没有会籍，也就没有缴费记录
        if (offer.getMemberId() == null || offer.getMemberId() <= 0) {
            return Collections.emptyList();
        }
        XhyOrgSession session = getUsableSession(shId, offer.getBranchId() == null ? 0 : offer.getBranchId());
        List<XhyMembershipPayment> payments = membershipPaymentQueryService.findByMemberId(
                shId, Collections.singletonList(offer.getMemberId()), true);
        if (CollUtil.isEmpty(payments)) {
            return Collections.emptyList();
        }
        List<OfferPayStatPaymentVo> list = new ArrayList<>();
        for (XhyMembershipPayment payment : payments) {
            if (!coverSession(payment, session)) {
                continue;
            }
            OfferPayStatPaymentVo vo = new OfferPayStatPaymentVo();
            vo.setId(payment.getId());
            vo.setCreateTime(payment.getCreateTime());
            vo.setPayment(payment.getPayment());
            vo.setStartTime(payment.getStartTime());
            vo.setEndTime(payment.getEndTime());
            list.add(vo);
        }
        // 附图 2 从早到晚：按缴费日期正序
        list.sort(Comparator.comparing(OfferPayStatPaymentVo::getCreateTime,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return list;
    }

    @Override
    public String resolveExportTitle(Integer shId, Integer branchId) {
        // 异步线程取不到登录态，这里在提交线程先把必填与机构范围钉死
        AssertUtils.error(branchId == null, "branchId不能为空");
        branchScopeGuard.assertBranch(branchId);
        XhyOrgSession session = getUsableSession(shId, branchId);
        AssertUtils.error(session == null, "该机构未设置当前届，请先在「历届」中设置当前届");
        return buildExportTitle(resolveBranchName(shId, branchId), session);
    }

    @Override
    public String export(OfferPayStatExportDto dto) {
        AssertUtils.error(dto == null || dto.getShId() == null, "参数错误");
        branchScopeGuard.assertBranch(dto.getBranchId());
        int targetBranchId = dto.getBranchId() == null ? 0 : dto.getBranchId();
        String branchName = resolveBranchName(dto.getShId(), targetBranchId);

        XhyOrgSession session = getUsableSession(dto.getShId(), targetBranchId);
        AssertUtils.error(session == null, "该机构未设置当前届，请先在「历届」中设置当前届");
        int startYear = DateUtil.year(session.getStartTime());
        int endYear = DateUtil.year(session.getEndTime());
        assertYearRange(startYear, endYear);
        List<String> statYears = buildYears(startYear, endYear);

        // 导出与页面同一条 SQL，只是不翻页
        List<Map<String, Object>> rows = statMemberFeeMapper.statOfferFeeByYears(
                dto.getShId(), targetBranchId, StringUtils.trimToNull(dto.getKeyword()), statYears);
        if (CollUtil.isEmpty(rows)) {
            throw new ValidateException("没有可导出记录");
        }

        List<List<String>> headers = new ArrayList<>();
        for (String header : new String[]{"序号", "姓名", "手机号码", "任职职务", "就职单位名称"}) {
            headers.add(Collections.singletonList(header));
        }
        for (String year : statYears) {
            headers.add(Collections.singletonList(year));
        }
        headers.add(Collections.singletonList("本届合计"));

        List<List<Object>> data = new ArrayList<>(rows.size());
        int index = 1;
        for (Map<String, Object> row : rows) {
            OfferPayStatRowVo vo = toRowVo(row, statYears);
            List<Object> dataRow = new ArrayList<>();
            dataRow.add(index++);
            dataRow.add(vo.getUsername());
            dataRow.add(vo.getMobile());
            dataRow.add(vo.getJobName());
            dataRow.add(vo.getCompanyName());
            for (String year : statYears) {
                BigDecimal amount = vo.getPayAmounts().get(year);
                // 无金额留空，与页面「—」一致，不写 0 误导催缴
                dataRow.add(amount == null ? "" : amount);
            }
            dataRow.add(vo.getTotalAmount() == null ? "" : vo.getTotalAmount());
            data.add(dataRow);
        }

        String title = buildExportTitle(branchName, session);
        byte[] bytes = ExcelUtils.writeExcel(data, title, headers, null);
        return cosClientUtils.uploadFile(bytes, dto.getShId(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 导出标题（也是 Excel sheet 名 / COS 文件名）：任职缴费统计_{机构名}_第N届，与页面标签同口径。
     */
    private String buildExportTitle(String branchName, XhyOrgSession session) {
        String sessionLabel = session == null || session.getSessionNum() == null
                ? "" : "第" + session.getSessionNum() + "届";
        return "任职缴费统计_" + StringUtils.defaultString(branchName) + "_" + sessionLabel;
    }

    /**
     * 单行组装：SQL 只给数值（无缴费/不在覆盖年 = 0），这里把 0 转成 null，让前端统一显示「—」。
     */
    private OfferPayStatRowVo toRowVo(Map<String, Object> row, List<String> statYears) {
        OfferPayStatRowVo vo = new OfferPayStatRowVo();
        vo.setOfferId(toLong(row.get("offerId")));
        vo.setUserId(toLong(row.get("userId")));
        vo.setMemberId(toLong(row.get("memberId")));
        vo.setMemberType(row.get("memberType") == null ? null : Integer.valueOf(String.valueOf(row.get("memberType"))));
        vo.setUsername((String) row.get("username"));
        vo.setMobile((String) row.get("mobile"));
        vo.setJobName((String) row.get("jobName"));
        vo.setCompanyName((String) row.get("companyName"));

        // 非会员（无会籍 / 会籍已删）：整行没有会费，年份与合计都留空
        boolean nonMember = vo.getMemberId() == null || vo.getMemberId() <= 0 || vo.getMemberType() == null;
        Map<String, BigDecimal> payAmounts = new TreeMap<>();
        BigDecimal total = BigDecimal.ZERO;
        if (!nonMember) {
            for (String year : statYears) {
                BigDecimal amount = toDecimal(row.get(year));
                if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                payAmounts.put(year, amount);
                total = total.add(amount);
            }
        }
        vo.setPayAmounts(payAmounts);
        vo.setTotalAmount(nonMember || total.compareTo(BigDecimal.ZERO) <= 0 ? null : total);
        return vo;
    }

    /**
     * 当前届：没有当前届或届期不完整都视为不可用（统计需要完整年份区间）。
     */
    private XhyOrgSession getUsableSession(Integer shId, Integer branchId) {
        XhyOrgSession session = organizationService.getCurrentOrgSession(shId, branchId);
        if (session == null || session.getStartTime() == null || session.getEndTime() == null) {
            return null;
        }
        return session;
    }

    private void assertYearRange(int startYear, int endYear) {
        AssertUtils.error(endYear < startYear || endYear - startYear + 1 > MAX_YEAR_COLUMNS,
                "届次时间异常，请先在「历届」中修正");
    }

    private List<String> buildYears(int startYear, int endYear) {
        List<String> years = new ArrayList<>(endYear - startYear + 1);
        for (int year = startYear; year <= endYear; year++) {
            years.add(String.valueOf(year));
        }
        return years;
    }

    /**
     * 缴费是否落在当前届区间内：终身缴费（end_time 9999）自然覆盖；任职届期缺失时不过滤。
     */
    private boolean coverSession(XhyMembershipPayment payment, XhyOrgSession session) {
        if (session == null) {
            return true;
        }
        Date payStart = payment.getStartTime() == null ? payment.getCreateTime() : payment.getStartTime();
        if (payStart != null && payStart.after(session.getEndTime())) {
            return false;
        }
        Date payEnd = payment.getEndTime();
        return payEnd == null || !payEnd.before(session.getStartTime());
    }

    /**
     * 机构名称：0 = 总会取协会简称/名称，其余取分支机构名称。
     */
    private String resolveBranchName(Integer shId, Integer branchId) {
        if (branchId != null && branchId > 0) {
            TkChamberBranch branch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
            return branch == null ? null : branch.getBranchName();
        }
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (chamber == null) {
            return null;
        }
        return StringUtils.isNotBlank(chamber.getShortName()) ? chamber.getShortName() : chamber.getName();
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        return Long.valueOf(String.valueOf(value));
    }

    private BigDecimal toDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(String.valueOf(value));
    }
}
