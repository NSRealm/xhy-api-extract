package com.es.entity.es;

import com.es.config.shardRule.TenantContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EsAttribute {
    @Value("${es.article.index}")
    private String articleIndex;
    @Value("${es.infoSet.index}")
    private String infoSetIndex;
    @Value("${es.member.index}")
    private String memberIndex;

    public String getInfoSetShardIndex() {
        if (TenantContext.getCurrentShId() == null) {
            return infoSetIndex;
        } else {
            Integer shId = TenantContext.getCurrentShId();
            return infoSetIndex + (shId == 500 ? "_" + shId : "_0");
        }
    }

    public EsAttribute() {
    }

    public String getArticleIndex() {
        return this.articleIndex;
    }

    public String getInfoSetIndex() {
        return this.infoSetIndex;
    }

    public String getMemberIndex() {
        return this.memberIndex;
    }

    public void setArticleIndex(final String articleIndex) {
        this.articleIndex = articleIndex;
    }

    public void setInfoSetIndex(final String infoSetIndex) {
        this.infoSetIndex = infoSetIndex;
    }

    public void setMemberIndex(final String memberIndex) {
        this.memberIndex = memberIndex;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EsAttribute)) return false;
        final EsAttribute other = (EsAttribute) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$articleIndex = this.getArticleIndex();
        final Object other$articleIndex = other.getArticleIndex();
        if (this$articleIndex == null ? other$articleIndex != null : !this$articleIndex.equals(other$articleIndex)) return false;
        final Object this$infoSetIndex = this.getInfoSetIndex();
        final Object other$infoSetIndex = other.getInfoSetIndex();
        if (this$infoSetIndex == null ? other$infoSetIndex != null : !this$infoSetIndex.equals(other$infoSetIndex)) return false;
        final Object this$memberIndex = this.getMemberIndex();
        final Object other$memberIndex = other.getMemberIndex();
        if (this$memberIndex == null ? other$memberIndex != null : !this$memberIndex.equals(other$memberIndex)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof EsAttribute;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $articleIndex = this.getArticleIndex();
        result = result * PRIME + ($articleIndex == null ? 43 : $articleIndex.hashCode());
        final Object $infoSetIndex = this.getInfoSetIndex();
        result = result * PRIME + ($infoSetIndex == null ? 43 : $infoSetIndex.hashCode());
        final Object $memberIndex = this.getMemberIndex();
        result = result * PRIME + ($memberIndex == null ? 43 : $memberIndex.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "EsAttribute(articleIndex=" + this.getArticleIndex() + ", infoSetIndex=" + this.getInfoSetIndex() + ", memberIndex=" + this.getMemberIndex() + ")";
    }
}
