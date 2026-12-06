package com.shy.common.util;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.net.url.UrlBuilder;
import cn.hutool.core.thread.NamedThreadFactory;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.model.*;
import com.qcloud.cos.model.ciModel.common.MediaOutputObject;
import com.qcloud.cos.model.ciModel.job.*;
import com.qcloud.cos.model.ciModel.queue.MediaListQueueResponse;
import com.qcloud.cos.model.ciModel.queue.MediaQueueObject;
import com.qcloud.cos.model.ciModel.queue.MediaQueueRequest;
import com.qcloud.cos.model.ciModel.snapshot.SnapshotRequest;
import com.qcloud.cos.region.Region;
import com.qcloud.cos.transfer.TransferManager;
import com.qcloud.cos.transfer.TransferManagerConfiguration;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.export.excel.exp.FormExportUtils;
import com.shy.common.prop.CosConfig;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import static java.util.regex.Pattern.compile;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/6/19
 */
@Component
public class COSClientUtils implements ApplicationContextAware {
    public static final String QUESTION_MARK = "?";
    public static final String DOT = ".";
    public static final String SVG = ".svg";
    public static final String PNG = ".png";
    public static final String WX_FMT = "mmbiz";
    public static final Float _1K = 1024.0F;
    public static final Float _1M = 1024 * 1024.0F;
    public static final Float _1G = 1024 * 1024 * 1024.0F;
    public static final ExecutorService IO_POOL = new ThreadPoolExecutor(8, 50, 60, TimeUnit.SECONDS, new ArrayBlockingQueue<>(500), new NamedThreadFactory("media-thread", null, false, new Thread.UncaughtExceptionHandler() {
        @Override
        public void uncaughtException(Thread t, Throwable e) {
            logger.error("cos多线程处理媒体文件异常：", e);
        }
    }));
    private static final Logger logger = LoggerFactory.getLogger(COSClientUtils.class);
    private static final String suffix = "jpg|jpeg|bmp|gif|webp|dib|pcp|dif|wmf|tif|eps|cdr|iff|tga|pcd|mpt|psd|png|tiff|SVG|swf|flv|mp4|rmvb|avi|mpeg|docx|doc|xlsx|xls|zip|pdf";
    private static final String domain = "(cdn|cdn1|cdn2|pcweb|console|wechat1|wechat2|mms|wechat|video|dep).(shanghuiyi|xiehuiyi|shanghuiyidisk).com";
    private static final Pattern FILE_URL_PATTERN_M = compile("http[s]?://(" + domain + ")((?:(?!\"|\').)*?)\\.(" + suffix + ")", Pattern.CASE_INSENSITIVE);
    private static final Pattern FILE_DOMAIN_PATTERN_M = compile("http[s]?://(" + domain + ")/", Pattern.CASE_INSENSITIVE);
    public static final String[] URL_PREFIX = {"https://", "http://"};
    private static CosConfig config;
    private COSClient cosClient;

    /**
     * 初始化COSClient
     */
    @PostConstruct
    public void initCosClient() {
        COSCredentials cosCredentials = new BasicCOSCredentials(config.getSecretId(), config.getSecretKey());
        ClientConfig clientConfig = new ClientConfig(new Region(config.getCosRegion()));
        // 以下是相对 SDK 默认值的刻意收敛（默认值见 cos_api ClientConfig）：
        // 1) 建连超时：SDK 默认 30s。COS 建连正常在百毫秒级，长超时只会让卡住的线程白等，收紧到 5s
        clientConfig.setConnectionTimeout(5 * 1000);
        // 2) 单次读阻塞：SDK 默认 30s。语义是「多久没有字节到达」，不是请求总时长，收紧到 15s 让卡住的请求尽快释放线程
        clientConfig.setSocketTimeout(15 * 1000);
        // 3) 从连接池取连接：SDK 默认 -1（无限等待），池一旦打满线程会永久挂住，必须有上限
        clientConfig.setConnectionRequestTimeout(3 * 1000);
        // 4) 请求总时长兜底：socketTimeout 只约束读、管不到上传写阻塞，这是唯一能限制单次调用总时长的开关（默认关闭）
        //    取 90s：需大于「建连 + 读」的若干次尝试之和，否则会误杀正常请求
        clientConfig.setRequestTimeOutEnable(true);
        clientConfig.setRequestTimeout(90 * 1000);
        // 连接池上限保持 SDK 默认 1024（total 与 perRoute 同值）：本服务并发 COS 调用上限约 78（异步池 28 + IO_POOL 50），
        // 1024 相当于不限；刻意调小反而会人为制造排队
        cosClient = new COSClient(cosCredentials, clientConfig);
    }

    /**
     * 关闭COSClient
     */
    @PreDestroy
    public void destroyCosClient() {
        cosClient.shutdown();
        IO_POOL.shutdown();
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        config = applicationContext.getBean(CosConfig.class);
    }

    private COSClient getCosClient() {
        return cosClient;
    }

    public static List<String> getUrls(String content) {
        Matcher fileM = FILE_URL_PATTERN_M.matcher(content);
        List<String> urls = new ArrayList<>();
        while (fileM.find()) {
            urls.add(fileM.group());
        }
        return urls;
    }

    // 创建 TransferManager 实例，这个实例用来后续调用高级接口
    private TransferManager createTransferManager() {
        // 创建一个 COSClient 实例，这是访问 COS 服务的基础实例。
        // 详细代码参见本页: 简单操作 -> 创建 COSClient
        COSClient cosClient = getCosClient();
        // 自定义线程池大小，建议在客户端与 COS 网络充足（例如使用腾讯云的 CVM，同地域上传 COS）的情况下，设置成16或32即可，可较充分的利用网络资源
        // 对于使用公网传输且网络带宽质量不高的情况，建议减小该值，避免因网速过慢，造成请求超时。
        TransferManager transferManager = new TransferManager(cosClient, IO_POOL);
        // 设置高级接口的配置项
        // 分块上传阈值和分块大小分别为 5MB 和 1MB
        TransferManagerConfiguration transferManagerConfiguration = new TransferManagerConfiguration();
        transferManagerConfiguration.setMultipartUploadThreshold(5 * 1024 * 1024);
        transferManagerConfiguration.setMinimumUploadPartSize(1024 * 1024);
        transferManager.setConfiguration(transferManagerConfiguration);
        return transferManager;
    }

