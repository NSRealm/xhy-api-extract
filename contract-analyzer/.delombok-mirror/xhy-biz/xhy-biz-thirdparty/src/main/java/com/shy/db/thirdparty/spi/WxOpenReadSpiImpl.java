package com.shy.db.thirdparty.spi;

import com.shy.common.dto.XhyUserMpOpenId;
import com.shy.common.wechat.XhyWxOpenService;
import com.shy.db.dao.ZpWxMpAuthorizeMapper;
import com.shy.db.dao.ZpWxOpenFansMapper;
import com.shy.db.entity.ZpWxMpAuthorize;
import com.shy.db.entity.ZpWxOpenFans;
import com.shy.db.spi.wx.WxOpenReadSpi;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpTemplateMsgService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WxOpenReadSpiImpl implements WxOpenReadSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxOpenReadSpiImpl.class);
    @Autowired
    private ZpWxMpAuthorizeMapper zpWxMpAuthorizeMapper;
    @Autowired
    private ZpWxOpenFansMapper zpWxOpenFansMapper;
    @Autowired
    private XhyWxOpenService xhyWxOpenService;

    @Override
    public String getMpAppIdByShId(Integer shId, int type) {
        if (shId == null) {
            return null;
        }
        Example example = new Example(ZpWxMpAuthorize.class);
        example.createCriteria().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("authorized", true);
        example.orderBy("updateTime").desc();
        ZpWxMpAuthorize auth = zpWxMpAuthorizeMapper.selectOneByExample(example);
        return auth == null ? null : auth.getAppId();
    }

    @Override
    public String getMpOpenIdByUnionId(String unionId, String appId) {
        if (unionId == null || unionId.isEmpty() || appId == null || appId.isEmpty()) {
            return null;
        }
        Example example = new Example(ZpWxOpenFans.class);
        example.createCriteria().andEqualTo("unionId", unionId).andEqualTo("appId", appId);
        ZpWxOpenFans fans = zpWxOpenFansMapper.selectOneByExample(example);
        return fans == null ? null : fans.getOpenId();
    }

    @Override
    public Map<Long, String> getMpOpenIdByUserIds(Integer shId, List<Long> userIds, String appId) {
        if (shId == null || userIds == null || userIds.isEmpty() || appId == null || appId.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyUserMpOpenId> items = zpWxOpenFansMapper.getMpOpenIdByUserIds(shId, userIds, appId);
        if (items == null || items.isEmpty()) {
            return Collections.emptyMap();
        }
        return items.stream().filter(Objects::nonNull).filter(e -> e.getUserId() != null && e.getMpOpenId() != null).collect(Collectors.toMap(XhyUserMpOpenId::getUserId, XhyUserMpOpenId::getMpOpenId, (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public String getMpTemplateId(String appId, String templateTitle) {
        if (appId == null || appId.isEmpty() || templateTitle == null || templateTitle.isEmpty()) {
            return null;
        }
        WxMpTemplateMsgService templateMsgService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getTemplateMsgService();
        try {
            List<WxMpTemplate> templateList = templateMsgService.getAllPrivateTemplate();
            Optional<WxMpTemplate> template = templateList.stream().filter(e -> templateTitle.equals(e.getTitle())).findFirst();
            return template.map(WxMpTemplate::getTemplateId).orElse(null);
        } catch (WxErrorException e) {
            log.error("获取模板消息模版失败，appId:{},title:{},msg:{}", appId, templateTitle, e.getMessage());
        } catch (Exception e) {
            log.error("获取模板消息模版异常，appId:{},title:{}", appId, templateTitle, e);
        }
        return null;
    }
}
