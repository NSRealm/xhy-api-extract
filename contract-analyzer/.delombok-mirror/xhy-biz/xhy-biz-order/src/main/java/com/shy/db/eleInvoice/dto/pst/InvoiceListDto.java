package com.shy.db.eleInvoice.dto.pst;

import java.util.Date;

public class InvoiceListDto {
        //开票记录号
        private String processingRecordNo;
        //发票唯一流水号
        private String serialNo;
        //原发票代码
        private String oldInvoiceCode;
        //发票号码
        private String invoiceNum;
        //原开票日期
        private Date oldInvoiceDate;
        //发票类型代码
        private String invoiceType;
        //发票特殊票种
        private String invoiceSpecial;
        //购方名称
        private String buyerName;
        //购方税号
        private String buyerTaxno;
        //购方地址电话
        private String buyerAddrtel;
        //购方地址
        private String buyerAddr;
        //购方银行账号
        private String buyerBankno;
        //购方开户银行账号
        private String buyerBankNumber;
        //购买方邮箱
        private String buyerEmail;
        //购买方手机号
        private String buyerPhone;
        //购方公司编码
        private String buyerCode;
        //销方公司编码
        private String sellerCode;
        //销方名称
        private String sellerName;
        //销方税号
        private String sellerTaxno;
        //销方地址电话
        private String sellerAddrtel;
        //销方银行账号
        private String sellerBankno;
        //销货单位地址
        private String xhdwdz;
        //销货单位电话
        private String xhdwdh;
        //销货单位银行
        private String xhdwyh;
        //销货单位账号
        private String xhdwzh;
        //合计金额
        private Double invoiceCost;
        //合计税额
        private Double invoiceVat;
        //价税合计
        private Integer invoiceSum;
        //票面税率
        private String invoiceRate;
        //折扣金额
        private String discountCost;
        //折扣税额
        private String discountVat;
        //折扣价税合计
        private String discountSum;
        /**
         * 电子发票ewm地址
         */
        private String ewmUrl;
        //电子发票pdf地址
        private String pdfUrl;
        //电子发票ofd地址
        private String ofdUrl;
        //收款人
        private String payee;
        //开票人
        private String maker;
        private String qrcode;
        //机器编号
        private String machineNum;
        //密文
        private String invoicePwd;
        //红冲标志  (0 正常 / 1 已红冲)
        private Integer invoiceRed;
        //作废红冲原因
        private String reason;
        //校验码
        private String invoiceCheckCode;
        //开票状态（0-未开；1-已开）
        private Integer invoiceMakeStatus;
        //开票类型（0-蓝票；1-红票）
        private Integer invoiceMakeType;
        //发票状态（0-正常；1-作废；2-被红冲）
        private Integer invoiceStatus;
        //邮寄方式 0 自取 1 邮寄
        private String expressType;
        //是否多税率（0-单税率；1-多税率）
        private Integer multiTaxRate;
        //主要商品名称
        private String invoiceGoodsName;
        //快递单号
        private String expressNo;
        //快递uuid
        private String expressUuid;
        //原发票号码
        private String oldInvoiceNum;
        //原发票类型代码
        private String oldInvoiceType;
        //原发票流水号（作废重开票标记）
        private String oldSerialNo;
        //税神通appid
        private String appid;
        //税盘类型
        private String taxdiscCode;
        //发票归属月份
        private String invoiceMonth;
        //小规模纳税人3%税率开具理由
        private String sslkjly;
        //是否需要填写开具理由
        private String sslkjlyBz;
        //普票直接红冲sid
        private String pphcSid;
        //发票回传状
        private String fphcZt;
        //订单号、单据编号
        private String billNumber;
        //作废日期
        private String zfrq;
        //二维码
        private String qmbz;
        //上传标志1 已上传 0 未上传
        private String scbz;
        //邮箱回传 0 未发送 1 已发送 2 发送失败 3 无需推送
        private Integer pushEmail;
        //短信发送 0:未发送 1：已发送 2：回传失败
        private Integer pushSms;
        //设备编号
        private String sbbh;
        //购买方自然人标识 Y是 N-否
        private String gmfZrrbs;
        //清单标志 0 无 1 有清单
        private String qdbz;

        public InvoiceListDto() {
        }

        public String getProcessingRecordNo() {
                return this.processingRecordNo;
        }

        public String getSerialNo() {
                return this.serialNo;
        }

        public String getOldInvoiceCode() {
                return this.oldInvoiceCode;
        }

        public String getInvoiceNum() {
                return this.invoiceNum;
        }

        public Date getOldInvoiceDate() {
                return this.oldInvoiceDate;
        }

        public String getInvoiceType() {
                return this.invoiceType;
        }

        public String getInvoiceSpecial() {
                return this.invoiceSpecial;
        }

        public String getBuyerName() {
                return this.buyerName;
        }

        public String getBuyerTaxno() {
                return this.buyerTaxno;
        }

        public String getBuyerAddrtel() {
                return this.buyerAddrtel;
        }

        public String getBuyerAddr() {
                return this.buyerAddr;
        }

        public String getBuyerBankno() {
                return this.buyerBankno;
        }

        public String getBuyerBankNumber() {
                return this.buyerBankNumber;
        }

        public String getBuyerEmail() {
                return this.buyerEmail;
        }

        public String getBuyerPhone() {
                return this.buyerPhone;
        }

        public String getBuyerCode() {
                return this.buyerCode;
        }

        public String getSellerCode() {
                return this.sellerCode;
        }

        public String getSellerName() {
                return this.sellerName;
        }

        public String getSellerTaxno() {
                return this.sellerTaxno;
        }

        public String getSellerAddrtel() {
                return this.sellerAddrtel;
        }

        public String getSellerBankno() {
                return this.sellerBankno;
        }

        public String getXhdwdz() {
                return this.xhdwdz;
        }

        public String getXhdwdh() {
                return this.xhdwdh;
        }

        public String getXhdwyh() {
                return this.xhdwyh;
        }

        public String getXhdwzh() {
                return this.xhdwzh;
        }

        public Double getInvoiceCost() {
                return this.invoiceCost;
        }

        public Double getInvoiceVat() {
                return this.invoiceVat;
        }

