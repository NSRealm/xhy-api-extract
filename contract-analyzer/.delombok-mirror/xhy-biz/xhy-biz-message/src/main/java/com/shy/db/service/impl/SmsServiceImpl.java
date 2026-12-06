package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.*;
import com.shy.common.dto.SmsRecordForSendDto;
import com.shy.common.dto.export.SmsRecordExportDto;
import com.shy.common.entity.ZpSmsRecordForSend;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.common.enums.SmsTemplateEnum;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.sms.SMSResponse;
import com.shy.common.sms.SMSUtil;
import com.shy.common.sms.SmsResponseData;
import com.shy.common.sms.SmsSendData;
import com.shy.common.util.*;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.TkSmsBatchMapper;
import com.shy.db.dao.TkSmsRecordMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.TkSmsBatch;
import com.shy.db.entity.TkSmsRecord;
import com.shy.db.entity.XhyCompany;
import com.shy.db.service.CompanyService;
import com.shy.db.service.SmsService;
import com.shy.db.service.UserService;
import com.shy.db.service.support.ImportBatchRowSupport;
import com.shy.db.service.support.SmsImportBatchStore;
import com.shy.db.spi.receipt.ReceiptResourceVarSpi;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.offer.MemberOfferReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.SmsBatchResultCountVo;
import com.shy.db.vo.SmsBatchVo;
import com.shy.db.vo.TkSmsTemplateForStatistics;
import com.shy.db.vo.ZpSmsRecordCountByType;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import tk.mybatis.mapper.entity.Example;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/21
 */
