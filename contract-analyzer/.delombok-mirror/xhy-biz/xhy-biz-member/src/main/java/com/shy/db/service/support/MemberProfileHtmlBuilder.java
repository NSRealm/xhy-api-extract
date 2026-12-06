package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.Base64FileUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.HtmlPdfUtils;
import com.shy.common.util.WebpUtil;
import com.shy.common.util.XhyStorageUrlUtils;
import com.shy.common.vo.MemberListItem;
import com.shy.db.dto.CertDetail;
import com.shy.db.dto.MemberFollowByMemberDto;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.TkUserArchives;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyPoint;
import com.shy.db.entity.XhyTagSubject;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpMemberFollowUp;
import com.shy.db.entity.ZpUserLogDetail;
import com.shy.db.entity.ZpUserModifyLog;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.scoreRuleStrategy.PointTypeEnum;
import com.shy.db.service.CertService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.CompanyService;
import com.shy.db.service.MemberBranchQueryService;
import com.shy.db.service.MemberFollowService;
import com.shy.db.service.MemberFormInfoService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberService;
import com.shy.db.service.MembershipPaymentService;
import com.shy.db.service.TagService;
import com.shy.db.service.UserPointService;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.UserUpdateLogService;
import com.shy.db.vo.MemberFollowRespVo;
import com.shy.db.vo.MemberProcessListVo;
import com.shy.db.vo.PageRespVo;
import com.shy.db.vo.UserAttendListVo;
import com.shy.db.vo.UserManageVo;
import com.shy.db.vo.ZpMemShipNotifyList;
import com.shy.db.service.UserAttendService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 会员信息表 PDF 内容构建器。
 *
 * <p>只负责「按会员视图的各区块取数 + 拼成一份 A4 HTML」，PDF 渲染与上传由
 * {@code MemberProfileExportService} 负责。版式由后端自定（不对齐前端页面样式），
 * 各区块统一取最近 10 条。</p>
 *
 * <p>为什么集中在一个类里：12 个区块各自来自不同 Service，但输出是同一份文档，
 * 拆开反而要在多个类之间传 StringBuilder；这里按区块拆成 {@code appendXxx} 私有方法。</p>
 */
