package com.shy.open.thirdPlatform.dto;

import java.util.List;

/**
 * @author lxl
 * @Description 返回证书字段信息
 * @createTime 2023年01月10日 17:21:00
 */
public class CertPermit {
    private Long id;
    private String name;
    private List<PermitLevel> levels;

    public CertPermit() {
    }

    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public List<PermitLevel> getLevels() {
        return this.levels;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setLevels(final List<PermitLevel> levels) {
        this.levels = levels;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertPermit)) return false;
        final CertPermit other = (CertPermit) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$levels = this.getLevels();
        final Object other$levels = other.getLevels();
        if (this$levels == null ? other$levels != null : !this$levels.equals(other$levels)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertPermit;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $levels = this.getLevels();
        result = result * PRIME + ($levels == null ? 43 : $levels.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertPermit(id=" + this.getId() + ", name=" + this.getName() + ", levels=" + this.getLevels() + ")";
    }
}
