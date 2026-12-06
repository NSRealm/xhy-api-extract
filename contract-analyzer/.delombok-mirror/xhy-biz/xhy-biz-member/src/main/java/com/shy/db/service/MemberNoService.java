package com.shy.db.service;

import java.util.List;

/**
 * 会员编号相关方法
 *
 * @author liujinhua
 * @since 2.7.3
 */

public interface MemberNoService {

    /**
     * 获取当前会员在总会的会员编号
     *
     * @param shId
     * @param keyword
     * @param memberType
     * @return 总会的会员编号
     */
    String getPrimaryNo(Integer shId, String keyword, Integer memberType);

}
