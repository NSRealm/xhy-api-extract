package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.CommentCountDto;
import com.shy.db.entity.ZpComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpCommentMapper extends CustomerMapper<ZpComment> {
    List<CommentCountDto> getCountBySubjectIds(@Param("ids") List<Long> ids, @Param("type") int type);
}