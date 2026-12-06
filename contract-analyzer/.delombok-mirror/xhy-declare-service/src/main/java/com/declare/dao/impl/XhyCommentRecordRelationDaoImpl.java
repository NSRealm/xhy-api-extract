package com.declare.dao.impl;

import com.declare.dao.XhyCommentRecordRelationDao;
import com.declare.entity.bo.XhyCommentRecordRelationBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyCommentRecordRelation;
import com.declare.mapper.XhyCommentRecordRelationMapper;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 评审历史和申报记录关联表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@Service
public class XhyCommentRecordRelationDaoImpl extends XhyBaseDaoImpl<XhyCommentRecordRelationMapper, XhyCommentRecordRelation, XhyCommentRecordRelationBo> implements XhyCommentRecordRelationDao {

}
