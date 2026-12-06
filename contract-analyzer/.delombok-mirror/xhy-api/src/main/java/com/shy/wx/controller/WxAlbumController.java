package com.shy.wx.controller;


import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkAlbum;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.AdminService;
import com.shy.db.service.AlbumPhotoService;
import com.shy.db.service.AlbumService;
import com.shy.db.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("${minaCp.name}/wx/album")
public class WxAlbumController {

    @Autowired
    private AlbumService albumService;
    @Autowired
    private AlbumPhotoService albumPhotoService;
    @Autowired
    private AdminService adminService;

    @GetMapping("/listV2")
    public Object getListV2(@RequestParam Integer shId, Integer type, @RequestParam(required = false) List<Integer> tagId,
                            @RequestParam(defaultValue = "0") Integer start, @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> map = albumService.getListForMina(shId, type, start, limit, tagId);
        return ResponseUtil.ok(map);
    }

    // 商会视频和活动相册
    @GetMapping("/getPhotoOrVideoList")
    public Object getPhotoOrVideoShootingTimeList(@RequestParam Integer shId, Integer type, @RequestParam String shootingTime, Integer tagId) {
        Map<String, Object> map = albumService.getPhotosOrVideoListByShootingTime(shId, type, shootingTime, tagId);
        return ResponseUtil.ok(map);
    }

    /**
     * @param
     * @return
     * @desc 根据id查看详情
     */
    @GetMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, Integer shId) {
        Map<String, Object> map = albumService.getDetail(id, shId, true);
        return ResponseUtil.ok(map);
    }

    /**
     * 滑动进入下一个相册
     *
     * @param shootingTime 当前相册拍摄时间
     * @param type         1照片 2视频
     * @param next         1下滑 -1上滑
     * @param shId         shId
     * @param id           当前相册id
     * @return 下一个相册
     */
    @GetMapping("next")
    public Object next(@RequestParam Date shootingTime, @RequestParam Integer type, @RequestParam Integer next,
                       @RequestParam(required = false) List<Integer> tagId,
                       @RequestParam Integer shId, @RequestParam Integer id) {
        TkAlbum album = albumService.getNext(shId, shootingTime, type, next, id, tagId);
        return ResponseUtil.ok(album);
    }

    @GetMapping("getAlbumTypeList")
    public Object getAlbumTypeList(@RequestParam Integer shId, Integer type) {
        List<XhyClassification> tagList = albumService.getAlbumTagList(shId, type);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", tagList);
        map.put("total", tagList.size());
        return ResponseUtil.ok(map);
    }

    @PostMapping("deletePhoto")
    public Object deletePhoto(@RequestParam List<Integer> ids, @RequestParam Integer shId, Integer albumId,Long userId) {
        if (ids.isEmpty()) {
            return ResponseUtil.badArgument();
        }
        Boolean isAdmin = adminService.getIsAdminByUserId(userId);
        if (!isAdmin) {
            throw new ValidateException("操作失败，您的权限不够");
        }
        int num = albumPhotoService.batchDelete(ids, shId, albumId);
        if (albumId != null) {
            albumService.updateOnlineWithPhotoCount(albumId);
        }

        return ResponseUtil.ok(num);
    }

    @PostMapping("/addPhoto")
    @Idempotent
    public Object addPhoto(TkAlbumPhoto photo) {
        if (photo.getAlbumId() == null || photo.getAlbumId() == 0) {
            throw new ValidateException("请先绑定相册");
        }
        if (photo.getShId() == null || StringUtils.isEmpty(photo.getPhoto())) {
            return ResponseUtil.badArgument();
        }
        Boolean isAdmin = adminService.getIsAdminByUserId(photo.getUserId());
        if (!isAdmin) {
            throw new ValidateException("操作失败，您的权限不够");
        }
        int num = albumPhotoService.add(photo);
        return ResponseUtil.ok(num);
    }

    @GetMapping("/getPhotoList")
    public Object getPhotoList(@RequestParam Integer shId, @RequestParam Integer albumId, @RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer size, String sortBy) {
        if (albumId == 0) {
            return new HashMap<>();
        }
        Map<String, Object> map = albumPhotoService.getList(shId, albumId, page, size, sortBy);
        return ResponseUtil.ok(map);
    }

}
