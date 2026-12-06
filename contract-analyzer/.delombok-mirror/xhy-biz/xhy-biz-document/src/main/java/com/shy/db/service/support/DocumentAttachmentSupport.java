package com.shy.db.service.support;

import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.XhyStorageUrlUtils;
import com.shy.db.bo.DocumentAttachmentBo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 正文/附件的地址校验与解析（前端直传 COS，后端只存地址，不接收文件）。
 * <p>
 * 只校验「含 shy/{shId}/」是不够的：{@code https://evil.com/shy/1/x.pdf} 也能过，
 * 且可以挂**同协会他人**目录下的文件做越权分发，所以必须连目录归属一起校验。
 */
@Component
public class DocumentAttachmentSupport {

    /** 附件个数上限（需求口径） */
    public static final int MAX_ATTACHMENT_COUNT = 20;
    /** 附件整串长度上限：列宽 8000 的落地口径，超了就是 DB 报错 */
    public static final int MAX_ATTACHMENT_URL_LENGTH = 8000;

    /** 正文目录：前端 uploadRichTextContent 的 typeName 必须是 fullInput */
    private static final String CONTENT_TYPE_NAME = "fullInput";
    /** 附件目录：前端 cosUploadFileObj 的 typeName */
    private static final String ATTACHMENT_TYPE_NAME = "document";

    /**
     * 校验正文地址：可信域名 + 本协会本用户 fullInput 目录 + .txt 结尾。
     * 正文存的是富文本原文（含 {{变量}}），所以只能是 .txt。
     */
    public void assertContentUrl(Integer shId, Long userId, String contentUrl) {
        AssertUtils.error(StringUtils.isBlank(contentUrl), "正文不能为空");
        String path = trustedPath(contentUrl, "正文地址非法");
        String expected = "/shy/" + shId + "/" + CONTENT_TYPE_NAME + "/" + userId + "/";
        AssertUtils.error(!path.contains(expected) || !path.toLowerCase(Locale.ROOT).endsWith(".txt"),
                "正文地址非法");
    }

    /**
     * 校验附件地址并返回可入库的「逗号拼接」整串。
     * <p>
     * 入参与主表同形状（前端 join(',') 后直接传），省掉前后端两套形状；
     * 长度与个数都先校验，避免最后一条 SQL 才因列宽报错（那样的提示用户看不懂）。
     */
    public String joinAttachmentUrls(Integer shId, Long userId, String attachmentUrls) {
        if (StringUtils.isBlank(attachmentUrls)) {
            return "";
        }
        String[] split = attachmentUrls.split(",");
        AssertUtils.error(split.length > MAX_ATTACHMENT_COUNT, "附件不能超过 " + MAX_ATTACHMENT_COUNT + " 个");
        List<String> urls = new ArrayList<>(split.length);
        for (String attachmentUrl : split) {
            if (StringUtils.isBlank(attachmentUrl)) {
                continue;
            }
            String path = trustedPath(attachmentUrl, "附件地址非法");
            String expected = "/shy/" + shId + "/" + ATTACHMENT_TYPE_NAME + "/" + userId + "/";
            AssertUtils.error(!path.contains(expected), "附件地址非法");
            urls.add(attachmentUrl.trim());
        }
        AssertUtils.error(urls.size() > MAX_ATTACHMENT_COUNT,
                "附件不能超过 " + MAX_ATTACHMENT_COUNT + " 个");
        String joined = String.join(",", urls);
        AssertUtils.error(joined.length() > MAX_ATTACHMENT_URL_LENGTH, "附件过多，请减少后再保存");
        return joined;
    }

    /**
     * 把落库的整串解析成展示项。
     * 文件名取 URL 末段（前端上传时已按 validateCosFileName 清洗过），不另存展示名。
     */
    public List<DocumentAttachmentBo> parseAttachments(String attachmentUrls) {
        List<DocumentAttachmentBo> result = new ArrayList<>();
        if (StringUtils.isBlank(attachmentUrls)) {
            return result;
        }
        for (String url : attachmentUrls.split(",")) {
            if (StringUtils.isBlank(url)) {
                continue;
            }
            String trimmed = url.trim();
            String fileName = resolveFileName(trimmed);
            result.add(new DocumentAttachmentBo(fileName, resolveFileType(fileName), trimmed));
        }
        return result;
    }

    /** 可信地址校验 + 取 path；两步失败都给同一句可读文案 */
    private String trustedPath(String url, String errorMessage) {
        AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(url), errorMessage);
        try {
            return StringUtils.defaultString(URI.create(url.trim()).getPath());
        } catch (Exception e) {
            // URL 非法与"不可信"对用户是同一件事，不区分
            throw new BizException(errorMessage);
        }
    }

    private String resolveFileName(String url) {
        try {
            String path = URI.create(url).getPath();
            String lastSegment = path.substring(path.lastIndexOf('/') + 1);
            return URLDecoder.decode(lastSegment, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            // 只要地址能存进来，解析失败就不该让详情页报错，退化成整串
            return url;
        }
    }

    private String resolveFileType(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
