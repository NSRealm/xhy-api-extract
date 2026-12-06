package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.DateUtils;
import com.shy.common.vo.MemberListItem;
import com.shy.db.bo.ExpiredMemberExportBo;
import com.shy.db.bo.MemberShipPayRecordBo;
import com.shy.common.bo.TkPayNotifyBo;
import com.shy.db.bo.listener.PayNotifyImportListener;
import com.shy.db.dao.XhyMembershipPaymentMapper;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dto.AdminMembershipPaymentAddDto;
import com.shy.db.dto.AdminMembershipPaymentUpdateDto;
import com.shy.db.dto.MemberFeePaymentPlan;
import com.shy.db.dto.PayNotifyImportDto;
import com.shy.db.entity.*;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.service.*;
import com.shy.db.spi.order.InvoiceReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemberExpireInfo;
import com.shy.db.vo.ZpMemShipNotifyList;
import com.shy.db.vo.ZpMemShipNotifyListForExport;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 会费缴纳api
 * @createTime 2023年12月25日 12:20:00
 */
@Service
public class MembershipPaymentServiceImpl implements MembershipPaymentService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MembershipPaymentServiceImpl.class);
    /**
     * 终身会费哨兵值的年份下界；续至年份达到该值即视为想变相转为终身。
     */
    private static final int FOREVER_END_YEAR = 9000;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private XhyMembershipPaymentMapper membershipPaymentMapper;
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private MemberCertService memberCertService;
    // 按会员取缴费记录、筛处理中记录、取职务 Map 的只读实现已拆到 MembershipPaymentQueryService（#4049 环3），
    // 本类这三个方法改为转发，供 MemberFeeServiceImpl 这类只读调用方直接使用
    @Autowired
    private MembershipPaymentQueryService membershipPaymentQueryService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private InvoiceReadSpi invoiceReadSpi;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private MemberCompanyService MemberCompanyService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberFeeService memberFeeService;
    @Autowired
    private CertService certService;
    @Autowired
    private JobService jobService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private StatisticsReportTemporaryService statisticsReportTemporaryService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private TagService tagService;

    /**
     * 会费缴纳列表
     * @param dateType 日期类型 1：缴费日期（取startTime和endTime） 2：会费日期（取startYear、endYear，含首尾）
     * @return
     */
    @Override
    public Map<String, Object> memberShipList(Integer shId, Integer page, Integer limit, String username, Integer branchId, Date startTime, Date endTime, Integer dateType, Integer memberType, Integer startYear, Integer endYear, Integer jobId, Long userId, List<Integer> tagIds) {
        if (StringUtils.isNotBlank(username)) {
            username = "%" + username + "%";
        }
        String regionCode = adminService.getAdminRegion(shId, userId);
        //根据标签查询 获取关联的会员id
        List<Long> memberIds = null;
        if (CollUtil.isNotEmpty(tagIds)) {
            memberIds = tagService.getSubjectIdsByTagIds(shId, tagIds, 1);
            if (memberIds.isEmpty()) {
                return buildNullMap();
            }
        }
        //如果没有独立运营的分会，查总会时显示所有分支机构的缴费记录
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        //branchId为空表示查询全部 包括了专委会的任职
        boolean isCommittee = false;
        if (branchId != null) {
            isCommittee = chamberBranchService.getIsCommittee(branchId);
        }
        if (dateType != 1) {
            checkMemberFeeYearRange(startYear, endYear);
        }
        PageHelper.startPage(page, limit);
        MemberShipPayRecordBo payRecordBo;
        if (dateType == 1) {
            payRecordBo = getMemberShipPayList(shId, username, branchId, startTime, endTime, null, true, memberType, jobId, regionCode, memberIds, isCommittee);
        } else {
            payRecordBo = getMemberShipPayListByPayYear(shId, username, branchId, startYear, endYear, memberType, jobId, regionCode, memberIds, isCommittee);
        }
        List<ZpMemShipNotifyList> list = payRecordBo.getList();
        for (ZpMemShipNotifyList notifyList : list) {
            if (notifyList.getStartYear() != null) {
                if (notifyList.getStartYear().equals(notifyList.getEndYear())) {
                    notifyList.setPaymentYear(notifyList.getStartYear().toString());
                } else {
                    notifyList.setPaymentYear(notifyList.getStartYear() + "-" + notifyList.getEndYear());
                }
            }
        }
        // 已缴费总数
        int payMemberFeeUserCount = (int) PageInfo.of(list).getTotal();
        // 给列表设置上缴费模式
        setMemberModel(shId, list);
        setPayInfo(list);
        Map<String, Object> map = new HashMap<>();
        map.put("count", payMemberFeeUserCount);
        map.put("list", list);
        map.put("isMemFeeStatusCount", payMemberFeeUserCount);
        map.put("memberFeeSum", payRecordBo.getMemFeeSum());
        return map;
    }

    private Map<String, Object> buildNullMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("count", 0);
        map.put("list", new ArrayList<>());
        map.put("isMemFeeStatusCount", 0);
        map.put("memberFeeSum", 0);
        return map;
    }

    private void setPayInfo(List<ZpMemShipNotifyList> list) {
        List<Integer> payIds = list.stream().map(ZpMemShipNotifyList::getPayId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, TkPayNotify> notifyMap = getOrdersByPayIds(payIds);
        list.forEach(e -> {
            TkPayNotify notify = notifyMap.get(e.getPayId());
            if (notify == null) {
                return;
            }
            e.setPayType(notify.getPayType());
            if (notify.getNote() != null) {
                e.setNote(notify.getNote());
            }
        });
    }

    private void checkMemberFeeYearRange(Integer startYear, Integer endYear) {
        if (startYear == null && endYear == null) {
            return;
        }
        if (startYear == null || endYear == null || startYear > endYear || startYear < 1900 || endYear > 2100) {
            throw new ValidateException("年份不正确");
        }
    }

    private MemberShipPayRecordBo getMemberShipPayListByPayYear(Integer shId, String username, Integer branchId, Integer startYear, Integer endYear, Integer memberType, Integer jobId, String regionCode, List<Long> memberIds, boolean isCommittee) {
        String startYearParam = startYear == null ? null : startYear.toString();
        String endYearParam = endYear == null ? null : endYear.toString();
        List<ZpMemShipNotifyList> list = membershipPaymentMapper.getMemberShipPayListByPayYear(shId, username, branchId, startYearParam, endYearParam, memberType, jobId, regionCode, isCommittee, memberIds);
        BigDecimal sum = membershipPaymentMapper.getMemFeeSumByPayYear(shId, startYearParam, endYearParam, branchId, memberType, jobId, regionCode, isCommittee, memberIds);
        return MemberShipPayRecordBo.builder().list(list).memFeeSum(sum).build();
    }

    private MemberShipPayRecordBo getMemberShipPayList(Integer shId, String username, Integer branchId, Date startTime, Date endTime, String sort, boolean needSumFee, Integer memberType, Integer jobId, String regionCode, List<Long> memberIds, boolean isCommittee) {
        if (startTime != null) {
            startTime = DateUtil.beginOfDay(startTime);
            endTime = DateUtil.endOfDay(endTime);
        }
        List<ZpMemShipNotifyList> lists = membershipPaymentMapper.getMemberShipPaymentByShId(shId, username, branchId, startTime, endTime, sort, memberType, jobId, regionCode, isCommittee, memberIds);
        // 已缴总金额
        BigDecimal memFeeSum = null;
        if (needSumFee) {
            memFeeSum = membershipPaymentMapper.getMemberShipPaymentSumByShId(shId, startTime, endTime, branchId, memberType, jobId, regionCode, isCommittee, memberIds);
        }
        return MemberShipPayRecordBo.builder().list(lists).memFeeSum(memFeeSum).build();
    }

    /**
     * 给列表设置memberModel
     *
     * @param shId 商会id
     * @param list 缴费记录
     */
    private void setMemberModel(Integer shId, List<ZpMemShipNotifyList> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        // 过滤出角色码
        List<Integer> roleCodes = list.stream().map(ZpMemShipNotifyList::getRoleCode).filter(e -> !Objects.isNull(e)).collect(Collectors.toList());
        if (roleCodes.isEmpty()) {
            return;
        }
        // 查询角色
        List<ZpRole> roleList = roleService.getByRoleCodes(shId, roleCodes);
        if (roleList.isEmpty()) {
            return;
        }
        // 根据角色码设置缴费模式
        Map<Integer, Integer> roleCodeMapMemberModel = roleList.stream().collect(Collectors.toMap(ZpRole::getRoleCode, ZpRole::getMemberModel));
        for (ZpMemShipNotifyList eachOne : list) {
            Integer roleCode = eachOne.getRoleCode();
            Integer memberModel = roleCodeMapMemberModel.getOrDefault(roleCode, null);
            if (memberModel != null) {
                eachOne.setMemberModel(memberModel);
            }
        }
    }

    /**
     * 设置所属专委会信息
     * @param shId
     * @param list
     */
    private void setCommitteeInfo(Integer shId, List<ZpMemShipNotifyList> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        //获取所有会员id
        List<Long> memberIds = list.stream().map(ZpMemShipNotifyList::getMemberId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        //获取会员关联的任职
        Map<Long, List<MemberListItem>> offerMap = memberService.getOfferByLinkIds(shId, memberIds);
        //获取协会分支机构信息
        Map<Integer, String> branchNameMap = chamberBranchService.getBranchMap(shId, true);
        //获取所有会员信息
        Map<Long, XhyMember> memberMap = memberService.getByIds(memberIds).stream().collect(Collectors.toMap(XhyMember::getId, e -> e, (a, b) -> a));
        for (ZpMemShipNotifyList memShipNotify : list) {
            if (memShipNotify.getMemberId() == null) {
                return;
            }
            //拼接专委会名称
            List<MemberListItem> offerList = offerMap.getOrDefault(memShipNotify.getMemberId(), new ArrayList<>());
            String branchNames = offerList.stream().filter(e -> e.getBranchId() != null).map(e -> {
                Integer branchId = e.getBranchId();
                return branchId > 0 ? branchNameMap.get(branchId) : null;
            }).filter(Objects::nonNull).distinct().collect(Collectors.joining(","));
            memShipNotify.setCommitteeNames(branchNames);
            //获取分支机构名称
            Integer branchId = memberMap.getOrDefault(memShipNotify.getMemberId(), new XhyMember()).getBranchId();
            branchId = (branchId == null) ? 0 : branchId;
            memShipNotify.setBranchName(branchNameMap.get(branchId));
        }
    }

    /**
     * 导出会员缴费信息
     * @return
     */
    @Override
    public String exportRecordList(Integer shId, Integer branchId, Integer startYear, Integer endYear, Date startTime, Date endTime, String sort, Integer dateType, Integer memberType, Integer jobId, Long userId, List<Integer> tagIds) {
        String regionCode = adminService.getAdminRegion(shId, userId);
        //根据标签查询 获取关联的会员id
        List<Long> memberIds = null;
        if (CollUtil.isNotEmpty(tagIds)) {
            memberIds = tagService.getSubjectIdsByTagIds(shId, tagIds, 1);
            if (memberIds.isEmpty()) {
                return null;
            }
        }
        //如果没有独立运营的分会，查总会时显示所有分支机构的缴费记录
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        //branchId为空表示查询全部 包括了专委会的任职
        boolean isCommittee = false;
        if (branchId != null) {
            isCommittee = chamberBranchService.getIsCommittee(branchId);
        }
        if (dateType != 1) {
            checkMemberFeeYearRange(startYear, endYear);
        }
        MemberShipPayRecordBo payRecordBo;
        if (dateType == 1) {
            payRecordBo = getMemberShipPayList(shId, null, branchId, startTime, endTime, sort, false, memberType, jobId, regionCode, memberIds, isCommittee);
        } else {
            payRecordBo = getMemberShipPayListByPayYear(shId, null, branchId, startYear, endYear, memberType, jobId, regionCode, memberIds, isCommittee);
        }
        List<ZpMemShipNotifyList> list = payRecordBo.getList();
        if (list == null || list.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }
        //设置缴费模式
        setMemberModel(shId, list);
        //设置会员所属专委会、所属分支机构名称
        setCommitteeInfo(shId, list);
        List<ZpMemShipNotifyListForExport> exportList = 
        // 日期去掉时分秒
        // 终身的显示
        // 自然模式的已缴费至显示
        list.stream().map(e -> {
            ZpMemShipNotifyListForExport export = new ZpMemShipNotifyListForExport();
            BeanUtils.copyProperties(e, export);
            export.setPayTime(DateUtil.format(export.getCreateTime(), "yyyy-MM-dd"));
            if (Objects.equals(DateUtils.formatDate(e.getEndTime(), "yyyy"), "9999")) {
                export.setEndDay("终身");
            } else if (e.getFeeType() != null && e.getFeeType() == 1 && e.getMemberModel() == 3 && Objects.equals(e.getStartYear(), e.getEndYear()) && Objects.equals(DateUtils.formatDate(e.getEndTime(), "MM-dd"), "12-31")) {
                export.setEndDay(e.getEndYear() + "年度");
            } else {
                export.setEndDay(DateUtil.format(export.getEndTime(), "yyyy-MM-dd"));
            }
            return export;
        }).collect(Collectors.toList());
        if (exportList.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }
        setInvoiceInfo(shId, exportList, list);
        byte[] bytes = ExcelUtils.writeExcel(exportList, "会员缴费信息", null, ZpMemShipNotifyListForExport.class);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private void setInvoiceInfo(Integer shId, List<ZpMemShipNotifyListForExport> exportList, List<ZpMemShipNotifyList> list) {
        List<Integer> payIds = list.stream().map(ZpMemShipNotifyList::getPayId).distinct().collect(Collectors.toList());
        Map<Integer, TkPayNotify> notifyMap = getOrdersByPayIds(payIds);
        List<Long> invoiceIds = notifyMap.values().stream().map(TkPayNotify::getInvoiceId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, InvoiceReadSpi.InvoiceExportDto> invoiceRecordMap = invoiceReadSpi.getByIds(invoiceIds);
        exportList.forEach(e -> {
            TkPayNotify notify = notifyMap.getOrDefault(e.getPayId(), new TkPayNotify());
            e.setPayTypeStr(PayTypeEnum.getInstance(notify.getPayType()).getDesc());
            InvoiceReadSpi.InvoiceExportDto invoiceRecord = invoiceRecordMap.get(notify.getInvoiceId());
            if (invoiceRecord != null) {
                e.setInvoiceStatus(InvoiceStatusEnum.getDescByStatus(invoiceRecord.getStatus()));
                e.setInvoiceNote(notify.getNote());
                e.setInvoiceHeader(invoiceRecord.getInvoiceHeader());
                e.setTaxNumber(invoiceRecord.getTaxNumber());
                e.setEmail(invoiceRecord.getEmail());
                if (Boolean.TRUE.equals(invoiceRecord.getSpecialTicket())) {
                    e.setInvoiceType("专票");
                    e.setRegisterPlace(invoiceRecord.getRegisterPlace());
                    e.setCompanyPhone(invoiceRecord.getCompanyPhone());
                    e.setBank(invoiceRecord.getBank());
                    e.setBankAccount(invoiceRecord.getBankAccount());
                } else {
                    e.setInvoiceType("普票");
                }
            }
        });
    }

    private Map<Integer, TkPayNotify> getOrdersByPayIds(List<Integer> payIds) {
        if (payIds.isEmpty()) {
            return new HashMap<>(0);
        }
        return payNotifyService.getByIds(payIds);
    }

    @Override
    public String exportExpiredListNew(Integer shId, Integer branchId, Long userId) {
        String regionCode = adminService.getAdminRegion(shId, userId);
        List<MemberExpireInfo> memberExpireInfos = memberService.getExpiredMembers(shId, branchId, "jobDesc", regionCode);
        if (memberExpireInfos == null || memberExpireInfos.isEmpty()) {
            throw new ValidateException("暂无过期未缴费会员！");
        }
        //获取联系人信息
        List<Long> memberIds = memberExpireInfos.stream().map(MemberExpireInfo::getMemberId).collect(Collectors.toList());
        List<XhyUser> memberUsers = memberUserService.getByMemberIds(memberIds, 3);
        Map<Long, List<XhyUser>> userMap = new HashMap<>();
        if (memberUsers != null && !memberUsers.isEmpty()) {
            userMap = memberUsers.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
        }
        List<ExpiredMemberExportBo> exportBoList = new ArrayList<>();
        for (MemberExpireInfo item : memberExpireInfos) {
            //如果customFee有值，则会费标准以customFee为准
            if (item.getCustomFee() != null && item.getCustomFee().compareTo(BigDecimal.valueOf(-1)) > 0) {
                item.setMembershipFees(item.getCustomFee());
            }
            ExpiredMemberExportBo bo = new ExpiredMemberExportBo();
            BeanUtils.copyProperties(item, bo);
            bo.setPayedTo(DateUtil.format(item.getPayedTo(), "yyyy-MM-dd"));
            if (!userMap.isEmpty() && userMap.containsKey(item.getMemberId())) {
                bo.setContactName(userMap.get(item.getMemberId()).get(0).getUsername());
                bo.setContactMobile(userMap.get(item.getMemberId()).get(0).getMobile());
            }
            exportBoList.add(bo);
        }
        byte[] bytes = ExcelUtils.writeExcel(exportBoList, "未缴费会员信息", null, ExpiredMemberExportBo.class);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public Map<String, Object> importRecordList(Integer shId, MultipartFile file, Integer branchId) throws IOException {
        List<Integer> memberErrors = new ArrayList<>();
        List<Integer> noDataList = new ArrayList<>();
        List<Integer> otherErrors = new ArrayList<>();
        // 代管模式（非独立运营）：会员等级职务只有总会一套、会员散落各分支机构，不能再按所选分支机构分开导入；
        // 判据与会员导入（bug 7912）一致：只有明确为 false 才算代管，配置缺失按独立运营处理，避免误放开分支限制
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        boolean delegateMode = chamberSetting != null && Boolean.FALSE.equals(chamberSetting.getIndependentBranch());
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), PayNotifyImportDto.class, new PayNotifyImportListener(this, memberErrors, shId, branchId, delegateMode, noDataList, otherErrors, userService, memberService, userPointAutoGrantService, jobService, companyService, MemberUserService, MemberCompanyService));
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        Map<String, Object> result = new HashMap<>();
        result.put("memberErrors", memberErrors);
        result.put("memberErrorsNum", memberErrors.size());
        result.put("noData", noDataList);
        result.put("noDataNum", noDataList.size());
        result.put("otherErrors", otherErrors);
        result.put("otherErrorsNum", otherErrors.size());
//        检测输入的已缴费至时间与根据会费计算出来的相差大于一年的记录，仅做参考（未上线，加钱再给）com/shy/db/bo/PayNotifyImportListener.java:88
//        result.put("timeWarning", timeError);
        result.put("totalError", memberErrors.size() + noDataList.size() + otherErrors.size());
        return result;
    }

    @Override
    public void update(XhyMembershipPayment payment) {
        payment.setUpdateTime(new Date());
        membershipPaymentMapper.updateByPrimaryKeySelective(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(XhyMembershipPayment payment) {
        membershipPaymentMapper.insertSelective(payment);
        if (!payment.getEffective()) {
            return;
        }
        Integer shId = payment.getShId();
        // 更新已缴费至时间和过期时间
        if (payment.getMemberId() != null) {
            memberService.updateMemberPayedToAndExpireTime(payment.getMemberId(), payment.getEndTime(), payment.getEffectiveTime());
        }
        //自动更新会员证书有效期
        XhyMember member = memberService.getMemberById(payment.getMemberId());
        if (member.getMcId() > 0) {
            certService.updateExpireTime(member.getMcId(), payment.getEndTime());
        }
        // 添加到首页统计表
        statisticsReportTemporaryService.addStatisticsReportTemporaryByShIdAndCount(shId, 4, 1, payment.getCreateTime());
        //缴费时间是今年时 添加到头条表
//        if (DateUtil.thisYear() == DateUtil.year(payment.getCreateTime()) && payment.getMemberId() != null) {
//            homeHeadlineService.addMemberFee(shId, payment.getMemberId(), payment.getPayment().toString());
//        }
        //添加会员的积分值
        userPointAutoGrantService.addMemberFeePoint(payment.getShId(), payment.getMemberId(), payment.getUserId(), payment.getId().longValue(), payment.getStartTime(), payment.getCreateTime());
    }

    @Override
    public Map<String, Object> getRecordByMemberId(Integer shId, Long memberId, Integer page, Integer size) {
        ZPExample example = new ZPExample(XhyMembershipPayment.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("effective", true).andEqualTo("deleted", 0);
        example.setOrderByClause("end_time desc");
        PageHelper.startPage(page, size);
        List<XhyMembershipPayment> payments = membershipPaymentMapper.selectByExample(example);
        Map<Integer, TKJob> jobMap = getJobMap(payments);
        List<ZpMemShipNotifyList> notifyList = payments.stream().map(e -> {
            TKJob job = jobMap.getOrDefault(e.getJobId(), new TKJob());
            ZpMemShipNotifyList notify = new ZpMemShipNotifyList();
            notify.setStartTime(e.getStartTime());
            notify.setEndTime(e.getEndTime());
            notify.setTotalFee(e.getPayment());
            notify.setJobName(job.getJobName());
            notify.setRoleCode(job.getRoleCode());
            notify.setFeeType(job.getFeeType());
            notify.setCreateTime(e.getCreateTime());
            notify.setMemberFeeTermType(e.getMemberFeeTermType());
            notify.setMemberFeeOptionKey(e.getMemberFeeOptionKey());
            notify.setMemberFeePayYear(e.getMemberFeePayYear());
            notify.setPayYears(e.getPayYears());
            return notify;
        }).collect(Collectors.toList());
        setMemberModel(shId, notifyList);
        Map<String, Object> map = Maps.newHashMap();
        map.put("total", ((int) PageInfo.of(payments).getTotal()));
        map.put("list", notifyList);
        return map;
    }

    @Override
    public Map<Integer, TKJob> getJobMap(List<XhyMembershipPayment> payments) {
        // 只读装配已搬到 MembershipPaymentQueryService（#4049 环3），此处转发保持对外签名不变
        return membershipPaymentQueryService.getJobMap(payments);
    }

    @Override
    public void batchInsert(Integer shId, List<PayNotifyImportDto> list) {
        List<XhyMembershipPayment> paymentList = list.stream().map(e -> {
            TkPayNotify notify = e.trans2Order(shId);
            payNotifyService.saveOrUpdate(notify);
            XhyMembershipPayment payment = e.trans2Payment(shId);
            payment.setPayId(notify.getId());
            return payment;
        }).collect(Collectors.toList());
        membershipPaymentMapper.batchInsertSelectiveWithReturnId(paymentList);
        //将ID回写到PayNotifyImportDto中
        Map<Long, XhyMembershipPayment> paymentMap = paymentList.stream().collect(Collectors.toMap(XhyMembershipPayment::getMemberId, e -> e, (a, b) -> a));
        list.forEach(e -> {
            e.setPaymentId(paymentMap.getOrDefault(e.getMemberId(), new XhyMembershipPayment()).getId());
        });
    }

    @Override
    public XhyMembershipPayment getOneByPayId(Integer payId) {
        ZPExample example = new ZPExample(XhyMembershipPayment.class);
        example.and().andEqualTo("deleted", 0).andEqualTo("effective", 0).andEqualTo("payId", payId);
        example.setOrderByClause("create_time desc");
        return membershipPaymentMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyMembershipPayment> getListByPayId(Integer payId) {
        if (payId == null) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyMembershipPayment.class);
        example.and().andEqualTo("deleted", 0).andEqualTo("payId", payId);
        return membershipPaymentMapper.selectByExample(example);
    }

    @Override
    public List<XhyMembershipPayment> getListByPayIds(List<Integer> payIds) {
        if (payIds == null || payIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyMembershipPayment.class);
        example.and().andEqualTo("deleted", 0).andIn("payId", payIds);
        return membershipPaymentMapper.selectByExample(example);
    }

    @Override
    public void batchUpdate(List<XhyMembershipPayment> paymentList) {
        if (paymentList.isEmpty()) {
            return;
        }
        membershipPaymentMapper.batchUpdateSelective(paymentList);
    }

    @Override
    public List<MemberFeePaymentPlan> getAdminPaymentOptions(Integer shId, Long memberId) {
        XhyMember member = getAdminPaymentMember(shId, memberId);
        TKJob job = jobService.findById(member.getJobId());
        if (job == null || !Objects.equals(job.getShId(), shId)) {
            throw new ValidateException("未找到会员当前职务！");
        }
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        validateAdminPaymentEligibility(member, job, chamberSetting);
        List<MemberFeePaymentPlan> plans = memberFeeService.getMemberFeePaymentPlans(member, job, chamberSetting);
        if (plans.isEmpty()) {
            throw new ValidateException("该会员职务暂无可缴纳的会费套餐！");
        }
        return plans;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addByAdmin(AdminMembershipPaymentAddDto dto) {
        if (!Objects.equals(dto.getMemberFeePricingVersion(), MemberFeePriceConfig.PRICING_VERSION_V2)) {
            throw new ValidateException("后台补录仅支持V2会费套餐！");
        }
        XhyMember member = getAdminPaymentMember(dto.getShId(), dto.getMemberId());
        validateAdminPaymentUser(dto.getMemberId(), dto.getUserId());
        TKJob job = jobService.findById(member.getJobId());
        if (job == null || !Objects.equals(job.getShId(), dto.getShId())) {
            throw new ValidateException("未找到会员当前职务！");
        }
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(dto.getShId());
        validateAdminPaymentEligibility(member, job, chamberSetting);
        MemberFeePaymentPlan plan = memberFeeService.resolveMemberFeePaymentPlan(member, job, chamberSetting, dto.getMemberFeeOptionKey());
        validateAdminPayType(dto.getPayType());
        BigDecimal paymentAmount = dto.getPayment() == null ? plan.getAmount() : dto.getPayment();
        Date startTime = plan.getStartTime();
        Date endTime = plan.getEndTime();
        if ((dto.getStartTime() == null) != (dto.getEndTime() == null)) {
            throw new ValidateException("缴费起始和续至日期必须同时填写！");
        }
        if (dto.getStartTime() != null) {
            startTime = DateUtil.beginOfDay(dto.getStartTime());
            endTime = DateUtil.beginOfDay(dto.getEndTime());
            if (endTime.before(startTime)) {
                throw new ValidateException("缴费续至日期不能早于缴费起始日期！");
            }
            Date expectedEndTime = memberFeeService.getJobExpireTime(startTime, plan.getPayYear(), plan.getTermType(), chamberSetting, job);
            if (!DateUtil.isSameDay(endTime, expectedEndTime)) {
                throw new ValidateException("缴费起止日期与所选会费套餐期限不一致！");
            }
        }
        Date payTime = dto.getCreateTime() == null ? new Date() : dto.getCreateTime();
        TkPayNotify notify = new TkPayNotify();
        notify.setBranchId(member.getBranchId());
        notify.setMemberId(member.getId());
        notify.setUserId(dto.getUserId());
        notify.setShId(dto.getShId());
        notify.setTotalFee(paymentAmount);
        notify.setPayStatus(1);
        notify.setCreateTime(payTime);
        notify.setPayTime(payTime);
        notify.setPayType(dto.getPayType());
        notify.setNote(dto.getNote());
        notify.setOrderType(1);
        notify.setOrderSn(job.getId().toString());
        payNotifyService.saveOrUpdate(notify);
        XhyMembershipPayment payment = new XhyMembershipPayment();
        payment.setShId(dto.getShId());
        payment.setMemberId(member.getId());
        payment.setJobId(job.getId());
        payment.setPayId(notify.getId());
        payment.setPayment(paymentAmount);
        payment.setStartTime(startTime);
        payment.setEndTime(endTime);
        payment.setEffectiveTime(endTime);
        payment.setEffective(true);
        payment.setCreateTime(payTime);
        payment.setUpdateTime(new Date());
        payment.setMemberFeeTermType(plan.getTermType());
        payment.setMemberFeeOptionKey(plan.getOptionKey());
        payment.setMemberFeePayYear(plan.getPayYear());
        payment.setUrgeBranchId(member.getBranchId());
        payment.setUserId(dto.getUserId());
        add(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByAdmin(AdminMembershipPaymentUpdateDto dto) {
        // 锁前数据仅定位订单，所有校验、合并和权益比较均使用锁后的当前明细。
        XhyMembershipPayment source = membershipPaymentMapper.selectByPrimaryKey(dto.getId());
        if (source == null || source.getPayId() == null) {
            throw new ValidateException("缴费记录不存在或没有关联订单，无法编辑！");
        }
        Integer payId = source.getPayId();
        TkPayNotify notify = payNotifyService.getByIdForUpdate(payId);
        XhyMembershipPayment current = membershipPaymentMapper.selectByIdForUpdate(dto.getId());
        if (current == null || Boolean.TRUE.equals(current.getDeleted()) || !Objects.equals(current.getShId(), dto.getShId()) || !Objects.equals(current.getPayId(), payId)) {
            throw new ValidateException("会费缴纳记录不存在或关联订单已变更，请刷新后重试！");
        }
        validateAdminPaymentOrder(notify);
        if (!Objects.equals(notify.getShId(), dto.getShId())) {
            throw new ValidateException("缴费订单不属于当前协会！");
        }
        validateAdminPaymentUpdate(dto, notify);
        Date newStartTime = dto.getStartTime() == null ? current.getStartTime() : DateUtil.beginOfDay(dto.getStartTime());
        Date newEndTime = resolveAdminPaymentEndTime(current, dto);
        boolean periodChanged = !Objects.equals(newStartTime, current.getStartTime()) || !Objects.equals(newEndTime, current.getEndTime());
        if (periodChanged && newStartTime != null && newEndTime != null && !MemberFeePriceConfig.TERM_TYPE_LIFETIME.equals(current.getMemberFeeTermType()) && !newEndTime.after(newStartTime)) {
            throw new ValidateException("缴费续至日期必须晚于缴费起始日期！");
        }
        // 只写提交字段，未变更期间时保留原有 effectiveTime（可能有额外宽限期）。
        XhyMembershipPayment payment = new XhyMembershipPayment();
        payment.setId(current.getId());
        payment.setCreateTime(dto.getCreateTime());
        payment.setPayment(dto.getPayment());
        if (periodChanged) {
            payment.setStartTime(newStartTime);
            payment.setEndTime(newEndTime);
            payment.setEffectiveTime(newEndTime);
        }
        payment.setUpdateTime(new Date());
        membershipPaymentMapper.updateByPrimaryKeySelective(payment);
        updateAdminPaymentOrder(dto, notify);
        updateAdminPaymentMember(current, newEndTime);
    }

    private void validateAdminPaymentUpdate(AdminMembershipPaymentUpdateDto dto, TkPayNotify notify) {
        // Service 同时守住校验边界，避免内部调用绕过 Controller 的 Bean Validation。
        String reason = StringUtils.trimToEmpty(dto.getReason());
        if (reason.isEmpty() || reason.length() > 50) {
            throw new ValidateException("修改原因去除首尾空白后须为1至50个字符！");
        }
        dto.setReason(reason);
        if (dto.getPayment() != null) {
            if (dto.getPayment().scale() > 2 || dto.getPayment().signum() < 0 || dto.getPayment().compareTo(new BigDecimal("99999999.99")) > 0) {
                throw new ValidateException("实缴会费须为0至99999999.99之间，最多保留两位小数！");
            }
            if (StringUtils.isNotBlank(notify.getTransactionId())) {
                throw new ValidateException("线上支付订单不允许修改实缴会费！");
            }
            if (!Objects.equals(notify.getPayType(), PayTypeEnum.OFFLINE_PAY.getPayType())) {
                throw new ValidateException("仅线下收款记录允许修改实缴会费！");
            }
        }
        if (notify.getPayStatus() != null && notify.getPayStatus() != 1 && !Objects.equals(notify.getPayType(), PayTypeEnum.OFFLINE_PAY.getPayType())) {
            throw new ValidateException("尚未完成支付的缴费记录不可编辑！");
        }
        if (dto.getCreateTime() != null && (dto.getCreateTime().after(new Date()) || dto.getCreateTime().before(DateUtil.parse("2000-01-01")))) {
            throw new ValidateException("缴费时间必须在2000-01-01至当前时间之间！");
        }
    }

    private void updateAdminPaymentOrder(AdminMembershipPaymentUpdateDto dto, TkPayNotify notify) {
        // 重算使用当前锁读列表，避免 RR 一致性快照漏掉此前已提交的其他明细变更。
        TkPayNotify update = new TkPayNotify();
        update.setId(notify.getId());
        update.setPayTime(dto.getCreateTime());
        update.setNote(dto.getNote());
        if (dto.getPayment() != null) {
            List<XhyMembershipPayment> payments = membershipPaymentMapper.selectByPayIdForUpdate(dto.getShId(), notify.getId());
            BigDecimal totalPayment = payments.stream().map(XhyMembershipPayment::getPayment).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            update.setTotalFee(totalPayment);
        }
        update.setUpdateTime(new Date());
        payNotifyService.saveOrUpdate(update);
    }

    private void updateAdminPaymentMember(XhyMembershipPayment current, Date newEndTime) {
        if (newEndTime == null || current.getEndTime() == null || !newEndTime.after(current.getEndTime())) {
            return;
        }
        // 不同订单也按会员行串行比较权益，禁止较短的新请求覆盖已提交的更长期限。
        XhyMember member = memberMapper.selectByIdForUpdate(current.getMemberId());
        if (member == null || !Objects.equals(member.getShId(), current.getShId())) {
            throw new ValidateException("未找到当前协会会员信息！");
        }
        if (member.getPayedTo() != null && !newEndTime.after(member.getPayedTo())) {
            return;
        }
        memberFeeService.updateMemberPayedToAndExpireTime(member.getId(), newEndTime, newEndTime);
        if (member.getMcId() != null && member.getMcId() > 0) {
            // 证书域自行锁定并只延长既有证书，无证书时不创建。
            memberCertService.updateExpireTimeIfLater(current.getShId(), member.getMcId(), newEndTime);
        }
    }

    private void validateAdminPaymentOrder(TkPayNotify notify) {
        if (notify == null || Integer.valueOf(1).equals(notify.getDeleted())) {
            throw new ValidateException("缴费记录关联订单不存在，无法编辑！");
        }
        if ((notify.getRefundStatus() != null && notify.getRefundStatus() > 0 && !Integer.valueOf(4).equals(notify.getRefundStatus())) || Integer.valueOf(-1).equals(notify.getPayStatus())) {
            throw new ValidateException("退款中或已退款记录不可编辑！");
        }
    }

    /**
     * 编辑以提交的期间为准：起始与续至成对提交，终身套餐续至固定。
     * 套餐年数是下单快照，不参与更新，也不再由它反推续至。
     */
    private Date resolveAdminPaymentEndTime(XhyMembershipPayment source, AdminMembershipPaymentUpdateDto dto) {
        if (dto.getStartTime() == null && dto.getEndTime() == null) {
            return source.getEndTime();
        }
        if (MemberFeePriceConfig.TERM_TYPE_LIFETIME.equals(source.getMemberFeeTermType())) {
            if (dto.getEndTime() != null && !Constants.isForever(DateUtil.beginOfDay(dto.getEndTime()))) {
                throw new ValidateException("终身套餐续至日期不可修改！");
            }
            return Constants.FOREVER;
        }
        if (dto.getStartTime() == null || dto.getEndTime() == null) {
            throw new ValidateException("缴费起始和续至须同时提交！");
        }
        Date startTime = DateUtil.beginOfDay(dto.getStartTime());
        Date endTime = DateUtil.beginOfDay(dto.getEndTime());
        if (!endTime.after(startTime)) {
            throw new ValidateException("缴费续至日期必须晚于缴费起始日期！");
        }
        // 终身为独立套餐类型，不允许用续至填 9999 绕过套餐类型限制。
        if (DateUtil.year(endTime) >= FOREVER_END_YEAR) {
            throw new ValidateException("年限套餐续至不能设为终身，请选择终身套餐！");
        }
        // 年度套餐按实际覆盖期间修正，不再限制 5 年；历史空类型记录保持原有 5 年上限。
        if (!MemberFeePriceConfig.TERM_TYPE_YEAR.equals(source.getMemberFeeTermType())) {
            Date maxEndTime = DateUtil.offset(startTime, DateField.YEAR, 5);
            if (endTime.after(maxEndTime)) {
                throw new ValidateException("历史缴费期间最多支持5年！");
            }
        }
        return endTime;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer shId, Integer membershipId) {
        XhyMembershipPayment membershipPayment = membershipPaymentMapper.selectByPrimaryKey(membershipId);
        if (membershipPayment == null || Boolean.TRUE.equals(membershipPayment.getDeleted()) || !Objects.equals(membershipPayment.getShId(), shId)) {
            throw new ValidateException("未找到会费缴纳记录！");
        }
        membershipPaymentMapper.logicDeleteById(membershipId);
        //如果此时订单没有别的缴费记录，需要删除订单。如果还有其他的缴费记录，从订单总金额扣除这笔缴费的金额
        if (membershipPayment.getPayId() != null) {
            List<XhyMembershipPayment> paymentList = getListByPayId(membershipPayment.getPayId());
            if (!paymentList.isEmpty()) {
                payNotifyService.updateTotalFee(membershipPayment.getPayId(), membershipPayment.getPayment());
            } else {
                payNotifyService.delete(membershipPayment.getPayId());
            }
        }
    }

    private XhyMember getAdminPaymentMember(Integer shId, Long memberId) {
        XhyMember member = memberService.getMemberById(memberId);
        if (member == null || Boolean.TRUE.equals(member.getDeleted()) || !Objects.equals(member.getShId(), shId)) {
            throw new ValidateException("未找到会员信息！");
        }
        return member;
    }

    private void validateAdminPaymentUser(Long memberId, Long userId) {
        List<XhyUser> users = memberUserService.getByMemberIdAndUserType(memberId, null);
        boolean paymentUser = CollUtil.isNotEmpty(users) && users.stream().anyMatch(user -> Objects.equals(user.getId(), userId));
        if (!paymentUser) {
            throw new ValidateException("支付人不属于当前会员！");
        }
    }

    private void validateAdminPaymentEligibility(XhyMember member, TKJob job, XhyGlobalConfig chamberSetting) {
        if (Constants.isForever(member.getPayedTo())) {
            throw new ValidateException("该会员已终身缴费，无需重复缴纳！");
        }
        boolean customV2MemberFeePricing = memberFeeService.hasV2CustomMemberFeePriceConfig(member);
        if (!customV2MemberFeePricing && !memberFeeService.hasV2MemberFeePriceConfig(job)) {
            throw new ValidateException("该会员职务未配置V2会费套餐！");
        }
        if (Objects.equals(job.getForbidden(), 1)) {
            throw new ValidateException("该会员职务已禁用，无法补录会费！");
        }
        if (member.getCustomFee() != null && member.getCustomFee().intValue() != -1 && !customV2MemberFeePricing) {
            throw new ValidateException("自定义会费会员暂不支持会费套餐！");
        }
        ZpRole role = memberService.getRoleByMemberId(member.getId(), member.getShId());
        if (role == null || role.getMemberModel() == null) {
            throw new ValidateException("未找到会员当前职务角色！");
        }
        if (Objects.equals(role.getMemberModel(), 3) && Boolean.TRUE.equals(chamberSetting.getMemberFeeNaturalYearCurrentOnly()) && checkPaymentYear(member.getShId(), member.getId(), String.valueOf(DateUtil.year(new Date())))) {
            throw new ValidateException("该会员已缴纳本年度会费！");
        }
    }

    private void validateAdminPayType(Integer payType) {
        boolean supported = Arrays.asList(PayTypeEnum.MINA_PAY.getPayType(), PayTypeEnum.ALI_PAY.getPayType(), PayTypeEnum.OFFLINE_PAY.getPayType(), PayTypeEnum.OTHER_PAY.getPayType(), PayTypeEnum.WECHAT_PAY.getPayType(), PayTypeEnum.FREE.getPayType()).contains(payType);
        if (!supported) {
            throw new ValidateException("支付方式不正确！");
        }
    }

    /**
     * 仅逻辑删除会费记录，不联动订单；不得用于退款。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDeleteByPayId(Integer payId) {
        if (payId == null || payId <= 0) {
            return;
        }
        List<XhyMembershipPayment> paymentList = getListByPayId(payId);
        if (paymentList.isEmpty()) {
            return;
        }
        for (XhyMembershipPayment payment : paymentList) {
            membershipPaymentMapper.logicDeleteById(payment.getId());
        }
    }

    @Override
    public Boolean checkPaymentYear(Integer shId, Long memberId, String year) {
        return existsPaymentCoveringYear(shId, memberId, year, true);
    }

    @Override
    public Boolean existsPaymentCoveringYear(Integer shId, Long memberId, String year, Boolean effective) {
        year = year + "-12-31";
        ZPExample example = new ZPExample(XhyMembershipPayment.class);
        Example.Criteria criteria = example.and().andEqualTo("deleted", 0).andEqualTo("shId", shId).andEqualTo("memberId", memberId).andLessThanOrEqualTo("startTime", year).andGreaterThanOrEqualTo("endTime", year);
        if (effective != null) {
            criteria.andEqualTo("effective", effective);
        }
        return membershipPaymentMapper.selectCountByExample(example) > 0;
    }

    @Override
    public Boolean getInFlightPaymentCoveringYear(Integer shId, Long memberId, String year) {
        String yearEnd = year + "-12-31";
        ZPExample example = new ZPExample(XhyMembershipPayment.class);
        example.and().andEqualTo("deleted", 0).andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("effective", false).andLessThanOrEqualTo("startTime", yearEnd).andGreaterThanOrEqualTo("endTime", yearEnd);
        return CollUtil.isNotEmpty(findInFlightUneffectivePayments(membershipPaymentMapper.selectByExample(example)));
    }

    @Override
    public List<XhyMembershipPayment> findInFlightUneffectivePayments(List<XhyMembershipPayment> payments) {
        // 只读筛选已搬到 MembershipPaymentQueryService（#4049 环3），此处转发保持对外签名不变
        return membershipPaymentQueryService.findInFlightUneffectivePayments(payments);
    }

    @Override
    public List<XhyMembershipPayment> findByMemberId(Integer shId, List<Long> memberIds, Boolean effective) {
        // 只读查询已搬到 MembershipPaymentQueryService（#4049 环3）：super-admin/ChangeApply 等调用方仍走本方法
        return membershipPaymentQueryService.findByMemberId(shId, memberIds, effective);
    }

    @Override
    public List<ZpMemShipNotifyList> getDetailListByPayId(Integer payId) {
        return membershipPaymentMapper.getDetailListByPayId(payId);
    }
}
