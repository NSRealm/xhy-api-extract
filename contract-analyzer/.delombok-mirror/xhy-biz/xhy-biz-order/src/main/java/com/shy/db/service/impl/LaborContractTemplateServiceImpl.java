package com.shy.db.service.impl;

import com.shy.common.exception.BizException;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.XhyStorageUrlUtils;
import com.shy.db.dao.XhyLaborContractTemplateMapper;
import com.shy.db.dto.LaborContractTemplateSaveDto;
import com.shy.db.entity.XhyLaborContractTemplate;
import com.shy.db.service.LaborContractTemplateService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.regex.Pattern;

@Service
public class LaborContractTemplateServiceImpl implements LaborContractTemplateService {

    private static final int DEFAULT_TEMPLATE_SH_ID = 0;
    private static final int MAX_CONTENT_LENGTH = 1_000_000;
    private static final String SIGNATURE_SELECTOR = "img[data-xhy-signature=expert]";
    private static final String SIGNATURE_PLACEHOLDER_URL =
            "https://static.xiehuiyi.com/xiehuiyi/comImgDemo.jpg"
                    + "?imageMogr2/thumbnail/400x180!/bright/100"
                    + "|watermark/2/text/5LiT5a62562-5ZCN"
                    + "/fontsize/80/gravity/center/dx/0/dy/0";
    private static final Pattern UNSAFE_STYLE_PATTERN = Pattern.compile(
            "(?i)(expression\\s*\\(|javascript\\s*:|vbscript\\s*:|behavior\\s*:|-moz-binding|@import|url\\s*\\()");

    @Resource
    private XhyLaborContractTemplateMapper laborContractTemplateMapper;

    @Override
    public XhyLaborContractTemplate getByShId(Integer shId) {
        if (shId == null) {
            throw new BizException("协会ID不能为空");
        }
        ZPExample example = new ZPExample(XhyLaborContractTemplate.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        return laborContractTemplateMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyLaborContractTemplate save(LaborContractTemplateSaveDto saveDto) {
        String backgroundUrl = StringUtils.trimToNull(saveDto.getBackgroundUrl());
        validateBackgroundUrl(backgroundUrl);

        String originalContent = StringUtils.defaultString(saveDto.getContent()).trim();
        if (originalContent.length() > MAX_CONTENT_LENGTH) {
            throw new BizException("合同模板内容过长");
        }
        String sanitizedContent = sanitizeHtml(originalContent);
        validateContentImageUrls(sanitizedContent);
        if (Boolean.TRUE.equals(saveDto.getEnabled())) {
            if (StringUtils.isBlank(sanitizedContent)) {
                throw new BizException("请填写合同模板正文");
            }
            int signatureCount = Jsoup.parseBodyFragment(sanitizedContent).select(SIGNATURE_SELECTOR).size();
            if (signatureCount != 1) {
                throw new BizException("启用劳务合同模板时必须且只能设置一个专家签名区域");
            }
        }

        XhyLaborContractTemplate template = getByShId(saveDto.getShId());
        boolean creating = template == null;
        Date now = new Date();
        if (creating) {
            template = new XhyLaborContractTemplate();
            template.setId(SequenceUtils.getLongSequence());
            template.setShId(saveDto.getShId());
            template.setCreateTime(now);
            template.setDeleted(false);
        }
        template.setBackgroundUrl(backgroundUrl);
        template.setContent(sanitizedContent);
        template.setEnabled(Boolean.TRUE.equals(saveDto.getEnabled()));
        template.setUpdateTime(now);

        if (creating) {
            laborContractTemplateMapper.insertSelective(template);
        } else {
            laborContractTemplateMapper.updateByPrimaryKey(template);
        }
        return template;
    }

    @EventListener(ChamberInitEvent.class)
    public void initLaborContractTemplate(ChamberInitEvent event) {
        Integer shId = event.getChamberBo().getId();
        if (getByShId(shId) != null) {
            return;
        }

        XhyLaborContractTemplate defaultTemplate = getByShId(DEFAULT_TEMPLATE_SH_ID);
        if (defaultTemplate == null || StringUtils.isBlank(defaultTemplate.getContent())) {
            throw new BizException("默认劳务合同模板未配置");
        }

        Date now = new Date();
        XhyLaborContractTemplate template = new XhyLaborContractTemplate();
        template.setId(SequenceUtils.getLongSequence());
        template.setShId(shId);
        template.setContent(defaultTemplate.getContent());
        template.setEnabled(true);
        template.setCreateTime(now);
        template.setUpdateTime(now);
        template.setDeleted(false);
        laborContractTemplateMapper.insertSelective(template);
    }

    private void validateBackgroundUrl(String backgroundUrl) {
        if (backgroundUrl == null) {
            return;
        }
        if (!XhyStorageUrlUtils.isTrustedStorageUrl(backgroundUrl)) {
            throw new BizException("合同背景图地址格式不正确");
        }
    }

    private void validateContentImageUrls(String content) {
        if (StringUtils.isBlank(content)) {
            return;
        }
        for (Element image : Jsoup.parseBodyFragment(content).select("img[src]")) {
            if (isSignaturePlaceholderImage(image)) {
                continue;
            }
            if (!XhyStorageUrlUtils.isTrustedStorageUrl(image.attr("src"))) {
                throw new BizException("合同模板正文图片必须使用协会易文件地址");
            }
        }
    }

    private boolean isSignaturePlaceholderImage(Element image) {
        return "expert".equals(image.attr("data-xhy-signature"))
                && SIGNATURE_PLACEHOLDER_URL.equals(image.attr("src"));
    }

    private String sanitizeHtml(String html) {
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
