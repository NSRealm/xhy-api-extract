package com.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.info.entity.po.XhyHomeSlide;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
public interface XhyHomeSlideMapper extends BaseMapper<XhyHomeSlide> {

    void updateDeleteSort(@Param("shId") Integer shId, @Param("slideType") Integer slideType, @Param("orderSort") Integer orderSort);

    void updateSortForAdd(@Param("shId") Integer shId, @Param("slideType") Integer slideType, @Param("orderSort") int orderSort);
}
