package com.shy.db.service.impl;

import cn.hutool.core.util.HexUtil;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.Base64FileUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.HtmlPdfUtils;
import com.shy.common.util.WebpUtil;
import com.shy.common.util.XhyStorageUrlUtils;
import com.shy.db.dao.XhySignUpExpertMapper;
import com.shy.db.dto.ActivityExpertContractSignDto;
import com.shy.db.entity.XhyLaborContractTemplate;
import com.shy.db.entity.XhySignUpExpert;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ActivityExpertContractService;
import com.shy.db.service.ExpertService;
import com.shy.db.service.LaborContractTemplateService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.UserService;
import com.shy.db.vo.ActivityExpertContractContextVo;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.TextNode;
import org.jsoup.parser.Tag;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ActivityExpertContractServiceImpl implements ActivityExpertContractService {

    private static final String SIGNATURE_SELECTOR = "img[data-xhy-signature=expert]";
    private static final String CONTRACT_CONTENT_ID = "xhy-contract-content";
    private static final float CONTRACT_PAGE_WIDTH = 569F;
    private static final float CONTRACT_CONTENT_WIDTH = 500F;
    private static final float CONTRACT_DEFAULT_FONT_SIZE = 14F;
    private static final float CONTRACT_DEFAULT_LINE_HEIGHT = 20F;
    private static final float MAX_AUTO_PAGE_HEIGHT = 18000F;
    private static final long MAX_SINGLE_IMAGE_BYTES = 10L * 1024L * 1024L;
    private static final long MAX_TOTAL_IMAGE_BYTES = 30L * 1024L * 1024L;
    private static final BigDecimal PDF_IMAGE_PIXEL_SCALE = new BigDecimal("1");
    private static final Pattern PDF_IMAGE_STYLE_PIXEL_PATTERN = Pattern.compile(
            "(?i)(^|;)\\s*((?:min-|max-)?(?:width|height))\\s*:\\s*"
                    + "([0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)\\s*px(\\s*!important)?(?=\\s*(?:;|$))");
    private static final Pattern PDF_IMAGE_ATTRIBUTE_PIXEL_PATTERN = Pattern.compile(
            "(?i)^\\s*([0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)\\s*(px)?\\s*$");

    @Resource
    private XhySignUpExpertMapper signUpExpertMapper;
    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private ExpertService expertService;
    @Resource
    private UserService userService;
    @Resource
    private LaborContractTemplateService laborContractTemplateService;
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    public ActivityExpertContractContextVo getContext(Integer shId, Long userId, Long signUpExpertId) {
        ContractAccess access = loadAndAssertAccess(shId, userId, signUpExpertId, false);
        return buildContext(access);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityExpertContractContextVo sign(Integer shId, Long userId, ActivityExpertContractSignDto signDto) {
        ContractAccess access = loadAndAssertAccess(shId, userId, signDto.getId(), true);
        if (StringUtils.isNotBlank(access.signUpExpert.getSignedContractUrl())) {
            return buildContext(access);
        }
        assertContractRequired(access.signUpInfo);

        String signatureUrl = StringUtils.trim(signDto.getSignatureUrl());
        if (!XhyStorageUrlUtils.isOwnedActivitySignatureUrl(signatureUrl, shId, userId)) {
            throw new BizException("专家签名文件无效");
        }

        XhyLaborContractTemplate template = getEnabledTemplate(shId);
        String resolvedContent = resolveTemplateContent(template.getContent(), access);
        String signedContent = fillSignature(resolvedContent, signatureUrl);
        PdfDocumentData pdfData = buildPdfDocument(signedContent, template.getBackgroundUrl());
        float pageHeight = resolvePdfPageHeight(pdfData);
        applyPdfStyle(pdfData, pageHeight);
        byte[] pdfBytes = HtmlPdfUtils.render(pdfData.document, CONTRACT_PAGE_WIDTH, pageHeight);
        if (pdfBytes.length == 0) {
            throw new BizException("劳务合同PDF生成失败");
        }
        String contractUrl = cosClientUtils.uploadFile(pdfBytes, shId, CosFilePathEnum.PDF, FileSuffixEnum.PDF);
        if (StringUtils.isBlank(contractUrl)) {
            throw new BizException("劳务合同文件上传失败");
        }

        XhySignUpExpert update = new XhySignUpExpert();
        update.setId(access.signUpExpert.getId());
        update.setSignatureUrl(signatureUrl);
        update.setContractBackgroundUrl(template.getBackgroundUrl());
        update.setSignedContractUrl(contractUrl);
        update.setSignedContractHash(sha256(pdfBytes));
        update.setContractContent(signedContent);
        update.setContractSignedTime(new Date());
        update.setUpdateTime(new Date());
        if (signUpExpertMapper.updateContractInfo(update) != 1) {
            throw new BizException("劳务合同签署状态已变更，请重新进入");
        }

        access.signUpExpert.setSignatureUrl(update.getSignatureUrl());
        access.signUpExpert.setContractBackgroundUrl(update.getContractBackgroundUrl());
        access.signUpExpert.setSignedContractUrl(update.getSignedContractUrl());
        access.signUpExpert.setSignedContractHash(update.getSignedContractHash());
        access.signUpExpert.setContractContent(update.getContractContent());
        access.signUpExpert.setContractSignedTime(update.getContractSignedTime());
        return buildContext(access);
    }

    private ContractAccess loadAndAssertAccess(Integer shId, Long userId, Long signUpExpertId, boolean forUpdate) {
        if (shId == null || userId == null || signUpExpertId == null) {
            throw new BizException("参数错误");
        }
        XhySignUpExpert signUpExpert = forUpdate
                ? signUpExpertMapper.selectByIdForUpdate(signUpExpertId)
                : signUpExpertMapper.selectByPrimaryKey(signUpExpertId);
        if (signUpExpert == null || Boolean.TRUE.equals(signUpExpert.getDeleted())) {
            throw new BizException("未找到活动专家记录");
        }
        if (!Objects.equals(signUpExpert.getShId(), shId)) {
            throw new BizException("无权限访问该活动专家记录");
        }

        ZpExpertInfo expertInfo = expertService.getExpertById(signUpExpert.getExpertId());
        if (expertInfo == null || !Objects.equals(expertInfo.getUserId(), userId)) {
            throw new BizException("无权限访问该活动专家记录");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpExpert.getSuId());
        if (signUpInfo == null || !Objects.equals(signUpInfo.getShId(), shId)) {
            throw new BizException("未找到活动报名配置");
        }
        if (!Boolean.TRUE.equals(signUpExpert.getSignStatus())) {
            throw new BizException("请先提交专家表单");
        }
        XhyUser user = userService.getById(userId);
        if (user == null || !Objects.equals(user.getShId(), shId)) {
            throw new BizException("未找到专家用户信息");
        }
        return new ContractAccess(signUpExpert, signUpInfo, user);
    }

    private ActivityExpertContractContextVo buildContext(ContractAccess access) {
        XhySignUpExpert signUpExpert = access.signUpExpert;
        boolean signed = StringUtils.isNotBlank(signUpExpert.getSignedContractUrl());
        String content;
        String backgroundUrl;
        if (signed) {
            content = signUpExpert.getContractContent();
            backgroundUrl = signUpExpert.getContractBackgroundUrl();
        } else {
            assertContractRequired(access.signUpInfo);
            XhyLaborContractTemplate template = getEnabledTemplate(signUpExpert.getShId());
            content = resolveTemplateContent(template.getContent(), access);
            backgroundUrl = template.getBackgroundUrl();
        }

        ActivityExpertContractContextVo context = new ActivityExpertContractContextVo();
        context.setId(signUpExpert.getId());
        context.setActivityName(access.signUpInfo.getTitle());
        context.setFeeName(signUpExpert.getLaborFeeItem());
        context.setExpertTask(signUpExpert.getExpertTask());
        context.setUsername(access.user.getUsername());
        context.setAmount(signUpExpert.getLaborAmount());
        context.setBackgroundUrl(backgroundUrl);
        context.setContent(content);
        context.setSigned(signed);
        context.setExpertInvoiceEnabled(Boolean.TRUE.equals(access.signUpInfo.getExpertInvoiceEnabled()));
        context.setSignatureUrl(signUpExpert.getSignatureUrl());
        context.setSignedContractUrl(signUpExpert.getSignedContractUrl());
        context.setSignedContractHash(signUpExpert.getSignedContractHash());
        context.setSignedTime(signUpExpert.getContractSignedTime());
        return context;
    }

    private void assertContractRequired(XhySignUpInfo signUpInfo) {
        if (!Boolean.TRUE.equals(signUpInfo.getExpertContractEnabled())) {
            throw new BizException("当前活动无需签署劳务合同");
        }
    }

    private XhyLaborContractTemplate getEnabledTemplate(Integer shId) {
        XhyLaborContractTemplate template = laborContractTemplateService.getByShId(shId);
        if (template == null || !Boolean.TRUE.equals(template.getEnabled()) || StringUtils.isBlank(template.getContent())) {
            throw new BizException("协会尚未配置可用的劳务合同模板");
        }
        return template;
    }

    private String resolveTemplateContent(String templateContent, ContractAccess access) {
        Map<String, String> variables = new HashMap<>();
        variables.put("#{activityName}", StringUtils.defaultString(access.signUpInfo.getTitle()));
        variables.put("#{feeName}", StringUtils.defaultString(access.signUpExpert.getLaborFeeItem()));
        variables.put("#{expertTask}", StringUtils.defaultString(access.signUpExpert.getExpertTask()));
        variables.put("#{username}", StringUtils.defaultString(access.user.getUsername()));
        variables.put("#{amount}", formatAmount(access.signUpExpert.getLaborAmount()));
        variables.put("#{actualAmount}", formatAmount(access.signUpExpert.getActualAmount()));

        Document document = Jsoup.parseBodyFragment(templateContent);
        for (TextNode textNode : collectTextNodes(document)) {
            String text = textNode.getWholeText();
            for (Map.Entry<String, String> entry : variables.entrySet()) {
                text = text.replace(entry.getKey(), entry.getValue());
            }
            textNode.text(text);
        }
        return document.body().html();
    }

    private List<TextNode> collectTextNodes(Element root) {
        List<TextNode> result = new ArrayList<>();
        for (org.jsoup.nodes.Node child : root.childNodes()) {
            if (child instanceof TextNode) {
                result.add((TextNode) child);
            } else if (child instanceof Element) {
                result.addAll(collectTextNodes((Element) child));
            }
        }
        return result;
    }

    private String formatAmount(BigDecimal amount) {
        return amount == null ? "" : amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String fillSignature(String content, String signatureUrl) {
        Document document = Jsoup.parseBodyFragment(content);
        List<Element> signatureRegions = document.select(SIGNATURE_SELECTOR);
        if (signatureRegions.size() != 1) {
            throw new BizException("劳务合同模板签名区域无效");
        }
        Element signatureRegion = signatureRegions.get(0);
        Element signatureImage = new Element(Tag.valueOf("img"), "");
        signatureImage.attr("src", signatureUrl);
        signatureImage.attr("alt", "专家签名");
        signatureImage.attr("style", buildSignatureImageStyle(signatureRegion));
        signatureRegion.replaceWith(signatureImage);
        return document.body().html();
    }

    private String buildSignatureImageStyle(Element signatureRegion) {
        Map<String, String> styleMap = new HashMap<>();
        for (String declaration : StringUtils.defaultString(signatureRegion.attr("style")).split(";")) {
            int separator = declaration.indexOf(':');
            if (separator <= 0) {
                continue;
            }
            styleMap.put(declaration.substring(0, separator).trim().toLowerCase(Locale.ROOT),
                    declaration.substring(separator + 1).trim());
        }
        String[] allowed = {
                "display", "float", "left", "margin", "margin-bottom", "margin-left",
                "margin-right", "margin-top", "max-height", "max-width", "position", "right", "top",
                "vertical-align", "width", "height", "z-index"
        };
        StringBuilder result = new StringBuilder();
        for (String property : allowed) {
            if (StringUtils.isNotBlank(styleMap.get(property))) {
                result.append(property).append(':').append(styleMap.get(property)).append(';');
            }
        }
        if (!styleMap.containsKey("width")) {
            result.append("width:")
                    .append(normalizeSignatureDimension(signatureRegion.attr("width"), "160px"))
                    .append(';');
        }
        if (!styleMap.containsKey("height")) {
            result.append("height:")
                    .append(normalizeSignatureDimension(signatureRegion.attr("height"), "72px"))
                    .append(';');
        }
        result.append("object-fit:contain;background:#fff;");
        return result.toString();
    }

    private String normalizeSignatureDimension(String value, String defaultValue) {
        String dimension = StringUtils.trim(value);
        if (StringUtils.isBlank(dimension)) {
            return defaultValue;
        }
        return PDF_IMAGE_ATTRIBUTE_PIXEL_PATTERN.matcher(dimension).matches()
                ? dimension + (dimension.toLowerCase(Locale.ROOT).endsWith("px") ? "" : "px")
                : defaultValue;
    }

    private PdfDocumentData buildPdfDocument(String content, String backgroundUrl) {
        Document document = Jsoup.parse("<html><head></head><body></body></html>");
        document.outputSettings().prettyPrint(false).syntax(Document.OutputSettings.Syntax.xml);
        Element contractContent = document.body().appendElement("div")
                .attr("id", CONTRACT_CONTENT_ID)
                .addClass("xhy-contract-content");
        contractContent.html(content);

        Map<String, EmbeddedImage> imageCache = new HashMap<>();
        long[] totalImageBytes = {0L};
        for (Element image : contractContent.select("img[src]")) {
            normalizePdfImageDimensions(image);
            image.attr("src", toEmbeddedImage(image.attr("src"), imageCache, totalImageBytes).dataUri);
        }
        EmbeddedImage backgroundImage = StringUtils.isBlank(backgroundUrl)
                ? null
                : toEmbeddedImage(backgroundUrl, imageCache, totalImageBytes);
        document.head().appendElement("meta").attr("charset", "UTF-8");
        Element style = document.head().appendElement("style").attr("type", "text/css");
        return new PdfDocumentData(document, style, backgroundImage);
    }

    private float resolvePdfPageHeight(PdfDocumentData pdfData) {
        if (pdfData.backgroundImage != null) {
            return (float) (CONTRACT_PAGE_WIDTH * pdfData.backgroundImage.height
                    / pdfData.backgroundImage.width);
        }
        applyPdfStyle(pdfData, MAX_AUTO_PAGE_HEIGHT);
        float contentHeight = HtmlPdfUtils.measureDocumentHeight(
                pdfData.document, CONTRACT_PAGE_WIDTH, MAX_AUTO_PAGE_HEIGHT);
        if (contentHeight <= 0 || contentHeight >= MAX_AUTO_PAGE_HEIGHT - 1) {
            throw new BizException("劳务合同内容过长，无法生成PDF");
        }
        return Math.max(1F, (float) Math.ceil(contentHeight));
    }

    private void applyPdfStyle(PdfDocumentData pdfData, float pageHeight) {
        pdfData.style.text(buildPdfStyle(pdfData.backgroundImage, pageHeight));
    }

    private String buildPdfStyle(EmbeddedImage backgroundImage, float pageHeight) {
        String pageWidthCss = cssNumber(CONTRACT_PAGE_WIDTH);
        String pageHeightCss = cssNumber(pageHeight);
        String pageBackground = backgroundImage == null ? "" :
                "background-image:url('" + backgroundImage.dataUri + "');background-position:top center;"
                        + "background-repeat:no-repeat;background-size:" + pageWidthCss + "px "
                        + pageHeightCss + "px;";
        return "@page{size:" + pageWidthCss + "px " + pageHeightCss + "px;margin:0;"
                + pageBackground + "}"
                + "html,body{width:" + pageWidthCss + "px;margin:0;padding:0;"
                + "font-family:FangSong,'仿宋','仿宋_GB2312',serif;}"
                + "*{box-sizing:border-box;}"
                + ".xhy-contract-content{position:relative;width:" + cssNumber(CONTRACT_CONTENT_WIDTH)
                + "px;margin:0 auto;font-size:" + cssNumber(CONTRACT_DEFAULT_FONT_SIZE)
                + "px;line-height:" + cssNumber(CONTRACT_DEFAULT_LINE_HEIGHT / CONTRACT_DEFAULT_FONT_SIZE)
                + ";word-wrap:break-word;}"
                + ".xhy-contract-content *{margin:0;padding:0;word-wrap:break-word;}"
                + ".xhy-contract-content img{max-width:100%;height:auto;}";
    }

    private void normalizePdfImageDimensions(Element image) {
        String style = image.attr("style");
        if (StringUtils.isNotBlank(style)) {
            Matcher matcher = PDF_IMAGE_STYLE_PIXEL_PATTERN.matcher(style);
            StringBuffer normalizedStyle = new StringBuffer();
            while (matcher.find()) {
                String important = StringUtils.defaultString(matcher.group(4));
                String replacement = matcher.group(1) + matcher.group(2) + ':'
                        + scalePdfImagePixelValue(matcher.group(3)) + "px" + important;
                matcher.appendReplacement(normalizedStyle, Matcher.quoteReplacement(replacement));
            }
            matcher.appendTail(normalizedStyle);
            image.attr("style", normalizedStyle.toString());
        }
        normalizePdfImageDimensionAttribute(image, "width");
        normalizePdfImageDimensionAttribute(image, "height");
    }

    private void normalizePdfImageDimensionAttribute(Element image, String attribute) {
        if (!image.hasAttr(attribute)) {
            return;
        }
        Matcher matcher = PDF_IMAGE_ATTRIBUTE_PIXEL_PATTERN.matcher(image.attr(attribute));
        if (!matcher.matches()) {
            return;
        }
        String unit = StringUtils.defaultString(matcher.group(2));
        image.attr(attribute, scalePdfImagePixelValue(matcher.group(1)) + unit);
    }

    private String scalePdfImagePixelValue(String value) {
        return new BigDecimal(value).multiply(PDF_IMAGE_PIXEL_SCALE)
                .stripTrailingZeros().toPlainString();
    }

    private String cssNumber(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
    }

    private EmbeddedImage toEmbeddedImage(String url, Map<String, EmbeddedImage> imageCache,
                                          long[] totalImageBytes) {
        if (!XhyStorageUrlUtils.isTrustedStorageUrl(url)) {
            throw new BizException("劳务合同包含无效图片地址");
        }
        if (imageCache.containsKey(url)) {
            return imageCache.get(url);
        }
        long objectSize = cosClientUtils.getCosObjectContentLength(url);
        if (objectSize > MAX_SINGLE_IMAGE_BYTES) {
            throw new BizException("劳务合同单张图片不能超过10MB");
        }
        byte[] imageBytes = cosClientUtils.getFileBytesFromUrl(url);
        if (imageBytes == null || imageBytes.length == 0 || imageBytes.length > MAX_SINGLE_IMAGE_BYTES) {
            throw new BizException("劳务合同图片读取失败或超过10MB");
        }
        String extension = Base64FileUtils.getExtByFileHeader(imageBytes);
        if (".webp".equalsIgnoreCase(extension)) {
            imageBytes = WebpUtil.webp2Jpg(imageBytes, "jpg");
            extension = ".jpg";
        }
        String mimeType = imageMimeType(extension);
        totalImageBytes[0] += imageBytes.length;
        if (totalImageBytes[0] > MAX_TOTAL_IMAGE_BYTES) {
            throw new BizException("劳务合同图片合计不能超过30MB");
        }
        BufferedImage image = readImage(imageBytes);
        String dataUri = "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(imageBytes);
        EmbeddedImage embeddedImage = new EmbeddedImage(dataUri, image.getWidth(), image.getHeight());
        imageCache.put(url, embeddedImage);
        return embeddedImage;
    }

    private BufferedImage readImage(byte[] imageBytes) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
                throw new BizException("劳务合同图片读取失败");
            }
            return image;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("劳务合同图片读取失败");
        }
    }

    private String imageMimeType(String extension) {
        if (".jpg".equalsIgnoreCase(extension) || ".jpeg".equalsIgnoreCase(extension)) {
            return "image/jpeg";
        }
        if (".png".equalsIgnoreCase(extension)) {
            return "image/png";
        }
        if (".gif".equalsIgnoreCase(extension)) {
            return "image/gif";
        }
        if (".bmp".equalsIgnoreCase(extension)) {
            return "image/bmp";
        }
        throw new BizException("劳务合同仅支持常见图片格式");
    }

    private String sha256(byte[] bytes) {
        try {
            return HexUtil.encodeHexStr(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (Exception e) {
            throw new BizException("劳务合同摘要生成失败");
        }
    }

    private static final class ContractAccess {
        private final XhySignUpExpert signUpExpert;
        private final XhySignUpInfo signUpInfo;
        private final XhyUser user;

        private ContractAccess(XhySignUpExpert signUpExpert, XhySignUpInfo signUpInfo, XhyUser user) {
            this.signUpExpert = signUpExpert;
            this.signUpInfo = signUpInfo;
            this.user = user;
        }
    }

    private static final class PdfDocumentData {
        private final Document document;
        private final Element style;
        private final EmbeddedImage backgroundImage;

        private PdfDocumentData(Document document, Element style, EmbeddedImage backgroundImage) {
            this.document = document;
            this.style = style;
            this.backgroundImage = backgroundImage;
        }
    }

    private static final class EmbeddedImage {
        private final String dataUri;
        private final int width;
        private final int height;

        private EmbeddedImage(String dataUri, int width, int height) {
            this.dataUri = dataUri;
            this.width = width;
            this.height = height;
        }
    }
}
