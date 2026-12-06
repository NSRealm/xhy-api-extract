package com.shy.common.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author lxl
 * @Description 表单选项
 * @createTime 2024年04月28日 10:33:00
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FormOption {
    /**
     * 选项id
     */
    private Integer id;
    /**
     * 选项文字 label
     */
    private String t;
    /**
     * 跳题的字段id jump
     */
    private String j;
    /**
     * 选项是否带输入框 input
     */
    private Integer i;
    /**
     * 选项是输入框提示语 placeholder
     */
    private String p;
    /**
     * 选项对应分值 value
     */
    private Double v;
    /**
     * 选项计数器 counter
     */
    private Integer c;
    /**
     * 选项对应金额 fee
     */
    private BigDecimal f;
    /**
     * 选项是否禁用 disabled
     */
    private Boolean d;
    /**
     * 证书使用，选项对应的模版页
     */
    private Integer page;
    private List<FormOption> children;

    public FormOption() {
    }

    /**
     * 选项id
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 选项文字 label
     */
    public String getT() {
        return this.t;
    }

    /**
     * 跳题的字段id jump
     */
    public String getJ() {
        return this.j;
    }

    /**
     * 选项是否带输入框 input
     */
    public Integer getI() {
        return this.i;
    }

    /**
     * 选项是输入框提示语 placeholder
     */
    public String getP() {
        return this.p;
    }

    /**
     * 选项对应分值 value
     */
    public Double getV() {
        return this.v;
    }

    /**
     * 选项计数器 counter
     */
    public Integer getC() {
        return this.c;
    }

    /**
     * 选项对应金额 fee
     */
    public BigDecimal getF() {
        return this.f;
    }

    /**
     * 选项是否禁用 disabled
     */
    public Boolean getD() {
        return this.d;
    }

    /**
     * 证书使用，选项对应的模版页
     */
    public Integer getPage() {
        return this.page;
    }

    public List<FormOption> getChildren() {
        return this.children;
    }

    /**
     * 选项id
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 选项文字 label
     */
    public void setT(final String t) {
        this.t = t;
    }

    /**
     * 跳题的字段id jump
     */
    public void setJ(final String j) {
        this.j = j;
    }

    /**
     * 选项是否带输入框 input
     */
    public void setI(final Integer i) {
        this.i = i;
    }

    /**
     * 选项是输入框提示语 placeholder
     */
    public void setP(final String p) {
        this.p = p;
    }

    /**
     * 选项对应分值 value
     */
    public void setV(final Double v) {
        this.v = v;
    }

    /**
     * 选项计数器 counter
     */
    public void setC(final Integer c) {
        this.c = c;
    }

    /**
     * 选项对应金额 fee
     */
    public void setF(final BigDecimal f) {
        this.f = f;
    }

    /**
     * 选项是否禁用 disabled
     */
    public void setD(final Boolean d) {
        this.d = d;
    }

    /**
     * 证书使用，选项对应的模版页
     */
    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setChildren(final List<FormOption> children) {
        this.children = children;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormOption)) return false;
        final FormOption other = (FormOption) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$i = this.getI();
        final Object other$i = other.getI();
        if (this$i == null ? other$i != null : !this$i.equals(other$i)) return false;
        final Object this$v = this.getV();
        final Object other$v = other.getV();
        if (this$v == null ? other$v != null : !this$v.equals(other$v)) return false;
        final Object this$c = this.getC();
        final Object other$c = other.getC();
        if (this$c == null ? other$c != null : !this$c.equals(other$c)) return false;
        final Object this$d = this.getD();
        final Object other$d = other.getD();
        if (this$d == null ? other$d != null : !this$d.equals(other$d)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$t = this.getT();
        final Object other$t = other.getT();
        if (this$t == null ? other$t != null : !this$t.equals(other$t)) return false;
        final Object this$j = this.getJ();
        final Object other$j = other.getJ();
        if (this$j == null ? other$j != null : !this$j.equals(other$j)) return false;
        final Object this$p = this.getP();
        final Object other$p = other.getP();
        if (this$p == null ? other$p != null : !this$p.equals(other$p)) return false;
        final Object this$f = this.getF();
        final Object other$f = other.getF();
        if (this$f == null ? other$f != null : !this$f.equals(other$f)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormOption;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $i = this.getI();
        result = result * PRIME + ($i == null ? 43 : $i.hashCode());
        final Object $v = this.getV();
        result = result * PRIME + ($v == null ? 43 : $v.hashCode());
        final Object $c = this.getC();
        result = result * PRIME + ($c == null ? 43 : $c.hashCode());
        final Object $d = this.getD();
        result = result * PRIME + ($d == null ? 43 : $d.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $t = this.getT();
        result = result * PRIME + ($t == null ? 43 : $t.hashCode());
        final Object $j = this.getJ();
        result = result * PRIME + ($j == null ? 43 : $j.hashCode());
        final Object $p = this.getP();
        result = result * PRIME + ($p == null ? 43 : $p.hashCode());
        final Object $f = this.getF();
        result = result * PRIME + ($f == null ? 43 : $f.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormOption(id=" + this.getId() + ", t=" + this.getT() + ", j=" + this.getJ() + ", i=" + this.getI() + ", p=" + this.getP() + ", v=" + this.getV() + ", c=" + this.getC() + ", f=" + this.getF() + ", d=" + this.getD() + ", page=" + this.getPage() + ", children=" + this.getChildren() + ")";
    }
}
