package com.shy.db.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.UserBo;
import com.shy.db.spi.user.UserPoolSpi;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.exception.BizException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.*;
import com.shy.db.bo.LaborAgencyFeeExcelBo;
import com.shy.db.bo.LaborAgencyImportResult;
import com.shy.db.dao.XhyInvoiceAgencyMapper;
import com.shy.db.dao.XhyInvoiceAgencySettingMapper;
import com.shy.db.dao.XhyInvoiceRegionMapper;
import com.shy.db.enums.InvoiceAgencyStatusEnum;
import com.shy.db.eleInvoice.dto.pst.LoginTaxBureauParam;
import com.shy.db.eleInvoice.dto.pst.TaxBureauRegionEnum;
import com.shy.db.eleInvoice.util.PstEleInvoiceUtil;
import com.shy.db.entity.*;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.FormService;
import com.shy.db.service.InvoiceAgencyService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2025年12月18日 10:13:00
 */
@Service
public class InvoiceAgencyServiceImpl implements InvoiceAgencyService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InvoiceAgencyServiceImpl.class);
    @Autowired
    private UserPoolSpi userPoolSpi;
    @Autowired
    private FormService formService;
    @Autowired
    private XhyInvoiceAgencyMapper invoiceAgencyMapper;
    @Autowired
    private XhyInvoiceRegionMapper regionMapper;
    @Autowired
    private XhyInvoiceAgencySettingMapper settingMapper;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;

    @Override
    public List<String> existFeeName(Integer shId, String keyword) {
        return invoiceAgencyMapper.getExistFeeName(shId, keyword);
    }

    @Override
    public Map<String, Object> getFeeListByShId(Integer shId, String keyword, Integer page, Integer size, Boolean onlyLoggedIn) {
        List<Long> loggedInUserIds = getLoggedInUserIds(shId, onlyLoggedIn);
        PageHelper.startPage(page, size);
        List<XhyInvoiceAgency> agencyList = invoiceAgencyMapper.getFeeListByShId(shId, keyword, loggedInUserIds);
        Map<String, Object> result = new HashMap<>();
        result.put("list", agencyList);
        result.put("totalAmount", invoiceAgencyMapper.getTotalAmount(shId, keyword, loggedInUserIds));
        result.put("total", ((int) PageInfo.of(agencyList).getTotal()));
        return result;
    }

    private List<Long> getLoggedInUserIds(Integer shId, Boolean onlyLoggedIn) {
        if (!onlyLoggedIn) {
            return null;
        }
        Object loginUser = redisUtil.get(Constants.TAX_LOGIN_USER + shId);
        if (loginUser == null) {
            throw new BizException("请点击刷新登录态后再进行筛选！");
        }
        List<Long> loginUserId = Arrays.stream(loginUser.toString().split(",")).filter(StringUtils::isNotBlank).map(Long::parseLong).distinct().collect(Collectors.toList());
        if (loginUserId.isEmpty()) {
            throw new BizException("暂无税局登录有效数据！");
        }
        return loginUserId;
    }

    @Override
    public String exportFeeListToExcel(Integer shId, String keyword, Boolean onlyLoggedIn) {
        List<XhyInvoiceAgency> list = invoiceAgencyMapper.getFeeListByShId(shId, keyword, null);
        AssertUtils.error(CollUtil.isEmpty(list), "暂无数据！");
        List<LaborAgencyFeeExcelBo> exportRows = list.stream().map(this::toFeeExcelRow).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(exportRows, "劳务代开发放", null, LaborAgencyFeeExcelBo.class);
        return cosClientUtils.uploadFile(bytes, shId, "劳务代开发放", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public LaborAgencyImportResult importFeeListFromExcel(MultipartFile file, Integer shId) throws IOException {
        AssertUtils.error(file == null || file.isEmpty(), "请上传文件！");
        List<LaborAgencyImportExcelRow> sheetRows = new ArrayList<>();
        EasyExcel.read(file.getInputStream(), LaborAgencyFeeExcelBo.class, new AnalysisEventListener<LaborAgencyFeeExcelBo>() {
            @Override
            public void invoke(LaborAgencyFeeExcelBo rowData, AnalysisContext context) {
                int excelLineNumber = context.readRowHolder().getRowIndex() + 1;
                sheetRows.add(new LaborAgencyImportExcelRow(excelLineNumber, rowData));
            }
            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        }).sheet().doRead();
        LaborAgencyImportResult result = new LaborAgencyImportResult();
        Set<String> mobileSeenInFile = new HashSet<>();
        Set<String> idCardSeenInFile = new HashSet<>();
        List<XhyInvoiceAgency> pendingAgencies = new ArrayList<>();
        for (LaborAgencyImportExcelRow sheetRow : sheetRows) {
            if (laborAgencyImportRowEmpty(sheetRow.getRowData())) {
                continue;
            }
            int excelLineNumber = sheetRow.getExcelLineNumber();
            XhyInvoiceAgency agency;
            try {
                agency = buildAgencyFromImportRow(sheetRow.getRowData(), shId);
            } catch (Exception e) {
                result.setFail(result.getFail() + 1);
                result.getErrors().add(buildImportLineErrorMessage(excelLineNumber, e));
                continue;
            }
            if (!mobileSeenInFile.add(agency.getMobile())) {
                result.setFail(result.getFail() + 1);
                result.getErrors().add("第" + excelLineNumber + "行：导入文件内手机号重复，与前行冲突：" + agency.getMobile());
                continue;
            }
            if (!idCardSeenInFile.add(agency.getIdCard())) {
                result.setFail(result.getFail() + 1);
                result.getErrors().add("第" + excelLineNumber + "行：导入文件内身份证号重复，与前行冲突");
                continue;
            }
            pendingAgencies.add(agency);
        }
        if (CollUtil.isNotEmpty(pendingAgencies)) {
            List<UserFormDto> userFormList = pendingAgencies.stream().map(this::toUserFormDtoFromAgency).collect(Collectors.toList());
            try {
                List<UserBo> persistedUsers = userPoolSpi.batchUpdatePersonInfo(shId, userFormList, OpEnum.SYSTEM_ADMIN.getCode(), true, true);
                List<XhyInvoiceAgency> batchToInsert = new ArrayList<>(pendingAgencies.size());
                for (int i = 0; i < pendingAgencies.size(); i++) {
                    XhyInvoiceAgency agency = pendingAgencies.get(i);
                    agency.setUserId(persistedUsers.get(i).getId());
                    agency.setId(SequenceUtils.getLongSequence());
                    batchToInsert.add(agency);
                }
                invoiceAgencyMapper.batchInsertSelectiveWithoutGeneratedKeys(batchToInsert);
                result.setSuccess(pendingAgencies.size());
            } catch (ValidateException e) {
                result.setFail(result.getFail() + pendingAgencies.size());
                result.getErrors().add("批量保存用户失败：" + e.getMessage());
            } catch (Exception e) {
                result.setFail(result.getFail() + pendingAgencies.size());
                String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                result.getErrors().add("批量保存用户或写入发放记录失败：" + msg);
            }
        }
        AssertUtils.error(result.getSuccess() + result.getFail() == 0, "未读取到有效数据行，请按导出模板填写表头与内容");
        return result;
    }

    private UserFormDto toUserFormDtoFromAgency(XhyInvoiceAgency agency) {
        UserFormDto userFormDto = new UserFormDto();
        BeanUtils.copyProperties(agency, userFormDto);
        userFormDto.setShId(agency.getShId());
        return userFormDto;
    }

    private LaborAgencyFeeExcelBo toFeeExcelRow(XhyInvoiceAgency source) {
        LaborAgencyFeeExcelBo exportBo = new LaborAgencyFeeExcelBo();
        exportBo.setMatterName(source.getMatterName());
        exportBo.setFeeName(source.getFeeName());
        exportBo.setUsername(source.getUsername());
        exportBo.setMobile(source.getMobile());
        exportBo.setCompanyName(source.getCompanyName());
        exportBo.setCompanyJob(source.getCompanyJob());
        exportBo.setIdCard(source.getIdCard());
        exportBo.setInvoiceImg(source.getInvoiceImg());
        exportBo.setBank(source.getBank());
        exportBo.setBankNo(source.getBankNo());
        exportBo.setAmount(source.getAmount());
        exportBo.setBusinessContract(source.getBusinessContract());
        exportBo.setInvoiceStatusText(InvoiceAgencyStatusEnum.getDescByCode(source.getInvoiceStatus()));
        return exportBo;
    }

    private static boolean laborAgencyImportRowEmpty(LaborAgencyFeeExcelBo row) {
        if (row == null) {
            return true;
        }
        return StringUtils.isBlank(StringUtils.trimToNull(row.getFeeName())) && StringUtils.isBlank(StringUtils.trimToNull(row.getUsername())) && StringUtils.isBlank(StringUtils.trimToNull(row.getMobile())) && StringUtils.isBlank(StringUtils.trimToNull(row.getIdCard())) && row.getAmount() == null;
    }

    private XhyInvoiceAgency buildAgencyFromImportRow(LaborAgencyFeeExcelBo row, Integer shId) {
        String feeName = StringUtils.trimToNull(row.getFeeName());
        String username = StringUtils.trimToNull(row.getUsername());
        String mobile = StringUtils.trimToNull(row.getMobile());
        String idCard = StringUtils.trimToNull(row.getIdCard());
        AssertUtils.error(feeName == null, "费用名称不能为空");
        AssertUtils.error(username == null, "姓名不能为空");
        AssertUtils.error(mobile == null, "手机号不能为空");
        AssertUtils.error(idCard == null, "身份证号不能为空");
        AssertUtils.error(row.getAmount() == null, "发放金额不能为空");
        AssertUtils.error(row.getAmount().compareTo(BigDecimal.ZERO) <= 0, "发放金额需大于0");
        XhyInvoiceAgency agency = new XhyInvoiceAgency();
        agency.setShId(shId);
        agency.setMatterName(StringUtils.trimToNull(row.getMatterName()));
        agency.setFeeName(feeName);
        agency.setUsername(username);
        agency.setMobile(mobile);
        agency.setIdCard(idCard);
        agency.setCompanyName(StringUtils.trimToNull(row.getCompanyName()));
        agency.setCompanyJob(StringUtils.trimToNull(row.getCompanyJob()));
        agency.setBank(StringUtils.trimToNull(row.getBank()));
        agency.setBankNo(StringUtils.trimToNull(row.getBankNo()));
        agency.setAmount(row.getAmount().setScale(2, RoundingMode.HALF_UP));
        agency.setBusinessContract(StringUtils.trimToNull(row.getBusinessContract()));
        return agency;
    }

    private static String buildImportLineErrorMessage(int excelLineNumber, Exception e) {
        String msg = e.getMessage() != null ? e.getMessage() : "导入失败";
        return "第" + excelLineNumber + "行：" + msg;
    }


    /**
     * Excel 物理行号（与界面展示一致）及该行原始单元格数据
     */
    private static final class LaborAgencyImportExcelRow {
        private final int excelLineNumber;
        private final LaborAgencyFeeExcelBo rowData;

        private LaborAgencyImportExcelRow(int excelLineNumber, LaborAgencyFeeExcelBo rowData) {
            this.excelLineNumber = excelLineNumber;
            this.rowData = rowData;
        }

        int getExcelLineNumber() {
            return excelLineNumber;
        }

        LaborAgencyFeeExcelBo getRowData() {
            return rowData;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFee(XhyInvoiceAgency invoiceAgency) {
        XhyUser user = upsertUser(invoiceAgency);
        invoiceAgency.setUserId(user.getId());
        invoiceAgency.setId(SequenceUtils.getLongSequence());
        invoiceAgencyMapper.insertSelective(invoiceAgency);
        sendInvoiceAgencyNotice(invoiceAgency, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFee(XhyInvoiceAgency invoiceAgency, Integer shId) {
        XhyInvoiceAgency exist = getAgency(invoiceAgency.getId(), shId);
        AssertUtils.error(exist == null, "未找到代开费用！");
        invoiceAgency.setShId(exist.getShId());
        XhyUser user = upsertUser(invoiceAgency);
        invoiceAgency.setUserId(user.getId());
        invoiceAgencyMapper.updateByPrimaryKeySelective(invoiceAgency);
    }

    private XhyUser upsertUser(XhyInvoiceAgency invoiceAgency) {
        UserFormDto userFormDto = new UserFormDto();
        BeanUtils.copyProperties(invoiceAgency, userFormDto);
        return toXhyUser(userPoolSpi.updatePersonInfo(userFormDto, OpEnum.SYSTEM_ADMIN.getCode(), true, true));
    }

    private void sendInvoiceAgencyNotice(XhyInvoiceAgency invoiceAgency, XhyUser user) {
        if (Boolean.FALSE.equals(invoiceAgency.getNotifyUser())) {
            return;
        }
        try {
            Map<String, String> params = new HashMap<>();
            params.put("webUrl", buildInvoiceAgencyWebUrl(invoiceAgency, user));
            VarReplaceBo replaceBo = VarReplaceBo.builder().content(SystemMessageTypeEnum.LABOR_INVOICE_AGENCY.getSmsContent()).params(params).build();
            subscribeTemplateService.push(invoiceAgency.getShId(), user.getId(), 0L, SystemMessageTypeEnum.LABOR_INVOICE_AGENCY, replaceBo, ReceiptSendTypeEnum.SMS);
        } catch (Exception e) {
            log.error("发送劳务代开通知失败，invoiceAgencyId={}", invoiceAgency.getId(), e);
        }
    }

    private String buildInvoiceAgencyWebUrl(XhyInvoiceAgency invoiceAgency, XhyUser user) {
        Object articleH5Url = redisUtil.get(H5CacheKeyUtil.resolve("article_h5_url"));
        String h5BaseUrl = articleH5Url == null ? "https://www.shanghuiyi.com/article_v3/#" : articleH5Url.toString();
        String webUrl = h5BaseUrl + "/invoiceAgent/list?shId=" + invoiceAgency.getShId() + "&userId=" + user.getId();
        return encodeUrl(webUrl);
    }

    private String encodeUrl(String url) {
        try {
            return URLEncoder.encode(url, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            return url;
        }
    }

    @Override
    public void deleteFee(Long id, Integer shId) {
        XhyInvoiceAgency exist = getAgency(id, shId);
        AssertUtils.error(exist == null, "未找到代开费用！");
        invoiceAgencyMapper.logicDeleteById(id);
    }

    @Override
    public Map<String, Object> getFeeListByUserId(Long userId, Long invoiceAgencyId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyInvoiceAgency> agencies = getInvoiceAgencies(userId, invoiceAgencyId);
        Map<String, Object> map = new HashMap<>();
        map.put("list", agencies);
        map.put("total", ((int) PageInfo.of(agencies).getTotal()));
        return map;
    }

    private List<XhyInvoiceAgency> getInvoiceAgencies(Long userId) {
        return getInvoiceAgencies(userId, null);
    }

    private List<XhyInvoiceAgency> getInvoiceAgencies(Long userId, Long invoiceAgencyId) {
        ZPExample example = new ZPExample(XhyInvoiceAgency.class);
        tk.mybatis.mapper.entity.Example.Criteria criteria = example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
        if (invoiceAgencyId != null) {
            criteria.andEqualTo("id", invoiceAgencyId);
        }
        example.setOrderByClause("create_time desc");
        return invoiceAgencyMapper.selectByExample(example);
    }

    @Override
    public void assertOwnedByUser(Long id, Long userId) {
        XhyInvoiceAgency agency = invoiceAgencyMapper.selectByPrimaryKey(id);
        AssertUtils.error(agency == null || Boolean.TRUE.equals(agency.getDeleted()) || !Objects.equals(agency.getUserId(), userId), "未找到开票费用信息");
    }

    @Override
    public XhyInvoiceAgency feeDetail(Long id, Integer shId) {
        XhyInvoiceAgency invoiceAgency = getAgency(id, shId);
        AssertUtils.error(invoiceAgency == null, "未找到开票费用信息");
        XhyInvoiceAgencySetting agencySetting = getSettingByShId(invoiceAgency.getShId());
        AssertUtils.error(agencySetting == null, "未找到代开配置，请联系秘书处！");
        invoiceAgency.setTaxRate(BigDecimal.valueOf(agencySetting.getTaxRate() * 1.0 / 100));
        return invoiceAgency;
    }

    @Override
    public String loginTaxBureau(LoginTaxBureauParam param) throws Exception {
        XhyUser user = toXhyUser(userPoolSpi.getById(param.getUserId()));
        AssertUtils.error(user == null, "未找到用户信息！");
        XhyInvoiceAgencySetting agencySetting = getSettingByShId(user.getShId());
        AssertUtils.error(agencySetting == null, "未找到代开配置，请联系秘书处！");
        String res = PstEleInvoiceUtil.loginTaxBureau(param, user, agencySetting.taxBureauCode());
        if (Objects.equals(res, "S000")) {
            updateLoginTime(user.getId());
        }
        return res;
    }

    private void updateLoginTime(Long userId) {
        ZPExample example = new ZPExample(XhyInvoiceAgency.class);
        example.and().andEqualTo("userId", userId);
        XhyInvoiceAgency agency = new XhyInvoiceAgency();
        agency.setLoginTime(new Date());
        invoiceAgencyMapper.updateByExampleSelective(agency, example);
    }

    @Override
    public List<String> taxBureauRegions() {
        return TaxBureauRegionEnum.getAllNames();
    }

    @Override
    public JSONObject applyAgency(Long id, String note) throws Exception {
        return applyAgency(id, note, null);
    }

    @Override
    public JSONObject applyAgency(Long id, String note, Integer shId) throws Exception {
        XhyInvoiceAgency agency = feeDetail(id, shId);
        AssertUtils.error(!Arrays.asList(0, 13, 9, 10).contains(agency.getInvoiceStatus()), "当前记录已提交代开申请，请勿重复操作！");
        AssertUtils.error(StringUtils.isNotBlank(agency.getRequestId()), "当前记录已提交代开申请，请勿重复操作！");
        XhyUser user = toXhyUser(userPoolSpi.getById(agency.getUserId()));
        //查询当前授权状态是否有效
        XhyInvoiceAgencySetting agencySetting = getSettingByShId(agency.getShId());
        AssertUtils.error(agencySetting == null, "未找到代开配置，请联系秘书处！");
        PstEleInvoiceUtil.obtainLoginStatus(agencySetting.taxBureauCode(), user.getMobile());
        JSONObject object = PstEleInvoiceUtil.commitAgencyInvoice(agency, agencySetting, user, note);
        agency.setRequestId(object.getStr("sqduuid"));
        agency.setTaxFee(object.getBigDecimal("ynsfe"));
        agency.setApplyTime(new Date());
        invoiceAgencyMapper.updateByPrimaryKeySelective(agency);
        syncUserAgencyStatusFromHistory(user, Collections.singletonList(agency), agencySetting);
        try {
            //检查申请单是否需要上传补充文件。
            PstEleInvoiceUtil.checkAgencyNeedFiles(agency.getRequestId(), agencySetting, user);
        } catch (Exception e) {
            //上传文件，将代开记录状态变成B5-需补正
            uploadProofFiles(user, agency, agencySetting);
        }
        invoiceAgencyMapper.updateByPrimaryKeySelective(agency);
        return object;
    }

    @Override
    public void commitSmsCode(Long userId, String smsCode) {
        PstEleInvoiceUtil.commitSmsCode(userId, smsCode);
        updateLoginTime(userId);
    }

    @Override
    public XhyInvoiceAgencySetting getSettingByShId(Integer shId) {
        ZPExample example = new ZPExample(XhyInvoiceAgencySetting.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        return settingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void saveSetting(XhyInvoiceAgencySetting agencySetting) {
        String[] arr = agencySetting.getTaxRegion().split(",");
        AssertUtils.error(arr.length < 3, "暂不支持该区域！");
        XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(agencySetting.getShId());
        if (invoiceAgencySetting == null) {
            agencySetting.setCreateTime(new Date());
            agencySetting.setUpdateTime(new Date());
            settingMapper.insertSelective(agencySetting);
        } else {
            agencySetting.setId(invoiceAgencySetting.getId());
            agencySetting.setUpdateTime(new Date());
            settingMapper.updateByPrimaryKeySelective(agencySetting);
        }
    }

    @Override
    public JSONObject confirmInvoice(Long id) throws Exception {
        return confirmInvoice(id, null);
    }

    @Override
    public JSONObject confirmInvoice(Long id, Integer shId) throws Exception {
        XhyInvoiceAgency invoiceAgency = getAgency(id, shId);
        AssertUtils.error(invoiceAgency == null, "未找到代开记录！");
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(user.getShId());
        PstEleInvoiceUtil.obtainLoginStatus(invoiceAgencySetting.taxBureauCode(), user.getMobile());
        try {
            //检查申请单是否需要上传补充文件。
            PstEleInvoiceUtil.checkAgencyNeedFiles(invoiceAgency.getRequestId(), invoiceAgencySetting, user);
        } catch (Exception e) {
            //上传文件，将代开记录状态变成B5-需补正
            if (StringUtils.isBlank(invoiceAgency.getProofFiles())) {
                uploadProofFiles(user, invoiceAgency, invoiceAgencySetting);
            }
        }
        JSONObject object = PstEleInvoiceUtil.confirmAgencyInvoice(invoiceAgency, invoiceAgencySetting, user);
        invoiceAgency.setTaxRequestId(object.getStr("dksquuid"));
        if (invoiceAgency.getTaxRequestId() == null) {
            throw new BizException("审核状态中，请等待一天后审核完成后再缴费");
        }
        //判断应补税额是否为0，为0的话跳过支付，直接开具发票
        String fee = object.getStr("ybsfe");
        if (fee == null || new BigDecimal(fee).compareTo(BigDecimal.ZERO) == 0) {
            object = PstEleInvoiceUtil.agencyInvoice(invoiceAgency, invoiceAgencySetting, user);
            invoiceAgency.setInvoiceImg(uploadPdf2Cos(invoiceAgency.getShId(), object.getStr("pdfUrl")));
            invoiceAgency.setInvoiceStatus(InvoiceAgencyStatusEnum.INVOICED.getCode());
        } else {
            object = PstEleInvoiceUtil.getAgencyPayCode(invoiceAgency, invoiceAgencySetting, user);
            invoiceAgency.setETaxNo(object.getStr("dzsphm"));
            invoiceAgency.setInvoiceStatus(InvoiceAgencyStatusEnum.WAIT_PAY.getCode());
        }
        invoiceAgencyMapper.updateByPrimaryKeySelective(invoiceAgency);
        return object;
    }

    @Override
    public JSONObject getCurrentLoginLevel(Long id) throws Exception {
        XhyInvoiceAgency invoiceAgency = invoiceAgencyMapper.selectByPrimaryKey(id);
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(user.getShId());
        return PstEleInvoiceUtil.getCurrentLoginLevel(user, invoiceAgencySetting);
    }

    @Override
    public JSONObject createFaceAuthQrCode(Long id) throws Exception {
        XhyInvoiceAgency invoiceAgency = invoiceAgencyMapper.selectByPrimaryKey(id);
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(user.getShId());
        return PstEleInvoiceUtil.createFaceAuthQrCode(user, invoiceAgencySetting);
    }

    @Override
    public JSONObject verifyFaceAuthQrCode(Long id, String qrcodeId) throws Exception {
        XhyInvoiceAgency invoiceAgency = invoiceAgencyMapper.selectByPrimaryKey(id);
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(user.getShId());
        return PstEleInvoiceUtil.verifyFaceAuthQrCode(user, invoiceAgencySetting, qrcodeId);
    }

    private void uploadProofFiles(XhyUser user, XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting invoiceAgencySetting) throws Exception {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(user.getShId());
        XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(user.getShId(), formConfig.getUserPool(), user.getId());
        AssertUtils.error(answer == null, "未找到用户信息！");
        List<FormAnswerItem> idCardPicFrontAns = answer.getAnswer().get(StaticFieldPool.ID_CARD_PIC_FRONT.getId().toString());
        String idCardPicFront = FormAnswerUtils.getAnswer(idCardPicFrontAns);
        AssertUtils.error(StringUtils.isBlank(idCardPicFront), "请联系秘书处上传身份证正面照片！");
        List<FormAnswerItem> idCardPicBackAns = answer.getAnswer().get(StaticFieldPool.ID_CARD_PIC_BACK.getId().toString());
        String idCardPicBack = FormAnswerUtils.getAnswer(idCardPicBackAns);
        AssertUtils.error(StringUtils.isBlank(idCardPicBack), "请联系秘书处上传身份证背面照片！");
        AssertUtils.error(StringUtils.isBlank(invoiceAgency.getBusinessContract()), "请联系秘书处上传业务合同材料！");
        JSONObject identityFile1 = PstEleInvoiceUtil.uploadIdentityFile(invoiceAgency, invoiceAgencySetting, user, cosClientUtils.getFileBytesFromUrl(idCardPicFront), true);
        JSONObject identityFile2 = PstEleInvoiceUtil.uploadIdentityFile(invoiceAgency, invoiceAgencySetting, user, cosClientUtils.getFileBytesFromUrl(idCardPicBack), false);
        JSONObject contractFile = PstEleInvoiceUtil.uploadContractFile(invoiceAgency, invoiceAgencySetting, user, cosClientUtils.getFileBytesFromUrl(invoiceAgency.getBusinessContract()));
        List<JSONObject> files = Arrays.asList(identityFile2, identityFile1, contractFile);
        invoiceAgency.setProofFiles(JsonUtils.objectToJson(files));
    }

    private String uploadPdf2Cos(Integer shId, String pdfUrl) {
        // 下载第三方 PDF 必须带超时（原 HttpUtil.downloadBytes 无超时，对方不响应会挂住调用线程）
        byte[] pdfBytes = HttpRequest.get(pdfUrl).timeout(HttpTimeout.FILE_MS).execute().bodyBytes();
        return cosClientUtils.uploadFile(pdfBytes, shId, CosFilePathEnum.PDF, FileSuffixEnum.PDF);
    }

    @Override
    public JSONObject getAgencyDetail(Long id) throws Exception {
        return getAgencyDetail(id, null);
    }

    @Override
    public JSONObject getAgencyDetail(Long id, Integer shId) throws Exception {
        XhyInvoiceAgency invoiceAgency = getAgency(id, shId);
        AssertUtils.error(invoiceAgency == null, "未找到代开记录！");
        if (StringUtils.isBlank(invoiceAgency.getRequestId())) {
            return null;
        }
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        //查询当前授权状态是否有效
        XhyInvoiceAgencySetting agencySetting = getSettingByShId(invoiceAgency.getShId());
        AssertUtils.error(agencySetting == null, "未找到代开配置，请联系秘书处！");
        PstEleInvoiceUtil.obtainLoginStatus(agencySetting.taxBureauCode(), user.getMobile());
        return PstEleInvoiceUtil.getAgencyDetail(invoiceAgency, agencySetting, user);
    }

    @Override
    public Boolean getLoginStatus(Long id, Integer shId) {
        XhyInvoiceAgency invoiceAgency = getAgency(id, shId);
        AssertUtils.error(invoiceAgency == null, "未找到代开记录！");
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        //查询当前授权状态是否有效
        XhyInvoiceAgencySetting agencySetting = getSettingByShId(invoiceAgency.getShId());
        try {
            PstEleInvoiceUtil.obtainLoginStatus(agencySetting.taxBureauCode(), user.getMobile());
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getPayCode(Long id) throws Exception {
        return getPayCode(id, null);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getPayCode(Long id, Integer shId) throws Exception {
        XhyInvoiceAgency invoiceAgency = getAgency(id, shId);
        AssertUtils.error(invoiceAgency == null, "未找到代开记录！");
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(user.getShId());
        PstEleInvoiceUtil.obtainLoginStatus(invoiceAgencySetting.taxBureauCode(), user.getMobile());
        JSONObject agencyPayCode = PstEleInvoiceUtil.getAgencyPayCode(invoiceAgency, invoiceAgencySetting, user);
        String base64Str = agencyPayCode.getStr("file");
        byte[] bytes = Base64.decode(base64Str);
        invoiceAgency.setInvoiceStatus(InvoiceAgencyStatusEnum.WAIT_PAY.getCode());
        invoiceAgencyMapper.updateByPrimaryKeySelective(invoiceAgency);
        return cosClientUtils.uploadFile(bytes, invoiceAgency.getShId(), CosFilePathEnum.INVOICE, FileSuffixEnum.PNG);
    }

    @Override
    public JSONObject getPayResult(Long id) throws Exception {
        return getPayResult(id, null);
    }

    @Override
    public JSONObject getPayResult(Long id, Integer shId) throws Exception {
        XhyInvoiceAgency invoiceAgency = getAgency(id, shId);
        AssertUtils.error(invoiceAgency == null, "未找到代开记录！");
        if (invoiceAgency.getETaxNo() == null) {
            return null;
        }
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(user.getShId());
        PstEleInvoiceUtil.obtainLoginStatus(invoiceAgencySetting.taxBureauCode(), user.getMobile());
        JSONObject payResult = PstEleInvoiceUtil.getPayResult(invoiceAgency, invoiceAgencySetting, user);
        if (payResult != null && "1".equals(payResult.getStr("jkzt"))) {
            invoiceAgency.setInvoiceStatus(InvoiceAgencyStatusEnum.WAIT_INVOICE.getCode());
            invoiceAgencyMapper.updateByPrimaryKeySelective(invoiceAgency);
        }
        return payResult;
    }

    @Override
    public JSONObject agencyInvoice(Long id) throws Exception {
        return agencyInvoice(id, null);
    }

    @Override
    public JSONObject agencyInvoice(Long id, Integer shId) throws Exception {
        XhyInvoiceAgency invoiceAgency = getAgency(id, shId);
        AssertUtils.error(invoiceAgency == null, "未找到代开记录！");
        if (invoiceAgency.getRequestId() == null) {
            return null;
        }
        XhyUser user = toXhyUser(userPoolSpi.getById(invoiceAgency.getUserId()));
        XhyInvoiceAgencySetting invoiceAgencySetting = getSettingByShId(user.getShId());
        PstEleInvoiceUtil.obtainLoginStatus(invoiceAgencySetting.taxBureauCode(), user.getMobile());
        JSONObject object = PstEleInvoiceUtil.agencyInvoice(invoiceAgency, invoiceAgencySetting, user);
        invoiceAgency.setInvoiceImg(uploadPdf2Cos(invoiceAgency.getShId(), object.getStr("pdfUrl")));
        invoiceAgency.setInvoiceStatus(InvoiceAgencyStatusEnum.INVOICED.getCode());
        invoiceAgencyMapper.updateByPrimaryKeySelective(invoiceAgency);
        return object;
    }

    @Override
    public List<XhyInvoiceRegion> taxHappenRegions() {
        List<XhyInvoiceRegion> invoiceRegions = regionMapper.selectAll();
        Map<String, List<XhyInvoiceRegion>> parentMap = invoiceRegions.stream().collect(Collectors.groupingBy(XhyInvoiceRegion::getPid));
        List<XhyInvoiceRegion> provinces = parentMap.get("0").stream().sorted(Comparator.comparing(XhyInvoiceRegion::getCode)).collect(Collectors.toList());
        AtomicInteger id = new AtomicInteger(1);
        for (XhyInvoiceRegion province : provinces) {
            List<XhyInvoiceRegion> cities = setRegionChildren(parentMap, id, province);
            for (XhyInvoiceRegion city : cities) {
                List<XhyInvoiceRegion> districts = setRegionChildren(parentMap, id, city);
                for (XhyInvoiceRegion district : districts) {
                    List<XhyInvoiceRegion> streets = setRegionChildren(parentMap, id, district);
                    streets.forEach(street -> {
                        street.setId(String.valueOf(id.incrementAndGet()));
                        street.setPid(null);
                    });
                }
            }
        }
        return provinces;
    }

    private List<XhyInvoiceRegion> setRegionChildren(Map<String, List<XhyInvoiceRegion>> parentMap, AtomicInteger id, XhyInvoiceRegion parent) {
        List<XhyInvoiceRegion> children = parentMap.getOrDefault(parent.getId(), new ArrayList<>()).stream().sorted(Comparator.comparing(XhyInvoiceRegion::getCode)).collect(Collectors.toList());
        parent.setId(String.valueOf(id.incrementAndGet()));
        parent.setPid(null);
        parent.setChildren(children);
        return children;
    }

    private Integer resolveInvoiceStatus(String taxStatus, Integer defaultStatus) {
        InvoiceAgencyStatusEnum resolved = InvoiceAgencyStatusEnum.fromTaxDm(taxStatus);
        return resolved != null ? resolved.getCode() : defaultStatus;
    }

    @Override
    public void syncInvoiceStatusFromHistoryQuery(Long userId) {
        syncInvoiceStatusFromHistoryQuery(userId, null);
    }

    @Override
    public void syncInvoiceStatusFromHistoryQuery(Long userId, Integer shId) {
        if (shId != null) {
            XhyUser loginUser = toXhyUser(userPoolSpi.getById(userId));
            AssertUtils.error(loginUser == null || !shId.equals(loginUser.getShId()), "未找到用户信息！");
        }
        List<XhyInvoiceAgency> invoiceAgencies = getInvoiceAgencies(userId);
        invoiceAgencies.removeIf(item -> StringUtils.isBlank(item.getRequestId()));
        if (invoiceAgencies.isEmpty()) {
            return;
        }
        XhyUser user = toXhyUser(userPoolSpi.getById(userId));
        if (user == null) {
            return;
        }
        XhyInvoiceAgencySetting agencySetting = getSettingByShId(user.getShId());
        if (agencySetting == null) {
            return;
        }
        PstEleInvoiceUtil.obtainLoginStatus(agencySetting.taxBureauCode(), user.getMobile());
        try {
            syncUserAgencyStatusFromHistory(user, invoiceAgencies, agencySetting);
        } catch (Exception e) {
            log.error("同步劳务代开状态失败,userId={}", userId, e);
            throw new BizException("同步劳务代开状态失败");
        }
    }

    @Override
    public void syncUserAgencyStatusFromHistory(XhyUser user, List<XhyInvoiceAgency> userAgencies, XhyInvoiceAgencySetting agencySetting) throws Exception {
        Date startDate = userAgencies.stream().map(XhyInvoiceAgency::getApplyTime).filter(Objects::nonNull).min(Date::compareTo).orElse(new Date());
        Date endDate = userAgencies.stream().map(XhyInvoiceAgency::getApplyTime).filter(Objects::nonNull).max(Date::compareTo).orElse(new Date());
        Map<String, XhyInvoiceAgency> agencyMap = userAgencies.stream().collect(Collectors.toMap(XhyInvoiceAgency::getRequestId, e -> e));
        int pageNumber = 1;
        int pageSize = 50;
        List<XhyInvoiceAgency> updateList = new ArrayList<>();
        while (true) {
            JSONObject result = PstEleInvoiceUtil.listAgencyHistory(agencySetting, user, startDate, endDate, pageNumber, pageSize);
            if (result == null) {
                break;
            }
            JSONArray list = result.getJSONArray("list");
            if (list == null || list.isEmpty()) {
                break;
            }
            for (Object itemObj : list) {
                JSONObject item = (JSONObject) itemObj;
                String requestId = item.getStr("sqduuid");
                if (!agencyMap.containsKey(requestId)) {
                    continue;
                }
                XhyInvoiceAgency agency = agencyMap.get(requestId);
                Integer status = resolveInvoiceStatus(item.getStr("dksqztDm"), agency.getInvoiceStatus());
                agency.setInvoiceStatus(status);
                agency.setTaxFee(item.getBigDecimal("hjse"));
                agency.setTaxRequestId(item.getStr("dksquuid"));
                if (Objects.equals(status, InvoiceAgencyStatusEnum.INVOICED.getCode()) && StringUtils.isBlank(agency.getInvoiceImg())) {
                    JSONObject object = PstEleInvoiceUtil.getAgencyInvoiceFile(agencySetting, user, item);
                    agency.setInvoiceImg(uploadPdf2Cos(agencySetting.getShId(), object.getStr("pdfUrl")));
                }
                if (Objects.equals(status, InvoiceAgencyStatusEnum.WAIT_INVOICE.getCode())) {
                    JSONObject object = PstEleInvoiceUtil.agencyInvoice(agency, agencySetting, user);
                    agency.setInvoiceImg(uploadPdf2Cos(agencySetting.getShId(), object.getStr("pdfUrl")));
                }
                updateList.add(agency);
            }
            Integer total = result.getInt("total");
            if (total == null || pageNumber * pageSize >= total) {
                break;
            }
            pageNumber++;
        }
        if (!updateList.isEmpty()) {
            invoiceAgencyMapper.batchUpdateSelective(updateList);
        }
    }

    @Override
    public XhyInvoiceAgency getAgencyInfo(Long id, Integer shId) {
        XhyInvoiceAgency agency = getAgency(id, shId);
        AssertUtils.error(agency == null, "未找到代开记录！");
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(agency.getShId());
        XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(agency.getShId(), formConfig.getUserPool(), agency.getUserId());
        Map<String, String> propMap = answer.getAnswers().stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty())).collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswer));
        ReflectUtils.setProps(propMap, agency);
        return agency;
    }

    /**
     * 按 id 取代开记录；shId 非空时附带租户条件，防止跨协会按 id 读取。
     */
    private XhyInvoiceAgency getAgency(Long id, Integer shId) {
        if (id == null) {
            return null;
        }
        return shId == null ? invoiceAgencyMapper.selectByPrimaryKey(id) : invoiceAgencyMapper.selectByPrimaryKeyWithTenant(id, shId);
    }

    @Override
    public XhyInvoiceAgency getAgencyInfoByUserId(Long userId) {
        return getAgencyInfoByUserId(userId, null);
    }

    @Override
    public XhyInvoiceAgency getAgencyInfoByUserId(Long userId, Integer shId) {
        XhyUser user = toXhyUser(userPoolSpi.getById(userId));
        AssertUtils.error(user == null, "未找到用户信息！");
        AssertUtils.error(shId != null && !shId.equals(user.getShId()), "未找到用户信息！");
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(user.getShId());
        XhyInvoiceAgency agency = new XhyInvoiceAgency();
        if (formConfig == null || formConfig.getUserPool() == null) {
            return agency;
        }
        XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(user.getShId(), formConfig.getUserPool(), userId);
        if (answer == null || CollUtil.isEmpty(answer.getAnswers())) {
            return agency;
        }
        Map<String, String> propMap = answer.getAnswers().stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty())).collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswer));
        ReflectUtils.setProps(propMap, agency);
        return agency;
    }

    @Override
    @Async
    public void syncTaxLoginStatus(Integer shId) {
        String key = Constants.TAX_LOGIN_USER + shId;
        redisUtil.del(key);
        XhyInvoiceAgencySetting agencySetting = getSettingByShId(shId);
        if (agencySetting == null) {
            return;
        }
        List<XhyInvoiceAgency> agencyList = invoiceAgencyMapper.getFeeListByShId(shId, null, null);
        Map<Long, String> userMobileMap = agencyList.stream().collect(Collectors.toMap(XhyInvoiceAgency::getUserId, XhyInvoiceAgency::getMobile, FunctionUtils.mapMerge()));
        List<String> userIds = new ArrayList<>();
        for (Map.Entry<Long, String> entry : userMobileMap.entrySet()) {
            try {
                PstEleInvoiceUtil.obtainLoginStatus(agencySetting.taxBureauCode(), entry.getValue());
                userIds.add(entry.getKey().toString());
            } catch (Exception ignored) {
            }
        }
        redisUtil.set(key, String.join(",", userIds), 3600);
    }

    /**
     * UserBo → XhyUser（kernel 实体）转换：票税通工具签名仍用 XhyUser，用户读取已改经 UserPoolSpi。
     */
    private XhyUser toXhyUser(UserBo bo) {
        if (bo == null) {
            return null;
        }
        XhyUser user = new XhyUser();
        BeanUtils.copyProperties(bo, user);
        return user;
    }
}
