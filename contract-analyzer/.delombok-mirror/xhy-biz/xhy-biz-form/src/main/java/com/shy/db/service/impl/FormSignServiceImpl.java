package com.shy.db.service.impl;

import com.shy.common.dto.FormSignComposeDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.Base64FileUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.HtmlPdfUtils;
import com.shy.common.util.WebpUtil;
import com.shy.common.util.XhyStorageUrlUtils;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.FormService;
import com.shy.db.service.FormSignService;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 模板签署实现：模板只存在字段配置里，签名后即时合成 PDF；不落签署记录表。
 */
@Service
public class FormSignServiceImpl implements FormSignService {

    /** A4 宽度（96dpi），与劳务合同 PDF 的页面宽度口径一致 */
    private static final float PAGE_WIDTH_PX = 794F;
    /** 至少按一页 A4 高度输出，短模板不留空白页 */
    private static final float MIN_PAGE_HEIGHT_PX = 1123F;
    /** 高度测量上限，防异常模板撑爆 PDF */
    private static final float MAX_PAGE_HEIGHT_PX = 20000F;
    /** 单张图片 10MB、模板图片合计 30MB，避免 COS 读取和 PDF 渲染过慢 */
    private static final long MAX_IMAGE_BYTES = 10L * 1024 * 1024;
    private static final long MAX_TOTAL_IMAGE_BYTES = 30L * 1024 * 1024;
    /** 模板 HTML 原文上限 2MB */
    private static final int MAX_TEMPLATE_BYTES = 2 * 1024 * 1024;

    /** 模板里的签名区约定：必须且只能有一个 */
    private static final String SIGNATURE_SELECTOR = "img[data-xhy-signature=signer]";
    /** 预览时用可见文案替换签名区图片，避免模板占位图 404 */
    private static final String PREVIEW_SIGN_TOKEN = "【签名区】";
    private static final Pattern UNSAFE_STYLE_PATTERN = Pattern.compile(
            "(?i)(expression\\s*\\(|javascript\\s*:|vbscript\\s*:|behavior\\s*:|-moz-binding|@import|url\\s*\\()");

    @Resource
    private FormService formService;
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    public String getSignTemplate(Integer shId, Long fieldId) {
        XhyFormField field = loadSignField(shId, fieldId);
        return replaceSignerForPreview(readSanitizedTemplate(field));
    }

    @Override
    public String composeSign(FormSignComposeDto dto, Integer shId, Long userId) {
        AssertUtils.error(dto == null || dto.getFormId() == null || dto.getFieldId() == null, "参数错误");
        XhyFormField field = loadSignField(shId, dto.getFieldId());
        AssertUtils.error(!Objects.equals(field.getFormId(), dto.getFormId()), "字段不属于该表单");

        String signatureUrl = StringUtils.trimToEmpty(dto.getSignatureUrl());
        AssertUtils.error(!isOwnedSignatureUrl(signatureUrl, shId, userId), "签名文件无效");

        Document fragment = Jsoup.parseBodyFragment(readSanitizedTemplate(field));
        fragment.outputSettings().prettyPrint(false);
        Elements signers = fragment.select(SIGNATURE_SELECTOR);
        // 签名区缺失或重复都说明模板配置有问题，合成前直接拦住
        AssertUtils.error(signers.size() != 1, "承诺书模板签名区配置错误");

        long[] totalImageBytes = {0L};
        signers.first().attr("src", toDataUri(signatureUrl, totalImageBytes));
        signers.first().attr("style", "max-width: 220px; max-height: 90px;");
        embedTemplateImages(fragment, totalImageBytes);

        // 模板片段本身没有字体声明，PDF 渲染器默认字体不含中文会显示成 #，统一兜底中文字体
        Document document = Jsoup.parse(buildPdfHtml(fragment.body().html()));
        document.outputSettings().prettyPrint(false);

        float height = HtmlPdfUtils.measureSimpleDocumentHeight(document, PAGE_WIDTH_PX, MAX_PAGE_HEIGHT_PX);
        byte[] pdfBytes = HtmlPdfUtils.renderSimple(document, PAGE_WIDTH_PX, Math.max(MIN_PAGE_HEIGHT_PX, height));
        AssertUtils.error(pdfBytes == null || pdfBytes.length == 0, "承诺书生成失败，请重试");
        String pdfUrl = cosClientUtils.uploadFile(pdfBytes, shId, CosFilePathEnum.PDF, FileSuffixEnum.PDF);
        AssertUtils.error(StringUtils.isBlank(pdfUrl), "承诺书生成失败，请重试");
        return pdfUrl;
    }

