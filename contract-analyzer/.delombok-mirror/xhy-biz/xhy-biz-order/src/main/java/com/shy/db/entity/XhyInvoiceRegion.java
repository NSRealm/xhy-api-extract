package com.shy.db.entity;

import java.io.Serializable;
import java.util.List;
import javax.persistence.*;

@Table(name = "`xhy_invoice_region`")
public class XhyInvoiceRegion implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    @Column(name = "`code`")
    private Integer code;
    @Column(name = "`name`")
    private String name;
    @Column(name = "`pid`")
    private String pid;
    @Transient
    private List<XhyInvoiceRegion> children;
    private static final long serialVersionUID = 1L;

    public XhyInvoiceRegion() {
    }

    public String getId() {
        return this.id;
    }

    public Integer getCode() {
        return this.code;
    }

    public String getName() {
        return this.name;
    }

    public String getPid() {
        return this.pid;
    }

    public List<XhyInvoiceRegion> getChildren() {
        return this.children;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public void setCode(final Integer code) {
        this.code = code;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setPid(final String pid) {
        this.pid = pid;
    }

    public void setChildren(final List<XhyInvoiceRegion> children) {
        this.children = children;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyInvoiceRegion)) return false;
        final XhyInvoiceRegion other = (XhyInvoiceRegion) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$code = this.getCode();
        final Object other$code = other.getCode();
        if (this$code == null ? other$code != null : !this$code.equals(other$code)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$pid = this.getPid();
        final Object other$pid = other.getPid();
        if (this$pid == null ? other$pid != null : !this$pid.equals(other$pid)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyInvoiceRegion;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $code = this.getCode();
        result = result * PRIME + ($code == null ? 43 : $code.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $pid = this.getPid();
        result = result * PRIME + ($pid == null ? 43 : $pid.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyInvoiceRegion(id=" + this.getId() + ", code=" + this.getCode() + ", name=" + this.getName() + ", pid=" + this.getPid() + ", children=" + this.getChildren() + ")";
    }
}
