package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.util.BooleanUtils;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.FunctionUtils;
import com.shy.common.util.FormDateUtils;
import com.shy.common.util.PdfUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.UUIDGen;
import com.shy.db.bo.CertSearchBo;
import com.shy.db.bo.listener.MemberCertImportPreviewListener;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.dto.CertImportData;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.*;
import com.shy.db.enums.CertMultiTypeEnum;
import com.shy.db.service.*;
import com.shy.db.spi.cert.CertNoGenerateSpi;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.redisson.api.RLock;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.CERT_NO;
import static java.util.stream.Collectors.groupingBy;

@Service
public class MemberCertImportExportServiceImpl implements MemberCertImportExportService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberCertImportExportServiceImpl.class);
    /**
     * 导入数据在 Redis 中的固定前缀：读取与删除前必须校验，避免前端传入任意 key 操作缓存
     */
    private static final String IMPORT_DATA_KEY_PREFIX = "cert_importData_id:";
    @Resource
    private CertTemplateService certTemplateService;
    @Resource
    private MemberCertService memberCertService;
    @Resource
    private FormService formService;
    @Resource
    private UserService userService;
    @Resource
    private CompanyService companyService;
    @Resource
    private ChamberConfigReadSpi chamberConfigReadSpi;
    @Resource
    private CertNoGenerateSpi certNoGenerateSpi;
    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private ZpMemberCertMapper memberCertMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    public String exportMemberCert(Integer shId, Integer certId) {
        CertWithFields permitList = certTemplateService.getPermitList(certId, false);
        String certName = permitList.getCertName();
        List<List<String>> heads = getExportHeads(permitList);
        heads.add(Collections.singletonList("证书二维码"));
        heads.add(Collections.singletonList("证书所属"));
        List<List<Object>> exportData = getExportData(shId, certId, permitList);
        byte[] bytes = ExcelUtils.writeExcel(exportData, certName, heads, null);
        return cosClientUtils.uploadFile(bytes, shId, certName, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public String exportCertImage(CertSearchBo searchBo, Long taskId) {
        searchBo.checkSortField();
        if (CollUtil.isNotEmpty(searchBo.getSearchCondition())) {
            ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(searchBo.getCertId(), searchBo.getShId());
            AssertUtils.error(cert == null, "未找到证书模板！");
            List<Long> ids = formService.searchRecord(searchBo.getShId(), cert.getFormId(), searchBo.getSearchCondition(), true);
            searchBo.setIds(ids);
        }
        List<ZpMemberCert> list = memberCertMapper.searchMemberCerts(searchBo);
        ConcurrentHashMap<String, Integer> existNames = new ConcurrentHashMap<>();
        Map<String, String> map = list.stream().filter(e -> StringUtils.isNotBlank(e.getCertImg())).flatMap(e -> Arrays.stream(e.getCertImg().split(",")).map(i -> {
            ZpMemberCert memberCert = new ZpMemberCert();
            BeanUtils.copyProperties(e, memberCert);
            memberCert.setCertImg(i);
            return memberCert;
        })).collect(Collectors.toMap(e -> getImgName(e, existNames), ZpMemberCert::getCertImg));
        if (map.isEmpty()) {
            throw new ValidateException("暂无证书图片可导出！");
        }
        return cosClientUtils.compressZipInCos(searchBo.getShId(), "证书图片", map, taskId);
    }

    @Override
    public String getCertExcel(Integer certId, Integer shId) {
        ZpCert cert = certTemplateService.getCertById(certId, shId, false);
        if (cert == null) {
            throw new ValidateException("未找到证书模板！");
        }
        List<XhyFormField> fieldList = formService.getFields(cert.getShId(), cert.getFormId(), false);
        Set<String> mustNames = fieldList.stream().filter(XhyFormField::getRequired).map(XhyFormField::getFieldName).collect(Collectors.toSet());
        List<List<String>> heads = getDynamicHead(fieldList);
        List<String> head = new ArrayList<>();
        String note = "若所属为会员单位，填写单位名称; 若所属为个人，填写手机号;不确定可留空";
        head.add(note);
        head.add("证书所属");
        heads.add(head);
        if (cert.getMultiTemplate() != null && cert.getMultiTemplate() && CertMultiTypeEnum.SELF.getType().equals(cert.getMultiType())) {
            List<String> pageHead = new ArrayList<>();
            pageHead.add("请填写证书要使用的模板页名称");
            pageHead.add("模板页名称");
            heads.add(pageHead);
            mustNames.add("请填写证书要使用的模板页名称");
        }
        mustNames.add(note);
        byte[] bytes = ExcelUtils.writeExcel(Collections.emptyList(), cert.getCertName(), heads, null, new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                if (BooleanUtils.isTrue(context.getHead())) {
                    WriteCellData<?> cellData = context.getFirstCellData();
                    if (mustNames.contains(cellData.getStringValue())) {
                        WriteCellStyle writeCellStyle = cellData.getOrCreateStyle();
                        WriteFont font = new WriteFont();
                        font.setFontHeightInPoints((short) 14);
                        font.setColor(IndexedColors.RED1.getIndex());
                        writeCellStyle.setWriteFont(font);
                        writeCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
                    }
                }
            }
        });
        return cosClientUtils.uploadFile(bytes, cert.getShId(), cert.getCertName(), CosFilePathEnum.TMP, FileSuffixEnum.XLSX);
    }

    @Override
    public Map<String, Object> importMemberCertPreview(MultipartFile file, Integer shId, Integer certId) {
        AssertUtils.error(certId == null, "请先选择证书模板！");
        ZpCert cert = certTemplateService.getCertById(certId);
        // 证书必须属于当前租户，避免拿别的协会的模板解析
        AssertUtils.error(cert == null || !Objects.equals(cert.getShId(), shId), "证书模板不存在！");
        CertImportData certImportData = new CertImportData();
        try {
            
            // 模板由用户选定，一个文件只对应一个证书模板：只读第一个 sheet，避免把多余 sheet 的数据
            // 按同一模板混进来（历史上有过一个文件多 sheet 对应多证书的用法，已废弃）
            EasyExcel.read(file.getInputStream(), new MemberCertImportPreviewListener(certTemplateService, chamberConfigReadSpi, shId, cert, certImportData, formService, userService, companyService)).headRowNumber(2).sheet(0).doRead();
        } catch (Exception e) {
            log.error("证书导入失败！", e.getCause() == null ? e : e.getCause());
            throw new ValidateException(e.getCause() == null ? e.getMessage() : e.getCause().getMessage());
        }
        String importDataId = IMPORT_DATA_KEY_PREFIX + UUIDGen.getUUID();
        redisUtil.set(importDataId, certImportData, 300);
        Map<String, Object> infoMap = new HashMap<>();
        infoMap.put("importDataId", importDataId);
        infoMap.put("errorNum", certImportData.getErrorNum());
        infoMap.put("totalNum", certImportData.getAddList().size());
        infoMap.put("unknownList", certImportData.getUnknownList());
        return infoMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcelData(String importDataId, Integer shId) {
        // 只接受本服务生成的导入 key，防止前端传入任意 key 读取或删除 Redis 数据
        if (importDataId == null || !importDataId.startsWith(IMPORT_DATA_KEY_PREFIX)) {
            throw new ValidateException("长时间未操作，请重新导入");
        }
        Object data = redisUtil.get(importDataId);
        if (data == null) {
            throw new ValidateException("长时间未操作，请重新导入");
        }
        CertImportData certImportData = (CertImportData) data;
        // 导入数据按协会隔离，禁止拿其它协会的 importDataId 触发导入
        if (!shId.equals(certImportData.getShId())) {
            throw new NoAuthorityException();
        }
        redisUtil.del(importDataId);
        List<ZpMemberCert> memberCerts = certImportData.getAddList();
        if (!memberCerts.isEmpty()) {
            batchInsertMc(certImportData);
            userService.batchInsert(certImportData.getShId(), certImportData.getAddUserList());
            redisUtil.batchDel(Constants.MC_COUNT + certImportData.getShId() + ":*");
        }
    }

    private List<List<String>> getExportHeads(CertWithFields permitList) {
        return permitList.getFields().stream().map(e -> {
            List<String> head = new ArrayList<>();
            head.add(e.getFieldName());
            return head;
        }).collect(Collectors.toList());
    }

    private List<List<Object>> getExportData(Integer shId, Integer certId, CertWithFields permitListDto) {
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "未找到证书模板");
        List<ZpMemberCert> memberCertList = memberCertService.getMemberCertsByCertId(shId, certId);
        if (memberCertList.isEmpty()) {
            throw new ValidateException("暂无该名称的证书记录!");
        }
        List<Long> memberCertIds = memberCertList.stream().map(ZpMemberCert::getId).filter(e -> !Objects.isNull(e)).collect(Collectors.toList());
        List<Long> ownIds = memberCertList.stream().map(e -> permitListDto.getCertType() == 2 ? e.getUserId() : e.getCompanyId()).filter(e -> !Objects.isNull(e)).collect(Collectors.toList());
        Map<Long, String> ownMap;
        if (permitListDto.getCertType() == 2) {
            Map<Long, XhyUser> userMap = userService.getByIds(ownIds);
            ownMap = userMap.values().stream().collect(Collectors.toMap(XhyUser::getId, XhyUser::getMobile));
        } else {
            Map<Long, XhyCompany> companyMap = companyService.getByIds(ownIds);
            ownMap = companyMap.values().stream().collect(Collectors.toMap(XhyCompany::getId, XhyCompany::getCompanyName));
        }
        List<XhyFormAnswer> allResults = formService.getAnsByRecordIds(shId, cert.getFormId(), memberCertIds);
        Map<Long, XhyFormAnswer> allResultMap = allResults.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));
        List<FormFieldBo> permitList = permitListDto.getFields();
        List<List<Object>> list = new ArrayList<>();
        for (ZpMemberCert memberCert : memberCertList) {
            List<Object> answerList = new ArrayList<>();
            Long id = memberCert.getId();
            XhyFormAnswer certResult = allResultMap.get(id);
            if (certResult == null) {
                continue;
            }
            Map<Long, FormFieldBo> ansFieldMap = certResult.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getId, e -> e, (a, b) -> a));
            for (FormFieldBo permit : permitList) {
                Long permitId = permit.getId();
                FormFieldBo answerField = ansFieldMap.get(permitId);
                if (answerField == null) {
                    answerList.add("");
                    continue;
                }
                // 日期字段的「至今」约定值导出为展示文案，避免 Excel 出现 9998-12-31
                answerList.add(FormDateUtils.displayAnswer(answerField.getAnswer(), answerField.getParamType(), answerField.getFormParamLimit()));
            }
            answerList.add(memberCert.getQrCode());
            answerList.add(ownMap.get(permitListDto.getCertType() == 2 ? memberCert.getUserId() : memberCert.getCompanyId()));
            list.add(answerList);
        }
        return list;
    }

    private List<List<String>> getDynamicHead(List<XhyFormField> permitList) {
        String note = "提示：标红表头为必填字段。请在此模板基础上填充数据，勿改动表头行号！";
        return permitList.stream().map(e -> {
            List<String> head = new ArrayList<>();
            head.add(note);
            head.add(e.getFieldName());
            return head;
        }).collect(Collectors.toList());
    }

    private void batchInsertMc(CertImportData certImportData) {
        ZpCert cert = certTemplateService.getCertById(certImportData.getCertId());
        List<ZpMemberCert> addList = certImportData.getAddList();
        List<FormFieldBo> addResultList = certImportData.getAddResultList();
        Integer shId = certImportData.getShId();
        List<String> importKeys = getCertUniqueKeys(cert, addList);
        Map<String, ZpMemberCert> certUniqueKeys = memberCertService.getCertUniqueKeysFromDB(shId, cert, importKeys);
        CertNoGenerateSpi.CertNoBatchHandle certNoBatchHandle = certNoGenerateSpi.openBatch(shId, cert.getId());
        Map<Long, List<FormFieldBo>> certPermitMap = addResultList.stream().collect(groupingBy(FormFieldBo::getRecordId));
        List<ZpMemberCert> existList = addList.stream().filter(e -> certUniqueKeys.containsKey(getUniqueField(cert, e))).collect(Collectors.toList());
        List<ZpMemberCert> updateMcList = new ArrayList<>();
        if (!existList.isEmpty()) {
            for (ZpMemberCert memberCert : existList) {
                ZpMemberCert dbMemberCert = certUniqueKeys.get(getUniqueField(cert, memberCert));
                Long id = dbMemberCert.getId();
                BeanUtils.copyProperties(memberCert, dbMemberCert);
                dbMemberCert.setId(id);
                updateMcList.add(dbMemberCert);
                if (StringUtils.isBlank(dbMemberCert.getCertNo())) {
                    String certNo = certNoBatchHandle.nextNo(certPermitMap.getOrDefault(memberCert.getId(), new ArrayList<>()));
                    dbMemberCert.setCertNo(certNo);
                }
                certPermitMap.getOrDefault(memberCert.getId(), new ArrayList<>()).forEach(e -> e.setRecordId(id));
            }
            memberCertMapper.batchUpdateSelective(updateMcList);
            addAttach(updateMcList);
        }
        addList.removeIf(e -> certUniqueKeys.containsKey(getUniqueField(cert, e)));
        if (!addList.isEmpty()) {
            addList.forEach(e -> {
                if (StringUtils.isBlank(e.getCertNo())) {
                    String certNo = certNoBatchHandle.nextNo(certPermitMap.getOrDefault(e.getId(), new ArrayList<>()));
                    e.setCertNo(certNo);
                }
            });
            memberCertMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
            addAttach(addList);
        }
        certNoBatchHandle.commit();
        addList.addAll(updateMcList);
        Map<Long, String> certNoMap = addList.stream().filter(e -> StringUtils.isNotBlank(e.getCertNo())).collect(Collectors.toMap(ZpMemberCert::getId, ZpMemberCert::getCertNo));
        List<XhyFormAnswer> answerList = certPermitMap.values().stream().map(e -> {
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setRecordId(e.get(0).getRecordId());
            formAnswer.setId(SequenceUtils.getLongSequence());
            formAnswer.setShId(shId);
            formAnswer.setCreateTime(new Date());
            formAnswer.setFormId(cert.getFormId());
            Map<String, List<FormAnswerItem>> ansMap = e.stream().filter(f -> StringUtils.isNotBlank(f.getAnswer())).collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, FunctionUtils.mapMerge()));
            if (!ansMap.containsKey(CERT_NO.getId().toString()) && certNoMap.containsKey(formAnswer.getRecordId())) {
                ansMap.put(CERT_NO.getId().toString(), Collections.singletonList(new FormAnswerItem(certNoMap.get(formAnswer.getRecordId()))));
            }
            formAnswer.setAnswer(ansMap);
            return formAnswer;
        }).collect(Collectors.toList());
        if (!answerList.isEmpty()) {
            formService.batchUpsertAnswer(answerList, true);
        }
    }

    private void addAttach(List<ZpMemberCert> addList) {
        addList.forEach(memberCertService::addOrUpdateMemberCertAttach);
    }

    private List<String> getCertUniqueKeys(ZpCert cert, List<ZpMemberCert> addList) {
        return addList.stream().map(e -> {
            if (cert.getIsOnlyOne()) {
                if (cert.getType() == 1) {
                    return e.getCompanyName();
                } else {
                    return e.getIdCard();
                }
            } else {
                return e.getCertNo();
            }
        }).filter(StringUtils::isNotBlank).collect(Collectors.toList());
    }

    private String getUniqueField(ZpCert cert, ZpMemberCert memberCert) {
        if (!cert.getIsOnlyOne()) {
            return memberCert.getCertNo();
        } else {
            return cert.getType() == 1 ? memberCert.getCompanyName() : memberCert.getIdCard();
        }
    }

    private String getImgName(ZpMemberCert memberCert, ConcurrentHashMap<String, Integer> existNames) {
        String ext = cosClientUtils.getExtByUrl(memberCert.getCertImg());
        String name = memberCert.getId().toString();
        if (StringUtils.isNotBlank(memberCert.getCertNo())) {
            name = memberCert.getCertNo();
        } else if (StringUtils.isNotBlank(memberCert.getCompanyName())) {
            name = memberCert.getCompanyName();
        } else if (StringUtils.isNotBlank(memberCert.getUsername())) {
            name = memberCert.getUsername();
        }
        if (existNames.containsKey(name)) {
            int cnt = existNames.get(name);
            existNames.put(name, ++cnt);
            name = name + "-" + cnt;
        } else {
            existNames.put(name, 1);
        }
        return name + ext;
    }

    @Override
    public String getCertPdf(Integer shId, Long memberCertId) {
        ZpMemberCert memberCert = memberCertService.getMemberCertByMcId(memberCertId);
        if (memberCert == null || !memberCert.getShId().equals(shId)) {
            throw new ValidateException("参数错误！");
        }
        if (StringUtils.isBlank(memberCert.getCertImg())) {
            throw new ValidateException("尚未生成电子版证书图片！");
        }
        long cosFileSize = cosClientUtils.getCosObjectContentLength(memberCert.getCertPdf());
        if (cosFileSize > 0) {
            return memberCert.getCertPdf();
        }
        String key = "cert_pdf_gen:" + memberCertId;
        RLock lock = redisUtil.getLock(key);
        try {
            lock.lock();
            List<byte[]> bytes = Arrays.stream(memberCert.getCertImg().split(",")).map(cosClientUtils::getFileBytesFromUrl).filter(Objects::nonNull).collect(Collectors.toList());
            byte[] pdf = PdfUtils.imageBytesToPdf(bytes);
            if (pdf.length == 0) {
                throw new ValidateException("证书生成失败！");
            }
            String file = cosClientUtils.uploadFile(pdf, shId, CosFilePathEnum.CERT, FileSuffixEnum.PDF);
            memberCert.setCertPdf(file);
            memberCert.setUpdateTime(new Date());
            memberCertMapper.updateByPrimaryKeySelective(memberCert);
        } finally {
            lock.unlock();
        }
        return memberCert.getCertPdf();
    }
}