    /**
     * 包一层带中文字体的完整 HTML：openhtmltopdf 的默认字体不含中文字形，
     * 不声明字体时中文会渲染成 #，这里统一使用已经注册的宋体/微软雅黑别名。
     */
    private String buildPdfHtml(String bodyHtml) {
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"/>"
                + "<style>"
                + "body{font-family:'xhy-simfang','宋体','微软雅黑',sans-serif;"
                + "font-size:14px;line-height:1.8;margin:0;padding:0;}"
                + "h1,h2,h3,h4,h5,h6{font-weight:bold;}"
                + "img{max-width:100%;}"
                + "table{border-collapse:collapse;}"
                + "td,th{padding:4px;}"
                + "</style></head><body>"
                + bodyHtml
                + "</body></html>";
    }

    /**
     * 预览用：把签名区图片换成「【签名区】」文案，编辑器/填写页能看到位置，且不会因为占位图失效显示破图。
     * 合成 PDF 走的是原始模板，不受这里影响。
     */
    private String replaceSignerForPreview(String html) {
        Document document = Jsoup.parseBodyFragment(html);
        document.outputSettings().prettyPrint(false);
        for (Element image : document.select(SIGNATURE_SELECTOR)) {
            Element token = new Element("span");
            token.attr("style", "display: inline-block; min-width: 160px; border-bottom: 1px solid #333333; text-align: center;");
            token.text(PREVIEW_SIGN_TOKEN);
            image.replaceWith(token);
        }
        return document.body().html();
    }

    /**
     * 读取模板 HTML 并做白名单过滤（不做缓存，每次按字段当前配置读取）。
     */
    private String readSanitizedTemplate(XhyFormField field) {
        String templateUrl = field.getFormParamLimit() == null ? null : field.getFormParamLimit().getSignTemplateUrl();
        AssertUtils.error(StringUtils.isBlank(templateUrl), "请先配置承诺书模板");
        AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(templateUrl), "承诺书模板加载失败，请联系管理员");

