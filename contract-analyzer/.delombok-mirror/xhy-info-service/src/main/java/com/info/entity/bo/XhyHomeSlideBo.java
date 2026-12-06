package com.info.entity.bo;

import com.info.entity.po.XhyHomeSlide;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-04-23
 */
@Component
public class XhyHomeSlideBo extends XhyHomeSlide {
    private Integer categorySn;
    private String remoteUrl;
    private String foreword;

    public XhyHomeSlideBo() {
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getRemoteUrl() {
        return this.remoteUrl;
    }

    public String getForeword() {
        return this.foreword;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setRemoteUrl(final String remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyHomeSlideBo)) return false;
        final XhyHomeSlideBo other = (XhyHomeSlideBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$remoteUrl = this.getRemoteUrl();
        final Object other$remoteUrl = other.getRemoteUrl();
        if (this$remoteUrl == null ? other$remoteUrl != null : !this$remoteUrl.equals(other$remoteUrl)) return false;
        final Object this$foreword = this.getForeword();
        final Object other$foreword = other.getForeword();
        if (this$foreword == null ? other$foreword != null : !this$foreword.equals(other$foreword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyHomeSlideBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $remoteUrl = this.getRemoteUrl();
        result = result * PRIME + ($remoteUrl == null ? 43 : $remoteUrl.hashCode());
        final Object $foreword = this.getForeword();
        result = result * PRIME + ($foreword == null ? 43 : $foreword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyHomeSlideBo(categorySn=" + this.getCategorySn() + ", remoteUrl=" + this.getRemoteUrl() + ", foreword=" + this.getForeword() + ")";
    }
}
