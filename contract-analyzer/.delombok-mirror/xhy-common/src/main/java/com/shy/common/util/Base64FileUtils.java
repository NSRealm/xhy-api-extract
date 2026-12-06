package com.shy.common.util;

import cn.hutool.core.codec.Base64;
import com.shy.common.enums.Constants;
import com.shy.common.exception.BizException;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.nio.charset.StandardCharsets;

/**
 * Base64 文件工具类
 * 用于从 base64 字符串获取文件类型和后缀
 * 
 * @author lxl
 */
public class Base64FileUtils {

    private static final Logger logger = LoggerFactory.getLogger(Base64FileUtils.class);

    /**
     * 从 base64 字符串获取文件后缀
     * 支持两种格式：
     * 1. data URI scheme 格式：data:image/png;base64,iVBORw0KGgo...
     * 2. 纯 base64 字符串：iVBORw0KGgo...
     * 
     * @param base64Str base64 字符串
     * @return 文件后缀（如 .jpg, .png, .pdf 等），无法识别时返回 .jpg
     */
    public static String getExtByBase64(String base64Str) {
        if (StringUtils.isBlank(base64Str)) {
            return null;
        }

        // 处理 data URI scheme 格式：data:image/png;base64,...
        if (base64Str.startsWith("data:")) {
            String mimeType = extractMimeTypeFromDataUri(base64Str);
            if (mimeType != null) {
                String ext = getExtByMimeType(mimeType);
                if (ext != null) {
                    return ext;
                }
            }
            // 如果从 MIME 类型无法获取，继续使用文件头判断
            base64Str = extractBase64FromDataUri(base64Str);
        }

        try {
            // 解码 base64 字符串
            byte[] bytes = Base64.decode(base64Str);
            if (bytes == null || bytes.length == 0) {
                return Constants.IMG_EXT_JPG;
            }

            // 通过文件头判断文件类型
            return getExtByFileHeader(bytes);
        } catch (Exception e) {
            throw new BizException("解析 base64 字符串失败");
        }
    }

    /**
     * 从 data URI scheme 中提取 MIME 类型
     * 例如：data:image/png;base64,... -> image/png
     * 
     * @param dataUri data URI scheme 字符串
     * @return MIME 类型，如果不是 data URI 格式返回 null
     */
    public static String extractMimeTypeFromDataUri(String dataUri) {
        if (dataUri == null || !dataUri.startsWith("data:")) {
            return null;
        }
        int semicolonIndex = dataUri.indexOf(';');
        if (semicolonIndex > 0) {
            return dataUri.substring(5, semicolonIndex); // 跳过 "data:"
        }
        return null;
    }

    /**
     * 从 data URI scheme 中提取纯 base64 字符串
     * 例如：data:image/png;base64,iVBORw0KGgo... -> iVBORw0KGgo...
     * 
     * @param dataUri data URI scheme 字符串
     * @return 纯 base64 字符串
     */
    public static String extractBase64FromDataUri(String dataUri) {
        if (dataUri == null || !dataUri.startsWith("data:")) {
            return dataUri;
        }
        int commaIndex = dataUri.indexOf(',');
        if (commaIndex > 0) {
            return dataUri.substring(commaIndex + 1);
        }
        return dataUri;
    }

    /**
     * 根据 MIME 类型获取文件后缀
     * 
     * @param mimeType MIME 类型
     * @return 文件后缀，未找到返回 null
     */
    public static String getExtByMimeType(String mimeType) {
        if (mimeType == null) {
            return null;
        }
        mimeType = mimeType.toLowerCase().trim();
        
        // 图片类型
        switch (mimeType) {
            case "image/jpeg":
            case "image/jpg":
                return Constants.IMG_EXT_JPG;
            case "image/png":
                return Constants.IMG_EXT_PNG;
            case "image/gif":
                return Constants.IMG_EXT_GIF;
            case "image/webp":
                return Constants.IMG_EXT_WEBP;
            case "image/bmp":
                return ".bmp";
            case "image/svg+xml":
                return ".svg";


            // 文档类型
            case "application/pdf":
                return ".pdf";
            case "application/msword":
                return ".doc";
            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document":
                return ".docx";
            case "application/vnd.ms-excel":
                return ".xls";
            case "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet":
                return ".xlsx";
            case "application/vnd.ms-powerpoint":
                return ".ppt";
            case "application/vnd.openxmlformats-officedocument.presentationml.presentation":
                return ".pptx";


            // 文本类型
            case "text/plain":
                return ".txt";
            case "text/html":
                return ".html";


            // 压缩文件类型
            case "application/zip":
                return ".zip";
            case "application/x-rar-compressed":
            case "application/x-rar":
                return ".rar";
            case "application/x-7z-compressed":
                return ".7z";
            case "application/x-tar":
                return ".tar";
            case "application/gzip":
                return ".gz";
        }

        return null;
    }

    /** 文件头检测所需最大字节数（WebP 需 12 字节：RIFF+4+WEBP） */
    private static final int MAGIC_HEADER_LEN = 12;
    /** ZIP/OLE 内容检测读取长度 */
    private static final int CONTENT_CHECK_LEN = 4096;

