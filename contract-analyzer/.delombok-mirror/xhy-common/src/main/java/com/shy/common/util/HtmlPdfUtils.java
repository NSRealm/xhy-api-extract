package com.shy.common.util;

import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder;
import com.openhtmltopdf.pdfboxout.PdfBoxRenderer;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.render.Box;
import com.shy.common.exception.BizException;
import org.jsoup.helper.W3CDom;
import org.jsoup.nodes.Document;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public final class HtmlPdfUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(HtmlPdfUtils.class);
    private static final String[] FONT_ALIASES = {"FangSong", "仿宋", "仿宋_GB2312", "方正小标宋简体", "宋体", "SimSun", "NSimSun", "Songti SC", "微软雅黑", "Microsoft YaHei", "Microsoft YaHei UI", "PingFang SC", "Hiragino Sans GB", "楷体", "楷体_GB2312", "SimKai", "KaiTi", "黑体", "SimHei", "隶书", "SimLi", "xhy-font-hwxk"};

    private HtmlPdfUtils() {
    }

    /**
     * 按指定 CSS 像素尺寸渲染 PDF，避免业务合同被固定成 A4。
     */
    public static byte[] render(Document document, float pageWidthPx, float pageHeightPx) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = createBuilder(document, pageWidthPx, pageHeightPx);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("劳务合同PDF生成失败", e);
            throw new BizException("劳务合同PDF生成失败");
        }
    }

    /**
     * 在指定页面宽度下测量完整文档的实际排版高度。
     */
    public static float measureDocumentHeight(Document document, float pageWidthPx, float maxPageHeightPx) {
        try (PdfBoxRenderer renderer = createBuilder(document, pageWidthPx, maxPageHeightPx).buildPdfRenderer()) {
            renderer.layout();
            Box box = renderer.getRootBox();
            int dotsPerPixel = renderer.getSharedContext().getDotsPerPixel();
            return (box.getAbsY() + box.getHeight()) / (float) dotsPerPixel;
        } catch (Exception e) {
            log.error("劳务合同PDF高度计算失败", e);
            throw new BizException("劳务合同PDF生成失败");
        }
    }

    /**
     * 轻量渲染：只注册少量中文字体别名。
     * 默认 render 会为 20 多个别名逐个注册字体，每次都要解析字体文件，模板签署这类短文档会明显变慢。
     */
    public static byte[] renderSimple(Document document, float pageWidthPx, float pageHeightPx) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = createSimpleBuilder(document, pageWidthPx, pageHeightPx);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("承诺书PDF生成失败", e);
            throw new BizException("承诺书生成失败，请重试");
        }
    }

    /**
     * 轻量高度测量，与 renderSimple 使用同一套字体。
     */
    public static float measureSimpleDocumentHeight(Document document, float pageWidthPx, float maxPageHeightPx) {
        try (PdfBoxRenderer renderer = createSimpleBuilder(document, pageWidthPx, maxPageHeightPx).buildPdfRenderer()) {
            renderer.layout();
            Box box = renderer.getRootBox();
            int dotsPerPixel = renderer.getSharedContext().getDotsPerPixel();
            return (box.getAbsY() + box.getHeight()) / (float) dotsPerPixel;
        } catch (Exception e) {
            log.error("承诺书PDF高度计算失败", e);
            throw new BizException("承诺书生成失败，请重试");
        }
    }

    private static PdfRendererBuilder createSimpleBuilder(Document document, float pageWidthPx, float pageHeightPx) {
        PdfRendererBuilder builder = new PdfRendererBuilder();
        // 只保留模板实际会用到的几个别名，避免重复解析字体
        for (String fontAlias : new String[] {"xhy-simfang", "宋体", "微软雅黑"}) {
            builder.useFont(HtmlPdfUtils::openChineseFont, fontAlias);
        }
        builder.useFastMode();
        builder.useDefaultPageSize(pageWidthPx / 96.0F, pageHeightPx / 96.0F, BaseRendererBuilder.PageSizeUnits.INCHES);
        builder.withW3cDocument(new W3CDom().fromJsoup(document), null);
        return builder;
    }

    private static PdfRendererBuilder createBuilder(Document document, float pageWidthPx, float pageHeightPx) {
        PdfRendererBuilder builder = new PdfRendererBuilder();
        for (String fontAlias : FONT_ALIASES) {
            builder.useFont(HtmlPdfUtils::openChineseFont, fontAlias);
        }
        builder.useFastMode();
        builder.useDefaultPageSize(pageWidthPx / 96.0F, pageHeightPx / 96.0F, BaseRendererBuilder.PageSizeUnits.INCHES);
        builder.withW3cDocument(new W3CDom().fromJsoup(document), null);
        return builder;
    }

    private static InputStream openChineseFont() {
        InputStream inputStream = HtmlPdfUtils.class.getClassLoader().getResourceAsStream("simfang.ttf");
        if (inputStream == null) {
            throw new BizException("未找到合同PDF中文字体");
        }
        return inputStream;
    }
}
