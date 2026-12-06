package com.shy.db.service;

import com.shy.common.vo.OfferListItem;
import com.shy.db.bo.OfferSearchBo;

import java.util.List;

/**
 * 任职列表搜索（member 域内，供导出与 {@code MemberOfferService} 委托）。
 */
public interface MemberOfferSearchService {

    List<OfferListItem> getOfferListItems(OfferSearchBo memberSearchBo, Long userId);

    List<OfferListItem> getOfferListItemsForPc(OfferSearchBo searchBo);
}
