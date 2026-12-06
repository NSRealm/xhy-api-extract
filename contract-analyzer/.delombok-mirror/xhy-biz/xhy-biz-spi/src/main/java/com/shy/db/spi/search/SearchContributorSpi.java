package com.shy.db.spi.search;

import com.shy.common.vo.SearchResultVO;

import java.util.List;

/**
 * 综合搜索贡献者契约：kernel 侧 SearchService 分发器按通道聚合各业务域的搜索贡献。
 * 各域实现本契约（返回不参与通道的贡献或重写 order），kernel 不反向依赖任何业务域。
 *
 * <p>通道语义：
 * <ul>
 *     <li>mina：小程序全站搜索</li>
 *     <li>pc：PC 端全站搜索</li>
 *     <li>admin：后台搜索（searchType 分域过滤：9会员/1文章/2活动/8指南/10产品，null 全量）</li>
 * </ul>
 */
public interface SearchContributorSpi {

    /** mina 通道：向 sink 追加本域搜索结果 */
    default void contributeMina(Integer shId, String keyword, Integer roleCode, List<SearchResultVO> sink) {
    }

    /** pc 通道：向 sink 追加本域搜索结果 */
    default void contributePc(Integer shId, String keyword, List<SearchResultVO> sink) {
    }

    /** admin 通道：向 sink 追加本域搜索结果（按 searchType 自过滤，null 表示全量） */
    default void contributeAdmin(Integer shId, String keyword, Integer searchType, List<SearchResultVO> sink) {
    }

    /** mina 通道排序（越小越靠前）；不参与返回 null */
    default Integer minaOrder() {
        return null;
    }

    /** pc 通道排序（越小越靠前）；不参与返回 null */
    default Integer pcOrder() {
        return null;
    }

    /** admin 通道排序（越小越靠前）；不参与返回 null */
    default Integer adminOrder() {
        return null;
    }
}
