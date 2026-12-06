package com.shy.common.util;

import cn.hutool.http.HttpRequest;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * 富文本 HTML 工具：按图片体积做保护（导出 Word 等场景避免 OOM）。
 */
public final class RichTextHtmlUtils {

    private static final Logger log = LoggerFactory.getLogger(RichTextHtmlUtils.class);

    private static final long MIB = 1024L * 1024L;

    /** 富文本内全部图片合计超过该大小时，移除所有图片（默认 500MB） */
    public static final long DEFAULT_FULL_INPUT_IMAGE_TOTAL_MAX_BYTES = 200L * MIB;

    private RichTextHtmlUtils() {
    }

    /**
     * 将富文本中本桶 COS 图片地址统一替换为「不受限」访问域名（{@link COSClientUtils#dealExportAddress}），
     * 便于 poi-tl HtmlRenderPolicy 等后续环节通过 HTTP 拉取图片。
     */
    public static Document rewriteCosImageUrlsToUnlimited(String html, COSClientUtils cosClientUtils) {
        if (StringUtils.isBlank(html) || cosClientUtils == null) {
            return null;
        }
        String baseUri = cosClientUtils.getHtmlParseBaseUri();
        Document doc = StringUtils.isNotBlank(baseUri) ? Jsoup.parse(html, baseUri) : Jsoup.parse(html);
        for (Element img : doc.select("img")) {
            replaceUrl(baseUri, img);
        }
        for (Element src : doc.select("picture source")) {
            replaceUrl(baseUri, src);
        }
        return doc;
    }

    private static void replaceUrl(String baseUri, Element img) {
        if (img.hasAttr("src")) {
            String abs = img.absUrl("src");
            if (COSClientUtils.isUrl(abs)) {
                img.attr("src", COSClientUtils.dealExportAddress(abs));
            }
        }
        if (img.hasAttr("srcset")) {
            img.attr("srcset", rewriteSrcsetToUnlimited(img.attr("srcset"), baseUri));
        }
    }

    private static String rewriteSrcsetToUnlimited(String srcset, String baseUri) {
        if (StringUtils.isBlank(srcset)) {
            return srcset;
        }
        List<String> out = new ArrayList<>();
        for (String part : srcset.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            int lastSpace = trimmed.lastIndexOf(' ');
            String urlPart = trimmed;
            String descriptor = "";
            if (lastSpace > 0) {
                String maybeDesc = trimmed.substring(lastSpace + 1).trim();
                if (maybeDesc.matches("[-+]?\\d*\\.?\\d+[wW]|[\\d.]+[xX]")) {
                    urlPart = trimmed.substring(0, lastSpace).trim();
                    descriptor = " " + maybeDesc;
                }
            }
            String abs = resolveToAbsoluteUrl(urlPart, baseUri);
            if (COSClientUtils.isUrl(abs)) {
                urlPart = COSClientUtils.dealExportAddress(abs);
            }
            out.add(urlPart + descriptor);
        }
        return String.join(", ", out);
    }

    private static String resolveToAbsoluteUrl(String urlPart, String baseUri) {
        if (StringUtils.isBlank(urlPart)) {
            return urlPart;
        }
        String u = urlPart.trim();
        if (u.startsWith("http://") || u.startsWith("https://")) {
            return u;
        }
        if (StringUtils.isBlank(baseUri)) {
            return u;
        }
        try {
            return new URI(baseUri).resolve(u).toASCIIString();
        } catch (Exception e) {
            return u;
        }
    }

    /**
     * 解析 HTML，累计全部 &lt;img&gt; 资源大小；若合计超过 {@code maxTotalBytes}，则移除所有 {@code img}、{@code picture}。
     *
     * @param html           富文本 HTML
     * @param cosClientUtils 用于解析本桶 COS 对象大小；可为 null（仅 data URL / HTTP HEAD）
     * @return 可能被去掉图片后的 HTML；未超限则原样返回
     */
    public static String stripImagesIfTotalSizeExceeds(String html, COSClientUtils cosClientUtils) {
        if (StringUtils.isBlank(html)) {
            return html;
        }
        Document doc = rewriteCosImageUrlsToUnlimited(html, cosClientUtils);
        if (doc == null) {
            return html;
        }
        Elements imgs = doc.select("img");
        if (imgs.isEmpty()) {
            return html;
        }

        long total = 0L;
        boolean exceed = false;
        for (Element img : imgs) {
            String absSrc = img.absUrl("src");
            if (StringUtils.isBlank(absSrc)) {
                continue;
            }
            long len = resolveImageSizeBytes(absSrc, cosClientUtils);
            if (len > 0) {
                total += len;
            }
            if (total > DEFAULT_FULL_INPUT_IMAGE_TOTAL_MAX_BYTES) {
                exceed = true;
                break;
            }
        }
        if (!exceed) {
            return doc.body().html();
        }

        log.error("富文本图片合计超过限制 {} bytes（阈值 {}），已移除全部 img/picture", total, DEFAULT_FULL_INPUT_IMAGE_TOTAL_MAX_BYTES);
        doc.select("picture").remove();
        doc.select("img").remove();
        Element body = doc.body();
        return body.html();
    }

    private static long resolveImageSizeBytes(String src, COSClientUtils cosClientUtils) {
        if (StringUtils.isBlank(src)) {
            return 0L;
        }
        src = src.trim();
        if (src.startsWith("data:image")) {
            return estimateDataUrlPayloadBytes(src);
        }
        if (!src.startsWith("http")) {
            return 0L;
        }
        if (cosClientUtils != null && src.contains("/shy/")) {
            long cosLen = cosClientUtils.getCosObjectContentLength(src);
            if (cosLen >= 0) {
                return cosLen;
            }
        }
        return httpHeadContentLength(src);
    }

    private static long estimateDataUrlPayloadBytes(String dataUrl) {
        int comma = dataUrl.indexOf(',');
        if (comma < 0) {
            return 0L;
        }
        String b64 = dataUrl.substring(comma + 1).replaceAll("\\s+", "");
        if (b64.isEmpty()) {
            return 0L;
        }
        return (b64.length() * 3L) / 4L;
    }

    /**
     * @return Content-Length，失败返回 -1
     */
    private static long httpHeadContentLength(String url) {
        try {
            long len = HttpRequest.head(url).timeout(15000).execute().contentLength();
            return len > 0 ? len : -1L;
        } catch (Exception e) {
            log.debug("http HEAD 取 Content-Length 失败 url={}", url, e);
            return -1L;
        }
    }
}