        public Integer getInvoiceSum() {
                return this.invoiceSum;
        }

        public String getInvoiceRate() {
                return this.invoiceRate;
        }

        public String getDiscountCost() {
                return this.discountCost;
        }

        public String getDiscountVat() {
                return this.discountVat;
        }

        public String getDiscountSum() {
                return this.discountSum;
        }

        /**
         * 电子发票ewm地址
         */
        public String getEwmUrl() {
                return this.ewmUrl;
        }

        public String getPdfUrl() {
                return this.pdfUrl;
        }

        public String getOfdUrl() {
                return this.ofdUrl;
        }

        public String getPayee() {
                return this.payee;
        }

        public String getMaker() {
                return this.maker;
        }

        public String getQrcode() {
                return this.qrcode;
        }

        public String getMachineNum() {
                return this.machineNum;
        }

        public String getInvoicePwd() {
                return this.invoicePwd;
        }

        public Integer getInvoiceRed() {
                return this.invoiceRed;
        }

        public String getReason() {
                return this.reason;
        }

        public String getInvoiceCheckCode() {
                return this.invoiceCheckCode;
        }

        public Integer getInvoiceMakeStatus() {
                return this.invoiceMakeStatus;
        }

        public Integer getInvoiceMakeType() {
                return this.invoiceMakeType;
        }

        public Integer getInvoiceStatus() {
                return this.invoiceStatus;
        }

        public String getExpressType() {
                return this.expressType;
        }

        public Integer getMultiTaxRate() {
                return this.multiTaxRate;
        }

        public String getInvoiceGoodsName() {
                return this.invoiceGoodsName;
        }

        public String getExpressNo() {
                return this.expressNo;
        }

        public String getExpressUuid() {
                return this.expressUuid;
        }

        public String getOldInvoiceNum() {
                return this.oldInvoiceNum;
        }

        public String getOldInvoiceType() {
                return this.oldInvoiceType;
        }

        public String getOldSerialNo() {
                return this.oldSerialNo;
        }

        public String getAppid() {
                return this.appid;
        }

        public String getTaxdiscCode() {
                return this.taxdiscCode;
        }

        public String getInvoiceMonth() {
                return this.invoiceMonth;
        }

        public String getSslkjly() {
                return this.sslkjly;
        }

        public String getSslkjlyBz() {
                return this.sslkjlyBz;
        }

        public String getPphcSid() {
                return this.pphcSid;
        }

        public String getFphcZt() {
                return this.fphcZt;
        }

        public String getBillNumber() {
                return this.billNumber;
        }

        public String getZfrq() {
                return this.zfrq;
        }

        public String getQmbz() {
                return this.qmbz;
        }

        public String getScbz() {
                return this.scbz;
        }

        public Integer getPushEmail() {
                return this.pushEmail;
        }

        public Integer getPushSms() {
                return this.pushSms;
        }

        public String getSbbh() {
                return this.sbbh;
        }

        public String getGmfZrrbs() {
                return this.gmfZrrbs;
        }

        public String getQdbz() {
                return this.qdbz;
        }

        public void setProcessingRecordNo(final String processingRecordNo) {
                this.processingRecordNo = processingRecordNo;
        }

        public void setSerialNo(final String serialNo) {
                this.serialNo = serialNo;
        }

        public void setOldInvoiceCode(final String oldInvoiceCode) {
                this.oldInvoiceCode = oldInvoiceCode;
        }

        public void setInvoiceNum(final String invoiceNum) {
                this.invoiceNum = invoiceNum;
        }

        public void setOldInvoiceDate(final Date oldInvoiceDate) {
                this.oldInvoiceDate = oldInvoiceDate;
        }

        public void setInvoiceType(final String invoiceType) {
                this.invoiceType = invoiceType;
        }

        public void setInvoiceSpecial(final String invoiceSpecial) {
                this.invoiceSpecial = invoiceSpecial;
        }

        public void setBuyerName(final String buyerName) {
                this.buyerName = buyerName;
        }

        public void setBuyerTaxno(final String buyerTaxno) {
                this.buyerTaxno = buyerTaxno;
        }

        public void setBuyerAddrtel(final String buyerAddrtel) {
                this.buyerAddrtel = buyerAddrtel;
        }

        public void setBuyerAddr(final String buyerAddr) {
                this.buyerAddr = buyerAddr;
        }

        public void setBuyerBankno(final String buyerBankno) {
                this.buyerBankno = buyerBankno;
        }

        public void setBuyerBankNumber(final String buyerBankNumber) {
                this.buyerBankNumber = buyerBankNumber;
        }

        public void setBuyerEmail(final String buyerEmail) {
                this.buyerEmail = buyerEmail;
        }

        public void setBuyerPhone(final String buyerPhone) {
                this.buyerPhone = buyerPhone;
        }

        public void setBuyerCode(final String buyerCode) {
                this.buyerCode = buyerCode;
        }

        public void setSellerCode(final String sellerCode) {
                this.sellerCode = sellerCode;
        }

        public void setSellerName(final String sellerName) {
                this.sellerName = sellerName;
        }

        public void setSellerTaxno(final String sellerTaxno) {
                this.sellerTaxno = sellerTaxno;
        }

        public void setSellerAddrtel(final String sellerAddrtel) {
                this.sellerAddrtel = sellerAddrtel;
        }

        public void setSellerBankno(final String sellerBankno) {
                this.sellerBankno = sellerBankno;
        }

        public void setXhdwdz(final String xhdwdz) {
                this.xhdwdz = xhdwdz;
        }

        public void setXhdwdh(final String xhdwdh) {
                this.xhdwdh = xhdwdh;
        }

        public void setXhdwyh(final String xhdwyh) {
                this.xhdwyh = xhdwyh;
        }

        public void setXhdwzh(final String xhdwzh) {
                this.xhdwzh = xhdwzh;
        }

        public void setInvoiceCost(final Double invoiceCost) {
                this.invoiceCost = invoiceCost;
        }

        public void setInvoiceVat(final Double invoiceVat) {
                this.invoiceVat = invoiceVat;
        }

        public void setInvoiceSum(final Integer invoiceSum) {
                this.invoiceSum = invoiceSum;
        }

