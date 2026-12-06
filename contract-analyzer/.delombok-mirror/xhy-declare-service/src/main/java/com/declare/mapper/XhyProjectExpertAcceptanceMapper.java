package com.declare.mapper;

import com.declare.entity.bo.XhyProjectExpertAcceptanceBo;
import com.declare.entity.po.XhyProjectExpertAcceptance;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;

/**
 * <p>
 * 专家评审需知填写记录表 Mapper 接口
 * </p>
 *
 * @author
 * @since 2025-09-11
 */
public interface XhyProjectExpertAcceptanceMapper extends BaseMapper<XhyProjectExpertAcceptance> {

    List<XhyProjectExpertAcceptanceBo> getByDeclareId(Long declarationId, Long groupId);

}
