package com.shy.db.member.spi;

import com.shy.db.dto.MemberOfferApplyDto;

import java.util.Map;

/**
 * 任职申请提交流程 SPI（member 域契约，实现留在 xhy-db 装配层）。
 */
public interface MemberOfferApplyCommitSpi {

    Map<String, Object> commitApply(MemberOfferApplyDto dto);
}
