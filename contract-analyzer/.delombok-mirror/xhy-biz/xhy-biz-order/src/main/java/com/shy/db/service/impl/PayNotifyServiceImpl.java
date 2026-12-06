package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ChamberBranchBo;
import com.shy.common.bo.GlobalConfigBo;
import com.shy.common.bo.MemberBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.*;
import com.shy.db.bo.ActivityFeeExportBo;
import com.shy.db.bo.OfflinePayExportBo;
import com.shy.db.bo.OrderSearchBo;
import com.shy.db.dao.TkPayNotifyMapper;
import com.shy.db.dao.XhyPayLogMapper;
import com.shy.db.dto.InvoiceSaveDto;
import com.shy.db.eleInvoice.context.EleInvoiceHandlerContext;
import com.shy.db.eleInvoice.dto.InvoiceConfirmResult;
import com.shy.db.eleInvoice.dto.SpecialInfo;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.eleInvoice.dto.pst.InvoiceGoodsInfo;
import com.shy.db.eleInvoice.handler.EleInvoiceHandler;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.shy.db.eleInvoice.support.XhyEleInvoiceInfoArInvoiceFill;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.notice.NoticeFutureAwaiter;
import com.shy.db.notice.NoticeResult;
import com.shy.db.service.*;
import com.shy.db.spi.activity.ActivityResourceReadSpi;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.spi.member.ChamberBranchReadSpi;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.order.OfflinePayAuditNotifySpi;
import com.shy.db.spi.order.PaySearchFilter;
import com.shy.db.spi.order.PaySubjectInfo;
import com.shy.db.spi.order.PaySubjectResolver;
import com.shy.db.spi.order.SignUserFeeInfo;
import com.shy.db.spi.user.UserPoolSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.pay.context.PayHandlerContext;
import com.shy.db.pay.handler.AbstractPayHandler;
import com.shy.db.pay.util.InvoiceNameUtils;
import com.shy.db.vo.BatchSyncInvoiceStatusVo;
import com.shy.db.vo.OfflinePayAuditResultVo;
import com.shy.db.vo.PayNotifyItem;
import com.shy.db.vo.PayNotifyOrderDetailVo;
import com.shy.db.vo.ZpMemShipRecordByWxPay;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
@Service
public class PayNotifyServiceImpl implements PayNotifyService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PayNotifyServiceImpl.class);
    private final Logger logger = LoggerFactory.getLogger(PayNotifyServiceImpl.class);
    /**
     * 发票明细金额、税额与票面展示一致（元，2 位小数）
     */
    private static final int INVOICE_MONEY_SCALE = 2;
    /**
     * 报名拆行开票时单价精度，与数量相乘后尽量贴近行含税金额
     */
    private static final int SIGN_FEE_UNIT_PRICE_SCALE = 8;
    /**
     * 服务订单导出靠前的固定列，顺序即 Excel 列顺序
     */
    private static final List<String> SERVICE_ORDER_HEAD_FIELDS = Arrays.asList("branchName", "companyName", "username", "mobile");
    /**
     * 服务订单导出靠后的开票列，与 ActivityFeeExportBo 上开票字段顺序一致
     */
    private static final List<String> SERVICE_ORDER_INVOICE_FIELDS = Arrays.asList("invoice", "invoiceType", "invoiceHeader", "taxNumber", "email", "registerPlace", "companyPhone", "bank", "bankAccount", "invoiceNote", "invoiceContactInfo", "shipUser", "shipMobile", "address", "expressNo", "invoiceNum");
    /**
     * 只在页面导出、按列表勾选出现的列，全量导出排除
     */
    private static final Set<String> SERVICE_ORDER_PAGE_ONLY_FIELDS = new HashSet<>(Arrays.asList("payTime", "orderType"));
    /**
     * 被支付对象名称反查支付单 id 的数量上限：一次筛选会放大成 计数/列表/统计 3 条带 IN 的 SQL，
     * 超过该数量既没有核对价值，也可能撑破 range_optimizer_max_mem_size 导致主查询退化为扫表
     */
    private static final int PAY_SUBJECT_MAX_PAY_IDS = 2000;
    @Autowired
    private TkPayNotifyMapper payNotifyMapper;
    // 按 id 取单、订单标题装配等只读能力已拆到 PayNotifyQueryService（#4049 环3），
    // 本类改为转发，不再直接依赖 OrderTitleService 集合与 MemberFeeTitleResolver
    @Autowired
    private PayNotifyQueryService payNotifyQueryService;
    @Autowired
    private List<PaySubjectResolver> paySubjectResolvers;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private MemberReadSpi memberReadSpi;
    @Autowired
    private UserPoolSpi userPoolSpi;
    @Autowired
    private ChamberBranchReadSpi chamberBranchReadSpi;
    // 协会级配置（确认支付是否必须上传支付凭证）：order 是通用支付域，只能经 SPI 读协会业务配置
    @Autowired
    private ChamberConfigReadSpi chamberConfigReadSpi;
    // ObjectProvider 注入：缺失 activity 域实现时降级（活动标题回填置空），不阻断支付核心启动
    @Autowired
    private ObjectProvider<ActivityResourceReadSpi> activityResourceReadSpiProvider;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private InvoiceRetryService invoiceRetryService;
    @Autowired
    private EleInvoiceHandlerContext invoiceHandlerContext;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private ShipAddressService shipAddressService;
    @Autowired
    private CompanyBusinessQueryService companyBusinessQueryService;
    @Autowired
    private OfflinePayAuditNotifySpi offlinePayAuditNotifySpi;
    @Resource
    private XhyPayLogMapper payLogMapper;
    @Resource
    private RedisUtil redisUtil;
    @Autowired
    private PayInvoiceSettingService payInvoiceSettingService;
    @Autowired
    private PayHandlerContext payHandlerContext;
    @Autowired
    private ListColumnConfigService listColumnConfigService;

    @Override
    public Integer delete(Integer id) {
        return payNotifyMapper.logicDeleteById(id);
    }

    @Override
    public void saveOrUpdate(TkPayNotify payNotify) {
        if (payNotify.getId() == null) {
            payNotifyMapper.insertSelective(payNotify);
        } else {
            payNotifyMapper.updateByPrimaryKeySelective(payNotify);
        }
    }

    @Override
    public Map<String, Object> getWxPayNotifyList(Integer shId, Date startTime, Date endTime, Integer branchId, Integer payType, Integer orderType, Long subjectId, Integer flowType, int page, int rows) {
        if (startTime != null) {
            startTime = DateUtil.beginOfDay(startTime);
        }
        if (endTime != null) {
            endTime = DateUtil.endOfDay(endTime);
        }
        PageHelper.startPage(page, rows);
        List<ZpMemShipRecordByWxPay> list = payNotifyMapper.selectWxPayList(shId, startTime, endTime, orderType, payType, subjectId, branchId, flowType);
        // payer 用户展示字段由装配层批量回填（老 SQL 的 xhy_user JOIN 已移除，支付核心不再 JOIN 用户表）
        fillWxPayUserInfo(list);
        Map<String, Object> payAmountMap = payNotifyMapper.statWxPayAmount(shId, startTime, endTime, orderType, payType, subjectId, branchId, flowType);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("income", payAmountMap == null || payAmountMap.get("income") == null ? BigDecimal.ZERO : payAmountMap.get("income"));
        map.put("refund", payAmountMap == null || payAmountMap.get("refund") == null ? BigDecimal.ZERO : payAmountMap.get("refund"));
        map.put("count", (int) PageInfo.of(list).getTotal());
        return map;
    }

    /**
     * 微信支付流水 payer 用户展示字段批量回填（username/mobile/companyName/companyJob）：
     * 替代老 SQL 的 xhy_user JOIN，支付核心查询不再 JOIN 用户表；批量取用户避免循环查询。
     */
    private void fillWxPayUserInfo(List<ZpMemShipRecordByWxPay> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> userIds = list.stream().map(ZpMemShipRecordByWxPay::getUserId).filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        list.forEach(e -> {
            UserBo user = userMap.get(e.getUserId());
            if (user != null) {
                e.setUsername(user.getUsername());
                e.setMobile(user.getMobile());
                e.setCompanyName(user.getCompanyName());
                e.setCompanyJob(user.getCompanyJob());
            }
        });
    }

    private void setFeeName(List<TkPayNotify> payNotifies) {
        List<Integer> pyIds = payNotifies.stream().map(TkPayNotify::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (!pyIds.isEmpty()) {
            // 票种名称由各业务域 resolver 批量提供（仅 signup 域实现）
            Map<Integer, String> map = new HashMap<>();
            for (PaySubjectResolver resolver : paySubjectResolvers) {
                map.putAll(resolver.getFeeNamesByPayIds(pyIds, payNotifies.get(0).getShId()));
            }
            payNotifies.forEach(e -> {
                e.setFeeName(map.getOrDefault(e.getId(), ""));
            });
        }
    }

    private void setUserData(Integer shId, List<TkPayNotify> payNotifies) {
        List<Long> userIds = payNotifies.stream().map(TkPayNotify::getUserId).filter(e -> e > 0).collect(Collectors.toList());
        userIds.addAll(payNotifies.stream().map(TkPayNotify::getAuditUserId).filter(Objects::nonNull).collect(Collectors.toList()));
        if (userIds.isEmpty()) {
            return;
        }
        List<Long> memberIds = payNotifies.stream().map(TkPayNotify::getMemberId).filter(e -> e > 0).collect(Collectors.toList());
        // 会员/用户展示数据统一经 SPI 批量获取，避免核心反向依赖会员域服务
        Map<Long, MemberBo> memberMap = memberReadSpi.getByIds(memberIds).stream().collect(Collectors.toMap(MemberBo::getId, e -> e));
        List<Long> adminIds = memberMap.values().stream().map(MemberBo::getAdminId).filter(Objects::nonNull).filter(e -> e > 0).distinct().collect(Collectors.toList());
        userIds.addAll(adminIds);
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        // companyName 取支付人（userId）单位名称，不取被支付会员单位
        payNotifies.forEach(e -> {
            UserBo user = userMap.get(e.getUserId());
            MemberBo member = memberMap.get(e.getMemberId());
            if (user != null) {
                e.setUsername(user.getUsername());
                e.setCompanyJob(user.getCompanyJob());
                e.setCompanyName(user.getCompanyName());
                e.setMobile(user.getMobile());
            }
            if (member != null) {
                user = userMap.getOrDefault(member.getAdminId(), new UserBo());
                e.setAdminName(user.getUsername());
            }
            if (e.getAuditUserId() != null) {
                user = userMap.get(e.getAuditUserId());
                if (user != null) {
                    e.setAuditUserName(user.getUsername());
                }
            }
        });
        memberUserSpi.disposeJobName(shId, payNotifies);
    }

    private List<TkPayNotify> getPayOrders(OrderSearchBo searchBo) {
        List<TkPayNotify> notifies = payNotifyMapper.getPayOrders(searchBo);
        if (notifies.isEmpty()) {
            return notifies;
        }
        setUserData(searchBo.getShId(), notifies);
        setPaySubject(notifies);
        setTitle(notifies);
        setFeeName(notifies);
        // 老 SQL 里 ur.id requestId 已移除，报名类订单在此统一回填（列表与导出共用）
        fillRequestId(notifies);
        return notifies;
    }

    /**
     * 业务过滤反查：把 分会/签到状态/参会人/主体名搜索 等业务侧条件分派给各业务域 SPI，
     * 反查成支付单 id 集合，核心查询以 pn.id in (...) 收口，支付核心不再 JOIN 业务表。
     * 返回 null 表示无业务域限制；返回空集合表示过滤后无匹配，调用方直接返回空页。
     */
    private List<Integer> resolveBusinessFilterPayIds(OrderSearchBo searchBo) {
        Integer orderType = searchBo.getOrderType();
        PaySearchFilter filter = new PaySearchFilter();
        filter.setOrderType(orderType);
        filter.setFeeId(searchBo.getFeeId());
        filter.setBranchId(searchBo.getBranchId());
        filter.setCheckStatus(searchBo.getCheckStatus());
        filter.setUserIds(searchBo.getUserIds());
        filter.setMemberName(StringUtils.isBlank(searchBo.getMemberName()) ? null : searchBo.getMemberName());
        List<Integer> result = null;
        for (PaySubjectResolver resolver : paySubjectResolvers) {
            // 不预先按 orderType/票种短路：各域自己判断能承接哪些条件，不适用时返回 null（不限制也不查库）。
            // 条件支持范围只维护在 resolver 内，否则「调用方预判 + 实现判断」两处不一致时就会重现「选了不生效」。
            if (orderType != null && !resolver.getSupportedOrderTypes().contains(orderType)) {
                continue;
            }
            List<Integer> payIds = resolver.getPayIdsBySearch(searchBo.getShId(), filter);
            if (payIds == null) {
                // 该业务域无适用的过滤条件，不产生限制
                continue;
            }
            if (payIds.isEmpty()) {
                // 任一过滤条件命中为空 → 整页为空
                return Collections.emptyList();
            }
            result = result == null ? payIds : intersectPayIds(result, payIds);
        }
        // 被支付对象名称：zp_pay_notify 没有该列，按展示口径（会费/入会=会员姓名或单位名，报名类=报名人姓名）反查支付单 id。
        // 与上面各域条件不同：名称是「同一含义跨域」条件，「全部」视图命中会落在不同域，必须取并集，
        // 否则按域取交集必然为空（这也是老 memberName 只在会费类别生效的根因）
        List<Integer> paySubjectPayIds = resolvePaySubjectNamePayIds(searchBo);
        if (paySubjectPayIds != null) {
            if (paySubjectPayIds.isEmpty()) {
                // 名称无任何命中：整页为空
                return Collections.emptyList();
            }
            result = result == null ? paySubjectPayIds : intersectPayIds(result, paySubjectPayIds);
        }
        return result;
    }

    /**
     * 被支付对象名称 → 支付单 id（跨业务域取并集）。
     * 返回 null 表示未填名称（不产生限制）；空集合表示无命中；超过上限直接抛业务异常让用户细化条件。
     */
    private List<Integer> resolvePaySubjectNamePayIds(OrderSearchBo searchBo) {
        String paySubjectName = searchBo.getPaySubjectName();
        if (StringUtils.isBlank(paySubjectName)) {
            return null;
        }
        List<Integer> payIds = new ArrayList<>();
        for (PaySubjectResolver resolver : paySubjectResolvers) {
            // orderType 非空时只问支持的域；为空（全部视图）时聚合所有域，结果取并集
            if (searchBo.getOrderType() != null && !resolver.getSupportedOrderTypes().contains(searchBo.getOrderType())) {
                continue;
            }
            List<Integer> resolverPayIds = resolver.getPayIdsByPaySubjectName(searchBo.getShId(), paySubjectName, searchBo.getSubjectId());
            if (resolverPayIds != null && !resolverPayIds.isEmpty()) {
                payIds.addAll(resolverPayIds);
            }
        }
        List<Integer> distinctPayIds = payIds.stream().distinct().collect(Collectors.toList());
        // 一次筛选会放大成 计数/列表/统计 3 条带 IN 的 SQL，超长 IN 会撑破 range_optimizer_max_mem_size 退化扫表，
        // 且几千单的模糊命中没有核对价值，直接要求用户细化条件
        if (distinctPayIds.size() > PAY_SUBJECT_MAX_PAY_IDS) {
            throw new ValidateException("匹配的订单过多，请输入更精确的被支付对象名称，或先选择具体事项");
        }
        return distinctPayIds;
    }

    /**
     * 支付单 id 集合取交集，保留 a 的顺序。
     */
    private List<Integer> intersectPayIds(List<Integer> a, List<Integer> b) {
        Set<Integer> set = new HashSet<>(b);
        return a.stream().filter(set::contains).distinct().collect(Collectors.toList());
    }

    /**
     * 填充被支付对象：会费取缴费会员，入会取申请主体，报名类取参会人，补考取支付人本人；其余无明确对象则留空。
     * 展示回填统一走 PaySubjectResolver SPI（member/signup 域实现），装配层不再直连各业务域服务。
     */
    private void setPaySubject(List<TkPayNotify> payNotifies) {
        if (CollUtil.isEmpty(payNotifies)) {
            return;
        }
        // SPI 批量回填（会费 1/入会 7 → member 域；报名 3/5/6/9/继续教育 13 → signup 域）
        enrichPaySubject(payNotifies);
        // 补考(11)：被支付对象为支付人本人，username 已由 setUserData 回填，无需跨域查询
        fillResitPaySubject(payNotifies);
        // 活动现场收款(15)：没有报名人，被支付对象同样是付款人本人
        fillCollectPaySubject(payNotifies);
    }

    /**
     * 补考订单被支付对象即为支付人本人
     */
    private void fillResitPaySubject(List<TkPayNotify> payNotifies) {
        payNotifies.stream().filter(e -> Objects.equals(e.getOrderType(), OrderTypeEnum.EXAMINATION_RESIT.getOrderType())).filter(e -> StringUtils.isNotBlank(e.getUsername())).forEach(e -> e.setPaySubject(e.getUsername()));
    }

    /**
     * 现场收款订单没有报名人，被支付对象即为付款人本人
     */
    private void fillCollectPaySubject(List<TkPayNotify> payNotifies) {
        payNotifies.stream().filter(e -> Objects.equals(e.getOrderType(), OrderTypeEnum.ACTIVITY_COLLECT.getOrderType())).filter(e -> StringUtils.isNotBlank(e.getUsername())).forEach(e -> e.setPaySubject(e.getUsername()));
    }

    @Override
    public List<Long> getUserIdsByCondition(String keyword, Integer shId, Long adminId) {
        List<Long> userIds = null;
        if (StringUtils.isNotBlank(keyword)) {
            // 关键词用户搜索经 UserPoolSpi（actor 域实现），管理员范围经 MemberUserSpi（member 域实现）
            userIds = userPoolSpi.getIdsByUsernameOrCompanyName(shId, keyword);
            if (userIds != null && userIds.isEmpty()) {
                return userIds;
            }
        }
        if (adminId != null) {
            List<Long> ids = memberUserSpi.getUserIdsByAdminId(shId, adminId);
            if (CollUtil.isNotEmpty(userIds)) {
                userIds = new ArrayList<>(CollUtil.intersection(ids, userIds));
            } else {
                userIds = ids;
            }
        }
        return userIds;
    }

    @Override
    public void updateById(TkPayNotify payNotify) {
        payNotify.setUpdateTime(new Date());
        payNotifyMapper.updateByPrimaryKeySelective(payNotify);
    }

    @Override
    public List<TkPayNotify> getByShIdAndOrderType(Integer shId, Long orderSn, Integer orderType, List<Long> userIds, Long bizId) {
        ZPExample example = new ZPExample(TkPayNotify.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andGreaterThan("totalFee", 0).andEqualTo("orderType", orderType).andEqualTo("deleted", 0).andNotEqualTo("payStatus", -2);
        if (orderSn != null) {
            criteria.andEqualTo("orderSn", orderSn.toString());
        }
        if (bizId != null) {
            criteria.andEqualTo("bizId", bizId);
        }
        if (userIds != null) {
            criteria.andIn("userId", userIds);
        }
        example.setOrderByClause("id desc");
        return payNotifyMapper.selectByExample(example);
    }

    @Override
    public BigDecimal getTotalFee(Integer shId, int orderType, Long orderSn) {
        return payNotifyMapper.getTotalFee(shId, orderType, orderSn);
    }

    @Override
    public TkPayNotify getById(Integer notifyId) {
        return payNotifyMapper.selectByPrimaryKey(notifyId);
    }

    @Override
    public TkPayNotify getByIdAndShId(Integer notifyId, Integer shId) {
        if (notifyId == null || shId == null) {
            return null;
        }
        return payNotifyMapper.selectByPrimaryKeyWithTenant(notifyId, shId);
    }

    @Override
    public void validatePayNotify(Integer notifyId, Integer shId) {
        if (getByIdAndShId(notifyId, shId) == null) {
            throw new BizException(456, "未找到支付订单！");
        }
    }

    /**
     * 事务内加行锁读取支付单：取消报名与确认到账都要先锁单再判状态，
     * 否则同一秒内两个事务会各自读到「未到账」旧值，出现已删单又被置为到账的交叉状态。
     * <p>
     * 方法名以 get 开头会被读写分离路由判成读库，而 FOR UPDATE 必须落在写库，故显式声明写库；
     * 在已有写事务内调用时切面会直接放行，不会二次切库。
     */
    @Override
    @DataSource(DataSourceType.WRITE)
    public TkPayNotify getByIdForUpdate(Integer notifyId) {
        return payNotifyMapper.selectByIdForUpdate(notifyId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String genOutTradeNo() {
        //outTradeNo长度不能超过32位
        String timeFormat = DateUtil.format(new Date(), "yyyyMMddHHmm");
        String tradeNo = timeFormat + RandomUtil.randomNumbers(8);
        TkPayNotify notify = checkTradeNo(tradeNo);
        int count = 0;
        while (notify != null) {
            tradeNo = timeFormat + RandomUtil.randomNumbers(8);
            notify = checkTradeNo(tradeNo);
            if (count++ > 5) {
                throw new ValidateException("生成订单号失败！");
            }
            logger.error("==============生成内部交易号次数：{}，交易号：{}", count, tradeNo);
        }
        return tradeNo;
    }

    @Override
    public List<PayNotifyItem> getNotifyList(Long userId, Integer orderType, Integer shId, Integer size, Integer page, Long memberId, Integer notifyId, Boolean needInvoice) {
        PageHelper.startPage(page, size, false);
        List<TkPayNotify> payNotifies = payNotifyMapper.getNotifyListByUser(shId, userId, memberId, notifyId, needInvoice);
        return getPayNotifyItems(shId, payNotifies, true);
    }

    private List<PayNotifyItem> getPayNotifyItems(Integer shId, List<TkPayNotify> payNotifies, boolean needInvoiceSetting) {
        setTitle(payNotifies);
        List<Long> invoiceIds = payNotifies.stream().map(TkPayNotify::getInvoiceId).distinct().collect(Collectors.toList());
        Map<Long, ZpInvoiceRecord> invoiceRecordMap = invoiceService.getByIds(invoiceIds);
        int memberFeeOrderType = OrderTypeEnum.MEMBER_FEE.getOrderType();
        List<Long> memberFeeMemberIds = payNotifies.stream().filter(n -> Objects.equals(n.getOrderType(), memberFeeOrderType)).map(TkPayNotify::getMemberId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        final Map<Long, Integer> memberTypeByMemberId;
        if (memberFeeMemberIds.isEmpty()) {
            memberTypeByMemberId = Collections.emptyMap();
        } else {
            // 会员类型经 MemberReadSpi 批量获取
            memberTypeByMemberId = memberReadSpi.getByIds(memberFeeMemberIds).stream().collect(Collectors.toMap(MemberBo::getId, MemberBo::getMemberType, (a, b) -> a));
        }
        List<PayNotifyItem> notifyItemList = payNotifies.stream().map(n -> {
            ZpInvoiceRecord invoiceRecord = invoiceRecordMap.getOrDefault(n.getInvoiceId(), new ZpInvoiceRecord());
            PayNotifyItem item = new PayNotifyItem();
            item.setNotifyId(n.getId());
            item.setOrderType(n.getOrderType());
            item.setPayStatus(n.getPayStatus());
            item.setRefundStatus(n.getRefundStatus());
            item.setCreateTime(n.getCreateTime());
            item.setPayTicket(n.getPayTicket());
            item.setFees(n.getTotalFee());
            item.setTips(n.getTips());
            item.setDownloadUrl(invoiceRecord.getDownloadUrl());
            item.setExpressNo(invoiceRecord.getExpressNo());
            item.setInvoiceStatus(invoiceRecord.getStatus());
            item.setOrderExpressNo(n.getExpressNo());
            item.setPaySettingSubjectId(getPaySettingSubjectId(n));
            item.setPaySubject(n.getPaySubject());
            item.setPayType(PayTypeEnum.getInstance(n.getPayType()).getDesc());
            item.setIPayType(n.getPayType());
            item.setTitle(n.getTitle());
            if (Objects.equals(n.getOrderType(), memberFeeOrderType) && n.getMemberId() != null) {
                item.setMemberType(memberTypeByMemberId.get(n.getMemberId()));
            }
            return item;
        }).sorted(Comparator.comparing(PayNotifyItem::getCreateTime).reversed()).collect(Collectors.toList());
        if (needInvoiceSetting) {
            setInvoiceSetting(shId, notifyItemList);
        }
        return notifyItemList;
    }

    private Long getPaySettingSubjectId(TkPayNotify payNotify) {
        if (payNotify.getOrderType() == 1 || payNotify.getOrderType() == 7) {
            return 0L;
        }
        return Long.parseLong(payNotify.getOrderSn());
    }

    private void setInvoiceSetting(Integer shId, List<PayNotifyItem> notifyItemList) {
        Map<Integer, List<PayNotifyItem>> orderTypeMap = notifyItemList.stream().filter(e -> e.getInvoiceStatus() == null || e.getInvoiceStatus() != 1).filter(e -> e.getPayStatus() == 1).collect(Collectors.groupingBy(PayNotifyItem::getOrderType));
        for (Map.Entry<Integer, List<PayNotifyItem>> entry : orderTypeMap.entrySet()) {
            Integer orderType = entry.getKey();
            List<Long> subjectIds = entry.getValue().stream().map(PayNotifyItem::getPaySettingSubjectId).distinct().collect(Collectors.toList());
            Map<Long, ZpPayInvoiceSetting> settingMap = payInvoiceSettingService.getPayInvoiceSettingBySubjectIds(shId, subjectIds, getInvoiceSettingOrderType(orderType));
            for (PayNotifyItem item : entry.getValue()) {
                ZpPayInvoiceSetting invoiceSetting = settingMap.get(item.getPaySettingSubjectId());
                // canInvoice: 0不可开票 1仅对公转账开票 2全部可开票 3仅限单位开票（不限支付方式）
                Integer canInvoice = invoiceSetting == null ? null : invoiceSetting.getCanInvoice();
                if (canInvoice == null || canInvoice == 0) {
                    item.setCanInvoice(false);
                } else if (canInvoice == 2 || canInvoice == 3) {
                    item.setCanInvoice(true);
                } else if (canInvoice == 1) {
                    item.setCanInvoice(item.getIPayType() == 3);
                } else {
                    item.setCanInvoice(false);
                }
            }
        }
    }

    private Integer getInvoiceSettingOrderType(Integer orderType) {
        if (Objects.equals(orderType, OrderTypeEnum.MEMBER_APPLY.getOrderType())) {
            return OrderTypeEnum.MEMBER_FEE.getOrderType();
        }
        // 现场收款码没有独立的开票设置，沿用该活动「报名」的开票配置；
        // 不映射的话这里会按 type=15 查不到配置，我的订单/服务订单不出现「申请发票」入口
        if (Objects.equals(orderType, OrderTypeEnum.ACTIVITY_COLLECT.getOrderType())) {
            return OrderTypeEnum.ACTIVITY_FEE.getOrderType();
        }
        return orderType;
    }

    @Override
    public Map<String, Object> getOfflinePayRecords(Integer shId, Integer payStatus, Integer orderType, String keyword, Integer page, Integer size, Date startTime, Date endTime, String memberName, Integer branchId, Long subjectId, Integer payOrder, Integer payType) {
        List<Long> userIds = null;
        if (StringUtils.isNotBlank(keyword)) {
            userIds = userPoolSpi.getIdsByUsernameOrCompanyName(shId, keyword);
            if (userIds != null && userIds.isEmpty()) {
                return null;
            }
        }
        if (startTime != null) {
            startTime = DateUtil.beginOfDay(startTime);
            endTime = DateUtil.endOfDay(endTime);
        }
        PageHelper.startPage(page, size);
        List<TkPayNotify> payNotifies = getOfflinePays(shId, payStatus, orderType, startTime, endTime, userIds, memberName, branchId, subjectId, payOrder, payType);
        if (payNotifies.isEmpty()) {
            return null;
        }
        setUserData(shId, payNotifies);
        setTitle(payNotifies);
        setTicketInfo(shId, payNotifies);
        setGroupDiscountOrder(payNotifies);
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", PageInfo.of(payNotifies).getTotal());
        map.put("list", payNotifies);
        return map;
    }

    private List<TkPayNotify> getOfflinePays(Integer shId, Integer payStatus, Integer orderType, Date startTime, Date endTime, List<Long> userIds, String memberName, Integer branchId, Long subjectId, Integer payOrder, Integer payType) {
        //前端不传参payOrder，查询全部对公转账记录
        //前端传参payOrder, 支付凭证筛选
        //payOrder = 0 筛选无支付凭证的
        //payOrder = 1 筛选有支付凭证的
        // memberName 搜索：先经 SPI 反查匹配的支付单 id，再作为核心查询的额外过滤，保持 SQL 分页语义
        List<Integer> payIds = null;
        if (StringUtils.isNotBlank(memberName)) {
            payIds = getPayIdsByMemberName(shId, memberName, orderType);
            if (payIds.isEmpty()) {
                return new ArrayList<>();
            }
        }
        List<TkPayNotify> pays = payNotifyMapper.getOfflinePaysWithoutPaySubject(shId, payStatus, startTime, endTime, orderType, userIds, branchId, subjectId, payOrder, payType, payIds);
        // 回填展示主体（报名人/会员/单位名）与报名请求 id
        enrichPaySubject(pays);
        return pays;
    }

    /**
     * 按名称反查匹配的支付单 id；orderType 为空时聚合所有支持 paySubject 的实现。
     */
    private List<Integer> getPayIdsByMemberName(Integer shId, String memberName, Integer orderType) {
        return paySubjectResolvers.stream().filter(r -> orderType == null || r.getSupportedOrderTypes().contains(orderType)).flatMap(r -> r.getPayIdsByMemberName(shId, memberName).stream()).distinct().collect(Collectors.toList());
    }

    /**
     * 按 orderType 找到对应的 PaySubjectResolver，批量回填 paySubject / requestId。
     */
    private void enrichPaySubject(List<TkPayNotify> pays) {
        if (pays.isEmpty()) {
            return;
        }
        Map<Integer, List<TkPayNotify>> byOrderType = pays.stream().collect(Collectors.groupingBy(TkPayNotify::getOrderType));
        byOrderType.forEach((orderType, list) -> {
            PaySubjectResolver resolver = paySubjectResolvers.stream().filter(r -> r.getSupportedOrderTypes().contains(orderType)).findFirst().orElse(null);
            if (resolver == null) {
                return;
            }
            List<Integer> ids = list.stream().map(TkPayNotify::getId).collect(Collectors.toList());
            Map<Integer, PaySubjectInfo> infoMap = resolver.getPaySubjectInfoByIds(ids, list.get(0).getShId());
            list.forEach(t -> {
                PaySubjectInfo info = infoMap.get(t.getId());
                if (info != null) {
                    t.setPaySubject(info.getPaySubject());
                    t.setRequestId(info.getRequestId());
                }
            });
        });
    }

    @Override
    public Map<Integer, TkPayNotify> getByIds(List<Integer> notifyIds) {
        // 只读查询转发到 PayNotifyQueryService（#4049 环3）：对外签名、方法名（决定读库路由）均不变
        return payNotifyQueryService.getByIds(notifyIds).stream().collect(Collectors.toMap(TkPayNotify::getId, e -> e));
    }

    @Override
    public void batchUpdate(List<TkPayNotify> notifies) {
        if (notifies.isEmpty()) {
            return;
        }
        payNotifyMapper.batchUpdateSelective(notifies);
    }

    @Override
    public TkPayNotify getNeedAuditMemberFeeOrder(Integer shId, Long memberId, String wxOpenId) {
        ZPExample example = new ZPExample(TkPayNotify.class);
        Example.Criteria c = example.or().andEqualTo("shId", shId).andEqualTo("orderType", OrderTypeEnum.MEMBER_FEE.getOrderType()).andEqualTo("payStatus", 0).andEqualTo("deleted", 0);
        if (memberId > 0) {
            //已经是会员
            c.andEqualTo("memberId", memberId);
        } else {
            //还没有成为会员
            c.andEqualTo("wxOpenId", wxOpenId);
        }
        return payNotifyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void checkExistNeedAuditOfflinePay(Integer shId, Long userId, Integer orderType, Long orderSn) {
        ZPExample example = new ZPExample(TkPayNotify.class);
        example.or().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("orderType", orderType).andEqualTo("deleted", 0).andEqualTo("orderSn", orderSn.toString()).andIn("payStatus", Arrays.asList(-3, 0)).andEqualTo("payType", PayTypeEnum.OFFLINE_PAY.getPayType());
        TkPayNotify payNotify = payNotifyMapper.selectByExampleLimitOne(example);
        if (payNotify != null) {
            throw new ValidateException("您已有一笔线下转账的订单尚未确认到账，请勿重复提交！");
        }
    }

    /**
     * 复用列配置查询：协会在 xhy_list_column_config 保存过就用保存结果，否则回退静态列。
     * 和列表同名字段跟着勾选走。旧导出里有、列表上没有的字段始终带上。
     * 对公转账的「被支付对象」常显（无数据源的类别导出为空单元格）；「单位名称」选 1~7 类时隐藏，与列表一致。
     */
    private List<String> pageExportFields(Class<?> exportClass, Integer shId, Integer listType, boolean offlinePay, Integer orderType) {
        List<XhyListColumnConfig> columns = listColumnConfigService.getListColumns(shId, 0, listType, 0L);
        boolean hideCompanyName = orderType != null && orderType < 8;
        Set<String> configuredProps = new HashSet<>();
        List<String> shownProps = new ArrayList<>();
        for (XhyListColumnConfig column : columns) {
            if (StringUtils.isBlank(column.getProp())) {
                continue;
            }
            configuredProps.add(column.getProp());
            if (!Boolean.TRUE.equals(column.getShow())) {
                continue;
            }
            String prop = column.getProp();
            // 被支付对象列常显：不再按类别剔除，无数据源的类别导出为空单元格
            if (offlinePay && "companyName".equals(prop) && hideCompanyName) {
                continue;
            }
            shownProps.add(prop);
        }
        List<String> excelFields = excelFieldNames(exportClass);
        List<String> exportFields = new ArrayList<>();
        for (String prop : shownProps) {
            if (excelFields.contains(prop)) {
                exportFields.add(prop);
            }
        }
        for (String field : excelFields) {
            if (!configuredProps.contains(field)) {
                exportFields.add(field);
            }
        }
        if (exportFields.isEmpty()) {
            throw new ValidateException("请至少勾选一列");
        }
        return exportFields;
    }

    private List<String> excelFieldNames(Class<?> clazz) {
        List<String> fieldNames = new ArrayList<>();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.getAnnotation(ExcelIgnore.class) != null || field.getAnnotation(ExcelProperty.class) == null) {
                continue;
            }
            fieldNames.add(field.getName());
        }
        return fieldNames;
    }

    @Override
    public String exportOfflinePays(Integer shId, Integer payStatus, Integer orderType, String keyword, Date startTime, Date endTime, String memberName, Integer branchId, Long subjectId, Integer payType) {
        return exportOfflinePays(shId, payStatus, orderType, keyword, startTime, endTime, memberName, branchId, subjectId, payType, null);
    }

    @Override
    public String exportOfflinePayPage(Integer shId, Integer payStatus, Integer orderType, String keyword, Date startTime, Date endTime, String memberName, Integer branchId, Long subjectId, Integer payType) {
        List<String> exportProps = pageExportFields(OfflinePayExportBo.class, shId, ListColumnTypeEnum.OFFLINE_PAY.getType(), true, orderType);
        return exportOfflinePays(shId, payStatus, orderType, keyword, startTime, endTime, memberName, branchId, subjectId, payType, exportProps);
    }

    private String exportOfflinePays(Integer shId, Integer payStatus, Integer orderType, String keyword, Date startTime, Date endTime, String memberName, Integer branchId, Long subjectId, Integer payType, List<String> exportProps) {
        List<Long> userIds = null;
        if (StringUtils.isNotBlank(keyword)) {
            userIds = userPoolSpi.getIdsByUsernameOrCompanyName(shId, keyword);
            if (userIds != null && userIds.isEmpty()) {
                throw new ValidateException("暂无数据！");
            }
        }
        List<TkPayNotify> payNotifies = getOfflinePays(shId, payStatus, orderType, startTime, endTime, userIds, memberName, branchId, subjectId, null, payType);
        if (payNotifies.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }
        setUserData(shId, payNotifies);
        setTitle(payNotifies);
        List<OfflinePayExportBo> boList = payNotifies.stream().map(e -> {
            OfflinePayExportBo exportBo = new OfflinePayExportBo();
            BeanUtils.copyProperties(e, exportBo);
            exportBo.setAuditStatus(e.getPayResult());
            exportBo.setOrderType(OrderTypeEnum.getInstance(e.getOrderType()).getDesc());
            return exportBo;
        }).collect(Collectors.toList());
        byte[] bytes = exportProps == null ? ExcelUtils.writeExcel(boList, "对公转账记录", null, OfflinePayExportBo.class) : ExcelUtils.writeExcel(boList, "对公转账记录", OfflinePayExportBo.class, exportProps);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public Map<String, Object> getOrderList(OrderSearchBo searchBo) {
        searchBo.checkSort();
        Integer shId = searchBo.getShId();
        List<Long> userIds = getUserIdsByCondition(searchBo.getKeyword(), shId, searchBo.getAdminId());
        if (userIds != null && userIds.isEmpty()) {
            return new HashMap<>(0);
        }
        searchBo.setUserIds(userIds);
        searchBo.resetTime();
        // 业务过滤（票种/分会/签到状态/参会人/主体名搜索）统一经 SPI 反查支付单 id
        List<Integer> mergedPayIds = resolveBusinessFilterPayIds(searchBo);
        if (mergedPayIds != null && mergedPayIds.isEmpty()) {
            // 过滤后为空：直接返回空页，避免空集合拼出 in () 语法错误，也省一次无谓查询
            Map<String, Object> emptyMap = new HashMap<>();
            emptyMap.put("payCount", 0);
            emptyMap.put("totalFee", BigDecimal.ZERO);
            emptyMap.put("refundFee", BigDecimal.ZERO);
            emptyMap.put("total", 0);
            emptyMap.put("list", new ArrayList<>());
            return emptyMap;
        }
        searchBo.setPayIds(mergedPayIds);
        // 分会名称映射经 ChamberBranchReadSpi 批量获取（member 域实现）
        Map<Integer, String> branchMap = chamberBranchReadSpi.getBranchNameMap(shId);
        PageHelper.startPage(searchBo.getPage(), searchBo.getSize());
        List<TkPayNotify> payNotifies = getPayOrders(searchBo);
        //如果payNotifies集合不为空
        if (CollUtil.isNotEmpty(payNotifies)) {
            //遍历payNotifies中的元素
            payNotifies.forEach(e -> {
                //分会id存在则把 branchMap中的分会name 赋给 payNotifies中的元素的 分会name值
                //分会id不存在则把默认值 - 总会 赋给 payNotifies中的元素的 分会name值
                e.setBranchName(branchMap.get(e.getBranchId()));
            });
        }
        Map<String, Object> map = new HashMap<>();
        //支付数量和支付金额
        Map<String, Object> statMap = payNotifyMapper.signUpPayStat(searchBo);
        if (statMap != null && !statMap.isEmpty()) {
            map.put("payCount", statMap.getOrDefault("payCount", 0));
            map.put("totalFee", statMap.getOrDefault("totalFee", 0));
            map.put("refundFee", statMap.getOrDefault("refundFee", 0));
        }
        // 设置电子发票
        setTicketInfo(shId, payNotifies);
        setGroupDiscountOrder(payNotifies);
        map.put("total", ((int) PageInfo.of(payNotifies).getTotal()));
        map.put("list", payNotifies);
        return map;
    }

    private void setGroupDiscountOrder(List<TkPayNotify> payNotifies) {
        if (CollUtil.isEmpty(payNotifies)) {
            return;
        }
        List<TkPayNotify> signUpPayNotifies = payNotifies.stream().filter(e -> isSignUpPayNotify(e.getOrderType())).collect(Collectors.toList());
        if (signUpPayNotifies.isEmpty()) {
            return;
        }
        fillRequestId(signUpPayNotifies);
        List<Long> requestIds = signUpPayNotifies.stream().map(TkPayNotify::getRequestId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        // 团购标记经各业务域 resolver 批量提供（仅 signup 域实现）
        Map<Long, Boolean> groupDiscountOrderMap = new HashMap<>();
        for (PaySubjectResolver resolver : paySubjectResolvers) {
            groupDiscountOrderMap.putAll(resolver.getGroupDiscountOrderMap(requestIds));
        }
        signUpPayNotifies.stream().filter(e -> e.getRequestId() != null).forEach(e -> e.setGroupDiscountOrder(groupDiscountOrderMap.getOrDefault(e.getRequestId(), false)));
    }

    private void fillRequestId(List<TkPayNotify> payNotifies) {
        List<Integer> pyIds = payNotifies.stream().filter(e -> e.getRequestId() == null).map(TkPayNotify::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (pyIds.isEmpty()) {
            return;
        }
        // requestId 反查经各业务域 resolver 批量提供（仅 signup 域实现）
        Map<Integer, Long> requestIdMap = new HashMap<>();
        for (PaySubjectResolver resolver : paySubjectResolvers) {
            requestIdMap.putAll(resolver.getRequestIdsByPayIds(pyIds, payNotifies.get(0).getShId()));
        }
        payNotifies.stream().filter(e -> e.getRequestId() == null && e.getId() != null).forEach(e -> e.setRequestId(requestIdMap.get(e.getId())));
    }

    private boolean isSignUpPayNotify(Integer orderType) {
        return orderType != null && (OrderTypeEnum.signUpOrderTypes().contains(orderType) || Objects.equals(orderType, OrderTypeEnum.CONTINUE_EDUCATION.getOrderType()));
    }

    private void setTicketInfo(Integer shId, List<TkPayNotify> payNotifies) {
        if (shId == null || payNotifies == null || payNotifies.isEmpty()) {
            return;
        }
        List<Long> invoiceIds = payNotifies.stream().map(TkPayNotify::getInvoiceId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, ZpInvoiceRecord> invoiceMap = invoiceService.getByIds(invoiceIds);
        if (invoiceMap == null || invoiceMap.isEmpty()) {
            return;
        }
        for (TkPayNotify eachPayNotify : payNotifies) {
            ZpInvoiceRecord record = invoiceMap.getOrDefault(eachPayNotify.getInvoiceId(), null);
            if (record == null) {
                continue;
            }
            eachPayNotify.setInvoiceDownloadUrl(record.getDownloadUrl());
            eachPayNotify.setAutoInvoiceReason(record.getAutoInvoiceReason());
            // 红字发票号码（红冲成功后回填）：列表「已红冲」行可悬浮查看，便于与税局/票税通后台核对
            eachPayNotify.setRedInvoiceNum(record.getRedInvoiceNum());
            eachPayNotify.setNotified(record.getNotified());
            eachPayNotify.setInvoiceHeader(record.getInvoiceHeader());
            eachPayNotify.setInvoiceTaxNo(record.getTaxNumber());
        }
    }

    @Override
    public String exportOrderList(OrderSearchBo searchBo) {
        return exportOrderList(searchBo, null);
    }

    @Override
    public String exportOrderListPage(OrderSearchBo searchBo) {
        List<String> exportProps = serviceOrderExportFields(searchBo.getShId());
        return exportOrderList(searchBo, exportProps);
    }

    /**
     * 服务订单页面导出：所属分会、单位名称、姓名、联系方式，再接列表已勾选列，最后是开票字段。
     * 列表列的 prop 和前后固定列相同则只留固定位置。
     */
    private List<String> serviceOrderExportFields(Integer shId) {
        Set<String> fixedProps = new HashSet<>();
        fixedProps.addAll(SERVICE_ORDER_HEAD_FIELDS);
        fixedProps.addAll(SERVICE_ORDER_INVOICE_FIELDS);
        List<XhyListColumnConfig> columns = listColumnConfigService.getListColumns(shId, 0, ListColumnTypeEnum.SERVICE_ORDER.getType(), 0L);
        List<String> exportFields = new ArrayList<>(SERVICE_ORDER_HEAD_FIELDS);
        for (XhyListColumnConfig column : columns) {
            String prop = column.getProp();
            if (StringUtils.isBlank(prop) || !Boolean.TRUE.equals(column.getShow())) {
                continue;
            }
            // 列表开票状态 prop 是 invoiceStatus，固定开票列是 invoice，表头都是「开票状态」
            if (fixedProps.contains(prop) || "invoiceStatus".equals(prop)) {
                continue;
            }
            exportFields.add(prop);
        }
        exportFields.addAll(SERVICE_ORDER_INVOICE_FIELDS);
        return exportFields;
    }

    /**
     * @param exportProps null 走原来的全列导出；非 null 按传入字段和顺序导出
     */
    private String exportOrderList(OrderSearchBo searchBo, List<String> exportProps) {
        searchBo.checkSort();
        List<Long> userIds = getUserIdsByCondition(searchBo.getKeyword(), searchBo.getShId(), searchBo.getAdminId());
        if (userIds != null && userIds.isEmpty()) {
            throw new ValidateException("暂无信息，无法导出！");
        }
        searchBo.setUserIds(userIds);
        searchBo.resetTime();
        // 业务过滤（票种/分会/签到状态/参会人/主体名搜索）统一经 SPI 反查支付单 id
        List<Integer> mergedPayIds = resolveBusinessFilterPayIds(searchBo);
        if (mergedPayIds != null && mergedPayIds.isEmpty()) {
            // 过滤后为空，直接短路，避免空集合拼出 in () 语法错误
            throw new ValidateException("暂无信息，无法导出！");
        }
        searchBo.setPayIds(mergedPayIds);
        List<TkPayNotify> payNotifies = getPayOrders(searchBo);
        if (payNotifies.isEmpty()) {
            throw new ValidateException("暂无信息，无法导出！");
        }
        String sheetName = "缴费明细";
        if (searchBo.getSubjectId() != null) {
            sheetName = payNotifies.get(0).getTitle();
        }
        Map<Integer, String> branchMap = chamberBranchReadSpi.getBranchNameMap(searchBo.getShId());
        List<Long> invoiceIds = payNotifies.stream().map(TkPayNotify::getInvoiceId).collect(Collectors.toList());
        List<Integer> addressIds = payNotifies.stream().map(TkPayNotify::getAddressId).filter(e -> e > 0).distinct().collect(Collectors.toList());
        Map<Integer, XhyShipAddress> addressMap = shipAddressService.getByIds(addressIds);
        Map<Long, ZpInvoiceRecord> invoiceMap = invoiceService.getByIdsWithFormAnswer(searchBo.getShId(), invoiceIds);
        Class<?> clazz = ActivityFeeExportBo.class;
        List<ActivityFeeExportBo> data = 
        //发件信息
        //发票信息
        payNotifies.stream().map(e -> {
            ActivityFeeExportBo bo = new ActivityFeeExportBo();
            e.setBranchName(branchMap.get(e.getBranchId()));
            XhyShipAddress address = addressMap.get(e.getAddressId());
            if (address != null) {
                bo.setShipMobile(address.getMobile());
                bo.setShipUser(address.getUsername());
                bo.setAddress(address.getAddress());
            }
            try {
                setInvoiceInfo(bo, invoiceMap.get(e.getInvoiceId()));
            } catch (Exception exception) {
                logger.error(exception.getMessage(), exception);
            }
            return getActivityFeeExportBo(e, bo);
        }).collect(Collectors.toList());
        List<String> fields = exportProps;
        if (fields == null) {
            fields = excelFieldNames(clazz);
            fields.removeIf(SERVICE_ORDER_PAGE_ONLY_FIELDS::contains);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, sheetName, clazz, fields);
        return cosClientUtils.uploadFile(bytes, searchBo.getShId(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 设置开票相关信息（导出用）：开票展示字段填充逻辑内联于此，
     * 原 fillInvoiceExportInfo 已随 getOrderExportInfoByRequestIds 上提 signup 域。
     *
     * @param bo            导出实体
     * @param invoiceRecord 开票记录
     */
    private void setInvoiceInfo(ActivityFeeExportBo bo, ZpInvoiceRecord invoiceRecord) {
        if (invoiceRecord == null || invoiceRecord.getStatus() == null || invoiceRecord.getStatus() == -1) {
            bo.setInvoice(InvoiceStatusEnum.getDescByStatus(InvoiceStatusEnum.NO_NEED.getInvoiceStatus()));
            return;
        }
        bo.setInvoiceHeader(invoiceRecord.getInvoiceHeader());
        bo.setTaxNumber(invoiceRecord.getTaxNumber());
        bo.setEmail(invoiceRecord.getEmail());
        if (invoiceRecord.getInvoiceReceiverAnswer() != null) {
            String receiveInfo = invoiceRecord.getInvoiceReceiverAnswer().getAnswers().stream().filter(e -> StringUtils.isNotBlank(e.getAnswer())).map(e -> e.getFieldName() + ":" + e.getAnswer() + System.lineSeparator()).collect(Collectors.joining());
            bo.setInvoiceContactInfo(receiveInfo);
        }
        bo.setInvoice(InvoiceStatusEnum.getDescByStatus(invoiceRecord.getStatus()));
        Integer invoicingTo = invoiceRecord.getInvoicingTo();
        String invoiceTo = Objects.equals(invoicingTo, 1) ? "个人" : "单位";
        if (Objects.equals(invoicingTo, 1)) {
            bo.setTaxNumber(invoiceRecord.getPayerIdCard());
        }
        if (Boolean.TRUE.equals(invoiceRecord.getSpecialTicket())) {
            bo.setInvoiceType(invoiceTo + "-专票");
        } else {
            bo.setInvoiceType(invoiceTo + "-普票");
        }
        bo.setRegisterPlace(invoiceRecord.getRegisterPlace());
        bo.setCompanyPhone(invoiceRecord.getCompanyPhone());
        bo.setBank(invoiceRecord.getBank());
        bo.setInvoiceNote(invoiceRecord.getInvoiceRemark());
        bo.setBankAccount(invoiceRecord.getBankAccount());
        bo.setInvoiceNum(invoiceRecord.getInvoiceNum());
    }

    @Override
    public void updateExpressNo(Integer notifyId, String expressNo) {
        TkPayNotify payNotify = payNotifyMapper.selectByPrimaryKey(notifyId);
        if (payNotify == null) {
            throw new ValidateException("未找到订单信息！");
        }
        payNotify.setExpressNo(expressNo);
        updateById(payNotify);
        //发送通知
        subscribeTemplateService.push(payNotify.getShId(), payNotify.getUserId(), null, SystemMessageTypeEnum.CERT_SHIP, null, null);
    }

    @Override
    public void activityFeeReminder(Integer notifyId, String itemName) {
        TkPayNotify record = getById(notifyId);
        if (record == null) {
            throw new ValidateException("未找到订单记录！");
        }
        subscribeTemplateService.push(record.getShId(), record.getUserId(), null, SystemMessageTypeEnum.FEE_NOT_RECEIVED, null, null);
    }

    @Override
    public void updateRefundStatus(List<Integer> needUpdatePayNotifyIds) {
        if (needUpdatePayNotifyIds == null || needUpdatePayNotifyIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(TkPayNotify.class);
        example.and().andIn("id", needUpdatePayNotifyIds).andEqualTo("deleted", 0);
        TkPayNotify record = new TkPayNotify();
        record.setRefundStatus(4);
        payNotifyMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void deleteByIds(List<Integer> ids) {
        if (ids.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(TkPayNotify.class);
        example.or().andIn("id", ids);
        TkPayNotify payNotify = new TkPayNotify();
        payNotify.setUpdateTime(new Date());
        payNotify.setDeleted(1);
        payNotifyMapper.updateByExampleSelective(payNotify, example);
    }

    @Override
    public void batchInsertWithReturnId(List<TkPayNotify> payNotifies) {
        if (!payNotifies.isEmpty()) {
            payNotifyMapper.batchInsertSelectiveWithReturnId(payNotifies);
        }
    }

    @Override
    public String getTitle(TkPayNotify payNotify) {
        // 标题装配连同 OrderTitleService 分发、流程节点查询一并下沉到只读服务，避免两边各留一份实现
        return payNotifyQueryService.getTitle(payNotify);
    }

    @Override
    public void updatePayTicket(Integer notifyId, Long invoiceId, String payTicket) {
        TkPayNotify payNotify = new TkPayNotify();
        payNotify.setUpdateTime(new Date());
        payNotify.setId(notifyId);
        payNotify.setInvoiceId(invoiceId);
        payNotify.setPayTicket(payTicket);
        payNotifyMapper.updateByPrimaryKeySelective(payNotify);
    }

    @Override
    public void adminPayLive(Integer notifyId) {
        TkPayNotify payNotify = payNotifyMapper.selectByPrimaryKey(notifyId);
        AssertUtils.error(!payNotify.getPayType().equals(PayTypeEnum.LIVE_PAY.getPayType()) || payNotify.getPayStatus() != -2, "当前支付状态不对！");
        payNotify.setUpdateTime(new Date());
        payNotify.setId(notifyId);
        payNotify.setPayStatus(1);
        payNotify.setPayTime(new Date());
        payNotifyMapper.updateByPrimaryKeySelective(payNotify);
    }

    @Override
    public int getAuditCount(Integer shId) {
        ZPExample example = new ZPExample(TkPayNotify.class);
        example.or().andEqualTo("shId", shId).andEqualTo("payType", PayTypeEnum.OFFLINE_PAY.getPayType()).andGreaterThan("totalFee", 0).andEqualTo("payStatus", 0).andEqualTo("deleted", 0);
        return payNotifyMapper.selectCountByExample(example);
    }

    @Override
    public Map<String, Object> getPayOrderList(Integer shId, Long userId, Long memberId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<TkPayNotify> payNotifies = payNotifyMapper.getMemberPayOrderList(shId, userId, memberId);
        // 回填展示主体（会员用户名/单位名）
        enrichPaySubject(payNotifies);
        List<PayNotifyItem> payNotifyItems = getPayNotifyItems(shId, payNotifies, false);
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(payNotifies).getTotal()));
        map.put("list", payNotifyItems);
        return map;
    }

    @Override
    public ZpInvoiceRecord getInvoiceDetailByNotifyId(TkPayNotify notify, Long invoiceId) {
        ZpInvoiceRecord record = invoiceService.getByIdWithForm(invoiceId, notify.getShId());
        if (record != null) {
            record.setPayTicket(notify.getPayTicket());
        } else {
            record = invoiceService.getInvoiceDetailByOrder(notify);
        }
        return record;
    }

    @Override
    public void saveInvoiceRecord(ZpInvoiceRecord record, Integer notifyId) {
        // 事务最小化：读配置/算发票抬头等只读与计算移出事务（不涉及写，无需事务）；
        // 事务只装原子写（发票+表单答案+票据号），持锁时间最短。
        if (notifyId != null) {
            TkPayNotify notify = getById(notifyId);
            if (notify != null) {
                Long subjectId = getPaySettingSubjectId(notify);
                // 开票配置类型统一走 getInvoiceSettingOrderType：现场收款(15) 复用活动报名(3) 的配置，
                // 与列表 canInvoice、开票页展示同一口径，发票抬头附表时才能带出配置的开票项目名称
                ZpPayInvoiceSetting setting = payInvoiceSettingService.getPayInvoiceSetting(notify.getShId(), subjectId, getInvoiceSettingOrderType(notify.getOrderType()));
                InvoiceNameUtils.applyInvoiceNameToRecord(record, setting);
            }
        }
        // 原子写：用 TransactionTemplate 显式开事务（程序化不依赖代理，避免自调用绕过 @Transactional）
        transactionTemplate.executeWithoutResult(status -> {
            if (record.getId() == null && notifyId != null) {
                TkPayNotify locked = getByIdForUpdate(notifyId);
                AssertUtils.error(locked == null, "未找到支付单！");
                AssertUtils.error(locked.getInvoiceId() != null && locked.getInvoiceId() > 0, "当前支付单已存在发票记录！");
            }
            invoiceService.saveRecord(record, false);
            if (notifyId != null) {
                updatePayTicket(notifyId, record.getId(), record.getPayTicket());
            }
        });
    }

    /**
     * 保存开票并通知接收人。编排方法，本体不带 @Transactional：
     * 原子写用 TransactionTemplate 显式开短事务（提交后锁即释放），
     * invoiceNotify 里的订阅消息推送（future.get() 有界等待，超时按未通知成功降级）在事务外执行，不持任何 DB 锁。
     */
    @Override
    public void saveInvoiceRecordAndNotify(InvoiceSaveDto dto) {
        saveInvoiceRecord(dto.getRecord(), dto.getNotifyId());
        // 用已注入的 TransactionTemplate 显式开事务，避免自调用绕过代理；提交后锁释放
        if (dto.getNoticeReceiver() != null && dto.getNoticeReceiver()) {
            try {
                invoiceNotify(dto.getRecord().getId(), dto.getNotifyId());
            } catch (Exception e) {
                log.error("开票通知失败 invoiceId={} notifyId={}", dto.getRecord().getId(), dto.getNotifyId(), e);
            }
        }
    }

    @Override
    public void invoiceNotify(Long invoiceId, Integer notifyId) throws ExecutionException, InterruptedException {
        ZpInvoiceRecord record = invoiceService.getById(invoiceId);
        if (record == null || record.getId() == null) {
            throw new ValidateException("未找到开票记录！");
        }
        TkPayNotify notify = getById(notifyId);
        CompletableFuture<NoticeResult> future = subscribeTemplateService.push(record.getShId(), notify.getUserId(), null, SystemMessageTypeEnum.MY_PAYMENT, null, null);
        // 有界等待通知结果（超时返回 null）：通知是副作用，超时按"未通知成功"落库，
        // 不能让请求线程被通知链里的外部调用无限占住（2026-09-28 线上"池满/无响应"的直接成因之一）
        NoticeResult result = NoticeFutureAwaiter.await(future, "开票通知 invoiceId=" + invoiceId + ", notifyId=" + notifyId);
        record.setNotified(result != null && result.getSuccess());
        invoiceService.updateById(record, false);
    }

    @Override
    public TkPayNotify getByIdWithInvoiceInfo(Integer pyId) {
        TkPayNotify notify = getById(pyId);
        if (notify.getInvoiceId() != null && notify.getInvoiceId() > 0) {
            ZpInvoiceRecord invoiceRecord = invoiceService.getByIdWithForm(notify.getInvoiceId(), notify.getShId());
            notify.setInvoiceStatus(invoiceRecord.getStatus());
        }
        return notify;
    }

    @Override
    public Object getOrderDetail(Integer shId, Integer notifyId) {
        TkPayNotify notify = getByIdAndShId(notifyId, shId);
        AssertUtils.error(notify == null || !Objects.equals(notify.getShId(), shId), "未找到订单信息！");
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
        List<?> detailList = payHandler.getOrderDetail(notify);
        Integer orderType = notify.getOrderType();
        if (Objects.equals(orderType, OrderTypeEnum.MEMBER_FEE.getOrderType()) || Objects.equals(orderType, OrderTypeEnum.MEMBER_CHANGE_FEE.getOrderType())) {
            PayNotifyOrderDetailVo vo = new PayNotifyOrderDetailVo();
            vo.setList(detailList);
            vo.setOutTradeNo(notify.getOutTradeNo());
            vo.setNote(notify.getNote());
            vo.setInvoiceStatus(resolveOrderInvoiceStatus(notify));
            return vo;
        }
        return detailList;
    }

    private Integer resolveOrderInvoiceStatus(TkPayNotify notify) {
        if (notify.getInvoiceId() != null && notify.getInvoiceId() > 0) {
            ZpInvoiceRecord invoiceRecord = invoiceService.getByIdWithForm(notify.getInvoiceId(), notify.getShId());
            if (invoiceRecord != null && invoiceRecord.getStatus() != null) {
                return invoiceRecord.getStatus();
            }
        }
        return -1;
    }

    @Override
    public BigDecimal statFeeData(Integer shId, String startDate, String endDate, Integer payType) {
        return payNotifyMapper.statFeeData(shId, startDate, endDate, payType);
    }

    @Override
    public List<Map<String, Object>> statFeeDataList(Integer shId, Date startDate, Date endDate) {
        return payNotifyMapper.statFeeDataList(shId, startDate, endDate);
    }

    /**
     * 驳回修改
     * @param notifyId 支付记录id
     * @param tips 驳回理由
     * @param note 备注
     */
    @Override
    public void reject(Integer notifyId, String tips, String note) {
        TkPayNotify notify = getById(notifyId);
        if (notify == null) {
            throw new ValidateException("支付信息有误！");
        }
        // 已删除的订单已不在待审核范围，直接拦住，避免驳回后又被报名侧逻辑引用
        AssertUtils.error(Objects.equals(notify.getDeleted(), 1), "订单已删除，不能驳回！");
        // 已到账的订单不允许改支付状态：条件更新保证并发下也不会被驳回成「对公转账驳回」
        int rows = payNotifyMapper.rejectIfNotPaid(notifyId, tips, note);
        AssertUtils.error(rows == 0, "订单已到账，不能驳回！");
        //给用户发通知
        if (notify.getUserId() != null) {
            subscribeTemplateService.push(notify.getShId(), notify.getUserId(), notifyId.longValue(), SystemMessageTypeEnum.PAY_NOTIFY_REJECT, null, null);
        }
    }

    @Override
    public void noPayOrderInform(List<Integer> notifyIds) {
        Map<Integer, TkPayNotify> map = getByIds(notifyIds);
        SystemMessageTypeEnum messageType = SystemMessageTypeEnum.NO_PAY_ORDER;
        // 逐单 push 每单投一个异步任务（批量催缴可能上千单）；改为按 shId 分组后分批交给 batchPush。
        // 分组是必要的：batchPush 一次只接收一个 shId，而批量催缴可能跨协会。
        Map<Integer, List<TkPayNotify>> notifiesByShId = map.values().stream().filter(notify -> notify.getUserId() != null).collect(Collectors.groupingBy(TkPayNotify::getShId));
        notifiesByShId.forEach((shId, notifies) -> {
            for (List<TkPayNotify> batch : CollUtil.split(notifies, Constants.NOTICE_BATCH_SIZE)) {
                List<XhyUserMessage> messageList = batch.stream().map(notify -> {
                    XhyUserMessage message = new XhyUserMessage();
                    message.setShId(shId);
                    message.setUserId(notify.getUserId());
                    message.setType(messageType.getType());
                    message.setTitle(messageType.getTitle());
                    message.setLinkId(notify.getId().longValue());
                    return message;
                }).collect(Collectors.toList());
                subscribeTemplateService.batchPush(shId, messageType.getType(), messageList, ReceiptSendTypeEnum.ALL.getId(), null);
            }
        });
    }

    @Override
    public XhyPayLog getPayLogById(Long id) {
        return payLogMapper.selectByPrimaryKey(id);
    }

    @Override
    public XhyPayLog getPayLogByPayId(Integer shId, Integer payNotifyId) {
        ZPExample example = new ZPExample(XhyPayLog.class);
        example.and().andEqualTo("payNotifyId", payNotifyId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause(" create_time desc");
        return payLogMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updateInvoiceStatus(TkPayNotify notify) {
        if (notify.getInvoiceId() == null || notify.getInvoiceId() <= 0) {
            return;
        }
        ZpInvoiceRecord invoiceRecord = new ZpInvoiceRecord();
        invoiceRecord.setId(notify.getInvoiceId());
        invoiceRecord.setStatus(-1);
        invoiceService.updateById(invoiceRecord, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadPayTicket(Integer notifyId, String payTicket) {
        TkPayNotify notify = getById(notifyId);
        TkPayNotify payNotify = new TkPayNotify();
        payNotify.setId(notifyId);
        payNotify.setPayTicket(payTicket);
        if (notify.getPayStatus() == -4) {
            //如果当前状态是驳回重填，则将状态重新变为待审核
            payNotify.setPayStatus(0);
        }
        updateById(payNotify);
        // 对公转账审核通知经 SPI 触发（member 域实现 OfflinePayAuditNotifySpi）
        offlinePayAuditNotifySpi.notifyOfflinePayAudit(notify.getShId(), notify.getMemberId());
    }

    @Override
    public String invoiceConfirm(Integer shId, String billNumber, String appid, Integer invoiceTo, Long optUserId) {
        TkPayNotify payNotify = getByTradeNo(billNumber);
        if (payNotify == null) {
            throw new ValidateException("未找到订单信息！");
        }
        ZpInvoiceRecord record = invoiceService.getById(payNotify.getInvoiceId());
        if (record == null) {
            throw new ValidateException("未找到发票信息！");
        }
        // 红冲处理中(-4)：红冲结果还没定，此时开具若成功、而红冲随后又失败回到「已开票」，
        // 同一订单会并存两张有效蓝票（重复开票＝真多缴税）。先让秘书处确认红冲结果再开票。
        if (Objects.equals(InvoiceStatusEnum.RED_PUNCH_ING.getInvoiceStatus(), record.getStatus())) {
            throw new ValidateException("该发票正在红冲处理中，请先确认红冲结果后再开票");
        }
        // 落库前记下原状态：判断本次是不是"首次同步到已红冲"，重复点确认不再重复写红冲流水
        Integer originStatus = record.getStatus();
        EleInvoiceHandler invoiceHandler = invoiceHandlerContext.getHandler(shId);
        InvoiceConfirmResult confirmResult = invoiceHandler.invoiceConfirm(shId, billNumber);
        if (confirmResult == null) {
            // 已提交开票但第三方尚未返回发票（数电出票要几秒~几十秒，属正常延迟）：
            // 不能置失败也不能报"未查询到发票信息"，保持「开票中」由轮询任务继续确认
            throw new ValidateException("开票已提交，第三方暂未返回发票，请稍后刷新查看结果！");
        }
        // 按第三方返回的真实票况落库（原来硬编码成"已开票"，把红票/失败也算成开票成功）
        record.setStatus(confirmResult.getInvoiceStatus());
        if (Objects.equals(InvoiceStatusEnum.FINISHED.getInvoiceStatus(), confirmResult.getInvoiceStatus())) {
            // 开票成功（含红冲后重开成功）：下载链接与发票号都换成新票的
            record.setDownloadUrl(confirmResult.getQrCodeImageUrl());
            record.setInvoiceNum(confirmResult.getInvoiceNum());
        } else if (Objects.equals(InvoiceStatusEnum.RED_PUNCH.getInvoiceStatus(), confirmResult.getInvoiceStatus())) {
            record.setRedInvoiceNum(confirmResult.getInvoiceNum());
            record.setDownloadUrl("");
            // 红冲已是终态：清掉"受理中"的确认单号中间态（与红冲链路、同步链路口径一致）
            record.setRedReqBillNo("");
        }
        // 第三方给出的原因（如"已被税局作废…"/"开票失败…"）写回，正常开票时为空串即清空历史提示
        record.setAutoInvoiceReason(StringUtils.defaultString(confirmResult.getReason()));
        record.setUpdateTime(new Date());
        invoiceService.updateById(record, false);
        // 只有真正开票成功才记"开票成功"流水，避免未出票/失败被记成成功
        if (Objects.equals(InvoiceStatusEnum.FINISHED.getInvoiceStatus(), confirmResult.getInvoiceStatus())) {
            invoiceService.saveInvoiceOperateLog(shId, record.getId(), Long.valueOf(payNotify.getId()), record.getInvoiceValue(), record.getInvoiceHeader(), InvoiceOperateLogTypeEnum.INVOICE, InvoiceOperateLogStatusEnum.SUCCESS, optUserId);
            return confirmResult.getQrCodeImageUrl();
        }
        // 已红冲是**同步成功**的终态、不是失败：状态已按票况落库，返回空串由前端给兜底提示
        // （"该发票已红冲，如需重新开票请重新提交开票信息"），不再当失败抛错——重开链路正是靠"重新提交开票信息"往下走的
        if (Objects.equals(InvoiceStatusEnum.RED_PUNCH.getInvoiceStatus(), confirmResult.getInvoiceStatus())) {
            // 人工在票税通后台红冲、我们只是同步过来时，红冲链路没写过流水 → 首次收敛时补一条，
            // 财务在「发票流水」页能核对红字发票号；重复点确认（原状态已是已红冲）不重复写
            if (!Objects.equals(InvoiceStatusEnum.RED_PUNCH.getInvoiceStatus(), originStatus)) {
                invoiceService.saveInvoiceOperateLog(shId, record.getId(), Long.valueOf(payNotify.getId()), record.getInvoiceValue(), record.getInvoiceHeader(), InvoiceOperateLogTypeEnum.RED_PUNCH, InvoiceOperateLogStatusEnum.SUCCESS, optUserId, StringUtils.isNotBlank(confirmResult.getInvoiceNum()) ? "红字发票号：" + confirmResult.getInvoiceNum() : null);
            }
            return "";
        }
        // 第三方票况既不是"已开票"也不是"已红冲"（开具失败/作废兜底）：状态已按票况落库，把原因抛给前端，
        // 避免秘书处点了"确认开票"却只看到空提示、不知道发生了什么
        invoiceService.saveInvoiceOperateLog(shId, record.getId(), Long.valueOf(payNotify.getId()), record.getInvoiceValue(), record.getInvoiceHeader(), InvoiceOperateLogTypeEnum.INVOICE, InvoiceOperateLogStatusEnum.FAIL, optUserId, StringUtils.defaultIfBlank(confirmResult.getReason(), InvoiceStatusEnum.getDescByStatus(confirmResult.getInvoiceStatus())));
        throw new ValidateException(StringUtils.isNotBlank(confirmResult.getReason()) ? confirmResult.getReason() : InvoiceStatusEnum.getDescByStatus(confirmResult.getInvoiceStatus()));
    }

    @Override
    public BatchSyncInvoiceStatusVo batchSyncInvoiceStatusFromThirdParty(Integer shId, List<Integer> notifyIds) {
        AssertUtils.error(CollUtil.isEmpty(notifyIds), "请选择需要同步的订单");
        int successCount = 0;
        List<String> failMessages = new ArrayList<>();
        for (Integer notifyId : notifyIds) {
            try {
                // 第三方开票同步含外部 API 调用（syncInvoiceData），必须移出 DB 事务，
                // 否则会在事务里长时间占用 xhy_ele_invoice_info 行锁，导致并发开票阻塞。
                TkPayNotify payNotify = getById(notifyId);
                if (payNotify == null) {
                    throw new ValidateException("未找到订单信息！");
                }
                if (!Objects.equals(payNotify.getShId(), shId)) {
                    throw new ValidateException("订单与商会不匹配！");
                }
                if (payNotify.getInvoiceId() == null || payNotify.getInvoiceId() <= 0) {
                    throw new ValidateException("该订单无开票信息！");
                }
                ZpInvoiceRecord record = invoiceService.getById(payNotify.getInvoiceId());
                if (record == null) {
                    throw new ValidateException("未找到发票信息！");
                }
                InvoiceConfirmResult confirmResult = invoiceHandlerContext.getHandler(shId).syncInvoiceData(shId, payNotify.getOutTradeNo());
                if (confirmResult == null) {
                    // 第三方暂未返回可判定的票况：**保持原状态**，只在失败明细里提示。
                    // 原来这里把记录置成「开票失败」——用户为了同步红冲状态点一下，会把一张已开出的票改成"开票失败"。
                    // 唯一例外：红冲已受理且超过等待窗口（30 分钟）仍未确认的，按兜底口径回到「已开票」+ 人工核实提示
                    if (isRedConfirmTimeout(record)) {
                        invoiceService.updateRedPunchTimeout(shId, record.getId(), notifyId, record.getRedReqBillNo());
                        successCount++;
                    } else {
                        failMessages.add("订单" + notifyId + "：第三方暂未返回发票信息");
                    }
                    continue;
                }
                // 外部调用结束后，用短事务只回写开票状态，避免长事务持锁
                Boolean ok = transactionTemplate.execute(status -> {
                    record.setUpdateTime(new Date());
                    record.setStatus(confirmResult.getInvoiceStatus());
                    if (Objects.equals(InvoiceStatusEnum.FINISHED.getInvoiceStatus(), confirmResult.getInvoiceStatus())) {
                        record.setDownloadUrl(confirmResult.getQrCodeImageUrl());
                        record.setInvoiceNum(confirmResult.getInvoiceNum());
                    } else if (Objects.equals(InvoiceStatusEnum.RED_PUNCH.getInvoiceStatus(), confirmResult.getInvoiceStatus())) {
                        // 红票号单独落列，不覆盖蓝票 invoice_num；红冲终态同时清掉"受理中"标记
                        record.setRedInvoiceNum(confirmResult.getInvoiceNum());
                        record.setDownloadUrl("");
                        record.setRedReqBillNo("");
                    }
                    // 第三方已给出可判定票况：原因字段以第三方口径为准（正常开票/红冲为空串即清空历史失败原因；
                    // 作废票、开票失败则把说明写进来，列表 tooltip 直接展示）
                    record.setAutoInvoiceReason(StringUtils.defaultString(confirmResult.getReason()));
                    invoiceService.updateById(record, false);
                    return true;
                });
                if (Boolean.TRUE.equals(ok)) {
                    successCount++;
                } else {
                    failMessages.add("订单" + notifyId + "：第三方暂未返回发票信息");
                }
            } catch (Exception e) {
                String msg = e.getMessage();
                failMessages.add("订单" + notifyId + "：" + (StringUtils.isNotBlank(msg) ? msg : "未知错误"));
            }
        }
        BatchSyncInvoiceStatusVo vo = new BatchSyncInvoiceStatusVo();
        vo.setSuccessCount(successCount);
        vo.setFailCount(failMessages.size());
        vo.setFailMessages(failMessages);
        return vo;
    }

    @Override
    public void redPunch(Integer shId, Integer notifyId, Long optUserId, String appId) {
        TkPayNotify payNotify = getById(notifyId);
        if (payNotify == null) {
            throw new ValidateException("未找到订单信息！");
        }
        ZpInvoiceRecord record = invoiceService.getById(payNotify.getInvoiceId());
        if (record == null) {
            throw new ValidateException("未找到发票信息！");
        }
        // 只有「已开票」可红冲（null 安全判等，避免状态为空时拆箱 NPE）
        if (!Objects.equals(InvoiceStatusEnum.FINISHED.getInvoiceStatus(), record.getStatus())) {
            throw new ValidateException("未开票，无法红冲！");
        }
        EleInvoiceHandler invoiceHandler = invoiceHandlerContext.getHandler(shId);
        // 先置"冲红中"并**入回查队列**，再异步发起红冲：入队代表"我们要冲这张票"的持久意图，
        // 不依赖那次调用是否拿到响应（实测票税通会在客户端读超时后仍然冲红成功）；
        // 成功/失败/超时兜底都会让状态离开"冲红中"，回查任务下一轮自动出队
        invoiceService.startRedPunch(shId, record.getId(), payNotify.getId(), payNotify.getOutTradeNo());
        invoiceHandler.doRedPunch(shId, payNotify.getOutTradeNo(), record.getInvoiceHeader(), appId, invoiceService, record.getId(), payNotify.getId(), optUserId);
    }

    /**
     * 构造一条"开票失败"的发票流水（带原因），供批量开票逐单失败时收集后批量落库
     */
    private ZpInvoiceOperateLog buildInvoiceFailLog(Integer shId, TkPayNotify notify, ZpInvoiceRecord invoiceRecord, Long optUserId, String reason) {
        return ZpInvoiceOperateLog.builder().id(SequenceUtils.getLongSequence()).shId(shId).invoiceRecordId(invoiceRecord == null ? null : invoiceRecord.getId()).orderId(notify == null ? null : Long.valueOf(notify.getId())).invoiceValue(invoiceRecord == null ? null : invoiceRecord.getInvoiceValue()).invoiceHeader(invoiceRecord == null ? null : invoiceRecord.getInvoiceHeader()).optType(InvoiceOperateLogTypeEnum.INVOICE.getCode()).optStatus(InvoiceOperateLogStatusEnum.FAIL.getCode()).optUser(optUserId).optTime(new Date()).reason(StrUtil.sub(reason, 0, 500)).build();
    }

    /**
     * 红冲受理后等待确认单结果的上限（分钟）：与设计说明书 §1 口径一致（30 分钟）。
     * 超时只做兜底提示、不判失败——原蓝票仍有效，红冲可能仍在税局侧进行。
     */
    private static final long RED_PUNCH_CONFIRM_TIMEOUT_MINUTES = 30;

    /**
     * 红冲是否已超过等待窗口仍未确认（回查任务与人工同步共用同一判据）
     */
    private boolean isRedConfirmTimeout(ZpInvoiceRecord record) {
        return record != null && Objects.equals(InvoiceStatusEnum.RED_PUNCH_ING.getInvoiceStatus(), record.getStatus()) && record.getRedReqTime() != null && System.currentTimeMillis() - record.getRedReqTime().getTime() >= RED_PUNCH_CONFIRM_TIMEOUT_MINUTES * 60 * 1000;
    }

    @Override
    public void setTitle(List<TkPayNotify> payNotifies) {
        // 只读装配（会费标题 resolver + 各域标题 Provider + 流程节点名）已整段搬到 PayNotifyQueryService，
        // 本类转发即可；方法名保持 setTitle，读写库路由与拆分前一致（#4049 环3）
        payNotifyQueryService.setTitle(payNotifies);
    }

    private ActivityFeeExportBo getActivityFeeExportBo(TkPayNotify payNotify, ActivityFeeExportBo bo) {
        BeanUtil.copyProperties(payNotify, bo, CopyOptions.create().setIgnoreNullValue(true));
        String payTime = DateUtil.format(payNotify.getPayTime(), Constants.STANDARD_DATE_TIME_FORMAT);
        bo.setCreateTime(payTime);
        bo.setPayTime(payTime);
        if (payNotify.getOrderType() != null) {
            bo.setOrderType(OrderTypeEnum.getInstance(payNotify.getOrderType()).getDesc());
        }
        if (payNotify.getRefundFee().compareTo(BigDecimal.ZERO) > 0) {
            bo.setTotalFee(payNotify.getTotalFee() + "(退" + payNotify.getRefundFee() + ")");
        } else {
            bo.setTotalFee(payNotify.getTotalFee().toString());
        }
        bo.setPayType(PayTypeEnum.getInstance(payNotify.getPayType()).getDesc());
        bo.setRequestId(payNotify.getRequestId() == null ? "" : String.valueOf(payNotify.getRequestId()));
        bo.setPayResult(payNotify.getPayResult());
        return bo;
    }

    public TkPayNotify checkTradeNo(String tradeNo) {
        ZPExample example = new ZPExample(TkPayNotify.class);
        example.or().andEqualTo("outTradeNo", tradeNo).andEqualTo("deleted", 0);
        return payNotifyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public TkPayNotify getByTradeNo(String tradeNo) {
        ZPExample example = new ZPExample(TkPayNotify.class);
        example.or().andEqualTo("outTradeNo", tradeNo).andEqualTo("deleted", 0);
        return payNotifyMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInvoice(Integer shId, List<Integer> notifyIds) {
        AssertUtils.error(CollUtil.isEmpty(notifyIds), "请选择需要开票的订单");
        // 内部需要 List（保序、可 removeIf）：直接取只读查询层的 List 结果（getByIds 对外已改成 Map）
        List<TkPayNotify> notifyList = payNotifyQueryService.getByIds(notifyIds);
        List<TkPayNotify> noInvoiceList = notifyList.stream().filter(e -> e.getInvoiceId() == null || e.getInvoiceId() == 0).peek(e -> e.setInvoiceId(SequenceUtils.getLongSequence())).collect(Collectors.toList());
        if (!noInvoiceList.isEmpty()) {
            batchUpdate(noInvoiceList);
            List<ZpInvoiceRecord> recordList = noInvoiceList.stream().map(e -> {
                ZpInvoiceRecord invoiceRecord = new ZpInvoiceRecord();
                invoiceRecord.setId(e.getInvoiceId());
                invoiceRecord.setShId(shId);
                invoiceRecord.setStatus(1);
                invoiceRecord.setCreateTime(new Date());
                invoiceRecord.setUpdateTime(new Date());
                return invoiceRecord;
            }).collect(Collectors.toList());
            invoiceService.batchInsert(recordList);
        }
        List<ZpInvoiceRecord> invoicedList = notifyList.stream().filter(e -> e.getInvoiceId() != null && e.getInvoiceId() > 0).map(e -> {
            ZpInvoiceRecord invoiceRecord = new ZpInvoiceRecord();
            invoiceRecord.setId(e.getInvoiceId());
            invoiceRecord.setStatus(1);
            invoiceRecord.setUpdateTime(new Date());
            return invoiceRecord;
        }).collect(Collectors.toList());
        invoiceService.batchUpdate(invoicedList);
    }

    @Override
    public void updateInvoice(Integer notifyId, String invoiceImage) {
        TkPayNotify payNotify = getById(notifyId);
        if (payNotify == null || payNotify.getInvoiceId() == 0) {
            log.error("自动开发票未找到订单号，输入的订单号为{}，发票图片为{}", notifyId, invoiceImage);
        } else {
            ZpInvoiceRecord invoiceRecord = invoiceService.getById(payNotify.getInvoiceId());
            invoiceRecord.setDownloadUrl(invoiceImage);
            invoiceRecord.setStatus(StringUtils.isBlank(invoiceImage) ? 0 : 1);
            invoiceService.updateById(invoiceRecord, false);
        }
    }

    @Override
    @Async
    public void autoInvoice(TkPayNotify notify) {
        // 支付回调侧不关心结果：失败已落库并登记重试任务，这里只保留原有的异步执行语义
        doAutoInvoice(notify);
    }

    @Override
    public boolean doAutoInvoice(TkPayNotify notify) {
        if (notify == null || notify.getInvoiceId() == null || notify.getActualFee() == null || notify.getActualFee().compareTo(BigDecimal.ZERO) == 0 || notify.getInvoiceId() <= 0) {
            log.info("无需自动开票，输入的订单id为{}", notify == null ? null : notify.getId());
            return false;
        }
        //会费缴纳和入会申请不支持开发票
        if (notify.getOrderType() == OrderTypeEnum.MEMBER_FEE.getOrderType() || notify.getOrderType() == OrderTypeEnum.MEMBER_APPLY.getOrderType()) {
            return false;
        }
        XhyEleInvoiceInfo eleInvoiceInfo = invoiceHandlerContext.getEleInvoiceInfo(notify.getShId());
        //没有自动开票
        if (eleInvoiceInfo == null || eleInvoiceInfo.getOpenOn() == 0) {
            log.info("shId:{} 未开通自动开票，输入的订单id为{}", notify.getShId(), notify.getId());
            return false;
        }
        if (eleInvoiceInfo.getAutoInvoice() == 0) {
            log.info("shId:{} 未开启全自动开票，输入的订单id为{}", notify.getShId(), notify.getId());
            return false;
        }
        SpecialInfo specialInfo = eleInvoiceInfo.getSpecialInfo();
        if (specialInfo == null) {
            return false;
        }
        EleInvoiceHandler invoiceHandler = invoiceHandlerContext.getHandlerByThirdType(eleInvoiceInfo.getThirdType());
        ZpInvoiceRecord invoiceRecord = invoiceService.getByIdWithForm(notify.getInvoiceId());
        // 记录缺失或已开票/开票中：不重复提交（原来记录为空时这里会直接 NPE）
        if (invoiceRecord == null || invoiceRecord.getStatus() >= 1) {
            return false;
        }
        // 失败阶段：抬头税号校验失败属"信息错误"（人工改完信息前重试没意义），其余按"提交待开失败"
        InvoiceFailStageEnum failStage = InvoiceFailStageEnum.SUBMIT;
        Throwable failError = null;
        String failReason = null;
        try {
            //校验抬头税号
            if (invoiceRecord.getInvoicingTo() != 1) {
                failStage = InvoiceFailStageEnum.HEADER;
                companyBusinessQueryService.checkInvoiceHeader(notify.getShId(), invoiceRecord.getInvoiceHeader(), invoiceRecord.getTaxNumber());
            }
            failStage = InvoiceFailStageEnum.SUBMIT;
            ArInvoicePreReceiveDto arInvoicePreReceiveDto = assembleAutoInvoiceData(notify, eleInvoiceInfo, specialInfo, invoiceRecord);
            invoiceHandler.commitData(notify.getShId(), arInvoicePreReceiveDto);
            //开票状态变成开票中，等待定时任务轮询修改开票状态
            invoiceRecord.setStatus(InvoiceStatusEnum.INVOICING.getInvoiceStatus());
            //进入自动开票，将id写入redis集合
            redisUtil.sSet(Constants.AUTO_INVOICE_ID, notify.getId());
        } catch (Exception e) {
            failError = e;
            // 第三方类型没有对应处理器：属配置错误，重试也不会成功（分类器按 CONFIG 处理，不排队）
            if (invoiceHandler == null) {
                failStage = InvoiceFailStageEnum.CONFIG;
            }
            invoiceRecord.setStatus(InvoiceStatusEnum.FAIL.getInvoiceStatus());
            failReason = EleInvoiceHandler.friendlyFailReason(e);
            invoiceRecord.setAutoInvoiceReason(failReason);
            // 失败也写一条发票流水（原来只有成功写），财务在「发票流水」页能直接看到失败原因
            invoiceService.saveInvoiceOperateLog(notify.getShId(), invoiceRecord.getId(), Long.valueOf(notify.getId()), invoiceRecord.getInvoiceValue(), invoiceRecord.getInvoiceHeader(), InvoiceOperateLogTypeEnum.INVOICE, InvoiceOperateLogStatusEnum.FAIL, notify.getUserId(), failReason);
        }
        invoiceService.updateById(invoiceRecord, false);
        if (failReason != null) {
            // 先落库再登记：重试任务以记录状态为准，保证它被立刻执行时看到的是「开票失败」
            // （提交成功后不在这里清理任务行：确认阶段仍可能失败，需续用同一份重试次数，见 InvoiceRetryTask.watch）
            invoiceRetryService.recordFailure(failStage, failError, notify.getShId(), invoiceRecord.getId(), notify.getId(), failReason);
            return false;
        }
        return true;
    }

    @Override
    public ArInvoicePreReceiveDto autoInvoiceData(Integer notifyId) {
        TkPayNotify notify = getById(notifyId);
        if (notify == null || notify.getTotalFee() == null || notify.getTotalFee().compareTo(BigDecimal.ZERO) == 0) {
            throw new ValidateException("当前订单无需开票！");
        }
        XhyEleInvoiceInfo eleInvoiceInfo = invoiceHandlerContext.getEleInvoiceInfo(notify.getShId());
        //没有自动开票
        if (eleInvoiceInfo == null || eleInvoiceInfo.getOpenOn() == 0) {
            throw new ValidateException("请联系系统管理员开启自动开票功能！");
        }
        SpecialInfo specialInfo = eleInvoiceInfo.getSpecialInfo();
        if (specialInfo == null) {
            throw new ValidateException("请联系系统管理员完善自动开票配置！");
        }
        ZpInvoiceRecord invoiceRecord = invoiceService.getByIdWithForm(notify.getInvoiceId());
        return assembleAutoInvoiceData(notify, eleInvoiceInfo, specialInfo, invoiceRecord);
    }

    @Override
    public String exportWxPayRecord(Integer shId, Date startTime, Date endTime, Integer branchId, Integer orderType, Long subjectId, Integer payType, Integer flowType) {
        if (startTime != null) {
            startTime = DateUtil.beginOfDay(startTime);
        }
        if (endTime != null) {
            endTime = DateUtil.endOfDay(endTime);
        }
        List<ZpMemShipRecordByWxPay> list = payNotifyMapper.selectWxPayList(shId, startTime, endTime, orderType, payType, subjectId, branchId, flowType);
        // payer 用户展示字段由装配层批量回填（老 SQL 的 xhy_user JOIN 已移除，支付核心不再 JOIN 用户表）
        fillWxPayUserInfo(list);
        byte[] excel = ExcelUtils.writeExcel(list, "订单列表", null, ZpMemShipRecordByWxPay.class);
        return cosClientUtils.uploadFile(excel, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public void batchAutoInvoice(Integer shId, List<Integer> notifyIds, Long optUserId, String appId) {
        // 内部需要可变 List（下方 removeIf）：取只读查询层的 List 结果（getByIds 对外已改成 Map）
        List<TkPayNotify> list = payNotifyQueryService.getByIds(notifyIds);
        //移除未支付订单，会费缴纳和入会申请不支持开发票
        list.removeIf(e -> e.getPayStatus() != 1 || e.getOrderType() == OrderTypeEnum.MEMBER_FEE.getOrderType() || e.getOrderType() == OrderTypeEnum.MEMBER_APPLY.getOrderType());
        //移除没有发票数据的订单和金额为0的订单
        list.removeIf(e -> e.getInvoiceId() == null || e.getInvoiceId() <= 0 || e.getActualFee() == null || e.getActualFee().compareTo(BigDecimal.ZERO) == 0);
        if (list.isEmpty()) {
            throw new BizException("暂无符合条件的订单数据！");
        }
        XhyEleInvoiceInfo eleInvoiceInfo = invoiceHandlerContext.getEleInvoiceInfo(shId);
        //没有自动开票
        if (eleInvoiceInfo == null || eleInvoiceInfo.getOpenOn() == 0) {
            throw new BizException("未开启自动开票功能！");
        }
        EleInvoiceHandler invoiceHandler = invoiceHandlerContext.getHandlerByThirdType(eleInvoiceInfo.getThirdType());
        //校验开票人登录状态
        invoiceHandler.checkLoginStatus(eleInvoiceInfo, appId);
        Set<Integer> redisIds = list.stream().map(TkPayNotify::getId).collect(Collectors.toSet());
        List<Long> invoiceIds = list.stream().map(TkPayNotify::getInvoiceId).collect(Collectors.toList());
        Map<Long, ZpInvoiceRecord> invoiceRecordMap = invoiceService.getByIds(invoiceIds);
        List<ZpInvoiceRecord> invoicingRecords = new ArrayList<>();
        // 失败订单的发票流水：循环内收集、循环外批量落库（与 invoicingRecords 同一批处理）
        List<ZpInvoiceOperateLog> failedLogs = new ArrayList<>();
        for (TkPayNotify notify : list) {
            SpecialInfo specialInfo = eleInvoiceInfo.getSpecialInfo();
            if (specialInfo == null) {
                return;
            }
            if (StringUtils.isNotBlank(appId)) {
                specialInfo.setDeviceId(appId);
            }
            ZpInvoiceRecord invoiceRecord = invoiceRecordMap.get(notify.getInvoiceId());
            if (invoiceRecord == null) {
                throw new BizException("订单：{}，未找到开票信息！", notify.getOutTradeNo());
            }
            if (invoiceRecord.getStatus() >= 1) {
                redisIds.remove(notify.getId());
                continue;
            }
            // 失败要登记自动重试任务，需要订单id（实体上是 @Transient，只做内存传递，不落库）
            invoiceRecord.setOrderId(notify.getId());
            try {
                //校验抬头税号
                if (invoiceRecord.getInvoicingTo() != 1) {
                    companyBusinessQueryService.checkInvoiceHeader(notify.getShId(), invoiceRecord.getInvoiceHeader(), invoiceRecord.getTaxNumber());
                }
                //开票状态变成开票中，等待定时任务轮询修改开票状态
                invoiceRecord.setStatus(InvoiceStatusEnum.INVOICING.getInvoiceStatus());
                ArInvoicePreReceiveDto arInvoicePreReceiveDto = assembleAutoInvoiceData(notify, eleInvoiceInfo, specialInfo, invoiceRecord);
                invoiceHandler.commitData(notify.getShId(), arInvoicePreReceiveDto);
            } catch (Exception e) {
                log.error("【批量开票失败】shId：{}，notifyIds：{}", shId, JSONUtil.toJsonStr(notifyIds), e);
                redisIds.remove(notify.getId());
                invoiceRecord.setStatus(InvoiceStatusEnum.FAIL.getInvoiceStatus());
                String failReason = EleInvoiceHandler.friendlyFailReason(e);
                invoiceRecord.setAutoInvoiceReason(failReason);
                // 单笔失败也要留流水（带原因），否则发票流水里只看到"失败"两个字
                failedLogs.add(buildInvoiceFailLog(shId, notify, invoiceRecord, optUserId, failReason));
            }
            invoicingRecords.add(invoiceRecord);
        }
        invoiceService.batchUpdate(invoicingRecords);
        if (CollUtil.isNotEmpty(failedLogs)) {
            invoiceService.saveInvoiceOperateLog(failedLogs);
        }
        // 失败单登记自动重试：哪类失败会重试由分类器决定（信息错误/配置问题不排队），
        // 批量登记时每个协会只探一次授权态，不逐单调第三方
        List<ZpInvoiceRecord> failedRecords = invoicingRecords.stream().filter(e -> Objects.equals(InvoiceStatusEnum.FAIL.getInvoiceStatus(), e.getStatus())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(failedRecords)) {
            invoiceRetryService.recordFailures(InvoiceFailStageEnum.SUBMIT, failedRecords, null);
        }
        //进入自动开票，将id写入redis集合
        redisUtil.sSet(Constants.AUTO_INVOICE_ID, redisIds.toArray());
    }

    @Override
    public void updatePayLog(XhyPayLog payLog) {
        payLogMapper.updateByPrimaryKeySelective(payLog);
    }

    @Override
    public void cleanupFailedPartRefund(XhyPayLog payLog, List<Long> subjectIds) {
        if (payLog != null && payLog.getId() != null) {
            XhyPayLog updateItem = new XhyPayLog();
            updateItem.setId(payLog.getId());
            updateItem.setDeleted(true);
            payLogMapper.updateByPrimaryKeySelective(updateItem);
        }
        if (CollUtil.isEmpty(subjectIds)) {
            return;
        }
        for (Long subjectId : subjectIds) {
            if (subjectId != null && redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) {
                redisUtil.del(Constants.REFUND_KEY + subjectId);
            }
        }
    }

    @Override
    public XhyPayLog createPayLog(Integer shId, Integer pyId, BigDecimal totalFee, List<Long> subjectIds, int status, int type) {
        //校验用户是否已经提交退款申请
        if (status == 0 && type == 2 && CollUtil.isNotEmpty(subjectIds)) {
            for (Long subjectId : subjectIds) {
                if (redisUtil.hasKey(Constants.REFUND_KEY + subjectId)) {
                    throw new ValidateException("当前用户已经提交退款申请， 请勿重复提交");
                }
            }
            //加锁
            for (Long subjectId : subjectIds) {
                redisUtil.set(Constants.REFUND_KEY + subjectId, "1", 3600);
            }
        }
        XhyPayLog payLog = new XhyPayLog();
        payLog.setId(SequenceUtils.getLongSequence());
        payLog.setPayNotifyId(pyId);
        payLog.setShId(shId);
        payLog.setTotalFee(totalFee);
        if (CollUtil.isNotEmpty(subjectIds)) {
            payLog.setPartSubjectIds(StringUtils.join(subjectIds, ","));
        }
        payLog.setStatus(status);
        payLog.setType(type);
        payLogMapper.insertSelective(payLog);
        return payLog;
    }

    private ArInvoicePreReceiveDto assembleAutoInvoiceData(TkPayNotify notify, XhyEleInvoiceInfo eleInvoiceInfo, SpecialInfo specialInfo, ZpInvoiceRecord invoiceRecord) {
        if (invoiceRecord == null) {
            invoiceRecord = new ZpInvoiceRecord();
        }
        ArInvoicePreReceiveDto arInvoicePreReceiveDto = new ArInvoicePreReceiveDto();
        arInvoicePreReceiveDto.setBillNumber(notify.getOutTradeNo());
        XhyEleInvoiceInfoArInvoiceFill.apply(arInvoicePreReceiveDto, eleInvoiceInfo);
        invoiceRecord.buildAutoInvoiceInfo(arInvoicePreReceiveDto);
        arInvoicePreReceiveDto.setInvoiceRemark(getInvoiceNote(notify, invoiceRecord, specialInfo));
        setGoodsInfo(notify, specialInfo, invoiceRecord, arInvoicePreReceiveDto);
        return arInvoicePreReceiveDto;
    }

    private void setGoodsInfo(TkPayNotify notify, SpecialInfo specialInfo, ZpInvoiceRecord invoiceRecord, ArInvoicePreReceiveDto arInvoicePreReceiveDto) {
        if (OrderTypeEnum.signUpOrderTypes().contains(notify.getOrderType())) {
            setGoodsInfoBySignFee(notify, specialInfo, invoiceRecord, arInvoicePreReceiveDto);
            return;
        }
        List<InvoiceGoodsInfo> goodsInfos = new ArrayList<>(1);
        InvoiceGoodsInfo goodsInfo = new InvoiceGoodsInfo();
        goodsInfo.setBillNumber(arInvoicePreReceiveDto.getBillNumber());
        goodsInfo.setGoodsPriceWithTax(notify.getTotalFee());
        goodsInfo.setGoodsName(invoiceRecord.getGoodsName());
        goodsInfo.setGoodsNum(1);
        goodsInfo.setGoodsSum(notify.getTotalFee());
        goodsInfo.setTaxRate(specialInfo.getTaxRate().divide(new BigDecimal(100), 2, RoundingMode.HALF_EVEN));
        goodsInfo.setTaxTaxonomyCode(specialInfo.getTaxCode());
        goodsInfo.setInvRowType(0);
        goodsInfo.setGoodsUnit(specialInfo.getGoodsUnit());
        //计算税额 税额 = 含税金额 * 税率 / (1 + 税率)
        BigDecimal numerator = goodsInfo.getGoodsSum().multiply(goodsInfo.getTaxRate());
        BigDecimal denominator = goodsInfo.getTaxRate().add(BigDecimal.valueOf(1));
        BigDecimal vatAmount = numerator.divide(denominator, 2, RoundingMode.HALF_EVEN);
        goodsInfo.setGoodsVat(vatAmount);
        goodsInfo.setGoodsPrice(goodsInfo.getGoodsPriceWithTax().subtract(goodsInfo.getGoodsVat()));
        goodsInfo.setGoodsCost(notify.getTotalFee().subtract(goodsInfo.getGoodsVat()));
        goodsInfos.add(goodsInfo);
        arInvoicePreReceiveDto.setArInvoiceDetails(goodsInfos);
    }

    private void setGoodsInfoBySignFee(TkPayNotify notify, SpecialInfo specialInfo, ZpInvoiceRecord invoiceRecord, ArInvoicePreReceiveDto arInvoicePreReceiveDto) {
        String goodsName = invoiceRecord.getGoodsName();
        // 报名费用明细经 PaySubjectResolver 批量获取（signup 域实现，返回 spi 投影）
        List<SignUserFeeInfo> signUserFees = new ArrayList<>();
        for (PaySubjectResolver resolver : paySubjectResolvers) {
            signUserFees.addAll(resolver.getSignUserFees(notify.getShId(), notify.getId(), goodsName));
        }
        Map<BigDecimal, Optional<Integer>> feeNumMap = signUserFees.stream().filter(e -> e.getChangeFee().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.groupingBy(SignUserFeeInfo::getChangeFee, LinkedHashMap::new, Collectors.mapping(SignUserFeeInfo::getBuyNum, Collectors.reducing(Integer::sum))));
        Map<BigDecimal, String> feeNameMap = signUserFees.stream().collect(Collectors.toMap(SignUserFeeInfo::getChangeFee, e -> Optional.ofNullable(e.getFeeName()).orElse(goodsName), (a, b) -> a, LinkedHashMap::new));
        //如果改过价/退过款，只生成一条均价的订单
        if (notify.getOrderFee().compareTo(notify.getActualFee()) != 0) {
            feeNumMap.clear();
            Integer totalNum = signUserFees.stream().map(SignUserFeeInfo::getBuyNum).reduce(Integer::sum).orElse(0);
            feeNumMap.put(notify.getActualFee().divide(BigDecimal.valueOf(totalNum), 2, RoundingMode.HALF_EVEN), Optional.of(totalNum));
        }
        BigDecimal taxRate = specialInfo.getTaxRate().divide(new BigDecimal(100), INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN).setScale(INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        List<InvoiceGoodsInfo> goodsInfoList = 
        // 含税金额：固定 2 位小数，与 trans2InvoiceGoodsInfo 票面「金额」一致，避免行汇总与价税合计差 0.01
        // 税额：含税金额 × 税率 ÷ (1 + 税率)，2 位小数（与单笔 setGoodsInfo 一致）
        feeNumMap.entrySet().stream().map(e -> {
            InvoiceGoodsInfo goodsInfo = new InvoiceGoodsInfo();
            goodsInfo.setBillNumber(arInvoicePreReceiveDto.getBillNumber());
            goodsInfo.setGoodsName(feeNameMap.getOrDefault(e.getKey(), goodsName));
            int goodsNum = e.getValue().orElse(0);
            goodsInfo.setGoodsNum(goodsNum);
            goodsInfo.setTaxRate(taxRate);
            goodsInfo.setTaxTaxonomyCode(specialInfo.getTaxCode());
            goodsInfo.setInvRowType(0);
            BigDecimal priceWithTax = e.getKey();
            goodsInfo.setGoodsPriceWithTax(priceWithTax);
            BigDecimal goodsSum = priceWithTax.multiply(BigDecimal.valueOf(goodsNum)).setScale(INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
            goodsInfo.setGoodsSum(goodsSum);
            BigDecimal goodsVat = goodsSum.multiply(taxRate).divide(taxRate.add(BigDecimal.ONE), INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
            goodsInfo.setGoodsVat(goodsVat);
            BigDecimal goodsCost = goodsSum.subtract(goodsVat);
            goodsInfo.setGoodsCost(goodsCost);
            BigDecimal goodsPrice = goodsNum == 0 ? BigDecimal.ZERO : goodsCost.divide(BigDecimal.valueOf(goodsNum), SIGN_FEE_UNIT_PRICE_SCALE, RoundingMode.HALF_EVEN);
            goodsInfo.setGoodsPrice(goodsPrice);
            goodsInfo.setGoodsUnit(specialInfo.getGoodsUnit());
            return goodsInfo;
        }).collect(Collectors.toList());
        BigDecimal targetPay = notify.getActualFee() != null ? notify.getActualFee() : notify.getTotalFee();
        rebalanceSignFeeGoodsLinesToActualPay(goodsInfoList, targetPay);
        rebalanceSignFeeGoodsVatSumToHeader(goodsInfoList);
        arInvoicePreReceiveDto.setArInvoiceDetails(goodsInfoList);
    }

    /**
     * 各行金额按分入账后，含税金额之和可能与实付价税合计差 0.01；将差额合并到最后一行并重算该行税额、不含税金额与单价，保证明细合计=价税合计。
     */
    private void rebalanceSignFeeGoodsLinesToActualPay(List<InvoiceGoodsInfo> lines, BigDecimal actualTaxIncludedTotal) {
        if (CollUtil.isEmpty(lines) || actualTaxIncludedTotal == null) {
            return;
        }
        actualTaxIncludedTotal = actualTaxIncludedTotal.setScale(INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        BigDecimal sum = lines.stream().map(InvoiceGoodsInfo::getGoodsSum).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal delta = actualTaxIncludedTotal.subtract(sum);
        if (delta.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        if (delta.abs().compareTo(new BigDecimal("0.02")) > 0) {
            logger.error("报名开票明细尾差超过 1 分: delta={}, actual={}, sumLines={}", delta, actualTaxIncludedTotal, sum);
        }
        InvoiceGoodsInfo last = lines.get(lines.size() - 1);
        BigDecimal rate = last.getTaxRate();
        int goodsNum = last.getGoodsNum() == null ? 0 : last.getGoodsNum();
        BigDecimal newSum = last.getGoodsSum().add(delta).setScale(INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        last.setGoodsSum(newSum);
        BigDecimal newVat = newSum.multiply(rate).divide(rate.add(BigDecimal.ONE), INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        last.setGoodsVat(newVat);
        BigDecimal newCost = newSum.subtract(newVat);
        last.setGoodsCost(newCost);
        if (goodsNum > 0) {
            last.setGoodsPriceWithTax(newSum.divide(BigDecimal.valueOf(goodsNum), SIGN_FEE_UNIT_PRICE_SCALE, RoundingMode.HALF_EVEN));
            last.setGoodsPrice(newCost.divide(BigDecimal.valueOf(goodsNum), SIGN_FEE_UNIT_PRICE_SCALE, RoundingMode.HALF_EVEN));
        }
    }

    /**
     * 票面「税额合计」= 价税合计 × 税率 ÷ (1 + 税率)（2 位小数，与单笔开票、税控规则一致）；
     * 各行税额按行四舍五入后相加可能与此差 0.01，将差额并入最后一行并重算该行不含税金额、不含税单价，
     * 保证各行税额之和与票面税额合计严格一致，且该行仍为「含税金额 = 不含税金额 + 税额」。
     */
    private void rebalanceSignFeeGoodsVatSumToHeader(List<InvoiceGoodsInfo> lines) {
        if (CollUtil.isEmpty(lines)) {
            return;
        }
        BigDecimal rate = lines.get(0).getTaxRate();
        BigDecimal totalIncluded = lines.stream().map(InvoiceGoodsInfo::getGoodsSum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        BigDecimal headerVat = totalIncluded.multiply(rate).divide(rate.add(BigDecimal.ONE), INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        BigDecimal sumLineVat = lines.stream().map(InvoiceGoodsInfo::getGoodsVat).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        BigDecimal deltaVat = headerVat.subtract(sumLineVat);
        if (deltaVat.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        if (deltaVat.abs().compareTo(new BigDecimal("0.02")) > 0) {
            logger.error("报名开票税额尾差超过 1 分: deltaVat={}, headerVat={}, sumLineVat={}", deltaVat, headerVat, sumLineVat);
        }
        InvoiceGoodsInfo last = lines.get(lines.size() - 1);
        int goodsNum = last.getGoodsNum() == null ? 0 : last.getGoodsNum();
        BigDecimal newVat = last.getGoodsVat().add(deltaVat).setScale(INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        if (newVat.compareTo(BigDecimal.ZERO) < 0 || newVat.compareTo(last.getGoodsSum()) > 0) {
            logger.error("报名开票税额尾差调整后最后一行税额异常: newVat={}, goodsSum={}", newVat, last.getGoodsSum());
        }
        last.setGoodsVat(newVat);
        BigDecimal newCost = last.getGoodsSum().subtract(newVat).setScale(INVOICE_MONEY_SCALE, RoundingMode.HALF_EVEN);
        last.setGoodsCost(newCost);
        if (goodsNum > 0) {
            last.setGoodsPrice(newCost.divide(BigDecimal.valueOf(goodsNum), SIGN_FEE_UNIT_PRICE_SCALE, RoundingMode.HALF_EVEN));
        }
    }

    /**
     * 统一退款发起，复用 {@link AbstractPayHandler#autoRefund} 的 preRefund + 条件 doRefund + 退款中落库语义，
     * 同时补齐非小程序/微信支付直接同步退款的分支。
     * <p>幂等：refundStatus 已为 REFUND_SUCCESS(3) 或 REFUNDING(5) 时直接返回。
     */
    @Override
    public void initiateOrderRefund(TkPayNotify notify) {
        if (notify == null) {
            return;
        }
        Integer refundStatus = notify.getRefundStatus();
        if (refundStatus != null && (refundStatus == RefundStatusEnum.REFUND_SUCCESS.getStatus() || refundStatus == RefundStatusEnum.REFUNDING.getStatus())) {
            return;
        }
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
        AssertUtils.error(payHandler == null, "未找到对应订单的支付处理器！");
        AssertUtils.error(!payHandler.supportRefund(), "当前订单暂不支持退款！");
        boolean isWxOrMina = Objects.equals(notify.getPayType(), PayTypeEnum.MINA_PAY.getPayType()) || Objects.equals(notify.getPayType(), PayTypeEnum.WECHAT_PAY.getPayType());
        if (!isWxOrMina) {
            payHandler.doRefund(notify);
            return;
        }
        // 小程序/微信：autoRefund 内部已处理「同步成功 doRefund / 异步等待落 REFUNDING」语义
        payHandler.autoRefund(notify);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleOfflinePayAudit(Integer notifyId, Integer payStatus, String payTicket, String note, String tips, BigDecimal totalFee, Long auditUserId) {
        // 加行锁读单：取消报名（doCancelRegistrationAll）走同一把锁，避免「取消 / 确认到账」同秒交叉
        TkPayNotify notify = payNotifyMapper.selectByIdForUpdate(notifyId);
        AssertUtils.error(notify == null, "订单记录不存在！");
        doOfflinePayAudit(notify, payStatus, payTicket, note, tips, totalFee, auditUserId);
    }

    /**
     * 调用方须在事务内锁定订单；单笔资料编辑与批量快捷审核共用到账履约和流水处理。
     */
    private void doOfflinePayAudit(TkPayNotify notify, Integer payStatus, String payTicket, String note, String tips, BigDecimal totalFee, Long auditUserId) {
        // 已到账订单不允许再改支付状态：重复确认按幂等返回，改成其它状态直接拒绝
        if (Objects.equals(notify.getPayStatus(), 1)) {
            if (!Objects.equals(payStatus, 1)) {
                throw new ValidateException("订单已到账，不能修改支付状态！");
            }
            return;
        }
        // 已取消的报名不允许确认到账：微信待支付单取消后停在 -2，对公单取消后仍停在 0，
        // 所以除了支付状态还要看逻辑删除标记，否则对公单会从被删状态被确认成已到账
        AssertUtils.error(Integer.valueOf(1).equals(payStatus) && (Objects.equals(notify.getPayStatus(), -2) || Objects.equals(notify.getDeleted(), 1)), "用户已取消报名，无法确认到账！");
        // 协会级开关（超管「客户详情-其他设置」）：确认到账必须有支付凭证，避免财务漏凭证核销。
        // 只校验「确认到账」，终止/驳回（payStatus≠1）不做要求；已到账的重复确认在上面已幂等返回。
        if (Integer.valueOf(1).equals(payStatus)) {
            // 0 元订单（免费单）本来没有转账动作，不要求凭证，与代报名侧口径一致
            GlobalConfigBo payTicketConfig = chamberConfigReadSpi.getGlobalConfig(notify.getShId());
            AssertUtils.error(StringUtils.isBlank(payTicket) && notify.getTotalFee() != null && notify.getTotalFee().compareTo(BigDecimal.ZERO) > 0 && payTicketConfig != null && Boolean.TRUE.equals(payTicketConfig.getAdminPayTicketMust()), "请先上传支付凭证");
        }
        notify.setPayStatus(payStatus);
        notify.setPayTicket(payTicket);
        notify.setTips(tips);
        notify.setNote(note);
        // 审核金额是可选参数（小程序管理端只回传凭证与状态，不回传金额）：为 null 时必须保留订单原金额。
        // 若直接覆盖，行锁读出的内存对象金额会被清空（selective 更新虽跳过 null 不落库），
        // 但随后的会费套餐快照校验与支付流水都取该对象，会误判「金额不一致」并把流水金额写成空
        if (totalFee != null) {
            notify.setTotalFee(totalFee);
        }
        notify.setUpdateTime(new Date());
        if (notify.getPayTime() == null) {
            notify.setPayTime(new Date());
        }
        notify.setAuditUserId(auditUserId);
        payNotifyMapper.updateByPrimaryKeySelective(notify);
        if (Integer.valueOf(1).equals(payStatus)) {
            //自动处理到账后的逻辑，避免两次审核
            AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
            payHandler.doAfterOfflinePayRec(notify);
            //添加支付流水
            createPayLog(notify.getShId(), notify.getId(), notify.getTotalFee(), null, 1, 1);
        }
    }

    @Override
    public OfflinePayAuditResultVo batchAuditOfflinePay(Integer shId, List<Integer> notifyIds, Integer payStatus, String tips, Long auditUserId) {
        AssertUtils.error(shId == null || shId <= 0, "请选择协会！");
        AssertUtils.error(CollUtil.isEmpty(notifyIds) || notifyIds.size() > 100, "请选择 1 至 100 笔订单！");
        AssertUtils.error(notifyIds.stream().anyMatch(id -> id == null || id <= 0), "订单 ID 有误！");
        AssertUtils.error(!Arrays.asList(1, -3, -4).contains(payStatus), "不支持的审核状态！");
        AssertUtils.error(tips != null && tips.length() > 100, "驳回提示不能超过 100 字！");
        int successCount = 0;
        List<String> failMessages = new ArrayList<>();
        // 此入口不持整批事务；每笔先锁定、校验，再复用单笔审核，避免一笔失败回滚其它订单。
        for (Integer notifyId : new LinkedHashSet<>(notifyIds)) {
            try {
                TkPayNotify rejected = transactionTemplate.execute(status -> {
                    TkPayNotify notify = payNotifyMapper.selectByIdForUpdate(notifyId);
                    AssertUtils.error(notify == null || !Objects.equals(notify.getShId(), shId), "订单不存在或不属于当前协会！");
                    AssertUtils.error(!Objects.equals(notify.getDeleted(), 0), "订单已删除，不能审核！");
                    AssertUtils.error(!Objects.equals(notify.getPayType(), 3) && !Objects.equals(notify.getPayType(), 7), "仅支持对公转账或现场支付订单！");
                    // 重复请求不重写审核人、不重复履约，也不重复发送驳回通知。
                    if (Objects.equals(notify.getPayStatus(), payStatus)) {
                        return null;
                    }
                    // 可复核的原状态：待复核(0)、未到账(-3)、驳回重填(-4)。
                    // 驳回重填允许秘书处直接「确认到账」或「终止」，避免用户不重传凭证时流程卡死；
                    // 已到账(1)、已取消(-2)、已退款(-1) 等仍拦截，防止覆盖已完结状态。
                    AssertUtils.error(!Objects.equals(notify.getPayStatus(), 0) && !Objects.equals(notify.getPayStatus(), -3) && !Objects.equals(notify.getPayStatus(), -4), "订单状态已变化，请刷新后重新审核！");
                    if (Objects.equals(payStatus, -4)) {
                        notify.setPayStatus(-4);
                        notify.setAuditUserId(auditUserId);
                        notify.setUpdateTime(new Date());
                        if (StringUtils.isNotBlank(tips)) {
                            notify.setTips(tips);
                        }
                        payNotifyMapper.updateByPrimaryKeySelective(notify);
                        return notify;
                    }
                    doOfflinePayAudit(notify, payStatus, notify.getPayTicket(), notify.getNote(), notify.getTips(), null, auditUserId);
                    return null;
                });
                successCount++;
                // 驳回结果提交后再通知；通知失败不把已提交的审核报告为失败，避免用户重试重复处理。
                if (rejected != null && rejected.getUserId() != null) {
                    try {
                        subscribeTemplateService.push(shId, rejected.getUserId(), notifyId.longValue(), SystemMessageTypeEnum.PAY_NOTIFY_REJECT, null, null);
                    } catch (Exception e) {
                        logger.error("对公审核驳回通知失败，shId={}, notifyId={}", shId, notifyId, e);
                    }
                }
            } catch (ValidateException e) {
                failMessages.add("订单 " + notifyId + "：" + e.getMessage());
            } catch (Exception e) {
                logger.error("对公批量审核失败，shId={}, notifyId={}", shId, notifyId, e);
                failMessages.add("订单 " + notifyId + "：审核失败，请刷新核实后重试");
            }
        }
        OfflinePayAuditResultVo result = new OfflinePayAuditResultVo();
        result.setSuccessCount(successCount);
        result.setFailCount(failMessages.size());
        result.setFailMessages(failMessages);
        return result;
    }

    @Override
    public List<PayNotifyItem> getNotifyList(Integer shId, Long userId, String title, Date startTime, Date endTime) {
        // 订单主表查询：按租户+用户查支付通知记录，时间段筛选订单创建时间（createTime）
        ZPExample example = new ZPExample(TkPayNotify.class);
        ZPExample.Criteria criteria = example.createCriteria().andEqualTo("shId", shId).andEqualTo("userId", userId).andGreaterThan("totalFee", 0).andNotEqualTo("payStatus", -2).andEqualTo("deleted", 0);
        if (startTime != null) {
            criteria.andGreaterThanOrEqualTo("createTime", startTime);
        }
        if (endTime != null) {
            criteria.andLessThanOrEqualTo("createTime", endTime);
        }
        example.setOrderByClause("create_time desc");
        List<TkPayNotify> payNotifies = payNotifyMapper.selectByExample(example);
        if (payNotifies.isEmpty()) {
            return new ArrayList<>();
        }
        // 复用现有组装逻辑（标题/发票/支付方式/按创建时间倒序）；本接口含已支付订单（payStatus=1），
        // 必须回填 canInvoice，智能体据此判断该订单能否在线开票（为 false 时页面没有"申请发票"入口，不能引导用户去找）
        List<PayNotifyItem> items = getPayNotifyItems(shId, payNotifies, true);
        // 关键词过滤：标题由 setTitle 从业务侧派生（tk_pay_notify 无 title 列），组装完成后再过滤；
        // 开放接口当前全量组装未分页，此过滤准确；**将来若在此加分页/limit（PageHelper 或 selectByExampleWithLimit），
        // 必须先反查 bizId 再 andIn 过滤**，否则先截断再过滤会漏数据（智能体点名查某笔订单会查不到）
        if (StringUtils.isNotBlank(title)) {
            String keyword = title.trim();
            items = items.stream().filter(i -> i.getTitle() != null && i.getTitle().contains(keyword)).collect(Collectors.toList());
        }
        return items;
    }

    @Override
    public List<PayNotifyItem> getPendingProofList(Integer shId, Long userId, String title, Date startTime, Date endTime) {
        // 对公转账待补凭证订单：payType=3（对公转账）且 payStatus IN (0 对公待审核, -3 对公审核未到账, -4 对公驳回)——
        // 用户需等待审核/转账或重新上传付款凭证，供智能体引导直达订单页
        ZPExample example = new ZPExample(TkPayNotify.class);
        ZPExample.Criteria criteria = example.createCriteria().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("payType", PayTypeEnum.OFFLINE_PAY.getPayType()).andIn("payStatus", Arrays.asList(0, -3, -4)).andGreaterThan("totalFee", 0).andEqualTo("deleted", 0);
        if (startTime != null) {
            criteria.andGreaterThanOrEqualTo("createTime", startTime);
        }
        if (endTime != null) {
            criteria.andLessThanOrEqualTo("createTime", endTime);
        }
        example.setOrderByClause("create_time desc");
        List<TkPayNotify> payNotifies = payNotifyMapper.selectByExample(example);
        if (payNotifies.isEmpty()) {
            return new ArrayList<>();
        }
        // 复用现有组装逻辑（标题/支付方式/发票等）；本接口只查对公转账且**未支付**的订单（payStatus 0/-3/-4），
        // 而发票配置只对已支付订单计算（见 setInvoiceSetting 的过滤），此处传 false 即可——传 true 也是空转
        List<PayNotifyItem> items = getPayNotifyItems(shId, payNotifies, false);
        // 关键词过滤：标题由 setTitle 从业务侧派生（tk_pay_notify 无 title 列），组装完成后再过滤（与 orderList 同口径）
        if (StringUtils.isNotBlank(title)) {
            String keyword = title.trim();
            items = items.stream().filter(i -> i.getTitle() != null && i.getTitle().contains(keyword)).collect(Collectors.toList());
        }
        return items;
    }

    @Override
    public void updateTotalFee(Integer payId, BigDecimal payment) {
        payNotifyMapper.updateTotalFee(payId, payment);
    }

    private String getInvoiceNote(TkPayNotify notify, ZpInvoiceRecord invoiceRecord, SpecialInfo specialInfo) {
        StringBuilder note = new StringBuilder();
        if (StringUtils.isNotBlank(specialInfo.getFixedNotes())) {
            note.append(specialInfo.getFixedNotes()).append("\n");
        }
        List<String> noteFields = specialInfo.getNoteFields();
        if (CollUtil.isEmpty(noteFields)) {
            return note.toString();
        }
        if (noteFields.contains("invoiceRemark")) {
            String invoiceRemark = invoiceRecord == null ? "" : invoiceRecord.getInvoiceRemark() == null ? "" : invoiceRecord.getInvoiceRemark();
            if (StringUtils.isNotBlank(invoiceRemark)) {
                note.append(invoiceRemark).append("\n");
            }
        }
        if (noteFields.contains("activityName")) {
            // 活动标题经 ActivityResourceReadSpi 获取（activity 域实现，含商会归属校验）；缺失实现时降级为空
            String activityName = null;
            try {
                ActivityResourceReadSpi activityResourceReadSpi = activityResourceReadSpiProvider.getIfAvailable();
                if (activityResourceReadSpi != null) {
                    activityName = activityResourceReadSpi.getActivityTitleByActivityId(notify.getShId(), Integer.valueOf(notify.getOrderSn()));
                }
            } catch (NumberFormatException ignored) {
            }
            if (StringUtils.isNotBlank(activityName)) {
                note.append(activityName).append("\n");
            }
        }
        if (noteFields.contains("participantName")) {
            // 开票备注走发票口径：报名类会排除已退款/退款中参会人，列表导出仍用 getPaySubjectInfoByIds
            PaySubjectInfo subjectInfo = null;
            for (PaySubjectResolver resolver : paySubjectResolvers) {
                Map<Integer, PaySubjectInfo> infoMap = resolver.getInvoicePaySubjectInfoByIds(Collections.singletonList(notify.getId()), notify.getShId());
                if (infoMap != null && infoMap.containsKey(notify.getId())) {
                    subjectInfo = infoMap.get(notify.getId());
                    break;
                }
            }
            if (subjectInfo != null && StringUtils.isNotBlank(subjectInfo.getPaySubject())) {
                note.append(subjectInfo.getPaySubject()).append("\n");
            }
        }
        if (noteFields.contains("branchId")) {
            // 分会名经 ChamberBranchReadSpi 获取
            ChamberBranchBo branch = chamberBranchReadSpi.getById(notify.getBranchId());
            note.append(branch == null ? "" : branch.getBranchName()).append("\n");
        }
        if (noteFields.contains("buyerName")) {
            note.append(invoiceRecord == null || invoiceRecord.getContactUser() == null ? "" : invoiceRecord.getContactUser()).append("\n");
        }
        if (noteFields.contains("sellerAddr")) {
            note.append("销方地址: ").append(specialInfo.getSellerAddr()).append("   ");
        }
        if (noteFields.contains("sellerPhone")) {
            note.append("销方电话: ").append(specialInfo.getSellerPhone()).append("\n");
        }
        if (noteFields.contains("sellerBank")) {
            note.append("销方开户行: ").append(specialInfo.getSellerBank()).append("   ");
        }
        if (noteFields.contains("sellerBankNo")) {
            note.append("开户行账户: ").append(specialInfo.getSellerBankNo()).append("\n");
        }
        return note.toString();
    }
}
