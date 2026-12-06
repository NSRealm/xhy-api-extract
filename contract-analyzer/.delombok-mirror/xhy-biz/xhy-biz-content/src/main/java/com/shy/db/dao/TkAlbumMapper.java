package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkAlbum;
import com.shy.db.vo.ZpAlbumPublishTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TkAlbumMapper extends CustomerMapper<TkAlbum> {

    int updatePhotoCount(@Param("shId") Integer shId, @Param("change") Integer change, @Param("id") Integer id);

    ZpAlbumPublishTime selectPublishTime(@Param("shId") Integer shId);

    Integer selectAlbumIsNewByType(@Param("shId") Integer shId, @Param("type") Integer type);

    List<TkAlbum> selectListByType(@Param("shId") Integer shId, @Param("type") Integer type, @Param("start") int start,
                                   @Param("rows") int rows, @Param("tagId") List<Integer> tagId);

    void clearTagById(@Param("id") Integer id);
}