        public void setInvoiceRate(final String invoiceRate) {
                this.invoiceRate = invoiceRate;
        }

        public void setDiscountCost(final String discountCost) {
                this.discountCost = discountCost;
        }

        public void setDiscountVat(final String discountVat) {
                this.discountVat = discountVat;
        }

        public void setDiscountSum(final String discountSum) {
                this.discountSum = discountSum;
        }

        /**
         * 电子发票ewm地址
         */
        public void setEwmUrl(final String ewmUrl) {
                this.ewmUrl = ewmUrl;
        }

        public void setPdfUrl(final String pdfUrl) {
                this.pdfUrl = pdfUrl;
        }

        public void setOfdUrl(final String ofdUrl) {
                this.ofdUrl = ofdUrl;
        }

        public void setPayee(final String payee) {
                this.payee = payee;
        }

        public void setMaker(final String maker) {
                this.maker = maker;
        }

        public void setQrcode(final String qrcode) {
                this.qrcode = qrcode;
        }

        public void setMachineNum(final String machineNum) {
                this.machineNum = machineNum;
        }

        public void setInvoicePwd(final String invoicePwd) {
                this.invoicePwd = invoicePwd;
        }

        public void setInvoiceRed(final Integer invoiceRed) {
                this.invoiceRed = invoiceRed;
        }

        public void setReason(final String reason) {
                this.reason = reason;
        }

        public void setInvoiceCheckCode(final String invoiceCheckCode) {
                this.invoiceCheckCode = invoiceCheckCode;
        }

        public void setInvoiceMakeStatus(final Integer invoiceMakeStatus) {
                this.invoiceMakeStatus = invoiceMakeStatus;
        }

        public void setInvoiceMakeType(final Integer invoiceMakeType) {
                this.invoiceMakeType = invoiceMakeType;
        }

        public void setInvoiceStatus(final Integer invoiceStatus) {
                this.invoiceStatus = invoiceStatus;
        }

        public void setExpressType(final String expressType) {
                this.expressType = expressType;
        }

        public void setMultiTaxRate(final Integer multiTaxRate) {
                this.multiTaxRate = multiTaxRate;
        }

        public void setInvoiceGoodsName(final String invoiceGoodsName) {
                this.invoiceGoodsName = invoiceGoodsName;
        }

        public void setExpressNo(final String expressNo) {
                this.expressNo = expressNo;
        }

        public void setExpressUuid(final String expressUuid) {
                this.expressUuid = expressUuid;
        }

        public void setOldInvoiceNum(final String oldInvoiceNum) {
                this.oldInvoiceNum = oldInvoiceNum;
        }

        public void setOldInvoiceType(final String oldInvoiceType) {
                this.oldInvoiceType = oldInvoiceType;
        }

        public void setOldSerialNo(final String oldSerialNo) {
                this.oldSerialNo = oldSerialNo;
        }

        public void setAppid(final String appid) {
                this.appid = appid;
        }

        public void setTaxdiscCode(final String taxdiscCode) {
                this.taxdiscCode = taxdiscCode;
        }

        public void setInvoiceMonth(final String invoiceMonth) {
                this.invoiceMonth = invoiceMonth;
        }

        public void setSslkjly(final String sslkjly) {
                this.sslkjly = sslkjly;
        }

        public void setSslkjlyBz(final String sslkjlyBz) {
                this.sslkjlyBz = sslkjlyBz;
        }

        public void setPphcSid(final String pphcSid) {
                this.pphcSid = pphcSid;
        }

        public void setFphcZt(final String fphcZt) {
                this.fphcZt = fphcZt;
        }

        public void setBillNumber(final String billNumber) {
                this.billNumber = billNumber;
        }

        public void setZfrq(final String zfrq) {
                this.zfrq = zfrq;
        }

        public void setQmbz(final String qmbz) {
                this.qmbz = qmbz;
        }

        public void setScbz(final String scbz) {
                this.scbz = scbz;
        }

        public void setPushEmail(final Integer pushEmail) {
                this.pushEmail = pushEmail;
        }

        public void setPushSms(final Integer pushSms) {
                this.pushSms = pushSms;
        }

        public void setSbbh(final String sbbh) {
                this.sbbh = sbbh;
        }

        public void setGmfZrrbs(final String gmfZrrbs) {
                this.gmfZrrbs = gmfZrrbs;
        }

        public void setQdbz(final String qdbz) {
                this.qdbz = qdbz;
        }

