package com.shy.admin.controller;


import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.ZpAlbumDetail;
import com.shy.db.entity.TkAlbum;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.service.AlbumPhotoService;
import com.shy.db.service.AlbumService;
import com.shy.common.vo.HomeModuleItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author XQKJ_006
 */
@RestController
@RequestMapping("/admin/album")
public class AdminAlbumController {

    @Resource
    private AlbumService albumService;
    @Autowired
    private AlbumPhotoService albumPhotoService;

    @GetMapping("/list")
    public Object getList(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer limit,
                          Integer type, Boolean online, @RequestParam(defaultValue = "0") Integer branchId, Integer tagId,
                          @RequestParam(required = false) String keyword) {
        Map<String, Object> map = albumService.getList(shId, page, limit, branchId, type, online, tagId, keyword);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/updateTerm")
    public Object updateTerm(@RequestParam List<Integer> albumIds, @RequestParam Integer term,
                             @RequestShId Integer shId) {
        albumService.updateTerm(albumIds, term, shId);
        return ResponseUtil.ok();
    }

    /**
     * @param
     * @return
     * @desc 根据id查看详情
     */
    @GetMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        Map<String, Object> map = albumService.getDetail(id, shId, false);
        return ResponseUtil.ok(map);
    }


    @PostMapping("/{id}/delete")
    @AdminOperateLog(AdminOperateEnum.DELETE_ALBUM)
    public Object delete(@OperateLogParam @PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        int num = albumService.deleteLogic(id, shId);
        return ResponseUtil.ok(num);
    }

    /**
     *添加相册
     */
    @PostMapping("/addV2")
    @AdminOperateLog(AdminOperateEnum.PUBLISH_ALBUM)
    public Object addV2(@OperateLogParam @Validated ZpAlbumDetail album, @RequestShId Integer shId) {
        int num = albumService.addV2(album, shId);

        Map<String, Object> map = new HashMap<>();
        map.put("id", num);
        return ResponseUtil.ok(map);
    }

    /**
     *编辑相册
     */
    @PostMapping("/updateV2")
    @AdminOperateLog(AdminOperateEnum.EDIT_ALBUM)
    public Object updateV2(@OperateLogParam ZpAlbumDetail albumDetail, @RequestShId Integer shId) {
        if (albumDetail.getId() == null) {
            return ResponseUtil.badArgument();
        }

        albumService.update(albumDetail, shId);

        Map<String, Object> map = new HashMap<>();
        map.put("id", albumDetail.getId());
        return ResponseUtil.ok(map);
    }

    /**
     * 发布相册
     * @param album
     * @return
     */
    @PostMapping("/publish")
    @AdminOperateLog(AdminOperateEnum.PUBLISH_ALBUM)
    public Object publish(@OperateLogParam TkAlbum album, @RequestShId Integer shId) {
        if (album.getId() == null || album.getPublishStatus() == null) {
            return ResponseUtil.badArgument();
        }
        int num = albumService.publish(album, shId);

        return ResponseUtil.ok(num);
    }


    @GetMapping("/all")
    public Object all(@RequestShId Integer shId, @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime,
                      @RequestParam(defaultValue = "1") Integer type, @RequestParam(defaultValue = "false") Boolean filter,
                      @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "5") Integer size) {
        HashMap<Object, Object> vo = Maps.newHashMap();

        List<TkAlbum> albumList = albumService.findByShId(shId, startTime, endTime, type, filter);
        if (albumList.isEmpty()) {
            return ResponseUtil.ok(vo);
        }

        List<Integer> albumIds = albumList.stream().map(TkAlbum::getId).collect(Collectors.toList());

        PageHelper.startPage(page, size);
        List<TkAlbumPhoto> photos = albumPhotoService.getByShId(shId, startTime, endTime, type, filter, albumIds);

        vo.put("total", PageInfo.of(photos).getTotal());
        vo.put("list", photos);

        return ResponseUtil.ok(vo);
    }

    @PostMapping("ToMinaHome")
    public Object toMinaHome(@RequestParam Integer albumId, @RequestShId Integer shId) {
        TkAlbum album = albumService.findById(albumId, shId);
        if (album == null || !Objects.equals(album.getType(), 2)) {
            return ResponseUtil.badArgumentValue();
        }
        TkAlbum exist = albumService.getMinaHome(album.getShId());
        if (exist != null && !exist.getId().equals(albumId)) {
            exist.setMinaHome(false);
            albumService.updateById(exist);
        }
        album.setMinaHome(true);
        album.setUpdateTime(new Date());
        albumService.updateById(album);

        return ResponseUtil.ok();
    }

    @GetMapping("videos")
    public Object videos(@RequestShId Integer shId, @RequestParam List<Integer> videoIds) {
        if (videoIds.isEmpty()) {
            return ResponseUtil.ok();
        }
        List<HomeModuleItem> list = albumPhotoService.getVideoByIds(shId, videoIds);
        return ResponseUtil.ok(list);
    }

}
