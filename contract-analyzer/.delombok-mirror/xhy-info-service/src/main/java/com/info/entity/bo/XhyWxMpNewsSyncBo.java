package com.info.entity.bo;

import com.info.entity.po.XhyWxMpNewsSync;
import com.shy.common.dto.WxArticleInfoDto;
import com.shy.common.dto.WxSendSubDto;
import com.shy.common.util.JsonUtils;
import org.springframework.stereotype.Component;
import javax.persistence.Transient;
import java.util.Date;
import java.util.List;

/**
 * @author 
 * @since 2025-04-27
 */
@Component
public class XhyWxMpNewsSyncBo extends XhyWxMpNewsSync {
    @Transient
    private List<XhyArticleBo> articles;

    public void create(WxSendSubDto wxSendSubDto) {
        this.setShId(wxSendSubDto.getShId());
        this.setAppId(wxSendSubDto.getAppId());
        this.setArticleInfo(JsonUtils.objectToJson(wxSendSubDto.getArticleInfoList()));
        this.setSyncType(wxSendSubDto.getPreview());
        this.setOpenId(wxSendSubDto.getOpenId());
        this.setThumbImg(wxSendSubDto.getMpThumb());
        this.setPicCrop73(wxSendSubDto.getPicCrop2351());
        this.setPicCrop11(wxSendSubDto.getPicCrop11());
        this.setArticleType(wxSendSubDto.getArticleType());
        this.setSaveMt(wxSendSubDto.getSaveMt());
        this.setSendTime(wxSendSubDto.getSendTime());
        this.setResult(wxSendSubDto.getSendTime() == null ? 0 : -2);
        this.setCreateTime(new Date());
        this.setUpdateTime(new Date());
    }

    public List<WxArticleInfoDto> getArticleInfoList() {
        return JsonUtils.jsonToList(this.getArticleInfo(), WxArticleInfoDto.class);
    }

    public XhyWxMpNewsSyncBo() {
    }

    public List<XhyArticleBo> getArticles() {
        return this.articles;
    }

    public void setArticles(final List<XhyArticleBo> articles) {
        this.articles = articles;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyWxMpNewsSyncBo)) return false;
        final XhyWxMpNewsSyncBo other = (XhyWxMpNewsSyncBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$articles = this.getArticles();
        final Object other$articles = other.getArticles();
        if (this$articles == null ? other$articles != null : !this$articles.equals(other$articles)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyWxMpNewsSyncBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $articles = this.getArticles();
        result = result * PRIME + ($articles == null ? 43 : $articles.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyWxMpNewsSyncBo(articles=" + this.getArticles() + ")";
    }
}
