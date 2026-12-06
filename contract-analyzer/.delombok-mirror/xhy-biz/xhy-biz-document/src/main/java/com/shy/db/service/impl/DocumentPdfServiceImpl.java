package com.shy.db.service.impl;

import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.BizException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.HtmlPdfUtils;
import com.shy.db.dao.XhyOfficialDocumentMapper;
import com.shy.db.dao.XhyOfficialDocumentTemplateMapper;
import com.shy.db.entity.XhyOfficialDocument;
import com.shy.db.entity.XhyOfficialDocumentTemplate;
import com.shy.db.service.DocumentPdfService;
import com.shy.db.service.support.DocumentHtmlSupport;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Objects;

/**
 * 公文出件实现。渲染口径与预览完全共用 {@link DocumentHtmlSupport}，保证"预览=成稿"。
 */
@Service
public class DocumentPdfServiceImpl implements DocumentPdfService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocumentPdfServiceImpl.class);
    @Resource
    private XhyOfficialDocumentMapper documentMapper;
    @Resource
    private XhyOfficialDocumentTemplateMapper templateMapper;
    @Resource
    private DocumentHtmlSupport documentHtmlSupport;
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getOrCreatePdf(Integer shId, Long docId) {
        XhyOfficialDocument document = loadDocument(shId, docId);
        // 幂等：正式件已生成就直接用，绝不重渲染覆盖（二期「已盖章件不得被重新生成顶掉」靠这条）
        if (StringUtils.isNotBlank(document.getPdfUrl())) {
            return document.getPdfUrl();
        }
        XhyOfficialDocumentTemplate template = loadTemplate(shId, document.getTemplateId());
        String html = renderHtml(document, template);
        byte[] pdfBytes = renderPdf(html);
        AssertUtils.error(pdfBytes == null || pdfBytes.length == 0, "公文 PDF 生成失败，请稍后重试");
        String pdfUrl = cosClientUtils.uploadFile(pdfBytes, shId, CosFilePathEnum.DOCUMENT, FileSuffixEnum.PDF);
        AssertUtils.error(StringUtils.isBlank(pdfUrl), "公文 PDF 生成失败，请稍后重试");
        savePdfUrl(shId, docId, pdfUrl);
        log.info("公文出件完成 shId={} docId={}", shId, docId);
        return pdfUrl;
    }

    /**
     * 渲染完整 HTML（含变量替换与清洗）；仅供本类出件使用，不对外暴露
     */
    private String renderHtml(XhyOfficialDocument document, XhyOfficialDocumentTemplate template) {
        AssertUtils.error(template == null, StringUtils.isBlank(document.getPdfUrl()) ? "请先配置公文模板" : "原模板已删除，请指定模板后重新生成");
        String content = documentHtmlSupport.resolveContent(document.getContentUrl(), null);
        return documentHtmlSupport.render(document, template, content);
    }

    /**
     * 渲染 PDF：固定 A4 页面尺寸，短公文自然只出一页，长公文由渲染器自动分页。
     * <p>
     * 不先 measure 高度再加高页面：页面高度既然固定成 A4，"内容不足一页"本来就不会多出空白页，
     * 而 measure 是一次完整布局，等于把渲染成本翻倍（公文常见一两千字，这层开销没必要）。
     */
    private byte[] renderPdf(String html) {
        Document jsoupDocument = Jsoup.parse(html);
        jsoupDocument.outputSettings().prettyPrint(false);
        try {
            return HtmlPdfUtils.renderSimple(jsoupDocument, DocumentHtmlSupport.PAGE_WIDTH_PX, DocumentHtmlSupport.MIN_PAGE_HEIGHT_PX);
        } catch (BizException e) {
            // 公共类的文案是"承诺书生成失败"，透给用户会莫名其妙；不改公共类，这里统一改写
            log.error("公文 PDF 渲染失败", e);
            throw new BizException("公文 PDF 生成失败，请稍后重试");
        }
    }

    /**
     * 回写 pdf_url：只在仍为空时写，防止并发把已生成的正式件顶掉
     */
    private void savePdfUrl(Integer shId, Long docId, String pdfUrl) {
        XhyOfficialDocument update = new XhyOfficialDocument();
        update.setPdfUrl(pdfUrl);
        ZPExample example = new ZPExample(XhyOfficialDocument.class);
        example.and().andEqualTo("id", docId).andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("pdfUrl", "");
        int rows = documentMapper.updateByExampleSelective(update, example);
        if (rows == 0) {
            // 已被别的请求写过：保持原值，不覆盖
            log.info("公文 pdf_url 已被其它请求写入，跳过回写 docId={}", docId);
        }
    }

    private XhyOfficialDocument loadDocument(Integer shId, Long docId) {
        AssertUtils.error(docId == null, "公文不存在");
        XhyOfficialDocument document = documentMapper.selectByPrimaryKey(docId);
        // 主键查询不带租户，这里必须显式核对 shId 与软删
        AssertUtils.error(document == null || Boolean.TRUE.equals(document.getDeleted()) || !Objects.equals(document.getShId(), shId), "公文不存在");
        return document;
    }

    private XhyOfficialDocumentTemplate loadTemplate(Integer shId, Long templateId) {
        if (templateId == null || templateId <= 0) {
            return null;
        }
        ZPExample example = new ZPExample(XhyOfficialDocumentTemplate.class);
        example.and().andEqualTo("id", templateId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return templateMapper.selectOneByExample(example);
    }
}
