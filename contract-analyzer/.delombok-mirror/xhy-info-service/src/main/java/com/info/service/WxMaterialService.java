package com.info.service;

import com.info.entity.bo.XhyWxMpMaterialBo;
import com.info.entity.bo.XhyWxMpMenuBo;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWxMpMenu;
import com.shy.common.dto.WxArticleInfoDto;
import com.shy.common.entity.WxMpMaterialNews;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpFreePublishService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
public interface WxMaterialService {


    void syncMaterials(String appId, Integer shId);

    Map<String, Object> getMaterials(String appId, Integer type, Boolean hasSync, Integer shId, String title, Integer page, Integer size);

    void batchUpdateMaterial(List<XhyWxMpMaterialBo> materials);

    void syncPublishList(WxMpFreePublishService freePublishService, String appId, Integer shId);

    void insertMaterial(String appId, WxMpMaterialUploadResult result);

    XhyPage<XhyWxMpMaterialBo> getPublishList(String appId, String title, Integer page, Integer size);

    void updateMassSyncResult(String appId, Long msgId, String status);

    XhyWxMpMaterialBo getNewsByMediaId(String mediaId);

    @Async("heavyTaskExecutor")
    void sendWxMpNews(Integer shId, String appId, List<WxArticleInfoDto> articleInfoList, String openId, Integer articleType,
                      Integer preview, Boolean saveMt, String mpThumb, int syncId, String picCrop11, String picCrop2351);


    List<WxMpMaterialNews> getMaterialNews(String appId, Integer page,
                                           Integer size);

    void publishMaterial(String appId, String articleId);

    String getNewsByMediaId(String appId, String mediaId, String title);

    void syncPublishList(String appId, Integer shId);

    WxMpMaterialUploadResult uploadImg(MultipartFile img, String appId) throws IOException, WxErrorException;

    void initMenu(String appId) throws WxErrorException;

    List<XhyWxMpMenuBo> getMenu(String mpAppId);

    void saveMenu(List<XhyWxMpMenuBo> menu, String mpAppId) throws UnsupportedEncodingException, WxErrorException;

    XhyWxMpMenu getMenuByKey(String eventKey);
}
