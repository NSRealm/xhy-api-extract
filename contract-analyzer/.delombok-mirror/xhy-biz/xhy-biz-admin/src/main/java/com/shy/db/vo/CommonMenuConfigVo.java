package com.shy.db.vo;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 协会常用清单及其产品可用候选，不包含当前管理人的原菜单授权。
 */
public class CommonMenuConfigVo {
    private Boolean configured;
    private List<Integer> selectedRouteIds;
    private List<Menu> candidates = new ArrayList<>();
    private List<Menu> unavailableSelections = new ArrayList<>();


    public static class Menu {
        /**
         * 快捷入口直接使用原菜单ID，与 sourceRouteId 相同，不是独立权限ID。
         */
        private Integer routeId;
        private Integer sourceRouteId;
        private String title;
        private String parentTitle;
        private String targetPath;
        private String unavailableReason;

        public Menu() {
        }

        /**
         * 快捷入口直接使用原菜单ID，与 sourceRouteId 相同，不是独立权限ID。
         */
        public Integer getRouteId() {
            return this.routeId;
        }

        public Integer getSourceRouteId() {
            return this.sourceRouteId;
        }

        public String getTitle() {
            return this.title;
        }

        public String getParentTitle() {
            return this.parentTitle;
        }

        public String getTargetPath() {
            return this.targetPath;
        }

        public String getUnavailableReason() {
            return this.unavailableReason;
        }

        /**
         * 快捷入口直接使用原菜单ID，与 sourceRouteId 相同，不是独立权限ID。
         */
        public void setRouteId(final Integer routeId) {
            this.routeId = routeId;
        }

        public void setSourceRouteId(final Integer sourceRouteId) {
            this.sourceRouteId = sourceRouteId;
        }

        public void setTitle(final String title) {
            this.title = title;
        }

        public void setParentTitle(final String parentTitle) {
            this.parentTitle = parentTitle;
        }

        public void setTargetPath(final String targetPath) {
            this.targetPath = targetPath;
        }

        public void setUnavailableReason(final String unavailableReason) {
            this.unavailableReason = unavailableReason;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof CommonMenuConfigVo.Menu)) return false;
            final CommonMenuConfigVo.Menu other = (CommonMenuConfigVo.Menu) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$routeId = this.getRouteId();
            final Object other$routeId = other.getRouteId();
            if (this$routeId == null ? other$routeId != null : !this$routeId.equals(other$routeId)) return false;
            final Object this$sourceRouteId = this.getSourceRouteId();
            final Object other$sourceRouteId = other.getSourceRouteId();
            if (this$sourceRouteId == null ? other$sourceRouteId != null : !this$sourceRouteId.equals(other$sourceRouteId)) return false;
            final Object this$title = this.getTitle();
            final Object other$title = other.getTitle();
            if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
            final Object this$parentTitle = this.getParentTitle();
            final Object other$parentTitle = other.getParentTitle();
            if (this$parentTitle == null ? other$parentTitle != null : !this$parentTitle.equals(other$parentTitle)) return false;
            final Object this$targetPath = this.getTargetPath();
            final Object other$targetPath = other.getTargetPath();
            if (this$targetPath == null ? other$targetPath != null : !this$targetPath.equals(other$targetPath)) return false;
            final Object this$unavailableReason = this.getUnavailableReason();
            final Object other$unavailableReason = other.getUnavailableReason();
            if (this$unavailableReason == null ? other$unavailableReason != null : !this$unavailableReason.equals(other$unavailableReason)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof CommonMenuConfigVo.Menu;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $routeId = this.getRouteId();
            result = result * PRIME + ($routeId == null ? 43 : $routeId.hashCode());
            final Object $sourceRouteId = this.getSourceRouteId();
            result = result * PRIME + ($sourceRouteId == null ? 43 : $sourceRouteId.hashCode());
            final Object $title = this.getTitle();
            result = result * PRIME + ($title == null ? 43 : $title.hashCode());
            final Object $parentTitle = this.getParentTitle();
            result = result * PRIME + ($parentTitle == null ? 43 : $parentTitle.hashCode());
            final Object $targetPath = this.getTargetPath();
            result = result * PRIME + ($targetPath == null ? 43 : $targetPath.hashCode());
            final Object $unavailableReason = this.getUnavailableReason();
            result = result * PRIME + ($unavailableReason == null ? 43 : $unavailableReason.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "CommonMenuConfigVo.Menu(routeId=" + this.getRouteId() + ", sourceRouteId=" + this.getSourceRouteId() + ", title=" + this.getTitle() + ", parentTitle=" + this.getParentTitle() + ", targetPath=" + this.getTargetPath() + ", unavailableReason=" + this.getUnavailableReason() + ")";
        }
    }