        @Override
        public boolean equals(final Object o) {
                if (o == this) return true;
                if (!(o instanceof InvoiceListDto)) return false;
                final InvoiceListDto other = (InvoiceListDto) o;
                if (!other.canEqual((Object) this)) return false;
                final Object this$invoiceCost = this.getInvoiceCost();
                final Object other$invoiceCost = other.getInvoiceCost();
                if (this$invoiceCost == null ? other$invoiceCost != null : !this$invoiceCost.equals(other$invoiceCost)) return false;
                final Object this$invoiceVat = this.getInvoiceVat();
                final Object other$invoiceVat = other.getInvoiceVat();
                if (this$invoiceVat == null ? other$invoiceVat != null : !this$invoiceVat.equals(other$invoiceVat)) return false;
                final Object this$invoiceSum = this.getInvoiceSum();
                final Object other$invoiceSum = other.getInvoiceSum();
                if (this$invoiceSum == null ? other$invoiceSum != null : !this$invoiceSum.equals(other$invoiceSum)) return false;
                final Object this$invoiceRed = this.getInvoiceRed();
                final Object other$invoiceRed = other.getInvoiceRed();
                if (this$invoiceRed == null ? other$invoiceRed != null : !this$invoiceRed.equals(other$invoiceRed)) return false;
                final Object this$invoiceMakeStatus = this.getInvoiceMakeStatus();
                final Object other$invoiceMakeStatus = other.getInvoiceMakeStatus();
                if (this$invoiceMakeStatus == null ? other$invoiceMakeStatus != null : !this$invoiceMakeStatus.equals(other$invoiceMakeStatus)) return false;
                final Object this$invoiceMakeType = this.getInvoiceMakeType();
                final Object other$invoiceMakeType = other.getInvoiceMakeType();
                if (this$invoiceMakeType == null ? other$invoiceMakeType != null : !this$invoiceMakeType.equals(other$invoiceMakeType)) return false;
                final Object this$invoiceStatus = this.getInvoiceStatus();
                final Object other$invoiceStatus = other.getInvoiceStatus();
                if (this$invoiceStatus == null ? other$invoiceStatus != null : !this$invoiceStatus.equals(other$invoiceStatus)) return false;
                final Object this$multiTaxRate = this.getMultiTaxRate();
                final Object other$multiTaxRate = other.getMultiTaxRate();
                if (this$multiTaxRate == null ? other$multiTaxRate != null : !this$multiTaxRate.equals(other$multiTaxRate)) return false;
                final Object this$pushEmail = this.getPushEmail();
                final Object other$pushEmail = other.getPushEmail();
                if (this$pushEmail == null ? other$pushEmail != null : !this$pushEmail.equals(other$pushEmail)) return false;
                final Object this$pushSms = this.getPushSms();
                final Object other$pushSms = other.getPushSms();
                if (this$pushSms == null ? other$pushSms != null : !this$pushSms.equals(other$pushSms)) return false;
                final Object this$processingRecordNo = this.getProcessingRecordNo();
                final Object other$processingRecordNo = other.getProcessingRecordNo();
                if (this$processingRecordNo == null ? other$processingRecordNo != null : !this$processingRecordNo.equals(other$processingRecordNo)) return false;
                final Object this$serialNo = this.getSerialNo();
                final Object other$serialNo = other.getSerialNo();
                if (this$serialNo == null ? other$serialNo != null : !this$serialNo.equals(other$serialNo)) return false;
                final Object this$oldInvoiceCode = this.getOldInvoiceCode();
                final Object other$oldInvoiceCode = other.getOldInvoiceCode();
                if (this$oldInvoiceCode == null ? other$oldInvoiceCode != null : !this$oldInvoiceCode.equals(other$oldInvoiceCode)) return false;
                final Object this$invoiceNum = this.getInvoiceNum();
                final Object other$invoiceNum = other.getInvoiceNum();
                if (this$invoiceNum == null ? other$invoiceNum != null : !this$invoiceNum.equals(other$invoiceNum)) return false;
                final Object this$oldInvoiceDate = this.getOldInvoiceDate();
                final Object other$oldInvoiceDate = other.getOldInvoiceDate();
                if (this$oldInvoiceDate == null ? other$oldInvoiceDate != null : !this$oldInvoiceDate.equals(other$oldInvoiceDate)) return false;
                final Object this$invoiceType = this.getInvoiceType();
                final Object other$invoiceType = other.getInvoiceType();
                if (this$invoiceType == null ? other$invoiceType != null : !this$invoiceType.equals(other$invoiceType)) return false;
                final Object this$invoiceSpecial = this.getInvoiceSpecial();
                final Object other$invoiceSpecial = other.getInvoiceSpecial();
                if (this$invoiceSpecial == null ? other$invoiceSpecial != null : !this$invoiceSpecial.equals(other$invoiceSpecial)) return false;
                final Object this$buyerName = this.getBuyerName();
                final Object other$buyerName = other.getBuyerName();
                if (this$buyerName == null ? other$buyerName != null : !this$buyerName.equals(other$buyerName)) return false;
                final Object this$buyerTaxno = this.getBuyerTaxno();
                final Object other$buyerTaxno = other.getBuyerTaxno();
                if (this$buyerTaxno == null ? other$buyerTaxno != null : !this$buyerTaxno.equals(other$buyerTaxno)) return false;
                final Object this$buyerAddrtel = this.getBuyerAddrtel();
                final Object other$buyerAddrtel = other.getBuyerAddrtel();
                if (this$buyerAddrtel == null ? other$buyerAddrtel != null : !this$buyerAddrtel.equals(other$buyerAddrtel)) return false;
                final Object this$buyerAddr = this.getBuyerAddr();
                final Object other$buyerAddr = other.getBuyerAddr();
                if (this$buyerAddr == null ? other$buyerAddr != null : !this$buyerAddr.equals(other$buyerAddr)) return false;
                final Object this$buyerBankno = this.getBuyerBankno();
                final Object other$buyerBankno = other.getBuyerBankno();
                if (this$buyerBankno == null ? other$buyerBankno != null : !this$buyerBankno.equals(other$buyerBankno)) return false;
                final Object this$buyerBankNumber = this.getBuyerBankNumber();
                final Object other$buyerBankNumber = other.getBuyerBankNumber();
                if (this$buyerBankNumber == null ? other$buyerBankNumber != null : !this$buyerBankNumber.equals(other$buyerBankNumber)) return false;
                final Object this$buyerEmail = this.getBuyerEmail();
                final Object other$buyerEmail = other.getBuyerEmail();
                if (this$buyerEmail == null ? other$buyerEmail != null : !this$buyerEmail.equals(other$buyerEmail)) return false;
                final Object this$buyerPhone = this.getBuyerPhone();
                final Object other$buyerPhone = other.getBuyerPhone();
                if (this$buyerPhone == null ? other$buyerPhone != null : !this$buyerPhone.equals(other$buyerPhone)) return false;
                final Object this$buyerCode = this.getBuyerCode();
                final Object other$buyerCode = other.getBuyerCode();
                if (this$buyerCode == null ? other$buyerCode != null : !this$buyerCode.equals(other$buyerCode)) return false;
                final Object this$sellerCode = this.getSellerCode();
                final Object other$sellerCode = other.getSellerCode();
                if (this$sellerCode == null ? other$sellerCode != null : !this$sellerCode.equals(other$sellerCode)) return false;
                final Object this$sellerName = this.getSellerName();
                final Object other$sellerName = other.getSellerName();
                if (this$sellerName == null ? other$sellerName != null : !this$sellerName.equals(other$sellerName)) return false;
                final Object this$sellerTaxno = this.getSellerTaxno();
                final Object other$sellerTaxno = other.getSellerTaxno();
                if (this$sellerTaxno == null ? other$sellerTaxno != null : !this$sellerTaxno.equals(other$sellerTaxno)) return false;
                final Object this$sellerAddrtel = this.getSellerAddrtel();
                final Object other$sellerAddrtel = other.getSellerAddrtel();
                if (this$sellerAddrtel == null ? other$sellerAddrtel != null : !this$sellerAddrtel.equals(other$sellerAddrtel)) return false;
                final Object this$sellerBankno = this.getSellerBankno();
                final Object other$sellerBankno = other.getSellerBankno();
                if (this$sellerBankno == null ? other$sellerBankno != null : !this$sellerBankno.equals(other$sellerBankno)) return false;
                final Object this$xhdwdz = this.getXhdwdz();
                final Object other$xhdwdz = other.getXhdwdz();
                if (this$xhdwdz == null ? other$xhdwdz != null : !this$xhdwdz.equals(other$xhdwdz)) return false;
                final Object this$xhdwdh = this.getXhdwdh();
                final Object other$xhdwdh = other.getXhdwdh();
                if (this$xhdwdh == null ? other$xhdwdh != null : !this$xhdwdh.equals(other$xhdwdh)) return false;
                final Object this$xhdwyh = this.getXhdwyh();
                final Object other$xhdwyh = other.getXhdwyh();
                if (this$xhdwyh == null ? other$xhdwyh != null : !this$xhdwyh.equals(other$xhdwyh)) return false;
                final Object this$xhdwzh = this.getXhdwzh();
                final Object other$xhdwzh = other.getXhdwzh();
                if (this$xhdwzh == null ? other$xhdwzh != null : !this$xhdwzh.equals(other$xhdwzh)) return false;
                final Object this$invoiceRate = this.getInvoiceRate();
                final Object other$invoiceRate = other.getInvoiceRate();
                if (this$invoiceRate == null ? other$invoiceRate != null : !this$invoiceRate.equals(other$invoiceRate)) return false;
                final Object this$discountCost = this.getDiscountCost();
                final Object other$discountCost = other.getDiscountCost();
                if (this$discountCost == null ? other$discountCost != null : !this$discountCost.equals(other$discountCost)) return false;
                final Object this$discountVat = this.getDiscountVat();
                final Object other$discountVat = other.getDiscountVat();
                if (this$discountVat == null ? other$discountVat != null : !this$discountVat.equals(other$discountVat)) return false;
                final Object this$discountSum = this.getDiscountSum();
                final Object other$discountSum = other.getDiscountSum();
                if (this$discountSum == null ? other$discountSum != null : !this$discountSum.equals(other$discountSum)) return false;
                final Object this$ewmUrl = this.getEwmUrl();
                final Object other$ewmUrl = other.getEwmUrl();
                if (this$ewmUrl == null ? other$ewmUrl != null : !this$ewmUrl.equals(other$ewmUrl)) return false;
                final Object this$pdfUrl = this.getPdfUrl();
                final Object other$pdfUrl = other.getPdfUrl();
                if (this$pdfUrl == null ? other$pdfUrl != null : !this$pdfUrl.equals(other$pdfUrl)) return false;
                final Object this$ofdUrl = this.getOfdUrl();
                final Object other$ofdUrl = other.getOfdUrl();
                if (this$ofdUrl == null ? other$ofdUrl != null : !this$ofdUrl.equals(other$ofdUrl)) return false;
                final Object this$payee = this.getPayee();
                final Object other$payee = other.getPayee();
                if (this$payee == null ? other$payee != null : !this$payee.equals(other$payee)) return false;
                final Object this$maker = this.getMaker();
                final Object other$maker = other.getMaker();
                if (this$maker == null ? other$maker != null : !this$maker.equals(other$maker)) return false;
                final Object this$qrcode = this.getQrcode();
                final Object other$qrcode = other.getQrcode();
                if (this$qrcode == null ? other$qrcode != null : !this$qrcode.equals(other$qrcode)) return false;
                final Object this$machineNum = this.getMachineNum();
                final Object other$machineNum = other.getMachineNum();
                if (this$machineNum == null ? other$machineNum != null : !this$machineNum.equals(other$machineNum)) return false;
                final Object this$invoicePwd = this.getInvoicePwd();
                final Object other$invoicePwd = other.getInvoicePwd();
                if (this$invoicePwd == null ? other$invoicePwd != null : !this$invoicePwd.equals(other$invoicePwd)) return false;
                final Object this$reason = this.getReason();
                final Object other$reason = other.getReason();
                if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
                final Object this$invoiceCheckCode = this.getInvoiceCheckCode();
                final Object other$invoiceCheckCode = other.getInvoiceCheckCode();
                if (this$invoiceCheckCode == null ? other$invoiceCheckCode != null : !this$invoiceCheckCode.equals(other$invoiceCheckCode)) return false;
                final Object this$expressType = this.getExpressType();
                final Object other$expressType = other.getExpressType();
                if (this$expressType == null ? other$expressType != null : !this$expressType.equals(other$expressType)) return false;
                final Object this$invoiceGoodsName = this.getInvoiceGoodsName();
                final Object other$invoiceGoodsName = other.getInvoiceGoodsName();
                if (this$invoiceGoodsName == null ? other$invoiceGoodsName != null : !this$invoiceGoodsName.equals(other$invoiceGoodsName)) return false;
                final Object this$expressNo = this.getExpressNo();
                final Object other$expressNo = other.getExpressNo();
                if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
                final Object this$expressUuid = this.getExpressUuid();
                final Object other$expressUuid = other.getExpressUuid();
                if (this$expressUuid == null ? other$expressUuid != null : !this$expressUuid.equals(other$expressUuid)) return false;
                final Object this$oldInvoiceNum = this.getOldInvoiceNum();
                final Object other$oldInvoiceNum = other.getOldInvoiceNum();
                if (this$oldInvoiceNum == null ? other$oldInvoiceNum != null : !this$oldInvoiceNum.equals(other$oldInvoiceNum)) return false;
                final Object this$oldInvoiceType = this.getOldInvoiceType();
                final Object other$oldInvoiceType = other.getOldInvoiceType();
                if (this$oldInvoiceType == null ? other$oldInvoiceType != null : !this$oldInvoiceType.equals(other$oldInvoiceType)) return false;
                final Object this$oldSerialNo = this.getOldSerialNo();
                final Object other$oldSerialNo = other.getOldSerialNo();
                if (this$oldSerialNo == null ? other$oldSerialNo != null : !this$oldSerialNo.equals(other$oldSerialNo)) return false;
                final Object this$appid = this.getAppid();
                final Object other$appid = other.getAppid();
                if (this$appid == null ? other$appid != null : !this$appid.equals(other$appid)) return false;
                final Object this$taxdiscCode = this.getTaxdiscCode();
                final Object other$taxdiscCode = other.getTaxdiscCode();
                if (this$taxdiscCode == null ? other$taxdiscCode != null : !this$taxdiscCode.equals(other$taxdiscCode)) return false;
                final Object this$invoiceMonth = this.getInvoiceMonth();
                final Object other$invoiceMonth = other.getInvoiceMonth();
                if (this$invoiceMonth == null ? other$invoiceMonth != null : !this$invoiceMonth.equals(other$invoiceMonth)) return false;
                final Object this$sslkjly = this.getSslkjly();
                final Object other$sslkjly = other.getSslkjly();
                if (this$sslkjly == null ? other$sslkjly != null : !this$sslkjly.equals(other$sslkjly)) return false;
                final Object this$sslkjlyBz = this.getSslkjlyBz();
                final Object other$sslkjlyBz = other.getSslkjlyBz();
                if (this$sslkjlyBz == null ? other$sslkjlyBz != null : !this$sslkjlyBz.equals(other$sslkjlyBz)) return false;
                final Object this$pphcSid = this.getPphcSid();
                final Object other$pphcSid = other.getPphcSid();
                if (this$pphcSid == null ? other$pphcSid != null : !this$pphcSid.equals(other$pphcSid)) return false;
                final Object this$fphcZt = this.getFphcZt();
                final Object other$fphcZt = other.getFphcZt();
                if (this$fphcZt == null ? other$fphcZt != null : !this$fphcZt.equals(other$fphcZt)) return false;
                final Object this$billNumber = this.getBillNumber();
                final Object other$billNumber = other.getBillNumber();
                if (this$billNumber == null ? other$billNumber != null : !this$billNumber.equals(other$billNumber)) return false;
                final Object this$zfrq = this.getZfrq();
                final Object other$zfrq = other.getZfrq();
                if (this$zfrq == null ? other$zfrq != null : !this$zfrq.equals(other$zfrq)) return false;
                final Object this$qmbz = this.getQmbz();
                final Object other$qmbz = other.getQmbz();
                if (this$qmbz == null ? other$qmbz != null : !this$qmbz.equals(other$qmbz)) return false;
                final Object this$scbz = this.getScbz();
                final Object other$scbz = other.getScbz();
                if (this$scbz == null ? other$scbz != null : !this$scbz.equals(other$scbz)) return false;
                final Object this$sbbh = this.getSbbh();
                final Object other$sbbh = other.getSbbh();
                if (this$sbbh == null ? other$sbbh != null : !this$sbbh.equals(other$sbbh)) return false;
                final Object this$gmfZrrbs = this.getGmfZrrbs();
                final Object other$gmfZrrbs = other.getGmfZrrbs();
                if (this$gmfZrrbs == null ? other$gmfZrrbs != null : !this$gmfZrrbs.equals(other$gmfZrrbs)) return false;
                final Object this$qdbz = this.getQdbz();
                final Object other$qdbz = other.getQdbz();
                if (this$qdbz == null ? other$qdbz != null : !this$qdbz.equals(other$qdbz)) return false;
                return true;
        }

