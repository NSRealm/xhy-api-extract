package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.exception.BizException;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.TkPayNotifyMapper;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.service.PayNotifyQueryService;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.spi.order.MemberFeeTitleResolver;
import com.shy.db.spi.order.OrderTitleService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 支付单只读查询实现（order 域）。
 *
 * <p>方法体自 PayNotifyServiceImpl 整段搬入（原处改为转发，不在两边各留一份实现），
 * 使 InvoiceServiceImpl 这类只读调用方不必再注入承担写路径的 PayNotifyService
 * （xhy Bean 循环依赖治理 #4049 环3）。方法名与拆分前完全一致，数据源读写库路由不变。</p>
 */
@Service
public class PayNotifyQueryServiceImpl implements PayNotifyQueryService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PayNotifyQueryServiceImpl.class);
    @Autowired
    private TkPayNotifyMapper payNotifyMapper;
    // 订单标题 Provider 由各业务域 Service 实现（Cert/Activity/ChangeApply…），此处只按 orderType 分发；
    // 用 ObjectProvider 延迟到调用时解析：其中 ChangeApplyService 一条链反向依赖 InvoiceService
    // （changeApplyServiceImpl → membershipPaymentServiceImpl → invoiceReadSpiImpl → invoiceServiceImpl），
    // 若在创建期就注入整份 List，会与本类成环（#4049 环3 禁环启动实测），故不做创建期解析
    @Autowired
    private ObjectProvider<OrderTitleService> titleServicesProvider;
    @Autowired
    private MemberFeeTitleResolver memberFeeTitleResolver;
    @Resource
    private ProcessTemplateService processTemplateService;

    @Override
    public List<TkPayNotify> getByIds(List<Integer> notifyIds) {
        if (notifyIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(TkPayNotify.class);
        example.or().andIn("id", notifyIds).andEqualTo("deleted", 0);
        return payNotifyMapper.selectByExample(example);
    }

    @Override
    public String getTitle(TkPayNotify payNotify) {
        OrderTitleService titleService = getTitleService(payNotify.getOrderType());
        Map<String, String> titleMap = titleService.getTitleMapByIds(Collections.singletonList(Long.parseLong(payNotify.getOrderSn())), payNotify.getShId());
        String baseTitle = titleMap.get(payNotify.getOrderSn());
        // 项目申报类型：用 bizId（nodeId）取节点名称拼接到 title 后，与 setTitle 格式一致
        if (payNotify.getOrderType() != null && payNotify.getOrderType().equals(OrderTypeEnum.DECLARE_FEE.getOrderType()) && payNotify.getBizId() != null) {
            XhyProcessNode node = processTemplateService.getNodeById(payNotify.getBizId());
            if (node != null && StringUtils.isNotBlank(node.getName())) {
                String desc = OrderTypeEnum.DECLARE_FEE.getDesc();
                return desc + "-" + (StringUtils.isNotBlank(baseTitle) ? baseTitle + "-" + node.getName() : node.getName());
            }
        }
        return baseTitle;
    }

    @Override
    public void setTitle(List<TkPayNotify> payNotifies) {
        Map<Integer, List<TkPayNotify>> notifyMap = payNotifies.stream().collect(Collectors.groupingBy(TkPayNotify::getOrderType));
        // 会费/入会订单标题由 member 域 resolver 按 payId 计算（上提自原装配层实现）
        List<Integer> memberPayIds = payNotifies.stream().filter(e -> e.getOrderType() == 1 || e.getOrderType() == 7).map(TkPayNotify::getId).collect(Collectors.toList());
        Map<Integer, String> memberFeeTitles = memberPayIds.isEmpty() ? Collections.emptyMap() : memberFeeTitleResolver.getTitlesByPayIds(memberPayIds, payNotifies.get(0).getShId());
        notifyMap.forEach((key, value) -> {
            Map<String, String> titleMap = getTileMap(key, value);
            // 项目申报类型需根据 bizId（存 nodeId）拼接节点名称
            Map<Long, String> nodeNameMap = key == OrderTypeEnum.DECLARE_FEE.getOrderType() ? buildNodeNameMapByBizIds(value) : Collections.emptyMap();
            value.forEach(t -> {
                if (t.getOrderType() != OrderTypeEnum.MEMBER_FEE.getOrderType() && t.getOrderType() != OrderTypeEnum.MEMBER_APPLY.getOrderType()) {
                    String baseTitle = titleMap.getOrDefault(t.getOrderSn(), "");
                    if (key == OrderTypeEnum.DECLARE_FEE.getOrderType() && t.getBizId() != null) {
                        String nodeName = nodeNameMap.get(t.getBizId());
                        t.setTitle(OrderTypeEnum.getInstance(key).getDesc() + "-" + baseTitle + (StringUtils.isNotBlank(nodeName) ? "-" + nodeName : ""));
                    } else {
                        t.setTitle(OrderTypeEnum.getInstance(key).getDesc() + "-" + baseTitle);
                    }
                } else {
                    String memberTitle = memberFeeTitles.get(t.getId());
                    if (StringUtils.isNotBlank(memberTitle)) {
                        t.setTitle(memberTitle);
                    } else {
                        log.error("======会费缴纳未迁移到数据：payId{}", t.getId());
                    }
                }
            });
        });
    }

    private Map<String, String> getTileMap(Integer orderType, List<TkPayNotify> notifies) {
        List<Long> ids = notifies.stream().map(TkPayNotify::getOrderSn).filter(StringUtils::isNotBlank).map(Long::parseLong).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return new HashMap<>(0);
        }
        return getTitleService(orderType).getTitleMapByIds(ids, CommonUtil.collectionIsNotNull(notifies) ? notifies.get(0).getShId() : null);
    }

    /**
     * 根据支付通知中的 bizId（项目申报时为 nodeId）批量查询节点名称，一次批量查询避免循环内查库
     */
    private Map<Long, String> buildNodeNameMapByBizIds(List<TkPayNotify> notifies) {
        if (CollUtil.isEmpty(notifies)) {
            return Collections.emptyMap();
        }
        List<Long> nodeIds = notifies.stream().map(TkPayNotify::getBizId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (nodeIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyProcessNode> nodes = processTemplateService.findByNodeIds(nodeIds);
        return nodes.stream().filter(node -> StringUtils.isNotBlank(node.getName())).collect(Collectors.toMap(XhyProcessNode::getId, XhyProcessNode::getName, (a, b) -> a));
    }

    private OrderTitleService getTitleService(int orderType) {
        // 每次调用按 orderType 从容器里取（ObjectProvider 不在创建期解析），语义与原来注入 List 后 stream 过滤一致：
        // 都按 @Order/Ordered 顺序取第一个声明支持该订单类型的 Provider
        return titleServicesProvider.orderedStream().filter(e -> e.getSupportedOrderTypes().contains(orderType)).findAny().orElse((s, k) -> {
            throw new BizException("不支持该订单业务类型:{}", OrderTypeEnum.getInstance(orderType).getDesc());
        });
    }
}
