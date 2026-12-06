package com.shy.db.spi.order;

import java.util.List;
import java.util.Map;

/**
 * 发票只读 SPI — 会费导出时查询发票抬头信息。
 */
public interface InvoiceReadSpi {
    /**
     * 按发票 ID 批量查询，key=invoiceId
     */
    Map<Long, InvoiceExportDto> getByIds(List<Long> invoiceIds);


    class InvoiceExportDto {
        private Boolean specialTicket;
        private Integer status;
        private String invoiceHeader;
        private String taxNumber;
        private String email;
        private String registerPlace;
        private String companyPhone;
        private String bank;
        private String bankAccount;

        public InvoiceExportDto() {
        }

        public Boolean getSpecialTicket() {
            return this.specialTicket;
        }

        public Integer getStatus() {
            return this.status;
        }

        public String getInvoiceHeader() {
            return this.invoiceHeader;
        }

        public String getTaxNumber() {
            return this.taxNumber;
        }

        public String getEmail() {
            return this.email;
        }

        public String getRegisterPlace() {
            return this.registerPlace;
        }

        public String getCompanyPhone() {
            return this.companyPhone;
        }

        public String getBank() {
            return this.bank;
        }

        public String getBankAccount() {
            return this.bankAccount;
        }

        public void setSpecialTicket(final Boolean specialTicket) {
            this.specialTicket = specialTicket;
        }

        public void setStatus(final Integer status) {
            this.status = status;
        }

        public void setInvoiceHeader(final String invoiceHeader) {
            this.invoiceHeader = invoiceHeader;
        }

        public void setTaxNumber(final String taxNumber) {
            this.taxNumber = taxNumber;
        }

        public void setEmail(final String email) {
            this.email = email;
        }

        public void setRegisterPlace(final String registerPlace) {
            this.registerPlace = registerPlace;
        }

        public void setCompanyPhone(final String companyPhone) {
            this.companyPhone = companyPhone;
        }

        public void setBank(final String bank) {
            this.bank = bank;
        }

        public void setBankAccount(final String bankAccount) {
            this.bankAccount = bankAccount;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof InvoiceReadSpi.InvoiceExportDto)) return false;
            final InvoiceReadSpi.InvoiceExportDto other = (InvoiceReadSpi.InvoiceExportDto) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$specialTicket = this.getSpecialTicket();
            final Object other$specialTicket = other.getSpecialTicket();
            if (this$specialTicket == null ? other$specialTicket != null : !this$specialTicket.equals(other$specialTicket)) return false;
            final Object this$status = this.getStatus();
            final Object other$status = other.getStatus();
            if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
            final Object this$invoiceHeader = this.getInvoiceHeader();
            final Object other$invoiceHeader = other.getInvoiceHeader();
            if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
            final Object this$taxNumber = this.getTaxNumber();
            final Object other$taxNumber = other.getTaxNumber();
            if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
            final Object this$email = this.getEmail();
            final Object other$email = other.getEmail();
            if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
            final Object this$registerPlace = this.getRegisterPlace();
            final Object other$registerPlace = other.getRegisterPlace();
            if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
            final Object this$companyPhone = this.getCompanyPhone();
            final Object other$companyPhone = other.getCompanyPhone();
            if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
            final Object this$bank = this.getBank();
            final Object other$bank = other.getBank();
            if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
            final Object this$bankAccount = this.getBankAccount();
            final Object other$bankAccount = other.getBankAccount();
            if (this$bankAccount == null ? other$bankAccount != null : !this$bankAccount.equals(other$bankAccount)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof InvoiceReadSpi.InvoiceExportDto;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $specialTicket = this.getSpecialTicket();
            result = result * PRIME + ($specialTicket == null ? 43 : $specialTicket.hashCode());
            final Object $status = this.getStatus();
            result = result * PRIME + ($status == null ? 43 : $status.hashCode());
            final Object $invoiceHeader = this.getInvoiceHeader();
            result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
            final Object $taxNumber = this.getTaxNumber();
            result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
            final Object $email = this.getEmail();
            result = result * PRIME + ($email == null ? 43 : $email.hashCode());
            final Object $registerPlace = this.getRegisterPlace();
            result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
            final Object $companyPhone = this.getCompanyPhone();
            result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
            final Object $bank = this.getBank();
            result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
            final Object $bankAccount = this.getBankAccount();
            result = result * PRIME + ($bankAccount == null ? 43 : $bankAccount.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "InvoiceReadSpi.InvoiceExportDto(specialTicket=" + this.getSpecialTicket() + ", status=" + this.getStatus() + ", invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", email=" + this.getEmail() + ", registerPlace=" + this.getRegisterPlace() + ", companyPhone=" + this.getCompanyPhone() + ", bank=" + this.getBank() + ", bankAccount=" + this.getBankAccount() + ")";
        }
    }
}