        protected boolean canEqual(final Object other) {
                return other instanceof InvoiceListDto;
        }

        @Override
        public int hashCode() {
                final int PRIME = 59;
                int result = 1;
                final Object $invoiceCost = this.getInvoiceCost();
                result = result * PRIME + ($invoiceCost == null ? 43 : $invoiceCost.hashCode());
                final Object $invoiceVat = this.getInvoiceVat();
                result = result * PRIME + ($invoiceVat == null ? 43 : $invoiceVat.hashCode());
                final Object $invoiceSum = this.getInvoiceSum();
                result = result * PRIME + ($invoiceSum == null ? 43 : $invoiceSum.hashCode());
                final Object $invoiceRed = this.getInvoiceRed();
                result = result * PRIME + ($invoiceRed == null ? 43 : $invoiceRed.hashCode());
                final Object $invoiceMakeStatus = this.getInvoiceMakeStatus();
                result = result * PRIME + ($invoiceMakeStatus == null ? 43 : $invoiceMakeStatus.hashCode());
                final Object $invoiceMakeType = this.getInvoiceMakeType();
                result = result * PRIME + ($invoiceMakeType == null ? 43 : $invoiceMakeType.hashCode());
                final Object $invoiceStatus = this.getInvoiceStatus();
                result = result * PRIME + ($invoiceStatus == null ? 43 : $invoiceStatus.hashCode());
                final Object $multiTaxRate = this.getMultiTaxRate();
                result = result * PRIME + ($multiTaxRate == null ? 43 : $multiTaxRate.hashCode());
                final Object $pushEmail = this.getPushEmail();
                result = result * PRIME + ($pushEmail == null ? 43 : $pushEmail.hashCode());
                final Object $pushSms = this.getPushSms();
                result = result * PRIME + ($pushSms == null ? 43 : $pushSms.hashCode());
                final Object $processingRecordNo = this.getProcessingRecordNo();
                result = result * PRIME + ($processingRecordNo == null ? 43 : $processingRecordNo.hashCode());
                final Object $serialNo = this.getSerialNo();
                result = result * PRIME + ($serialNo == null ? 43 : $serialNo.hashCode());
                final Object $oldInvoiceCode = this.getOldInvoiceCode();
                result = result * PRIME + ($oldInvoiceCode == null ? 43 : $oldInvoiceCode.hashCode());
                final Object $invoiceNum = this.getInvoiceNum();
                result = result * PRIME + ($invoiceNum == null ? 43 : $invoiceNum.hashCode());
                final Object $oldInvoiceDate = this.getOldInvoiceDate();
                result = result * PRIME + ($oldInvoiceDate == null ? 43 : $oldInvoiceDate.hashCode());
                final Object $invoiceType = this.getInvoiceType();
                result = result * PRIME + ($invoiceType == null ? 43 : $invoiceType.hashCode());
                final Object $invoiceSpecial = this.getInvoiceSpecial();
                result = result * PRIME + ($invoiceSpecial == null ? 43 : $invoiceSpecial.hashCode());
                final Object $buyerName = this.getBuyerName();
                result = result * PRIME + ($buyerName == null ? 43 : $buyerName.hashCode());
                final Object $buyerTaxno = this.getBuyerTaxno();
                result = result * PRIME + ($buyerTaxno == null ? 43 : $buyerTaxno.hashCode());
                final Object $buyerAddrtel = this.getBuyerAddrtel();
                result = result * PRIME + ($buyerAddrtel == null ? 43 : $buyerAddrtel.hashCode());
                final Object $buyerAddr = this.getBuyerAddr();
                result = result * PRIME + ($buyerAddr == null ? 43 : $buyerAddr.hashCode());
                final Object $buyerBankno = this.getBuyerBankno();
                result = result * PRIME + ($buyerBankno == null ? 43 : $buyerBankno.hashCode());
                final Object $buyerBankNumber = this.getBuyerBankNumber();
                result = result * PRIME + ($buyerBankNumber == null ? 43 : $buyerBankNumber.hashCode());
                final Object $buyerEmail = this.getBuyerEmail();
                result = result * PRIME + ($buyerEmail == null ? 43 : $buyerEmail.hashCode());
                final Object $buyerPhone = this.getBuyerPhone();
                result = result * PRIME + ($buyerPhone == null ? 43 : $buyerPhone.hashCode());
                final Object $buyerCode = this.getBuyerCode();
                result = result * PRIME + ($buyerCode == null ? 43 : $buyerCode.hashCode());
                final Object $sellerCode = this.getSellerCode();
                result = result * PRIME + ($sellerCode == null ? 43 : $sellerCode.hashCode());
                final Object $sellerName = this.getSellerName();
                result = result * PRIME + ($sellerName == null ? 43 : $sellerName.hashCode());
                final Object $sellerTaxno = this.getSellerTaxno();
                result = result * PRIME + ($sellerTaxno == null ? 43 : $sellerTaxno.hashCode());
                final Object $sellerAddrtel = this.getSellerAddrtel();
                result = result * PRIME + ($sellerAddrtel == null ? 43 : $sellerAddrtel.hashCode());
                final Object $sellerBankno = this.getSellerBankno();
                result = result * PRIME + ($sellerBankno == null ? 43 : $sellerBankno.hashCode());
                final Object $xhdwdz = this.getXhdwdz();
                result = result * PRIME + ($xhdwdz == null ? 43 : $xhdwdz.hashCode());
                final Object $xhdwdh = this.getXhdwdh();
                result = result * PRIME + ($xhdwdh == null ? 43 : $xhdwdh.hashCode());
                final Object $xhdwyh = this.getXhdwyh();
                result = result * PRIME + ($xhdwyh == null ? 43 : $xhdwyh.hashCode());
                final Object $xhdwzh = this.getXhdwzh();
                result = result * PRIME + ($xhdwzh == null ? 43 : $xhdwzh.hashCode());
                final Object $invoiceRate = this.getInvoiceRate();
                result = result * PRIME + ($invoiceRate == null ? 43 : $invoiceRate.hashCode());
                final Object $discountCost = this.getDiscountCost();
                result = result * PRIME + ($discountCost == null ? 43 : $discountCost.hashCode());
                final Object $discountVat = this.getDiscountVat();
                result = result * PRIME + ($discountVat == null ? 43 : $discountVat.hashCode());
                final Object $discountSum = this.getDiscountSum();
                result = result * PRIME + ($discountSum == null ? 43 : $discountSum.hashCode());
                final Object $ewmUrl = this.getEwmUrl();
                result = result * PRIME + ($ewmUrl == null ? 43 : $ewmUrl.hashCode());
                final Object $pdfUrl = this.getPdfUrl();
                result = result * PRIME + ($pdfUrl == null ? 43 : $pdfUrl.hashCode());
                final Object $ofdUrl = this.getOfdUrl();
                result = result * PRIME + ($ofdUrl == null ? 43 : $ofdUrl.hashCode());
                final Object $payee = this.getPayee();
                result = result * PRIME + ($payee == null ? 43 : $payee.hashCode());
                final Object $maker = this.getMaker();
                result = result * PRIME + ($maker == null ? 43 : $maker.hashCode());
                final Object $qrcode = this.getQrcode();
                result = result * PRIME + ($qrcode == null ? 43 : $qrcode.hashCode());
                final Object $machineNum = this.getMachineNum();
                result = result * PRIME + ($machineNum == null ? 43 : $machineNum.hashCode());
                final Object $invoicePwd = this.getInvoicePwd();
                result = result * PRIME + ($invoicePwd == null ? 43 : $invoicePwd.hashCode());
                final Object $reason = this.getReason();
                result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
                final Object $invoiceCheckCode = this.getInvoiceCheckCode();
                result = result * PRIME + ($invoiceCheckCode == null ? 43 : $invoiceCheckCode.hashCode());
                final Object $expressType = this.getExpressType();
                result = result * PRIME + ($expressType == null ? 43 : $expressType.hashCode());
                final Object $invoiceGoodsName = this.getInvoiceGoodsName();
                result = result * PRIME + ($invoiceGoodsName == null ? 43 : $invoiceGoodsName.hashCode());
                final Object $expressNo = this.getExpressNo();
                result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
                final Object $expressUuid = this.getExpressUuid();
                result = result * PRIME + ($expressUuid == null ? 43 : $expressUuid.hashCode());
                final Object $oldInvoiceNum = this.getOldInvoiceNum();
                result = result * PRIME + ($oldInvoiceNum == null ? 43 : $oldInvoiceNum.hashCode());
                final Object $oldInvoiceType = this.getOldInvoiceType();
                result = result * PRIME + ($oldInvoiceType == null ? 43 : $oldInvoiceType.hashCode());
                final Object $oldSerialNo = this.getOldSerialNo();
                result = result * PRIME + ($oldSerialNo == null ? 43 : $oldSerialNo.hashCode());
                final Object $appid = this.getAppid();
                result = result * PRIME + ($appid == null ? 43 : $appid.hashCode());
                final Object $taxdiscCode = this.getTaxdiscCode();
                result = result * PRIME + ($taxdiscCode == null ? 43 : $taxdiscCode.hashCode());
                final Object $invoiceMonth = this.getInvoiceMonth();
                result = result * PRIME + ($invoiceMonth == null ? 43 : $invoiceMonth.hashCode());
                final Object $sslkjly = this.getSslkjly();
                result = result * PRIME + ($sslkjly == null ? 43 : $sslkjly.hashCode());
                final Object $sslkjlyBz = this.getSslkjlyBz();
                result = result * PRIME + ($sslkjlyBz == null ? 43 : $sslkjlyBz.hashCode());
                final Object $pphcSid = this.getPphcSid();
                result = result * PRIME + ($pphcSid == null ? 43 : $pphcSid.hashCode());
                final Object $fphcZt = this.getFphcZt();
                result = result * PRIME + ($fphcZt == null ? 43 : $fphcZt.hashCode());
                final Object $billNumber = this.getBillNumber();
                result = result * PRIME + ($billNumber == null ? 43 : $billNumber.hashCode());
                final Object $zfrq = this.getZfrq();
                result = result * PRIME + ($zfrq == null ? 43 : $zfrq.hashCode());
                final Object $qmbz = this.getQmbz();
                result = result * PRIME + ($qmbz == null ? 43 : $qmbz.hashCode());
                final Object $scbz = this.getScbz();
                result = result * PRIME + ($scbz == null ? 43 : $scbz.hashCode());
                final Object $sbbh = this.getSbbh();
                result = result * PRIME + ($sbbh == null ? 43 : $sbbh.hashCode());
                final Object $gmfZrrbs = this.getGmfZrrbs();
                result = result * PRIME + ($gmfZrrbs == null ? 43 : $gmfZrrbs.hashCode());
                final Object $qdbz = this.getQdbz();
                result = result * PRIME + ($qdbz == null ? 43 : $qdbz.hashCode());
                return result;
        }

