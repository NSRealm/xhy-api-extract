package com.shy.db.service;

import java.util.HashMap;
import java.util.List;

/**
 * 会员转会与批量任职调整。
 */
public interface MemberTransferService {

    HashMap<String, Object> batchTransferMember(Integer shId, Integer branchId, List<Long> memberIds,
                                                  List<Integer> jobIds, Integer transferType, List<Long> offerIds);
}