@Service
public class SmsServiceImpl implements SmsService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SmsServiceImpl.class);
    /**
     * 表格导入约定的手机号列名（与 `uploadMessageTemplate` 校验表头时用的列名一致）
     */
    private static final String MOBILE_COLUMN = "手机号码";
    /**
     * 表格导入的收件人未匹配到系统用户时，`#{jobName}` 的兜底值（沿用改动前前端的口径）
     */
    private static final String IMPORT_DEFAULT_JOB_NAME = "用户";
    /**
     * zp_sms_record.result：1 成功
     */
    private static final int RESULT_SUCCESS = 1;
    /**
     * zp_sms_record.result：0 失败（失败重发只挑这一种）
     */
    private static final int RESULT_FAIL = 0;
    /**
     * zp_sms_record.result：-1 推送中（状态不明，回执未到，不在重发范围）
     */
    private static final int RESULT_PENDING = -1;
    @Autowired
    private TkSmsRecordMapper smsRecordMapper;
    @Autowired
    private TkSmsBatchMapper smsBatchMapper;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private MemberReadSpi memberReadSpi;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberOfferReadSpi memberOfferReadSpi;
    @Autowired
    private ChamberConfigReadSpi chamberConfigReadSpi;
    // 资源变量解析经 SPI 注册分发（List 遍历，缺失实现安全降级），不再单例强依赖活动域
    @Autowired
    private ReceiptResourceVarResolver receiptResourceVarResolver;
    // 批量短信「落短信记录 + 扣减短信余额」的原子写专用：网关调用在事务外，本地写用模板显式开一个短事务
    @Autowired
    private TransactionTemplate transactionTemplate;
    // 导入名单暂存：Excel 导入时暂存解析结果，发送时按 batchId 取回表格列（避免整份名单进 body 导致验签失败）
    @Autowired
    private SmsImportBatchStore smsImportBatchStore;

    @Override
    public Map<String, Object> getSmSRecordList(int shId, int page, int rows, Integer type, String mobile, Integer result, Date startTime, Date endTime, Long batchId) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (chamber == null) {
            return null;
        }
        Integer smsNumber = chamber.getSmsNumber();
        if (null == smsNumber) {
            smsNumber = 0;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("smsNumber", smsNumber);
        Integer successCount = smsRecordMapper.selectCostCountByShId(shId);
        int failCount = getFailCount(shId);
        map.put("successCount", successCount);
        map.put("failCount", failCount);
        PageHelper.startPage(page, rows);
        List<TkSmsRecord> list = selectRecordListByShId(shId, type, mobile, result, startTime, endTime, batchId);
        if (list.isEmpty()) {
            return map;
        }
        memberUserSpi.disposeJobName(shId, list);
        for (TkSmsRecord item : list) {
            item.setTypeName(SmsTemplateEnum.getEnumByType(item.getType()).getTypeName());
        }
        checkListCover(shId, list);
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    private void checkListCover(Integer shId, List<TkSmsRecord> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        GlobalConfigBo chamberSetting = chamberConfigReadSpi.getGlobalConfig(shId);
        if (chamberSetting == null) {
            return;
        }
        if (Objects.equals(chamberSetting.getListCoverMobile(), true)) {
            for (TkSmsRecord record : list) {
                if (record != null && record.getMobile() != null) {
                    record.setMobile(DesensitizedUtil.mobilePhone(record.getMobile()));
                }
            }
        }
    }

    @Override
    public String exportRecords(int shId, Integer type, String mobile, Integer result, Date startTime, Date endTime) {
        List<TkSmsRecord> list = selectRecordListByShId(shId, type, mobile, result, startTime, endTime, null);
        memberUserSpi.disposeJobName(shId, list);
        for (TkSmsRecord item : list) {
            item.setTypeName(SmsTemplateEnum.getEnumByType(item.getType()).getTypeName());
        }
        List<SmsRecordExportDto> exportDtoList = list.stream().map(e -> {
            SmsRecordExportDto exportDto = new SmsRecordExportDto();
            BeanUtil.copyProperties(e, exportDto);
            String resultStr = "";
            if (e.getResult() == -1) {
                resultStr = "推送中";
            } else if (e.getResult() == 0) {
                resultStr = "失败";
            } else if (e.getResult() == 1) {
                resultStr = "成功";
            }
            exportDto.setResult(resultStr);
            return exportDto;
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(exportDtoList, "短信记录导出", null, SmsRecordExportDto.class, true);
        return cosClientUtils.uploadFile(bytes, shId, "短信记录导出", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private int getFailCount(int shId) {
        ZPExample example = new ZPExample(TkSmsRecord.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("result", 0);
        return smsRecordMapper.selectCountByExample(example);
    }

    private List<TkSmsRecord> selectRecordListByShId(int shId, Integer type, String mobile, Integer result, Date startTime, Date endTime, Long batchId) {
        ZPExample example = new ZPExample(TkSmsRecord.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        if (StringUtils.isNotBlank(mobile)) {
            criteria.andLike("mobile", "%" + mobile + "%");
        }
        if (result != null) {
            criteria.andEqualTo("result", result);
        }
        // 批次详情弹窗复用本方法：非空才加批次条件，老调用方（不传批次）行为完全不变
        if (batchId != null) {
            criteria.andEqualTo("batchId", batchId);
        }
        if (startTime != null) {
            criteria.andGreaterThanOrEqualTo("createTime", startTime);
        }
        if (endTime != null) {
            criteria.andLessThanOrEqualTo("createTime", endTime);
        }
        example.setOrderByClause("create_time desc");
        return smsRecordMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getSmsBatchList(Integer shId, Integer page, Integer limit, Date startTime, Date endTime) {
        PageHelper.startPage(page, limit);
        List<TkSmsBatch> batchList = selectBatchList(shId, startTime, endTime);
        Map<String, Object> map = new HashMap<>();
        map.put("count", (int) PageInfo.of(batchList).getTotal());
        map.put("list", toBatchVoList(shId, batchList));
        return map;
    }

    @Override
    public SmsBatchVo getSmsBatchDetail(Integer shId, Long batchId) {
        TkSmsBatch batch = selectBatch(shId, batchId);
        if (batch == null) {
            throw new ValidateException("批次不存在或已删除！");
        }
        return toBatchVoList(shId, Collections.singletonList(batch)).get(0);
    }

    @Override
    public Long resendFailedBatch(Integer shId, Long batchId, Long operatorId) {
        if (shId == null || batchId == null) {
            throw new ValidateException("参数有误，请刷新页面后重试！");
        }
        // 1) 批次必须属于本协会（多租户校验，不接受仅按 batchId 查询）
        TkSmsBatch sourceBatch = selectBatch(shId, batchId);
        if (sourceBatch == null) {
            throw new ValidateException("批次不存在或已删除！");
        }
        // 2) 同一批次只允许重发一次：原批次的失败记录状态不会因重发而改变，允许反复重发就无法防「同一批号码被重复发送 + 重复扣费」
        if (sourceBatch.getResendBatchId() != null) {
            throw new ValidateException("该批次已重发过（批次 #{}），点「已重发」可直接查看该批次", sourceBatch.getResendBatchId());
        }
        // 3) 只挑明确失败（result=0）：-1 是推送中，回执还没回来，重发会重复发送（回执到达后可能又算成功）
        List<TkSmsRecord> failedRecords = selectFailedRecords(shId, batchId);
        if (CollUtil.isEmpty(failedRecords)) {
            throw new ValidateException("该批次没有可重发的失败短信！");
        }
        Integer type = sourceBatch.getType();
        TkChamber chamber = chamberSmsValid(shId, type);
        SmsTemplateEnum templateEnum = SmsTemplateEnum.getEnumByType(type);
        // 4) 新批次：内容沿用来源批次原文、来源批次id 留痕、操作人取本次重发人
        TkSmsBatch newBatch = new TkSmsBatch();
        newBatch.setId(SequenceUtils.getLongSequence());
        newBatch.setShId(shId);
        newBatch.setType(type);
        newBatch.setContent(sourceBatch.getContent());
        newBatch.setOperatorId(operatorId);
        newBatch.setOperatorName(getUserName(operatorId));
        newBatch.setSourceBatchId(batchId);
        // 5) 失败记录 → 待重发记录（新主键 + 新批次；内容直接用记录里的成品，绝不能再去替换变量，
        //    否则 replaceMsgVar 会把「 <协会名>」签名追加第二次）
        List<TkSmsRecord> resendRecords = buildResendRecords(failedRecords, newBatch.getId());
        // 6) 来源批次的「已重发」标记与记录落库同事务；只带要更新的字段，避免覆盖其他列
        TkSmsBatch resendSource = new TkSmsBatch();
        resendSource.setId(batchId);
        resendSource.setResendBatchId(newBatch.getId());
        boolean sent = sendRecordsByGateway(chamber, templateEnum, shId, resendRecords, newBatch, resendSource);
        if (!sent) {
            // 首发链路遇到「余额不足且该类型可静默跳过」或「网关无响应」时是不落库的；重发必须给用户明确反馈，
            // 否则会以为已经重发（返回一个新批次id 但库里什么都没有）
            throw new ValidateException("本次重发未提交（短信余量不足或网关无响应），请稍后重试！");
        }
        return newBatch.getId();
    }

    /**
     * 按协会 + 批次id取批次（软删过滤）；抽成私有方法便于列表/详情/重发复用，避免内联构建 ZPExample
     */
    private TkSmsBatch selectBatch(Integer shId, Long batchId) {
        ZPExample example = new ZPExample(TkSmsBatch.class);
        example.or().andEqualTo("shId", shId).andEqualTo("id", batchId).andEqualTo("deleted", false);
        return smsBatchMapper.selectByExampleLimitOne(example);
    }

    /**
     * 批次列表：协会 + 未删除 + 群发时间范围，按群发时间倒序（走 idx_sh_deleted_time，排序不需要 filesort）
     */
    private List<TkSmsBatch> selectBatchList(Integer shId, Date startTime, Date endTime) {
        ZPExample example = new ZPExample(TkSmsBatch.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (startTime != null) {
            criteria.andGreaterThanOrEqualTo("createTime", startTime);
        }
        if (endTime != null) {
            criteria.andLessThanOrEqualTo("createTime", endTime);
        }
        example.setOrderByClause("create_time desc");
        return smsBatchMapper.selectByExample(example);
    }

    /**
     * 批次内明确失败的记录（result=0）；-1（推送中）不在重发范围
     */
    private List<TkSmsRecord> selectFailedRecords(Integer shId, Long batchId) {
        ZPExample example = new ZPExample(TkSmsRecord.class);
        example.or().andEqualTo("shId", shId).andEqualTo("batchId", batchId).andEqualTo("result", RESULT_FAIL).andEqualTo("deleted", 0);
        example.setOrderByClause("id asc");
        return smsRecordMapper.selectByExample(example);
    }

    /**
     * 失败记录 → 待重发记录：换新主键与新批次，手机号/内容/用户/计费条数原样沿用，状态重置为推送前。
     * <p>create_time 交给库默认（与首发一致）；msg_id/description 清空，等本次网关回填。</p>
     */
    private List<TkSmsRecord> buildResendRecords(List<TkSmsRecord> failedRecords, Long newBatchId) {
        List<TkSmsRecord> resendRecords = new ArrayList<>(failedRecords.size());
        for (TkSmsRecord failed : failedRecords) {
            TkSmsRecord record = new TkSmsRecord();
            record.setId(SequenceUtils.getLongSequence());
            record.setShId(failed.getShId());
            record.setUserId(failed.getUserId());
            record.setMobile(failed.getMobile());
            record.setContent(failed.getContent());
            record.setType(failed.getType());
            record.setCostCount(failed.getCostCount());
            record.setBatchId(newBatchId);
            record.setResult(RESULT_FAIL);
            resendRecords.add(record);
        }
        return resendRecords;
    }

    /**
     * 批次实体 → VO，并一次性把当页批次的成功/失败/状态不明条数聚合回填（不按批次循环查库）。
     * <p>计数走记录表实时聚合：回执会把 -1 异步改成 1/0，冗余计数一旦漏更新就永远对不上。</p>
     */
    private List<SmsBatchVo> toBatchVoList(Integer shId, List<TkSmsBatch> batchList) {
        List<SmsBatchVo> voList = new ArrayList<>(batchList.size());
        if (CollUtil.isEmpty(batchList)) {
            return voList;
        }
        List<Long> batchIds = batchList.stream().map(TkSmsBatch::getId).collect(Collectors.toList());
        Map<Long, Map<Integer, Integer>> countMap = buildBatchResultCountMap(shId, batchIds);
        for (TkSmsBatch batch : batchList) {
            SmsBatchVo vo = new SmsBatchVo();
            BeanUtils.copyProperties(batch, vo);
            vo.setTypeName(SmsTemplateEnum.getEnumByType(batch.getType()).getTypeName());
            Map<Integer, Integer> resultCount = countMap.getOrDefault(batch.getId(), Collections.emptyMap());
            vo.setSuccessCount(resultCount.getOrDefault(RESULT_SUCCESS, 0));
            vo.setFailCount(resultCount.getOrDefault(RESULT_FAIL, 0));
            vo.setPendingCount(resultCount.getOrDefault(RESULT_PENDING, 0));
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 一次聚合当页批次的结果条数：Map&lt;批次id, Map&lt;发送状态, 条数&gt;&gt;
     */
    private Map<Long, Map<Integer, Integer>> buildBatchResultCountMap(Integer shId, List<Long> batchIds) {
        List<SmsBatchResultCountVo> counts = smsRecordMapper.countResultByBatchIds(shId, batchIds);
        Map<Long, Map<Integer, Integer>> countMap = new HashMap<>();
        for (SmsBatchResultCountVo count : counts) {
            countMap.computeIfAbsent(count.getBatchId(), key -> new HashMap<>()).put(count.getResult(), count.getTotal());
        }
        return countMap;
    }

    @Override
    public Integer sendMessageSingle(ZpSmsRecordForSend recordDto, TkChamber chamber) {
        return sendMessageSingle(recordDto, chamber, SmsSendSourceEnum.AUTO);
    }

    @Override
    public Integer sendMessageSingle(ZpSmsRecordForSend recordDto, TkChamber chamber, SmsSendSourceEnum source) {
        if (isAutoSmsBlocked(recordDto == null ? null : recordDto.getShId(), source)) {
            return 0;
        }
        String phoneNumber = recordDto.getMobile();
        Integer type = recordDto.getType();
        if (null == type) {
            return 0;
        }
        String smsClosed;
        if (null != chamber) {
            recordDto.setSmsSign(chamber.getSmsSign());
            smsClosed = chamber.getCloseSms();
        } else {
            smsClosed = chamberMapper.selectCloseSmsByShId(recordDto.getShId());
        }
        if (type.equals(SmsTemplateEnum.CHAMBER_JOIN_ACCEPT.getType()) && chamber != null && chamber.getChamberType() == 3) {
            return 0;
        }
        if (StringUtils.isNotBlank(smsClosed)) {
            String[] arrays = smsClosed.split(",");
            if (ArrayUtils.contains(arrays, type.toString())) {
                return 0;
            }
        }
        recordDto.setResult(0);
        recordDto.setId(SequenceUtils.getLongSequence());
        TkSmsRecord smsRecord = new TkSmsRecord();
        BeanUtils.copyProperties(recordDto, smsRecord);
        smsRecordMapper.insertSelective(smsRecord);
        SmsTemplateEnum smsTemplateEnum = SmsTemplateEnum.getEnumByType(type);
        if (chamber != null && chamber.getSmsNumber() < recordDto.getCostCount()) {
            log.info("{}短信余额不足，发送{}失败", chamber.getName(), smsTemplateEnum.getTypeName());
            if (!smsTemplateEnum.getUnnecessarySend()) {
                String tipMsg = smsTemplateEnum.equals(SmsTemplateEnum.VERIFY_CODE) ? "联系秘书处" : "前往";
                throw new BizException("短信余额不足，无法发送{}(短信通知)，请{}充值以免影响正常使用", smsTemplateEnum.getTypeName(), tipMsg);
            } else {
                return 0;
            }
        }
        SMSResponse response = SendSms.sendSms(phoneNumber, smsTemplateEnum, recordDto);
        smsRecord = assembleSmsRecord(recordDto, response);
        smsRecordMapper.updateByPrimaryKeySelective(smsRecord);
        if (smsRecord.getResult() == -1) {
            chamberMapper.reduceChamberSmsNumber(recordDto.getShId(), recordDto.getCostCount());
        }
        return smsRecord.getResult() == -1 ? 1 : 0;
    }

    @Override
    public void sendMessageForeach(List<ZpSmsRecordForSend> recordList) {
        sendMessageForeach(recordList, SmsSendSourceEnum.AUTO);
    }

    @Override
    public void sendMessageForeach(List<ZpSmsRecordForSend> recordList, SmsSendSourceEnum source) {
        // 自动下发/回执类调用不落批次
        sendMessageForeach(recordList, source, null);
    }

    /**
     * 批量发送短信。编排方法，本体不再挂 @Transactional：挂了事务，TransactionTemplate 会加入外层事务，等于白拆。
     * 短信网关调用（外部 HTTP，慢起来数秒）全程在事务外；只有「落批次行 + 落短信记录 + 扣减短信余额」这一组原子写由 TransactionTemplate 开短事务。
     *
     * @param batch 手动群发批次（非空时本批短信落批次台账）；自动下发/秘信/单人发送传 null
     */
    @Override
    public void sendMessageForeach(List<ZpSmsRecordForSend> recordList, SmsSendSourceEnum source, TkSmsBatch batch) {
        if (recordList == null || recordList.isEmpty()) {
            return;
        }
        ZpSmsRecordForSend oneRecord = recordList.get(0);
        Integer shId = oneRecord.getShId();
        if (isAutoSmsBlocked(shId, source)) {
            return;
        }
        Integer type = oneRecord.getType();
        SmsTemplateEnum templateEnum = SmsTemplateEnum.getEnumByType(type);
        String content = oneRecord.getContent();
        if (StringUtils.isBlank(content)) {
            throw new ValidateException("短信内容不能为空！");
        }
        TkChamber chamber = chamberSmsValid(shId, type);
        replaceExcelImportedPlaceholders(recordList);
        replaceMsgVar(chamber, recordList, shId, content);
        // buildSmsRecords 里 BeanUtils.copyProperties 会把 recordList 上的 batchId 带到记录上
        List<TkSmsRecord> smsRecords = buildSmsRecords(recordList, type, shId);
        // 首发链路网关无返回时保持原有「静默不发」语义，故这里不校验返回值
        sendRecordsByGateway(chamber, templateEnum, shId, smsRecords, batch, null);
    }

    /**
     * 余额校验 → 按 1000 条分批调短信网关 → 回填发送结果 → 短事务落库并扣减余量。
     * <p>手动群发首发与失败重发共用；重发在调用前已跳过变量替换，记录里就是成品内容。</p>
     *
     * @param newBatch          本次要落库的新批次（首发批次 / 重发产生的新批次）；null 表示不落批次
     * @param resendSourceBatch 被重发的来源批次：非空时在同一短事务里回写它的 resend_batch_id，
     *                          避免「记录已落库但没标记已重发」导致原批次被再次重发（重复发送 + 重复扣费）
     * @return true=已按网关返回落库；false=什么都没落（余额不足且该类型允许静默跳过，或网关无响应）
     */
    private boolean sendRecordsByGateway(TkChamber chamber, SmsTemplateEnum templateEnum, Integer shId, List<TkSmsRecord> smsRecords, TkSmsBatch newBatch, TkSmsBatch resendSourceBatch) {
        int smsCostCount = smsRecords.stream().mapToInt(TkSmsRecord::getCostCount).sum();
        if (chamber.getSmsNumber() < smsCostCount) {
            log.error("{}短信余额不足，发送{}失败", chamber.getName(), templateEnum.getTypeName());
            if (!templateEnum.getUnnecessarySend()) {
                throw new ValidateException("短信余额不足，无法发送{}(短信通知)，请前往充值以免影响正常使用", templateEnum.getTypeName());
            } else {
                return false;
            }
        }
        int batchTimes = smsRecords.size() / 1000 + (smsRecords.size() % 1000 > 0 ? 1 : 0);
        // 网关调用必须放在事务外：短信网关是外部 HTTP，慢起来常要数秒，放在事务里会让事务一直开着、占着数据库连接还可能持有行锁（线上 DAS「事务未提交」告警的一类来源）
        for (int i = 0; i < batchTimes; i++) {
            int from = i * 1000;
            int to = Math.min((i + 1) * 1000, smsRecords.size());
            List<TkSmsRecord> subList = smsRecords.subList(from, to);
            String msgId = UUIDGen.getUUID();
            List<SmsSendData> smsSendDataList = subList.stream().map(e -> {
                SmsSendData smsSendData = new SmsSendData();
                smsSendData.setContent(e.getContent());
                smsSendData.setPhones(e.getMobile());
                smsSendData.setMsgid(msgId);
                e.setMsgId(msgId);
                return smsSendData;
            }).collect(Collectors.toList());
            SMSResponse response = SMSUtil.batchSendSms(smsSendDataList, chamber.getSmsSign());
            if (response == null) {
                // 保持原语义：网关无返回就直接结束（不落库、不扣余额）；此处仍在事务外，不会留下未提交的事务
                return false;
            }
            Map<String, SmsResponseData> failData = response.getData().stream().collect(Collectors.toMap(SmsResponseData::getFailPhones, e -> e));
            for (TkSmsRecord smsRecord : subList) {
                SmsResponseData responseData = failData.get(smsRecord.getMobile());
                if (responseData == null) {
                    smsRecord.setResult(response.getResult().equals("0") ? -1 : 0);
                    smsRecord.setDescription(response.getDesc());
                } else {
                    smsRecord.setResult(0);
                    smsRecord.setDescription(responseData.getDesc());
                    smsCostCount -= smsRecord.getCostCount();
                }
            }
        }
        // 短信已经发出去（外部副作用无法回滚），本地这几件写必须原子：批次行、记录与余额扣减要么一起成功、要么一起回滚，所以留同一个短事务
        // smsCostCount 在循环里被失败条数扣减过，lambda 只能捕获 final 局部变量，这里落地一份
        int finalSmsCostCount = smsCostCount;
        transactionTemplate.executeWithoutResult(status -> {
            if (newBatch != null) {
                // 条数在落库前回填，与本次实际插入的记录数一致，避免批次数与记录数不符
                newBatch.setTotalCount(smsRecords.size());
                smsBatchMapper.insertSelective(newBatch);
            }
            smsRecordMapper.batchInsertSelectiveWithoutGeneratedKeys(smsRecords);
            if (finalSmsCostCount > 0) {
                chamberMapper.reduceChamberSmsNumber(shId, finalSmsCostCount);
            }
            if (resendSourceBatch != null) {
                // 与记录落库同事务：标记「已重发」，防同一批失败号码被重复重发
                smsBatchMapper.updateByPrimaryKeySelective(resendSourceBatch);
            }
        });
        return true;
    }

    @Override
    public void prepareAndSendSms(List<ZpSmsRecordForSend> recordList, boolean needPassword, TkSmsBatch batch) {
        // 本方法刻意不挂事务：挂了会把下面 sendMessageForeach 里的网关调用又包回事务（自调用不走代理，改动前后都如此）。
        // 补全信息（含按手机号补建用户等本地写）用短事务包住，提交后再进入"事务外发短信"的 sendMessageForeach。
        transactionTemplate.executeWithoutResult(status -> fillSmsRecordNecessaryInfo(recordList, needPassword));
        sendMessageForeach(recordList, SmsSendSourceEnum.MANUAL, batch);
    }

    @Override
    public void sendMessageByParam(SmsRecordForSendDto dto, Long operatorId) {
        assertSendParamValid(dto);
        // 只有消息发送页的群发（groupSend=true）落批次：通讯录单人提醒与它共用本接口，必须靠显式标记区分；
        // 老 console 不传 groupSend → 不建批次，发送行为与改动前完全一致
        TkSmsBatch batch = Boolean.TRUE.equals(dto.getGroupSend()) ? buildManualBatch(dto, operatorId) : null;
        sendByParam(dto, false, batch);
    }

    @Override
    public void sendPasswordByParam(SmsRecordForSendDto dto) {
        assertSendParamValid(dto);
        // 密码短信不落批次；内容里带了 #{password} 才需要去查公司密码，否则白白多一次批量查询
        sendByParam(dto, dto.getContent().contains(Constants.MSG_VAR_PASSWORD), null);
    }

    /**
     * 组装手动群发批次（此刻不落库）：批次 id 预生成、条数由发送链路在落库前回填，随后与短信记录在同一短事务插入。
     * <p>操作人姓名在这里（事务外）解析一次，避免短事务里再查用户表。</p>
     */
    private TkSmsBatch buildManualBatch(SmsRecordForSendDto dto, Long operatorId) {
        TkSmsBatch batch = new TkSmsBatch();
        batch.setId(SequenceUtils.getLongSequence());
        batch.setShId(dto.getShId());
        batch.setType(dto.getType());
        batch.setContent(dto.getContent());
        batch.setTotalCount(0);
        batch.setOperatorId(operatorId);
        batch.setOperatorName(getUserName(operatorId));
        return batch;
    }

    /**
     * 按用户id取姓名（操作人快照）；取不到返回 null，不影响发送
     */
    private String getUserName(Long userId) {
        if (userId == null) {
            return null;
        }
        UserBo user = memberUserSpi.getByIds(Collections.singletonList(userId)).get(userId);
        return user == null ? null : user.getUsername();
    }

    /**
     * 发送入参基础校验（明细不再随请求体上传后，"收件人为空"必须在入口挡住，否则会变成静默空发）
     */
    private void assertSendParamValid(SmsRecordForSendDto dto) {
        if (dto == null || StrUtil.isBlank(dto.getContent())) {
            throw new ValidateException("短信内容不能为空！");
        }
        if (CollUtil.isEmpty(dto.getRecipients())) {
            throw new ValidateException("可发送人员为0人，请核对人员信息后重试！");
        }
        // 导入路径靠 shId + batchId 去 Redis 取暂存名单，缺一不可
        if (StrUtil.isNotBlank(dto.getBatchId()) && dto.getShId() == null) {
            throw new ValidateException("参数有误，请刷新页面后重试！");
        }
    }

    /**
     * 校验通过后的公共链路：还原待发记录 → 补全信息 → 发送（batch 非空时本批短信落批次台账）
     */
    private void sendByParam(SmsRecordForSendDto dto, boolean needPassword, TkSmsBatch batch) {
        List<ZpSmsRecordForSend> recordList = buildSendRecords(dto);
        if (recordList.isEmpty()) {
            throw new ValidateException("可发送人员为0人，请核对人员信息后重试！");
        }
        if (batch != null) {
            // 批次id 必须在发网关之前写进每条记录：批次行与记录行在同一短事务落库，网关无返回时两者都不落
            recordList.forEach(record -> record.setBatchId(batch.getId()));
        }
        // 复用既有补全逻辑：自调用不走代理，但 prepareAndSendSms 本身不挂事务（内部用 TransactionTemplate 显式开短事务），不受影响
        prepareAndSendSms(recordList, needPassword, batch);
    }

    /**
     * 把瘦身入参还原成待发送记录：公共字段来自外层，逐行只取收件人标识。
     * <p>带 batchId（Excel 导入）时再按手机号取回该行的表格列，用于替换 `#{列名}` 占位符。
     */
    private List<ZpSmsRecordForSend> buildSendRecords(SmsRecordForSendDto dto) {
        if (StrUtil.isNotBlank(dto.getBatchId())) {
            return buildRecordsFromImportBatch(dto);
        }
        return buildRecordsFromRecipients(dto);
    }

    /**
     * 选人路径：逐行只有 userId/mobile/memberId/offerId，姓名职务公司由 fillSmsRecordNecessaryInfo 回查
     */
    private List<ZpSmsRecordForSend> buildRecordsFromRecipients(SmsRecordForSendDto dto) {
        if (CollUtil.isEmpty(dto.getRecipients())) {
            return new ArrayList<>();
        }
        List<ZpSmsRecordForSend> records = new ArrayList<>(dto.getRecipients().size());
        for (SmsRecordForSendDto.Recipient recipient : dto.getRecipients()) {
            Long userId = recipient.getUserId();
            boolean noUserId = userId == null || userId <= 0;
            // userId 与明文手机号至少要有其一：都没有就还原不出收件人，跳过（前端也会先拦截）
            if (noUserId && StrUtil.isBlank(recipient.getMobile())) {
                continue;
            }
            records.add(baseRecordBuilder(dto).userId(userId).mobile(recipient.getMobile()).memberId(recipient.getMemberId()).offerId(recipient.getOfferId()).build());
        }
        return records;
    }

    /**
     * 导入路径：前端只回传"实际要发的人"（已按手机号去重、已剔除手机号或内容异常的行），
     * 表格列从服务端暂存的名单里取 —— 否则要把整份 Excel 行数据再塞进 body。
     */
    private List<ZpSmsRecordForSend> buildRecordsFromImportBatch(SmsRecordForSendDto dto) {
        List<String> mobiles = dto.getRecipients() == null ? new ArrayList<>() : dto.getRecipients().stream().map(SmsRecordForSendDto.Recipient::getMobile).filter(StrUtil::isNotBlank).collect(Collectors.toList());
        List<Map<String, Object>> rows = smsImportBatchStore.getUserList(dto.getShId(), dto.getBatchId());
        if (mobiles.isEmpty()) {
            throw new ValidateException("可发送人员为0人，请核对人员信息后重试！");
        }
        // 批次取不到（不存在/已过期/Redis 数据异常）：不能静默空发，提示重新导入
        if (CollUtil.isEmpty(rows)) {
            throw new ValidateException(SmsImportBatchStore.MISSING_HINT);
        }
        // 手机号 → 名单行：与前端按「手机号码」去重保持一致，重复手机号取首次出现的那行
        Map<String, Map<String, Object>> rowMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Object mobile = ImportBatchRowSupport.excelRow(row).get(MOBILE_COLUMN);
            if (mobile == null || StrUtil.isBlank(mobile.toString())) {
                continue;
            }
            rowMap.putIfAbsent(mobile.toString(), row);
        }
        List<ZpSmsRecordForSend> records = new ArrayList<>(mobiles.size());
        List<String> missing = new ArrayList<>();
        // 按前端传来的顺序还原：批次里查不到说明前端展示的名单与暂存名单不是同一批（过期后重新导入过），
        // 这种情况直接报"重新导入"，好过用错行的表格列发出内容不对的短信
        for (String mobile : mobiles) {
            Map<String, Object> row = rowMap.get(mobile);
            if (row == null) {
                missing.add(mobile);
                continue;
            }
            records.add(baseRecordBuilder(dto).mobile(mobile).excelFieldMap(toExcelFieldMap(row, ImportBatchRowSupport.excelRow(row))).build());
        }
        if (!missing.isEmpty()) {
            log.warn("导入名单中未找到手机号，按批次失效处理：shId={}, batchId={}, missing={}", dto.getShId(), dto.getBatchId(), missing);
            throw new ValidateException(SmsImportBatchStore.MISSING_HINT);
        }
        return records;
    }

    /**
     * 组装全批一致的公共字段（协会/类型/内容/发送方式）；资源维度只在按活动、活动资源发通知时传
     */
    private ZpSmsRecordForSend.ZpSmsRecordForSendBuilder baseRecordBuilder(SmsRecordForSendDto dto) {
        return ZpSmsRecordForSend.builder().shId(dto.getShId()).type(dto.getType()).content(dto.getContent()).sendType(dto.getSendType()).activityId(dto.getActivityId()).resourceId(dto.getResourceId());
    }

    /**
     * 名单行 → `#{列名}` 占位符映射。
     * <p>除表格列外还要还原「用户上下文」三个人造键：导入接口（isMsgNotify=true）会把匹配到的用户一起返回，
     * 改动前由前端把它们并进 excelFieldMap；其中 jobName/companyName 与系统占位符同名，而表格内容**先于**
     * 系统占位符替换，所以不还原就会把 `#{jobName}`/`#{companyName}` 换成空串（导入的人多数不在系统内时，
     * 老行为是兜底成「用户」/空串）。
     */
    private Map<String, String> toExcelFieldMap(Map<String, Object> row, Map<String, Object> excelRow) {
        Map<String, String> fieldMap = ImportBatchRowSupport.toStringMap(excelRow);
        Map<String, Object> userInfo = ImportBatchRowSupport.userInfo(row);
        fieldMap.put("jobName", userInfo == null ? IMPORT_DEFAULT_JOB_NAME : ImportBatchRowSupport.textOr(userInfo.get("jobName"), IMPORT_DEFAULT_JOB_NAME));
        fieldMap.put("companyName", userInfo == null ? "" : ImportBatchRowSupport.textOr(userInfo.get("companyName"), ""));
        fieldMap.put("memberId", userInfo == null ? "0" : ImportBatchRowSupport.textOr(userInfo.get("memberId"), "0"));
        return fieldMap;
    }

    private void fillSmsRecordNecessaryInfo(List<ZpSmsRecordForSend> recordList, boolean needPassword) {
        List<ZpSmsRecordForSend> noUserRecords = recordList.stream().filter(e -> (e.getUserId() == null || e.getUserId() == 0) && StrUtil.isNotBlank(e.getMobile()) && PhoneUtil.isMobile(e.getMobile())).collect(Collectors.toList());
        if (!noUserRecords.isEmpty()) {
            Integer shId = noUserRecords.get(0).getShId();
            List<String> mobiles = noUserRecords.stream().map(ZpSmsRecordForSend::getMobile).distinct().collect(Collectors.toList());
            Map<String, UserBo> allMap = userService.getOrCreateByMobiles(shId, mobiles).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a));
            for (ZpSmsRecordForSend record : noUserRecords) {
                UserBo user = allMap.get(record.getMobile());
                if (user != null) {
                    record.setUserId(user.getId());
                }
            }
        }
        List<Long> userIds = recordList.stream().map(ZpSmsRecordForSend::getUserId).collect(Collectors.toList());
        Integer shIdFirst = recordList.stream().map(ZpSmsRecordForSend::getShId).filter(Objects::nonNull).findFirst().orElse(null);
        List<Long> memberIds = new ArrayList<>(recordList.stream().map(ZpSmsRecordForSend::getMemberId).filter(e -> e != null && e > 0).collect(Collectors.toList()));
        List<Long> offerIds = recordList.stream().map(ZpSmsRecordForSend::getOfferId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, MemberOfferBo> offerMap;
        if (shIdFirst != null && CollUtil.isNotEmpty(offerIds)) {
            List<MemberOfferBo> offers = memberOfferReadSpi.getByIds(shIdFirst, offerIds);
            offerMap = offers.stream().collect(Collectors.toMap(MemberOfferBo::getId, o -> o, (a, b) -> a));
        } else {
            offerMap = Collections.emptyMap();
        }
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        List<MemberBo> memberList = memberReadSpi.getByIds(memberIds);
        List<Long> companyIds = memberList.stream().map(MemberBo::getCompanyId).filter(e -> e > 0).distinct().collect(Collectors.toList());
        Map<Long, MemberBo> memberMap = memberList.stream().collect(Collectors.toMap(MemberBo::getId, e -> e));
        Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
        if (needPassword) {
            genPassword(companyMap.values());
        }
        recordList.forEach(e -> {
            UserBo user = userMap.getOrDefault(e.getUserId(), new UserBo());
            MemberBo member = memberMap.getOrDefault(e.getMemberId(), new MemberBo());
            MemberOfferBo offer = offerMap.getOrDefault(e.getOfferId(), new MemberOfferBo());
            XhyCompany company = companyMap.getOrDefault(member.getCompanyId(), new XhyCompany());
            if (StrUtil.isBlank(e.getMobile()) || !PhoneUtil.isMobile(e.getMobile())) {
                e.setMobile(user.getMobile());
            }
            e.setJobName(member.getJobName() != null ? member.getJobName() : offer.getJobName());
            e.setUserName(user.getUsername());
            e.setCompanyName(CommonUtil.isBlank(company.getCompanyName()) ? user.getCompanyName() : company.getCompanyName());
            e.setPassword(CommonUtil.isBlank(company.getPassword()) ? null : company.getPassword());
        });
    }

    private TkSmsRecord assembleSmsRecord(ZpSmsRecordForSend recordForSend, SMSResponse response) {
        TkSmsRecord record = new TkSmsRecord();
        record.setId(recordForSend.getId());
        record.setContent(recordForSend.getContent());
        record.setResult(response == null || !response.getResult().equals("0") ? 0 : -1);
        record.setMsgId(response == null ? null : response.getMsgid());
        record.setDescription(response == null ? "" : response.getDesc());
        return record;
    }

    /**
     * 按导入表格行数据替换短信模板中的 #{列名}（列名为 Excel 表头原文）。
     * 先于 {@link #replaceMsgVar} 中系统固定占位符（如 #{username}）处理，便于表头列与系统字段同名时以文件内容为准。
     */
    private void replaceExcelImportedPlaceholders(List<ZpSmsRecordForSend> recordList) {
        if (recordList == null) {
            return;
        }
        for (ZpSmsRecordForSend e : recordList) {
            Map<String, String> map = e.getExcelFieldMap();
            if (map == null || map.isEmpty()) {
                continue;
            }
            String text = e.getContent();
            if (StrUtil.isBlank(text)) {
                continue;
            }
            for (Map.Entry<String, String> entry : map.entrySet()) {
                String k = entry.getKey();
                if (StrUtil.isBlank(k)) {
                    continue;
                }
                String placeholder = "#{" + k + "}";
                if (!text.contains(placeholder)) {
                    continue;
                }
                text = text.replace(placeholder, entry.getValue() != null ? entry.getValue() : "");
            }
            e.setContent(text);
        }
    }

    private void replaceMsgVar(TkChamber chamber, List<ZpSmsRecordForSend> recordList, Integer shId, String content) {
        ZpSmsRecordForSend record = recordList.get(0);
        Map<Long, ActivityResourceMsgBo> activityResourceMsgVoMap;
        // 按记录的资源维度选择 paramCode，经注册分发解析变量（贡献者为空时返回空集合）
        List<ActivityResourceMsgBo> varBos = Collections.emptyList();
        if (record != null && record.getResourceId() != null) {
            varBos = receiptResourceVarResolver.resolveVarList(record.getShId(), ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE, record.getResourceId());
        } else if (record != null && record.getActivityId() != null) {
            varBos = receiptResourceVarResolver.resolveVarList(record.getShId(), ReceiptResourceVarSpi.CODE_MEETING_SEAT, record.getActivityId());
        }
        activityResourceMsgVoMap = varBos.stream().collect(Collectors.toMap(ActivityResourceMsgBo::getUserId, e -> e, (a, b) -> a));
        Map<Long, ActivityResourceMsgBo> finalActivityResourceMsgVoMap = activityResourceMsgVoMap;
        if (content.contains(Constants.MSG_VAR_RESOURCE_TABLE_NAME)) {
            recordList.forEach(e -> e.setContent(e.getContent().replace(Constants.MSG_VAR_RESOURCE_TABLE_NAME, ifNull(finalActivityResourceMsgVoMap.getOrDefault(e.getUserId(), new ActivityResourceMsgBo()).getTableName()))));
        }
        if (content.contains(Constants.MSG_VAR_RESOURCE_GROUP_NO)) {
            recordList.forEach(e -> e.setContent(e.getContent().replace(Constants.MSG_VAR_RESOURCE_GROUP_NO, ifNull(finalActivityResourceMsgVoMap.getOrDefault(e.getUserId(), new ActivityResourceMsgBo()).getGroupNo()))));
        }
        if (content.contains(Constants.MSG_VAR_USERNAME)) {
            recordList.forEach(e -> e.setContent(e.getContent().replace(Constants.MSG_VAR_USERNAME, ifNull(e.getUserName()))));
        }
        if (content.contains(Constants.MSG_VAR_PASSWORD)) {
            recordList.forEach(e -> e.setContent(e.getContent().replace(Constants.MSG_VAR_PASSWORD, ifNull(e.getPassword()))));
        }
        if (content.contains(Constants.MSG_VAR_JOB_NAME)) {
            recordList.forEach(e -> e.setContent(e.getContent().replace(Constants.MSG_VAR_JOB_NAME, MsgVarFormatUtil.firstJobName(e.getJobName()))));
        }
        if (content.contains(Constants.MSG_VAR_OFFER_JOB_NAME)) {
            List<Long> userIds = recordList.stream().map(ZpSmsRecordForSend::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, String> offerJobNameMap = memberOfferReadSpi.getHighestOfferJobNameByUserIds(shId, userIds);
            recordList.forEach(e -> e.setContent(e.getContent().replace(Constants.MSG_VAR_OFFER_JOB_NAME, ifNull(offerJobNameMap.get(e.getUserId())))));
        }
        if (content.contains(Constants.MSG_VAR_COMPANY)) {
            recordList.forEach(e -> e.setContent(e.getContent().replace(Constants.MSG_VAR_COMPANY, e.getCompanyName() == null ? "" : e.getCompanyName())));
        }
        if (content.contains(Constants.MSG_VAR_SKIP_LINK)) {
            // 短信带 URL 会被运营商拦截，#{link} 置空；需带链接时由编辑页主动插入短链
            recordList.forEach(e -> e.setContent(e.getContent().replace(Constants.MSG_VAR_SKIP_LINK, "")));
        }
        recordList.forEach(e -> e.setContent(Constants.SMS_SIGN.equals(chamber.getSmsSign()) ? e.getContent() + " <" + chamber.getName() + ">" : e.getContent()));
    }

    private TkChamber chamberSmsValid(Integer shId, Integer type) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (null == chamber) {
            throw new ValidateException("协会不存在！");
        }
        String smsClosed = chamber.getCloseSms();
        if (StringUtils.isNotBlank(smsClosed)) {
            String[] arrays = smsClosed.split(",");
            if (ArrayUtils.contains(arrays, type.toString())) {
                throw new ValidateException("此类短信服务已关闭！");
            }
        }
        return chamber;
    }

    @Override
    public String sendVerifyCode(String mobile, Integer shId, Long userId) {
        String verifyCode = RandomUtil.randomNumbers(4);
        ZpSmsRecordForSend record = ZpSmsRecordForSend.builder().shId(shId).type(SmsTemplateEnum.VERIFY_CODE.getType()).mobile(mobile).verifyCode(verifyCode).build();
        record.setUserId(userId);
        TkChamber chamber = null;
        if (shId != null) {
            chamber = chamberMapper.selectByPrimaryKey(shId);
        }
        String content = SmsTemplateEnum.VERIFY_CODE.getTemplateContent().replace(Constants.MSG_VAR_VERIFY_CODE, verifyCode);
        if (chamber != null && Constants.SMS_SIGN.equals(chamber.getSmsSign())) {
            content = content + " <" + chamber.getName() + ">";
        }
        record.setContent(content);
        sendMessageSingle(record, chamber, SmsSendSourceEnum.VERIFY);
        return record.getVerifyCode();
    }

    @Override
    public Boolean verifySmsNum(Integer shId, Integer smsType, Integer smsNum) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        Integer smsNumber = chamber.getSmsNumber();
        SmsTemplateEnum smsTemplate = SmsTemplateEnum.getEnumByType(smsType);
        Integer costCount = smsTemplate.getCostCount();
        if (smsNumber < costCount * smsNum) {
            log.error("{} {}短信发送失败", chamber.getName(), smsTemplate.getTypeName());
            return false;
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSendStatus(String report) {
        log.info("====大汉三通回调参数：{}", report);
        JSONObject jsonObject = JSONObject.parseObject(report);
        String reports = jsonObject.getString("reports");
        List<SMSResponse> responses = JsonUtils.jsonToList(reports, SMSResponse.class);
        if (CollUtil.isEmpty(responses)) {
            return;
        }
        List<String> msgIds = responses.stream().map(SMSResponse::getMsgid).collect(Collectors.toList());
        Map<String, Map<String, SMSResponse>> responseMap = responses.stream().collect(Collectors.groupingBy(SMSResponse::getMsgid, Collectors.toMap(SMSResponse::getPhone, e -> e, (a, b) -> a)));
        ZPExample example = new ZPExample(TkSmsRecord.class);
        example.and().andIn("msgId", msgIds);
        List<TkSmsRecord> smsRecords = smsRecordMapper.selectByExample(example);
        if (CollUtil.isEmpty(smsRecords)) {
            log.info("<短信推送状态回调未找到发送记录-msgIds:{}", String.join(",", msgIds));
            return;
        }
        Date now = new Date();
        smsRecords.forEach(e -> {
            SMSResponse response = responseMap.getOrDefault(e.getMsgId(), new HashMap<>()).get(e.getMobile());
            if (response == null) {
                log.info("<短信推送状态回调未找到发送记录-mobile:>{}<msgId:{}>", e.getMobile(), e.getMsgId());
            }
            if (e.getResult() == -1 && response != null) {
                e.setResult(response.getStatus() == 0 ? 1 : 0);
                e.setDescription(response.getDesc());
                e.setUpdateTime(now);
            }
        });
        smsRecordMapper.batchUpdateSelective(smsRecords);
        Map<Integer, List<TkSmsRecord>> map = smsRecords.stream().filter(e -> e.getShId() != null).collect(Collectors.groupingBy(TkSmsRecord::getShId));
        map.forEach((key, value) -> {
            Integer failCount = value.stream().filter(r -> r.getResult() == 0 && r.getUpdateTime().equals(now)).map(TkSmsRecord::getCostCount).reduce(Integer::sum).orElse(0);
            chamberMapper.reduceChamberSmsNumber(key, failCount * -1);
        });
    }

    private String ifNull(String str) {
        return str == null ? "" : str;
    }

    private boolean isAutoSmsBlocked(Integer shId, SmsSendSourceEnum source) {
        if (source != SmsSendSourceEnum.AUTO || shId == null) {
            return false;
        }
        GlobalConfigBo globalConfig = chamberConfigReadSpi.getGlobalConfig(shId);
        if (globalConfig == null) {
            return false;
        }
        boolean blocked = Boolean.FALSE.equals(globalConfig.getAutoSmsEnabled());
        if (blocked) {
            log.info("协会{}已关闭自动触发短信，跳过发送", shId);
        }
        return blocked;
    }

    private void genPassword(Collection<XhyCompany> companies) {
        if (companies == null || companies.isEmpty()) {
            return;
        }
        List<String> errCompany = new ArrayList<>();
        for (XhyCompany company : companies) {
            if (company == null) {
                continue;
            }
            try {
                company.setPassword(AESUtil.aesDecrypt(company.getPassword()));
            } catch (Exception e) {
                log.error("公司密码解密失败 companyId:{}", company.getId(), e);
                company.setPassword(null);
            }
            if (StrUtil.isBlank(company.getPassword())) {
                errCompany.add(company.getCompanyName());
            }
        }
        //若存在无密码的单位 报错提示先初始化密码
        if (CollUtil.isNotEmpty(errCompany)) {
            String companyNames = errCompany.stream().distinct().collect(Collectors.joining(","));
            throw new ValidateException("发送失败，单位【{}】密码为空，请先前往初始化密码", companyNames);
        }
    }

    private List<TkSmsRecord> buildSmsRecords(List<ZpSmsRecordForSend> list, int type, Integer shId) {
        List<TkSmsRecord> listForInsert = new ArrayList<>();
        // 在变量替换后按手机号和实际内容去重，保留同号码的不同内容通知。
        Set<List<String>> mobileContentKeys = new HashSet<>();
        TkSmsRecord record;
        for (ZpSmsRecordForSend item : list) {
            if (null == item) {
                continue;
            }
            if (StringUtils.isBlank(item.getMobile())) {
                continue;
            }
            if (!mobileContentKeys.add(Arrays.asList(item.getMobile(), item.getContent()))) {
                continue;
            }
            Long id = SequenceUtils.getLongSequence();
            item.setId(id);
            item.setShId(shId);
            item.setResult(0);
            item.setType(type);
            record = new TkSmsRecord();
            BeanUtils.copyProperties(item, record);
            record.setCostCount(item.getCostCount());
            listForInsert.add(record);
        }
        if (listForInsert.isEmpty()) {
            return listForInsert;
        }
        return listForInsert;
    }

    @Override
    public Map<String, Object> getSmsRecordCountByType(Integer shId) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (chamber == null) {
            return null;
        }
        List<SmsTemplateEnum> templateEnums = SmsTemplateEnum.getAll();
        Integer smsNumber = chamber.getSmsNumber();
        for (SmsTemplateEnum templateEnum : templateEnums) {
            templateEnum.setSendStatus(smsNumber < 1 && 0 == templateEnum.getOverdraft() ? 0 : 1);
        }
        int costCountTotal = 0;
        Integer recordTotal = smsRecordMapper.selectRecordTotalByShId(shId);
        String smsClosed = chamber.getCloseSms() == null ? "" : chamber.getCloseSms();
        List<Integer> closed = Arrays.stream(smsClosed.split(",")).filter(StringUtils::isNotBlank).map(Integer::parseInt).collect(Collectors.toList());
        List<ZpSmsRecordCountByType> typeRecordCountList = smsRecordMapper.getSmsRecordCountByType(shId);
        Map<Integer, ZpSmsRecordCountByType> countMap = typeRecordCountList.stream().collect(Collectors.toMap(ZpSmsRecordCountByType::getId, e -> e));
        List<TkSmsTemplateForStatistics> resultList = new ArrayList<>();
        for (SmsTemplateEnum item : templateEnums) {
            TkSmsTemplateForStatistics statistic = new TkSmsTemplateForStatistics();
            statistic.setId(item.getType());
            statistic.setType(item.getTypeName());
            statistic.setContent(item.getTemplateContent());
            statistic.setReceiver(item.getReceiver());
            statistic.setOverdraft(item.getOverdraft().toString());
            statistic.setSendStatus(item.getSendStatus());
            statistic.setTotal(0);
            ZpSmsRecordCountByType count = countMap.getOrDefault(item.getType(), new ZpSmsRecordCountByType());
            statistic.setTotal(count.getTotal() == null ? 0 : count.getTotal());
            statistic.setClose(closed.contains(statistic.getId()) ? 1 : 0);
            costCountTotal += statistic.getTotal();
            if (1 == statistic.getSendStatus() && 1 == statistic.getClose()) {
                statistic.setSendStatus(2);
            }
            resultList.add(statistic);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("smsNumber", smsNumber);
        map.put("costCountTotal", costCountTotal);
        map.put("recordTotal", recordTotal);
        map.put("resultList", resultList);
        return map;
    }
}
