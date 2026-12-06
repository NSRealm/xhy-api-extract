package com.shy.db.service;

import com.shy.db.entity.TkPayNotify;

import java.util.List;

/**
 * 支付单只读查询（order 域）：按 id 取单、订单标题装配。
 *
 * <p>从 {@link PayNotifyService} 拆出的只读面：发票等只读调用方只为读几个字段，本不需要注入承担写路径的
 * PayNotifyService，而 PayNotifyServiceImpl 反向注入 InvoiceService，两边互注即成环
 * （xhy Bean 循环依赖治理 #4049 环3）。写路径与事务仍留在 PayNotifyServiceImpl。</p>
 */
public interface PayNotifyQueryService {

    /**
     * 按支付单 id 批量取未删除的支付单
     */
    List<TkPayNotify> getByIds(List<Integer> notifyIds);

    /**
     * 取单个支付单的订单标题（项目申报类型会拼接节点名称）
     */
    String getTitle(TkPayNotify payNotify);

    /**
     * 批量回填支付单标题（会费/入会走 member 域 resolver，项目申报拼接节点名），只读装配、不落库。
     * 方法名保持 setTitle 不改：数据源按方法名前缀路由（set 前缀非读库），改名会改变读写库路由。
     */
    void setTitle(List<TkPayNotify> payNotifies);
}
