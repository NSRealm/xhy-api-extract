package com.shy.db.vo;

import com.shy.common.bo.InvoiceRecordBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.db.entity.XhySignUpUser;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class SignUpByAdminVo implements TenantShIdBody {
    private Integer shId;
    private List<XhySignUpUser> signUpUserList;
    private Long suId;
    private BigDecimal cost;
    private Boolean hasPayed = false;
    private String payTicket;
    private Boolean recoverExist = true;
    private Long groupId;
    private List<Long> tagIds;
    private List<Long> agendaIds;
    /**
     * 管理员备注
     */
    private String adminNote;
    /**
     * 是否合并订单
     */
    private Boolean mergeOrder = false;
    /**
     * 是否通知参会者（短信/站内消息等）；未传或为 null 时默认通知，与历史行为一致
     */
    private Boolean notifyAttendees;
    private InvoiceRecordBo invoiceRecord;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SignUpByAdminVo that = (SignUpByAdminVo) o;
        return Objects.equals(shId, that.shId) && Objects.equals(signUpUserList, that.signUpUserList) && Objects.equals(suId, that.suId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shId, signUpUserList, suId);
    }

    public SignUpByAdminVo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<XhySignUpUser> getSignUpUserList() {
        return this.signUpUserList;
    }

    public Long getSuId() {
        return this.suId;
    }

    public BigDecimal getCost() {
        return this.cost;
    }

    public Boolean getHasPayed() {
        return this.hasPayed;
    }

    public String getPayTicket() {
        return this.payTicket;
    }

    public Boolean getRecoverExist() {
        return this.recoverExist;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public List<Long> getTagIds() {
        return this.tagIds;
    }

    public List<Long> getAgendaIds() {
        return this.agendaIds;
    }

    /**
     * 管理员备注
     */
    public String getAdminNote() {
        return this.adminNote;
    }

    /**
     * 是否合并订单
     */
    public Boolean getMergeOrder() {
        return this.mergeOrder;
    }

    /**
     * 是否通知参会者（短信/站内消息等）；未传或为 null 时默认通知，与历史行为一致
     */
    public Boolean getNotifyAttendees() {
        return this.notifyAttendees;
    }

    public InvoiceRecordBo getInvoiceRecord() {
        return this.invoiceRecord;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSignUpUserList(final List<XhySignUpUser> signUpUserList) {
        this.signUpUserList = signUpUserList;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setCost(final BigDecimal cost) {
        this.cost = cost;
    }

    public void setHasPayed(final Boolean hasPayed) {
        this.hasPayed = hasPayed;
    }

    public void setPayTicket(final String payTicket) {
        this.payTicket = payTicket;
    }

    public void setRecoverExist(final Boolean recoverExist) {
        this.recoverExist = recoverExist;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setTagIds(final List<Long> tagIds) {
        this.tagIds = tagIds;
    }

    public void setAgendaIds(final List<Long> agendaIds) {
        this.agendaIds = agendaIds;
    }

    /**
     * 管理员备注
     */
    public void setAdminNote(final String adminNote) {
        this.adminNote = adminNote;
    }

    /**
     * 是否合并订单
     */
    public void setMergeOrder(final Boolean mergeOrder) {
        this.mergeOrder = mergeOrder;
    }

    /**
     * 是否通知参会者（短信/站内消息等）；未传或为 null 时默认通知，与历史行为一致
     */
    public void setNotifyAttendees(final Boolean notifyAttendees) {
        this.notifyAttendees = notifyAttendees;
    }

    public void setInvoiceRecord(final InvoiceRecordBo invoiceRecord) {
        this.invoiceRecord = invoiceRecord;
    }

    @Override
    public String toString() {
        return "SignUpByAdminVo(shId=" + this.getShId() + ", signUpUserList=" + this.getSignUpUserList() + ", suId=" + this.getSuId() + ", cost=" + this.getCost() + ", hasPayed=" + this.getHasPayed() + ", payTicket=" + this.getPayTicket() + ", recoverExist=" + this.getRecoverExist() + ", groupId=" + this.getGroupId() + ", tagIds=" + this.getTagIds() + ", agendaIds=" + this.getAgendaIds() + ", adminNote=" + this.getAdminNote() + ", mergeOrder=" + this.getMergeOrder() + ", notifyAttendees=" + this.getNotifyAttendees() + ", invoiceRecord=" + this.getInvoiceRecord() + ")";
    }
}
