package com.shy.common.util;

import cn.hutool.core.util.CharUtil;
import com.microsoft.schemas.office.office.CTLock;
import com.microsoft.schemas.vml.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.apache.poi.ooxml.POIXMLDocumentPart;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.officeDocument.x2006.sharedTypes.STTrueFalse;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class WatermarkUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WatermarkUtil.class);
    @Resource
    private COSClientUtils cosClientUtils;
    public static String WATER_MARK_FLAG = "_watermark";

    public String addWaterMark(String fileUrl, String watermarkText, int waterNum) {
        log.info("=======开始添加水印：{}，{}", fileUrl, watermarkText);
        String key = COSClientUtils.getKey(fileUrl);
        String suffix = key.substring(key.lastIndexOf(".") + 1);
        String newKey = key.substring(0, key.lastIndexOf(".")) + WATER_MARK_FLAG + "." + suffix;
        if ("pdf".equals(suffix)) {
            return addWaterMarkToPdf(fileUrl, watermarkText, newKey, waterNum);
        } else if ("docx".equals(suffix)) {
            return addWaterMarkToDocx(fileUrl, watermarkText, newKey, waterNum);
        } else if ("xlsx".equals(suffix)) {
//            return addWaterMarkToExcel(fileUrl, watermarkText, newKey, waterNum);
            return "";
        } else {
            return "";
        }
    }

    private int calStringLen(String watermarkText) {
        int count = 0;
        if (CommonUtil.isNotBlank(watermarkText)) {
            for (int i = 0; i < watermarkText.length(); i++) {
                if (CharUtil.isNumber(watermarkText.charAt(i)) || CharUtil.isLetter(watermarkText.charAt(i))) {
                    count += 1;
                } else {
                    count += 2;
                }
            }
        }
        return count;
    }

    public String addWaterMarkToPdf(String pdfUrl, String watermarkText, String newKey, int waterNum) {
        if (CommonUtil.isBlank(watermarkText)) {
            return "";
        }
        PDDocument document = null;
        ByteArrayOutputStream out = null;
        String newUrl = "";
        try {
            document = PDDocument.load(cosClientUtils.getFileBytesFromUrl(pdfUrl));
            int pageCount = document.getNumberOfPages();
            PDPageContentStream cs = null;
            boolean success = false;
            PDType0Font font = PDType0Font.load(document, this.getClass().getClassLoader().getResourceAsStream("simfang.ttf"));
            for (int i = 0; i < pageCount; i++) {
                PDPage page = document.getPage(i);
                try {
                    cs = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true);
                    //计算宽度
                    float width = page.getRotation() == 90 || page.getRotation() == 270 ? page.getMediaBox().getHeight() : page.getMediaBox().getWidth();
                    float height = page.getRotation() == 90 || page.getRotation() == 270 ? page.getMediaBox().getWidth() : page.getMediaBox().getHeight();
                    float fontSize = width * 3 / calStringLen(watermarkText);
                    PDExtendedGraphicsState r0 = new PDExtendedGraphicsState();
                    // 水印透明度
                    r0.setNonStrokingAlphaConstant(0.2F);
                    r0.setAlphaSourceFlag(true);
                    cs.setGraphicsStateParameters(r0);
                    //水印颜色
                    cs.beginText();
                    cs.setFont(font, fontSize);
                    //角度
                    double rate = Math.toDegrees(Math.atan2(height, width));
                    for (int k = 0; k < waterNum; k++) {
                        //判断当前页面的转向度
                        if (page.getRotation() == 0) {
                            double theta = Math.toRadians(rate); // 45度转换为弧度
                            cs.setTextMatrix(Math.cos(theta), Math.sin(theta), -Math.sin(theta), Math.cos(theta), 30, 80);
                        } else if (page.getRotation() == 90) {
                            double theta = Math.toRadians(90 + rate); // 45度转换为弧度
                            cs.setTextMatrix(Math.cos(theta), Math.sin(theta), -Math.sin(theta), Math.cos(theta), page.getMediaBox().getWidth() - 80, 30);
                        } else if (page.getRotation() == 180) {
                            double theta = Math.toRadians(-180 + rate); // 45度转换为弧度
                            cs.setTextMatrix(Math.cos(theta), Math.sin(theta), -Math.sin(theta), Math.cos(theta), page.getMediaBox().getWidth() - 30, page.getMediaBox().getHeight() - 80);
                        } else if (page.getRotation() == 270) {
                            double theta = Math.toRadians(-90 + rate); // 45度转换为弧度
                            cs.setTextMatrix(Math.cos(theta), Math.sin(theta), -Math.sin(theta), Math.cos(theta), 30, page.getMediaBox().getHeight() - 30);
                        }
                        cs.showText(watermarkText);
                    }
                    cs.endText();
                    success = true;
                } catch (Exception e) {
                    log.error(e.getMessage());
                } finally {
                    if (cs != null) {
                        cs.close();
                    }
                }
            }
            if (success) {
                out = new ByteArrayOutputStream();
                document.save(out);
//                将输出流保存到腾讯云
                newUrl = cosClientUtils.uploadFile(out, newKey);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            closeStream(out, null);
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    log.error(e.getMessage());
                }
            }
        }
        return newUrl;
    }

    public String addWaterMarkToDocx(String docUrl, String watermarkText, String newKey, int waterNum) {
        XWPFDocument document = null;
        ByteArrayOutputStream out = null;
        InputStream inputStream = null;
        String newUrl = "";
        try {
            byte[] fileBytes = cosClientUtils.getFileBytesFromUrl(docUrl);
            inputStream = new ByteArrayInputStream(fileBytes);
            document = new XWPFDocument(inputStream);
            List<XWPFHeader> headerList = new ArrayList<>(document.getHeaderList());
            // 1 获取章节对象CTSectPr
            List<CTSectPr> ctSectPrs = new ArrayList<>();
            // 1.1 body章节
            CTSectPr bodySectPr = document.getDocument().getBody().getSectPr();
            if (bodySectPr == null) {
                throw new Exception("文件格式不正确");
            }
            ctSectPrs.add(bodySectPr);
            // 1.2 段落章节
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            for (XWPFParagraph xwpfParagraph : paragraphs) {
                CTPPr ctpPr = xwpfParagraph.getCTPPr();
                CTSectPr sectPr = ctpPr.getSectPr();
                if (sectPr == null) {
                    continue;
                }
                ctSectPrs.add(sectPr);
            }
            // 2 补全章节中缺少的header
            for (CTSectPr sectPr : ctSectPrs) {
                int sizeOfHeaderReferenceArray = sectPr.sizeOfHeaderReferenceArray();
                if (sizeOfHeaderReferenceArray > 0) {
                    continue;
                }
                XWPFHeader header = createHeader(document);
                headerList.add(header);
                CTHdrFtrRef headerReference = sectPr.addNewHeaderReference();
                headerReference.setId(document.getRelationId(header));
                headerReference.setType(STHdrFtr.DEFAULT);
            }
            // 3 设置水印
            boolean isSuccess = false;
            for (int i = 0; i < headerList.size(); i++) {
                int zindex = 251645952 + i;
                XWPFHeader xwpfHeader = headerList.get(i);
                XWPFParagraph paragraph = xwpfHeader.createParagraph();
                XWPFRun run = paragraph.createRun();
                CTR ctr = run.getCTR();
                CTPicture pict = ctr.addNewPict();
                CTGroup group = CTGroup.Factory.newInstance();
                CTShape shape = group.addNewShape();
                shape.setId("PowerPlusWaterMarkObject" + (i + 1));
                shape.setSpid("_x0000_s206" + +(i + 1));
                shape.setSpt(new Float("136"));
                shape.setType("#_x0000_t136");
                shape.setStyle("position:absolute;height:80pt;width:800pt;mso-position-horizontal:center;mso-position-horizontal-relative:margin;mso-position-vertical:center;mso-position-vertical-relative:margin;rotation:-55;z-index:" + zindex + ";mso-width-relative:page;mso-height-relative:page;");
                shape.setFillcolor("#C0C0C0");
                shape.setFilled(STTrueFalse.T);
                shape.setCoordsize("21600,21600");
                shape.setAdj("10800");
                CTFill fill = shape.addNewFill();
                fill.setOn(STTrueFalse.T);
                fill.setOpacity("32768f");
                fill.setFocussize("0,0");
                CTStroke stroke = shape.addNewStroke();
                stroke.setOn(STTrueFalse.F);
                CTLock lock = shape.addNewLock();
                lock.setExt(STExt.EDIT);
                lock.setAspectratio(STTrueFalse.T);
                CTTextPath textPath = shape.addNewTextpath();
                textPath.setOn(STTrueFalse.T);
                textPath.setFitpath(STTrueFalse.T);
                textPath.setTrim(STTrueFalse.T);
                textPath.setXscale(STTrueFalse.F);
                textPath.setString(watermarkText);
                textPath.setStyle("font-family:思源黑体;font-size:72t;v-same-letter-heights:f;v-text-align:center;");
                pict.set(group);
                isSuccess = true;
            }
            if (isSuccess) {
                out = new ByteArrayOutputStream();
                document.write(out);
                newUrl = cosClientUtils.uploadFile(out, newKey);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            closeStream(out, inputStream);
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    log.error(e.getMessage());
                }
            }
        }
        return newUrl;
    }

    private static XWPFHeader createHeader(XWPFDocument doc) {
        int index = 1;
        for (POIXMLDocumentPart.RelationPart rp : doc.getRelationParts()) {
            if (rp.getRelationship().getRelationshipType().equals(XWPFRelation.HEADER.getRelation())) {
                index++;
            }
        }
        XWPFHeader header = (XWPFHeader) doc.createRelationship(XWPFRelation.HEADER, XWPFFactory.getInstance(), index);
        header.setXWPFDocument(doc);
        return header;
    }

    public String addWaterMarkToExcel(String docUrl, String watermarkText, String newKey, int waterNum) {
        Workbook document = null;
        ByteArrayOutputStream out = null;
        InputStream inputStream = null;
        String newUrl = "";
        try {
            ZipSecureFile.setMinInflateRatio(-1);
            inputStream = new ByteArrayInputStream(cosClientUtils.getFileBytesFromUrl(docUrl));
            document = new XSSFWorkbook(inputStream);
            //1，将文本生成图片
            byte[] bytes = genWaterMarkPng(watermarkText);
            int pictureIdx = document.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
            int sheetNum = document.getNumberOfSheets();
            boolean isSuccess = false;
            for (int i = 0; i < sheetNum; i++) {
                Sheet sheet = document.getSheetAt(i);
                int rows = sheet.getLastRowNum();
                Drawing<?> drawing = sheet.createDrawingPatriarch();
                for (int k = 0; k < waterNum; k++) {
                    ClientAnchor anchor = drawing.createAnchor(0, k * 25, 0, 0, 1, k * 25 + 1, 14, (k + 1) * 25);
                    drawing.createPicture(anchor, pictureIdx);
                    isSuccess = true;
                }
            }
            if (isSuccess) {
                out = new ByteArrayOutputStream();
                document.write(out);
                newUrl = cosClientUtils.uploadFile(out, newKey);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            closeStream(out, inputStream);
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    log.error(e.getMessage());
                }
            }
        }
        return newUrl;
    }

    private static void closeStream(ByteArrayOutputStream out, InputStream inputStream) {
        if (out != null) {
            try {
                out.close();
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
        if (inputStream != null) {
            try {
                inputStream.close();
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
    }

    private byte[] genWaterMarkPng(String waterMarkText) {
        //1.创建白色背景板空白图片
        ByteArrayOutputStream baos = null;
        byte[] result = null;
        try {
            int blankWidth = 1000;
            int blankHeight = 800;// 设置背景宽高.
            BufferedImage bufImg = new BufferedImage(blankWidth, blankHeight, BufferedImage.TYPE_INT_RGB);
            //2.设置水印基本信息
            Font font = new Font("微软雅黑", Font.PLAIN, 120);//水印字体，大小
            Integer degree = -45;
            Graphics2D g = bufImg.createGraphics();//得到画笔
            bufImg = g.getDeviceConfiguration().createCompatibleImage(blankWidth, blankHeight, Transparency.TRANSLUCENT);
            g = bufImg.createGraphics();
            g.setColor(Color.LIGHT_GRAY); //设置水印颜色
            g.setFont(font); //设置字体
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6F));//设置水印文字透明度
            g.rotate(Math.toRadians(degree), bufImg.getWidth(), bufImg.getHeight());//设置水印旋转
            JLabel label = new JLabel(waterMarkText);
            FontMetrics metrics = label.getFontMetrics(font);
            int width = metrics.stringWidth(label.getText());//文字水印的宽
            g.drawString(waterMarkText, 510, 300);
            g.dispose();// 释放资源
            baos = new ByteArrayOutputStream();
            ImageIO.write(bufImg, "png", baos);
            result = baos.toByteArray();
        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            if (baos != null) {
                try {
                    baos.close();
                } catch (IOException e) {
                    log.error(e.getMessage());
                }
            }
        }
        return result;
    }
}
