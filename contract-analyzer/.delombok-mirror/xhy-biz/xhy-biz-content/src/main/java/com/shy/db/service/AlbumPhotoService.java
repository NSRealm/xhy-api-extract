package com.shy.db.service;

import com.shy.db.entity.TkAlbumPhoto;
import com.shy.common.vo.HomeModuleItem;
import com.shy.db.vo.PhotoWithComment;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
public interface AlbumPhotoService {

    List<TkAlbumPhoto> selectListByAlbum(Integer id, Integer shId, Boolean online);

    void deleteByIdList(List<Integer> photoIds);

    void deleteByIdList(List<Integer> photoIds, Integer shId);

    void batchInsert(List<TkAlbumPhoto> photoList);

    List<TkAlbumPhoto> findPhotosByAlbumIds(List<Integer> albumIds, Integer type);

    Map<String, Object> getList(int shId, int albumId);

    Map<String, Object> getList(int shId, int albumId, Integer page, Integer size, String sortBy);

    int deleteLogic(int id, int shId, Integer albumId);

    TkAlbumPhoto getDetail(Integer id);

    int update(TkAlbumPhoto photo);

    int update(TkAlbumPhoto photo, Integer shId);

    int add(TkAlbumPhoto photo);

    int add(TkAlbumPhoto photo, Integer shId);

    void batchUpdateSelective(List<TkAlbumPhoto> list);

    void updateSort(List<TkAlbumPhoto> photos);

    void updateSort(List<TkAlbumPhoto> photos, Integer shId);

    List<TkAlbumPhoto> getByShId(Integer shId, Date startTime, Date endTime, Integer type, Boolean filter, List<Integer> albumIds);

    int batchDelete(List<Integer> ids, Integer shId, Integer albumId);

    int batchOnline(List<Integer> ids, Integer online);

    int batchOnline(List<Integer> ids, Integer online, Integer shId);

    List<PhotoWithComment> getPhotosWithComment(Integer albumId, Integer shId);

    void updateOnlineByAlbumId(Integer albumId, Integer publishStatus);

    int getOnlineCountByAlbumId(Integer albumId);

    int getOnlineCountByIds(String addPhotoList);

    TkAlbumPhoto getPhotosByAlbumIds(Integer albumId, Integer type);

    List<HomeModuleItem> getVideoByIds(Integer mappingShId, List<Integer> videoIds);
}
