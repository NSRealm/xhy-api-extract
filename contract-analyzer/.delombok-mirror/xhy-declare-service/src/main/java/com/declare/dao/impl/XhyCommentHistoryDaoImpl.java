package com.declare.dao.impl;

import com.declare.dao.XhyCommentHistoryDao;
import com.declare.entity.bo.XhyCommentHistoryBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyCommentHistory;
import com.declare.mapper.XhyCommentHistoryMapper;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 评审历史记录表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@Service
public class XhyCommentHistoryDaoImpl extends XhyBaseDaoImpl<XhyCommentHistoryMapper, XhyCommentHistory, XhyCommentHistoryBo> implements XhyCommentHistoryDao {

}
