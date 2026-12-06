package com.shy.db.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.prop.AiQianProperties;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.db.asign.AiQianClient;
import com.shy.db.asign.AiQianException;
import com.shy.db.dao.XhyOfficialDocumentMapper;
import com.shy.db.dao.XhyOfficialDocumentTemplateMapper;
import com.shy.db.entity.XhyOfficialDocument;
import com.shy.db.entity.XhyOfficialDocumentTemplate;
import com.shy.db.event.DocumentSealRequestedEvent;
import com.shy.db.service.DocumentAsignAuthService;
import com.shy.db.service.DocumentPdfService;
import com.shy.db.service.DocumentSealService;
import com.shy.db.service.support.AsignSealQuerySupport;
import com.shy.db.service.support.DocumentHtmlSupport;
import com.shy.db.service.support.DocumentPermissionSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.AsignSealVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 公文盖章编排实现（二期）。
 * <p>
 * 守卫顺序是刻意的（二期 §4.1（三））：
 * <ol>
 *   <li>占位（status IN (2,5) → 4）**必须早于任何外部调用**，否则并发会各查一遍爱签、各出一遍 PDF、各扣一份合同份数；</li>
 *   <li>「模板没配章」在占位**之前**判：这是"不盖章"而不是"盖章失败"，不能占位、不能落失败原因；</li>
 *   <li>爱签调用全部在事务外，落库用单条原子写。</li>
 * </ol>
 * 自动路径（流程通过）与手动路径（点按钮）共用 {@link #updateSealExecute}，区别只在进入前的守卫与占位。
 */
@Service
public class DocumentSealServiceImpl implements DocumentSealService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocumentSealServiceImpl.class);
    private static final String PATH_FILE_UPLOAD_URL = "/file/getUploadUrl";
    private static final String PATH_FILE_INFO = "/file/info/";
    private static final String PATH_KEYWORD_POSITIONS = "/file/keywordPositions/";
    private static final String PATH_CONTRACT_INITIATE = "/v3/contract/initiate-with-file";
    private static final String PATH_CONTRACT_DOWNLOAD = "/contract/downloadUrl/";
    private static final String PATH_CONTRACT_DETAIL = "/contract/detail/";
    /**
     * 回调地址（爱签用它推盖章结果）
     */
    private static final String PATH_SEAL_NOTIFY = AiQianProperties.SEAL_NOTIFY_PATH;
    /**
     * 印章物理尺寸：爱签加盖时把印章固定渲染成 126.68pt（≈4.47cm，标准公章）见方，与上传图片的像素数无关。
     * <p>
     * 实测来源：取一份盖章件，把「定稿 PDF」与「盖章件 PDF」按 1pt=1px 渲染后逐像素比对，
     * 新增像素的包围盒是 126×126pt（原定稿页 595.5×842.25 的 A4）。
     */
    private static final double SEAL_SIZE_PT = 126.68;
    /**
     * 兜底页面尺寸：A4（pt）。接口没回 pageWidth/pageHeight 时用它，保证比例算得出来
     */
    private static final double DEFAULT_PAGE_WIDTH = 595.5;
    private static final double DEFAULT_PAGE_HEIGHT = 842.25;
    /**
     * 落款文字高度经验值（pt）：只用来把「章心」对到「文字中心」。
     * keywordPositions 只回文字位置、不回字高；落款现为三号字（16pt，渲染类里直接写 pt），
     * 这里取 12pt 是**实测校准过**的保守值（章会略微下压成文日期，符合公文习惯）。
     * ⚠️ 要改成 16 必须连带重测盖章件位置，别单独改这个数。
     */
    private static final double LANDMARK_TEXT_HEIGHT_PT = 12.0;
    /**
     * 落款右对齐的右边距（pt）：与 {@code DocumentHtmlSupport} 中 .xhy-doc 的内边距保持一致
     * （96dpi CSS px → pt 按 0.75 折算）。落款机关与成文日期都右对齐，用它反推落款块右边界。
     */
    private static final double SIGN_RIGHT_PADDING_PT = DocumentHtmlSupport.DOC_PADDING_X_PX * 0.75;
    /**
     * 合同有效期：发起后 7 天
     */
    private static final long CONTRACT_EXPIRE_DAYS = 7L;
    /**
     * 懒收敛节流：只压频率，不影响正确性
     */
    private static final long LAZY_CONVERGE_THROTTLE_SECONDS = 30L;
    private static final int SIGN_STATUS_FINISHED = 4;
    @Resource
    private XhyOfficialDocumentMapper documentMapper;
    @Resource
    private XhyOfficialDocumentTemplateMapper templateMapper;
    @Resource
    private DocumentAsignAuthService documentAsignAuthService;
    @Resource
    private DocumentPdfService documentPdfService;
    @Resource
    private ApplicationEventPublisher applicationEventPublisher;
    @Resource
    private AsignSealQuerySupport asignSealQuerySupport;
    @Resource
    private DocumentPermissionSupport documentPermissionSupport;
    @Resource
    private AiQianClient aiQianClient;
    @Resource
    private AiQianProperties aiQianProperties;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private RedisUtil redisUtil;

    @Override
    public void updateSealAfterIssued(Integer shId, Long docId) {
        XhyOfficialDocument document = loadDocument(shId, docId);
        if (document == null) {
            return;
        }
        // 自动路径：回调已把状态置 4（只对配了章的模板），没在 4 说明不该自动盖（模板没配章/状态已变）
        if (!Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_SEALING)) {
            log.info("公文未进入盖章中，跳过自动盖章 docId={} status={}", docId, document.getStatus());
            return;
        }
        // 未认证/未配置时**不占位、不算盖章失败**：直接把状态退回已签发(2)，
        // 详情页提示「未盖章」+ 去认证；认证后管理员点「发起盖章」即可（二期 §8 边界 1-②）
        String companyId = documentAsignAuthService.getAsignCompanyId(shId);
        String personId = documentAsignAuthService.getAsignPersonId(shId);
        if (!aiQianProperties.isConfigured() || StringUtils.isBlank(companyId) || StringUtils.isBlank(personId)) {
            log.warn("公文未完成爱签授权，自动盖章跳过，回退为已签发 docId={}", docId);
            revertToIssued(shId, docId, "尚未完成爱签授权，请先认证后再发起盖章");
            return;
        }
        // 再切一次线程：本方法跑在出件监听器的 @Async 线程上，而盖章要串 4 次爱签 HTTP
        // （每次超时 30s，最坏占住线程 2 分钟）。批量签发时会把通知线程池占满。
        // 走应用事件而不是直接调执行器：盖章服务 ↔ 执行器会形成 Bean 循环依赖，
        // 而 xhy-api 没开 spring.main.allow-circular-references，启动即失败。
        applicationEventPublisher.publishEvent(new DocumentSealRequestedEvent(shId, docId));
    }

    @Override
    public void updateSealSubmit(Integer shId, Long userId, Long docId) {
        // 发起/重新盖章 = 秘书处管理员（菜单挡不住直接调接口，这里兜住）
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        XhyOfficialDocument document = loadDocument(shId, docId);
        AssertUtils.error(document == null, "公文不存在");
        Integer status = document.getStatus();
        AssertUtils.error(Objects.equals(status, XhyOfficialDocument.STATUS_SEALING), "该公文正在盖章中，请稍后刷新");
        // 只有「已签发(2)」「盖章失败(5)」可发起；0/1/3 本来就不该盖
        AssertUtils.error(!Objects.equals(status, XhyOfficialDocument.STATUS_ISSUED) && !Objects.equals(status, XhyOfficialDocument.STATUS_SEAL_FAILED), "公文尚未签发");
        // 「盖章失败(5)」且库里还留着合同号 = 上次**发起成功、只是取件那步挂了**（合同在爱签侧可能已完成并已用印）。
        // 不能直接重新发起（会多消耗 1 份合同份数），也不能在请求线程查爱签（最长 30s 超时会把点击拖住），
        // 统一投递异步事件：由 updateSealResume 查旧合同状态，已完成只补取件、已废才重新发起。
        if (Objects.equals(status, XhyOfficialDocument.STATUS_SEAL_FAILED) && StringUtils.isNotBlank(document.getAsignContractNo())) {
            applicationEventPublisher.publishEvent(new DocumentSealRequestedEvent(shId, docId, true));
            return;
        }
        XhyOfficialDocumentTemplate template = loadTemplate(shId, document.getTemplateId());
        AssertUtils.error(template == null || StringUtils.isBlank(template.getAsignSealId()), "该公文的模板未配置印章，请先到「发文配置」选择印章");
        assertAuthorized(shId);
        // 占位必须早于任何爱签调用：0 行说明并发已抢先/状态已变，直接返回不报错
        int rows = documentMapper.updateSealPlaceholder(shId, docId, false);
        if (rows == 0) {
            log.info("公文盖章占位 0 行（并发或状态已变） docId={}", docId);
            return;
        }
        // 占位已落库：真正的爱签调用换线程跑。用事件而不是直接注入执行器，
        // 是因为执行器要回调本类的 updateSealExecute，直连会形成「盖章服务 ↔ 执行器」Bean 循环依赖
        applicationEventPublisher.publishEvent(new DocumentSealRequestedEvent(shId, docId));
    }

    @Override
    public void updateSealResume(Integer shId, Long docId) {
        XhyOfficialDocument document = loadDocument(shId, docId);
        // 期间可能已被回调/详情页懒收敛改掉状态，只处理「盖章失败 + 还留着合同号」这一种
        if (document == null || !Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_SEAL_FAILED) || StringUtils.isBlank(document.getAsignContractNo())) {
            return;
        }
        String contractNo = document.getAsignContractNo();
        Integer contractStatus = queryContractStatusQuietly(contractNo);
        if (contractStatus == null) {
            // 查询失败不能当“合同已废”：旧合同可能仍在签署/已完成，重新发起会多消耗一份合同份数
            log.warn("查询旧盖章合同状态失败，保持盖章失败等待重试 docId={} contractNo={}", docId, contractNo);
            documentMapper.updateSealFailed(contractNo, "查询盖章状态失败，请稍后重试");
            return;
        }
        if (Integer.valueOf(SIGN_STATUS_FINISHED).equals(contractStatus)) {
            // 合同已完成 → 先占位（status=5 且合同号匹配才成功）做并发闸门，再补取件；
            // 连点/多实例只有一个能下载，避免重复上传 COS。下载失败会落回 5 + 原因。
            int rows = documentMapper.updateSealRetrievePlaceholder(shId, docId, contractNo);
            if (rows == 0) {
                log.info("盖章件补取已被其它任务处理或状态已变 docId={} contractNo={}", docId, contractNo);
                return;
            }
            saveSealedPdf(shId, docId, contractNo);
            return;
        }
        if (!isContractDead(contractStatus)) {
            // 3 签约中 等：不重复发起，等回调或详情页懒收敛
            log.info("旧盖章合同仍在签署中，跳过重复发起 docId={} contractNo={} contractStatus={}", docId, contractNo, contractStatus);
            documentMapper.updateSealFailed(contractNo, "爱签合同仍在签署中，请稍后刷新");
            return;
        }
        // 旧合同已废：只认 status=5 的占位会清空旧合同号，避免旧回调再命中/并发成功回调被重盖
        int rows = documentMapper.updateSealPlaceholder(shId, docId, true);
        if (rows == 0) {
            log.info("旧合同续用转重新发起时占位 0 行（并发或状态已变） docId={}", docId);
            return;
        }
        log.info("旧盖章合同已废，重新发起 shId={} docId={} oldContractNo={} contractStatus={}", shId, docId, contractNo, contractStatus);
        updateSealExecute(shId, docId);
    }

    @Override
    public void updateSealExecute(Integer shId, Long docId) {
        XhyOfficialDocument document = loadDocument(shId, docId);
        if (document == null || !Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_SEALING)) {
            return;
        }
        String contractNo = null;
        try {
            XhyOfficialDocumentTemplate template = loadTemplate(shId, document.getTemplateId());
            AssertUtils.error(template == null || StringUtils.isBlank(template.getAsignSealId()), "该公文的模板未配置印章，请先到「发文配置」选择印章");
            String companyId = documentAsignAuthService.getAsignCompanyId(shId);
            String personId = documentAsignAuthService.getAsignPersonId(shId);
            AssertUtils.error(StringUtils.isBlank(companyId) || StringUtils.isBlank(personId), "尚未完成爱签授权，请先认证");
            // 印章可能在爱签侧被删/还在审核中：此刻才调爱签校验（不进事务、不阻塞别人）
            AsignSealVo seal = asignSealQuerySupport.getSealQuietly(shId, template.getAsignSealId());
            AssertUtils.error(seal == null, "模板指定的印章已失效，请到「发文配置」更换");
            AssertUtils.error(!Integer.valueOf(1).equals(seal.getAsignSealStatus()), "印章审核中或已失效（当前状态：" + seal.getAsignSealStatusText() + "），请更换");
            // 出件（幂等）+ 上传给爱签
            String pdfUrl = documentPdfService.getOrCreatePdf(shId, docId);
            String fileId = uploadPdf(shId, pdfUrl, document.getDocNo());
            // 落款定位：sign_org 为空回退模板 org_name；两者都空就不猜
            String keyword = StringUtils.defaultIfBlank(StringUtils.trimToEmpty(document.getSignOrg()), StringUtils.trimToEmpty(template.getOrgName()));
            AssertUtils.error(StringUtils.isBlank(keyword), "未能定位落款位置，请在模板中补落款机关");
            double[] position = locateSignField(fileId, keyword);
            contractNo = initiateContract(shId, document, template, companyId, personId, fileId, position);
            int rows = documentMapper.updateAsignContractNo(shId, docId, contractNo);
            AssertUtils.error(rows == 0, "公文状态已变更，盖章已中止");
            log.info("公文盖章已发起 shId={} docId={} contractNo={}", shId, docId, contractNo);
        } catch (Exception e) {
            // 发起阶段失败：落 status=5 + **爱签返回的原文**，页面「重新盖章」时原样展示，不再翻译或补操作建议
            String reason = StringUtils.defaultIfBlank(e.getMessage(), "盖章失败，请重试");
            log.error("公文盖章失败 shId={} docId={} reason={}", shId, docId, reason, e);
            markSealFailed(shId, docId, contractNo, reason);
        }
    }

    @Override
    public boolean updateSealFromCallback(String timestamp, String query, String rawBody, String signature) {
        // 验签在 Controller 也做一次（这里是最后一道闸）；失败不写库。
        // 用独立 code 区分"验签失败"（回调侧应 401、不重试）与"参数/解析问题"（400）
        if (!aiQianClient.verifyCallback(timestamp, query, rawBody, signature)) {
            throw new AiQianException(SIGN_INVALID_CODE, "签名校验失败");
        }
        JSONObject body = JSONObject.parseObject(StringUtils.defaultString(rawBody, "{}"));
        // 只按 body 里的合同号反查，不信 URL 参数
        String contractNo = body.getString("contractNo");
        AssertUtils.error(StringUtils.isBlank(contractNo), "回调缺少合同号");
        XhyOfficialDocument document = documentMapper.selectByAsignContractNo(contractNo);
        if (document == null) {
            log.warn("盖章回调找不到公文 contractNo={}", contractNo);
            return true;
        }
        Integer signStatus = body.getInteger("signStatus");
        if (signStatus == null) {
            signStatus = body.getInteger("status");
        }
        if (Integer.valueOf(SIGN_STATUS_FINISHED).equals(signStatus)) {
            saveSealedPdf(document.getShId(), document.getId(), contractNo);
            return true;
        }
        // 5 拒签 / 6 驳回：置失败。其它状态（如 3 签约中）重复推送不动库
        if (Integer.valueOf(5).equals(signStatus) || Integer.valueOf(6).equals(signStatus)) {
            documentMapper.updateSealFailed(contractNo, "爱签签署未完成（" + signStatus + "），请重新盖章");
        }
        return true;
    }

    @Override
    public void updateSealLazyConverge(Integer shId, Long docId) {
        XhyOfficialDocument document = loadDocument(shId, docId);
        if (document == null) {
            return;
        }
        // 4=盖章中；5=盖章失败，但可能只是"取件"这一步失败（合同在爱签侧已完成）——两者只要还留着合同号都值得再查
        Integer status = document.getStatus();
        boolean inSealFlow = Objects.equals(status, XhyOfficialDocument.STATUS_SEALING) || Objects.equals(status, XhyOfficialDocument.STATUS_SEAL_FAILED);
        if (!inSealFlow || StringUtils.isBlank(document.getAsignContractNo())) {
            return;
        }
        String contractNo = document.getAsignContractNo();
        // 详情页刷得勤时压一下频率；拿不到锁说明 30 秒内已查过，直接跳过
        try {
            String throttleKey = "asign:poll:" + docId;
            Boolean first = redisUtil.setIfAbsent(throttleKey, "1", LAZY_CONVERGE_THROTTLE_SECONDS);
            if (!Boolean.TRUE.equals(first)) {
                return;
            }
        } catch (Exception e) {
            // 节流失败不能影响收敛正确性，继续查
            log.warn("盖章懒收敛节流失效 docId={}", docId, e);
        }
        // 查询失败/查不到给 null：不动状态，等回调或下次刷新
        Integer contractStatus = queryContractStatusQuietly(contractNo);
        if (contractStatus == null) {
            return;
        }
        if (Integer.valueOf(SIGN_STATUS_FINISHED).equals(contractStatus)) {
            // status=5 时先用占位抢一下，避免和「重新盖章」的异步补取任务重复下载/COS 上传
            if (Objects.equals(status, XhyOfficialDocument.STATUS_SEAL_FAILED)) {
                int rows = documentMapper.updateSealRetrievePlaceholder(shId, docId, contractNo);
                if (rows == 0) {
                    return;
                }
            }
            saveSealedPdf(shId, docId, contractNo);
            return;
        }
        if (isContractDead(contractStatus)) {
            // 合同已废：清掉合同号，避免详情页每 30 秒反复查同一份死合同
            documentMapper.updateSealFailedAndClearContract(contractNo, "爱签签署未完成（" + contractStatus + "），请重新盖章");
        }
        // 3 签约中 等：不动，等回调或下次再查
    }

    /**
     * 查盖章合同状态：{@code /contract/detail} 顶层给的是 <b>contractStatus</b>（实测没有 status 字段，
     * 之前按 status 取恒为 null，导致懒收敛一直没生效），这里两种字段名都兼容。
     * 查询失败返回 null，由调用方按"查不到"处理（不动状态）。
     */
    private Integer queryContractStatusQuietly(String contractNo) {
        if (StringUtils.isBlank(contractNo)) {
            return null;
        }
        try {
            JSONObject detail = aiQianClient.get(PATH_CONTRACT_DETAIL + contractNo, null);
            Integer contractStatus = detail.getInteger("contractStatus");
            return contractStatus == null ? detail.getInteger("status") : contractStatus;
        } catch (Exception e) {
            log.warn("查询盖章合同状态失败 contractNo={}", contractNo, e);
            return null;
        }
    }

    /**
     * 合同已废：5 拒签 / 6 驳回 / 8 过期 / 9 撤回 —— 这几种只能重新发起
     */
    private boolean isContractDead(Integer contractStatus) {
        if (contractStatus == null) {
            return false;
        }
        return contractStatus == 5 || contractStatus == 6 || contractStatus == 8 || contractStatus == 9;
    }

    // ──────────────── 内部：爱签调用 ────────────────
    /**
     * 定稿 PDF 传给爱签：下载 → MD5 → 取上传地址 → PUT → 确认 isUpload=1
     */
    private String uploadPdf(Integer shId, String pdfUrl, String docNo) {
        byte[] pdfBytes = cosClientUtils.getFileBytesFromUrl(pdfUrl);
        AssertUtils.error(pdfBytes == null || pdfBytes.length == 0, "公文定稿读取失败，请稍后重试");
        Map<String, Object> body = new LinkedHashMap<>();
        // ⚠️ 字段名是小写 filename，不是 fileName：实测传 fileName 爱签直接回 100501「请求参数异常：文件名为空」，
        // 大写 N 的写法是 Java 习惯，别顺手改回去（印章图片上传同一接口，同样是小写）
        body.put("filename", StringUtils.defaultIfBlank(docNo, "document") + ".pdf");
        body.put("extension", "pdf");
        body.put("filesize", pdfBytes.length);
        body.put("contentMd5", base64Md5(pdfBytes));
        JSONObject data = aiQianClient.post(PATH_FILE_UPLOAD_URL, body);
        String fileId = data.getString("fileId");
        String uploadUrl = data.getString("uploadUrl");
        AssertUtils.error(StringUtils.isBlank(fileId) || StringUtils.isBlank(uploadUrl), "公文定稿上传爱签失败，请重试");
        aiQianClient.putFile(uploadUrl, pdfBytes);
        JSONObject info = aiQianClient.get(PATH_FILE_INFO + fileId, null);
        AssertUtils.error(info.getInteger("isUpload") == null || info.getInteger("isUpload") != 1, "公文定稿上传爱签失败，请重试");
        log.debug("公文定稿已上传爱签 shId={} fileId={}", shId, fileId);
        return fileId;
    }

    /**
     * 定位落款并换算成爱签要的章位比例（章压住落款文字）。
     * <p>
     * 坐标口径是**实测校准**出来的，与开放平台文档不一致，别按文档改回去：
     * <ul>
     *   <li>{@code percentY} 实际是<b>距顶</b>（文档写“距底边框”）。以本单为例：percentY=0.5513，
     *       换算 464pt 正是落款文字距顶的位置；按“距底”理解会差 86pt。</li>
     *   <li>{@code signX} 是印章<b>左边</b>距左 / 页宽，{@code signY} 是印章<b>底边</b>距顶 / 页高
     *       （即文档说的“左下角”），章从该点向右、向上铺开；越界会被爱签夹回页内。</li>
     * </ul>
     * 所以：X 用「文字左边 + 右内容边界」的中点定位落款块中心（章压住机关名与日期），
     * Y 让章心对准文字中心（章底压到日期）。
     */
    private double[] locateSignField(String fileId, String keyword) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("keywords", Collections.singletonList(keyword));
        // keywords 传列表时 data 是「每个关键词一条」的数组，位置点在元素的 positions 里
        JSONArray positions = extractKeywordPositions(aiQianClient.postData(PATH_KEYWORD_POSITIONS + fileId, body));
        AssertUtils.error(positions == null || positions.isEmpty(), "未能定位落款位置，请在模板中补落款机关");
        JSONObject target = null;
        for (int i = 0; i < positions.size(); i++) {
            JSONObject item = positions.getJSONObject(i);
            if (item == null) {
                continue;
            }
            // 取"最大 page，再最大 positionY"的那个点 = 末页最后一段匹配
            if (target == null || intValue(item, "page") > intValue(target, "page") || (intValue(item, "page") == intValue(target, "page") && doubleValue(item, "percentY") > doubleValue(target, "percentY"))) {
                target = item;
            }
        }
        AssertUtils.error(target == null, "未能定位落款位置，请在模板中补落款机关");
        double page = intValue(target, "page");
        double percentX = doubleValue(target, "percentX");
        double percentY = doubleValue(target, "percentY");
        // 页面尺寸取接口回的真实值（响应里每个位置点都带 pageWidth/pageHeight），换纸张也照样算得对
        double pageWidth = positiveOrDefault(doubleValue(target, "pageWidth"), DEFAULT_PAGE_WIDTH);
        double pageHeight = positiveOrDefault(doubleValue(target, "pageHeight"), DEFAULT_PAGE_HEIGHT);
        double sealWidthRatio = SEAL_SIZE_PT / pageWidth;
        double sealHeightRatio = SEAL_SIZE_PT / pageHeight;
        // X：落款机关与成文日期都是右对齐，取「文字左边 + 右内容边界」的中点 = 落款块中心，
        // 再减半个章宽换算成章左边；这样章压住机关名称和日期，不会像原来那样只贴住文字最左边
        double signRightRatio = 1.0 - SIGN_RIGHT_PADDING_PT / pageWidth;
        double signX = (percentX + signRightRatio) / 2.0 - sealWidthRatio / 2.0;
        // 夹在页内，避免越界被爱签回收后位置漂移
        signX = Math.max(0.0, Math.min(signX, 1.0 - sealWidthRatio));
        // Y：percentY 是文字**底边**距顶；章心要对准文字中心 → 章底 = 文字中心 + 半个章高。
        // 按公文规范（印章下压成文日期）落款文字应整个落在章内，而不是贴在章的下缘。
        double signY = percentY - (LANDMARK_TEXT_HEIGHT_PT / 2) / pageHeight + sealHeightRatio / 2;
        signY = Math.max(sealHeightRatio, Math.min(signY, 1.0));
        return new double[] {page, signX, signY};
    }

    /**
     * 取正数，<=0 视为缺失（接口没回页面尺寸时用 A4 兜底）
     */
    private double positiveOrDefault(double value, double fallback) {
        return value > 0.0 ? value : fallback;
    }

    /**
     * 取位置点数组：爱签 keywordPositions 传 keywords 列表时，data 是「每个关键词一条」的数组，
     * 元素里才是 positions；单关键词时也可能直接给对象。两种形态都收敛成同一批位置点，
     * 调用方按 page/percentY 取末页最后一段匹配即可。
     */
    private JSONArray extractKeywordPositions(Object data) {
        if (data instanceof JSONArray) {
            JSONArray groups = (JSONArray) data;
            JSONArray positions = new JSONArray();
            boolean wrapped = false;
            for (int i = 0; i < groups.size(); i++) {
                Object item = groups.get(i);
                // 元素不是对象说明不是「关键词分组」形态，交给下面的兜底按位置点数组处理
                if (!(item instanceof JSONObject)) {
                    continue;
                }
                JSONArray groupPositions = ((JSONObject) item).getJSONArray("positions");
                if (groupPositions != null) {
                    wrapped = true;
                    positions.addAll(groupPositions);
                }
            }
            // 没有任何分组壳 = data 本身就是位置点数组（按契约不该出现，但比抛异常更稳）
            return wrapped ? positions : groups;
        }
        if (data instanceof JSONObject) {
            JSONObject object = (JSONObject) data;
            JSONArray positions = object.getJSONArray("positions");
            return positions == null ? object.getJSONArray("keywordPositions") : positions;
        }
        return null;
    }

    /**
     * 发起盖章合同：validateType=0 自动签约，sealId 必传，signFields 给章位
     */
    private String initiateContract(Integer shId, XhyOfficialDocument document, XhyOfficialDocumentTemplate template, String companyId, String personId, String fileId, double[] position) {
        Map<String, Object> signField = new LinkedHashMap<>();
        signField.put("fileId", fileId);
        signField.put("page", (int) position[0]);
        signField.put("signX", position[1]);
        signField.put("signY", position[2]);
        signField.put("type", 1);
        Map<String, Object> participant = new LinkedHashMap<>();
        participant.put("entityType", 1);
        participant.put("isInitiator", true);
        participant.put("companyId", companyId);
        participant.put("personId", personId);
        participant.put("sealId", template.getAsignSealId());
        participant.put("validateType", 0);
        participant.put("signFields", Collections.singletonList(signField));
        // 顶层发起方 initiator：声明这份合同由协会自己发出。
        // 实测：直发(sendType=0)不带也能过（爱签按参与方 isInitiator 推断），
        // 但**暂存草稿(sendType=1) 不带会直接回 105502「企业成员无印章使用权限」**，所以必须显式带上。
        Map<String, Object> initiator = new LinkedHashMap<>();
        initiator.put("companyId", companyId);
        initiator.put("personId", personId);
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("contractName", "公文用印-" + StringUtils.defaultString(document.getDocNo()));
        config.put("expiredTime", expireTime());
        config.put("needNotice", false);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("documents", Collections.singletonList(fileIdMap(fileId)));
        body.put("initiator", initiator);
        body.put("participants", Collections.singletonList(participant));
        body.put("config", config);
        body.put("notifyUrl", buildNotifyUrl());
        JSONObject data = aiQianClient.post(PATH_CONTRACT_INITIATE, body);
        String contractNo = data.getString("contractNo");
        AssertUtils.error(StringUtils.isBlank(contractNo), "爱签未返回合同号，盖章失败");
        return contractNo;
    }

    /**
     * 取盖章件并落 COS：只有 status in (4,5) 才会更新（幂等，重复回调不重复下载）
     */
    private void saveSealedPdf(Integer shId, Long docId, String contractNo) {
        // 重复推送/重入：已经落过盖章件就直接返回，别为了一次冗余回调再下载+上传一遍 COS
        // （设计要求"重复回调 200 且不重复下载"）
        XhyOfficialDocument current = loadDocument(shId, docId);
        if (current != null && Objects.equals(current.getStatus(), XhyOfficialDocument.STATUS_ISSUED) && StringUtils.isNotBlank(current.getSealPdfUrl())) {
            log.info("盖章件已存在，跳过重复下载 docId={} contractNo={}", docId, contractNo);
            return;
        }
        try {
            JSONObject data = aiQianClient.get(PATH_CONTRACT_DOWNLOAD + contractNo, downloadQuery());
            JSONArray files = data.getJSONArray("files");
            AssertUtils.error(files == null || files.isEmpty(), "爱签未返回盖章件地址");
            String downloadUrl = files.getJSONObject(0).getString("downloadUrl");
            AssertUtils.error(StringUtils.isBlank(downloadUrl), "爱签未返回盖章件地址");
            byte[] sealedBytes = aiQianClient.download(downloadUrl);
            String sealPdfUrl = cosClientUtils.uploadFile(sealedBytes, shId, CosFilePathEnum.DOCUMENT_SEAL, FileSuffixEnum.PDF);
            AssertUtils.error(StringUtils.isBlank(sealPdfUrl), "盖章件保存失败，请稍后重试");
            int rows = documentMapper.updateSealSuccess(contractNo, sealPdfUrl, new Date());
            if (rows == 0) {
                // 已处理过（重复回调）：不重复改库
                log.info("盖章件已落库，跳过重复写入 docId={} contractNo={}", docId, contractNo);
            }
        } catch (Exception e) {
            // 落章失败同样原样展示原因（爱签原文 / 系统异常信息），不加工
            String reason = StringUtils.defaultIfBlank(e.getMessage(), "盖章件保存失败");
            log.error("盖章件落库失败 docId={} contractNo={}", docId, contractNo, e);
            documentMapper.updateSealFailed(contractNo, reason);
        }
    }

    /**
     * 未认证/未配置时把「盖章中」退回「已签发」：不占位、不算失败，原因留给页面提示
     */
    private void revertToIssued(Integer shId, Long docId, String reason) {
        XhyOfficialDocument update = new XhyOfficialDocument();
        update.setStatus(XhyOfficialDocument.STATUS_ISSUED);
        // 这里刻意不写 seal_fail_reason：它表示"盖章失败"，而本次是"条件不具备、根本没发起"
        update.setUpdateTime(new Date());
        ZPExample example = new ZPExample(XhyOfficialDocument.class);
        example.and().andEqualTo("id", docId).andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("status", XhyOfficialDocument.STATUS_SEALING);
        int rows = documentMapper.updateByExampleSelective(update, example);
        log.info("公文盖章回退为已签发 docId={} rows={} reason={}", docId, rows, reason);
    }

    /**
     * 失败落库：优先按合同号更新；**合同号没落库成功时（0 行）必须退回按 docId 更新**，
     * 否则公文会永远停在「盖章中」且没有失败原因，页面连「重新盖章」都不出来。
     */
    private void markSealFailed(Integer shId, Long docId, String contractNo, String reason) {
        try {
            if (StringUtils.isNotBlank(contractNo) && documentMapper.updateSealFailed(contractNo, reason) > 0) {
                return;
            }
            XhyOfficialDocument update = new XhyOfficialDocument();
            update.setStatus(XhyOfficialDocument.STATUS_SEAL_FAILED);
            update.setSealFailReason(StringUtils.left(reason, 490));
            update.setUpdateTime(new Date());
            ZPExample example = new ZPExample(XhyOfficialDocument.class);
            example.and().andEqualTo("id", docId).andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("status", XhyOfficialDocument.STATUS_SEALING);
            int rows = documentMapper.updateByExampleSelective(update, example);
            if (rows == 0) {
                log.warn("盖章失败状态落库 0 行（状态可能已被并发改动） docId={}", docId);
            }
        } catch (Exception e) {
            // 兜底写失败只能记日志：此时回滚也没意义（外部调用已发生）
            log.error("盖章失败状态落库异常 docId={}", docId, e);
        }
    }

    // ──────────────── 内部：校验与取数 ────────────────
    /**
     * 授权守卫：未认证 / 缺经办人都给明确文案（personId 只有授权回调能给）
     */
    private void assertAuthorized(Integer shId) {
        AssertUtils.error(!aiQianProperties.isConfigured(), "爱签电子签章未配置（缺少 host / app-id / api-secret），请联系平台运营");
        String companyId = documentAsignAuthService.getAsignCompanyId(shId);
        String personId = documentAsignAuthService.getAsignPersonId(shId);
        AssertUtils.error(StringUtils.isBlank(companyId) || StringUtils.isBlank(personId), "尚未完成爱签授权，请先认证");
    }

    private XhyOfficialDocument loadDocument(Integer shId, Long docId) {
        if (shId == null || docId == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyOfficialDocument.class);
        example.and().andEqualTo("id", docId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return documentMapper.selectOneByExample(example);
    }

    private XhyOfficialDocumentTemplate loadTemplate(Integer shId, Long templateId) {
        if (templateId == null || templateId <= 0) {
            return null;
        }
        ZPExample example = new ZPExample(XhyOfficialDocumentTemplate.class);
        example.and().andEqualTo("id", templateId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return templateMapper.selectOneByExample(example);
    }

    private Map<String, Object> fileIdMap(String fileId) {
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("fileId", fileId);
        return document;
    }

    private Map<String, Object> downloadQuery() {
        // packaged=0：要原件不要打包件
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("packaged", 0);
        return query;
    }

    private String buildNotifyUrl() {
        String base = StringUtils.trimToEmpty(aiQianProperties.getApiUrl());
        String prefix = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        return prefix + PATH_SEAL_NOTIFY;
    }

    /**
     * 合同截止时间：发起 + 7 天，走**毫秒时间戳**。
     * <p>
     * ⚠️ 实测（爱签测试环境 presapi）：这里传 "yyyy-MM-dd HH:mm:ss" 字符串会让整份请求体被判非法，
     * 爱签回 100504「请求体不可为空」—— 文案误导，实际是 body 反序列化失败；传毫秒数字才能走到业务校验。
     */
    private long expireTime() {
        return System.currentTimeMillis() + CONTRACT_EXPIRE_DAYS * 24 * 60 * 60 * 1000L;
    }

    private int intValue(JSONObject json, String key) {
        Integer value = json.getInteger(key);
        return value == null ? 0 : value;
    }

    private double doubleValue(JSONObject json, String key) {
        Double value = json.getDouble(key);
        return value == null ? 0.0 : value;
    }

    private String base64Md5(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            return Base64.getEncoder().encodeToString(digest.digest(bytes));
        } catch (Exception e) {
            log.error("计算文件 MD5 失败", e);
            throw new AiQianException(null, "公文定稿处理失败，请稍后重试");
        }
    }
}
