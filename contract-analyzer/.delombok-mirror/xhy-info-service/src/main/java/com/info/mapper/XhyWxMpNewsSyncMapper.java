package com.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.info.entity.bo.XhyWxMpNewsSyncBo;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWxMpNewsSync;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 
 * @since 2025-04-27
 */
public interface XhyWxMpNewsSyncMapper extends BaseMapper<XhyWxMpNewsSync> {

    XhyPage<XhyWxMpNewsSyncBo> getMpNewsSyncRecords(@Param("page") XhyPage<XhyWxMpNewsSyncBo> page, @Param("shId") Integer shId);
}