        @Override
        public String toString() {
                return "InvoiceListDto(processingRecordNo=" + this.getProcessingRecordNo() + ", serialNo=" + this.getSerialNo() + ", oldInvoiceCode=" + this.getOldInvoiceCode() + ", invoiceNum=" + this.getInvoiceNum() + ", oldInvoiceDate=" + this.getOldInvoiceDate() + ", invoiceType=" + this.getInvoiceType() + ", invoiceSpecial=" + this.getInvoiceSpecial() + ", buyerName=" + this.getBuyerName() + ", buyerTaxno=" + this.getBuyerTaxno() + ", buyerAddrtel=" + this.getBuyerAddrtel() + ", buyerAddr=" + this.getBuyerAddr() + ", buyerBankno=" + this.getBuyerBankno() + ", buyerBankNumber=" + this.getBuyerBankNumber() + ", buyerEmail=" + this.getBuyerEmail() + ", buyerPhone=" + this.getBuyerPhone() + ", buyerCode=" + this.getBuyerCode() + ", sellerCode=" + this.getSellerCode() + ", sellerName=" + this.getSellerName() + ", sellerTaxno=" + this.getSellerTaxno() + ", sellerAddrtel=" + this.getSellerAddrtel() + ", sellerBankno=" + this.getSellerBankno() + ", xhdwdz=" + this.getXhdwdz() + ", xhdwdh=" + this.getXhdwdh() + ", xhdwyh=" + this.getXhdwyh() + ", xhdwzh=" + this.getXhdwzh() + ", invoiceCost=" + this.getInvoiceCost() + ", invoiceVat=" + this.getInvoiceVat() + ", invoiceSum=" + this.getInvoiceSum() + ", invoiceRate=" + this.getInvoiceRate() + ", discountCost=" + this.getDiscountCost() + ", discountVat=" + this.getDiscountVat() + ", discountSum=" + this.getDiscountSum() + ", ewmUrl=" + this.getEwmUrl() + ", pdfUrl=" + this.getPdfUrl() + ", ofdUrl=" + this.getOfdUrl() + ", payee=" + this.getPayee() + ", maker=" + this.getMaker() + ", qrcode=" + this.getQrcode() + ", machineNum=" + this.getMachineNum() + ", invoicePwd=" + this.getInvoicePwd() + ", invoiceRed=" + this.getInvoiceRed() + ", reason=" + this.getReason() + ", invoiceCheckCode=" + this.getInvoiceCheckCode() + ", invoiceMakeStatus=" + this.getInvoiceMakeStatus() + ", invoiceMakeType=" + this.getInvoiceMakeType() + ", invoiceStatus=" + this.getInvoiceStatus() + ", expressType=" + this.getExpressType() + ", multiTaxRate=" + this.getMultiTaxRate() + ", invoiceGoodsName=" + this.getInvoiceGoodsName() + ", expressNo=" + this.getExpressNo() + ", expressUuid=" + this.getExpressUuid() + ", oldInvoiceNum=" + this.getOldInvoiceNum() + ", oldInvoiceType=" + this.getOldInvoiceType() + ", oldSerialNo=" + this.getOldSerialNo() + ", appid=" + this.getAppid() + ", taxdiscCode=" + this.getTaxdiscCode() + ", invoiceMonth=" + this.getInvoiceMonth() + ", sslkjly=" + this.getSslkjly() + ", sslkjlyBz=" + this.getSslkjlyBz() + ", pphcSid=" + this.getPphcSid() + ", fphcZt=" + this.getFphcZt() + ", billNumber=" + this.getBillNumber() + ", zfrq=" + this.getZfrq() + ", qmbz=" + this.getQmbz() + ", scbz=" + this.getScbz() + ", pushEmail=" + this.getPushEmail() + ", pushSms=" + this.getPushSms() + ", sbbh=" + this.getSbbh() + ", gmfZrrbs=" + this.getGmfZrrbs() + ", qdbz=" + this.getQdbz() + ")";
        }
}