        byte[] bytes = cosClientUtils.getFileBytesFromUrl(templateUrl);
        AssertUtils.error(bytes == null || bytes.length == 0 || bytes.length > MAX_TEMPLATE_BYTES,
                "承诺书模板加载失败，请联系管理员");
        return sanitize(new String(bytes, StandardCharsets.UTF_8));
    }

    private XhyFormField loadSignField(Integer shId, Long fieldId) {
        AssertUtils.error(shId == null || fieldId == null, "参数错误");
        XhyFormField field = formService.getFieldById(fieldId, shId);
        AssertUtils.error(field == null, "字段不存在");
        AssertUtils.error(!FormFieldTypeEnum.TEMPLATE_SIGN.getCode().equals(field.getParamType()), "字段不是模板签署");
        return field;
    }

    /**
     * 签名图必须属于当前用户：upload 目录规则为 shy/{shId}/sign/{userId}/ 或小程序签名页的
     * shy/{shId}/activity/{userId}/，两条路径都要求带当前用户目录。
     */
    private boolean isOwnedSignatureUrl(String url, Integer shId, Long userId) {
        if (!XhyStorageUrlUtils.isTrustedStorageUrl(url) || shId == null || userId == null) {
            return false;
        }
        try {
            String path = StringUtils.defaultString(java.net.URI.create(url).getPath());
            return path.contains("/shy/" + shId + "/sign/" + userId + "/")
                    || path.contains("/shy/" + shId + "/activity/" + userId + "/");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 模板图片转 data URI：PDF 渲染器不联网取图，远程图会丢。
     */
    private void embedTemplateImages(Document document, long[] totalImageBytes) {
        for (Element image : document.select("img[src]")) {
            String src = image.attr("src");
            if (StringUtils.isBlank(src) || src.startsWith("data:")) {
                continue;
            }
            AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(src), "承诺书模板图片地址无效");
            image.attr("src", toDataUri(src, totalImageBytes));
        }
    }

    private String toDataUri(String url, long[] totalImageBytes) {
        byte[] bytes = cosClientUtils.getFileBytesFromUrl(url);
        AssertUtils.error(bytes == null || bytes.length == 0, "承诺书图片读取失败");
        AssertUtils.error(bytes.length > MAX_IMAGE_BYTES, "承诺书单张图片不能超过10MB");
        totalImageBytes[0] += bytes.length;
        AssertUtils.error(totalImageBytes[0] > MAX_TOTAL_IMAGE_BYTES, "承诺书图片合计不能超过30MB");

        String ext = StringUtils.defaultString(Base64FileUtils.getExtByFileHeader(bytes)).toLowerCase(Locale.ROOT);
        // openhtmltopdf 对 webp 支持不稳，统一转 jpg
        if (".webp".equals(ext)) {
            bytes = WebpUtil.webp2Jpg(bytes, "jpg");
            ext = ".jpg";
        }
        return "data:" + imageMimeType(ext) + ";base64," + Base64.getEncoder().encodeToString(bytes);
    }

    private String imageMimeType(String ext) {
        if (".jpg".equals(ext) || ".jpeg".equals(ext)) {
            return "image/jpeg";
        }
        if (".gif".equals(ext)) {
            return "image/gif";
        }
        return "image/png";
    }

    /**
     * Jsoup 白名单过滤：模板由富文本编辑器产出，只保留排版标签与安全样式。
     */
    private String sanitize(String html) {
        if (StringUtils.isBlank(html)) {
            return "";
        }
        Safelist safelist = Safelist.none()
                .addTags("a", "article", "b", "blockquote", "br", "caption", "col", "colgroup",
                        "div", "em", "font", "h1", "h2", "h3", "h4", "h5", "h6", "header", "hr",
                        "i", "img", "li", "ol", "p", "section", "span", "strong", "sub", "sup",
                        "table", "tbody", "td", "tfoot", "th", "thead", "tr", "u", "ul")
                .addAttributes(":all", "align", "class", "data-id", "data-ratio", "data-role", "data-tools",
                        "data-w", "data-width", "data-xhy-signature", "dir", "id", "label", "style", "title")
                .addAttributes("a", "download", "href", "target")
                .addAttributes("col", "span", "width")
                .addAttributes("img", "alt", "height", "src", "width")
                .addAttributes("ol", "start", "type")
                .addAttributes("table", "border", "cellpadding", "cellspacing", "height", "width")
                .addAttributes("td", "colspan", "height", "rowspan", "valign", "width")
                .addAttributes("th", "colspan", "height", "rowspan", "valign", "width")
                .addAttributes("ul", "type")
                .addProtocols("a", "href", "http", "https", "mailto", "tel")
                .addProtocols("img", "src", "http", "https");

        String cleaned = Jsoup.clean(html, "", safelist, new Document.OutputSettings().prettyPrint(false));
        Document document = Jsoup.parseBodyFragment(cleaned);
        document.outputSettings().prettyPrint(false);
        for (Element element : document.getAllElements()) {
            if (element.hasAttr("style") && UNSAFE_STYLE_PATTERN.matcher(element.attr("style")).find()) {
                element.removeAttr("style");
            }
        }
        return document.body().html();
    }
}
