package com.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.info.entity.po.XhyArticlePublishRecord;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 文章发布记录表 Mapper 接口
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
public interface XhyArticlePublishRecordMapper extends BaseMapper<XhyArticlePublishRecord> {

    void clearTagIdByArticleId(@Param("articleId") Integer articleId);
}
