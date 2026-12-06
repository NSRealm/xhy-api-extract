package com.shy.db.vo;

import com.shy.db.entity.TkPayMch;
import javax.persistence.Column;
import javax.validation.constraints.NotNull;
import java.util.List;

public class MallBookPayMchVo {
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 总账户信息
     */
    private TkPayMch mainAccount;
    /**
     * 子账户信息
     */
    private List<TkPayMch> subAccounts;

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 总账户信息
     */
    public void setMainAccount(final TkPayMch mainAccount) {
        this.mainAccount = mainAccount;
    }

    /**
     * 子账户信息
     */
    public void setSubAccounts(final List<TkPayMch> subAccounts) {
        this.subAccounts = subAccounts;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 总账户信息
     */
    public TkPayMch getMainAccount() {
        return this.mainAccount;
    }

    /**
     * 子账户信息
     */
    public List<TkPayMch> getSubAccounts() {
        return this.subAccounts;
    }
}
