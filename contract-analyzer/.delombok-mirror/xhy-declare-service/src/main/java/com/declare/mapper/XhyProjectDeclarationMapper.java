package com.declare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.declare.entity.po.XhyProjectDeclaration;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 项目申报表 Mapper 接口
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface XhyProjectDeclarationMapper extends BaseMapper<XhyProjectDeclaration> {

    @Select("SELECT id FROM xhy_project_declaration WHERE id = #{id} AND sh_id = #{shId} AND deleted = 0 FOR UPDATE")
    Long lockById(@Param("shId") Integer shId, @Param("id") Long id);

}
