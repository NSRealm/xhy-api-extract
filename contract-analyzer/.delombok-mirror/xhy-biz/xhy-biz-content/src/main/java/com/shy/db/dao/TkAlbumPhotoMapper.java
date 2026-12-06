package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.vo.PhotoWithComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.Date;
import java.util.List;

@Mapper
public interface TkAlbumPhotoMapper extends CustomerMapper<TkAlbumPhoto> {

    List<String> getAllPhotosByTime(@Param("shId") Integer shId, @Param("photoStartTime") Date photoStartTime, @Param("photoEndTime") Date photoEndTime);

    List<PhotoWithComment> getPhotosWithComment(@Param("albumId") Integer albumId, @Param("shId") Integer shId);

    List<TkAlbumPhoto> getVideoWithTitle(@Param("shId") Integer shId, @Param("videoIds") List<Integer> videoIds);

    List<TkAlbumPhoto> getByAlbumIdsWithGroup(@Param("shId") Integer shId, @Param("albumIds") List<Integer> albumIds);
}