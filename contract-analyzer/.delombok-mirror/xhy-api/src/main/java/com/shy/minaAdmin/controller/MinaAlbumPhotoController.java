package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.service.AlbumPhotoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/11
 */
@RestController
@RequestMapping("minaAdmin/albumPhoto")
@Tag(name= "相册图片api")
public class MinaAlbumPhotoController {

    @Autowired
    private AlbumPhotoService albumPhotoService;

    @GetMapping("/list")
    @Operation(summary="相册图片列表")
    public Object getList(Integer shId, Integer albumId) {
        if (shId == null || albumId == null) {
            return ResponseUtil.badArgument();
        }

        Map<String, Object> map = albumPhotoService.getList(shId, albumId);

        if (null == map) {
            return ResponseUtil.ok();
        }

        return ResponseUtil.ok(map);
    }


    /**
     * @param
     * @return
     * @desc 根据id查看详情
     */
    @GetMapping("/{id}/detail")
    @Operation(summary="相册图片详情")
    public Object getDetail(@PathVariable(value = "id") Integer id) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        TkAlbumPhoto photo = albumPhotoService.getDetail(id);
        return ResponseUtil.ok(photo);
    }


    @PostMapping("/{id}/delete")
    @Operation(summary="删除相册图片")
    public Object delete(@PathVariable(value = "id") Integer id, Integer shId, Integer albumId) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        int num = albumPhotoService.deleteLogic(id, shId, albumId);

        if (num < 1) {
            return ResponseUtil.fail();
        }

        return ResponseUtil.ok(num);
    }


    @PostMapping("/update")
    @Operation(summary="编辑相册图片")
    public Object update(TkAlbumPhoto photo) {
        if (photo.getId() == null || photo.getShId() == null) {
            return ResponseUtil.badArgument();
        }

        int num = albumPhotoService.update(photo);

        if (num < 1) {
            return ResponseUtil.fail();
        }

        return ResponseUtil.ok(num);
    }


    @PostMapping("/add")
    @Operation(summary="添加相册图片")
    public Object add(TkAlbumPhoto photo) {
        if (photo.getShId() == null || StringUtils.isEmpty(photo.getPhoto())) {
            return ResponseUtil.badArgument();
        }

        int num = albumPhotoService.add(photo);

        if (num < 1) {
            return ResponseUtil.fail();
        }
        return ResponseUtil.ok(num);
    }
}
