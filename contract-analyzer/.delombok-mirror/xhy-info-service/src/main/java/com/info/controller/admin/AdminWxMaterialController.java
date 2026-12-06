package com.info.controller.admin;

import cn.hutool.core.io.FileUtil;
import com.info.entity.bo.XhyWxMpMaterialBo;
import com.info.service.WxMaterialService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/admin/${application.prefix}/wxMaterial")
@Tag(name = "微信公众号素材管理")
public class AdminWxMaterialController {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private WxMaterialService materialService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;

    @GetMapping("getMaterials")
    public Object getMaterialNews(String appId, @RequestShId Integer shId, @RequestParam(defaultValue = "4") Integer type, Boolean hasSync, String title,
                                  @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "4") Integer size) {
        if (StringUtils.isBlank(appId)) {
            return ResponseUtil.badArgument();
        }

        Map<String, Object> materialNews = materialService.getMaterials(appId, type, hasSync, shId, title, page, size);
        return ResponseUtil.ok(materialNews);
    }

    @PostMapping("syncMaterials")
    public Object syncMaterials(@RequestParam String appId, @RequestShId Integer shId) {
        if (!redisUtil.tryLock(Constants.MATERIAL_SYNC + appId, 60 * 60 * 1000)) {
            return ResponseUtil.fail(456, "素材正在努力同步中，请耐心等待！");
        }
        materialService.syncMaterials(appId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("publishDraft")
    public Object publishDraft(@RequestParam String appId, @RequestParam String articleId) {
        materialService.publishMaterial(appId, articleId);
        return ResponseUtil.ok();
    }

    @PostMapping("syncPublishList")
    public Object syncPublishList(@RequestParam String appId, @RequestShId Integer shId) {
        if (!redisUtil.tryLock(Constants.PUBLISH_LIST_SYNC + appId, 60 * 60 * 1000)) {
            return ResponseUtil.fail(456, "素材正在努力同步中，请耐心等待！");
        }
        materialService.syncPublishList(appId, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getPublishList")
    public Object getPublishList(@RequestParam String appId, String title, @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "4") Integer size) {
        return ResponseUtil.ok(materialService.getPublishList(appId, title, page, size));
    }

    @PostMapping("uploadImg")
    public Object uploadImg(@RequestParam MultipartFile img, @RequestParam String appId, @RequestShId Integer shId) throws IOException, WxErrorException {
        WxMpMaterialUploadResult result = materialService.uploadImg(img, appId);
        String originalFilename = img.getOriginalFilename();
        String suffix = FileUtil.getSuffix(originalFilename);
        String url = cosClientUtils.uploadFile(img.getBytes(), shId, CosFilePathEnum.MP_MATERIAL, suffix);
        result.setUrl(url);
        materialService.insertMaterial(appId, result);
        return ResponseUtil.ok(result.getMediaId());
    }

    @GetMapping("/getNewsByMediaId")
    public Object getNewsByMediaId(@RequestParam String mediaId) {
        XhyWxMpMaterialBo materialNews = materialService.getNewsByMediaId(mediaId);
        return ResponseUtil.ok(materialNews);
    }

}
