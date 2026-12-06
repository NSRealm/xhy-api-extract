package com.shy.common.util;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.xmlbeans.XmlCursor;
import org.apache.xmlbeans.impl.xb.xmlschema.SpaceAttribute;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTText;
import javax.xml.namespace.QName;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.Function;
import java.util.function.BiFunction;

/** 复用申报模板的字段/页占位符替换，覆盖正文、表格、页眉和页脚。 */
public final class FormTemplateCopyUtils {
    private static final Pattern DOC_TEMPLATE_TAG_PATTERN = Pattern.compile("\\{\\{\\s*([@#&*+\\-/?]?)(\\d+)\\s*\\}\\}");
    private static final Pattern DOC_TEMPLATE_ROW_TAG_PATTERN = Pattern.compile("\\[\\s*(\\d+)\\s*\\]");

    private FormTemplateCopyUtils() { }

    public static byte[] replaceTemplatePlaceholdersInDocx(byte[] sourceBytes, Map<Long, Long> fieldIdMap,
                                                     Map<Long, Long> pageIdMap) throws Exception {
        if (sourceBytes == null || sourceBytes.length == 0
                || (CollUtil.isEmpty(fieldIdMap) && CollUtil.isEmpty(pageIdMap))) {
            return sourceBytes;
        }
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(sourceBytes);
             XWPFDocument document = new XWPFDocument(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            replaceTemplatePlaceholders(document, fieldIdMap, pageIdMap);
            document.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private static void replaceTemplatePlaceholders(XWPFDocument document, Map<Long, Long> fieldIdMap,
                                             Map<Long, Long> pageIdMap) {
        if (document == null || (CollUtil.isEmpty(fieldIdMap) && CollUtil.isEmpty(pageIdMap))) {
            return;
        }
        replaceInBodyElements(document.getBodyElements(), fieldIdMap, pageIdMap);
        for (XWPFHeader header : document.getHeaderList()) {
            replaceInHeaderFooter(header.getParagraphs(), header.getTables(), fieldIdMap, pageIdMap);
        }
        for (XWPFFooter footer : document.getFooterList()) {
            replaceInHeaderFooter(footer.getParagraphs(), footer.getTables(), fieldIdMap, pageIdMap);
        }
    }

    private static void replaceInHeaderFooter(List<XWPFParagraph> paragraphs, List<XWPFTable> tables,
                                       Map<Long, Long> fieldIdMap, Map<Long, Long> pageIdMap) {
        if (paragraphs != null) {
            paragraphs.forEach(paragraph -> replaceInParagraph(paragraph, fieldIdMap, pageIdMap));
        }
        if (tables != null) {
            tables.forEach(table -> replaceInTable(table, fieldIdMap, pageIdMap));
        }
    }

    private static void replaceInBodyElements(List<IBodyElement> bodyElements, Map<Long, Long> fieldIdMap,
                                       Map<Long, Long> pageIdMap) {
        if (bodyElements == null) {
            return;
        }
        for (IBodyElement bodyElement : bodyElements) {
            if (bodyElement instanceof XWPFParagraph) {
                replaceInParagraph((XWPFParagraph) bodyElement, fieldIdMap, pageIdMap);
            } else if (bodyElement instanceof XWPFTable) {
                replaceInTable((XWPFTable) bodyElement, fieldIdMap, pageIdMap);
            }
        }
    }

    private static void replaceInTable(XWPFTable table, Map<Long, Long> fieldIdMap, Map<Long, Long> pageIdMap) {
        if (table == null) {
            return;
        }
        for (XWPFTableRow row : table.getRows()) {
            for (XWPFTableCell cell : row.getTableCells()) {
                replaceInBodyElements(cell.getBodyElements(), fieldIdMap, pageIdMap);
            }
        }
    }

    private static void replaceInParagraph(XWPFParagraph paragraph, Map<Long, Long> fieldIdMap,
                                    Map<Long, Long> pageIdMap) {
        if (paragraph == null || CollUtil.isEmpty(paragraph.getRuns())) {
            return;
        }
        // Word 会把同一占位符拆到多个 run；仅替换数字，保留其他文字、格式和非文本元素。
        replaceParagraphIds(paragraph, DOC_TEMPLATE_TAG_PATTERN,
                matcher -> remapTemplateTagId(matcher, fieldIdMap, pageIdMap));
        replaceParagraphIds(paragraph, DOC_TEMPLATE_ROW_TAG_PATTERN,
                matcher -> getMappedId(matcher, fieldIdMap));
    }

    private static Long remapTemplateTagId(Matcher matcher, Map<Long, Long> fieldIdMap, Map<Long, Long> pageIdMap) {
        Long newFieldId = getMappedId(matcher, fieldIdMap);
        String prefix = matcher.group(1);
        // 带前缀标签属于字段渲染语法；无前缀标签未命中字段时才可能是可重复页占位符。
        if (newFieldId != null || (prefix != null && !prefix.isEmpty())) {
            return newFieldId;
        }
        return getMappedId(matcher, pageIdMap);
    }

    private static Long getMappedId(Matcher matcher, Map<Long, Long> idMap) {
        if (CollUtil.isEmpty(idMap)) {
            return null;
        }
        Long sourceId = Long.parseLong(matcher.group(matcher.groupCount()));
        Long targetId = idMap.get(sourceId);
        AssertUtils.error(targetId != null && targetId < 0,
                "模板字段旧ID存在歧义：" + sourceId + "，请改用对应表单的当前字段ID");
        return targetId;
    }

    /** 统计/计算公式沿用字段 ID 的方括号语法。 */
    public static String replaceFormulaFieldIds(String formula, Map<Long, Long> fieldIds) {
        if (formula == null || formula.isEmpty()) {
            return formula;
        }
        return replaceByPattern(formula, DOC_TEMPLATE_ROW_TAG_PATTERN,
                matcher -> getMappedId(matcher, fieldIds),
                (matcher, newId) -> "[" + newId + "]");
    }

    /**
     * 收集模板里用到的所有占位符 id（{@code {{字段id}}} 与 {@code [id]}），覆盖正文、表格、页眉页脚。
     * <p>
     * 上传模板时用来核对"模板里的占位符在当前表单/专家类型的字段里是否存在"：
     * 一个字段都没对上的模板，导出时那些位置会空着，不如在保存时就拦下来。
     */
    public static Set<Long> collectTemplatePlaceholderIds(byte[] sourceBytes) throws Exception {
        Set<Long> ids = new LinkedHashSet<>();
        if (sourceBytes == null || sourceBytes.length == 0) {
            return ids;
        }
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(sourceBytes);
             XWPFDocument document = new XWPFDocument(inputStream)) {
            collectInBodyElements(document.getBodyElements(), ids);
            for (XWPFHeader header : document.getHeaderList()) {
                collectInParagraphsAndTables(header.getParagraphs(), header.getTables(), ids);
            }
            for (XWPFFooter footer : document.getFooterList()) {
                collectInParagraphsAndTables(footer.getParagraphs(), footer.getTables(), ids);
            }
        }
        return ids;
    }

    private static void collectInParagraphsAndTables(List<XWPFParagraph> paragraphs, List<XWPFTable> tables,
                                                     Set<Long> ids) {
        if (paragraphs != null) {
            paragraphs.forEach(paragraph -> collectInParagraph(paragraph, ids));
        }
        if (tables != null) {
            tables.forEach(table -> collectInTable(table, ids));
        }
    }

    private static void collectInBodyElements(List<IBodyElement> bodyElements, Set<Long> ids) {
        if (bodyElements == null) {
            return;
        }
        for (IBodyElement bodyElement : bodyElements) {
            if (bodyElement instanceof XWPFParagraph) {
                collectInParagraph((XWPFParagraph) bodyElement, ids);
            } else if (bodyElement instanceof XWPFTable) {
                collectInTable((XWPFTable) bodyElement, ids);
            }
        }
    }

    private static void collectInTable(XWPFTable table, Set<Long> ids) {
        if (table == null) {
            return;
        }
        for (XWPFTableRow row : table.getRows()) {
            for (XWPFTableCell cell : row.getTableCells()) {
                collectInBodyElements(cell.getBodyElements(), ids);
            }
        }
    }

    private static void collectInParagraph(XWPFParagraph paragraph, Set<Long> ids) {
        if (paragraph == null || CollUtil.isEmpty(paragraph.getRuns())) {
            return;
        }
        // 与替换时同一套取文本口径：Word 会把同一个占位符拆到多个 run
        StringBuilder content = new StringBuilder();
        collectTemplateTextNodes(paragraph, content);
        collectMatchedIds(DOC_TEMPLATE_TAG_PATTERN.matcher(content), ids);
        collectMatchedIds(DOC_TEMPLATE_ROW_TAG_PATTERN.matcher(content), ids);
    }

    private static void collectMatchedIds(Matcher matcher, Set<Long> ids) {
        while (matcher.find()) {
            ids.add(Long.parseLong(matcher.group(matcher.groupCount())));
        }
    }

    /** 只在模板实际使用有歧义的旧 ID 时拒绝导出。 */
    public static Map<Long, Long> getAmbiguousAliases(List<FormPageBo> pages) {        Map<Long, Set<Long>> owners = new HashMap<>();
        for (FormPageBo page : pages) {
            collectAliases(page.getPageFieldAnswers(), owners, 0);
        }
        Map<Long, Long> conflicts = new HashMap<>();
        owners.forEach((id, fields) -> {
            if (fields.size() > 1) {
                conflicts.put(id, -1L);
            }
        });
        return conflicts;
    }

    private static void collectAliases(List<PageFieldBo> rows, Map<Long, Set<Long>> owners, int depth) {
        AssertUtils.error(depth > 16, "子表单层级过深");
        if (rows == null) {
            return;
        }
        for (PageFieldBo row : rows) {
            if (row.getFields() == null) {
                continue;
            }
            for (FormFieldBo field : row.getFields()) {
                owners.computeIfAbsent(field.getId(), id -> new HashSet<>()).add(field.getId());
                if (field.getOldId() != null && field.getOldId() > 0) {
                    owners.computeIfAbsent(field.getOldId(), id -> new HashSet<>()).add(field.getId());
                }
                if (field.getRefForm() != null && field.getRefForm() > 0) {
                    collectAliases(field.getSubFieldAnswers(), owners, depth + 1);
                }
            }
        }
    }

    private static String replaceByPattern(String text, Pattern pattern,
                                    Function<Matcher, Long> idMapper,
                                    BiFunction<Matcher, Long, String> targetFormatter) {
        Matcher matcher = pattern.matcher(text);
        StringBuffer stringBuffer = new StringBuffer();
        boolean changed = false;
        while (matcher.find()) {
            Long newId = idMapper.apply(matcher);
            if (newId == null) {
                continue;
            }
            String replacedTag = targetFormatter.apply(matcher, newId);
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(replacedTag));
            changed = true;
        }
        if (!changed) {
            return text;
        }
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    /** 根据段落文本定位占位符，反向修改原有文本节点，避免长度变化影响后续位置。 */
    private static void replaceParagraphIds(XWPFParagraph paragraph, Pattern pattern,
                                           Function<Matcher, Long> idMapper) {
        StringBuilder content = new StringBuilder();
        List<TemplateTextNode> textNodes = collectTemplateTextNodes(paragraph, content);
        Matcher matcher = pattern.matcher(content);
        List<TemplateIdReplacement> replacements = new ArrayList<>();
        while (matcher.find()) {
            Long targetId = idMapper.apply(matcher);
            if (targetId != null && !targetId.toString().equals(matcher.group(matcher.groupCount()))) {
                int group = matcher.groupCount();
                replacements.add(new TemplateIdReplacement(matcher.start(group), matcher.end(group), targetId.toString()));
            }
        }
        for (int index = replacements.size() - 1; index >= 0; index--) {
            replaceTextNodeRange(textNodes, replacements.get(index));
        }
    }

    /** 记录每个 w:t 的原始位置；图片、换行及域等元素作为边界，不拼接成虚假的占位符。 */
    private static List<TemplateTextNode> collectTemplateTextNodes(XWPFParagraph paragraph, StringBuilder content) {
        List<TemplateTextNode> result = new ArrayList<>();
        for (XWPFRun run : paragraph.getRuns()) {
            XmlCursor cursor = run.getCTR().newCursor();
            try {
                if (!cursor.toFirstChild()) {
                    continue;
                }
                do {
                    QName name = cursor.getName();
                    if (cursor.getObject() instanceof CTText && name != null && "t".equals(name.getLocalPart())) {
                        CTText text = (CTText) cursor.getObject();
                        String value = text.getStringValue();
                        result.add(new TemplateTextNode(text, content.length(), value.length()));
                        content.append(value);
                    } else if (name != null && !"rPr".equals(name.getLocalPart())) {
                        content.append('\uFFFC');
                    }
                } while (cursor.toNextSibling());
            } finally {
                cursor.dispose();
            }
        }
        return result;
    }

    /** 新编号沿用首个数字所在 run 的格式，其余 run 仅移除旧数字，保留后缀及所有 XML 元素。 */
    private static void replaceTextNodeRange(List<TemplateTextNode> nodes, TemplateIdReplacement replacement) {
        for (TemplateTextNode node : nodes) {
            if (node.start >= replacement.end || node.start + node.length <= replacement.start) {
                continue;
            }
            String value = node.text.getStringValue();
            int from = Math.max(0, replacement.start - node.start);
            int to = Math.min(node.length, replacement.end - node.start);
            String inserted = replacement.start >= node.start ? replacement.value : "";
            node.text.setStringValue(value.substring(0, from) + inserted + value.substring(to));
            // 删除跨 run 的数字后，原本位于内部的空格可能变成首尾空格，显式保留。
            node.text.setSpace(SpaceAttribute.Space.PRESERVE);
        }
    }

    /** 保留原始位置，不能用已替换文本的长度计算下一个占位符。 */
    private static final class TemplateTextNode {
        private final CTText text;
        private final int start;
        private final int length;

        private TemplateTextNode(CTText text, int start, int length) {
            this.text = text;
            this.start = start;
            this.length = length;
        }
    }

    /** 替换范围只覆盖 ID 数字，保留占位符前缀、括号及原有空白。 */
    private static final class TemplateIdReplacement {
        private final int start;
        private final int end;
        private final String value;

        private TemplateIdReplacement(int start, int end, String value) {
            this.start = start;
            this.end = end;
            this.value = value;
        }
    }

}