    /**
     * 视频截图
     */
    public boolean snapshot(String videoKey, String screenshot, Float time) {
        COSClient client = getCosClient();
        SnapshotRequest request = new SnapshotRequest();
        request.setBucketName(config.getCosBucket());
        request.getInput().setObject(videoKey);
        request.getOutput().setBucket(config.getCosBucket());
        request.getOutput().setRegion(config.getCosRegion());
        request.getOutput().setObject(screenshot);
        request.setTime(time.toString());
        client.generateSnapshot(request);
        return true;
    }

    public void logicDeleteFile(String cosUrl) {
//        COSClient cosClient = getCosClient();
//        String key = getKey(cosUrl);
//        //将文件转移至delete目录
//        String newKey = "delete/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + key;
//        CopyObjectResult result = cosClient.copyObject(config.getCosBucket(), key, config.getCosBucket(), newKey);
//        if (CommonUtil.isNotBlank(result.getETag())) {
//            //删除源文件
//            cosClient.deleteObject(config.getCosBucket(), key);
//        }
    }

    public int deleteFile(String cosUrl) {
        COSClient cosClient = getCosClient();
        String key = getKey(cosUrl);
        cosClient.deleteObject(config.getCosBucket(), key);
        return 1;
    }

    public void deleteDir(String delDir) {
        COSClient cosClient = getCosClient();
        ListObjectsRequest listObjectsRequest = new ListObjectsRequest();
        listObjectsRequest.setBucketName(config.getCosBucket());
        listObjectsRequest.setPrefix(delDir);
        listObjectsRequest.setMaxKeys(1000);
        ObjectListing objectListing = null;
        do {
            try {
                objectListing = cosClient.listObjects(listObjectsRequest);
            } catch (CosClientException e) {
                logger.error(e.getMessage());
                return;
            }
            // 这里保存列出的对象列表
            List<COSObjectSummary> cosObjectSummaries = objectListing.getObjectSummaries();
            ArrayList<DeleteObjectsRequest.KeyVersion> delObjects = new ArrayList<DeleteObjectsRequest.KeyVersion>();
            for (COSObjectSummary cosObjectSummary : cosObjectSummaries) {
                delObjects.add(new DeleteObjectsRequest.KeyVersion(cosObjectSummary.getKey()));
            }
            DeleteObjectsRequest deleteObjectsRequest = new DeleteObjectsRequest(config.getCosBucket());
            deleteObjectsRequest.setKeys(delObjects);
            try {
                cosClient.deleteObjects(deleteObjectsRequest);
            } catch (CosClientException mde) {
                // 如果部分删除成功部分失败, 返回 MultiObjectDeleteException
                logger.error(mde.getMessage());
                return;
            }
            // 标记下一次开始的位置
            String nextMarker = objectListing.getNextMarker();
            listObjectsRequest.setMarker(nextMarker);
        } while (objectListing.isTruncated());
    }

    /**
     * 批量删除COS文件
     */
    public int deleteFiles(List<String> cosUrlList) {
        List<DeleteObjectsRequest.KeyVersion> keys = getKeys(cosUrlList);
        if (keys.size() >= 2) {
            DeleteObjectsRequest request = new DeleteObjectsRequest(config.getCosBucket());
            request.setKeys(keys);
            COSClient cosClient = getCosClient();
            DeleteObjectsResult result;
            result = cosClient.deleteObjects(request);
            if (result != null) {
                logger.info(JSON.toJSONString(result));
                return result.getDeletedObjects().size();
            }
            return 0;
        } else if (keys.size() == 1) {
            return this.deleteFile(keys.get(0).getKey());
        }
        return 0;
    }

    public String uploadFile(byte[] bytes, String fileName) {
        fileName = CommonUtil.disposeFileName(fileName);
        String backUrl = "";
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(bytes.length);
        if (fileName.contains("nginx-sync/")) {
            metadata.setCacheControl("no-cache, no-store, must-revalidate");
        }
        PutObjectRequest putObjectRequest = new PutObjectRequest(config.getCosBucket(), fileName, new ByteArrayInputStream(bytes), metadata);
        COSClient cc = getCosClient();
        try {
            cc.putObject(putObjectRequest);
            // putObjectResult会返回文件的etag
            return genKey(fileName, 1);
        } catch (CosClientException e) {
            logger.error("", e);
        }
        return backUrl;
    }

    /**
     * 复制文件
     */
    public void copyFile(String sourceKey, String destKey) {
        String[] multiSources = FilePathSplitter.splitFilePaths(sourceKey);
        int index = 0;
        COSClient cc = getCosClient();
        for (String multiSource : multiSources) {
            if (StringUtils.isBlank(multiSource) || multiSource.equals("-")) {
                continue;
            }
            multiSource = multiSource.split("\\?")[0];
            String suf = multiSource.contains(".") ? multiSource.substring(multiSource.lastIndexOf(".") + 1) : "";
            String destName = destKey.contains(".") ? destKey.substring(0, destKey.lastIndexOf(".")) : destKey;
            String itemDest = destName + (index == 0 ? "" : index) + "." + suf;
            CopyObjectRequest copyObjectRequest = new CopyObjectRequest(config.getCosBucket(), multiSource, config.getCosBucket(), itemDest);
            try {
                cc.copyObject(copyObjectRequest);
            } catch (Exception e) {
                //解码之后重试
                try {
                    copyObjectRequest = new CopyObjectRequest(config.getCosBucket(), URLDecoder.decode(multiSource, "utf-8"), config.getCosBucket(), itemDest);
                    cc.copyObject(copyObjectRequest);
                } catch (Exception e1) {
                    logger.error("cos文件拷贝出错:sourceKey -{}, destKey -{}", sourceKey, destKey, e1);
                }
            }
            index++;
        }
    }

    public String genKey(String fileName, int mediaType) {
        String prefix = mediaType == 1 ? config.getCdnAddress() : config.getVideoCdnAddress();
        return prefix + fileName;
    }

    /**
     * 地址存在中文编码的问题，这里需要解码
     */
    public static String getKey(String cosUrl) {
        if (StrUtil.isBlank(cosUrl)) {
            return cosUrl;
        }
        if (cosUrl.startsWith("http") && cosUrl.contains("/shy/")) {
            cosUrl = "shy/" + cosUrl.split("/shy/")[1];
        }
        return decodeUtf8Key(cosUrl.split("\\?")[0]);
    }

    private static String decodeUtf8Key(String key) {
        try {
            return URLDecoder.decode(key, "UTF-8");
        } catch (Exception ex) {
            logger.warn("key 解码失败，继续使用原始 key，key={}", key, ex);
            return key;
        }
    }

