package com.shy.pcWeb.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.AlbumPhotoService;
import com.shy.db.service.AlbumService;
import com.shy.common.vo.HomeModuleItem;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 官网相册api
 * @createTime 2023年08月17日 10:03:00
 */
@RestController
@RequestMapping("pcWeb/album")
@Tag(name= "官网相册api")
public class PcAlbumController {

    @Autowired
    private AlbumService albumService;
    @Autowired
    private AlbumPhotoService photoService;

    @GetMapping("list")
    public Object list(@DomainMapping Integer mappingShId, Integer tagId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = albumService.getAlbumListForPc(mappingShId, tagId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("videos")
    public Object videos(@DomainMapping Integer mappingShId, @RequestParam List<Integer> videoIds) {
        if (videoIds.isEmpty()) {
            return ResponseUtil.ok();
        }
        List<HomeModuleItem> list = photoService.getVideoByIds(mappingShId, videoIds);
        return ResponseUtil.ok(list);
    }

    @GetMapping("photos")
    public Object photos(@DomainMapping Integer mappingShId,@RequestParam Integer albumId,
                         @RequestParam(defaultValue = "1")Integer page,@RequestParam(defaultValue = "10")Integer size){
        Map<String, Object> map = albumService.getPcAlbumPhotoList(mappingShId, albumId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, Integer shId) {
        Map<String, Object> map = albumService.getDetail(id, shId, true);
        return ResponseUtil.ok(map);
    }

}
