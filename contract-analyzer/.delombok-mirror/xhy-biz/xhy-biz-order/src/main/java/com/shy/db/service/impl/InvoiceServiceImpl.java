package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.GlobalConfigBo;
import com.shy.common.bo.MemberBo;
import com.shy.common.bo.UserBo;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.spi.company.CompanyReadSpi;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.user.UserPoolSpi;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.entity.CompanyBusinessInfo;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.db.bo.InvoiceOperateLogExportBo;
import com.shy.db.dao.ZpInvoiceOperateLogMapper;
import com.shy.db.dao.ZpInvoiceRecordMapper;
import com.shy.db.eleInvoice.dto.CostDto;
import com.shy.db.entity.*;
import com.shy.db.enums.InvoiceOperateLogStatusEnum;
import com.shy.db.enums.InvoiceOperateLogTypeEnum;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.OrderWriteSupport;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InvoiceServiceImpl implements InvoiceService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InvoiceServiceImpl.class);
    @Resource
    private ZpInvoiceRecordMapper invoiceRecordMapper;
    @Resource
    private ZpInvoiceOperateLogMapper zpInvoiceOperateLogMapper;
    @Autowired
    private UserPoolSpi userPoolSpi;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberReadSpi memberReadSpi;
    @Autowired
    private ChamberConfigReadSpi chamberConfigReadSpi;
    @Autowired
    private FormService formService;
    // 订单更新改走支撑类（只依赖 orderMapper）：原直接注入 OrderService 会与 OrderServiceImpl 互注成环
    // （xhy Bean 循环依赖治理 #4049 环4）
    @Autowired
    private OrderWriteSupport orderWriteSupport;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private RedisUtil redisUtil;
    // 只读取支付单/装标题改走 PayNotifyQueryService：本类只需读，而 PayNotifyServiceImpl 反向注入 InvoiceService，
    // 互注即成环，故原来这处 @Lazy 已无存在必要（xhy Bean 循环依赖治理 #4049 环3）
    @Autowired
    private PayNotifyQueryService payNotifyQueryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRecord(ZpInvoiceRecord record) {
        dealFormAnswer(record);
        invoiceRecordMapper.insertSelective(record);
    }

    @Override
    public Map<Long, ZpInvoiceRecord> getByIds(List<Long> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpInvoiceRecord.class);
        example.or().andEqualTo("deleted", 0).andIn("id", ids);
        return invoiceRecordMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpInvoiceRecord::getId, e -> e));
    }

    private void dealFormAnswer(ZpInvoiceRecord record) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(record.getShId());
        if (record.getInvoiceHeaderAnswer() != null) {
            XhyFormAnswer headerAnswer = record.getInvoiceHeaderAnswer();
            headerAnswer.setShId(record.getShId());
            headerAnswer.setRecordId(record.getId());
            headerAnswer.setFormId(getFormId(record, formConfig));
            formService.saveAnswers(headerAnswer, true);
            Map<String, String> headerAnswerMap = formService.getFieldPropertyAnswer(headerAnswer.getAnswers());
            ReflectUtils.setProps(headerAnswerMap, record);
        }
        if (record.getInvoiceReceiverAnswer() != null) {
            XhyFormAnswer receiverAnswer = record.getInvoiceReceiverAnswer();
            receiverAnswer.setShId(record.getShId());
            receiverAnswer.setRecordId(record.getId());
            receiverAnswer.setFormId(formConfig.getInvoiceReceiverForm());
            formService.saveAnswers(receiverAnswer, true);
            Map<String, String> receiverAnswerMap = formService.getFieldPropertyAnswer(receiverAnswer.getAnswers());
            ReflectUtils.setProps(receiverAnswerMap, record);
        }
        //校验税号与单位名称是否一致
        GlobalConfigBo globalConfig = chamberConfigReadSpi.getGlobalConfig(record.getShId());
        if (globalConfig != null && globalConfig.getInvoiceHeaderCheck() && record.getInvoicingTo() == 2 && StringUtils.isNotBlank(record.getTaxNumber())) {
            List<CompanyBusinessInfo> businessInfos = CompanyInfoQuery.searchByCompanyName(record.getTaxNumber());
            if (CollUtil.isEmpty(businessInfos)) {
                throw new ValidateException("发票信息保存失败，无效的税号！");
            }
            CompanyBusinessInfo businessInfo = businessInfos.stream().filter(e -> e.getCompanyName().equals(record.getInvoiceHeader())).findAny().orElse(null);
            if (businessInfo == null) {
                throw new ValidateException("发票信息保存失败，发票抬头错误！");
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveRecord(ZpInvoiceRecord record, boolean needCheck) {
        boolean isAdd = record.getId() == null || record.getId() == 0;
        if (isAdd) {
            record.setId(SequenceUtils.getLongSequence());
        }
        Date now = new Date();
        dealFormAnswer(record);
        if (isAdd) {
            record.setCreateTime(now);
            record.setUpdateTime(now);
            if (record.getStatus() == null || record.getStatus() == -1) {
                record.setStatus(0);
            }
            invoiceRecordMapper.insertSelective(record);
            //如存在订单id 将发票记录id更新到订单表
            if (record.getOrderId() != null) {
                XhyChamberOrder order = new XhyChamberOrder();
                order.setId(record.getOrderId());
                order.setInvoiceRecordId(record.getId());
                orderWriteSupport.updateOrder(order, false);
            }
        } else {
            record.setUpdateTime(now);
            invoiceRecordMapper.updateByPrimaryKeySelective(record);
        }
    }

    @Override
    public void batchInsert(List<ZpInvoiceRecord> recordList) {
        if (!recordList.isEmpty()) {
            for (ZpInvoiceRecord record : recordList) {
                addRecord(record);
            }
        }
    }

    @Override
    public ZpInvoiceRecord getById(Long invoiceId) {
        if (invoiceId == null) {
            return null;
        }
        return invoiceRecordMapper.selectByPrimaryKey(invoiceId);
    }

    @Override
    public ZpInvoiceRecord getByIdWithForm(Long invoiceId) {
        return getByIdWithForm(invoiceId, null);
    }

    @Override
    public ZpInvoiceRecord getByIdWithForm(Long invoiceId, Integer shId) {
        ZpInvoiceRecord record = shId == null ? invoiceRecordMapper.selectByPrimaryKey(invoiceId) : invoiceRecordMapper.selectByPrimaryKeyWithTenant(invoiceId, shId);
        if (record != null) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(record.getShId());
            XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(record.getShId(), getFormId(record, formConfig), record.getId());
            record.setInvoiceHeaderAnswer(answer);
            record.setInvoiceReceiverAnswer(formService.getAnsByRecordIdLimitOne(record.getShId(), formConfig.getInvoiceReceiverForm(), record.getId()));
            //兼容老数据
            if (record.getInvoiceHeaderAnswer() == null && record.getInvoiceReceiverAnswer() == null) {
                genInvoiceFormAnswer(record);
            }
        }
        return record;
    }

    /**
     * 为了兼容没有动态表单的老数据
     */
    private void genInvoiceFormAnswer(ZpInvoiceRecord record) {
        //处理抬头
        Integer shId = record.getShId();
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long formId = getFormId(record, formConfig);
        XhyFormAnswer headAnswers = genInvoiceBySubjectType(record, shId, formId);
        if (headAnswers != null) {
            record.setInvoiceHeaderAnswer(headAnswers);
        }
        //处理接收人信息
        XhyFormAnswer receiverAnswers = genInvoiceBySubjectType(record, shId, formConfig.getInvoiceReceiverForm());
        if (receiverAnswers != null) {
            record.setInvoiceReceiverAnswer(receiverAnswers);
        }
    }

    public Long getFormId(ZpInvoiceRecord record, XhyGlobalFormConfig formConfig) {
        return record.getInvoicingTo() == 1 ? formConfig.getInvoicePersonNormalForm() : (record.getSpecialTicket() ? formConfig.getInvoiceCompanySpecialForm() : formConfig.getInvoiceCompanyNormalForm());
    }

    private XhyFormAnswer genInvoiceBySubjectType(ZpInvoiceRecord record, Integer shId, Long formId) {
        List<XhyFormField> questions = formService.getFields(shId, formId, false);
        if (CommonUtil.collectionIsNotNull(questions)) {
            List<FormFieldBo> answers = new ArrayList<>();
            for (XhyFormField question : questions) {
                if (CommonUtil.isNotBlank(question.getFieldProperty())) {
                    FormFieldBo formAnswer = new FormFieldBo();
                    formAnswer.setSortOrder(0);
                    formAnswer.setId(question.getId());
                    FormAnswerItem answerItem = new FormAnswerItem();
                    if (ReflectUtil.hasField(ZpInvoiceRecord.class, question.getFieldProperty())) {
                        Object fieldValue = ReflectUtil.getFieldValue(record, question.getFieldProperty());
                        answerItem.setAnswer(fieldValue == null ? "" : fieldValue.toString());
                    }
                    formAnswer.setAnswerItems(Collections.singletonList(answerItem));
                    answers.add(formAnswer);
                }
            }
            XhyFormAnswer formAnswers = new XhyFormAnswer();
            formAnswers.setAnswers(answers);
            formAnswers.setShId(shId);
            //todo
//            formAnswers.setSubjectId(subjectId);
//            formAnswers.setSubjectType(subjectType);
            return formAnswers;
        }
        return null;
    }

    @Override
    public void updateById(ZpInvoiceRecord invoiceRecord, boolean needUpdateForm) {
        if (needUpdateForm) {
            dealFormAnswer(invoiceRecord);
        }
        invoiceRecord.setUpdateTime(new Date());
        invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord);
    }

    @Override
    public ZpInvoiceRecord getInvoiceDetailByOrder(TkPayNotify notify) {
        if (notify == null || notify.getInvoiceId() > 0) {
            throw new ValidateException("未找到订单信息，或订单已有发票信息！");
        }
        ZpInvoiceRecord record = new ZpInvoiceRecord();
        UserBo user = userPoolSpi.getById(notify.getUserId());
        if (user == null) {
            throw new ValidateException("未找到支付人信息！");
        }
        record.setInvoiceHeader(user.getCompanyName());
        record.setEmail(user.getEmail());
        record.setPayTicket(notify.getPayTicket());
        record.setInvoiceValue(notify.getActualFee());
        //默认发送给单位
        record.setInvoicingTo(2);
        if (notify.getMemberId() > 0) {
            MemberBo member = memberReadSpi.getByIds(Collections.singletonList(notify.getMemberId())).stream().findFirst().orElse(null);
            if (member != null && member.getCompanyId() > 0) {
                XhyCompany company = companyService.findById(member.getCompanyId(), false);
                record.setInvoiceHeader(company == null ? null : company.getCompanyName());
                record.setTaxNumber(company == null ? null : company.getCreditCode());
            }
        }
        return record;
    }

    @Override
    public CostDto calculateCost(Integer sum, Double vat, Double cost) {
        if ((sum != null && sum <= 0) || vat < 0 || cost <= 0) {
            throw new ValidateException("金额相关数据不能小于或等于0");
        }
        CostDto costDto = new CostDto();
        if (vat >= 1) {
            vat = vat / 100;
        }
        //总金额
        BigDecimal totalCost = BigDecimal.valueOf(cost);
        //不含税金额
        BigDecimal goodsCost = totalCost.divide(new BigDecimal(1 + vat), 3, RoundingMode.HALF_EVEN);
        costDto.setGoodsCost(goodsCost.doubleValue());
        //税额
        BigDecimal goodsVat = totalCost.multiply(new BigDecimal(vat)).divide(new BigDecimal(1 + vat), 3, RoundingMode.HALF_UP);
        costDto.setGoodsVat(goodsVat.doubleValue());
        //不含税单价
        if (sum == null || sum == 1) {
            costDto.setGoodsPrice(goodsCost.doubleValue());
        } else {
            BigDecimal goodsPrice = goodsCost.divide(new BigDecimal(sum), 3, RoundingMode.HALF_UP);
            costDto.setGoodsPrice(goodsPrice.doubleValue());
        }
        if (sum == null) {
            costDto.setGoodsPrice(null);
        }
        return costDto;
    }

    @Override
    public void batchUpdate(List<ZpInvoiceRecord> invoicedList) {
        if (CollUtil.isNotEmpty(invoicedList)) {
            invoiceRecordMapper.batchUpdateSelective(invoicedList);
        }
    }

    @Override
    public Map<Long, ZpInvoiceRecord> getByIdsWithFormAnswer(Integer shId, List<Long> invoiceIds) {
        Map<Long, ZpInvoiceRecord> recordMap = getByIds(invoiceIds);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> answerList = formService.getAnsByRecordIds(shId, formConfig.getInvoiceReceiverForm(), invoiceIds);
        Map<Long, XhyFormAnswer> answerMap = answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, (a, b) -> a));
        recordMap.forEach((key, value) -> value.setInvoiceReceiverAnswer(answerMap.get(key)));
        return recordMap;
    }

    @Override
    public void markNotRequire(Long invoiceId) {
        markNotRequire(invoiceId, null);
    }

    @Override
    public void markNotRequire(Long invoiceId, Integer shId) {
        ZpInvoiceRecord invoiceRecord = shId == null ? invoiceRecordMapper.selectByPrimaryKey(invoiceId) : invoiceRecordMapper.selectByPrimaryKeyWithTenant(invoiceId, shId);
        AssertUtils.error(invoiceRecord == null, "未找到发票信息！");
        AssertUtils.error(invoiceRecord.getStatus() >= 1, "提交失败，发票已开出！");
        invoiceRecord.setStatus(InvoiceStatusEnum.NO_NEED.getInvoiceStatus());
        invoiceRecord.setUpdateTime(new Date());
        invoiceRecordMapper.updateByPrimaryKeySelective(invoiceRecord);
    }

    @Override
    public void saveInvoiceOperateLog(Integer shId, Long invoiceRecordId, Long orderId, BigDecimal invoiceValue, String invoiceHeader, InvoiceOperateLogTypeEnum optType, InvoiceOperateLogStatusEnum optStatus, Long optUser) {
        saveInvoiceOperateLog(shId, invoiceRecordId, orderId, invoiceValue, invoiceHeader, optType, optStatus, optUser, null);
    }

    @Override
    public void saveInvoiceOperateLog(Integer shId, Long invoiceRecordId, Long orderId, BigDecimal invoiceValue, String invoiceHeader, InvoiceOperateLogTypeEnum optType, InvoiceOperateLogStatusEnum optStatus, Long optUser, String reason) {
        if (shId == null || orderId == null || optType == null || optStatus == null) {
            return;
        }
        try {
            ZpInvoiceOperateLog row = new ZpInvoiceOperateLog();
            row.setId(SequenceUtils.getLongSequence());
            row.setShId(shId);
            row.setInvoiceRecordId(invoiceRecordId);
            row.setOrderId(orderId);
            row.setInvoiceValue(invoiceValue);
            row.setInvoiceHeader(invoiceHeader);
            row.setOptType(optType.getCode());
            row.setOptStatus(optStatus.getCode());
            row.setOptUser(optUser);
            row.setOptTime(new Date());
            // 原因列限 500（varchar(500)）：流水表是给财务看的一句话说明，不做长文本存储
            row.setReason(StrUtil.sub(reason, 0, REASON_MAX_LENGTH));
            zpInvoiceOperateLogMapper.insertSelective(row);
        } catch (Exception e) {
            log.error("保存发票操作记录失败 shId={} orderId={} type={} status={}", shId, orderId, optType, optStatus, e);
        }
    }

    /**
     * 发票流水原因列长度上限，与 DDL 的 varchar(500) 对齐
     */
    private static final int REASON_MAX_LENGTH = 500;

    @Override
    public void saveInvoiceOperateLog(List<ZpInvoiceOperateLog> operateLogList) {
        zpInvoiceOperateLogMapper.batchInsertSelectiveWithoutGeneratedKeys(operateLogList);
    }

    @Override
    public Map<String, Object> getInvoiceOperateLogList(Integer shId, Date startTime, Date endTime, Integer page, Integer limit) {
        PageHelper.startPage(page, limit);
        List<ZpInvoiceOperateLog> list = getInvoiceOperateLogs(shId, startTime, endTime);
        //填充订单信息
        fillPayNotifyInfo(list);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        return map;
    }

    /**
     * 填充订单信息
     */
    private void fillPayNotifyInfo(List<ZpInvoiceOperateLog> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        // 填充操作人姓名
        List<Long> userIds = list.stream().map(ZpInvoiceOperateLog::getOptUser).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isNotEmpty(userIds)) {
            Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
            list.forEach(item -> {
                UserBo user = userMap.get(item.getOptUser());
                item.setOptUserName(user == null ? "" : user.getUsername());
            });
        }
        // 填充事项名称、事项类别
        List<Integer> payNotifyIds = list.stream().filter(e -> e.getShId() > 0).map(ZpInvoiceOperateLog::getOrderId).map(Long::intValue).collect(Collectors.toList());
        List<TkPayNotify> payNotifies = payNotifyQueryService.getByIds(payNotifyIds);
        if (CollUtil.isNotEmpty(payNotifies)) {
            payNotifyQueryService.setTitle(payNotifies);
            Map<Integer, TkPayNotify> payNotifyMap = payNotifies.stream().collect(Collectors.toMap(TkPayNotify::getId, e -> e, (a, b) -> a));
            for (ZpInvoiceOperateLog operateLog : list) {
                if (operateLog.getOrderId() == null) {
                    continue;
                }
                TkPayNotify tkPayNotify = payNotifyMap.get(operateLog.getOrderId().intValue());
                if (tkPayNotify != null) {
                    operateLog.setTitle(tkPayNotify.getTitle());
                    operateLog.setOrderType(tkPayNotify.getOrderType());
                    operateLog.setOutTradeNo(tkPayNotify.getOutTradeNo());
                }
            }
        }
    }

    @Override
    public String exportInvoiceOperateLog(Integer shId, Date startTime, Date endTime) {
        List<ZpInvoiceOperateLog> list = getInvoiceOperateLogs(shId, startTime, endTime);
        AssertUtils.error(CollUtil.isEmpty(list), "暂无数据！");
        //填充订单信息
        fillPayNotifyInfo(list);
        List<InvoiceOperateLogExportBo> exportList = list.stream().map(item -> {
            InvoiceOperateLogExportBo exportBo = new InvoiceOperateLogExportBo();
            exportBo.setInvoiceRecordId(item.getInvoiceRecordId());
            exportBo.setOrderId(item.getOrderId());
            exportBo.setOutTradeNo(item.getOutTradeNo());
            exportBo.setInvoiceHeader(item.getInvoiceHeader());
            exportBo.setInvoiceValue(item.getInvoiceValue());
            InvoiceOperateLogTypeEnum optTypeEnum = InvoiceOperateLogTypeEnum.fromCode(item.getOptType());
            exportBo.setOptType(optTypeEnum == null ? "" : optTypeEnum.getDesc());
            InvoiceOperateLogStatusEnum optStatusEnum = InvoiceOperateLogStatusEnum.fromCode(item.getOptStatus());
            exportBo.setOptStatus(optStatusEnum == null ? "" : optStatusEnum.getDesc());
            exportBo.setOptUserName(item.getOptUserName());
            exportBo.setOptTime(item.getOptTime() == null ? "" : DateUtil.formatDateTime(item.getOptTime()));
            exportBo.setReason(item.getReason());
            return exportBo;
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(exportList, "发票操作记录", null, InvoiceOperateLogExportBo.class);
        return cosClientUtils.uploadFile(bytes, shId, "发票操作记录", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public void updateRedPunchStatus(Integer shId, Long recordId, boolean isSuccess, Integer notifyId, Long optUserId, String reason, String redInvoiceNum) {
        ZpInvoiceRecord record = new ZpInvoiceRecord();
        record.setId(recordId);
        if (isSuccess) {
            record.setStatus(InvoiceStatusEnum.RED_PUNCH.getInvoiceStatus());
            record.setDownloadUrl("");
            // 冲红成功，清空失败原因与"受理中"中间态（确认单号/受理时间只服务于回查）
            record.setAutoInvoiceReason("");
            record.setRedReqBillNo("");
            if (StringUtils.isNotBlank(redInvoiceNum)) {
                // 红字发票号码单独落列：不覆盖蓝票 invoice_num（税局核对、售后追溯都要用蓝票号）
                record.setRedInvoiceNum(redInvoiceNum);
            }
            //增加开票操作记录：红冲成功把红字发票号记进原因列（财务对账要用），无票号则留空
            saveInvoiceOperateLog(shId, record.getId(), notifyId == null ? null : Long.valueOf(notifyId), record.getInvoiceValue(), record.getInvoiceHeader(), InvoiceOperateLogTypeEnum.RED_PUNCH, InvoiceOperateLogStatusEnum.SUCCESS, optUserId, StringUtils.isNotBlank(redInvoiceNum) ? "红字发票号：" + redInvoiceNum : null);
        } else {
            // 红冲失败：回到"已开票"（原蓝票仍有效）。把失败原因写入 autoInvoiceReason，
            // 订单列表通过 PayNotifyServiceImpl 拷贝该字段展示，与"开票失败原因"一致。
            String failReason = StrUtil.sub("红冲失败：" + (reason == null ? "" : reason), 0, 1000);
            record.setStatus(InvoiceStatusEnum.FINISHED.getInvoiceStatus());
            record.setAutoInvoiceReason(failReason);
            record.setRedReqBillNo("");
            // 失败也写一条流水（原来只有成功写），否则发票流水里只看到"失败"两个字、看不到原因
            saveInvoiceOperateLog(shId, recordId, notifyId == null ? null : Long.valueOf(notifyId), record.getInvoiceValue(), record.getInvoiceHeader(), InvoiceOperateLogTypeEnum.RED_PUNCH, InvoiceOperateLogStatusEnum.FAIL, optUserId, failReason);
            log.warn("发票红冲失败，recordId={}，原因：{}", recordId, reason);
        }
        record.setUpdateTime(new Date());
        updateById(record, false);
    }

    @Override
    public void startRedPunch(Integer shId, Long recordId, Integer notifyId, String billNumber) {
        ZpInvoiceRecord record = new ZpInvoiceRecord();
        record.setId(recordId);
        // 先落「红冲处理中」+ 受理时间 + 提示，再入回查队列：
        // 入队是"我们要冲这张票"的持久意图，不依赖随后那次异步调用是否拿到响应
        record.setStatus(InvoiceStatusEnum.RED_PUNCH_ING.getInvoiceStatus());
        record.setRedReqTime(new Date());
        record.setAutoInvoiceReason("红冲已提交，正在处理，系统会自动核查结果");
        record.setUpdateTime(new Date());
        updateById(record, false);
        if (StrUtil.isNotBlank(billNumber)) {
            // 成员格式：记录id|订单号|支付订单id（回查收敛时要写发票流水，流水的订单号是支付订单id）
            redisUtil.sSet(Constants.INVOICE_RED_CONFIRM_ID, recordId + "|" + billNumber + "|" + (notifyId == null ? "" : notifyId));
        } else {
            log.warn("发起红冲但缺少订单号，无法进入回查队列 recordId={}", recordId);
        }
        log.info("发起票税通红冲，已入回查队列 recordId={} billNumber={}", recordId, billNumber);
    }

    @Override
    public void updateRedPunchAccepted(Integer shId, Long recordId, Integer notifyId, Long optUserId, String reqBillNo) {
        ZpInvoiceRecord record = new ZpInvoiceRecord();
        record.setId(recordId);
        // 保持「红冲处理中」：受理不等于完成，等确认单走完由回查任务收敛成已冲红/已开票
        record.setStatus(InvoiceStatusEnum.RED_PUNCH_ING.getInvoiceStatus());
        record.setRedReqBillNo(StringUtils.defaultString(reqBillNo));
        record.setRedReqTime(new Date());
        // 原因文案供列表 tooltip 直接展示（前端只负责渲染，不拼文案）
        record.setAutoInvoiceReason(StringUtils.isNotBlank(reqBillNo) ? "红冲已提交，等待税局确认（确认单号：" + reqBillNo + "）" : "红冲已提交，等待税局确认");
        record.setUpdateTime(new Date());
        updateById(record, false);
        log.info("票税通红冲已受理，等待确认单结果 recordId={} reqBillNo={}", recordId, reqBillNo);
    }

    @Override
    public void updateRedPunchTimeout(Integer shId, Long recordId, Integer notifyId, String reqBillNo) {
        ZpInvoiceRecord record = new ZpInvoiceRecord();
        record.setId(recordId);
        // 超时兜底：不判失败（原蓝票仍有效、红冲可能仍在进行），回到「已开票」并把确认单号留在原因里供人工核实
        String reason = StrUtil.sub("红冲结果未确认，请到票税通后台核实" + (StringUtils.isNotBlank(reqBillNo) ? "（确认单号：" + reqBillNo + "）" : ""), 0, 1000);
        record.setStatus(InvoiceStatusEnum.FINISHED.getInvoiceStatus());
        record.setAutoInvoiceReason(reason);
        record.setUpdateTime(new Date());
        updateById(record, false);
        // 同样写一条失败流水，让财务在发票流水里能看到"红冲未确认"这个终态
        saveInvoiceOperateLog(shId, recordId, notifyId == null ? null : Long.valueOf(notifyId), record.getInvoiceValue(), record.getInvoiceHeader(), InvoiceOperateLogTypeEnum.RED_PUNCH, InvoiceOperateLogStatusEnum.FAIL, null, reason);
        log.warn("票税通红冲结果超时未确认，回到已开票待人工核实 recordId={} reqBillNo={}", recordId, reqBillNo);
    }

    /**
     * 查询发票操作记录，统一处理时间范围和排序逻辑。
     */
    private List<ZpInvoiceOperateLog> getInvoiceOperateLogs(Integer shId, Date startTime, Date endTime) {
        if (startTime != null) {
            startTime = DateUtil.beginOfDay(startTime);
        }
        if (endTime != null) {
            endTime = DateUtil.endOfDay(endTime);
        }
        ZPExample example = new ZPExample(ZpInvoiceOperateLog.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId);
        if (startTime != null) {
            criteria.andGreaterThanOrEqualTo("optTime", startTime);
        }
        if (endTime != null) {
            criteria.andLessThanOrEqualTo("optTime", endTime);
        }
        example.setOrderByClause("opt_time desc");
        return zpInvoiceOperateLogMapper.selectByExample(example);
    }
}
