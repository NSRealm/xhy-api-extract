package com.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.info.entity.po.XhyWebModule;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 
 * @since 2025-05-07
 */
public interface XhyWebModuleMapper extends BaseMapper<XhyWebModule> {

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder, @Param("parentId") Integer parentId, @Param("siteId") Integer siteId);
}
