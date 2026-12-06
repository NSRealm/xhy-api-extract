package com.info.entity.bo;

import com.info.entity.po.XhyWxMpMenu;
import me.chanjar.weixin.mp.bean.menu.WxMpSelfMenuInfo;
import org.springframework.stereotype.Component;
import javax.persistence.Transient;
import java.util.List;

/**
 * @author 
 * @since 2025-06-19
 */
@Component
public class XhyWxMpMenuBo extends XhyWxMpMenu {
    @Transient
    private List<XhyWxMpMenuBo> subMenu;

    public void copyFrom(WxMpSelfMenuInfo.WxMpSelfMenuButton source) {
        setMediaId(source.getMediaId());
        setName(source.getName());
        setUrl(source.getUrl());
        setType(source.getType());
        setKey(source.getKey());
        setArticleId(source.getArticleId());
        setPagePath(source.getPagePath());
        setContent(source.getValue());
    }

    public XhyWxMpMenuBo() {
    }

    public List<XhyWxMpMenuBo> getSubMenu() {
        return this.subMenu;
    }

    public void setSubMenu(final List<XhyWxMpMenuBo> subMenu) {
        this.subMenu = subMenu;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyWxMpMenuBo)) return false;
        final XhyWxMpMenuBo other = (XhyWxMpMenuBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subMenu = this.getSubMenu();
        final Object other$subMenu = other.getSubMenu();
        if (this$subMenu == null ? other$subMenu != null : !this$subMenu.equals(other$subMenu)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyWxMpMenuBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subMenu = this.getSubMenu();
        result = result * PRIME + ($subMenu == null ? 43 : $subMenu.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyWxMpMenuBo(subMenu=" + this.getSubMenu() + ")";
    }
}
