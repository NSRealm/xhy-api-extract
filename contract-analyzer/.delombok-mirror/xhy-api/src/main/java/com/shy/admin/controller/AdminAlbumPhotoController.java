package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.service.AlbumPhotoService;
import com.shy.db.service.AlbumService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author XQKJ_006
 */
@RestController
@RequestMapping("/admin/album_photo")
public class AdminAlbumPhotoController {

    @Resource
    private AlbumPhotoService albumPhotoService;
    @Autowired
    private AlbumService albumService;

    @GetMapping("/list")
    public Object getList(@RequestShId Integer shId, @RequestParam Integer albumId) {
        Map<String, Object> map = albumPhotoService.getList(shId, albumId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("updateSort")
    public Object updateSort(@RequestBody List<TkAlbumPhoto> photos, @RequestShId Integer shId) {
        albumPhotoService.updateSort(photos, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    public Object delete(@RequestParam List<Integer> ids, @RequestShId Integer shId, Integer albumId) {
        if (ids.isEmpty()) {
            return ResponseUtil.badArgument();
        }

        int num = albumPhotoService.batchDelete(ids, shId, albumId);
        if (albumId != null) {
            albumService.updateOnlineWithPhotoCount(albumId);
        }

        return ResponseUtil.ok(num);
    }

    @PostMapping("online")
    public Object online(@RequestParam List<Integer> ids, @RequestParam(defaultValue = "1") Integer online,
                         Integer albumId, @RequestShId Integer shId) {
        if (ids.isEmpty()) {
            return ResponseUtil.badArgument();
        }
        // 相册 id 来自前端，更新计数前确认属于当前租户
        if (albumId != null && albumService.findById(albumId, shId) == null) {
            return ResponseUtil.badArgument();
        }

        int num = albumPhotoService.batchOnline(ids, online, shId);
        if (albumId != null && online == 0) {
            albumService.updateOnlineWithPhotoCount(albumId);
        }
        return ResponseUtil.ok(num);
    }


    @PostMapping("/update")
    public Object update(TkAlbumPhoto photo, @RequestShId Integer shId) {
        if (photo.getId() == null) {
            return ResponseUtil.badArgument();
        }
        int num = albumPhotoService.update(photo, shId);
        if (num == 1 && Integer.valueOf(0).equals(photo.getOnline()) && photo.getAlbumId() != null) {
            albumService.updateOnlineWithPhotoCount(photo.getAlbumId());
        }
        return ResponseUtil.ok(num);
    }


    @PostMapping("/add")
    public Object add(TkAlbumPhoto photo, @RequestShId Integer shId) {
        if (StringUtils.isEmpty(photo.getPhoto())) {
            return ResponseUtil.badArgument();
        }
        int num = albumPhotoService.add(photo, shId);
        return ResponseUtil.ok(num);
    }

}
