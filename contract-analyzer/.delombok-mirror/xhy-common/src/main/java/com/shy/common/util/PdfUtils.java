package com.shy.common.util;

import cn.hutool.core.io.IoUtil;
import com.lowagie.text.Document;
import com.shy.common.enums.Constants;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.xmlbeans.XmlCursor;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTR;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STBrType;
import com.lowagie.text.*;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfWriter;
import javax.imageio.ImageIO;
import javax.xml.namespace.QName;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/5/20
 */
public class PdfUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PdfUtils.class);
    /**
     * 电子会刊用于翻页展示，限制最长边像素，避免超大页面按 144 DPI 渲染耗尽堆内存
     */
    private static final int MAX_RENDER_EDGE = 3000;

    public static byte[] imageBytesToPdf(List<byte[]> imageBytes) {
        ByteArrayOutputStream bos = null;
        PDDocument document = null;
        PDPageContentStream contentStream;
        try {
            document = new PDDocument();
            bos = new ByteArrayOutputStream();
            int i = 1;
            for (byte[] imageByte : imageBytes) {
                PDImageXObject imageObject = PDImageXObject.createFromByteArray(document, imageByte, "image" + i++);
                float imageHeight = imageObject.getHeight();
                float imageWidth = imageObject.getWidth();
                PDPage page = null;
                if (imageHeight < imageWidth) {
                    //横板
                    PDRectangle rectangle = new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
                    page = new PDPage(rectangle);
                    page.setRotation(90);
                } else {
                    //竖版
                    page = new PDPage(PDRectangle.A4);
                }
                document.addPage(page);
                contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true);
                float pageHeight = page.getMediaBox().getHeight();
                float pageWidth = page.getMediaBox().getWidth();
                // 计算宽高比
                double aspectRatio = imageWidth / imageHeight;
                // 计算新尺寸
                // 计算缩放因子和新尺寸
                double scaleFactor;
                float newImageWidth;
                float newImageHeight;
                if (aspectRatio >= (pageWidth / pageHeight)) {
                    scaleFactor = pageWidth / imageWidth;
                    newImageWidth = pageWidth;
                    newImageHeight = (float) (imageHeight * scaleFactor);
                } else {
                    scaleFactor = pageHeight / imageHeight;
                    newImageWidth = (float) (imageWidth * scaleFactor);
                    newImageHeight = pageHeight;
                }
                // 计算图片在页面中的位置
                float centerX = (pageWidth - newImageWidth) / 2;
                float centerY = (pageHeight - newImageHeight) / 2;
                contentStream.drawImage(imageObject, centerX, centerY, newImageWidth, newImageHeight);
                contentStream.setHorizontalScaling(200);
                IoUtil.close(contentStream);
            }
            document.save(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return new byte[0];
        } finally {
            IoUtil.close(document);
            IoUtil.close(bos);
        }
    }

    public static File[] pdfToImg(byte[] fileBytes) {
        List<File> imgList = new ArrayList<>();
        try (PDDocument document = PDDocument.load(fileBytes)) {
            PDFRenderer renderer = new PDFRenderer(document);
            int pages = document.getNumberOfPages();
            log.info("======pdf总页数：{}", pages);
            for (int i = 0; i < pages; i++) {
                try {
                    log.info("======pdf生成第：{}页", i + 1);
                    File imgFile = File.createTempFile(UUIDGen.getUUID(), Constants.IMG_EXT_PNG);
                    PDRectangle box = document.getPage(i).getCropBox();
                    float maxSide = Math.max(box.getWidth(), box.getHeight());
                    // 长边超过上限时等比降低 DPI，普通 A4 页面仍保持 144 DPI
                    float dpi = Math.min(144.0F, MAX_RENDER_EDGE * 72.0F / maxSide);
                    BufferedImage bufferedImage = renderer.renderImageWithDPI(i, dpi);
                    ImageIO.write(bufferedImage, Constants.PNG, imgFile);
                    bufferedImage.flush();
                    imgList.add(imgFile);
                } catch (Exception ex) {
                    log.error("生成第{}页图片失败: {}", i + 1, ex.getMessage(), ex);
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return imgList.toArray(new File[0]);
    }

    /**
     * word转pdf
     * @param wordBytes word字节数组
     * @param throwException 是否抛出异常
     * @return
     */
    public static byte[] wordToPdf(byte[] wordBytes, boolean throwException) {
        ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
        Document pdfDocument = new Document();
        try (
            ByteArrayInputStream wordInputStream = new ByteArrayInputStream(wordBytes);
            XWPFDocument document = new XWPFDocument(wordInputStream)) {
            PdfWriter.getInstance(pdfDocument, pdfOutputStream);
            pdfDocument.open();
            // 设置中文字体
            BaseFont baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            Font normalFont = new Font(baseFont, 12, Font.NORMAL);
            Font boldFont = new Font(baseFont, 12, Font.BOLD);
            Font titleFont = new Font(baseFont, 16, Font.BOLD);
            // 转换各种元素
            convertDocumentElements(document, pdfDocument, normalFont, boldFont, titleFont);
            pdfDocument.close();
            return pdfOutputStream.toByteArray();
        } catch (Exception e) {
            if (throwException) {
                throw new RuntimeException("Word转PDF失败", e);
            }
            log.error("Word转PDF失败", e);
            return null;
        }
    }

    private static void convertDocumentElements(XWPFDocument document, Document pdfDocument, Font normalFont, Font boldFont, Font titleFont) throws Exception {
        // 处理所有主体内容（段落、表格等）
        for (IBodyElement element : document.getBodyElements()) {
            if (element instanceof XWPFParagraph) {
                convertParagraph((XWPFParagraph) element, pdfDocument, normalFont, boldFont, titleFont);
            } else if (element instanceof XWPFTable) {
                convertTable((XWPFTable) element, pdfDocument, normalFont);
            }
        }
    }

    private static void convertParagraph(XWPFParagraph paragraph, Document pdfDocument, Font normalFont, Font boldFont, Font titleFont) throws DocumentException {
        // 按 OOXML 子节点顺序抽取文本，保留手动换行(w:br/w:cr)、制表符及单元格内多段之间的结构
        String raw = extractParagraphTextPreserveBreaks(paragraph);
        if (raw == null) {
            raw = "";
        }
        if (raw.trim().isEmpty() && !raw.contains("\n") && !raw.contains("\f")) {
            return;
        }
        Font font = normalFont;
        String style = paragraph.getStyle();
        if (style != null && (style.contains("Heading") || style.contains("Title"))) {
            font = titleFont;
        } else if (isBold(paragraph)) {
            font = boldFont;
        }
        int alignment = paragraphAlignmentToElement(paragraph);
        // 分页符：拆成多页上的段落，避免整段被压成一行
        String[] pageParts = raw.split("\f", -1);
        for (int i = 0; i < pageParts.length; i++) {
            if (i > 0) {
                pdfDocument.newPage();
            }
            pdfDocument.add(toOpenPdfParagraphWithBreaks(pageParts[i], font, alignment));
        }
    }

    /**
     * 段落内按文档顺序解析每个 w:r：交织的 w:t / w:br / w:cr / w:tab，避免 getText() 吞掉换行。
     */
    private static String extractParagraphTextPreserveBreaks(XWPFParagraph paragraph) {
        StringBuilder sb = new StringBuilder();
        for (XWPFRun run : paragraph.getRuns()) {
            appendRunContentInDocumentOrder(sb, run);
        }
        return sb.toString();
    }

    private static void appendRunContentInDocumentOrder(StringBuilder sb, XWPFRun run) {
        CTR ctr = run.getCTR();
        if (ctr == null) {
            appendRunTextFallback(sb, run);
            return;
        }
        boolean visitedChild = false;
        XmlCursor cursor = null;
        try {
            cursor = ctr.newCursor();
            if (cursor.toFirstChild()) {
                visitedChild = true;
                do {
                    QName name = cursor.getName();
                    if (name == null) {
                        continue;
                    }
                    String local = name.getLocalPart();
                    if ("t".equals(local)) {
                        String v = cursor.getTextValue();
                        if (v != null) {
                            sb.append(v);
                        }
                    } else if ("br".equals(local)) {
                        appendBrBreak(sb, cursor.getObject());
                    } else if ("cr".equals(local)) {
                        sb.append('\n');
                    } else if ("tab".equals(local)) {
                        sb.append('\t');
                    }
                } while (cursor.toNextSibling());
            }
        } catch (Exception e) {
            log.debug("按序解析 w:r 内容失败，使用 POI 默认文本: {}", e.toString());
        } finally {
            if (cursor != null) {
                cursor.dispose();
            }
        }
        if (!visitedChild) {
            appendRunTextFallback(sb, run);
        }
    }

    private static void appendBrBreak(StringBuilder sb, Object brNode) {
        if (!(brNode instanceof CTBr)) {
            sb.append('\n');
            return;
        }
        CTBr br = (CTBr) brNode;
        if (br.isSetType() && STBrType.PAGE.equals(br.getType())) {
            sb.append('\f');
        } else {
            sb.append('\n');
        }
    }

    private static void appendRunTextFallback(StringBuilder sb, XWPFRun run) {
        String t = run.getText(0);
        if (t != null) {
            sb.append(t);
        }
    }

    private static int paragraphAlignmentToElement(XWPFParagraph paragraph) {
        if (paragraph.getAlignment() == ParagraphAlignment.CENTER) {
            return Element.ALIGN_CENTER;
        }
        if (paragraph.getAlignment() == ParagraphAlignment.RIGHT) {
            return Element.ALIGN_RIGHT;
        }
        if (paragraph.getAlignment() == ParagraphAlignment.BOTH) {
            return Element.ALIGN_JUSTIFIED;
        }
        return Element.ALIGN_LEFT;
    }

    /**
     * OpenPDF 中单字符串内的 '\n' 不会自动断行，需用 {@link Chunk#NEWLINE} 拼段。
     */
    private static Paragraph toOpenPdfParagraphWithBreaks(String text, Font font, int alignment) throws DocumentException {
        Paragraph pdfParagraph = new Paragraph();
        pdfParagraph.setAlignment(alignment);
        if (text == null) {
            text = "";
        }
        String normalized = text.replace("\t", "    ");
        String[] lines = normalized.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                pdfParagraph.add(Chunk.NEWLINE);
            }
            pdfParagraph.add(new Chunk(lines[i], font));
        }
        return pdfParagraph;
    }

    /**
     * 单元格内多个 Word 段落之间补换行，与 Word 中「回车分段」观感一致。
     */
    private static String extractCellTextPreserveBreaks(XWPFTableCell cell) {
        List<XWPFParagraph> paragraphs = cell.getParagraphs();
        if (paragraphs == null || paragraphs.isEmpty()) {
            return cell.getText() != null ? cell.getText() : "";
        }
        StringBuilder sb = new StringBuilder();
        for (XWPFParagraph p : paragraphs) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(extractParagraphTextPreserveBreaks(p));
        }
        return sb.toString();
    }

    private static boolean isBold(XWPFParagraph paragraph) {
        // 简单判断是否粗体
        for (XWPFRun run : paragraph.getRuns()) {
            if (run.isBold()) {
                return true;
            }
        }
        return false;
    }

    private static void convertTable(XWPFTable table, Document pdfDocument, Font font) throws DocumentException {
        if (table.getNumberOfRows() == 0) {
            return;
        }
        // 确定列数
        int columns = table.getRow(0).getTableCells().size();
        com.lowagie.text.pdf.PdfPTable pdfTable = new com.lowagie.text.pdf.PdfPTable(columns);
        for (XWPFTableRow row : table.getRows()) {
            for (XWPFTableCell cell : row.getTableCells()) {
                String cellText = extractCellTextPreserveBreaks(cell);
                com.lowagie.text.pdf.PdfPCell pdfCell = new com.lowagie.text.pdf.PdfPCell(toOpenPdfParagraphWithBreaks(cellText, font, Element.ALIGN_LEFT));
                pdfTable.addCell(pdfCell);
            }
        }
        pdfDocument.add(pdfTable);
    }
}
