package com.shy.db.bo;

import com.shy.db.enums.MinaBottomTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 小程序底部导航栏配置bo
 * @author ：ZhaoYuhao
 * @date   ：2025/7/24 12:14
 */
@Schema(description = "小程序底部导航栏配置bo")
public class MinaBottomConfigBo implements Serializable {
    /**
     * 导航栏名称
     */
    @Schema(description = "导航栏名称")
    private String title;
    /**
     * 导航栏路径
     */
    @Schema(description = "导航栏路径")
    private String path;
    /**
     * 导航栏类型
     */
    @Schema(description = "导航栏类型")
    private String type;
    /**
     * 是否展示
     */
    @Schema(description = "是否展示")
    private Boolean isShow;

    public MinaBottomConfigBo(MinaBottomTypeEnum typeEnum) {
        this.title = typeEnum.getTitle();
        this.path = typeEnum.getPath();
        this.type = typeEnum.getType();
        this.isShow = true;
    }

    /**
     * 获取初始化配置项
     * @return
     */
    public static List<MinaBottomConfigBo> initList() {
        List<MinaBottomConfigBo> bos = new ArrayList<>();
        for (MinaBottomTypeEnum value : MinaBottomTypeEnum.values()) {
            bos.add(new MinaBottomConfigBo(value));
        }
        return bos;
    }

    /**
     * 导航栏名称
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 导航栏路径
     */
    public String getPath() {
        return this.path;
    }

    /**
     * 导航栏类型
     */
    public String getType() {
        return this.type;
    }

    /**
     * 是否展示
     */
    public Boolean getIsShow() {
        return this.isShow;
    }

    /**
     * 导航栏名称
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 导航栏路径
     */
    public void setPath(final String path) {
        this.path = path;
    }

    /**
     * 导航栏类型
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * 是否展示
     */
    public void setIsShow(final Boolean isShow) {
        this.isShow = isShow;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MinaBottomConfigBo)) return false;
        final MinaBottomConfigBo other = (MinaBottomConfigBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isShow = this.getIsShow();
        final Object other$isShow = other.getIsShow();
        if (this$isShow == null ? other$isShow != null : !this$isShow.equals(other$isShow)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$path = this.getPath();
        final Object other$path = other.getPath();
        if (this$path == null ? other$path != null : !this$path.equals(other$path)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MinaBottomConfigBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isShow = this.getIsShow();
        result = result * PRIME + ($isShow == null ? 43 : $isShow.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $path = this.getPath();
        result = result * PRIME + ($path == null ? 43 : $path.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MinaBottomConfigBo(title=" + this.getTitle() + ", path=" + this.getPath() + ", type=" + this.getType() + ", isShow=" + this.getIsShow() + ")";
    }

    public MinaBottomConfigBo() {
    }
}
