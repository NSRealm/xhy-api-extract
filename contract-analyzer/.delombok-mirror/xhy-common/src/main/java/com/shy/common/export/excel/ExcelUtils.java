package com.shy.common.export.excel;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.WriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.export.excel.exp.FixedSheetData;
import com.shy.common.export.excel.strategy.CustomCellWriteHeightStyleStrategy;
import com.shy.common.export.excel.strategy.CustomCellWriteWidthStyleStrategy;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.HtmlUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.*;
import java.io.ByteArrayOutputStream;
import java.util.*;

/**
 * excel工具类
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/25
 */
public class ExcelUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExcelUtils.class);
    /**
     * Excel 单元格文本最大长度
     */
    private static final int EXCEL_MAX_CELL_LENGTH = 32767;

    /**
     * 截断超过 Excel 单元格长度限制的文本
     */
    public static String truncateExcelCellText(String text) {
        if (text == null || text.length() <= EXCEL_MAX_CELL_LENGTH) {
            return text;
        }
        String suffix = "\n\n[内容过长，已截断，原始长度: " + text.length() + " 字符]";
        int maxContentLen = EXCEL_MAX_CELL_LENGTH - suffix.length();
        if (maxContentLen <= 0) {
            return text.substring(0, EXCEL_MAX_CELL_LENGTH);
        }
        return text.substring(0, maxContentLen) + suffix;
    }

    private static Object truncateExcelCellValue(Object value) {
        if (value instanceof String) {
            return truncateExcelCellText((String) value);
        }
        return value;
    }

    private static List<?> truncateExcelRows(List<?> data) {
        if (data == null || data.isEmpty()) {
            return data;
        }
        List<Object> truncated = new ArrayList<>(data.size());
        for (Object row : data) {
            if (row instanceof List) {
                List<?> rowList = (List<?>) row;
                List<Object> newRow = new ArrayList<>(rowList.size());
                for (Object cell : rowList) {
                    newRow.add(truncateExcelCellValue(cell));
                }
                truncated.add(newRow);
            } else {
                truncated.add(row);
            }
        }
        return truncated;
    }

    public static byte[] writeExcelWithOutHead(List<?> data, String sheetName, WriteHandler... handlers) {
        return writeExcel(data, sheetName, null, null, false, handlers);
    }

    public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, WriteHandler... handlers) {
        return writeExcel(data, sheetName, headers, clazz, true, handlers);
    }

    public static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, boolean needHead, WriteHandler... handlers) {
        return writeExcel(data, sheetName, headers, clazz, needHead, null, handlers);
    }

    /**
     * 只写出 includeFields 里、并且导出类上确实有的列，顺序跟传入列表一致。
     */
    public static byte[] writeExcel(List<?> data, String sheetName, Class<?> clazz, List<String> includeFields) {
        return writeExcel(data, sheetName, null, clazz, true, includeFields);
    }

    private static byte[] writeExcel(List<?> data, String sheetName, List<List<String>> headers, Class<?> clazz, boolean needHead, List<String> includeFields, WriteHandler... handlers) {
        log.info("========导出excel：" + sheetName);
        if (needHead && headers == null && clazz == null) {
            throw new ValidateException("excel表头数据不能为空！");
        }
        data = truncateExcelRows(data);
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ExcelWriterBuilder builder = EasyExcel.write(bos);
            if (needHead) {
                if (clazz != null) {
                    builder.head(clazz);
                } else {
                    builder.head(headers);
                }
            }
            if (includeFields != null && !includeFields.isEmpty()) {
                builder.includeColumnFieldNames(includeFields).orderByIncludeColumn(true);
            }
            builder.registerWriteHandler(ExcelUtils.cellStyle()).registerWriteHandler(ExcelUtils.customerStyle()).registerWriteHandler(new CustomCellWriteWidthStyleStrategy()).registerWriteHandler(new CustomCellWriteHeightStyleStrategy()).registerWriteHandler(getLongTextCellWriteHandler()); // 处理超长文本
            for (WriteHandler handler : handlers) {
                builder.registerWriteHandler(handler);
            }
            sheetName = sheetName.replaceAll("[*/:\\\\\\[\\]?]", "-");
            WriteSheet sheet = EasyExcel.writerSheet(sheetName).needHead(needHead).build();
            builder.build().write(data, sheet).finish();
            return bos.toByteArray();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return new byte[0];
    }

    /**
     * writeExcel方法的重载，用于导出多sheet
     */
    public static byte[] writeExcel(List<FixedSheetData> dataList, WriteHandler... handlers) {
        log.info("========导出excel:" + (!dataList.isEmpty() ? dataList.get(0).getSheetName() : ""));
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ExcelWriterBuilder builder = EasyExcel.write(bos);
            builder.registerWriteHandler(ExcelUtils.cellStyle()).registerWriteHandler(ExcelUtils.customerStyle()).registerWriteHandler(new CustomCellWriteWidthStyleStrategy()).registerWriteHandler(new CustomCellWriteHeightStyleStrategy()).registerWriteHandler(getLongTextCellWriteHandler()); // 处理超长文本
            for (WriteHandler handler : handlers) {
                builder.registerWriteHandler(handler);
            }
            ExcelWriter excelWriter = builder.build();
            for (FixedSheetData infoDto : dataList) {
                WriteSheet sheet;
                List<?> data = truncateExcelRows(infoDto.getData());
                Class<?> clazz = infoDto.getClazz();
                String sheetName = CommonUtil.disposeFileName(infoDto.getSheetName());
                List<List<String>> headers = infoDto.getHeaders();
                if (headers == null && clazz == null) {
                    throw new ValidateException("excel表头数据不能为空！");
                }
                if (clazz != null) {
                    sheet = EasyExcel.writerSheet(sheetName).head(clazz).build();
                } else {
                    sheet = EasyExcel.writerSheet(sheetName).head(headers).build();
                }
                excelWriter.write(data, sheet);
            }
            excelWriter.finish();
            return bos.toByteArray();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return new byte[0];
    }

    public static HorizontalCellStyleStrategy cellStyle() {
        WriteCellStyle headWriteCellStyle = getWriteCellStyle();
        // 内容的策略
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        WriteFont contentWriteFont = new WriteFont();
        // 字体大小
        contentWriteFont.setFontHeightInPoints((short) 12);
        contentWriteCellStyle.setWriteFont(contentWriteFont);
        contentWriteCellStyle.setBorderBottom(BorderStyle.THIN);
        contentWriteCellStyle.setBorderLeft(BorderStyle.THIN);
        contentWriteCellStyle.setBorderRight(BorderStyle.THIN);
        contentWriteCellStyle.setBorderTop(BorderStyle.THIN);
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        contentWriteCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        contentWriteCellStyle.setWrapped(true);
        // 这个策略是 头是头的样式 内容是内容的样式 其他的策略可以自己实现
        return new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
    }

    private static WriteCellStyle getWriteCellStyle() {
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        headWriteCellStyle.setBorderBottom(BorderStyle.THIN);
        headWriteCellStyle.setBorderLeft(BorderStyle.THIN);
        headWriteCellStyle.setBorderRight(BorderStyle.THIN);
        headWriteCellStyle.setBorderTop(BorderStyle.THIN);
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        WriteFont headWriteFont = new WriteFont();
        // 字体大小
        headWriteFont.setFontHeightInPoints((short) 14);
        headWriteFont.setBold(false);
        headWriteCellStyle.setWriteFont(headWriteFont);
        headWriteCellStyle.setFillBackgroundColor((short) 23);
        return headWriteCellStyle;
    }

    /**
     * 处理excel导出 处理超链接、富文本
     */
    public static byte[] writeExcel(List<FixedSheetData> export, FormExportResult exportData) {
        return writeExcel(export, new LongestMatchColumnWidthStyleStrategy(), getHyperlinkCellWriteHandler(exportData), getRichTextCellWriteHandler(exportData));
    }

    public static CellWriteHandler customerStyle() {
        Map<Integer, CellStyle> styleCache = new HashMap<>();
        return new CellWriteHandler() {
            @Override
            public void afterCellCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Cell cell, Head head, Integer relativeRowIndex, Boolean isHead) {
                if (!isHead) {
                    Workbook workbook = writeSheetHolder.getSheet().getWorkbook();
                    int styleHashCode = Objects.hash(HorizontalAlignment.CENTER, BorderStyle.THIN, BorderStyle.THIN, BorderStyle.THIN, BorderStyle.THIN);
                    CellStyle cellStyle = styleCache.computeIfAbsent(styleHashCode, k -> {
                        CellStyle newStyle = workbook.createCellStyle();
                        newStyle.setAlignment(HorizontalAlignment.CENTER);
                        newStyle.setBorderBottom(BorderStyle.THIN);
                        newStyle.setBorderLeft(BorderStyle.THIN);
                        newStyle.setBorderRight(BorderStyle.THIN);
                        newStyle.setBorderTop(BorderStyle.THIN);
                        return newStyle;
                    });
                    cell.setCellStyle(cellStyle);
                }
            }
        };
    }

    /**
     * 获取处理超链接类型的单元格handler
     * @param exportData 导出参数
     * @return
     */
    public static CellWriteHandler getHyperlinkCellWriteHandler(FormExportResult exportData) {
        //附件Map
        Map<String, String> attachments = exportData.getAttachments();
        //获取字段类型Map
        Map<String, String> paramTypeMap = exportData.getParamTypeMap();
        //excel路径
        String excelPath = exportData.getTitle();
        return new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                //判断表单类型，当前单元格如果是上传类型的，添加超链接
                Cell cell = context.getCell();
                if (context.getHeadData() != null) {
                    List<String> headNameList = context.getHeadData().getHeadNameList();
                    String headName = context.getHead() ? null : headNameList.get(headNameList.size() - 1);
                    if (StrUtil.isBlank(headName)) {
                        return;
                    }
                    String paramType = paramTypeMap.get(headName);
                    String val = cell.getStringCellValue();
                    //超链接有以下几种情况
                    // 1. 单元格中内容为附件名称，取附件的相对路径作为超链接
                    // 2. 单元格中内容为链接地址，直接使用该地址作为超链接
                    // 3. 同个单元格中存在多个链接的情况，取第一个链接
                    if (StringUtils.isNotBlank(val) && FormFieldTypeEnum.needHyperlink(paramType)) {
                        //如存在多个链接取第一条
                        val = attachments.get(val.split(";")[0]);
                        //判断是否为url
                        boolean isUrl = COSClientUtils.isUrl(val);
                        if (!isUrl && exportData.isNeedAttachments()) {
                            //取相对路径
                            val = buildRelationPath(excelPath, val, attachments);
                        }
                        if (StrUtil.isBlank(val)) {
                            return;
                        }
                        //url需要转换为不设限的域名
                        if (isUrl) {
                            val = COSClientUtils.dealExportAddress(val);
                        }
                        //生成超链接
                        CreationHelper createHelper = context.getWriteSheetHolder().getSheet().getWorkbook().getCreationHelper();
                        Hyperlink hyperlink = createHelper.createHyperlink(HyperlinkType.URL);
                        try {
                            val = URLUtil.encodeBlank(val);
                            hyperlink.setAddress(val);
                            cell.setHyperlink(hyperlink);
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
        };
    }

    /**
     * 构建相对路径
     * @return
     */
    private static String buildRelationPath(String excelPath, String attachmentName, Map<String, String> attachments) {
        if (StrUtil.isBlank(excelPath) || StrUtil.isBlank(attachmentName) || attachments == null) {
            return null;
        }
        StringBuilder build = new StringBuilder();
        long count = excelPath.chars().filter(e -> e == '/').count();
        for (int i = 0; i < count; i++) {
            build.append("../");
        }
        //获取附件路径
        String attachmentPath = attachments.keySet().stream().filter(path -> path.substring(path.lastIndexOf('/') == -1 ? 0 : path.lastIndexOf('/') + 1).equals(attachmentName)).findFirst().orElse(null);
        return build.append(attachmentPath).toString();
    }

    /**
     * 获取处理富文本类型的单元格handler
     * @return
     */
    public static CellWriteHandler getRichTextCellWriteHandler(FormExportResult exportData) {
        //获取字段类型Map
        Map<String, String> paramTypeMap = exportData.getParamTypeMap();
        return getRichTextCellWriteHandler(paramTypeMap);
    }

    /**
     * 获取处理富文本类型的单元格handler
     * @return
     */
    public static CellWriteHandler getRichTextCellWriteHandler(Map<String, String> paramTypeMap) {
        return new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                //判断表单类型，处理富文本类型
                Cell cell = context.getCell();
                if (context.getHeadData() != null) {
                    List<String> headNameList = context.getHeadData().getHeadNameList();
                    String headName = context.getHead() ? null : headNameList.get(headNameList.size() - 1);
                    if (StrUtil.isBlank(headName)) {
                        return;
                    }
                    if (!cell.getCellType().equals(CellType.STRING)) {
                        return;
                    }
                    String paramType = paramTypeMap.get(headName);
                    String val = cell.getStringCellValue();
                    //是否为富文本类型
                    if (StringUtils.isNotBlank(val) && FormFieldTypeEnum.FULL_INPUT.getCode().equals(paramType)) {
                        try {
                            CreationHelper createHelper = context.getWriteSheetHolder().getSheet().getWorkbook().getCreationHelper();
                            String text = truncateExcelCellText(HtmlUtils.html2Text(val));
                            RichTextString richTextString = createHelper.createRichTextString(text);
                            cell.setCellValue(richTextString);
                        } catch (Exception e) {
                            log.error("处理富文本单元格失败: {}", e.getMessage(), e);
                        }
                    }
                }
            }
        };
    }

    /**
     * 获取处理超长文本的通用handler，防止单元格内容超过32767字符限制
     * @return
     */
    public static CellWriteHandler getLongTextCellWriteHandler() {
        return new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                Cell cell = context.getCell();
                // 跳过表头单元格
                if (cell == null || Boolean.TRUE.equals(context.getHead())) {
                    return;
                }
                try {
                    if (cell.getCellType() == CellType.STRING) {
                        String cellValue = cell.getStringCellValue();
                        if (cellValue != null && cellValue.length() > EXCEL_MAX_CELL_LENGTH) {
                            String truncatedText = truncateExcelCellText(cellValue);
                            cell.setCellValue(truncatedText);
                            log.warn("单元格内容过长已截断，原始长度: {} 字符，位置: 行{} 列{}", cellValue.length(), cell.getRowIndex() + 1, cell.getColumnIndex() + 1);
                        }
                    }
                } catch (Exception e) {
                    log.error("处理超长文本单元格失败: {}", e.getMessage(), e);
                }
            }
        };
    }
}
