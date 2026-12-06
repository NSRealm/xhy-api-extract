package com.shy.db.service;

import com.shy.db.bo.ZpAlbumDetail;
import com.shy.db.entity.TkAlbum;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.entity.XhyClassification;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
public interface AlbumService {

    Map<String, Object> getList(int shId, int page, int rows, Integer branchId, Integer type, Boolean online, Integer tagId, String keyword);

    int deleteLogic(int id, int shId);

    Map<String, Object> getDetail(Integer id, Integer shId, Boolean online);

    int update(ZpAlbumDetail albumDetail);

    /**
     * 管理端编辑相册时按登录租户校验归属。
     */
    int update(ZpAlbumDetail albumDetail, Integer shId);

    int publish(TkAlbum album);

    /**
     * 管理端发布相册时按登录租户校验归属。
     */
    int publish(TkAlbum album, Integer shId);

    List<TkAlbum> findByShId(Integer shId, Date startTime, Date endTime, Integer type, Boolean filter);

    List<TkAlbumPhoto> findPhotosByAlbumIds(List<Integer> albumIds);

    TkAlbum findById(Integer articleId);

    TkAlbum findById(Integer articleId, Integer shId);

    Integer addV2(ZpAlbumDetail albumDetail);

    Integer addV2(ZpAlbumDetail albumDetail, Integer shId);

    int getCountByAlbumTitle(Integer shId, String title, Integer type);

    Map<String, Object> getPcAlbumPhotoList(Integer shId, Integer id, Integer page, Integer limit);

    HashMap<Object, Object> getAllPhotosByTime(Integer shId, Date photoStartTime, Date photoEndTime, Integer page, Integer size);

    TkAlbum getNext(Integer shId, Date publishTime, Integer type, Integer next, Integer id, List<Integer> tagId);

    void updateOnlineWithPhotoCount(Integer albumId);

    TkAlbum getMinaHome(Integer shId);

    void updateById(TkAlbum album);

    TkAlbumPhoto getVideoByAlbumId(Integer id);

    List<XhyClassification> getAlbumTagList(Integer shId, Integer type);

    Map<String, Object> getAlbumListForPc(Integer mappingShId, Integer tagId, Integer page, Integer size);

    Map<String, Object> getListForMina(Integer shId, Integer type, Integer start, Integer limit, List<Integer> tagId);

    Map<String, Object> getPhotosOrVideoListByShootingTime(Integer shId, Integer type, String shootingTime, Integer tagId);

    void updateTerm(List<Integer> albumIds, Integer term);

    void updateTerm(List<Integer> albumIds, Integer term, Integer shId);
}
