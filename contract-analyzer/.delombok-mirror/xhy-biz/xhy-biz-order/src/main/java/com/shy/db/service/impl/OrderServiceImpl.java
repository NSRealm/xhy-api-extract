package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.ChamberOrderDto;
import com.shy.common.dto.SmsRechargeInfo;
import com.shy.common.enums.Constants;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.TkSmsRechargeMapper;
import com.shy.db.dao.XhyChamberOrderMapper;
import com.shy.db.dto.ServiceOrderItemExportDto;
import com.shy.db.dto.SmsStatisticsDto;
import com.shy.db.eleInvoice.dto.SpecialInfo;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.eleInvoice.support.XhyEleInvoiceInfoArInvoiceFill;
import com.shy.db.eleInvoice.dto.pst.InvoiceGoodsInfo;
import com.shy.db.entity.*;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.UserBo;
import com.shy.db.enums.*;
import com.shy.db.order.event.SslConfigAfterPaidEvent;
import com.shy.db.spi.chamber.ChamberProductChargeSpi;
import com.shy.db.spi.chamber.ChamberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.user.UserPoolSpi;
import com.shy.db.service.*;
import com.shy.db.service.support.OrderWriteSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ChamberOrderRespVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/28
 */
@Service
public class OrderServiceImpl implements OrderService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OrderServiceImpl.class);
    /**
     * SSL 证书订单类型（GoodsEnum.type=5）：该列表按购买时间（系统 pay_time）倒序
     */
    private static final Integer SSL_ORDER_TYPE = GoodsEnum.SSL_DV.getType();
    @Autowired
    private XhyChamberOrderMapper orderMapper;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Resource
    private UserPoolSpi userPoolSpi;
    @Resource
    private EleInvoiceService eleInvoiceService;
    @Resource
    private InvoiceService invoiceService;
    // 订单更新下沉后的支撑类（本类转发调用；InvoiceServiceImpl 也依赖它，用于断开两者互注，见 #4049 环4）
    @Resource
    private OrderWriteSupport orderWriteSupport;
    @Resource
    private OrderItemService orderItemService;
    @Autowired
    private ChamberReadSpi chamberReadSpi;
    @Autowired
    private ChamberProductChargeSpi chamberProductChargeSpi;
    /**
     * 发布域内事件（提交后异步副作用交给 SslConfigAfterPaidListener 处理）
     */
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private TkSmsRechargeMapper smsRechargeMapper;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public XhyChamberOrder getById(Integer id) {
        return orderMapper.selectByPrimaryKey(id);
    }

    @Override
    public XhyChamberOrder getByOrderSn(String orderSn) {
        ZPExample example = new ZPExample(XhyChamberOrder.class);
        example.or().andEqualTo("orderSn", orderSn);
        return orderMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyChamberOrder getBySslXinOrderId(String sslXinOrderId) {
        if (StringUtils.isBlank(sslXinOrderId)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyChamberOrder.class);
        example.or().andEqualTo("sslXinOrderId", sslXinOrderId.trim()).andEqualTo("deleted", 0);
        return orderMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyChamberOrder getByCertId(String certId) {
        if (StringUtils.isBlank(certId)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyChamberOrder.class);
        example.or().andEqualTo("certId", certId.trim()).andEqualTo("deleted", 0);
        return orderMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updateOrder(XhyChamberOrder order, boolean isPaid) {
        // 实现已下沉到 OrderWriteSupport（只依赖 orderMapper），此处保留对外方法做转发：
        // InvoiceServiceImpl 改为直接依赖支撑类，从而断开 OrderService ⇄ InvoiceService 循环依赖（#4049 环4）
        orderWriteSupport.updateOrder(order, isPaid);
    }

    @Override
    public void insertOrder(XhyChamberOrder order) {
        orderMapper.insertSelective(order);
    }

    @Override
    public Map<String, Object> getList(Integer shId, Integer orderType, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyChamberOrder> list = orderMapper.getList(shId, orderType);
        setGoodsInfo(list);
        setUserInfo(list);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    private void setUserInfo(List<XhyChamberOrder> list) {
        List<Long> userIds = list.stream().map(XhyChamberOrder::getAdminId).collect(Collectors.toList());
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        list.forEach(e -> {
            if (userMap.containsKey(e.getAdminId())) {
                e.setAdminName(userMap.get(e.getAdminId()).getUsername());
                e.setAdminMobile(userMap.get(e.getAdminId()).getMobile());
            }
        });
    }

    private void setGoodsInfo(List<XhyChamberOrder> list) {
        if (CollUtil.isEmpty(list)) return;
        List<Integer> orderIds = list.stream().map(XhyChamberOrder::getId).collect(Collectors.toList());
        Map<Integer, List<XhyChamberOrderItem>> orderItemsMap = orderItemService.listByOrderIds(orderIds).stream().collect(Collectors.groupingBy(XhyChamberOrderItem::getOrderId));
        list.forEach(e -> {
            List<XhyChamberOrderItem> items = orderItemsMap.getOrDefault(e.getId(), Collections.emptyList());
            if (CollUtil.isNotEmpty(items)) {
                String names = items.stream().map(it -> it.getGoodsName() != null ? it.getGoodsName() : GoodsEnum.getGoodsInfoWithNoException(it.getGoodsId()) != null ? GoodsEnum.getGoodsInfoWithNoException(it.getGoodsId()).getGoodsName() : "").filter(StrUtil::isNotBlank).distinct().collect(Collectors.joining("、"));
                e.setGoodsName(StrUtil.isNotBlank(names) ? names : null);
            }
        });
    }

    /**
     * 获取协会缴费列表 带发票信息
     * @param page
     * @param size
     * @return
     */
    @Override
    public List<ChamberOrderRespVo> getOrderListWithInvoice(Integer page, Integer size, Integer orderType, Integer payStatus, Integer purchaseType, String chamberName, String startTime, String endTime, String payStartTime, String payEndTime, Long adminId, Long salesOwnerUserId, Boolean onlyInvalid, Integer sslConfigStatus) {
        List<Integer> orderTypes = orderType == null ? null : Collections.singletonList(orderType);
        return getOrderListWithInvoice(page, size, orderTypes, payStatus, purchaseType, chamberName, startTime, endTime, payStartTime, payEndTime, adminId, salesOwnerUserId, onlyInvalid, sslConfigStatus);
    }

    @Override
    public List<ChamberOrderRespVo> getOrderListWithInvoice(Integer page, Integer size, List<Integer> orderTypes, Integer payStatus, Integer purchaseType, String chamberName, String startTime, String endTime, String payStartTime, String payEndTime, Long adminId, Long salesOwnerUserId, Boolean onlyInvalid, Integer sslConfigStatus) {
        List<Integer> goodsIds = resolveGoodsIdsByTypes(orderTypes);
        if (orderTypes != null && CollUtil.isEmpty(goodsIds)) {
            return Collections.emptyList();
        }
        // 通用列表固定按创建时间倒序（与改动前一致），排序不受入参影响
        PageHelper.startPage(page, size);
        List<ChamberOrderRespVo> list = orderMapper.getOrderListWithInvoice(goodsIds, payStatus, purchaseType, chamberName, startTime, endTime, payStartTime, payEndTime, adminId, salesOwnerUserId, onlyInvalid, false, sslConfigStatus);
        // 当前页批量补齐原始数量单位，避免每张订单单独查明细。
        fillOrderContents(list);
        //根据订单类型补充开票信息
        setInvoiceInfo(list);
        return list;
    }

    @Override
    public List<ChamberOrderRespVo> getSslOrderListWithInvoice(Integer page, Integer size, Integer payStatus, Integer sslConfigStatus, Long adminId, Long salesOwnerUserId) {
        List<Integer> goodsIds = resolveGoodsIdsByTypes(Collections.singletonList(SSL_ORDER_TYPE));
        PageHelper.startPage(page, size);
        // 排序由后端固定：SSL 证书列表按购买时间（系统 pay_time）倒序
        List<ChamberOrderRespVo> list = orderMapper.getOrderListWithInvoice(goodsIds, payStatus, null, null, null, null, null, null, adminId, salesOwnerUserId, null, true, sslConfigStatus);
        fillOrderContents(list);
        setInvoiceInfo(list);
        return list;
    }

    private void fillOrderContents(List<ChamberOrderRespVo> orders) {
        if (CollUtil.isEmpty(orders)) return;
        List<Integer> ids = orders.stream().map(ChamberOrderRespVo::getId).collect(Collectors.toList());
        Map<Integer, List<XhyChamberOrderItem>> byOrder = orderItemService.listByOrderIds(ids).stream().collect(Collectors.groupingBy(XhyChamberOrderItem::getOrderId));
        for (ChamberOrderRespVo order : orders) {
            List<XhyChamberOrderItem> items = byOrder.get(order.getId());
            if (CollUtil.isEmpty(items)) continue;
            order.setOrderContent(items.stream().map(item -> {
                GoodsEnum goods = GoodsEnum.getGoodsInfoWithNoException(item.getGoodsId());
                BigDecimal quantity = item.getPurchaseQuantity() != null ? item.getPurchaseQuantity() : defaultOrderItemBuyNum(item.getBuyNum());
                String unit = StrUtil.isNotBlank(item.getPurchaseUnit()) ? item.getPurchaseUnit() : goods == null ? "" : goods.getGoodsUnit();
                return StrUtil.blankToDefault(item.getGoodsName(), goods == null ? "商品" : goods.getGoodsName()) + " × " + quantity.stripTrailingZeros().toPlainString() + " " + unit;
            }).collect(Collectors.joining("，")));
        }
    }

    @Override
    public java.math.BigDecimal sumOrderTotalFee(Integer orderType, Integer payStatus, Integer purchaseType, String chamberName, String startTime, String endTime, String payStartTime, String payEndTime, Long adminId, Long salesOwnerUserId, Boolean onlyInvalid, Integer sslConfigStatus) {
        List<Integer> orderTypes = orderType == null ? null : Collections.singletonList(orderType);
        return sumOrderTotalFee(orderTypes, payStatus, purchaseType, chamberName, startTime, endTime, payStartTime, payEndTime, adminId, salesOwnerUserId, onlyInvalid, sslConfigStatus);
    }

    @Override
    public java.math.BigDecimal sumOrderTotalFee(List<Integer> orderTypes, Integer payStatus, Integer purchaseType, String chamberName, String startTime, String endTime, String payStartTime, String payEndTime, Long adminId, Long salesOwnerUserId, Boolean onlyInvalid, Integer sslConfigStatus) {
        List<Integer> goodsIds = resolveGoodsIdsByTypes(orderTypes);
        if (orderTypes != null && CollUtil.isEmpty(goodsIds)) {
            return java.math.BigDecimal.ZERO;
        }
        java.math.BigDecimal sum = orderMapper.sumOrderTotalFee(goodsIds, payStatus, purchaseType, chamberName, startTime, endTime, payStartTime, payEndTime, adminId, salesOwnerUserId, onlyInvalid, sslConfigStatus);
        return sum != null ? sum : java.math.BigDecimal.ZERO;
    }

    @Override
    public Boolean updateFinanceInfo(Integer orderId, String payTime, Integer payee) {
        XhyChamberOrder order = getById(orderId);
        AssertUtils.error(order == null, "订单不存在！");
        AssertUtils.error(payee != null && !PayeeEnum.isValidCode(payee), "收款方取值无效！");
        Date payTimeManual = null;
        if (StrUtil.isNotBlank(payTime)) {
            try {
                payTimeManual = DateUtil.parseDate(payTime.trim());
            } catch (Exception e) {
                throw new ValidateException("支付时间格式不正确，应为 yyyy-MM-dd！");
            }
            AssertUtils.error(payTimeManual == null, "支付时间格式不正确，应为 yyyy-MM-dd！");
        }
        // 两列整行覆盖：空值即清空，不能走 updateByPrimaryKeySelective（null 会被跳过）
        int updated = orderMapper.updateFinanceInfo(orderId, payTimeManual, payee);
        AssertUtils.error(updated == 0, "订单不存在！");
        return true;
    }

    @Override
    public List<ServiceOrderItemExportDto> exportServiceOrderItems(Integer orderType, Integer payStatus, Integer purchaseType, String chamberName, String startTime, String endTime, String payStartTime, String payEndTime, Long adminId, Long salesOwnerUserId, Boolean onlyInvalid) {
        List<Integer> orderTypes = orderType == null ? null : Collections.singletonList(orderType);
        List<Integer> goodsIds = resolveGoodsIdsByTypes(orderTypes);
        if (orderTypes != null && CollUtil.isEmpty(goodsIds)) {
            return Collections.emptyList();
        }
        PageHelper.startPage(1, 10000);
        List<ChamberOrderRespVo> orders = orderMapper.getOrderListWithInvoice(goodsIds, payStatus, purchaseType, chamberName, startTime, endTime, payStartTime, payEndTime, adminId, salesOwnerUserId, onlyInvalid, false, null);
        setInvoiceInfo(orders);
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        List<Integer> orderIds = orders.stream().map(ChamberOrderRespVo::getId).collect(Collectors.toList());
        List<XhyChamberOrderItem> allItems = orderItemService.listByOrderIds(orderIds);
        Map<Integer, List<XhyChamberOrderItem>> itemsByOrder = allItems.stream().collect(Collectors.groupingBy(XhyChamberOrderItem::getOrderId));
        Map<Integer, String> shIdToSaleName = buildShIdToAssignedSaleNameMap(orders);
        List<ServiceOrderItemExportDto> result = new ArrayList<>();
        for (ChamberOrderRespVo order : orders) {
            List<XhyChamberOrderItem> items = itemsByOrder.getOrDefault(order.getId(), Collections.emptyList());
            if (CollUtil.isEmpty(items)) {
                ServiceOrderItemExportDto dto = buildExportDto(order, null, shIdToSaleName);
                if (dto != null) result.add(dto);
            } else {
                for (XhyChamberOrderItem item : items) {
                    ServiceOrderItemExportDto dto = buildExportDto(order, item, shIdToSaleName);
                    if (dto != null) result.add(dto);
                }
            }
        }
        return result;
    }

    @Override
    public Map<String, Object> getSmSRechargeList(Integer shId, Integer page, Integer limit) {
        Integer totalMoney = smsRechargeMapper.selectAllMoneyByShId(shId);
        PageHelper.startPage(page, limit);
        List<TkSmsRecharge> list = selectRechargeListByShId(shId);
        if (null == list) {
            return null;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("totalMoney", totalMoney);
        return map;
    }

    /**
     * 根据shId查询充值记录
     * @param shId
     * @return
     */
    private List<TkSmsRecharge> selectRechargeListByShId(int shId) {
        ZPExample example = new ZPExample(TkSmsRecharge.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return smsRechargeMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getSmSRechargeList4Super(Integer page, Integer limit, Long saleId, String month) {
        //获取所有充值总金额、短信总条数
        SmsStatisticsDto statisticsDto = smsRechargeMapper.statisticsSms(saleId, month);
        //开启分页
        PageHelper.startPage(page, limit);
        //分页查询所有充值记录
        List<SmsRechargeInfo> list = smsRechargeMapper.selectRechargeInfoList(saleId, month);
        //根据订单类型补充开票信息
        for (SmsRechargeInfo info : list) {
            //商品开票类型
            String goodsId = info.getGoodsId();
            if (StrUtil.isNotBlank(goodsId)) {
                String goodId = goodsId.split(",")[0];
                GoodsEnum goodsInfo = GoodsEnum.getGoodsInfoWithNoException(Integer.valueOf(goodId));
                if (goodsInfo != null) {
                    info.setTaxCode(goodsInfo.getTaxCode());
                    info.setTaxCodeName(goodsInfo.getTaxGoodName());
                }
            }
            //是否需要开票
            if (info.getNeedInvoice() != null && !info.getNeedInvoice()) {
                info.setInvoiceStatus(InvoiceStatusEnum.NO_NEED.getInvoiceStatus());
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("totalMoney", statisticsDto.getTotalMoney());
        map.put("totalCount", statisticsDto.getTotalCount());
        return map;
    }

    /**
     * 产品类型（GoodsEnum.type）转为对应 goodsId 列表，用于按订单明细筛选。
     * orderTypes 为空表示不按类型过滤。
     */
    private List<Integer> resolveGoodsIdsByTypes(List<Integer> orderTypes) {
        if (orderTypes == null) {
            return null;
        }
        List<Integer> goodsIds = new ArrayList<>();
        for (Integer orderType : orderTypes) {
            if (orderType == null) {
                continue;
            }
            GoodsEnum.getByType(orderType).stream().map(GoodsEnum.GoodsInfo::getGoodsId).forEach(goodsIds::add);
        }
        return goodsIds;
    }

    /**
     * 协会 shId -> 分配销售名称（zp_chamber.sale_id -> xhy_user.username）
     */
    private Map<Integer, String> buildShIdToAssignedSaleNameMap(List<ChamberOrderRespVo> orders) {
        List<Integer> shIds = orders.stream().map(ChamberOrderRespVo::getShId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(shIds)) {
            return Collections.emptyMap();
        }
        Map<Integer, ChamberBo> chamberMap = chamberReadSpi.getByIds(shIds);
        Set<Long> saleIds = chamberMap.values().stream().map(ChamberBo::getSaleId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, UserBo> saleUserMap = CollUtil.isEmpty(saleIds) ? Collections.emptyMap() : memberUserSpi.getByIds(new ArrayList<>(saleIds));
        Map<Integer, String> result = new HashMap<>(chamberMap.size());
        for (Integer shId : shIds) {
            ChamberBo ch = chamberMap.get(shId);
            if (ch == null || ch.getSaleId() == null) {
                result.put(shId, "-");
                continue;
            }
            UserBo saleUser = saleUserMap.get(ch.getSaleId());
            String name = saleUser != null && StrUtil.isNotBlank(saleUser.getUsername()) ? saleUser.getUsername() : "-";
            result.put(shId, name);
        }
        return result;
    }

    private ServiceOrderItemExportDto buildExportDto(ChamberOrderRespVo order, XhyChamberOrderItem item, Map<Integer, String> shIdToSaleName) {
        ServiceOrderItemExportDto dto = new ServiceOrderItemExportDto();
        dto.setCreateTime(order.getCreateTime());
        dto.setChamberName(order.getChamberName());
        dto.setAssignedSaleName(order.getShId() != null && shIdToSaleName != null ? shIdToSaleName.getOrDefault(order.getShId(), "-") : "-");
        dto.setPurchaseTypeText(order.getPurchaseType() != null && order.getPurchaseType() == 1 ? "新购" : order.getPurchaseType() != null && order.getPurchaseType() == 2 ? "续费" : "-");
        dto.setPayNo(order.getPayNo());
        dto.setOptUser(order.getOptUserName() != null ? (order.getOptUserName() + (order.getOptUserMobile() != null ? " " + order.getOptUserMobile() : "")) : "-");
        Integer invoiceCompanyId = order.getInvoiceCompanyId();
        dto.setInvoiceCompanyText(invoiceCompanyId == null ? "-" : invoiceCompanyId == 0 ? "上海公司" : invoiceCompanyId == -1 ? "武汉公司" : invoiceCompanyId == -2 ? "成都公司" : "-");
        dto.setSpecialTicketText(order.getSpecialTicket() != null && order.getSpecialTicket() ? "专票" : "普票");
        dto.setPayStatusText(order.getPayStatus() != null && order.getPayStatus() == 1 ? "已支付" : order.getPayStatus() != null && order.getPayStatus() == 0 ? "待支付" : "-");
        dto.setPayTimeManualText(order.getPayTimeManual() != null ? DateUtil.format(order.getPayTimeManual(), "yyyy-MM-dd") : "");
        String payeeDesc = PayeeEnum.getDescByCode(order.getPayee());
        dto.setPayeeText(StrUtil.isNotBlank(payeeDesc) ? payeeDesc : "-");
        dto.setInvoiceStatusText(formatInvoiceStatus(order.getInvoiceStatus()));
        dto.setNote(order.getNote());
        if (item != null) {
            dto.setGoodsName(item.getGoodsName());
            // 原始数量和单位必须一起使用，不能把折年数量配月单位、年化单价配月数量。
            boolean hasSnapshot = item.getPurchaseQuantity() != null && item.getPurchaseQuantity().signum() > 0 && StrUtil.isNotBlank(item.getPurchaseUnit());
            BigDecimal quantity = hasSnapshot ? item.getPurchaseQuantity() : item.getBuyNum();
            GoodsEnum goods = GoodsEnum.getGoodsInfoWithNoException(item.getGoodsId());
            dto.setBuyNum(quantity);
            dto.setBuyUnit(hasSnapshot ? item.getPurchaseUnit() : goods == null ? "-" : goods.getGoodsUnit());
            dto.setGoodsPrice(hasSnapshot && item.getTotalFee() != null ? item.getTotalFee().divide(quantity, 2, RoundingMode.HALF_EVEN) : item.getGoodsPrice());
            // 导出只换显示量纲，确认行金额始终不变，不用显示单价反推金额。
            dto.setTotalFee(item.getTotalFee());
        } else {
            dto.setGoodsName(order.getOrderContent());
            dto.setBuyNum(BigDecimal.ONE);
            // 无购买明细的整单兜底无法确定商品量纲，不猜测为年或月。
            dto.setBuyUnit("-");
            dto.setGoodsPrice(order.getTotalFee());
            dto.setTotalFee(order.getTotalFee());
        }
        return dto;
    }

    private String formatInvoiceStatus(Integer status) {
        if (status == null) return "-";
        if (status == -1) return "无需开票";
        if (status == 0) return "待开票";
        if (status == 1) return "已开票";
        if (status == 2) return "补开发票";
        return String.valueOf(status);
    }

    /**
     * 根据订单类型补充开票信息
     * @param list
     */
    private void setInvoiceInfo(List<ChamberOrderRespVo> list) {
        for (ChamberOrderRespVo respVo : list) {
            //商品开票类型
            String goodsId = respVo.getGoodsId();
            if (StrUtil.isNotBlank(goodsId)) {
                String goodId = goodsId.split(",")[0];
                GoodsEnum goodsInfo = GoodsEnum.getGoodsInfoWithNoException(Integer.valueOf(goodId));
                if (goodsInfo != null) {
                    respVo.setTaxCode(goodsInfo.getTaxCode());
                    respVo.setTaxCodeName(goodsInfo.getTaxGoodName());
                    respVo.setGoodsName(goodsInfo.getGoodsName());
                }
            }
            //是否需要开票
            if (!respVo.getNeedInvoice()) {
                respVo.setInvoiceStatus(InvoiceStatusEnum.NO_NEED.getInvoiceStatus());
            }
        }
    }

    /**
     * 获取最后一条开票信息
     * @param shId 开票的协会id
     * @return
     */
    @Override
    public ZpInvoiceRecord getLastInvoiceInfo(Integer shId) {
        return orderMapper.getLastInvoiceInfo(shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArInvoicePreReceiveDto autoInvoiceData(Integer orderId, Integer shId) {
        XhyChamberOrder order = getById(orderId);
        if (order == null || order.getTotalFee() == null || order.getTotalFee().compareTo(BigDecimal.ZERO) == 0 || !order.getNeedInvoice()) {
            throw new ValidateException("当前订单无需开票！");
        }
        XhyCompanyEnum companyEnum = XhyCompanyEnum.getById(shId);
        // 脏 shId（如已下线的主体）直接给业务提示，避免下面 initInvoiceRecord 空指针
        AssertUtils.error(companyEnum == null, "开票公司不存在，请检查提交信息！");
        //线上付款可能没有发票信息，先初始化发票信息
        ZpInvoiceRecord invoiceRecord;
        if (order.getInvoiceRecordId() == null) {
            invoiceRecord = initInvoiceRecord(order, null, companyEnum);
        } else {
            invoiceRecord = invoiceService.getById(order.getInvoiceRecordId());
        }
        XhyEleInvoiceInfo eleInvoiceInfo = eleInvoiceService.getByShId(shId);
        //没有自动开票
        if (eleInvoiceInfo == null || eleInvoiceInfo.getOpenOn() == 0) {
            throw new ValidateException("请联系系统管理员开启自动开票功能！");
        }
        SpecialInfo specialInfo = eleInvoiceInfo.getSpecialInfo();
        if (specialInfo == null) {
            throw new ValidateException("请联系系统管理员完善自动开票配置！");
        }
        return assembleAutoInvoiceData(order, eleInvoiceInfo, specialInfo, invoiceRecord);
    }

    /**
     * 根据订单信息初始化发票信息
     *
     * @param order
     * @param orderDto
     * @param companyEnum
     * @return
     */
    private ZpInvoiceRecord initInvoiceRecord(XhyChamberOrder order, ChamberOrderDto orderDto, XhyCompanyEnum companyEnum) {
        ZpInvoiceRecord record = new ZpInvoiceRecord();
        Integer goodsIdForName = null;
        if (order.getId() != null) {
            List<XhyChamberOrderItem> items = orderItemService.listByOrderId(order.getId());
            if (CollUtil.isNotEmpty(items)) {
                goodsIdForName = items.get(0).getGoodsId();
            }
        } else if (orderDto != null && CollUtil.isNotEmpty(orderDto.getGoodsId())) {
            goodsIdForName = orderDto.getGoodsId().get(0);
        }
        if (goodsIdForName != null) {
            GoodsEnum goodsEnum = GoodsEnum.getGoodsInfoWithNoException(goodsIdForName);
            if (goodsEnum != null) {
                record.setGoodsName(goodsEnum.getTaxGoodName());
            }
        }
        record.setId(SequenceUtils.getLongSequence());
        record.setShId(companyEnum.getId());
        record.setType((byte) 2);
        record.setInvoiceValue(order.getTotalFee().setScale(2, RoundingMode.HALF_EVEN));
        record.setStatus(InvoiceStatusEnum.TODO.getInvoiceStatus());
        //设置开票对象
        record.setInvoicingTo(InvoiceToEnum.ASSOCIATION.getKey());
        //取上一次提交发票记录 填充税号、发票抬头、注册地址、邮箱、手机号、开户行、银行账号
        buildInvoiceByLast(order.getShId(), record);
        //以前端传入为准
        if (orderDto != null) {
            record.setInvoiceHeader(orderDto.getInvoiceHeader());
            record.setTaxNumber(orderDto.getTaxNumber());
            record.setInvoiceRemark(orderDto.getInvoiceRemark());
            record.setMailAddress(orderDto.getMailAddress());
        }
        //保存发票记录对象
        invoiceService.addRecord(record);
        //更新订单信息
        order.setInvoiceRecordId(record.getId());
        if (order.getId() != null) {
            updateOrder(order, false);
        }
        return record;
    }

    /**
     * 取上一次提交发票记录 填充税号、发票抬头、注册地址、邮箱、手机号、开户行、银行账号
     * @param orderShId
     * @param record
     * @return
     */
    @Override
    public void buildInvoiceByLast(Integer orderShId, ZpInvoiceRecord record) {
        ZpInvoiceRecord lastInvoiceInfo = getLastInvoiceInfo(orderShId);
        if (lastInvoiceInfo != null) {
            record.setTaxNumber(lastInvoiceInfo.getTaxNumber());
            record.setInvoiceHeader(lastInvoiceInfo.getInvoiceHeader());
            record.setRegisterPlace(lastInvoiceInfo.getRegisterPlace());
            record.setMailAddress(lastInvoiceInfo.getMailAddress());
            record.setEmail(lastInvoiceInfo.getEmail());
            record.setBank(lastInvoiceInfo.getBank());
            record.setBankAccount(lastInvoiceInfo.getBankAccount());
            record.setContactMobile(lastInvoiceInfo.getContactMobile());
            record.setContactUser(lastInvoiceInfo.getContactUser());
            record.setCompanyPhone(lastInvoiceInfo.getCompanyPhone());
        }
    }

    private ArInvoicePreReceiveDto assembleAutoInvoiceData(XhyChamberOrder order, XhyEleInvoiceInfo eleInvoiceInfo, SpecialInfo specialInfo, ZpInvoiceRecord invoiceRecord) {
        if (invoiceRecord == null) {
            invoiceRecord = new ZpInvoiceRecord();
        }
        ArInvoicePreReceiveDto arInvoicePreReceiveDto = new ArInvoicePreReceiveDto();
        arInvoicePreReceiveDto.setBillNumber(order.getPayNo());
        XhyEleInvoiceInfoArInvoiceFill.apply(arInvoicePreReceiveDto, eleInvoiceInfo);
        invoiceRecord.buildAutoInvoiceInfo(arInvoicePreReceiveDto);
        setGoodsInfo(order, specialInfo, arInvoicePreReceiveDto);
        return arInvoicePreReceiveDto;
    }

    @Override
    public void checkInvoiceAmounts(Integer invoiceCompanyId, ArInvoicePreReceiveDto invoice) {
        AssertUtils.error(invoice == null || StrUtil.isBlank(invoice.getBillNumber()), "开票订单号不能为空！");
        XhyChamberOrder order = getByPayNo(invoice.getBillNumber());
        AssertUtils.error(order == null || Integer.valueOf(1).equals(order.getDeleted()), "订单不存在！");
        AssertUtils.error(order.getTotalFee() == null || order.getTotalFee().signum() <= 0, "当前订单无需开票！");
        AssertUtils.error(CollUtil.isEmpty(invoice.getArInvoiceDetails()), "开票明细不能为空！");
        XhyEleInvoiceInfo config = eleInvoiceService.getByShId(invoiceCompanyId);
        AssertUtils.error(config == null || config.getSpecialInfo() == null || config.getSpecialInfo().getTaxRate() == null, "自动开票税率配置缺失！");
        BigDecimal configuredRate = config.getSpecialInfo().getTaxRate().divide(BigDecimal.valueOf(100));
        AssertUtils.error(configuredRate.signum() < 0 || configuredRate.compareTo(BigDecimal.ONE) > 0, "自动开票税率配置无效！");
        BigDecimal grossTotal = BigDecimal.ZERO;
        for (InvoiceGoodsInfo line : invoice.getArInvoiceDetails()) {
            AssertUtils.error(line == null, "开票明细不能为空！");
            AssertUtils.error(line.getGoodsNum() == null || line.getGoodsNum() <= 0, "开票数量必须为正整数！");
            AssertUtils.error(StrUtil.isBlank(line.getGoodsUnit()) || line.getGoodsUnit().length() > 20, "请填写有效的开票单位！");
            AssertUtils.error(line.getTaxRate() == null || line.getTaxRate().compareTo(configuredRate) != 0, "开票税率与当前开票主体配置不一致，请重新核对！");
            checkInvoiceMoney(line.getGoodsSum(), "含税金额");
            AssertUtils.error(line.getGoodsSum().signum() == 0, "开票明细含税金额必须大于0！");
            checkInvoiceMoney(line.getGoodsCost(), "不含税金额");
            checkInvoiceMoney(line.getGoodsVat(), "税额");
            AssertUtils.error(line.getGoodsCost().add(line.getGoodsVat()).compareTo(line.getGoodsSum()) != 0, "开票明细不含税金额与税额之和不等于含税金额！");
            // 以最终票面行为拆税单位，拒绝陈旧税额，避免顶部与提交分别计算。
            BigDecimal vat = line.getGoodsSum().multiply(configuredRate).divide(BigDecimal.ONE.add(configuredRate), 2, RoundingMode.HALF_EVEN);
            AssertUtils.error(vat.compareTo(line.getGoodsVat()) != 0, "开票税额与金额不一致，请重新计算后提交！");
            BigDecimal quantity = BigDecimal.valueOf(line.getGoodsNum());
            // 财务仍可编辑行项目；价格由已校验金额派生，补齐诺诺使用的含税单价。
            line.setGoodsPrice(line.getGoodsCost().divide(quantity, 8, RoundingMode.HALF_EVEN));
            line.setGoodsPriceWithTax(line.getGoodsSum().divide(quantity, 8, RoundingMode.HALF_EVEN));
            grossTotal = grossTotal.add(line.getGoodsSum());
        }
        AssertUtils.error(grossTotal.compareTo(order.getTotalFee()) != 0, "开票含税总金额与订单金额不一致，请核对订单后重新提交！");
        checkMonthInvoicePeriod(order, config.getSpecialInfo(), invoice);
    }

    /**
     * 仅保护新增月系统费的周期事实，名称编辑不作为匹配依据，旧年/增值编辑规则不扩大收紧。
     */
    private void checkMonthInvoicePeriod(XhyChamberOrder order, SpecialInfo specialInfo, ArInvoicePreReceiveDto invoice) {
        List<XhyChamberOrderItem> items = orderItemService.listByOrderId(order.getId());
        boolean hasMonthSystemItem = items.stream().anyMatch(item -> isMonthPurchase(item) && (PRODUCT_CHARGE_GOODS_IDS.contains(item.getGoodsId()) || GoodsEnum.FUNCTION_PLUGIN.getGoodsId().equals(item.getGoodsId())));
        if (!hasMonthSystemItem) return;
        // 本地组装预期行，不调用会建草稿的 autoInvoiceData，也不访问三方。
        ArInvoicePreReceiveDto expected = new ArInvoicePreReceiveDto();
        expected.setBillNumber(invoice.getBillNumber());
        setGoodsInfo(order, specialInfo, expected);
        String systemCode = GoodsEnum.PRODUCT_CHARGE_NORMAL.getTaxCode();
        List<InvoiceGoodsInfo> expectedSystem = expected.getArInvoiceDetails().stream().filter(line -> systemCode.equals(line.getTaxTaxonomyCode())).collect(Collectors.toList());
        List<InvoiceGoodsInfo> submittedSystem = invoice.getArInvoiceDetails().stream().filter(line -> systemCode.equals(line.getTaxTaxonomyCode())).collect(Collectors.toList());
        AssertUtils.error(submittedSystem.size() != expectedSystem.size(), "月服务费开票项目必须按原项目合并，不可拆分或删除！");
        if (expectedSystem.isEmpty()) return;
        InvoiceGoodsInfo target = expectedSystem.get(0);
        InvoiceGoodsInfo submitted = submittedSystem.get(0);
        AssertUtils.error(target.getGoodsSum().compareTo(submitted.getGoodsSum()) != 0, "月服务费开票金额与订单项目金额不一致！");
        BigDecimal targetMonths = invoicePeriodMonths(target);
        BigDecimal submittedMonths = invoicePeriodMonths(submitted);
        AssertUtils.error(targetMonths == null || submittedMonths == null || targetMonths.compareTo(submittedMonths) != 0, "月服务费开票数量与单位不对应订单购买周期！");
    }

    private BigDecimal invoicePeriodMonths(InvoiceGoodsInfo line) {
        if ("月".equals(line.getGoodsUnit())) return BigDecimal.valueOf(line.getGoodsNum());
        if ("年".equals(line.getGoodsUnit())) return BigDecimal.valueOf(line.getGoodsNum()).multiply(BigDecimal.valueOf(12));
        return null;
    }

    private void checkInvoiceMoney(BigDecimal amount, String label) {
        AssertUtils.error(amount == null || amount.signum() < 0 || amount.stripTrailingZeros().scale() > 2 || amount.compareTo(new BigDecimal("99999999.99")) > 0, label + "必须为不超过两位小数的有效金额！");
    }

    /**
     * 产品缴费 goodsId(610/620/630)，协会易系统服务费数量优先以此为准
     */
    private static final Set<Integer> PRODUCT_CHARGE_GOODS_IDS = new HashSet<>(Arrays.asList(GoodsEnum.PRODUCT_CHARGE_NORMAL.getGoodsId(), GoodsEnum.PRODUCT_CHARGE_PREMIUM.getGoodsId(), GoodsEnum.PRODUCT_CHARGE_ULTIMATE.getGoodsId()));

    /**
     * 用精确月量纲比较周期；老单仍以旧年数量参与比较，不反推录入单位。
     */
    private static BigDecimal purchaseDurationMonths(XhyChamberOrderItem item) {
        BigDecimal quantity = item.getPurchaseQuantity();
        if (quantity != null && quantity.signum() > 0 && "月".equals(item.getPurchaseUnit())) {
            return quantity;
        }
        if (quantity != null && quantity.signum() > 0 && "年".equals(item.getPurchaseUnit())) {
            return quantity.multiply(BigDecimal.valueOf(12));
        }
        return defaultOrderItemBuyNum(item.getBuyNum()).multiply(BigDecimal.valueOf(12));
    }

    private static boolean isMonthPurchase(XhyChamberOrderItem item) {
        return "月".equals(item.getPurchaseUnit()) && item.getPurchaseQuantity() != null && item.getPurchaseQuantity().signum() > 0;
    }

    /**
     * 同周期时保留原明细顺序，确保数量和单位从同一个主项取得。
     */
    private XhyChamberOrderItem primaryInvoiceItem(List<XhyChamberOrderItem> items) {
        XhyChamberOrderItem selected = null;
        for (XhyChamberOrderItem item : items) {
            if (PRODUCT_CHARGE_GOODS_IDS.contains(item.getGoodsId()) && (selected == null || purchaseDurationMonths(item).compareTo(purchaseDurationMonths(selected)) > 0)) {
                selected = item;
            }
        }
        if (selected != null) return selected;
        // 无 SaaS 时只适配明确的月插件，不改变纯年插件历史默认数量 1。
        for (XhyChamberOrderItem item : items) {
            if (GoodsEnum.FUNCTION_PLUGIN.getGoodsId().equals(item.getGoodsId()) && isMonthPurchase(item) && (selected == null || purchaseDurationMonths(item).compareTo(purchaseDurationMonths(selected)) > 0)) {
                selected = item;
            }
        }
        return selected;
    }

    /**
     * 明细购买数量：空或非法时按 1
     */
    private static BigDecimal defaultOrderItemBuyNum(BigDecimal buyNum) {
        if (buyNum == null || buyNum.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ONE;
        }
        return buyNum;
    }

    /**
     * 诺诺发票接口商品数量为整数：整数量返回原值；小数数量时返回 1（由调用方按数量 1、金额=行总价处理单价）。
     */
    private static int invoiceIntegerGoodsNum(BigDecimal qty) {
        BigDecimal q = defaultOrderItemBuyNum(qty);
        if (q.stripTrailingZeros().scale() <= 0) {
            return q.intValue();
        }
        return 1;
    }

    private void setGoodsInfo(XhyChamberOrder order, SpecialInfo specialInfo, ArInvoicePreReceiveDto arInvoicePreReceiveDto) {
        List<XhyChamberOrderItem> items = orderItemService.listByOrderId(order.getId());
        AssertUtils.error(CollUtil.isEmpty(items), "订单商品明细缺失！请联系管理员处理");
        List<InvoiceGoodsInfo> rawInfos = items.stream().map(item -> buildInvoiceGoodsInfoFromItem(item, specialInfo, arInvoicePreReceiveDto)).collect(Collectors.toList());
        // 订单可保留零元明细，但零额项目组不送开票，避免正额订单被零元组阻断。
        List<InvoiceGoodsInfo> mergedInfos = mergeInvoiceGoodsByProject(rawInfos, items).stream().filter(info -> info.getGoodsSum().signum() != 0).collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(mergedInfos), "当前订单无需开票！");
        arInvoicePreReceiveDto.setArInvoiceDetails(mergedInfos);
    }

    /**
     * 合并相同开票项目：协会易系统服务费、增值服务费各合并为一项。
     * 协会易系统服务费数量优先以产品缴费(610/620/630)数量为准；增值服务费数量始终为1。
     */
    private List<InvoiceGoodsInfo> mergeInvoiceGoodsByProject(List<InvoiceGoodsInfo> rawInfos, List<XhyChamberOrderItem> items) {
        Map<String, List<InvoiceGoodsInfo>> byProject = new LinkedHashMap<>();
        Map<String, List<XhyChamberOrderItem>> itemsByProject = new LinkedHashMap<>();
        for (int i = 0; i < rawInfos.size(); i++) {
            InvoiceGoodsInfo info = rawInfos.get(i);
            XhyChamberOrderItem item = items.get(i);
            String projectName = info.getGoodsName();
            byProject.computeIfAbsent(projectName, k -> new ArrayList<>()).add(info);
            itemsByProject.computeIfAbsent(projectName, k -> new ArrayList<>()).add(item);
        }
        List<InvoiceGoodsInfo> result = new ArrayList<>();
        for (Map.Entry<String, List<InvoiceGoodsInfo>> e : byProject.entrySet()) {
            String projectName = e.getKey();
            List<InvoiceGoodsInfo> infos = e.getValue();
            List<XhyChamberOrderItem> projectItems = itemsByProject.get(projectName);
            InvoiceGoodsInfo merged = mergeInvoiceGoodsInfo(projectName, infos, projectItems);
            result.add(merged);
        }
        return result;
    }

    private InvoiceGoodsInfo mergeInvoiceGoodsInfo(String projectName, List<InvoiceGoodsInfo> infos, List<XhyChamberOrderItem> items) {
        InvoiceGoodsInfo first = infos.get(0);
        BigDecimal totalSum = infos.stream().map(InvoiceGoodsInfo::getGoodsSum).reduce(BigDecimal.ZERO, BigDecimal::add);
        // 项目仍合并一行，数量单位取同一主项，不能把首行年单位配后续月数量。
        XhyChamberOrderItem primary = "协会易系统服务费".equals(projectName) ? primaryInvoiceItem(items) : null;
        BigDecimal mergedQtyBd = primary == null ? BigDecimal.ONE : primary.getPurchaseQuantity() != null && StrUtil.isNotBlank(primary.getPurchaseUnit()) ? primary.getPurchaseQuantity() : defaultOrderItemBuyNum(primary.getBuyNum());
        String mergedUnit = primary != null && StrUtil.isNotBlank(primary.getPurchaseUnit()) ? primary.getPurchaseUnit() : first.getGoodsUnit();
        // 月快照必须无损表达为整数，不可落入小数年数量回退 1 的旧兼容分支。
        AssertUtils.error("月".equals(mergedUnit) && (mergedQtyBd.stripTrailingZeros().scale() > 0 || mergedQtyBd.signum() <= 0 || mergedQtyBd.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0), "购买月数异常，请核对订单明细！");
        int mergedNumInt = invoiceIntegerGoodsNum(mergedQtyBd);
        InvoiceGoodsInfo merged = new InvoiceGoodsInfo();
        merged.setBillNumber(first.getBillNumber());
        merged.setTaxRate(first.getTaxRate());
        merged.setInvRowType(first.getInvRowType());
        merged.setGoodsName(projectName);
        merged.setGoodsUnit(mergedUnit);
        merged.setTaxTaxonomyCode(first.getTaxTaxonomyCode());
        merged.setGoodsNum(mergedNumInt);
        merged.setGoodsSum(totalSum);
        // 最终票面合并后统一拆税，避免旧年预览累计税额与提交验证产生分差；数量/分组不变。
        BigDecimal vat = totalSum.multiply(merged.getTaxRate()).divide(BigDecimal.ONE.add(merged.getTaxRate()), 2, RoundingMode.HALF_EVEN);
        merged.setGoodsVat(vat);
        merged.setGoodsCost(totalSum.subtract(vat));
        merged.setGoodsPriceWithTax(totalSum.divide(BigDecimal.valueOf(mergedNumInt), 8, RoundingMode.HALF_EVEN));
        merged.setGoodsPrice(merged.getGoodsCost().divide(BigDecimal.valueOf(mergedNumInt), 8, RoundingMode.HALF_EVEN));
        return merged;
    }

    /**
     * 从订单明细构建发票商品信息（多商品）
     */
    private InvoiceGoodsInfo buildInvoiceGoodsInfoFromItem(XhyChamberOrderItem item, SpecialInfo specialInfo, ArInvoicePreReceiveDto arInvoicePreReceiveDto) {
        GoodsEnum goodsEnum = GoodsEnum.getGoodsInfoWithNoException(item.getGoodsId());
        AssertUtils.error(goodsEnum == null, "商品ID " + item.getGoodsId() + " 不存在！");
        InvoiceGoodsInfo goodsInfo = new InvoiceGoodsInfo();
        goodsInfo.setBillNumber(arInvoicePreReceiveDto.getBillNumber());
        // 百分比仅换量纲，不先截成两位，避免合法小数税率在组装时被改变。
        goodsInfo.setTaxRate(specialInfo.getTaxRate().divide(BigDecimal.valueOf(100)));
        goodsInfo.setInvRowType(0);
        BigDecimal buyNumBd = defaultOrderItemBuyNum(item.getBuyNum());
        int goodsNumInt = invoiceIntegerGoodsNum(buyNumBd);
        BigDecimal divisor = goodsNumInt == 1 && buyNumBd.stripTrailingZeros().scale() > 0 ? BigDecimal.ONE : buyNumBd;
        goodsInfo.setGoodsPriceWithTax(item.getTotalFee().divide(divisor, 2, RoundingMode.HALF_EVEN));
        goodsInfo.setGoodsNum(goodsNumInt);
        goodsInfo.setGoodsSum(item.getTotalFee());
        goodsInfo.setGoodsUnit(goodsEnum.getGoodsUnit());
        goodsInfo.setTaxTaxonomyCode(goodsEnum.getTaxCode());
        goodsInfo.setGoodsName(goodsEnum.getTaxGoodName());
        BigDecimal numerator = goodsInfo.getGoodsSum().multiply(goodsInfo.getTaxRate());
        BigDecimal denominator = goodsInfo.getTaxRate().add(BigDecimal.valueOf(1));
        BigDecimal vatAmount = numerator.divide(denominator, 2, RoundingMode.HALF_EVEN);
        goodsInfo.setGoodsVat(vatAmount);
        BigDecimal priceVat = goodsInfo.getGoodsVat().divide(divisor, 2, RoundingMode.HALF_EVEN);
        goodsInfo.setGoodsPrice(goodsInfo.getGoodsPriceWithTax().subtract(priceVat));
        goodsInfo.setGoodsCost(item.getTotalFee().subtract(goodsInfo.getGoodsVat()));
        return goodsInfo;
    }

    /**
     * 获取可用的外部交易编号
     * @return
     */
    @Override
    public String getAvailablePayNo() {
        String timeFormat = DateUtil.format(new Date(), "yyyyMMddHHmm");
        String tradeNo = timeFormat + RandomUtil.randomNumbers(8);
        XhyChamberOrder order = getByPayNo(tradeNo);
        int count = 0;
        while (order != null) {
            tradeNo = timeFormat + RandomUtil.randomNumbers(8);
            order = getByPayNo(tradeNo);
            if (count++ > 5) {
                throw new ValidateException("生成订单号失败！");
            }
            log.error("==============生成内部交易号次数：{}，交易号：{}", count, tradeNo);
        }
        return tradeNo;
    }

    /**
     * 根据交易单号获取订单对象
     * @param payNo
     */
    @Override
    public XhyChamberOrder getByPayNo(String payNo) {
        ZPExample example = new ZPExample(XhyChamberOrder.class);
        ;
        example.createCriteria().andEqualTo("payNo", payNo).andEqualTo("deleted", 0);
        return orderMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Integer getFirstGoodsId(Integer orderId) {
        List<XhyChamberOrderItem> items = orderItemService.listByOrderId(orderId);
        return CollUtil.isEmpty(items) ? null : items.get(0).getGoodsId();
    }

    /**
     * 处理订单相关业务逻辑
     * @param orderId
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAliPaySuccess(String outTradeNo, String tradeNo) {
        // 校验订单：不存在 / 已回调成功都按失败处理（与原 Controller 内的判断一致，交由入口回执 fail）
        XhyChamberOrder order = getByOrderSn(outTradeNo);
        AssertUtils.error(order == null, "订单不存在：" + outTradeNo);
        AssertUtils.error(StringUtils.isNotBlank(order.getPayNo()), "重复回调，订单已经回调成功：" + outTradeNo);
        // 更新订单信息（置为已支付）
        order.setPayNo(tradeNo);
        updateOrder(order, true);
        // 处理业务逻辑（短信充值 / SSL 证书一键配置 / 产品续费）
        dealBusiness(order.getId());
    }

    @Override
    public Boolean dealBusiness(Integer orderId) {
        //查询订单记录
        XhyChamberOrder order = getById(orderId);
        AssertUtils.error(order == null, "未找到有效订单记录，请确认参数是否正确！");
        //已处理则直接返回
        if (order.getIsDeal()) {
            return false;
        }
        //订单状态未支付为先票后款 需要手动确认到账 才能处理业务逻辑
        if (order.getPayStatus() != 1) {
            return false;
        }
        //查询订单明细
        List<XhyChamberOrderItem> orderItems = orderItemService.listByOrderId(order.getId());
        if (CollUtil.isEmpty(orderItems)) {
            return false;
        }
        //按业务类型分类
        Map<Integer, List<XhyChamberOrderItem>> orderItemTypeMap = orderItems.stream().collect(Collectors.groupingBy(e -> GoodsEnum.getGoodsInfo(e.getGoodsId()).getType()));
        //根据不同业务类型处理业务
        for (Map.Entry<Integer, List<XhyChamberOrderItem>> entry : orderItemTypeMap.entrySet()) {
            Integer type = entry.getKey();
            List<XhyChamberOrderItem> orderItemList = entry.getValue();
            switch (type) {
            case 4: 
                //短信
                dealSmsCharge(order, orderItemList);
                break;
            case 6: 
                //产品续费。证书是否自动部署不看订单头类型，下面按明细 goodsId 判断
                dealProductCharge(order, orderItemList);
                break;
            default: 
                break;
            }
        }
        // 纯证书单、以及产品缴费里加购了证书的单，都走这里。没买证书的产品单不部署。
        if (orderItems.stream().anyMatch(item -> item != null && GoodsEnum.isSslGoods(item.getGoodsId()))) {
            triggerSslConfigAfterPaid(order.getId());
        }
        //更新订单状态为已处理
        order.setIsDeal(true);
        updateOrder(order, false);
        return true;
    }

    /**
     * 事务提交后再触发 SSL 一键配置。查找 Bean、提交后调用均吞掉异常，避免拖垮支付回调。
     */
    private void triggerSslConfigAfterPaid(Integer orderId) {
        if (orderId == null) {
            return;
        }
        // 改为发布事件：由 SslConfigAfterPaidListener 在支付事务提交后异步触发一键配置。
        // 必须在提交后触发 —— SPI 内部会另起线程按 orderId 回查订单，提交前回查读不到已支付状态。
        eventPublisher.publishEvent(new SslConfigAfterPaidEvent(orderId));
    }

    /**
     * 处理短信充值
     * @param order 订单对象
     * @param orderItemList 订单明细列表
     */
    private void dealSmsCharge(XhyChamberOrder order, List<XhyChamberOrderItem> orderItemList) {
        if (CollUtil.isEmpty(orderItemList)) {
            return;
        }
        //计算短信总条数：每单位固定条数(rechargeNum) × 购买数量(buyNum)
        //SMS_CUSTOMIZE(440)为自定义短信数量，直接使用buyNum，不需要相乘
        int totalSmsNum = 0;
        BigDecimal totalMoney = BigDecimal.ZERO;
        for (XhyChamberOrderItem item : orderItemList) {
            if (item != null) {
                //获取商品信息，获取每单位固定短信条数
                GoodsEnum goodsEnum = GoodsEnum.getGoodsInfoWithNoException(item.getGoodsId());
                if (goodsEnum != null) {
                    int buyNum = item.getBuyNum() != null ? item.getBuyNum().intValue() : 0;
                    //SMS_CUSTOMIZE(440)为自定义短信，直接使用buyNum作为短信条数
                    if (GoodsEnum.SMS_CUSTOMIZE.equals(goodsEnum)) {
                        totalSmsNum += buyNum;
                    } else if (goodsEnum.getRechargeNum() != null) {
                        //其他短信商品：rechargeNum × buyNum
                        int rechargeNum = goodsEnum.getRechargeNum();
                        totalSmsNum += rechargeNum * buyNum;
                    }
                }
                if (item.getTotalFee() != null) {
                    totalMoney = totalMoney.add(item.getTotalFee());
                }
            }
        }
        //保存短信记录
        TkSmsRecharge tkSmsRecharge = new TkSmsRecharge();
        tkSmsRecharge.setShId(order.getShId());
        tkSmsRecharge.setNumber(totalSmsNum);
        tkSmsRecharge.setMoney(totalMoney.intValue());
        tkSmsRecharge.setCreateTime(new Date());
        Long optUserId = order.getAdminId();
        insertRecharge(tkSmsRecharge, optUserId);
        //更新短信记录id到订单表
        order.setSubjectId(Long.valueOf(tkSmsRecharge.getId()));
        updateOrder(order, false);
    }

    /**
     * 增加短信余额
     * @param recharge 短信充值记录
     * @param optUserId 操作用户id（可以为null）
     */
    private void insertRecharge(TkSmsRecharge recharge, Long optUserId) {
        //获取操作用户信息
        try {
            if (optUserId != null) {
                UserBo userInfo = userPoolSpi.getById(optUserId);
                if (userInfo != null) {
                    recharge.setCreateUser(userInfo.getUsername());
                    recharge.setUpdateUser(userInfo.getUsername());
                    recharge.setUpdaterContact(userInfo.getMobile());
                }
            }
        } catch (Exception e) {
            log.error("【增加短信余额】获取操作人信息失败！optUserId:{}", optUserId, e);
        }
        //保存短信充值记录
        smsRechargeMapper.insertSelective(recharge);
        // 商会短信余额做更新
        chamberProductChargeSpi.reduceSmsNumber(recharge.getShId(), recharge.getNumber() * -1);
        // 移除短信余额不足提醒的冷却缓存
        redisUtil.del(Constants.SMS_WARN_MESSAGE + recharge.getShId());
    }

    /**
     * 处理产品续费业务逻辑：订单侧只负责选主商品（数量最大者），
     * 商会配置回写（产品等级/到期时间）经 ChamberProductChargeSpi 触发，逻辑已上提 chamber 域。
     * @param order
     */
    private void dealProductCharge(XhyChamberOrder order, List<XhyChamberOrderItem> orderItemList) {
        AssertUtils.error(CollUtil.isEmpty(orderItemList), "订单商品明细缺失！");
        List<XhyChamberOrderItem> saasItems = orderItemList.stream().filter(it -> it.getGoodsId() != null && PRODUCT_CHARGE_GOODS_IDS.contains(it.getGoodsId())).collect(Collectors.toList());
        if (CollUtil.isEmpty(saasItems)) {
            return;
        }
        // 快照按精确月量纲比较，兼容小数年截断不能决定主 SaaS 和到期快照。
        saasItems.sort(Comparator.comparing(OrderServiceImpl::purchaseDurationMonths).reversed());
        XhyChamberOrderItem primarySaas = saasItems.get(0);
        // 快照缺省时也从精确月量纲传兼容年值，不使用落库四位年数；旧年路径维持原值。
        BigDecimal chargeYears = isMonthPurchase(primarySaas) ? primarySaas.getPurchaseQuantity().divide(BigDecimal.valueOf(12), 16, RoundingMode.HALF_EVEN) : primarySaas.getPurchaseQuantity() != null && "年".equals(primarySaas.getPurchaseUnit()) ? primarySaas.getPurchaseQuantity() : primarySaas.getBuyNum();
        chamberProductChargeSpi.dealProductCharge(order.getShId(), primarySaas.getGoodsId(), chargeYears, primarySaas.getContractExpireTime(), order.getPurchaseType());
    }

    /**
     * 确认订单已到账
     * @param id
     * @param proofUrls
     * @param remark
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean confirmPayment(Integer id, String proofUrls, String remark) {
        XhyChamberOrder order = getById(id);
        AssertUtils.error(order == null, "订单不存在！");
        //更新订单状态
        if (StrUtil.isNotBlank(proofUrls)) {
            order.setProofUrl(proofUrls);
        }
        if (StrUtil.isNotBlank(remark)) {
            order.setNote(remark);
        }
        updateOrder(order, true);
        //处理订单业务
        return dealBusiness(id);
    }

    @Override
    public Boolean updateOrderNote(Integer orderId, String note) {
        XhyChamberOrder order = getById(orderId);
        AssertUtils.error(order == null, "订单不存在！");
        order.setNote(note);
        updateOrder(order, false);
        return true;
    }

    @Override
    public Boolean voidOrder(Integer orderId) {
        XhyChamberOrder order = getById(orderId);
        AssertUtils.error(order == null, "订单不存在！");
        AssertUtils.error(order.getStatus() != null && order.getStatus() == -1, "订单已作废！");
        order.setStatus(-1);
        updateOrder(order, false);
        return true;
    }

    @Override
    public Boolean updatePurchaseType(Integer orderId, Integer purchaseType) {
        AssertUtils.error(purchaseType == null || (purchaseType != 1 && purchaseType != 2), "购买类型无效！");
        XhyChamberOrder order = getById(orderId);
        AssertUtils.error(order == null, "订单不存在！");
        AssertUtils.error(order.getStatus() != null && order.getStatus() == -1, "已作废订单不可修改！");
        order.setPurchaseType(purchaseType);
        updateOrder(order, false);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyChamberOrder insertOrder(ChamberOrderDto orderDto, Long userId) {
        if (orderDto.isNeedInvoice()) {
            if (StringUtils.isBlank(orderDto.getInvoiceHeader()) || StringUtils.isBlank(orderDto.getMailAddress()) || StringUtils.isBlank(orderDto.getTaxNumber())) {
                throw new ValidateException("发票必填项不能为空！");
            }
        }
        Integer firstGoodsId = orderDto.getGoodsId().get(0);
        GoodsEnum.GoodsInfo goodsEnum = GoodsEnum.getByGoodsId(String.valueOf(firstGoodsId));
        XhyChamberOrder order = new XhyChamberOrder();
        order.setShId(orderDto.getShId());
        order.setOrderSn(String.valueOf(SequenceUtils.getLongSequence()));
        order.setOrderType(goodsEnum.getType());
        order.setAdminId(userId);
        order.setTotalFee(goodsEnum.getGoodsPrice());
        order.setSubjectId(orderDto.getActivityId());
        order.setPayStatus(0);
        order.setNote(orderDto.getNote());
        order.setPayType(2);
        order.setPurchaseType(orderDto.getPurchaseType() != null ? orderDto.getPurchaseType() : 2);
        //添加开票信息
        if (orderDto.isNeedInvoice()) {
            initInvoiceRecord(order, orderDto, XhyCompanyEnum.WUHAN);
        }
        orderMapper.insertSelective(order);
        //创建订单明细
        XhyChamberOrderItem item = new XhyChamberOrderItem();
        item.setOrderId(order.getId());
        item.setGoodsId(firstGoodsId);
        item.setGoodsName(goodsEnum.getGoodsName());
        item.setBuyNum(BigDecimal.ONE);
        item.setTotalFee(goodsEnum.getGoodsPrice());
        item.setGoodsPrice(goodsEnum.getGoodsPrice());
        item.setCreateTime(new Date());
        item.setUpdateTime(new Date());
        orderItemService.insertBatch(Collections.singletonList(item));
        return order;
    }
}