    public static class SaveRequest {
        @JsonDeserialize(using = IntegerValueDeserializer.class)
        private Integer shId;
        @JsonDeserialize(contentUsing = IntegerValueDeserializer.class)
        private List<Integer> routeIds;

        public SaveRequest() {
        }

        public Integer getShId() {
            return this.shId;
        }

        public List<Integer> getRouteIds() {
            return this.routeIds;
        }

        @JsonDeserialize(using = IntegerValueDeserializer.class)
        public void setShId(final Integer shId) {
            this.shId = shId;
        }

        @JsonDeserialize(contentUsing = IntegerValueDeserializer.class)
        public void setRouteIds(final List<Integer> routeIds) {
            this.routeIds = routeIds;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof CommonMenuConfigVo.SaveRequest)) return false;
            final CommonMenuConfigVo.SaveRequest other = (CommonMenuConfigVo.SaveRequest) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$shId = this.getShId();
            final Object other$shId = other.getShId();
            if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
            final Object this$routeIds = this.getRouteIds();
            final Object other$routeIds = other.getRouteIds();
            if (this$routeIds == null ? other$routeIds != null : !this$routeIds.equals(other$routeIds)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof CommonMenuConfigVo.SaveRequest;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $shId = this.getShId();
            result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
            final Object $routeIds = this.getRouteIds();
            result = result * PRIME + ($routeIds == null ? 43 : $routeIds.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "CommonMenuConfigVo.SaveRequest(shId=" + this.getShId() + ", routeIds=" + this.getRouteIds() + ")";
        }
    }


    /**
     * ID 不接受字符串、小数或布尔值的隐式转换。
     */
    public static class IntegerValueDeserializer extends JsonDeserializer<Integer> {
        @Override
        public Integer deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            if (parser.currentToken() != JsonToken.VALUE_NUMBER_INT) {
                return (Integer) context.handleUnexpectedToken(Integer.class, parser);
            }
            return parser.getIntValue();
        }
    }

    public CommonMenuConfigVo() {
    }

    public Boolean getConfigured() {
        return this.configured;
    }

    public List<Integer> getSelectedRouteIds() {
        return this.selectedRouteIds;
    }

    public List<Menu> getCandidates() {
        return this.candidates;
    }

    public List<Menu> getUnavailableSelections() {
        return this.unavailableSelections;
    }

    public void setConfigured(final Boolean configured) {
        this.configured = configured;
    }

    public void setSelectedRouteIds(final List<Integer> selectedRouteIds) {
        this.selectedRouteIds = selectedRouteIds;
    }

    public void setCandidates(final List<Menu> candidates) {
        this.candidates = candidates;
    }

    public void setUnavailableSelections(final List<Menu> unavailableSelections) {
        this.unavailableSelections = unavailableSelections;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommonMenuConfigVo)) return false;
        final CommonMenuConfigVo other = (CommonMenuConfigVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$configured = this.getConfigured();
        final Object other$configured = other.getConfigured();
        if (this$configured == null ? other$configured != null : !this$configured.equals(other$configured)) return false;
        final Object this$selectedRouteIds = this.getSelectedRouteIds();
        final Object other$selectedRouteIds = other.getSelectedRouteIds();
        if (this$selectedRouteIds == null ? other$selectedRouteIds != null : !this$selectedRouteIds.equals(other$selectedRouteIds)) return false;
        final Object this$candidates = this.getCandidates();
        final Object other$candidates = other.getCandidates();
        if (this$candidates == null ? other$candidates != null : !this$candidates.equals(other$candidates)) return false;
        final Object this$unavailableSelections = this.getUnavailableSelections();
        final Object other$unavailableSelections = other.getUnavailableSelections();
        if (this$unavailableSelections == null ? other$unavailableSelections != null : !this$unavailableSelections.equals(other$unavailableSelections)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommonMenuConfigVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $configured = this.getConfigured();
        result = result * PRIME + ($configured == null ? 43 : $configured.hashCode());
        final Object $selectedRouteIds = this.getSelectedRouteIds();
        result = result * PRIME + ($selectedRouteIds == null ? 43 : $selectedRouteIds.hashCode());
        final Object $candidates = this.getCandidates();
        result = result * PRIME + ($candidates == null ? 43 : $candidates.hashCode());
        final Object $unavailableSelections = this.getUnavailableSelections();
        result = result * PRIME + ($unavailableSelections == null ? 43 : $unavailableSelections.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommonMenuConfigVo(configured=" + this.getConfigured() + ", selectedRouteIds=" + this.getSelectedRouteIds() + ", candidates=" + this.getCandidates() + ", unavailableSelections=" + this.getUnavailableSelections() + ")";
    }
}
