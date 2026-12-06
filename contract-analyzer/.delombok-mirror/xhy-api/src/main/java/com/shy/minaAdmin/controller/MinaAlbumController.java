package com.shy.minaAdmin.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.annotation.NeedSecCheck;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.ZpAlbumDetail;
import com.shy.db.entity.TkAlbum;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.AlbumService;
import com.shy.db.service.ClassificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/11
 */
@RestController
@RequestMapping("minaAdmin/album")
@Tag(name= "商会相册api")
public class MinaAlbumController {

    @Autowired
    private AlbumService albumService;

    @Autowired
    private ClassificationService classificationService;

    @GetMapping("/list")
    @Operation(summary="相册列表")
    public Object getList(Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                          Integer type, Boolean online, Integer branchId, Integer tagId) {
        if (shId == null) {
            return ResponseUtil.badArgument();
        }
        Map<String, Object> map = albumService.getList(shId, page, size, branchId, type, online, tagId, null);

        return ResponseUtil.ok(map);
    }

    @GetMapping("/{id}/detail")
    @Operation(summary="相册详情")
    public Object getDetail(@PathVariable(value = "id") Integer id, Integer shId) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        Map<String, Object> map = albumService.getDetail(id, shId, false);

        return ResponseUtil.ok(map);
    }

    @PostMapping("/{id}/delete")
    @Operation(summary="删除相册")
    public Object delete(@PathVariable(value = "id") Integer id, Integer shId) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }
        int num = albumService.deleteLogic(id, shId);

        if (num < 1) {
            return ResponseUtil.fail();
        }

        return ResponseUtil.ok(num);
    }

    @PostMapping("/publish")
    @Operation(summary="发布相册")
    public Object publish(TkAlbum album) {
        if (album.getId() == null || album.getShId() == null || album.getPublishStatus() == null) {
            return ResponseUtil.badArgument();
        }

        int num = albumService.publish(album);

        if (num < 1) {
            return ResponseUtil.fail();
        }

        return ResponseUtil.ok(num);
    }

    @GetMapping("/all")
    @Operation(summary="相册素材")
    public Object all(Integer shId, @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime,
                      @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        if (shId == null) {
            return ResponseUtil.badArgumentValue();
        }
        HashMap<Object, Object> vo = Maps.newHashMap();

        PageHelper.startPage(page, size);
        List<TkAlbum> albumList = albumService.findByShId(shId, startTime, endTime, 1, false);

        if (albumList == null || albumList.isEmpty()) {
            return ResponseUtil.ok(vo);
        }

        List<Integer> albumIds = albumList.stream().map(TkAlbum::getId).collect(Collectors.toList());

        List<TkAlbumPhoto> photos = albumService.findPhotosByAlbumIds(albumIds);

        Map<Integer, List<TkAlbumPhoto>> photoMap = photos.stream().collect(Collectors.groupingBy(TkAlbumPhoto::getAlbumId));

        for (TkAlbum album : albumList) {
            if (photoMap.containsKey(album.getId())) {
                album.setPhotos(photoMap.get(album.getId()));
            }
        }

        vo.put("total", PageInfo.of(albumList).getTotal());
        vo.put("list", albumList);

        return ResponseUtil.ok(vo);
    }


    // 有照片的描述和上下线控制
    @PostMapping("/addV2")
    @NeedSecCheck
    public Object addV2(@Validated ZpAlbumDetail album) {

        int num = albumService.addV2(album);

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("id", num);
        return ResponseUtil.ok(map);
    }


    // 有照片的描述和上下线控制
    @PostMapping("/updateV2")
    @NeedSecCheck
    public Object updateV2(ZpAlbumDetail albumDetail) {
        if (albumDetail.getId() == null || albumDetail.getShId() == null) {
            return ResponseUtil.badArgument();
        }

        int num = albumService.update(albumDetail);

        if (num < 1) {
            return ResponseUtil.fail();
        }

        TkAlbum album = albumService.findById(albumDetail.getId());
        Map<String, Object> map = new HashMap<>();
        map.put("id", albumDetail.getId());
        return ResponseUtil.ok(map);
    }

    @GetMapping("getAlbumTypeList")
    public Object getAlbumTypeList(@RequestParam Integer shId) {
        List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.ALBUM.getType(), null);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", tagList);
        map.put("total", tagList.size());
        return ResponseUtil.ok(map);
    }
}