    /**
     * 通过文件头（magic bytes）判断文件类型
     * 支持多种文件类型：图片、文档、压缩文件等
     *
     * @param bytes 文件字节数组
     * @return 文件后缀，无法识别时返回 null
     */
    public static String getExtByFileHeader(byte[] bytes) {
        if (bytes == null || bytes.length < 4) {
            return null;
        }
        // 仅转换前 MAGIC_HEADER_LEN 字节用于 magic 检测，避免大文件全量转 hex 的内存开销
        byte[] header = bytes.length >= MAGIC_HEADER_LEN ? Arrays.copyOf(bytes, MAGIC_HEADER_LEN) : bytes;
        String hex = Hex.encodeHexString(header).toLowerCase();

        // 图片类型
        if (hex.startsWith("ffd8ff")) {
            return Constants.IMG_EXT_JPG;
        }
        if (hex.startsWith("89504e47")) {
            return Constants.IMG_EXT_PNG;
        }
        if (hex.startsWith("47494638")) {
            return Constants.IMG_EXT_GIF;
        }
        if (hex.startsWith("52494646") && hex.length() > 16 && hex.startsWith("57454250", 8)) {
            return Constants.IMG_EXT_WEBP;
        }
        if (hex.startsWith("424d")) {
            return ".bmp";
        }
        if (hex.startsWith("255044462d")) {
            return ".pdf";
        }

        // ZIP：504b0304/0506/0708/4c50/3030
        if (hex.startsWith("504b0304") || hex.startsWith("504b0506") || hex.startsWith("504b0708")
                || hex.startsWith("504b4c50") || hex.startsWith("504b3030")) {
            return resolveOoxmlType(bytes);
        }
        if (hex.startsWith("526172211a0700") || hex.startsWith("526172211a070100")) {
            return ".rar";
        }
        if (hex.startsWith("377abcaf271c")) {
            return ".7z";
        }
        if (hex.startsWith("d0cf11e0a1b11ae1")) {
            return resolveOleType(bytes);
        }
        return null;
    }

    private static String resolveOoxmlType(byte[] bytes) {
        String content = new String(bytes, 0, Math.min(bytes.length, CONTENT_CHECK_LEN), StandardCharsets.ISO_8859_1);
        if (content.contains("word/")) {
            return ".docx";
        }
        if (content.contains("xl/") || content.contains("worksheets/")) {
            return ".xlsx";
        }
        if (content.contains("ppt/")) {
            return ".pptx";
        }
        return ".zip";
    }

    private static String resolveOleType(byte[] bytes) {
        String content = new String(bytes, 0, Math.min(bytes.length, CONTENT_CHECK_LEN), StandardCharsets.ISO_8859_1);
        if (content.contains("Microsoft Office Word")) {
            return ".doc";
        }
        if (content.contains("Microsoft Office Excel") || content.contains("Microsoft Excel")) {
            return ".xls";
        }
        if (content.contains("Microsoft Office PowerPoint") || content.contains("Microsoft PowerPoint")) {
            return ".ppt";
        }
        return null;
    }

    /**
     * 将文件字节数组转换为 base64 字符串
     * 
     * @param bytes 文件字节数组
     * @return base64 编码的字符串，如果输入为空则返回 null
     */
    public static String bytesToBase64(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            return Base64.encode(bytes);
        } catch (Exception e) {
            logger.error("将字节数组转换为 base64 字符串失败", e);
            throw new BizException("将字节数组转换为 base64 字符串失败");
        }
    }

    /**
     * 将文件字节数组转换为 data URI scheme 格式的 base64 字符串
     * 格式：data:image/png;base64,iVBORw0KGgo...
     * 
     * @param bytes 文件字节数组
     * @param mimeType MIME 类型（如：image/png, image/jpeg, application/pdf 等）
     * @return data URI scheme 格式的 base64 字符串，如果输入为空则返回 null
     */
    public static String bytesToDataUri(byte[] bytes, String mimeType) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            String base64Str = Base64.encode(bytes);
            if (StringUtils.isBlank(mimeType)) {
                // 如果没有提供 MIME 类型，尝试通过文件头判断
                String ext = getExtByFileHeader(bytes);
                if (ext != null) {
                    mimeType = getMimeTypeByExt(ext);
                }
                // 如果仍然无法确定，使用默认值
                if (StringUtils.isBlank(mimeType)) {
                    mimeType = "application/octet-stream";
                }
            }
            return "data:" + mimeType + ";base64," + base64Str;
        } catch (Exception e) {
            logger.error("将字节数组转换为 data URI 格式失败", e);
            throw new BizException("将字节数组转换为 data URI 格式失败");
        }
    }

    /**
     * 根据文件后缀获取 MIME 类型
     * 
     * @param ext 文件后缀（如：.jpg, .png, .pdf 等）
     * @return MIME 类型，未找到返回 null
     */
    public static String getMimeTypeByExt(String ext) {
        if (StringUtils.isBlank(ext)) {
            return null;
        }
        ext = ext.toLowerCase().trim();
        if (!ext.startsWith(".")) {
            ext = "." + ext;
        }
        
        switch (ext) {
            // 图片类型
            case ".jpg":
            case ".jpeg":
                return "image/jpeg";
            case ".png":
                return "image/png";
            case ".gif":
                return "image/gif";
            case ".webp":
                return "image/webp";
            case ".bmp":
                return "image/bmp";
            case ".svg":
                return "image/svg+xml";
            
            // 文档类型
            case ".pdf":
                return "application/pdf";
            case ".doc":
                return "application/msword";
            case ".docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case ".xls":
                return "application/vnd.ms-excel";
            case ".xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case ".ppt":
                return "application/vnd.ms-powerpoint";
            case ".pptx":
                return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            
            // 文本类型
            case ".txt":
                return "text/plain";
            case ".html":
            case ".htm":
                return "text/html";
            
            // 压缩文件类型
            case ".zip":
                return "application/zip";
            case ".rar":
                return "application/x-rar-compressed";
            case ".7z":
                return "application/x-7z-compressed";
            case ".tar":
                return "application/x-tar";
            case ".gz":
                return "application/gzip";
        }
        
        return null;
    }
}

