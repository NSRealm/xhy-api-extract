package com.declare.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.declare.entity.bo.XhyProjectExpertGroupUserBo;
import com.declare.entity.po.XhyProjectExpertGroupUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author
 * @since 2025-09-22
 */
public interface XhyProjectExpertGroupUserMapper extends BaseMapper<XhyProjectExpertGroupUser> {

    List<XhyProjectExpertGroupUserBo> getList(Integer shId, Long groupId, Long declareId, Long userId);

    IPage<Long> getUserIdsByPage(IPage<Long> page, Integer shId, Long declareId, Long groupId);

}