@Component
public class MemberProfileHtmlBuilder {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberProfileHtmlBuilder.class);
    /**
     * 每类列表区块取最近 10 条（需求口径）
     */
    private static final int LIST_LIMIT = 10;
    /**
     * A4 宽度/高度（96dpi），与公文、合同出件口径一致
     */
    private static final float PAGE_WIDTH_PX = 794.0F;
    private static final float PAGE_HEIGHT_PX = 1123.0F;
    /**
     * 单图上限：原图 10MB 兜底（防读坏文件），降采样后 2MB 以上不进 PDF
     */
    private static final long MAX_RAW_IMAGE_BYTES = 10L * 1024 * 1024;
    private static final long MAX_IMAGE_BYTES = 2L * 1024 * 1024;
    /**
     * 内联前把宽图缩到 1200px：手机原图直接内联会让 PDF 体积翻好几倍，打印用不到那么大
     */
    private static final int MAX_IMAGE_WIDTH_PX = 1200;
    /**
     * 降采样后按 JPEG 写回的图片质量
     */
    private static final float JPEG_QUALITY = 0.82F;
    /**
     * 富文本正文（COS 上的 .txt）上限 2MB：正常几十 KB，超了就当读取失败，避免拉个大文件进堆
     */
    private static final long MAX_RICH_TEXT_BYTES = 2L * 1024 * 1024;
    /**
     * 单图最大像素数（约 4000 万，≈ 6400×6400 的 RGB 解码约 500MB 上限）：防解压炸弹把导出线程 OOM
     */
    private static final long MAX_IMAGE_PIXELS = 40000000L;
    /**
     * 会员证书图片字段的 fieldProperty（与 console 证书组件约定一致）
     */
    private static final String CERT_IMG_FIELD = "certImg";
    /**
     * 结束时间取到 9999 年表示终身有效
     */
    private static final int LIFETIME_YEAR = 9999;
    /**
     * 「终身」文案：概况会籍期限、缴费年度、修改明细三处共用，避免各写一份字面量
     */
    private static final String LIFETIME_TEXT = "终身";
    /**
     * 修改内容单元格里明细文字的总字数上限：不按行数控制，改为按字数（需求方口径 500 字符），
     * 长值由单元格自然换行；超出后只补「…等N项」提示
     */
    private static final int MODIFY_DETAIL_TEXT_MAX = 500;
    /**
     * 预留给「…等N项」收尾的字数：保证明细合计（含收尾提示）不超过 MODIFY_DETAIL_TEXT_MAX
     */
    private static final int MODIFY_DETAIL_TAIL_RESERVE = 8;
    /**
     * 明细中单个改前/改后值的最大字符数：与需求给的单值上限对齐；实际通常先被总预算拦住
     */
    private static final int MODIFY_DETAIL_VALUE_MAX = 500;
    /**
     * 明细值解析前的长度上限：先截掉超长原文再做反转义/建 DOM，避免对整篇富文本做无用功
     */
    private static final int MODIFY_DETAIL_SOURCE_MAX = 2048;
    /**
     * 明细值是文档/压缩包等附件地址（富文本 .txt 与 COS 图片另外判定）
     */
    private static final Pattern ATTACHMENT_URL_PATTERN = Pattern.compile(".*\\.(docx?|xlsx?|pptx?|pdf|zip|rar|7z|mp[34]|mov|wav)$");
    /**
     * 明细值为空时的占位文案
     */
    private static final String EMPTY_VALUE_TEXT = "（空）";
    /**
     * 富文本正文地址（编辑器把正文上传成 .txt，答案里只有地址）
     */
    private static final Pattern TXT_URL_PATTERN = Pattern.compile("https?://[^\\s\"\'<>]+\\.txt");
    @Resource
    private MemberQueryService memberQueryService;
    @Resource
    private UserQueryService userQueryService;
    @Resource
    private CompanyService companyService;
    @Resource
    private MemberBranchQueryService memberBranchQueryService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private TagService tagService;
    @Resource
    private MemberFormInfoService memberFormInfoService;
    @Resource
    private MembershipPaymentService membershipPaymentService;
    @Resource
    private UserUpdateLogService userUpdateLogService;
    @Resource
    private MemberService memberService;
    @Resource
    private UserAttendService userAttendService;
    @Resource
    private MemberFollowService memberFollowService;
    @Resource
    private UserPointService userPointService;
    @Resource
    private CertService certService;
    @Resource
    private COSClientUtils cosClientUtils;

    /**
     * 组装会员信息表的 HTML 与文件基本信息。
     *
     * @param shId     协会 id
     * @param memberId 会员 id（会籍）
     * @return 文档（含会员名称、会员编号、完整 HTML）
     */
    public MemberProfileDocument build(Integer shId, Long memberId, MemberProfileExportBudget budget) {
        AssertUtils.error(memberId == null || memberId <= 0, "会员id不能为空");
        XhyMember member = memberQueryService.getMemberById(memberId);
        // 跨协会传 id 必须拦住：导出件会带上会员全量信息
        AssertUtils.error(member == null || !Objects.equals(member.getShId(), shId), "会员不存在");
        String memberName = resolveMemberName(member);
        MemberProfileDocument document = new MemberProfileDocument(memberName, StringUtils.defaultString(member.getMemberNo()));
        // 批量时整批共用一个预算对象，每个会员开始前重置会员级计数
        MemberProfileExportBudget exportBudget = budget == null ? new MemberProfileExportBudget(1) : budget;
        exportBudget.startMember();
        StringBuilder html = new StringBuilder(16384);
        appendHead(html, shId, memberName);
        appendOverview(html, shId, member, memberName);
        // 基础信息是核心区块：会员不存在等异常直接让整份失败，避免导出一份空壳
        MemberFormInfo formInfo = memberFormInfoService.buildMemberFormInfo(shId, memberId, null);
        appendForm(html, formInfo, exportBudget);
        // 表单里的文件字段另外收集成附件清单，出件时随 PDF 一起打包
        document.setAttachments(collectAttachments(formInfo));
        appendPayments(html, shId, memberId);
        appendModifyLogs(html, shId, memberId);
        appendPeople(html, shId, member);
        appendAttends(html, shId, memberId);
        appendArchives(html, shId, memberId);
        appendProcesses(html, shId, memberId);
        appendFollows(html, shId, memberId);
        appendPoints(html, shId, memberId);
        appendCert(html, shId, member, exportBudget);
        document.setHtml(wrapHtml(html.toString()));
        return document;
    }

    /**
     * 渲染 PDF：固定 A4 页面，内容超出由渲染器自动分页（不先测高，省一次完整布局）。
     */
    public byte[] renderPdf(String html) {
        Document document = Jsoup.parse(html);
        document.outputSettings().prettyPrint(false);
        try {
            byte[] pdfBytes = HtmlPdfUtils.renderSimple(document, PAGE_WIDTH_PX, PAGE_HEIGHT_PX);
            AssertUtils.error(pdfBytes == null || pdfBytes.length == 0, "会员信息表生成失败，请稍后重试");
            return pdfBytes;
        } catch (BizException e) {
            // 公共渲染器的异常文案是「承诺书生成失败」，直接透给用户会莫名其妙
            log.error("会员信息表 PDF 渲染失败", e);
            throw new BizException("会员信息表生成失败，请稍后重试");
        }
    }

    /**
     * 会员名称：单位会员取单位名称，个人会员取姓名。导出文件命名也用它。
     */
    public String resolveMemberName(XhyMember member) {
        if (member == null) {
            return "";
        }
        try {
            if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType()) && member.getCompanyId() != null && member.getCompanyId() > 0) {
                // 单位会员：单位名称不在会员行上，回公司表取
                XhyCompany company = companyService.findById(member.getCompanyId(), false);
                return company == null ? "" : StringUtils.defaultString(company.getCompanyName());
            }
            if (member.getUserId() != null && member.getUserId() > 0) {
                XhyUser user = userQueryService.getById(member.getUserId());
                return user == null ? "" : StringUtils.defaultString(user.getUsername());
            }
        } catch (Exception e) {
            log.warn("会员信息表：取会员名称失败 memberId={}", member.getId(), e);
        }
        return "";
    }

    // ==================== 各区块 ====================
    /**
     * 抬头：协会名称 + 标题 + 导出时间
     */
    private void appendHead(StringBuilder html, Integer shId, String memberName) {
        String chamberName = "";
        try {
            TkChamber chamber = chamberService.findById(shId);
            chamberName = chamber == null ? "" : StringUtils.defaultString(chamber.getName());
        } catch (Exception e) {
            log.warn("会员信息表：取协会名称失败 shId={}", shId, e);
        }
        html.append("<div class=\"hd-assoc\">").append(esc(chamberName)).append("</div>").append("<h1>会员信息表</h1>").append("<div class=\"hd-time\">会员：").append(esc(memberName)).append("　导出时间：").append(dateTime(new Date())).append("</div>").append("<div class=\"hd-line\"></div>");
    }

    /**
     * 会员概况（`xhy_member` + 组织机构 + 标签）；没有值的项不占版面
     */
    private void appendOverview(StringBuilder html, Integer shId, XhyMember member, String memberName) {
        List<String[]> pairs = new ArrayList<>();
        addPairIfPresent(pairs, "会员名称", memberName);
        addPairIfPresent(pairs, "会员类型", memberTypeName(member.getMemberType()));
        addPairIfPresent(pairs, "会员等级", member.getJobName());
        addPairIfPresent(pairs, "会员编号", member.getMemberNo());
        // 已缴费至 / 有效期至属于会籍期限：终身会籍存的是 9999 年哨兵值，须显示「终身」而不是 9999-12-30
        addPairIfPresent(pairs, "已缴费至", lifetimeTextOrEmpty(member.getPayedTo()));
        addPairIfPresent(pairs, "有效期至", lifetimeTextOrEmpty(member.getExpireTime()));
        addPairIfPresent(pairs, "入会时间", formatDateOrEmpty(member.getJoinTime()));
        addPairIfPresent(pairs, "所属分会", resolveBranchName(shId, member.getBranchId()));
        addPairIfPresent(pairs, "标签", joinTagNames(shId, member.getId()));
        if (pairs.isEmpty()) {
            return;
        }
        html.append(kvTable(pairs, 4));
    }

    /**
     * 概况项：值为空就整项不加，避免打印出一片「—」
     */
    private void addPairIfPresent(List<String[]> pairs, String label, String value) {
        if (StringUtils.isNotBlank(value)) {
            pairs.add(new String[] {label, formText(value)});
        }
    }

    /**
     * 日期格式化成字符串，空日期返回空串（与 addPairIfPresent 配合丢弃空项）
     */
    private String formatDateOrEmpty(Date date) {
        return date == null ? "" : new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    /**
     * 会籍期限类日期（已缴费至 / 有效期至）：9999 年表示终身，显示「终身」。
     * 为什么单独一个方法：终身会籍把截止日写成 Constants.FOREVER（9999-12-30），
     * 直接打印日期会让会员以为数据出错；空值返回空串，交给 addPairIfPresent 丢掉整项。
     */
    private String lifetimeTextOrEmpty(Date date) {
        if (date == null) {
            return "";
        }
        return yearOf(date) >= LIFETIME_YEAR ? LIFETIME_TEXT : formatDateOrEmpty(date);
    }

    /**
     * 1. 基础信息 / 入会申请表：按表单页分组，重复页按「第 N 条」展开；整页无有效值则不输出
     */
    private void appendForm(StringBuilder html, MemberFormInfo formInfo, MemberProfileExportBudget budget) {
        StringBuilder body = new StringBuilder();
        List<FormPageBo> pages = formInfo == null ? null : formInfo.getFormPages();
        if (CollUtil.isNotEmpty(pages)) {
            for (FormPageBo page : pages) {
                List<PageFieldBo> rows = page.getPageFieldAnswers();
                if (CollUtil.isEmpty(rows)) {
                    continue;
                }
                StringBuilder pageBody = new StringBuilder();
                for (int i = 0; i < rows.size(); i++) {
                    String rowHtml = renderFields(rows.get(i), budget);
                    if (StringUtils.isBlank(rowHtml)) {
                        continue;
                    }
                    // 同一页允许多份时逐条标注，避免多份答案糊成一张表
                    if (rows.size() > 1) {
                        pageBody.append("<div class=\"note\">第 ").append(i + 1).append(" 条</div>");
                    }
                    pageBody.append(rowHtml);
                }
                if (pageBody.length() == 0) {
                    continue;
                }
                body.append("<div class=\"sub-t\">").append(esc(page.getPageName())).append("</div>").append(pageBody);
            }
        }
        renderSection(html, "基础信息 / 入会申请表", "", body.toString(), false);
    }

    /**
     * 2. 缴费信息
     */
    @SuppressWarnings("unchecked")
    private void appendPayments(StringBuilder html, Integer shId, Long memberId) {
        StringBuilder body = new StringBuilder();
        try {
            Map<String, Object> result = membershipPaymentService.getRecordByMemberId(shId, memberId, 1, LIST_LIMIT);
            List<ZpMemShipNotifyList> list = result == null ? null : (List<ZpMemShipNotifyList>) result.get("list");
            if (CollUtil.isNotEmpty(list)) {
                List<String[]> rows = new ArrayList<>();
                for (ZpMemShipNotifyList item : list) {
                    rows.add(new String[] {text(dateTime(item.getCreateTime())), text(item.getJobName()), text(date(item.getStartTime())), text(endTimeText(item.getEndTime())), text(feeYearText(item)), text(money(item.getTotalFee()))});
                }
                body.append(table(new String[] {"缴费时间", "会员等级", "缴费起始", "缴费结束", "缴费年度", "金额(元)"}, rows));
            }
        } catch (Exception e) {
            log.warn("会员信息表：取缴费记录失败 memberId={}", memberId, e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        renderSection(html, "缴费信息", "", body.toString(), true);
    }

    /**
     * 3. 修改信息：出「修改人 + 修改内容」，有字段明细的按行补在修改内容格里
     */
    @SuppressWarnings("unchecked")
    private void appendModifyLogs(StringBuilder html, Integer shId, Long memberId) {
        StringBuilder body = new StringBuilder();
        try {
            Map<String, Object> result = userUpdateLogService.getLogListByMemberId(shId, memberId, 1, LIST_LIMIT);
            List<ZpUserModifyLog> list = result == null ? null : (List<ZpUserModifyLog>) result.get("list");
            if (CollUtil.isNotEmpty(list)) {
                // 字段明细先批量取回（一次 IN 查询），再逐行拼到「修改内容」单元格里
                Map<Long, List<ZpUserLogDetail>> detailMap = findModifyDetailMap(shId, list);
                List<String[]> rows = new ArrayList<>();
                for (ZpUserModifyLog item : list) {
                    rows.add(new String[] {text(dateTime(item.getCreateTime())), text(item.getCreateUser()), buildModifyContent(item, detailMap.get(item.getId()))});
                }
                // 「修改内容」要放「字段：改前 → 改后」的多行，给它 68%；
                // 时间列按「2026-11-19 15:46」不折行留 19%，修改人 13%
                body.append(table(new String[] {"修改时间", "修改人", "修改内容"}, new String[] {"19%", "13%", "68%"}, rows));
            }
        } catch (Exception e) {
            // 该实现内部对 companyId 有拆箱比较，历史数据 companyId 为空时会 NPE，这里降级不影响整份；
            // 字段明细的失败已在 findModifyDetailMap 内部单独兜住，不会走到这里
            log.warn("会员信息表：取修改记录失败 memberId={}", memberId, e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        renderSection(html, "修改信息", "", body.toString(), true);
    }

    /**
     * 收集本次要展示的日志 id，一次 IN 取回字段明细；查不到就返回空 map，退回只显示概述
     */
    private Map<Long, List<ZpUserLogDetail>> findModifyDetailMap(Integer shId, List<ZpUserModifyLog> list) {
        List<Long> logIds = new ArrayList<>();
        for (ZpUserModifyLog item : list) {
            // 不按 has_detail 预筛：该标记是历史数据，未必与明细表一致，有没有明细以明细表为准
            if (item.getId() != null) {
                logIds.add(item.getId());
            }
        }
        if (logIds.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            Map<Long, List<ZpUserLogDetail>> detailMap = userUpdateLogService.findLogDetailMapByLogIds(shId, logIds);
            return detailMap == null ? Collections.emptyMap() : detailMap;
        } catch (Exception e) {
            // 明细查询失败只回退成「只显示概述」：不能因为新加的明细把本已取到的 10 条修改记录一起变成失败
            log.warn("会员信息表：取修改记录明细失败，退回只显示概述 logIds={}", logIds, e);
            return Collections.emptyMap();
        }
    }

    /**
     * 修改内容单元格：首行是日志概述，下面逐行列出本次修改的字段变更。
     * 不按行数限制，改为按字数控制——明细文字合计（含尾部「…等N项」）不超过 MODIFY_DETAIL_TEXT_MAX，
     * 轮到放不下的那条就截断收尾，剩余字段只补「…等N项」，避免一次 40 个自定义字段的记录把版面撑爆。
     */
    private String buildModifyContent(ZpUserModifyLog item, List<ZpUserLogDetail> details) {
        StringBuilder cell = new StringBuilder(text(item.getContent()));
        if (CollUtil.isEmpty(details)) {
            return cell.toString();
        }
        // 尾部提示要占字数，先预留出来，避免超预算
        int budget = MODIFY_DETAIL_TEXT_MAX - MODIFY_DETAIL_TAIL_RESERVE;
        int used = 0;
        int shown = 0;
        for (ZpUserLogDetail detail : details) {
            String line = detailLineText(detail);
            int lineLen = line.codePointCount(0, line.length());
            int remain = budget - used;
            // 剩余字数不足「1 个字 + 省略号」时整条计入隐藏，只靠尾部提示交代，避免越界 1 字
            if (remain < 2) {
                break;
            }
            if (lineLen > remain) {
                // 截断到剩余预算（留 1 位给省略号），避免出现半截内容却看不出被截
                line = cutByCodePoint(line, remain - 1) + "…";
                lineLen = line.codePointCount(0, line.length());
            }
            cell.append("<div class=\"chg\">").append(esc(line)).append("</div>");
            used += lineLen;
            shown++;
            if (used >= budget) {
                break;
            }
        }
        // 被字数预算截掉的字段数：让读者知道明细不完整
        int hidden = details.size() - shown;
        if (hidden > 0) {
            cell.append("<div class=\"chg\">…等").append(hidden).append("项</div>");
        }
        return cell.toString();
    }

    /**
     * 一条字段变更的原文：「字段：改前 → 改后」
     */
    private String detailLineText(ZpUserLogDetail detail) {
        String fieldName = StringUtils.defaultIfBlank(detail.getFieldName(), "字段");
        return fieldName + "：" + detailValueText(detail.getOldValue()) + " → " + detailValueText(detail.getNewValue());
    }

    /**
     * 明细值清洗：9999 年给「终身」、存储地址给「图片/富文本/附件已变更」、富文本去标签、超长截断、空值给「（空）」。
     * 明细是历史数据：值可能是 HTML 富文本、COS 文件地址、终身会籍的 9999 哨兵日期，也可能是「-」这类占位符。
     */
    private String detailValueText(String value) {
        String raw = StringUtils.defaultString(value);
        // 文件判定必须用未截断的原值：<img> 或地址可能落在长富文本的 2048 字之后
        String fileText = fileValueText(raw);
        if (fileText != null) {
            return fileText;
        }
        // 再按上限截断做反转义/建 DOM：超长富文本没必要整篇处理
        if (raw.length() > MODIFY_DETAIL_SOURCE_MAX) {
            raw = cutByCodePoint(raw, MODIFY_DETAIL_SOURCE_MAX);
        }
        // 不做 URL 解码：明细写入链路不编码，实测库内也无编码中文；
        // 而 URLDecoder 会把「+86-138…」这类真实值解成「 86-138…」，把数据改坏
        String plain = normalizeEscapedText(raw);
        if (StringUtils.isBlank(plain) || isPlaceholderAnswer(plain)) {
            return EMPTY_VALUE_TEXT;
        }
        // 统一走 Jsoup 起纯文本：与富文本区块口径一致，顺带把 &nbsp; 这类 HTML 实体解码掉；
        // 换行/Tab 压成空格后，长值由单元格自然换行，不再压行
        String textValue = StringUtils.normalizeSpace(Jsoup.parse(plain).body().wholeText().replace(' ', ' '));
        if (StringUtils.isBlank(textValue)) {
            return EMPTY_VALUE_TEXT;
        }
        // 9999 年是终身会籍的哨兵日期：明细里也必须写「终身」，否则概况写终身、明细写 9999-12-30，自相矛盾
        if (isLifetimeDateText(textValue)) {
            return LIFETIME_TEXT;
        }
        return abbreviateValue(textValue);
    }

    /**
     * 存储类明细值：富文本里的 <img>，或整值就是我方存储地址；返回提示文案，非文件值返回 null
     */
    private String fileValueText(String value) {
        if (value.toLowerCase(Locale.ROOT).contains("<img")) {
            return "图片已变更";
        }
        String trimmed = value.trim();
        // 只有「整值就是一个地址」才算文件，避免把正文里带链接的字段误判
        if (!isHttpUrl(trimmed) || trimmed.contains(" ")) {
            return null;
        }
        // 再加一层可信存储域名：官网等外链字段要原样显示，不能贴成「图片已变更」
        if (!XhyStorageUrlUtils.isTrustedStorageUrl(trimmed)) {
            return null;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        // 富文本正文被编辑器单独存成 .txt；文档/压缩包给「附件」；其余（含无后缀的 COS 图片地址）按图片处理
        if (lower.endsWith(".txt")) {
            return "富文本已变更";
        }
        if (ATTACHMENT_URL_PATTERN.matcher(lower).matches()) {
            return "附件已变更";
        }
        return "图片已变更";
    }

    /**
     * 明细值是否为终身哨兵日期（9999-12-29/30/31 等，与 Constants.FOREVER、LEGACY_FOREVER 同源）
     */
    private boolean isLifetimeDateText(String value) {
        return value.startsWith(LIFETIME_YEAR + "-");
    }

    /**
     * 单个改前/改后值截断：省略号计入上限，保证结果不超过 MODIFY_DETAIL_VALUE_MAX
     */
    private String abbreviateValue(String value) {
        return value.codePointCount(0, value.length()) <= MODIFY_DETAIL_VALUE_MAX ? value : cutByCodePoint(value, MODIFY_DETAIL_VALUE_MAX - 1) + "…";
    }

    /**
     * 按码点截断：emoji 等补充平面字符占两个 char，直接 substring 会切出半个代理项
     */
    private String cutByCodePoint(String value, int maxCodePoints) {
        if (value.codePointCount(0, value.length()) <= maxCodePoints) {
            return value;
        }
        return value.substring(0, value.offsetByCodePoints(0, maxCodePoints));
    }

    /**
     * 4. 人员信息：单位员工（按公司）+ 任职列表（按会籍关联）
     */
    @SuppressWarnings("unchecked")
    private void appendPeople(StringBuilder html, Integer shId, XhyMember member) {
        StringBuilder body = new StringBuilder();
        try {
            Long companyId = member.getCompanyId();
            if (companyId != null && companyId > 0) {
                Map<String, Object> staffResult = memberService.staffList(shId, companyId, null, 1, LIST_LIMIT);
                // 单位员工无数据时该方法直接返回 null，必须判空
                List<UserManageVo> staffList = staffResult == null ? null : (List<UserManageVo>) staffResult.get("list");
                if (CollUtil.isNotEmpty(staffList)) {
                    body.append("<div class=\"sub-t\">单位员工</div>");
                    List<String[]> rows = new ArrayList<>();
                    for (UserManageVo item : staffList) {
                        rows.add(new String[] {text(item.getUsername()), text(item.getCompanyJob()), text(item.getMobile()), text(item.getEmail()), text(date(item.getCreateTime()))});
                    }
                    body.append(table(new String[] {"姓名", "单位职务", "手机", "邮箱", "加入时间"}, rows));
                }
            }
            // 注意入参顺序是 (memberId, page, size, shId)，与其它查询方法相反
            Map<String, Object> offerResult = memberService.getOfferListByLinkId(member.getId(), 1, LIST_LIMIT, shId);
            List<MemberListItem> offerList = offerResult == null ? null : (List<MemberListItem>) offerResult.get("list");
            if (CollUtil.isNotEmpty(offerList)) {
                body.append("<div class=\"sub-t\">任职列表</div>");
                List<String[]> rows = new ArrayList<>();
                for (MemberListItem item : offerList) {
                    rows.add(new String[] {text(item.getUsername()), text(item.getOfferInfo()), text(item.getMobile()), text(date(item.getExpireTime()))});
                }
                body.append(table(new String[] {"姓名", "任职信息", "手机", "到期日期"}, rows));
            }
        } catch (Exception e) {
            log.warn("会员信息表：取人员信息失败 memberId={}", member.getId(), e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        // 联络人 / 代表人 已在第 1 节表单页（flag=27 等）里体现，这里不重复输出
        renderSection(html, "人员信息", "", body.toString(), true);
    }

    /**
     * 5. 动态信息：参加活动/培训/问卷等会员动态
     */
    private void appendAttends(StringBuilder html, Integer shId, Long memberId) {
        StringBuilder body = new StringBuilder();
        try {
            // 传 memberId 由服务内部按会员类型（单位取 companyId / 个人取 userId）分流
            List<UserAttendListVo> list = userAttendService.getAttendList(shId, memberId, null, 1, LIST_LIMIT, null, null, null);
            if (CollUtil.isNotEmpty(list)) {
                List<String[]> rows = new ArrayList<>();
                for (UserAttendListVo item : list) {
                    rows.add(new String[] {text(dateTime(item.getCreateTime())), text(item.getSubjectTypeShow()), text(item.getTitle()), text(item.getParticipantNames())});
                }
                body.append(table(new String[] {"时间", "类型", "事项名称", "参与人"}, rows));
            }
        } catch (Exception e) {
            log.warn("会员信息表：取会员动态失败 memberId={}", memberId, e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        renderSection(html, "动态信息", "", body.toString(), true);
    }

    /**
     * 6. 会员档案
     */
    @SuppressWarnings("unchecked")
    private void appendArchives(StringBuilder html, Integer shId, Long memberId) {
        StringBuilder body = new StringBuilder();
        try {
            Map<String, Object> result = memberService.getUserArchivesList(shId, memberId, 1, LIST_LIMIT);
            List<TkUserArchives> list = result == null ? null : (List<TkUserArchives>) result.get("list");
            if (CollUtil.isNotEmpty(list)) {
                List<String[]> rows = new ArrayList<>();
                for (TkUserArchives item : list) {
                    rows.add(new String[] {text(date(item.getEventTime())), text(item.getContent()), text(dateTime(item.getCreateTime()))});
                }
                body.append(table(new String[] {"时间", "档案内容", "记录时间"}, rows));
            }
        } catch (Exception e) {
            log.warn("会员信息表：取会员档案失败 memberId={}", memberId, e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        renderSection(html, "会员档案", "", body.toString(), true);
    }

    /**
     * 7. 会员流程
     */
    private void appendProcesses(StringBuilder html, Integer shId, Long memberId) {
        StringBuilder body = new StringBuilder();
        try {
            PageRespVo<MemberProcessListVo> page = memberQueryService.getMemberProcessList(shId, memberId, 1, LIST_LIMIT);
            List<MemberProcessListVo> list = page == null ? null : page.getList();
            if (CollUtil.isNotEmpty(list)) {
                List<String[]> rows = new ArrayList<>();
                for (MemberProcessListVo item : list) {
                    // 流程类型/状态文案由 VO 的派生 getter 提供，不用自己维护枚举映射
                    rows.add(new String[] {text(dateTime(item.getCreateTime())), text(item.getProcessTypeShow()), text(item.getProcessStatusShow()), text(item.getApplyUserName())});
                }
                body.append(table(new String[] {"申请时间", "流程类型", "状态", "申请人"}, rows));
            }
        } catch (Exception e) {
            log.warn("会员信息表：取会员流程失败 memberId={}", memberId, e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        renderSection(html, "会员流程", "", body.toString(), true);
    }

    /**
     * 8. 跟进记录
     */
    private void appendFollows(StringBuilder html, Integer shId, Long memberId) {
        StringBuilder body = new StringBuilder();
        try {
            MemberFollowByMemberDto dto = new MemberFollowByMemberDto();
            dto.setShId(shId);
            dto.setMemberId(memberId);
            // 必须显式给分页，实现里未设置时会直接把 null 传给 PageHelper
            dto.setPage(1);
            dto.setSize(LIST_LIMIT);
            MemberFollowRespVo resp = memberFollowService.getListByMember(dto);
            List<ZpMemberFollowUp> list = resp == null ? null : resp.getList();
            if (CollUtil.isNotEmpty(list)) {
                List<String[]> rows = new ArrayList<>();
                for (ZpMemberFollowUp item : list) {
                    rows.add(new String[] {text(dateTime(item.getCreateTime())), text(item.getTypeName()), text(item.getAdminName()), text(item.getNote())});
                }
                body.append(table(new String[] {"时间", "跟进类型", "跟进人", "内容"}, rows));
            }
        } catch (Exception e) {
            log.warn("会员信息表：取跟进记录失败 memberId={}", memberId, e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        renderSection(html, "跟进记录", "", body.toString(), true);
    }

    /**
     * 9. 会员积分：标题右侧带累计积分
     */
    @SuppressWarnings("unchecked")
    private void appendPoints(StringBuilder html, Integer shId, Long memberId) {
        StringBuilder body = new StringBuilder();
        String suffix = "";
        try {
            // type=2（会员积分）时第三个语义是 memberId，不是 userId
            Map<String, Object> result = userPointService.getPointListByUId(shId, memberId, 1, LIST_LIMIT, null, PointTypeEnum.MEMBER_POINT.getType(), null);
            List<XhyPoint> list = result == null ? null : (List<XhyPoint>) result.get("list");
            Object sum = result == null ? null : result.get("pointSum");
            suffix = "　累计积分：" + (sum == null ? "0" : String.valueOf(sum));
            if (CollUtil.isNotEmpty(list)) {
                List<String[]> rows = new ArrayList<>();
                for (XhyPoint item : list) {
                    // 正分显式带 +，与页面观感一致
                    String point = item.getPoint() == null ? "—" : (item.getPoint() > 0 ? "+" : "") + trimPoint(item.getPoint());
                    rows.add(new String[] {text(dateTime(item.getEventTime())), text(point), text(item.getContent())});
                }
                body.append(table(new String[] {"时间", "积分变动", "事由"}, rows));
            }
        } catch (Exception e) {
            log.warn("会员信息表：取会员积分失败 memberId={}", memberId, e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        renderSection(html, "会员积分", suffix, body.toString(), true);
    }

    /**
     * 会员证：把证书图片内联进 PDF；没有证书时整块不输出
     */
    private void appendCert(StringBuilder html, Integer shId, XhyMember member, MemberProfileExportBudget budget) {
        StringBuilder body = new StringBuilder();
        try {
            Long mcId = member.getMcId();
            if (mcId != null && mcId > 0) {
                CertDetail cert = certService.getCertDetail(mcId, shId, -1L, false);
                String imageUrl = findFieldAnswer(cert == null ? null : cert.getFormAnswers(), CERT_IMG_FIELD);
                if (StringUtils.isNotBlank(imageUrl)) {
                    if (cert != null && StringUtils.isNotBlank(cert.getCertName())) {
                        body.append("<div class=\"note\">").append(esc(cert.getCertName())).append("</div>");
                    }
                    body.append("<div class=\"cert\">").append(imageHtml(imageUrl, "max-width:420px;max-height:560px;", budget)).append("</div>");
                }
            }
        } catch (Exception e) {
            log.warn("会员信息表：取会员证书失败 memberId={}", member.getId(), e);
            body.append("<div class=\"empty\">数据获取失败</div>");
        }
        renderSection(html, "会员证", "", body.toString(), true);
    }

    // ==================== 表单区块渲染 ====================
    /**
     * 一条答案渲染成「字段名 | 值」表格：一行放两个字段，宽字段独占整行。
     * <p>没有值的字段整条丢掉——会员视图表单里测试字段、未填字段很多，全打出来又长又乱。</p>
     */
    private String renderFields(PageFieldBo row, MemberProfileExportBudget budget) {
        List<FormFieldBo> fields = row.getFields();
        if (CollUtil.isEmpty(fields)) {
            return "";
        }
        List<FieldCell> cells = new ArrayList<>();
        for (FormFieldBo field : fields) {
            if (isNonDataField(field)) {
                continue;
            }
            String value = fieldValueHtml(field, budget);
            if (StringUtils.isBlank(value)) {
                continue;
            }
            cells.add(new FieldCell(field.getFieldName(), value, isWideField(field, value)));
        }
        if (cells.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("<table class=\"kv\"><tbody>");
        int index = 0;
        while (index < cells.size()) {
            FieldCell cell = cells.get(index);
            if (cell.wide) {
                // 图片/富文本/子表单/长文本独占整行：挤在半格里换行很难看
                sb.append("<tr><th>").append(esc(cell.label)).append("</th><td colspan=\"3\">").append(cell.value).append("</td></tr>");
                index++;
                continue;
            }
            // 只有相邻的普通字段才能并排；遇到宽字段就换行
            FieldCell next = index + 1 < cells.size() && !cells.get(index + 1).wide ? cells.get(index + 1) : null;
            if (next == null) {
                // 本行只剩一个字段：值跨满剩余列，不要补空白格（补了会打出一个个空框）
                sb.append("<tr><th>").append(esc(cell.label)).append("</th><td colspan=\"3\">").append(cell.value).append("</td></tr>");
                index++;
                continue;
            }
            sb.append("<tr><th>").append(esc(cell.label)).append("</th><td>").append(cell.value).append("</td>").append("<th>").append(esc(next.label)).append("</th><td>").append(next.value).append("</td></tr>");
            index += 2;
        }
        return sb.append("</tbody></table>").toString();
    }

    /**
     * 宽字段判定：结构化内容一律整行；长文本、含换行的文本也整行
     */
    private boolean isWideField(FormFieldBo field, String value) {
        FormFieldTypeEnum type = FormFieldTypeEnum.getByCode(field.getParamType());
        if (type != null) {
            switch (type) {
            case IMG_UPLOAD: 
            case MULTI_UPLOAD: 
            case HAND_SIGN: 
            case FILE_UPLOAD: 
            case MULTI_FILE_UPLOAD: 
            case VIDEO: 
            case TEMPLATE_SIGN: 
            case FULL_INPUT: 
            case SUB_FORM: 
                return true;
            default: 
                break;
            }
        }
        return value.length() > 60 || value.contains("<br/>") || value.contains("<table");
    }

    /**
     * 分隔符/示例文件这类没有答案的展示型字段，打印时跳过
     */
    private boolean isNonDataField(FormFieldBo field) {
        String paramType = field.getParamType();
        return FormFieldTypeEnum.DELIMITER.getCode().equals(paramType) || FormFieldTypeEnum.DISPLAY_FILE.getCode().equals(paramType);
    }

    /**
     * 收集表单里的文件类字段答案（文件上传 / 多文件上传 / 模板签署），出件时作为附件随 PDF 打包。
     * <p>图片不在此列——图片已经内联进 PDF；视频体积不可控也不下载。</p>
     */
    private List<ProfileAttachment> collectAttachments(MemberFormInfo formInfo) {
        List<ProfileAttachment> attachments = new ArrayList<>();
        if (formInfo == null || CollUtil.isEmpty(formInfo.getFormPages())) {
            return attachments;
        }
        for (FormPageBo page : formInfo.getFormPages()) {
            if (CollUtil.isEmpty(page.getPageFieldAnswers())) {
                continue;
            }
            for (PageFieldBo row : page.getPageFieldAnswers()) {
                collectFieldAttachments(row.getFields(), attachments);
            }
        }
        return attachments;
    }

    private void collectFieldAttachments(List<FormFieldBo> fields, List<ProfileAttachment> attachments) {
        if (CollUtil.isEmpty(fields)) {
            return;
        }
        for (FormFieldBo field : fields) {
            // 子表单里也可能挂了文件字段，递归收集；没有子表单答案时 getSubFieldAnswers() 会返回 null
            if (FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType())) {
                List<PageFieldBo> subRows = field.getSubFieldAnswers();
                if (CollUtil.isNotEmpty(subRows)) {
                    for (PageFieldBo subRow : subRows) {
                        collectFieldAttachments(subRow.getFields(), attachments);
                    }
                }
                continue;
            }
            if (!isAttachmentField(field)) {
                continue;
            }
            for (FormAnswerItem item : field.getAnswerItems()) {
                // 附件要由服务端读取，只认可信存储地址，否则等于拿表单里的任意 URL 做服务端请求；
                // 含逗号的地址会被 COS 的 copyFile 当多文件路径拆开，直接跳过
                String url = normalizeTrustedUrl(item.getAnswer());
                if (StringUtils.isBlank(url) || url.contains(",")) {
                    continue;
                }
                attachments.add(new ProfileAttachment(field.getFieldName(), fileNameOf(url), url));
            }
        }
    }

    /**
     * 需要随包导出的文件类字段（模板签署的承诺书也是文件）
     */
    private boolean isAttachmentField(FormFieldBo field) {
        String paramType = field.getParamType();
        return FormFieldTypeEnum.FILE_UPLOAD.getCode().equals(paramType) || FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode().equals(paramType) || FormFieldTypeEnum.TEMPLATE_SIGN.getCode().equals(paramType);
    }

    /**
     * 从 COS 地址里取文件名（解码 URL 编码），取不到就用最后一段
     */
    private String fileNameOf(String url) {
        String name = url.contains("/") ? url.substring(url.lastIndexOf('/') + 1) : url;
        int queryIndex = name.indexOf('?');
        if (queryIndex > 0) {
            name = name.substring(0, queryIndex);
        }
        name = decode(name);
        return StringUtils.defaultIfBlank(name, "附件");
    }

    /**
     * 字段值：按类型区分图片 / 附件 / 富文本 / 子表单 / 普通文本；没有值时返回空串（调用方据此丢弃该字段）。
     */
    private String fieldValueHtml(FormFieldBo field, MemberProfileExportBudget budget) {
        FormFieldTypeEnum type = FormFieldTypeEnum.getByCode(field.getParamType());
        if (type == null) {
            return formText(field.lineSeparatorAnswer());
        }
        switch (type) {
        case IMG_UPLOAD: 
        case MULTI_UPLOAD: 
        case HAND_SIGN: 
            return imageCells(field, budget);
        case FILE_UPLOAD: 
        case MULTI_FILE_UPLOAD: 
        case VIDEO: 
        case TEMPLATE_SIGN: 
            // 附件不下载内容，只列文件名，避免 PDF 变成附件包
            return fileNameCells(field);
        case FULL_INPUT: 
            return richText(field);
        case SUB_FORM: 
            return subFormHtml(field, budget);
        case DATE: 
            // 日期字段：终身会籍把 9999 年哨兵日期写进了会员表单答案，与概况口径一致显示「终身」，
            // 否则同一份 PDF 里概况写「终身」、入会申请表写 9999-12-29
            return formText(lifetimeAnswerText(field.lineSeparatorAnswer()));
        default: 
            return formText(field.lineSeparatorAnswer());
        }
    }

    /**
     * 表单日期答案的终身归一：9999 开头的日期是终身哨兵值，显示「终身」
     */
    private String lifetimeAnswerText(String value) {
        return isLifetimeDateText(StringUtils.trimToEmpty(value)) ? LIFETIME_TEXT : value;
    }

    /**
     * 图片字段：逐张内联，超预算的降级为文字说明；没有有效图片返回空串
     */
    private String imageCells(FormFieldBo field, MemberProfileExportBudget budget) {
        List<FormAnswerItem> items = field.getAnswerItems();
        if (CollUtil.isEmpty(items)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (FormAnswerItem item : items) {
            String url = StringUtils.trimToEmpty(item.getAnswer());
            // 前端把未填的图片字段存成 "-" 之类的占位符，不是地址，直接当没填
            if (!isHttpUrl(url)) {
                continue;
            }
            sb.append(imageHtml(url, "max-width:180px;max-height:180px;margin:2px 6px 2px 0;", budget));
        }
        return sb.toString();
    }

    /**
     * 文件字段：只取 URL 最后一段作为文件名；非地址占位符（"-" 等）当没填
     */
    private String fileNameCells(FormFieldBo field) {
        List<FormAnswerItem> items = field.getAnswerItems();
        if (CollUtil.isEmpty(items)) {
            return "";
        }
        List<String> names = new ArrayList<>();
        for (FormAnswerItem item : items) {
            String answer = StringUtils.trimToEmpty(item.getAnswer());
            if (!isHttpUrl(answer)) {
                continue;
            }
            names.add(esc(fileNameOf(answer)));
        }
        return names.isEmpty() ? "" : String.join("、", names);
    }

    /**
     * 富文本字段：PDF 里只展示**纯文本**。
     *
     * <p>两个坑要处理：① 富文本答案可能不是 HTML 本身，而是 COS 上的一个 .txt 地址
     * （前端编辑器保存时把正文上传成 {@code /fullInput/xxx.txt}），必须先取回正文；
     * ② 部分历史数据被多重转义过（反斜杠一堆），展示前先归一。</p>
     *
     * <p>转纯文本用 jsoup 的 {@code wholeText()}，而不是 {@code HtmlUtils.html2Text}：
     * 后者是正则去标签，实测会漏掉 script/style 内容、`&amp;nbsp;` 等实体不解码、段落与换行全被吃掉
     * （详见设计说明书 §11 的对照结果）。wholeText 会解码实体、按 br/段落保留换行，并剔除脚本样式。</p>
     */
    private String richText(FormFieldBo field) {
        String answer = field.getAnswer();
        String raw = normalizeEscapedText(resolveRichTextContent(answer));
        // 富文本未填时前端也可能存成 "-" 占位
        if (isPlaceholderAnswer(raw)) {
            return "";
        }
        // 正文地址没取回来时，别把地址当正文打进 PDF（就是之前单位简介打成一串 URL 的原因）
        if (isRichTextTxtUrlLike(raw)) {
            log.warn("会员信息表：富文本正文读取失败，已跳过 url={}", answer);
            return "<span class=\"note\">富文本内容读取失败</span>";
        }
        // 纯文本：实体已解码、br/段落保留为换行；再走 formText 做转义与换行处理
        return formText(Jsoup.parse(raw).body().wholeText());
    }

    /**
     * 富文本答案归一：txt 地址 → 正文；正文里又包一层 txt 地址的继续解（最多两层，防死循环）。
     */
    private String resolveRichTextContent(String answer) {
        if (StringUtils.isBlank(answer)) {
            return "";
        }
        String content = answer;
        for (int round = 0; round < 2; round++) {
            if (!isRichTextFileUrl(content)) {
                break;
            }
            content = downloadRichTextContent(content);
            if (StringUtils.isBlank(content)) {
                return "";
            }
        }
        // 老数据把地址包在 <p>/<a> 里，再抽一次 .txt 地址。
        // 注意：这里抽出来的地址同样要过可信校验——富文本答案是客户端原文入库的，
        // 不过校验就等于「表单里写个 URL 就能让服务端去请求任意地址」（SSRF）。
        if (content.contains("<") && content.contains(".txt")) {
            String innerUrl = extractTxtUrl(content);
            String trustedInnerUrl = normalizeTrustedUrl(innerUrl);
            if (StringUtils.isNotBlank(trustedInnerUrl) && !trustedInnerUrl.equals(answer)) {
                String innerContent = downloadRichTextContent(trustedInnerUrl);
                if (StringUtils.isNotBlank(innerContent)) {
                    return innerContent;
                }
            } else if (StringUtils.isNotBlank(innerUrl)) {
                log.warn("会员信息表：富文本正文里的地址不可信，已跳过 url={}", innerUrl);
            }
        }
        return content;
    }

    /**
     * 富文本正文地址：http(s) + /fullInput/ 目录 + .txt 结尾，且必须是可信存储地址（服务端会去下载）
     */
    private boolean isRichTextFileUrl(String value) {
        if (StringUtils.isBlank(value)) {
            return false;
        }
        return isRichTextTxtUrlLike(value) && StringUtils.isNotBlank(normalizeTrustedUrl(value.trim()));
    }

    /**
     * 只看形状：/fullInput/ 目录 + .txt 结尾（不校验域名，用于判断"这是一串正文地址"）
     */
    private boolean isRichTextTxtUrlLike(String value) {
        if (StringUtils.isBlank(value)) {
            return false;
        }
        String text = value.trim();
        return text.contains("/fullInput/") && text.toLowerCase(Locale.ROOT).endsWith(".txt");
    }

    /**
     * 归一成可信存储地址：原始地址可信就原样返回；含未转义中文时转义一次再校验。
     * <p>不可信（外部域名、非 https、非本桶路径）一律返回空串——图片、附件、富文本正文都只从这里取地址。
     * 跨租户（别家协会对象）的归属校验属已知问题，由既有统一任务处理，这里不重复实现。</p>
     */
    private String normalizeTrustedUrl(String url) {
        String candidate = StringUtils.trimToEmpty(url);
        if (StringUtils.isBlank(candidate)) {
            return "";
        }
        if (XhyStorageUrlUtils.isTrustedStorageUrl(candidate)) {
            return candidate;
        }
        String encoded = encodeNonAscii(candidate);
        return XhyStorageUrlUtils.isTrustedStorageUrl(encoded) ? encoded : "";
    }

    private String downloadRichTextContent(String url) {
        try {
            // 正文只是个 .txt，正常几十 KB；给个上限防止被超大文件拖死（超限按读取失败处理）
            long contentLength = cosClientUtils.getCosObjectContentLength(url);
            if (contentLength > MAX_RICH_TEXT_BYTES) {
                log.warn("会员信息表：富文本正文超过 {}KB，已跳过 url={}", MAX_RICH_TEXT_BYTES / 1024, url);
                return "";
            }
            byte[] bytes = cosClientUtils.getFileBytesFromUrl(url, MAX_RICH_TEXT_BYTES);
            if (bytes == null || bytes.length == 0 || bytes.length > MAX_RICH_TEXT_BYTES) {
                return "";
            }
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.warn("会员信息表：读取富文本正文失败 url={}", url, e);
            return "";
        }
    }

    /**
     * 从正文里抓第一个 http(s) 的 .txt 地址
     */
    private String extractTxtUrl(String content) {
        Matcher matcher = TXT_URL_PATTERN.matcher(content);
        return matcher.find() ? matcher.group() : "";
    }

    /**
     * 子表单：每条记录一小段「第 N 条」+ 键值表；没有子表单答案返回空串
     */
    private String subFormHtml(FormFieldBo field, MemberProfileExportBudget budget) {
        List<PageFieldBo> rows = field.getSubFieldAnswers();
        if (CollUtil.isEmpty(rows)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int index = 0;
        for (PageFieldBo row : rows) {
            String rowHtml = renderFields(row, budget);
            if (StringUtils.isBlank(rowHtml)) {
                continue;
            }
            index++;
            if (rows.size() > 1) {
                sb.append("<div class=\"note\">第 ").append(index).append(" 条</div>");
            }
            sb.append(rowHtml);
        }
        return sb.toString();
    }

    // ==================== HTML 工具 ====================
    /**
     * 一个区块：标题 + 内容；**内容为空就整块不输出**（没有数据的模块连标题一起省掉，不占版面）。
     *
     * @param keepTogether 是否整块避让分页（第 1 块基础信息可能超过一页，传 false）
     */
    private void renderSection(StringBuilder html, String title, String titleSuffix, String body, boolean keepTogether) {
        if (StringUtils.isBlank(body)) {
            return;
        }
        html.append("<div class=\"sec").append(keepTogether ? " sec-keep" : "").append("\">").append("<div class=\"sec-t\">").append(esc(title));
        if (StringUtils.isNotBlank(titleSuffix)) {
            html.append("<span class=\"sec-s\">").append(esc(titleSuffix)).append("</span>");
        }
        html.append("</div>");
        html.append(body);
        html.append("</div>");
    }

    /**
     * 普通表格；单元格内容由调用方给已转义/已渲染好的 HTML
     */
    private String table(String[] headers, List<String[]> rows) {
        return table(headers, null, rows);
    }

    /**
     * 带列宽的表格：widths 与 headers 等长，按百分比写到 th 的 style 上。
     * 为什么不用 colgroup：openhtmltopdf 1.0.10 对 colgroup 支持不稳，本文件已有
     * 「table.kv th{width:18%}」给 th 定宽的先例，这里沿用同一路子。
     */
    private String table(String[] headers, String[] widths, List<String[]> rows) {
        StringBuilder sb = new StringBuilder("<table><thead><tr>");
        for (int i = 0; i < headers.length; i++) {
            sb.append("<th");
            if (widths != null && i < widths.length && StringUtils.isNotBlank(widths[i])) {
                // 宽度目前都是常量，仍统一转义：将来若改成可配置，防止从属性位置注入
                sb.append(" style=\"width:").append(esc(widths[i])).append("\"");
            }
            sb.append(">").append(esc(headers[i])).append("</th>");
        }
        sb.append("</tr></thead><tbody>");
        for (String[] row : rows) {
            sb.append("<tr>");
            for (String cell : row) {
                sb.append("<td>").append(StringUtils.isBlank(cell) ? "—" : cell).append("</td>");
            }
            sb.append("</tr>");
        }
        return sb.append("</tbody></table>").toString();
    }

    /**
     * 概况用的多列 label/value 表；columns 为每行放几列（label+value 算一列）
     */
    private String kvTable(List<String[]> pairs, int columns) {
        StringBuilder sb = new StringBuilder("<table class=\"kv\"><tbody>");
        int perRow = Math.max(1, columns / 2);
        for (int i = 0; i < pairs.size(); i += perRow) {
            sb.append("<tr>");
            String[] first = pairs.get(i);
            boolean hasSecond = i + 1 < pairs.size();
            sb.append("<th>").append(esc(first[0])).append("</th>");
            // 只有一项时值跨满剩余列，不补空白格（否则会打出一个个空框）
            sb.append(hasSecond ? "<td>" : "<td colspan=\"3\">").append(first[1]).append("</td>");
            if (hasSecond) {
                String[] second = pairs.get(i + 1);
                sb.append("<th>").append(esc(second[0])).append("</th><td>").append(second[1]).append("</td>");
            }
            sb.append("</tr>");
        }
        return sb.append("</tbody></table>").toString();
    }

    /**
     * 整份文档外壳：页面尺寸、中文字体、表格样式、分页规则都写在这里
     */
    private String wrapHtml(String bodyHtml) {
        return 
        // @page 的上下留白对每一页都生效（body padding 只管第一页顶部，多页时后几页会顶到纸边）；
        // 下留白留 40px 供 @bottom-center 的页码落在页边距里
        // 注意：openhtmltopdf 1.0.10 不认 word-break / overflow-wrap（会打 unrecognized 警告并忽略），
        // 长串断行要用它支持的 word-wrap:break-word
        // 表单键值表：一行两个字段（label 18% + value 32%），标签底色比表头更淡
        // 区块尽量整块排版：放得下就跟上一块排，放不下才整块换页（第 1 块不加，它可能超过一页）
        // 区块标题/小节标题后面必须有内容，别让标题单独落在页尾
        // 修改记录里的字段明细：比正文小一号、颜色浅一点，与上方概述区分
        "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"/><style>" + "@page{margin:36px 36px 44px 36px;@bottom-center{content:counter(page);font-size:11px;color:#999;}}" + "body{font-family:\'xhy-simfang\',\'宋体\',\'微软雅黑\',sans-serif;font-size:15px;line-height:1.75;" + "color:#1f1f1f;margin:0;padding:0;}" + ".hd-assoc{text-align:center;font-size:15px;color:#4a4a4a;}" + "h1{text-align:center;font-size:24px;letter-spacing:4px;margin:8px 0 6px;color:#17293b;}" + ".hd-time{text-align:right;font-size:12px;color:#8a8a8a;}" + ".hd-line{border-top:2px solid #3f6b95;margin:8px 0 14px;}" + "table{width:100%;border-collapse:collapse;margin:3px 0 10px;}" + "th,td{border:1px solid #d0d0d0;padding:6px 10px;font-size:14px;line-height:1.6;vertical-align:top;word-wrap:break-word;}" + "th{background:#f1f5f9;text-align:left;font-weight:bold;color:#1f2d3a;}" + "table.kv th{width:18%;background:#f7f9fb;}" + "tr{page-break-inside:avoid;}" + ".sec{margin-top:18px;}" + ".sec-keep{page-break-inside:avoid;}" + ".sec-t{font-size:16px;font-weight:bold;padding:7px 10px;border-left:4px solid #3f6b95;" + "background:#eef3f8;color:#17293b;page-break-after:avoid;}" + ".sec-s{font-size:13.5px;font-weight:normal;color:#5a7288;margin-left:8px;}" + ".sub-t{font-size:14px;font-weight:bold;margin:11px 0 4px;color:#2b455c;page-break-after:avoid;}" + ".empty{color:#9a9a9a;padding:6px 0;font-size:14px;}" + ".note{color:#7a7a7a;font-size:13px;margin:3px 0;}" + ".chg{font-size:13px;color:#4a4a4a;margin-top:2px;}" + ".cert{text-align:center;margin-top:8px;}" + "img{max-width:100%;}" + "</style></head><body>" + bodyHtml + "</body></html>";
    }

    /**
     * 文本转义：所有落进 HTML 的用户数据都必须走这里
     */
    private String esc(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    /**
     * 列表表格的文本单元格：空值给「—」占位（列对齐需要）
     */
    private String text(String value) {
        return multiLineText(value);
    }

    private String multiLineText(String value) {
        if (StringUtils.isBlank(value)) {
            return "—";
        }
        return esc(normalizeEscapedText(value)).replace("\r\n", "\n").replace("\n", "<br/>");
    }

    /**
     * 表单字段值：空值/占位符返回空串（调用方据此整条丢弃该字段）
     */
    private String formText(String value) {
        String normalized = normalizeEscapedText(value);
        if (isPlaceholderAnswer(normalized)) {
            return "";
        }
        return esc(normalized).replace("\r\n", "\n").replace("\n", "<br/>");
    }

    /**
     * 历史数据里存在被多重转义的正文（例如反斜杠 + u001E 这种转义、以及层层叠加成 8~16 个反斜杠的换行），
     * 直接打印出来就是一串反斜杠和 u001E。这里反复反转义到稳定，再清掉不可见控制字符。
     *
     * <p>只在「看起来被转义过」时处理，避免把正常含反斜杠的文本（如 UNC 路径 server 共享）改坏。</p>
     */
    private String normalizeEscapedText(String value) {
        if (StringUtils.isBlank(value) || !looksEscapedText(value)) {
            return value;
        }
        String current = value;
        // 每轮反转义会把反斜杠减半，16 层大约 5 轮收敛；兜底 6 轮
        for (int round = 0; round < 6; round++) {
            String next;
            try {
                next = StringEscapeUtils.unescapeJava(current);
            } catch (Exception e) {
                // 含非法转义时放弃本轮，保留已有结果
                break;
            }
            if (StringUtils.equals(next, current)) {
                break;
            }
            current = next;
        }
        StringBuilder sb = new StringBuilder(current.length());
        for (int i = 0; i < current.length(); i++) {
            char c = current.charAt(i);
            // 控制字符（U+0000~U+001F）除换行/制表外都去掉，否则 PDF 里会画成方块
            if (c == '\n' || c == '\r' || c == '\t' || c >= 32) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * 是否像被转义过：出现「反斜杠 + u + 4 位十六进制」的转义，或出现 4 个以上连续反斜杠。
     * <p>刻意不用字符串里写反斜杠 u，否则 Java 源码的 Unicode 转义预处理会直接报错。</p>
     */
    private boolean looksEscapedText(String value) {
        int backslashRun = 0;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\') {
                backslashRun++;
                // 反斜杠 + u + 4 位十六进制 = 被转义过的 Unicode 字符
                if (i + 5 < value.length() && (value.charAt(i + 1) == 'u' || value.charAt(i + 1) == 'U') && isHex(value.substring(i + 2, i + 6))) {
                    return true;
                }
                continue;
            }
            if (backslashRun >= 4) {
                return true;
            }
            backslashRun = 0;
        }
        return backslashRun >= 4;
    }

    private boolean isHex(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.digit(text.charAt(i), 16) < 0) {
                return false;
            }
        }
        return text.length() == 4;
    }

    /**
     * 表单答案是不是「没填」：空、或前端/历史数据写进去的占位符。
     * <p>库里未填的固定字段会存成 {@code "-"}、{@code "--"}、{@code "/"}、{@code N/A}、{@code 0000-00-00} 这类值，
     * 不认出来就会打印成一整行"看着有值、其实没值"的字段（图片字段还会打出「图片未导出」）。</p>
     */
    private boolean isPlaceholderAnswer(String value) {
        String text = StringUtils.trimToEmpty(value);
        if (text.isEmpty()) {
            return true;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        return "-".equals(text) || "--".equals(text) || "—".equals(text) || "——".equals(text) || "/".equals(text) || "／".equals(text) || "n/a".equals(lower) || "null".equals(lower) || "undefined".equals(lower) || "0000-00-00".equals(text) || text.startsWith("0000-00-00 00:00:00");
    }

    /**
     * 是否是 http(s) 地址：图片/文件类答案必须是地址，其余一律按占位符处理
     */
    private boolean isHttpUrl(String value) {
        return value != null && (value.startsWith("http://") || value.startsWith("https://"));
    }

    /**
     * 图片转内联 data URI；不受信任的地址、读取失败、预算不足都返回 null 由调用方降级
     */
    private String imageDataUri(String url, MemberProfileExportBudget budget) {
        if (StringUtils.isBlank(url)) {
            return null;
        }
        // 老数据里文件名可能带未转义的中文，normalizeTrustedUrl 会先转义再校验一次
        String candidate = normalizeTrustedUrl(url);
        if (StringUtils.isBlank(candidate)) {
            log.warn("会员信息表：图片地址不是可信存储地址，已跳过 url={}", url);
            return null;
        }
        try {
            // 带大小上限读：超限直接不读，避免把大对象整份拉进堆；读不到返回空由调用方降级
            byte[] bytes = cosClientUtils.getFileBytesFromUrl(candidate, MAX_RAW_IMAGE_BYTES);
            if (bytes == null || bytes.length == 0 || bytes.length > MAX_RAW_IMAGE_BYTES) {
                return null;
            }
            // 先降采样再算预算：手机原图动辄 3MB，直接内联会把 PDF 撑到几十 MB
            byte[] optimized = compressForPdf(bytes);
            if (optimized == null) {
                // 像素超限/解码失败：PDF 里显示占位，同时记进导出说明（否则用户只看到「图片未导出」）
                budget.markImageSkipped();
                return null;
            }
            if (optimized.length > MAX_IMAGE_BYTES) {
                budget.markImageSkipped();
                return null;
            }
            if (!budget.reserveImage(optimized.length)) {
                return null;
            }
            return toDataUri(optimized);
        } catch (Exception e) {
            log.warn("会员信息表：图片内联失败 url={}", url, e);
            return null;
        }
    }

    /**
     * 图片降采样：宽度超过 {@value #MAX_IMAGE_WIDTH_PX}px 的等比缩小，再按 JPEG 重编码；
     * 小图或压完反而更大的保留原图。读不出的格式（如 webp）原样返回，交给后续转换逻辑。
     *
     * <p><b>解码前先用图片头读宽高</b>：只看字节大小拦不住「压缩后很小、像素极大」的图，
     * 整幅解码会申请数 GB 栅格，抛的是 OutOfMemoryError，上下层都 catch 不到，会带走整个导出线程。</p>
     *
     * @return null 表示这张图不能进 PDF（像素超限/无法解码），由调用方降级并记数
     */
    private byte[] compressForPdf(byte[] bytes) {
        int[] dimension = readImageDimension(bytes);
        if (dimension == null) {
            // 读不出头信息（webp 等交给后续 toDataUri 转换），不做像素判断
            return bytes;
        }
        long pixels = (long) dimension[0] * dimension[1];
        if (pixels > MAX_IMAGE_PIXELS) {
            log.warn("会员信息表：图片像素超限 {}x{}，已跳过", dimension[0], dimension[1]);
            return null;
        }
        try {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(bytes));
            if (source == null || source.getWidth() <= 0 || source.getHeight() <= 0) {
                return bytes;
            }
            int width = source.getWidth();
            int height = source.getHeight();
            int targetWidth = Math.min(width, MAX_IMAGE_WIDTH_PX);
            // 已经又小又轻就不折腾，避免无损图重编码反而变大
            if (targetWidth == width && bytes.length <= 300L * 1024) {
                return bytes;
            }
            int targetHeight = Math.max(1, (int) Math.round(height * (targetWidth / (double) width)));
            BufferedImage scaled = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = scaled.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                // 透明背景（PNG 图标/logo）先铺白，否则转 JPEG 后透明区会变黑
                graphics.setColor(Color.WHITE);
                graphics.fillRect(0, 0, targetWidth, targetHeight);
                graphics.drawImage(source, 0, 0, targetWidth, targetHeight, null);
            } finally {
                graphics.dispose();
            }
            byte[] jpeg = writeJpeg(scaled);
            return jpeg != null && jpeg.length < bytes.length ? jpeg : bytes;
        } catch (Exception e) {
            log.warn("会员信息表：图片降采样失败，按原图内联", e);
            return bytes;
        }
    }

    /**
     * 只读图片头拿宽高（不解码像素）；读不出返回 null（如 webp），由调用方按原逻辑处理。
     */
    private int[] readImageDimension(byte[] bytes) {
        try (javax.imageio.stream.ImageInputStream inputStream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (inputStream == null) {
                return null;
            }
            java.util.Iterator<javax.imageio.ImageReader> readers = ImageIO.getImageReaders(inputStream);
            if (!readers.hasNext()) {
                return null;
            }
            javax.imageio.ImageReader reader = readers.next();
            try {
                reader.setInput(inputStream, true, true);
                return new int[] {reader.getWidth(0), reader.getHeight(0)};
            } finally {
                reader.dispose();
            }
        } catch (Exception e) {
            log.warn("会员信息表：读取图片尺寸失败，按原图处理", e);
            return null;
        }
    }

    /**
     * 按固定质量写 JPEG
     */
    private byte[] writeJpeg(BufferedImage image) {
        ImageWriter writer = null;
        try (
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageOutputStream imageOutput = ImageIO.createImageOutputStream(output)) {
            writer = ImageIO.getImageWritersByFormatName("jpeg").next();
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(JPEG_QUALITY);
            writer.setOutput(imageOutput);
            writer.write(null, new IIOImage(image, null, null), param);
            return output.toByteArray();
        } catch (Exception e) {
            log.warn("会员信息表：图片转 JPEG 失败", e);
            return null;
        } finally {
            if (writer != null) {
                writer.dispose();
            }
        }
    }

    /**
     * 把 URL 里的非 ASCII 字符（未转义的中文文件名）转成百分号编码；空格转 %20。
     */
    private String encodeNonAscii(String url) {
        StringBuilder sb = new StringBuilder(url.length() + 16);
        for (char c : url.toCharArray()) {
            if (c == ' ') {
                sb.append("%20");
            } else if (c > 127) {
                try {
                    sb.append(java.net.URLEncoder.encode(String.valueOf(c), "UTF-8"));
                } catch (Exception e) {
                    sb.append(c);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * 图片单元格：内联成功出图，失败给文字说明（不整份失败）
     */
    private String imageHtml(String url, String style, MemberProfileExportBudget budget) {
        String dataUri = imageDataUri(url, budget);
        if (StringUtils.isBlank(dataUri)) {
            return "<span class=\"note\">图片未导出</span>";
        }
        return "<img style=\"" + style + "\" src=\"" + dataUri + "\"/>";
    }

    private String toDataUri(byte[] bytes) {
        String ext = StringUtils.defaultString(Base64FileUtils.getExtByFileHeader(bytes)).toLowerCase(Locale.ROOT);
        if (".webp".equals(ext)) {
            // openhtmltopdf 对 webp 支持不稳，统一转 jpg
            try {
                bytes = WebpUtil.webp2Jpg(bytes, "jpg");
                ext = ".jpg";
            } catch (Exception e) {
                log.warn("会员信息表：webp 图片转 jpg 失败", e);
            }
        }
        String mime = (".jpg".equals(ext) || ".jpeg".equals(ext)) ? "image/jpeg" : (".gif".equals(ext) ? "image/gif" : "image/png");
        return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(bytes);
    }

    // ==================== 取值辅助 ====================
    private String memberTypeName(Integer memberType) {
        if (Objects.equals(memberType, MemberTypeEnum.COMPANY.getMemberType())) {
            return "单位会员";
        }
        if (Objects.equals(memberType, MemberTypeEnum.PERSONAL.getMemberType())) {
            return "个人会员";
        }
        return memberType == null ? "" : "会员类型" + memberType;
    }

    private String resolveBranchName(Integer shId, Integer branchId) {
        if (branchId == null || branchId <= 0) {
            return "总会";
        }
        try {
            Map<Integer, String> branchMap = memberBranchQueryService.getBranchMap(shId, false);
            return branchMap == null ? "" : StringUtils.defaultString(branchMap.get(branchId));
        } catch (Exception e) {
            log.warn("会员信息表：取分会名称失败 shId={} branchId={}", shId, branchId, e);
            return "";
        }
    }

    private String joinTagNames(Integer shId, Long memberId) {
        try {
            List<XhyTagSubject> tags = tagService.getTagInfos(memberId, 1);
            if (CollUtil.isEmpty(tags)) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            for (XhyTagSubject tag : tags) {
                if (StringUtils.isBlank(tag.getTagName())) {
                    continue;
                }
                if (sb.length() > 0) {
                    sb.append("、");
                }
                sb.append(tag.getTagName());
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("会员信息表：取标签失败 shId={} memberId={}", shId, memberId, e);
            return "";
        }
    }

    /**
     * 在表单答案里按 fieldProperty 找第一个答案
     */
    private String findFieldAnswer(List<FormFieldBo> fields, String fieldProperty) {
        if (CollUtil.isEmpty(fields)) {
            return null;
        }
        for (FormFieldBo field : fields) {
            if (!fieldProperty.equals(field.getFieldProperty())) {
                continue;
            }
            for (FormAnswerItem item : field.getAnswerItems()) {
                if (StringUtils.isNotBlank(item.getAnswer())) {
                    return item.getAnswer();
                }
            }
        }
        return null;
    }

    /**
     * 缴费结束时间：9999 年表示终身
     */
    private String endTimeText(Date endTime) {
        if (endTime == null) {
            return "—";
        }
        return yearOf(endTime) >= LIFETIME_YEAR ? LIFETIME_TEXT : new SimpleDateFormat("yyyy-MM-dd").format(endTime);
    }

    /**
     * 缴费年度：终身会籍显示「终身」，否则优先「N 年套餐」的年份，其次购买年数
     */
    private String feeYearText(ZpMemShipNotifyList item) {
        // 终身会籍的 pay_years 是按 9999 年截止日倒算出来的虚数（线上出现过 7978 年），不能照原值展示。
        // 判据与会员缴费页一致（先看套餐类型 LIFETIME，再看 9999 日期）；比缴费统计 SQL 宽——那个只认
        // 9999-12-29/30，库内另有 18 条 9999-12-31 的记录，本处按年份判断一并覆盖
        boolean lifetime = MemberFeePriceConfig.TERM_TYPE_LIFETIME.equals(item.getMemberFeeTermType()) || (item.getEndTime() != null && yearOf(item.getEndTime()) >= LIFETIME_YEAR);
        if (lifetime) {
            return LIFETIME_TEXT;
        }
        if (item.getMemberFeePayYear() != null && item.getMemberFeePayYear() > 0) {
            return item.getMemberFeePayYear() + "年";
        }
        if (item.getPayYears() != null && item.getPayYears() > 0) {
            return item.getPayYears() + "年";
        }
        return "";
    }

    /**
     * 取日期年份：统一在此识别 9999 年终身哨兵值，避免各处重复解析
     */
    private int yearOf(Date date) {
        return Integer.parseInt(new SimpleDateFormat("yyyy").format(date));
    }

    private String money(BigDecimal amount) {
        return amount == null ? "—" : amount.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private String trimPoint(Float point) {
        if (point == null) {
            return "0";
        }
        BigDecimal value = new BigDecimal(String.valueOf(point)).stripTrailingZeros();
        return value.toPlainString();
    }

    private String date(Date date) {
        return date == null ? "—" : new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    private String dateTime(Date date) {
        return date == null ? "—" : new SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
    }

    private String decode(String value) {
        try {
            return java.net.URLDecoder.decode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }


    /**
     * 表单里一个「字段名 + 值」单元格；wide 表示内容太长或结构化，需要独占整行。
     */
    private static class FieldCell {
        private final String label;
        private final String value;
        private final boolean wide;

        private FieldCell(String label, String value, boolean wide) {
            this.label = label;
            this.value = value;
            this.wide = wide;
        }
    }


    /**
     * 需要随 PDF 一起打包的文件：字段名（用作 zip 内目录）+ 文件名 + COS 地址。
     */
    public static class ProfileAttachment {
        private final String fieldName;
        private final String fileName;
        private final String url;

        public ProfileAttachment(String fieldName, String fileName, String url) {
            this.fieldName = fieldName;
            this.fileName = fileName;
            this.url = url;
        }

        public String getFieldName() {
            return fieldName;
        }

        public String getFileName() {
            return fileName;
        }

        public String getUrl() {
            return url;
        }
    }


    /**
     * 构建结果：文件名需要会员名称/编号，HTML 交给渲染器。
     */
    public static class MemberProfileDocument {
        private final String memberName;
        private final String memberNo;
        private String html;
        /** 需要随 PDF 一起打包的文件字段 */
        private List<ProfileAttachment> attachments = new ArrayList<>();

        public MemberProfileDocument(String memberName, String memberNo) {
            this.memberName = memberName;
            this.memberNo = memberNo;
        }

        public String getMemberName() {
            return memberName;
        }

        public String getMemberNo() {
            return memberNo;
        }

        public String getHtml() {
            return html;
        }

        public void setHtml(String html) {
            this.html = html;
        }

        public List<ProfileAttachment> getAttachments() {
            return attachments;
        }

        public void setAttachments(List<ProfileAttachment> attachments) {
            this.attachments = attachments == null ? new ArrayList<>() : attachments;
        }
    }
}
