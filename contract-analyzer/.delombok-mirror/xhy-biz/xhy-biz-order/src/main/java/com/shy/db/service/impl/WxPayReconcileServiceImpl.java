package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.db.bo.WxPayBillRow;
import com.shy.db.dao.XhyPayLogMapper;
import com.shy.db.dao.XhyWxPayReconcileDetailMapper;
import com.shy.db.dao.XhyWxPayReconcileMapper;
import com.shy.db.entity.XhyWxPayReconcile;
import com.shy.db.entity.XhyWxPayReconcileDetail;
import com.shy.db.service.WxPayReconcileService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.WxPlatformPayFlowVo;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WxPayReconcileServiceImpl implements WxPayReconcileService {

    private static final int STATUS_MATCHED = 1;
    private static final int STATUS_DIFF = 2;
    private static final int SOURCE_WX = 1;
    private static final int SOURCE_PLATFORM = 2;

    private static final String MATCHED = "matched";
    private static final String ABNORMAL = "abnormal";
    private static final String WX_ONLY = "wx_only";
    private static final String PLATFORM_ONLY = "platform_only";

    private static final String FLOW_INCOME = WxPayBillRow.FLOW_INCOME;
    private static final String FLOW_REFUND = WxPayBillRow.FLOW_REFUND;

    @Resource
    private XhyWxPayReconcileMapper reconcileMapper;
    @Resource
    private XhyWxPayReconcileDetailMapper detailMapper;
    @Resource
    private XhyPayLogMapper payLogMapper;

    @Override
    public Map<String, Object> list(Integer shId, Date startTime, Date endTime, Integer status, Integer page, Integer limit) {
        ZPExample diffExample = buildListExample(shId, startTime, endTime, STATUS_DIFF);
        diffExample.setOrderByClause(null);
        int diffCount = reconcileMapper.selectCountByExample(diffExample);

        PageHelper.startPage(page == null ? 1 : page, limit == null ? 10 : limit);
        List<XhyWxPayReconcile> list = reconcileMapper.selectByExample(buildListExample(shId, startTime, endTime, status));
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        map.put("diffCount", diffCount);
        return map;
    }

    @Override
    public Map<String, Object> detail(Integer shId, Long reconcileId) {
        XhyWxPayReconcile reconcile = getReconcile(shId, reconcileId);
        AssertUtils.error(reconcile == null, "对账记录不存在或已清空");

        ZPExample detailExample = new ZPExample(XhyWxPayReconcileDetail.class);
        detailExample.or().andEqualTo("shId", shId).andEqualTo("reconcileId", reconcileId).andEqualTo("deleted", false);
        detailExample.orderBy("wxTradeTime").asc().orderBy("platformTradeTime").asc().orderBy("id").asc();

        Map<String, Object> map = new HashMap<>();
        map.put("summary", reconcile);
        map.put("items", detailMapper.selectByExample(detailExample));
        return map;
    }

    @Override
    public Map<String, Object> checkDate(Integer shId, String billDate) {
        Date billDay = parseBillDate(billDate);
        XhyWxPayReconcile reconcile = getByBillDate(shId, billDay);
        Map<String, Object> map = new HashMap<>();
        map.put("exists", reconcile != null);
        if (reconcile != null) {
            map.put("reconcileId", reconcile.getId());
            map.put("billDate", DateUtil.formatDate(reconcile.getBillDate()));
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importBill(Integer shId, String billDate, MultipartFile file) {
        AssertUtils.error(file == null || file.isEmpty(), "请上传账单文件");
        Date billDay = parseBillDate(billDate);
        AssertUtils.error(DateUtil.beginOfDay(billDay).after(DateUtil.beginOfDay(new Date())), "账单日期不能选择未来日期");

        List<WxPayBillRow> billRows = parseBillRows(file, billDay);
        AssertUtils.error(billRows.isEmpty(), "未解析到可导入的微信支付流水");

        Date now = new Date();
        XhyWxPayReconcile reconcile = getByBillDate(shId, billDay);
        boolean reimport = reconcile != null;
        if (reconcile == null) {
            reconcile = new XhyWxPayReconcile();
            reconcile.setShId(shId);
            reconcile.setBillDate(billDay);
            reconcile.setCreateTime(now);
            reconcile.setDeleted(false);
            reconcile.setImportCount(0);
            setDefaultSummary(reconcile);
            reconcileMapper.insertSelective(reconcile);
        }

        reconcile.setImportTime(now);
        reconcile.setUpdateTime(now);
        reconcile.setImportCount((reconcile.getImportCount() == null ? 0 : reconcile.getImportCount()) + 1);
        reconcileMapper.updateByPrimaryKeySelective(reconcile);

        Set<String> existSourceKeys = getActiveWxDetails(shId, reconcile.getId()).stream()
                .map(XhyWxPayReconcileDetail::getSourceKey)
                .collect(Collectors.toSet());
        Set<String> fileSourceKeys = new HashSet<>();
        List<XhyWxPayReconcileDetail> addDetails = new ArrayList<>();
        for (WxPayBillRow row : billRows) {
            if (!fileSourceKeys.add(row.getSourceKey()) || existSourceKeys.contains(row.getSourceKey())) {
                continue;
            }
            addDetails.add(toWxDetail(shId, reconcile.getId(), billDay, row, now));
        }
        if (!addDetails.isEmpty()) {
            detailMapper.batchInsertSelective(addDetails);
        }

        reconcile(reconcile);

        Map<String, Object> map = new HashMap<>();
        map.put("reconcileId", reconcile.getId());
        map.put("id", reconcile.getId());
        map.put("billDate", DateUtil.formatDate(billDay));
        map.put("reimport", reimport);
        map.put("importedCount", addDetails.size());
        map.put("skipCount", billRows.size() - addDetails.size());
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clear(Integer shId, Long reconcileId, String billDate) {
        XhyWxPayReconcile reconcile = reconcileId != null ? getReconcile(shId, reconcileId) : getByBillDate(shId, parseBillDate(billDate));
        AssertUtils.error(reconcile == null, "对账记录不存在或已清空");
        Date now = new Date();

        XhyWxPayReconcile update = new XhyWxPayReconcile();
        update.setId(reconcile.getId());
        update.setDeleted(true);
        update.setUpdateTime(now);
        reconcileMapper.updateByPrimaryKeySelective(update);

        for (XhyWxPayReconcileDetail detail : getActiveDetails(shId, reconcile.getId())) {
            XhyWxPayReconcileDetail updateDetail = new XhyWxPayReconcileDetail();
            updateDetail.setId(detail.getId());
            updateDetail.setDeleted(true);
            updateDetail.setUpdateTime(now);
            detailMapper.updateByPrimaryKeySelective(updateDetail);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rerun(Integer shId, Long reconcileId) {
        XhyWxPayReconcile reconcile = getReconcile(shId, reconcileId);
        AssertUtils.error(reconcile == null, "对账记录不存在或已清空");
        reconcile(reconcile);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDetail(Integer shId, Long detailId, String matchResult, String remark) {
        AssertUtils.error(detailId == null, "明细id不能为空");
        XhyWxPayReconcileDetail detail = detailMapper.selectByPrimaryKey(detailId);
        AssertUtils.error(detail == null || Boolean.TRUE.equals(detail.getDeleted()) || !Objects.equals(detail.getShId(), shId), "对账明细不存在");
        AssertUtils.error(StringUtils.isNotBlank(matchResult) && !isValidMatchResult(matchResult), "对账结果不合法");

        XhyWxPayReconcileDetail update = new XhyWxPayReconcileDetail();
        update.setId(detailId);
        if (StringUtils.isNotBlank(matchResult)) {
            update.setMatchResult(matchResult);
        }
        if (remark != null) {
            update.setRemark(remark);
        }
        update.setUpdateTime(new Date());
        detailMapper.updateByPrimaryKeySelective(update);

        XhyWxPayReconcile reconcile = getReconcile(shId, detail.getReconcileId());
        if (reconcile != null) {
            refreshSummary(reconcile);
        }
    }

    private ZPExample buildListExample(Integer shId, Date startTime, Date endTime, Integer status) {
        ZPExample example = new ZPExample(XhyWxPayReconcile.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (startTime != null) {
            criteria.andBetween("billDate", DateUtil.beginOfDay(startTime), DateUtil.endOfDay(endTime == null ? startTime : endTime));
        }
        if (status != null) {
            criteria.andEqualTo("status", status);
        }
        example.orderBy("billDate").desc().orderBy("id").desc();
        return example;
    }

    private Date parseBillDate(String billDate) {
        AssertUtils.error(StringUtils.isBlank(billDate), "请选择账单日期");
        try {
            return DateUtil.beginOfDay(DateUtil.parseDate(billDate));
        } catch (Exception e) {
            throw new BizException("账单日期格式不正确");
        }
    }

    private XhyWxPayReconcile getReconcile(Integer shId, Long reconcileId) {
        if (reconcileId == null) {
            return null;
        }
        XhyWxPayReconcile record = reconcileMapper.selectByPrimaryKey(reconcileId);
        if (record == null || Boolean.TRUE.equals(record.getDeleted()) || !Objects.equals(record.getShId(), shId)) {
            return null;
        }
        return record;
    }

    private XhyWxPayReconcile getByBillDate(Integer shId, Date billDate) {
        ZPExample example = new ZPExample(XhyWxPayReconcile.class);
        example.or().andEqualTo("shId", shId).andEqualTo("billDate", DateUtil.beginOfDay(billDate)).andEqualTo("deleted", false);
        return reconcileMapper.selectByExampleLimitOne(example);
    }

    private List<XhyWxPayReconcileDetail> getActiveDetails(Integer shId, Long reconcileId) {
        ZPExample example = new ZPExample(XhyWxPayReconcileDetail.class);
        example.or().andEqualTo("shId", shId).andEqualTo("reconcileId", reconcileId).andEqualTo("deleted", false);
        example.orderBy("id").asc();
        return detailMapper.selectByExample(example);
    }

    private List<XhyWxPayReconcileDetail> getActiveWxDetails(Integer shId, Long reconcileId) {
        ZPExample example = new ZPExample(XhyWxPayReconcileDetail.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("reconcileId", reconcileId)
                .andEqualTo("sourceType", SOURCE_WX)
                .andEqualTo("deleted", false);
        example.orderBy("id").asc();
        return detailMapper.selectByExample(example);
    }

    private List<XhyWxPayReconcileDetail> getActiveWxDetailsForMatch(Integer shId, Long reconcileId) {
        ZPExample example = new ZPExample(XhyWxPayReconcileDetail.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("reconcileId", reconcileId)
                .andEqualTo("sourceType", SOURCE_WX)
                .andEqualTo("deleted", false);
        example.setOrderByClause("update_time desc, id desc");
        return detailMapper.selectByExample(example);
    }

    private List<XhyWxPayReconcileDetail> getActivePlatformOnlyDetails(Integer shId, Long reconcileId) {
        ZPExample example = new ZPExample(XhyWxPayReconcileDetail.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("reconcileId", reconcileId)
                .andEqualTo("sourceType", SOURCE_PLATFORM)
                .andEqualTo("deleted", false);
        example.orderBy("id").asc();
        return detailMapper.selectByExample(example);
    }

    private void setDefaultSummary(XhyWxPayReconcile reconcile) {
        reconcile.setWxCount(0);
        reconcile.setWxIncomeAmount(BigDecimal.ZERO);
        reconcile.setWxRefundAmount(BigDecimal.ZERO);
        reconcile.setPlatformCount(0);
        reconcile.setPlatformIncomeAmount(BigDecimal.ZERO);
        reconcile.setPlatformRefundAmount(BigDecimal.ZERO);
        reconcile.setAbnormalCount(0);
        reconcile.setStatus(STATUS_MATCHED);
    }

    private List<WxPayBillRow> parseBillRows(MultipartFile file, Date billDay) {
        String name = file.getOriginalFilename();
        if (name != null && name.toLowerCase().endsWith(".csv")) {
            return parseCsvRows(file, billDay);
        }
        return parseExcelRows(file, billDay);
    }

    private List<WxPayBillRow> parseExcelRows(MultipartFile file, Date billDay) {
        try (InputStream inputStream = file.getInputStream(); Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            int headerRowIndex = findHeaderRowIndex(sheet, formatter);
            Row headerRow = sheet.getRow(headerRowIndex);
            Map<String, Integer> headerMap = buildHeaderMap(headerRow, formatter);
            checkRequiredHeaders(headerMap);

            List<WxPayBillRow> rows = new ArrayList<>();
            for (int i = headerRowIndex + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                String firstCell = getString(row, 0, formatter);
                if ("总交易单数".equals(firstCell)) {
                    break;
                }
                if (isBlankRow(row, formatter)) {
                    continue;
                }
                WxPayBillRow billRow = parseBillRow(row, headerMap, formatter);
                if (billRow == null) {
                    continue;
                }
                if (!DateUtil.formatDate(billRow.getTradeTime()).equals(DateUtil.formatDate(billDay))) {
                    throw new ValidateException("账单文件中存在非所选日期的流水，请确认账单日期是否正确");
                }
                rows.add(billRow);
            }
            return rows;
        } catch (ValidateException e) {
            throw e;
        } catch (Exception e) {
            throw new ValidateException("Excel解析失败：" + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
        }
    }

    private int findHeaderRowIndex(Sheet sheet, DataFormatter formatter) {
        int max = Math.min(sheet.getLastRowNum(), 10);
        for (int i = 0; i <= max; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            Map<String, Integer> headerMap = buildHeaderMap(row, formatter);
            if (headerMap.containsKey("交易时间") && headerMap.containsKey("商户订单号")) {
                return i;
            }
        }
        throw new ValidateException("未找到微信账单表头，请确认文件是否为微信支付账单");
    }

    private Map<String, Integer> buildHeaderMap(Row row, DataFormatter formatter) {
        Map<String, Integer> map = new HashMap<>();
        if (row == null) {
            return map;
        }
        for (int i = 0; i < row.getLastCellNum(); i++) {
            String header = getString(row, i, formatter);
            if (StringUtils.isNotBlank(header)) {
                map.put(header, i);
            }
        }
        return map;
    }

    private void checkRequiredHeaders(Map<String, Integer> headerMap) {
        List<String> required = Arrays.asList("交易时间", "微信订单号", "商户订单号", "交易状态", "退款状态", "订单金额", "退款金额");
        List<String> miss = required.stream().filter(e -> !headerMap.containsKey(e)).collect(Collectors.toList());
        if (!miss.isEmpty()) {
            throw new ValidateException("账单缺少必要表头：" + String.join("、", miss));
        }
    }

    private WxPayBillRow parseBillRow(Row row, Map<String, Integer> headerMap, DataFormatter formatter) {
        String tradeState = getValue(row, headerMap, "交易状态", formatter);
        String refundState = getValue(row, headerMap, "退款状态", formatter);
        String flowType;
        BigDecimal amount;
        if ("SUCCESS".equalsIgnoreCase(tradeState)) {
            flowType = FLOW_INCOME;
            amount = firstPositive(parseAmount(getValue(row, headerMap, "订单金额", formatter)),
                    parseAmount(getValue(row, headerMap, "应结订单金额", formatter)));
        } else if ("REFUND".equalsIgnoreCase(tradeState) && (StringUtils.isBlank(refundState) || "SUCCESS".equalsIgnoreCase(refundState))) {
            flowType = FLOW_REFUND;
            amount = firstPositive(parseAmount(getValue(row, headerMap, "退款金额", formatter)),
                    parseAmount(getValue(row, headerMap, "申请退款金额", formatter)));
        } else {
            return null;
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        Date tradeTime = parseTradeTime(row, headerMap.get("交易时间"), formatter);
        String outTradeNo = getValue(row, headerMap, "商户订单号", formatter);
        String wxTransactionId = getValue(row, headerMap, "微信订单号", formatter);
        String wxRefundNo = getValue(row, headerMap, "微信退款单号", formatter);
        String outRefundNo = getValue(row, headerMap, "商户退款单号", formatter);

        WxPayBillRow billRow = new WxPayBillRow();
        billRow.setTradeTime(tradeTime);
        billRow.setWxTransactionId(wxTransactionId);
        billRow.setOutTradeNo(outTradeNo);
        billRow.setWxRefundNo(wxRefundNo);
        billRow.setOutRefundNo(outRefundNo);
        billRow.setTradeState(tradeState);
        billRow.setRefundState(refundState);
        billRow.setAmount(amount);
        billRow.setFlowType(flowType);
        billRow.setRaw(buildRaw(row, headerMap, formatter));
        billRow.setSourceKey(buildWxSourceKey(billRow));
        return billRow;
    }

    private Date parseTradeTime(Row row, Integer column, DataFormatter formatter) {
        if (column == null) {
            throw new ValidateException("缺少交易时间");
        }
        Cell cell = row.getCell(column);
        if (cell != null && cell.getCellType() == CellType.NUMERIC && org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue();
        }
        String value = clean(formatter.formatCellValue(cell));
        try {
            return DateUtil.parse(value, "yyyy-MM-dd HH:mm:ss");
        } catch (Exception e) {
            throw new ValidateException("交易时间格式不正确：" + value);
        }
    }

    private Map<String, String> buildRaw(Row row, Map<String, Integer> headerMap, DataFormatter formatter) {
        Map<String, String> raw = new LinkedHashMap<>();
        headerMap.entrySet().stream().sorted(Map.Entry.comparingByValue())
                .forEach(e -> raw.put(e.getKey(), getString(row, e.getValue(), formatter)));
        return raw;
    }

    private XhyWxPayReconcileDetail toWxDetail(Integer shId, Long reconcileId, Date billDay, WxPayBillRow row, Date now) {
        XhyWxPayReconcileDetail detail = new XhyWxPayReconcileDetail();
        detail.setReconcileId(reconcileId);
        detail.setShId(shId);
        detail.setBillDate(billDay);
        detail.setSourceType(SOURCE_WX);
        detail.setSourceKey(row.getSourceKey());
        detail.setWxTradeTime(row.getTradeTime());
        detail.setWxTransactionId(row.getWxTransactionId());
        detail.setWxOutTradeNo(row.getOutTradeNo());
        detail.setWxRefundNo(row.getWxRefundNo());
        detail.setWxOutRefundNo(row.getOutRefundNo());
        detail.setWxTradeState(row.getTradeState());
        detail.setWxRefundState(row.getRefundState());
        detail.setWxAmount(row.getAmount());
        detail.setWxFlowType(row.getFlowType());
        detail.setWxRawJson(JSON.toJSONString(row.getRaw()));
        detail.setMatchResult(WX_ONLY);
        detail.setDiffReason("平台缺失");
        detail.setDeleted(false);
        detail.setCreateTime(now);
        detail.setUpdateTime(now);
        return detail;
    }

    // ========== CSV 解析 ==========

    private List<WxPayBillRow> parseCsvRows(MultipartFile file, Date billDay) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            List<String[]> allLines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = splitCsvLine(line);
                allLines.add(fields);
            }
            if (allLines.isEmpty()) {
                throw new ValidateException("CSV文件为空");
            }

            int headerIdx = findCsvHeaderRow(allLines);
            String[] headerLine = allLines.get(headerIdx);
            Map<String, Integer> headerMap = buildCsvHeaderMap(headerLine);
            checkRequiredHeaders(headerMap);

            List<WxPayBillRow> rows = new ArrayList<>();
            for (int i = headerIdx + 1; i < allLines.size(); i++) {
                String[] fields = allLines.get(i);
                if (fields.length == 0) {
                    continue;
                }
                String firstCell = fields.length > 0 ? fields[0] : "";
                if ("总交易单数".equals(firstCell)) {
                    break;
                }
                if (isCsvBlankRow(fields)) {
                    continue;
                }
                WxPayBillRow billRow = parseCsvBillRow(fields, headerMap);
                if (billRow == null) {
                    continue;
                }
                if (!DateUtil.formatDate(billRow.getTradeTime()).equals(DateUtil.formatDate(billDay))) {
                    throw new ValidateException("账单文件中存在非所选日期的流水，请确认账单日期是否正确");
                }
                rows.add(billRow);
            }
            return rows;
        } catch (ValidateException e) {
            throw e;
        } catch (Exception e) {
            throw new ValidateException("CSV解析失败：" + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
        }
    }

    private String[] splitCsvLine(String line) {
        if (line == null) {
            return new String[0];
        }
        List<String> list = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    list.add(csvClean(sb.toString()));
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        list.add(csvClean(sb.toString()));
        return list.toArray(new String[0]);
    }

    private String csvClean(String value) {
        value = value == null ? "" : value.trim();
        if (value.startsWith("\uFEFF")) {
            value = value.substring(1).trim();
        }
        while (value.startsWith("`")) {
            value = value.substring(1).trim();
        }
        return value;
    }

    private int findCsvHeaderRow(List<String[]> allLines) {
        int max = Math.min(allLines.size(), 10);
        for (int i = 0; i < max; i++) {
            String[] fields = allLines.get(i);
            Map<String, Integer> headerMap = buildCsvHeaderMap(fields);
            if (headerMap.containsKey("交易时间") && headerMap.containsKey("商户订单号")) {
                return i;
            }
        }
        throw new ValidateException("未找到微信账单表头，请确认文件是否为微信支付账单");
    }

    private Map<String, Integer> buildCsvHeaderMap(String[] fields) {
        Map<String, Integer> map = new HashMap<>();
        if (fields == null) {
            return map;
        }
        for (int i = 0; i < fields.length; i++) {
            String header = csvClean(fields[i]);
            if (StringUtils.isNotBlank(header)) {
                map.put(header, i);
            }
        }
        return map;
    }

    private WxPayBillRow parseCsvBillRow(String[] fields, Map<String, Integer> headerMap) {
        String tradeState = csvGetValue(fields, headerMap, "交易状态");
        String refundState = csvGetValue(fields, headerMap, "退款状态");
        String flowType;
        BigDecimal amount;
        if ("SUCCESS".equalsIgnoreCase(tradeState)) {
            flowType = FLOW_INCOME;
            amount = firstPositive(parseAmount(csvGetValue(fields, headerMap, "订单金额")),
                    parseAmount(csvGetValue(fields, headerMap, "应结订单金额")));
        } else if ("REFUND".equalsIgnoreCase(tradeState) && (StringUtils.isBlank(refundState) || "SUCCESS".equalsIgnoreCase(refundState))) {
            flowType = FLOW_REFUND;
            amount = firstPositive(parseAmount(csvGetValue(fields, headerMap, "退款金额")),
                    parseAmount(csvGetValue(fields, headerMap, "申请退款金额")));
        } else {
            return null;
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        Date tradeTime = parseCsvTradeTime(fields, headerMap.get("交易时间"));
        String outTradeNo = csvGetValue(fields, headerMap, "商户订单号");
        String wxTransactionId = csvGetValue(fields, headerMap, "微信订单号");
        String wxRefundNo = csvGetValue(fields, headerMap, "微信退款单号");
        String outRefundNo = csvGetValue(fields, headerMap, "商户退款单号");

        WxPayBillRow billRow = new WxPayBillRow();
        billRow.setTradeTime(tradeTime);
        billRow.setWxTransactionId(wxTransactionId);
        billRow.setOutTradeNo(outTradeNo);
        billRow.setWxRefundNo(wxRefundNo);
        billRow.setOutRefundNo(outRefundNo);
        billRow.setTradeState(tradeState);
        billRow.setRefundState(refundState);
        billRow.setAmount(amount);
        billRow.setFlowType(flowType);
        billRow.setRaw(buildCsvRaw(fields, headerMap));
        billRow.setSourceKey(buildWxSourceKey(billRow));
        return billRow;
    }

    private Date parseCsvTradeTime(String[] fields, Integer column) {
        if (column == null || column >= fields.length) {
            throw new ValidateException("缺少交易时间");
        }
        String value = csvClean(fields[column]);
        try {
            return DateUtil.parse(value, "yyyy-MM-dd HH:mm:ss");
        } catch (Exception e) {
            throw new ValidateException("交易时间格式不正确：" + value);
        }
    }

    private Map<String, String> buildCsvRaw(String[] fields, Map<String, Integer> headerMap) {
        Map<String, String> raw = new LinkedHashMap<>();
        headerMap.entrySet().stream().sorted(Map.Entry.comparingByValue())
                .forEach(e -> raw.put(e.getKey(), (e.getValue() < fields.length ? csvClean(fields[e.getValue()]) : "")));
        return raw;
    }

    private String csvGetValue(String[] fields, Map<String, Integer> headerMap, String header) {
        Integer column = headerMap.get(header);
        if (column == null || column >= fields.length) {
            return "";
        }
        return csvClean(fields[column]);
    }

    private boolean isCsvBlankRow(String[] fields) {
        for (String f : fields) {
            if (StringUtils.isNotBlank(csvClean(f))) {
                return false;
            }
        }
        return true;
    }

    // ========== 对账逻辑 ==========

    private void reconcile(XhyWxPayReconcile reconcile) {
        Date startTime = DateUtil.beginOfDay(reconcile.getBillDate());
        Date endTime = DateUtil.endOfDay(reconcile.getBillDate());
        List<WxPlatformPayFlowVo> platformFlows = payLogMapper.selectWxPlatformPayFlows(reconcile.getShId(), startTime, endTime);
        Map<String, List<WxPlatformPayFlowVo>> platformKeyMap = buildPlatformKeyMap(platformFlows);
        Set<Long> usedPayLogIds = new HashSet<>();
        Date now = new Date();

        List<XhyWxPayReconcileDetail> wxDetails = getActiveWxDetailsForMatch(reconcile.getShId(), reconcile.getId());
        for (XhyWxPayReconcileDetail wxDetail : wxDetails) {
            WxPlatformPayFlowVo matched = findMatchedPlatformFlow(wxDetail, platformKeyMap, usedPayLogIds);
            fillMatchResult(wxDetail, matched, now);
            detailMapper.updateByPrimaryKey(wxDetail);
        }

        List<XhyWxPayReconcileDetail> oldPlatformOnly = getActivePlatformOnlyDetails(reconcile.getShId(), reconcile.getId());
        for (XhyWxPayReconcileDetail detail : oldPlatformOnly) {
            detail.setDeleted(true);
            detail.setUpdateTime(now);
            detailMapper.updateByPrimaryKeySelective(detail);
        }

        List<XhyWxPayReconcileDetail> addPlatformOnly = new ArrayList<>();
        for (WxPlatformPayFlowVo flow : platformFlows) {
            if (usedPayLogIds.contains(flow.getPayLogId())) {
                continue;
            }
            String sourceKey = buildPlatformSourceKey(flow);
            addPlatformOnly.add(toPlatformOnlyDetail(reconcile, flow, sourceKey, now));
        }
        if (!addPlatformOnly.isEmpty()) {
            detailMapper.batchInsertSelective(addPlatformOnly);
        }

        refreshSummary(reconcile);
    }

    private Map<String, List<WxPlatformPayFlowVo>> buildPlatformKeyMap(List<WxPlatformPayFlowVo> platformFlows) {
        Map<String, List<WxPlatformPayFlowVo>> map = new HashMap<>();
        for (WxPlatformPayFlowVo flow : platformFlows) {
            addFlowKey(map, buildMatchKey(flow.getOutTradeNo(), toFlowType(flow.getFlowType())), flow);
            addFlowKey(map, buildMatchKey(flow.getTransactionId(), toFlowType(flow.getFlowType())), flow);
        }
        return map;
    }

    private void addFlowKey(Map<String, List<WxPlatformPayFlowVo>> map, String key, WxPlatformPayFlowVo flow) {
        if (StringUtils.isBlank(key)) {
            return;
        }
        map.computeIfAbsent(key, k -> new ArrayList<>()).add(flow);
    }

    private WxPlatformPayFlowVo findMatchedPlatformFlow(XhyWxPayReconcileDetail detail,
                                                       Map<String, List<WxPlatformPayFlowVo>> platformKeyMap,
                                                       Set<Long> usedPayLogIds) {
        List<String> keys = Arrays.asList(
                buildMatchKey(detail.getWxOutTradeNo(), detail.getWxFlowType()),
                buildMatchKey(detail.getWxTransactionId(), detail.getWxFlowType())
        );
        for (String key : keys) {
            if (StringUtils.isBlank(key)) {
                continue;
            }
            WxPlatformPayFlowVo exact = findUnused(platformKeyMap.get(key), usedPayLogIds, detail.getWxAmount(), true);
            if (exact != null) {
                usedPayLogIds.add(exact.getPayLogId());
                return exact;
            }
        }
        for (String key : keys) {
            if (StringUtils.isBlank(key)) {
                continue;
            }
            WxPlatformPayFlowVo any = findUnused(platformKeyMap.get(key), usedPayLogIds, detail.getWxAmount(), false);
            if (any != null) {
                usedPayLogIds.add(any.getPayLogId());
                return any;
            }
        }
        return null;
    }

    private WxPlatformPayFlowVo findUnused(List<WxPlatformPayFlowVo> flows, Set<Long> usedPayLogIds, BigDecimal amount, boolean amountMustEqual) {
        if (flows == null || flows.isEmpty()) {
            return null;
        }
        for (WxPlatformPayFlowVo flow : flows) {
            if (usedPayLogIds.contains(flow.getPayLogId())) {
                continue;
            }
            if (!amountMustEqual || moneyEquals(flow.getAmount(), amount)) {
                return flow;
            }
        }
        return null;
    }

    private void fillMatchResult(XhyWxPayReconcileDetail detail, WxPlatformPayFlowVo matched, Date now) {
        detail.setUpdateTime(now);
        if (matched == null) {
            clearPlatformFields(detail);
            detail.setMatchResult(WX_ONLY);
            detail.setDiffReason("平台缺失");
            return;
        }

        fillPlatformFields(detail, matched);
        if (!moneyEquals(detail.getWxAmount(), matched.getAmount())) {
            detail.setMatchResult(ABNORMAL);
            detail.setDiffReason("金额不一致");
        } else {
            detail.setMatchResult(MATCHED);
            detail.setDiffReason("一致");
        }
    }

    private void clearPlatformFields(XhyWxPayReconcileDetail detail) {
        detail.setPlatformPayLogId(null);
        detail.setNotifyId(null);
        detail.setPlatformOutTradeNo(null);
        detail.setPlatformTransactionId(null);
        detail.setPlatformAmount(null);
        detail.setPlatformFlowType(null);
        detail.setPlatformTradeTime(null);
        detail.setOrderType(null);
    }

    private void fillPlatformFields(XhyWxPayReconcileDetail detail, WxPlatformPayFlowVo flow) {
        detail.setPlatformPayLogId(flow.getPayLogId());
        detail.setNotifyId(flow.getNotifyId());
        detail.setPlatformOutTradeNo(flow.getOutTradeNo());
        detail.setPlatformTransactionId(flow.getTransactionId());
        detail.setPlatformAmount(flow.getAmount());
        detail.setPlatformFlowType(toFlowType(flow.getFlowType()));
        detail.setPlatformTradeTime(flow.getCreateTime());
        detail.setOrderType(flow.getOrderType());
    }

    private XhyWxPayReconcileDetail toPlatformOnlyDetail(XhyWxPayReconcile reconcile,
                                                        WxPlatformPayFlowVo flow,
                                                        String sourceKey,
                                                        Date now) {
        XhyWxPayReconcileDetail detail = new XhyWxPayReconcileDetail();
        detail.setReconcileId(reconcile.getId());
        detail.setShId(reconcile.getShId());
        detail.setBillDate(reconcile.getBillDate());
        detail.setSourceType(SOURCE_PLATFORM);
        detail.setSourceKey(sourceKey);
        fillPlatformFields(detail, flow);
        detail.setMatchResult(PLATFORM_ONLY);
        detail.setDiffReason("微信缺失");
        detail.setDeleted(false);
        detail.setCreateTime(now);
        detail.setUpdateTime(now);
        return detail;
    }

    private void refreshSummary(XhyWxPayReconcile reconcile) {
        List<XhyWxPayReconcileDetail> details = getActiveDetails(reconcile.getShId(), reconcile.getId());
        int wxCount = (int) details.stream().filter(e -> e.getSourceType() == SOURCE_WX).count();
        BigDecimal wxIncome = details.stream()
                .filter(e -> e.getSourceType() == SOURCE_WX && FLOW_INCOME.equals(e.getWxFlowType()))
                .map(XhyWxPayReconcileDetail::getWxAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal wxRefund = details.stream()
                .filter(e -> e.getSourceType() == SOURCE_WX && FLOW_REFUND.equals(e.getWxFlowType()))
                .map(XhyWxPayReconcileDetail::getWxAmount).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<WxPlatformPayFlowVo> platformFlows = payLogMapper.selectWxPlatformPayFlows(reconcile.getShId(),
                DateUtil.beginOfDay(reconcile.getBillDate()), DateUtil.endOfDay(reconcile.getBillDate()));
        BigDecimal platformIncome = platformFlows.stream()
                .filter(e -> FLOW_INCOME.equals(toFlowType(e.getFlowType())))
                .map(e -> safeAmount(e.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal platformRefund = platformFlows.stream()
                .filter(e -> FLOW_REFUND.equals(toFlowType(e.getFlowType())))
                .map(e -> safeAmount(e.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int abnormalCount = (int) details.stream().filter(e -> !MATCHED.equals(e.getMatchResult())).count();

        XhyWxPayReconcile update = new XhyWxPayReconcile();
        update.setId(reconcile.getId());
        update.setWxCount(wxCount);
        update.setWxIncomeAmount(wxIncome);
        update.setWxRefundAmount(wxRefund);
        update.setPlatformCount(platformFlows.size());
        update.setPlatformIncomeAmount(platformIncome);
        update.setPlatformRefundAmount(platformRefund);
        update.setAbnormalCount(abnormalCount);
        update.setStatus(abnormalCount == 0 ? STATUS_MATCHED : STATUS_DIFF);
        update.setUpdateTime(new Date());
        reconcileMapper.updateByPrimaryKeySelective(update);
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            if (StringUtils.isNotBlank(getString(row, i, formatter))) {
                return false;
            }
        }
        return true;
    }

    private String getValue(Row row, Map<String, Integer> headerMap, String header, DataFormatter formatter) {
        Integer column = headerMap.get(header);
        return column == null ? "" : getString(row, column, formatter);
    }

    private String getString(Row row, int column, DataFormatter formatter) {
        if (row == null) {
            return "";
        }
        return clean(formatter.formatCellValue(row.getCell(column)));
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }
        String result = value.trim();
        while (result.startsWith("`")) {
            result = result.substring(1).trim();
        }
        return result;
    }

    private BigDecimal parseAmount(String value) {
        value = clean(value);
        if (StringUtils.isBlank(value) || "0".equals(value)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(value.replace(",", ""));
    }

    private BigDecimal firstPositive(BigDecimal first, BigDecimal second) {
        if (first != null && first.compareTo(BigDecimal.ZERO) > 0) {
            return first;
        }
        return second == null ? BigDecimal.ZERO : second;
    }

    private String buildWxSourceKey(WxPayBillRow row) {
        return String.join(":",
                row.getFlowType(),
                StringUtils.defaultString(row.getOutTradeNo()),
                StringUtils.defaultString(row.getWxTransactionId()),
                StringUtils.defaultString(row.getWxRefundNo()),
                StringUtils.defaultString(row.getOutRefundNo()),
                DateUtil.format(row.getTradeTime(), "yyyyMMddHHmmss"),
                row.getAmount().stripTrailingZeros().toPlainString());
    }

    private String buildPlatformSourceKey(WxPlatformPayFlowVo flow) {
        return "platform:" + flow.getPayLogId();
    }

    private String buildMatchKey(String no, String flowType) {
        if (StringUtils.isBlank(no) || StringUtils.isBlank(flowType)) {
            return "";
        }
        return no + "|" + flowType;
    }

    private String toFlowType(Integer type) {
        if (type == null) {
            return "";
        }
        return type == 2 ? FLOW_REFUND : FLOW_INCOME;
    }

    private boolean moneyEquals(BigDecimal left, BigDecimal right) {
        return safeAmount(left).compareTo(safeAmount(right)) == 0;
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private boolean isValidMatchResult(String matchResult) {
        return MATCHED.equals(matchResult) || ABNORMAL.equals(matchResult) || WX_ONLY.equals(matchResult) || PLATFORM_ONLY.equals(matchResult);
    }
}