    public static String getFileName(String cosUrl) {
        cosUrl = cosUrl.split("\\?")[0];
        return cosUrl.split("/")[cosUrl.split("/").length - 1];
    }

    public List<DeleteObjectsRequest.KeyVersion> getKeys(List<String> cosUrlList) {
        List<DeleteObjectsRequest.KeyVersion> keyVersionList = new ArrayList<>();
        for (String cosUrl : cosUrlList) {
            if (CommonUtil.isNotBlank(cosUrl)) {
                String key = getKey(cosUrl);
                DeleteObjectsRequest.KeyVersion keyVersion = new DeleteObjectsRequest.KeyVersion(key);
                keyVersionList.add(keyVersion);
            }
        }
        return keyVersionList;
    }

    public String uploadFile(String fileUrl, String fileName) {
        byte[] bytes = getFileBytesFromUrl(fileUrl);
        if (bytes.length > 0) {
            return uploadFile(bytes, fileName);
        }
        logger.error("文件上传失败：{}", fileUrl);
        return "";
    }

    public static String getExtBySrcBytes(byte[] bytes) {
        String hexString = Hex.encodeHexString(bytes);
        if (hexString.startsWith("ffd8ff")) {
            return Constants.IMG_EXT_JPG;
        } else if (hexString.startsWith("89504e47")) {
            return Constants.IMG_EXT_PNG;
        } else if (hexString.startsWith("47494638")) {
            return Constants.IMG_EXT_GIF;
        } else if (hexString.startsWith("5249")) {
            return Constants.IMG_EXT_WEBP;
        }
        return Constants.IMG_EXT_JPG;
    }

    public String getExtByUrl(String url) {
        String ext = null;
        if (StringUtils.isBlank(url)) {
            return PNG;
        }
        try {
            if (url.contains("wx_fmt")) {
                ext = DOT + UrlBuilder.of(url).getQuery().get("wx_fmt");
            } else if (url.contains(WX_FMT)) {
                Pattern compile = compile("mmbiz_\\w+");
                Matcher matcher = compile.matcher(url);
                if (matcher.find()) {
                    String s = matcher.group();
                    ext = DOT + s.split("_")[1];
                }
            } else if (url.contains(DOT) && url.contains(QUESTION_MARK)) {
                ext = url.substring(url.lastIndexOf(DOT), url.lastIndexOf(QUESTION_MARK));
            } else if (url.contains(DOT)) {
                ext = url.substring(url.lastIndexOf(DOT));
            }
        } catch (Exception e) {
            logger.error("截取文件后缀失败！{}", url);
        }
        if (SVG.equals(ext)) {
            return PNG;
        }
        if (ext != null && !ext.equals(".other")) {
            return ext;
        }
        return PNG;
    }

    public String initiateMultipartUpload(String fileName) {
        InitiateMultipartUploadRequest request = new InitiateMultipartUploadRequest(config.getCosBucket(), fileName);
        COSClient cosClient = getCosClient();
        InitiateMultipartUploadResult uploadResult;
        uploadResult = cosClient.initiateMultipartUpload(request);
        return uploadResult.getUploadId();
    }

    public void uploadPart(String fileName, InputStream stream, int partNum, List<PartETag> tags, String uploadId, long partSize) {
        // 上传分块, 最多10000个分块, 分块大小支持为1M - 5G。
        // partStream 代表 part 数据的输入流, 流长度为 partSize
        UploadPartRequest uploadRequest = new UploadPartRequest().withBucketName(config.getCosBucket()).withUploadId(uploadId).withKey(fileName).withPartNumber(partNum + 1).withInputStream(stream).withPartSize(partSize);
        COSClient cosClient = getCosClient();
        UploadPartResult uploadPartResult;
        uploadPartResult = cosClient.uploadPart(uploadRequest);
        logger.info("========分块{}上传完成，eTag：{}", partNum + 1, uploadPartResult.getETag());
        // 获取分块的 Etag
        tags.add(new PartETag(partNum + 1, uploadPartResult.getETag()));
    }

    public String completeMultipartUpload(String fileName, List<PartETag> partETags, String uploadId) {
        CompleteMultipartUploadRequest compRequest = new CompleteMultipartUploadRequest(config.getCosBucket(), fileName, uploadId, partETags);
        COSClient cosClient = getCosClient();
        cosClient.completeMultipartUpload(compRequest);
        return String.format("https://cos.%s.myqcloud.com/%s/", config.getCosRegion(), config.getCosBucket()) + fileName;
    }

    /**
     * 小于 8MB 的本地文件直接单次上传，超过则走分块（zip 可能到 GB 级，不能整个读进 byte[]）
     */
    private static final long LOCAL_UPLOAD_PART_SIZE = 8L * 1024 * 1024;

    /**
     * 上传本地文件到 COS。
     *
     * <p>为什么需要：会员信息表按「一人一个文件夹」打 zip，COS 的打包接口只能保留完整 key 或全压平，
     * 做不到相对目录，只能后端自己拼 zip 再上传；zip 体积不可控，故按分块流式上传，避免堆内存。</p>
     *
     * @param file    本地文件（调用方负责删除）
     * @param saveKey COS 对象 key
     * @return 访问地址；失败返回空串
     */
    public String uploadLocalFile(File file, String saveKey) {
        if (file == null || !file.exists() || file.length() <= 0) {
            return "";
        }
        long length = file.length();
        try {
            if (length <= LOCAL_UPLOAD_PART_SIZE) {
                return uploadSmallLocalFile(file, saveKey, length);
            }
            // 分块上传可能因网络抖动失败：先 abort 掉未完成的分片（否则会按量计费地留在桶里），再重试一次
            for (int attempt = 1; attempt <= 2; attempt++) {
                String uploadId = null;
                try {
                    uploadId = initiateMultipartUpload(saveKey);
                    List<PartETag> tags = new ArrayList<>();
                    int partNum = 0;
                    try (InputStream in = new FileInputStream(file)) {
                        byte[] buffer = new byte[(int) LOCAL_UPLOAD_PART_SIZE];
                        int read;
                        while ((read = readPart(in, buffer)) > 0) {
                            // uploadPart 的 partSize 必须与流的实际长度一致，否则 COS 会报分片长度不符
                            uploadPart(saveKey, new ByteArrayInputStream(buffer, 0, read), partNum, tags, uploadId, read);
                            partNum++;
                        }
                    }
                    if (tags.isEmpty()) {
                        return "";
                    }
                    completeMultipartUpload(saveKey, tags, uploadId);
                    // 统一返回 CDN 地址：分块接口自带的是 COS 源站域名，和本系统其它下载地址（CDN）不一致
                    return genKey(saveKey, 1);
                } catch (Exception e) {
                    abortMultipartQuietly(saveKey, uploadId);
                    logger.error("uploadLocalFile 分块上传失败 attempt={} size={} key={}", attempt, length, saveKey, e);
                }
            }
            return "";
        } catch (Exception e) {
            logger.error("uploadLocalFile fail key={}", saveKey, e);
            return "";
        }
    }

