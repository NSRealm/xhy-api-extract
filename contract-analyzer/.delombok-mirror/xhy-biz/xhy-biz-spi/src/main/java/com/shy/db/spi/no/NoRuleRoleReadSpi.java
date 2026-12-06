package com.shy.db.spi.no;

import java.util.List;
import java.util.Map;

/**
 * 编号规则配置所需的职级只读数据，由 member 域实现（{@link com.shy.db.member.spi.NoRuleRoleReadSpiImpl}）。
 */
public interface NoRuleRoleReadSpi {
    List<NoRuleRoleItem> listJobLevelsForNoConfig(Integer shId);

    Map<Integer, String> getRoleNamesByIds(List<Integer> roleIds);


    class NoRuleRoleItem {
        private Integer id;
        private String roleName;
        private Integer roleCode;

        public Integer getId() {
            return this.id;
        }

        public String getRoleName() {
            return this.roleName;
        }

        public Integer getRoleCode() {
            return this.roleCode;
        }

        public void setId(final Integer id) {
            this.id = id;
        }

        public void setRoleName(final String roleName) {
            this.roleName = roleName;
        }

        public void setRoleCode(final Integer roleCode) {
            this.roleCode = roleCode;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof NoRuleRoleReadSpi.NoRuleRoleItem)) return false;
            final NoRuleRoleReadSpi.NoRuleRoleItem other = (NoRuleRoleReadSpi.NoRuleRoleItem) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$roleCode = this.getRoleCode();
            final Object other$roleCode = other.getRoleCode();
            if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
            final Object this$roleName = this.getRoleName();
            final Object other$roleName = other.getRoleName();
            if (this$roleName == null ? other$roleName != null : !this$roleName.equals(other$roleName)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof NoRuleRoleReadSpi.NoRuleRoleItem;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $roleCode = this.getRoleCode();
            result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
            final Object $roleName = this.getRoleName();
            result = result * PRIME + ($roleName == null ? 43 : $roleName.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "NoRuleRoleReadSpi.NoRuleRoleItem(id=" + this.getId() + ", roleName=" + this.getRoleName() + ", roleCode=" + this.getRoleCode() + ")";
        }

        public NoRuleRoleItem() {
        }

        public NoRuleRoleItem(final Integer id, final String roleName, final Integer roleCode) {
            this.id = id;
            this.roleName = roleName;
            this.roleCode = roleCode;
        }
    }
}