    /**
     * 小文件单次上传；失败不重试（调用方会整体失败并告警）
     */
    private String uploadSmallLocalFile(File file, String saveKey, long length) {
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(length);
            try (InputStream in = new FileInputStream(file)) {
                getCosClient().putObject(config.getCosBucket(), saveKey, in, metadata);
            }
            return genKey(saveKey, 1);
        } catch (Exception e) {
            logger.error("uploadLocalFile 单次上传失败 size={} key={}", length, saveKey, e);
            return "";
        }
    }

    /**
     * 中止未完成的分块上传；失败只记日志，不能覆盖原始异常
     */
    private void abortMultipartQuietly(String saveKey, String uploadId) {
        if (StringUtils.isBlank(uploadId)) {
            return;
        }
        try {
            getCosClient().abortMultipartUpload(new AbortMultipartUploadRequest(config.getCosBucket(), saveKey, uploadId));
            logger.info("已中止未完成的分块上传 key={} uploadId={}", saveKey, uploadId);
        } catch (Exception e) {
            logger.error("中止分块上传失败 key={} uploadId={}", saveKey, uploadId, e);
        }
    }

    /**
     * 尽量读满一个分片；返回实际读取字节数，EOF 返回 -1
     */
    private int readPart(InputStream in, byte[] buffer) throws java.io.IOException {
        int total = 0;
        while (total < buffer.length) {
            int read = in.read(buffer, total, buffer.length - total);
            if (read < 0) {
                break;
            }
            total += read;
        }
        return total == 0 ? -1 : total;
    }

    public byte[] getFileBytesFromUrl(String filePath) {
        return getFileBytesFromUrl(filePath, Long.MAX_VALUE);
    }

    /**
     * 读取文件字节（带大小上限）。
     *
     * <p>导出链路专用：限制单文件大小；HTTP 兜底必须要求 2xx，否则 404 的 XML / 403 的 HTML
     * 会被当正文打进 PDF 或 zip（历史上就是这么污染导出件的）。</p>
     *
     * @param maxBytes 允许的最大字节数，&lt;=0 表示不限制
     */
    public byte[] getFileBytesFromUrl(String filePath, long maxBytes) {
        long limit = maxBytes <= 0 ? Long.MAX_VALUE : maxBytes;
        if (StringUtils.isBlank(filePath)) {
            throw new ValidateException("获取图片字节数组失败！");
        }
        if (!filePath.startsWith("http")) {
            try {
                byte[] decoded = Base64.decode(filePath);
                return decoded != null && decoded.length <= limit ? decoded : new byte[0];
            } catch (Exception e) {
                logger.error("获取图片字节数组失败：{}", filePath);
                return new byte[0];
            }
        }
        try {
            return getCosFileBytes(URLDecoder.decode(filePath, "UTF-8"), limit);
        } catch (Exception e) {
            try {
                // COS 兜底直连下载必须带超时：Hutool 便捷方法默认无超时，外部地址不响应会把调用线程挂死
                HttpResponse response = HttpRequest.get(filePath).timeout(HttpTimeout.FILE_MS).execute();
                // 非 2xx 一律当失败：错误页内容是 HTML/XML，绝不能当附件或正文使用
                if (!response.isOk()) {
                    logger.error("兜底下载失败 status={} url={}", response.getStatus(), filePath);
                    return new byte[0];
                }
                // 兜底下载必须流式限长：bodyBytes() 会先把整个响应体读进堆，超限判断就形同虚设
                try (InputStream bodyStream = response.bodyStream()) {
                    byte[] body = readLimited(bodyStream, limit);
                    if (body == null) {
                        logger.error("兜底下载超限，已中止 limit={} url={}", limit, filePath);
                        return new byte[0];
                    }
                    return body;
                }
            } catch (Exception e1) {
                logger.error(e1.getMessage());
            }
        }
        return new byte[0];
    }

    /**
     * 限长读取流：超过 limit 立即返回 null（不在内存里攒完整响应体）。
     */
    private byte[] readLimited(InputStream in, long limit) throws IOException {
        if (in == null) {
            return new byte[0];
        }
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(8192);
        byte[] buffer = new byte[8192];
        long total = 0;
        int read;
        while ((read = in.read(buffer)) >= 0) {
            total += read;
            if (total > limit) {
                return null;
            }
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    /**
     * 通过CI（数据万象）下载时处理图片，压缩后再下载（服务端处理，不消耗本地CPU/内存）
     *
     * @param filePath  COS图片URL
     * @param ciParams  CI处理参数，如 imageMogr2/format/jpg/quality/75/thumbnail/1920x
     * @return 压缩后的图片字节，如果CI处理失败则回退到普通下载
     */
    public byte[] getFileBytesFromUrlWithProcess(String filePath, String ciParams) {
        if (StringUtils.isBlank(filePath)) {
            throw new ValidateException("获取图片字节数组失败！");
        }
        if (!filePath.startsWith("http")) {
            try {
                return Base64.decode(filePath);
            } catch (Exception e) {
                logger.error("获取图片字节数组失败：{}", filePath);
            }
            return new byte[0];
        }
        // 只对COS图片启用CI处理
        if (StringUtils.isNotBlank(ciParams) && filePath.contains("/shy/")) {
            try {
                String decodedPath = URLDecoder.decode(filePath, "UTF-8");
                String key = getKey(decodedPath);
                GetObjectRequest request = new GetObjectRequest(config.getCosBucket(), key);
                //跳过gif，不支持压缩动图
                if (!key.endsWith(".gif") && !key.endsWith(".GIF")) {
                    request.putCustomQueryParameter(ciParams, null);
                }
                COSClient cosClient = getCosClient();
                // COSObject 必须关闭：未关闭时响应流占用的连接始终被连接池借出，对端断开后本地会留下 CLOSE-WAIT，fd 只增不减
                try (COSObject cosObject = cosClient.getObject(request)) {
                    byte[] bytes = IOUtils.toByteArray(cosObject.getObjectContent());
                    if (bytes != null && bytes.length > 0) {
                        logger.info("CI处理下载成功，图片大小：{}kb", bytes.length / 1024);
                        return bytes;
                    }
                }
            } catch (Exception e) {
                logger.info("CI处理下载失败，回退到普通下载: {}，原因: {}", filePath, e.getMessage());
            }
        }
        // 回退到普通下载
        return getFileBytesFromUrl(filePath);
    }

    private byte[] getCosFileBytes(String filePath) throws IOException {
        return getCosFileBytes(filePath, Long.MAX_VALUE);
    }

    /**
     * COS SDK 读取字节；先看对象元数据长度，超限直接不读，避免把大对象整份拉进堆。
     */
    private byte[] getCosFileBytes(String filePath, long limit) throws IOException {
        String key = getKey(filePath);
        COSClient cosClient = getCosClient();
        COSObject cosObject = cosClient.getObject(config.getCosBucket(), key);
        // 处理下载到的流
        // 这里是直接读取，按实际情况来处理
        byte[] bytes = null;
        try {
            long contentLength = cosObject.getObjectMetadata() == null ? -1 : cosObject.getObjectMetadata().getContentLength();
            if (contentLength > limit) {
                logger.error("COS 对象超限 size={} limit={} key={}", contentLength, limit, key);
                return new byte[0];
            }
            bytes = IOUtils.toByteArray(cosObject.getObjectContent());
            if (bytes != null && bytes.length > limit) {
                logger.error("COS 对象实际大小超限 size={} limit={} key={}", bytes.length, limit, key);
                return new byte[0];
            }
        } catch (IOException e) {
            logger.error(e.getMessage());
        } finally {
            // 用完流之后一定要调用 close()
            cosObject.close();
        }
        return bytes;
    }

    public static String getContentByUrl(String ans) {
        // 入参为空或 COS 配置未就绪时直接返回空串：调用方按「无正文」处理，不能把 NPE 抛出去
        if (StringUtils.isBlank(ans) || config == null) {
            return "";
        }
        if (ans.startsWith("http")) {
            String key = getKey(ans);
            String cosUrl = config.getUnlimitedAddress() + key;
            try {
                // Hutool 对 4xx/5xx 不抛异常，COS 缺文件会把 NoSuchKey 的 XML 放进 body，不能当正文交给前端
                HttpResponse response = HttpRequest.get(cosUrl).timeout(HttpTimeout.FILE_MS).charset(StandardCharsets.UTF_8).execute();
                String body = response.body();
                if (!response.isOk() || isCosErrorXml(body)) {
                    logger.info("下载富文本失败，原始路径：{}，cos路径：{}，status：{}", ans, cosUrl, response.getStatus());
                    return "";
                }
                return body;
            } catch (Exception e) {
                logger.info("下载文件出错，原始路径：{}，cos路径：{}", ans, cosUrl, e);
                return "";
            }
        }
        return ans;
    }

    /**
     * COS GetObject 失败时返回 XML（NoSuchKey 等）。富文本正文是 HTML，用这个特征把报错挡在接口外。
     */
    private static boolean isCosErrorXml(String body) {
        if (StringUtils.isBlank(body)) {
            return false;
        }
        String trimmed = body.trim();
        return trimmed.startsWith("<?xml") && trimmed.contains("<Error>") && trimmed.contains("<Code>");
    }

    public String uploadMpVideo(Integer shId, String vid) {
        String json = HttpRequest.get("https://mp.weixin.qq.com/mp/videoplayer?action=get_mp_video_play_url&f=json&x5=0&vid=" + vid).timeout(HttpTimeout.SHORT_API_MS).execute().body();
        JSONObject result = JSON.parseObject(json);
        JSONArray urlInfo = result.getJSONArray("url_info");
        if (urlInfo != null && !urlInfo.isEmpty()) {
            String videoUrl = urlInfo.getJSONObject(urlInfo.size() - 1).getString("url");
            logger.info("=====公众号视频地址：{}", videoUrl);
            String ext = getExtByUrl(videoUrl);
            logger.info("============视频类型为：{}", ext);
            String fileName = "shy/" + shId + "/video/" + UUIDGen.getUUID() + ext;
            int contentLength = (int) HttpRequest.head(videoUrl).execute().contentLength();
            if (contentLength == 0) {
                logger.error("url:{},获取视频字节数失败！", videoUrl);
                return null;
            }
            logger.info("==========视频大小：{}mb", contentLength / 1024 / 1024);
//            Long start1 = System.currentTimeMillis();
            //获取视频字节
//            byte[] content = getVideoContent(videoUrl, 4);
//            Long end1 = System.currentTimeMillis();
//            logger.info("==========视频大小：{}mb，下载视频耗时：{}ms=======", contentLength / 1024 / 1024, end1 - start1);
            Long start = System.currentTimeMillis();
//            uploadVideo(content, fileName);
            String url = multipartUploadVideo(videoUrl, fileName, contentLength);
            Long end = System.currentTimeMillis();
            logger.info("==========视频大小：{}mb，上传视频耗时：{}ms=======", contentLength / 1024 / 1024, end - start);
//            return genKey(fileName, 2);
            return url;
        }
        return null;
    }

    public byte[] getVideoContent(String videoUrl, int threadCount, int contentLength) {
//		ThreadPoolExecutor executor = getCustomerExecutor(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        final int per = (contentLength + threadCount) / threadCount;
        byte[] content = new byte[contentLength];
        for (int i = 0; i < threadCount; i++) {
            final int finalI = i;
            IO_POOL.execute(() -> {
                InputStream stream = null;
                HttpURLConnection finalConnection = null;
                BufferedInputStream bis = null;
                ByteArrayOutputStream bos = null;
                try {
                    finalConnection = ((HttpURLConnection) new URL(videoUrl).openConnection());
                    int start = per * finalI;
                    int end = Math.min(per * (finalI + 1) - 1, contentLength - 1);
                    logger.info("第{}段，读取区间：{}-{}", finalI, start, end);
                    finalConnection.setRequestProperty("range", "bytes=" + start + "-" + end);
                    stream = finalConnection.getInputStream();
                    bis = new BufferedInputStream(stream);
                    int retain;
                    int bufferSize = 1024 * 8;
                    byte[] buffer = new byte[bufferSize];
                    bos = new ByteArrayOutputStream();
                    while ((retain = bis.read(buffer)) != -1) {
                        bos.write(buffer, 0, retain);
                    }
                    byte[] sourceBytes = bos.toByteArray();
                    synchronized (this) {
                        System.arraycopy(sourceBytes, 0, content, start, sourceBytes.length);
                    }
                } catch (Exception e) {
                    logger.error("获取视频流失败,地址：{}", videoUrl, e);
                } finally {
                    if (stream != null && bis != null) {
                        try {
                            bis.close();
                            stream.close();
                        } catch (IOException e) {
                            logger.error("", e);
                        }
                    }
                    if (bos != null) {
                        try {
                            bos.close();
                        } catch (IOException e) {
                            logger.error("", e);
                        }
                    }
                    if (finalConnection != null) {
                        finalConnection.disconnect();
                    }
                    latch.countDown();
                }
            });
        }
        try {
            // 有界等待（超时按已完成部分返回）：并行子任务若卡在外部 IO，不能让这里无限等
            if (!latch.await(HttpTimeout.PARALLEL_WAIT_MS, TimeUnit.MILLISECONDS)) {
                logger.error("=====并行处理超时（{}ms），按已完成部分返回，未完成项的结果被丢弃", HttpTimeout.PARALLEL_WAIT_MS);
            }
        } catch (InterruptedException e) {
            logger.error("线程中断！", e);
            // 恢复中断标记，不能吞掉中断信号
            Thread.currentThread().interrupt();
        }
        return content;
    }

    public String uploadUnknownFile(String picUrl, String fileName) {
        //富文本框抓取文件不带referer
        byte[] bytes = getFileBytesFromUrl(picUrl);
        String ext = getExtBySrcBytes(bytes);
        fileName = fileName + ext;
        return uploadFile(bytes, fileName);
    }

    public String getCosUploadPresignedUrl(String objectKey, long expireSecond) {
        COSClient cosClient = getCosClient();
        try {
            URL url = cosClient.generatePresignedUrl(config.getCosBucket(), objectKey, DateUtil.date(System.currentTimeMillis() + expireSecond * 1000));
            return url.toString();
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * 文件压缩 (在腾讯云处理 需要处理回调)
     * @param fileName 生成压缩包路径
     * @param prefix 需要压缩的路径
     * @param taskId 任务id
     * @return
     */
    public String fileCompress(String fileName, String prefix, Long taskId) {
        COSClient cosClient = getCosClient();
        //1.创建任务请求对象
        FileProcessRequest request = new FileProcessRequest();
        //2.添加请求参数 参数详情请见 API 接口文档
        request.setBucketName(config.getCosBucket());
        request.setTag(FileProcessJobType.FileCompress);
        FileCompressConfig fileCompressConfig = request.getOperation().getFileCompressConfig();
        fileCompressConfig.setFormat("zip");
        fileCompressConfig.setFlatten("3");
        fileCompressConfig.setPrefix(prefix);
        request.setCallBack(config.getZipCallback());
        request.setCallBackFormat("JSON");
//        request.setQueueId("pb7ece4b7aca841669dddd02278a816e6");
//        List<String> keyList = fileCompressConfig.getKey();
//        keyList.addAll(zipKeys);
        request.getOperation().setUserData(taskId.toString());
        MediaOutputObject output = request.getOperation().getOutput();
        output.setBucket(config.getCosBucket());
        output.setRegion(config.getCosRegion());
        output.setObject(fileName);
        //3.调用接口,获取任务响应对象
        FileProcessJobResponse response = cosClient.createFileProcessJob(request);
        return genKey(fileName, 1);
    }

    /**
     * 打包压缩文件 对象存储操作
     * @param shId 协会id
     * @param title 压缩包名称
     * @param attachments Map<文件名,文件路径>
     * @param taskId 任务id
     * @return
     */
    public String compressZipInCos(Integer shId, String title, Map<String, String> attachments, Long taskId) {
        //将附件拷贝到临时目录下
        String baseKey = "shy/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + shId;
        String tempKey = baseKey + "/zipTemp/" + taskId;
        for (Map.Entry<String, String> entry : attachments.entrySet()) {
            String fileName = entry.getKey();
            String filePath = entry.getValue();
            copyFile(URLUtil.decode(getKey(filePath)), tempKey + "/" + fileName);
        }
        //处理压缩包名称
        String compressTitle = "shy/" + shId + "/zip/" + CommonUtil.disposeFileName(title) + "导出-" + System.currentTimeMillis() + ".zip";
        return fileCompress(compressTitle, tempKey + "/", taskId);
    }

    public String uploadZipCos(Integer shId, String fileName, List<FormExportResult> formExportResultList, Long taskId) {
        String shKey = "shy/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + shId;
        String startKey = shKey + "/zipTemp/" + taskId + "/";
        for (FormExportResult formExportResult : formExportResultList) {
            uploadFile(formExportResult, startKey);
        }
        return fileCompress(shKey + "/zip/" + fileName + "导出-" + System.currentTimeMillis() + ".zip", startKey, taskId);
    }

    /**
     * 上传表单数据
     * @param formExportResult 表单数据
     * @param saveKey 上传路径
     */
    public void uploadFile(FormExportResult formExportResult, String saveKey) {
        //上传excel
        byte[] bytes = FormExportUtils.writeFormExcel(formExportResult);
        String title = CommonUtil.disposeFileName(formExportResult.getTitle());
        if (bytes.length > 0) {
            String key = saveKey + "/" + title + ".xlsx";
            uploadFile(bytes, key);
        }
        //处理附件
        Map<String, String> attachments = formExportResult.getAttachments();
        if (formExportResult.isNeedAttachments() && attachments != null && !attachments.isEmpty()) {
            for (Map.Entry<String, String> entry : attachments.entrySet()) {
                String sourceKey = getKey(entry.getValue());
                String destKey = saveKey + entry.getKey();
                copyFile(sourceKey, destKey);
            }
        }
    }

    public String transcodeUrl(String key) {
        COSClient client = getCosClient();
        //获取队列（须使用 queueList 中的 queueId，勿用 getRequestId：后者为接口追踪号，会触发 The queue provided is illegal）
        MediaQueueRequest queueRequest = new MediaQueueRequest();
        queueRequest.setBucketName(config.getCosBucket());
        MediaListQueueResponse queueResponse = client.describeMediaQueues(queueRequest);
        List<MediaQueueObject> queueList = queueResponse.getQueueList();
        if (queueList == null || queueList.isEmpty()) {
            throw new ValidateException("COS 媒体处理队列为空，请为该存储桶开通数据万象并确认已创建转码队列");
        }
        String queueId = resolveTranscodeQueueId(queueList);
        if (StringUtils.isBlank(queueId)) {
            throw new ValidateException("未从 COS 队列列表解析到有效的 QueueId");
        }
        return transcode(key, queueId, client);
    }

    /**
     * 优先选用转码类队列，否则取首个有效 queueId
     */
    private String resolveTranscodeQueueId(List<MediaQueueObject> queueList) {
        for (MediaQueueObject queueObject : queueList) {
            if (queueObject == null || StringUtils.isBlank(queueObject.getQueueId())) {
                continue;
            }
            if ("Transcode".equalsIgnoreCase(queueObject.getCategory())) {
                return queueObject.getQueueId();
            }
        }
        for (MediaQueueObject queueObject : queueList) {
            if (queueObject != null && StringUtils.isNotBlank(queueObject.getQueueId())) {
                return queueObject.getQueueId();
            }
        }
        return null;
    }

    public String transcode(String key, String queueId, COSClient client) {
        //1.创建任务请求对象
        MediaJobsRequest request = new MediaJobsRequest();
        //2.添加请求参数 参数详情请见api接口文档
        request.setBucketName(config.getCosBucket());
        request.setTag("Transcode");
        request.getInput().setObject(key);
        //标清 t0876739cd865042d1957d73c78f0484fb
        //高清 t0852e7ff4acd4484e99ba104f3840d3cb
        request.getOperation().setTemplateId("t0876739cd865042d1957d73c78f0484fb");
        request.getOperation().getOutput().setBucket(config.getCosBucket());
        request.getOperation().getOutput().setRegion(config.getCosRegion());
//        String newVideoUrl = key.substring(0, key.lastIndexOf(".")) + "_new" + key.substring(key.lastIndexOf("."));
        String newVideoUrl = key.substring(0, key.lastIndexOf(".")) + key.substring(key.lastIndexOf("."));
        request.getOperation().getOutput().setObject(newVideoUrl);
        request.setQueueId(queueId);
        request.setCallBack(config.getTransCallBack());
        request.setCallBackFormat("JSON");
        //3.调用接口,获取任务响应对象
        MediaJobResponse response = client.createMediaJobs(request);
        return response.getJobsDetail().getJobId();
    }

    private String multipartUploadVideo(String videoUrl, String fileName, int contentLength) {
        //如果视频小于1M，直接全部上传，无需分块
        if (contentLength < _1M) {
            byte[] content = getVideoContent(videoUrl, 4, contentLength);
            uploadFile(content, fileName);
            return genKey(fileName, 2);
        }
        String uploadId = initiateMultipartUpload(fileName);
        int partCount = 8;
        //单个分块大小
        int per = (contentLength + partCount) / partCount;
        //分块必须大于1M
        while (partCount > 0 && per < _1M) {
            partCount--;
            per = (contentLength + partCount) / partCount;
        }
        logger.info("=======cos分块上传分块数量：{}", partCount);
        CountDownLatch latch = new CountDownLatch(partCount);
        List<PartETag> tags = new ArrayList<>();
        for (int i = 0; i < partCount; i++) {
            final int finalI = i;
            int finalPer = per;
            IO_POOL.execute(() -> {
                InputStream stream = null;
                HttpURLConnection finalConnection = null;
                BufferedInputStream bis = null;
                try {
                    finalConnection = ((HttpURLConnection) new URL(videoUrl).openConnection());
                    int start = finalPer * finalI;
                    int end = Math.min(finalPer * (finalI + 1) - 1, contentLength - 1);
                    logger.info("第{}段，读取区间：{}-{}", finalI, start, end);
                    finalConnection.setRequestProperty("range", "bytes=" + start + "-" + end);
                    stream = finalConnection.getInputStream();
                    bis = new BufferedInputStream(stream);
                    uploadPart(fileName, bis, finalI, tags, uploadId, end - start + 1);
                } catch (Exception e) {
                    logger.error("视频分块上传失败！", e);
                } finally {
                    if (stream != null && bis != null) {
                        try {
                            bis.close();
                            stream.close();
                        } catch (IOException e) {
                            logger.error("", e);
                        }
                    }
                    if (finalConnection != null) {
                        finalConnection.disconnect();
                    }
                    latch.countDown();
                }
            });
        }
        try {
            // 有界等待分片下载：超时直接失败——分片没下完就合并会得到坏文件，宁可让调用方重试
            if (!latch.await(HttpTimeout.PARALLEL_WAIT_MS, TimeUnit.MILLISECONDS)) {
                throw new ValidateException("获取视频超时，请稍后重试！");
            }
            return completeMultipartUpload(fileName, tags, uploadId);
        } catch (ValidateException e) {
            throw e;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new ValidateException("获取视频失败，请稍后重试！");
        }
    }

    /**
     * 上传文件，后缀为枚举
     * @param bytes 字节数组
     * @param filePath 文件夹路径
     * @return cos地址
     */
    public String uploadFile(byte[] bytes, Integer shId, CosFilePathEnum filePath, FileSuffixEnum suffix) {
        String fileName = "shy/" + shId + filePath.getPath() + UUIDGen.getUUID() + "." + suffix.getSuffix();
        return uploadFile(bytes, fileName);
    }

    /**
     * 上传文件，后缀为字符串，适用于未知后缀，从文件名获取
     * @param bytes 字节数组
     * @param filePath 文件夹路径
     * @return cos地址
     */
    public String uploadFile(byte[] bytes, Integer shId, CosFilePathEnum filePath, String suffix) {
        String fileName = "shy/" + shId + filePath.getPath() + UUIDGen.getUUID() + "." + suffix;
        return uploadFile(bytes, fileName);
    }

    /**
     * 上传未知后缀的文件，仅限图片
     * @param bytes 字节数组
     * @param filePath 文件夹路径
     * @return cos地址
     */
    public String uploadFile(byte[] bytes, Integer shId, CosFilePathEnum filePath) {
        String fileName = "shy/" + shId + filePath.getPath() + UUIDGen.getUUID() + getExtBySrcBytes(bytes);
        return uploadFile(bytes, fileName);
    }

    /**
     * 上传带标题的文件
     * @param bytes 字节数组
     * @param title 文件标题
     * @param filePath 文件夹路径
     * @param suffix 文件后缀
     * @return cos地址
     */
    public String uploadFile(byte[] bytes, Integer shId, String title, CosFilePathEnum filePath, FileSuffixEnum suffix) {
        String fullName = "shy/" + shId + filePath.getPath() + title + "-" + System.currentTimeMillis() + "." + suffix.getSuffix();
        return uploadFile(bytes, fullName);
    }

    /**
     * 上传临时文件
     * @param bytes 字节数组
     * @param filePath 文件夹路径
     * @param suffix 文件后缀
     * @return cos地址
     */
    public String uploadTmpFile(byte[] bytes, CosFilePathEnum filePath, FileSuffixEnum suffix) {
        String fullName = "shy/tmp" + DateUtils.formatDate(new Date(), "yyyyMMdd") + filePath.getPath() + System.currentTimeMillis() + "." + suffix.getSuffix();
        return uploadFile(bytes, fullName);
    }

    /**
     * 上传富文本
     * @param content 富文本内容
     * @param shId shId
     * @return
     */
    public String uploadContent(String content, Integer shId) {
        String key = "shy/" + shId + "/fullInput/txt/" + DateUtils.formatDate(new Date(), "yyyyMMdd") + "/" + UUIDGen.getUUID() + "/fullInput-" + System.currentTimeMillis() + ".txt";
        return uploadFile(content.getBytes(StandardCharsets.UTF_8), key);
    }

    /**
     * 当key无法拆分时使用
     *
     * @param out 字节流
     * @param key 存储key
     * @return
     */
    public String uploadFile(ByteArrayOutputStream out, String key) {
        return uploadFile(out.toByteArray(), key);
    }

    public static String getFileSizeShow(Long fileSize) {
        if (fileSize != null) {
            if (fileSize < COSClientUtils._1M) {
                return BigDecimal.valueOf(fileSize / COSClientUtils._1K).setScale(2, RoundingMode.HALF_UP).floatValue() + "KB";
            } else if (fileSize < COSClientUtils._1G) {
                return BigDecimal.valueOf(fileSize / COSClientUtils._1M).setScale(2, RoundingMode.HALF_UP) + "MB";
            } else {
                return BigDecimal.valueOf(fileSize / COSClientUtils._1G).setScale(2, RoundingMode.HALF_UP) + "GB";
            }
        }
        return "0";
    }

    /**
     * 处理导出的域名 替换为不设限制的域名
     * @param urls 可能有多个url拼接
     * @return
     */
    public static String dealExportAddress(String urls) {
        if (StrUtil.isBlank(urls)) {
            return "";
        }
        if (!isUrl(urls)) {
            return urls;
        }
        if (!isCosUrl(urls)) {
            return urls;
        }
        if (urls.contains(";")) {
            urls = Arrays.stream(urls.split(";")).map(url -> StrUtil.isNotBlank(url) ? config.getUnlimitedAddress() + getKey(url) : "").collect(Collectors.joining(";"));
        } else if (urls.contains(",")) {
            urls = Arrays.stream(urls.split(",")).map(url -> StrUtil.isNotBlank(url) ? config.getUnlimitedAddress() + getKey(url) : "").collect(Collectors.joining(","));
        } else if (urls.contains("\r\n")) {
            urls = Arrays.stream(urls.split("\r\n")).map(url -> StrUtil.isNotBlank(url) ? config.getUnlimitedAddress() + getKey(url) : "").collect(Collectors.joining("\r\n"));
        } else if (urls.contains("\n")) {
            urls = Arrays.stream(urls.split("\n")).map(url -> StrUtil.isNotBlank(url) ? config.getUnlimitedAddress() + getKey(url) : "").collect(Collectors.joining("\n"));
        } else {
            urls = config.getUnlimitedAddress() + getKey(urls);
        }
        return urls;
    }

    private static boolean isCosUrl(String urls) {
        return urls.contains("/shy/");
    }

    /**
     * 是否为url
     * @param url
     * @return
     */
    public static boolean isUrl(String url) {
        if (StrUtil.isBlank(url)) {
            return false;
        }
        for (String urlPrefix : URL_PREFIX) {
            if (url.startsWith(urlPrefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 仅查询 COS 对象 Content-Length（HEAD 元数据），不下载对象正文。非本桶 /shy/ 资源返回 -1。
     */
    public long getCosObjectContentLength(String url) {
        if (StringUtils.isBlank(url) || !url.contains("/shy/")) {
            return -1L;
        }
        try {
            String key = getKey(url);
            ObjectMetadata metadata = getCosClient().getObjectMetadata(config.getCosBucket(), key);
            if (metadata != null) {
                return metadata.getContentLength();
            }
        } catch (Exception e) {
            logger.debug("getCosObjectContentLength fail url={}", url, e);
        }
        return -1L;
    }

    /**
     * 供 Jsoup 将相对路径 img 转为绝对 URL，与 {@link #getContentByUrl} 使用的 CDN 一致。
     */
    public String getHtmlParseBaseUri() {
        if (config == null || StringUtils.isBlank(config.getUnlimitedAddress())) {
            return "";
        }
        return config.getUnlimitedAddress();
    }

    public String copyFile(Integer destShId, String sourceUrl) {
        if (StringUtils.isBlank(sourceUrl)) {
            return "";
        }
        String key = getKey(sourceUrl);
        String destKey = "shy/" + destShId + "/copy/" + UUIDGen.getUUID() + "/" + getFileName(sourceUrl);
        copyFile(key, destKey);
        return genKey(destKey, 1);
    }

    public String uploadZipCos(Integer shId, String title, Map<String, String> attachments, Long taskId) {
        String shKey = "shy/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + shId;
        String startKey = shKey + "/zipTemp/" + taskId + "/";
        //处理附件
        for (Map.Entry<String, String> entry : attachments.entrySet()) {
            String sourceKey = getKey(entry.getValue());
            String destKey = startKey + entry.getKey();
            copyFile(sourceKey, destKey);
        }
        return fileCompress(shKey + "/zip/" + title + "导出-" + System.currentTimeMillis() + ".zip", startKey, taskId);
    }

    public COSClientUtils() {
    }

    public void setCosClient(final COSClient cosClient) {
        this.cosClient = cosClient;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof COSClientUtils)) return false;
        final COSClientUtils other = (COSClientUtils) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$cosClient = this.getCosClient();
        final Object other$cosClient = other.getCosClient();
        if (this$cosClient == null ? other$cosClient != null : !this$cosClient.equals(other$cosClient)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof COSClientUtils;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $cosClient = this.getCosClient();
        result = result * PRIME + ($cosClient == null ? 43 : $cosClient.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "COSClientUtils(cosClient=" + this.getCosClient() + ")";
    }
}
