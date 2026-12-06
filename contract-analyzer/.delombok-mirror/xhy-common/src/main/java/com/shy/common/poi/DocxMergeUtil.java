package com.shy.common.poi;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.io.FileUtil;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.UUIDGen;
import org.apache.commons.io.IOUtils;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.PartName;
import org.docx4j.openpackaging.parts.WordprocessingML.AltChunkType;
import org.docx4j.openpackaging.parts.WordprocessingML.AlternativeFormatInputPart;
import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
import org.docx4j.openpackaging.parts.WordprocessingML.StyleDefinitionsPart;
import org.docx4j.relationships.Relationship;
import org.docx4j.wml.CTAltChunk;
import org.docx4j.wml.ContentAccessor;
import org.docx4j.wml.ObjectFactory;
import org.docx4j.wml.P;
import javax.xml.bind.JAXBElement;
import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DocxMergeUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocxMergeUtil.class);

    // 记录所有占位符及其所在父节点和索引，递归查找
    private static class PlaceholderInfo {
        final File subFile;
        final org.docx4j.wml.ContentAccessor parent;
        final int idx;

        PlaceholderInfo(File subFile, org.docx4j.wml.ContentAccessor parent, int idx) {
            this.subFile = subFile;
            this.parent = parent;
            this.idx = idx;
        }
    }

    public static WordprocessingMLPackage mergeDocx(List<File> docxFiles) throws Exception {
        if (docxFiles == null || docxFiles.isEmpty()) {
            throw new IllegalArgumentException("No docx files to merge");
        }
        WordprocessingMLPackage mainPackage = WordprocessingMLPackage.load(docxFiles.get(0));
        MainDocumentPart mainPart = mainPackage.getMainDocumentPart();
        for (int i = 1; i < docxFiles.size(); i++) {
            // 使用 AltChunk 保留子文档资源（图片/关系）
            byte[] subBytes;
            try (InputStream in = Files.newInputStream(docxFiles.get(i).toPath())) {
                subBytes = IOUtils.toByteArray(in);
            }
            // 在各子文档之间添加分页
            if (i < docxFiles.size() - 1) {
                org.docx4j.wml.ObjectFactory factory = new org.docx4j.wml.ObjectFactory();
                org.docx4j.wml.Br br = factory.createBr();
                br.setType(org.docx4j.wml.STBrType.PAGE);
                mainPart.getContent().add(br);
            }
            // 直接使用 MainDocumentPart API 插入 AltChunk 到文档尾部
            mainPart.addAltChunk(org.docx4j.openpackaging.parts.WordprocessingML.AltChunkType.WordprocessingML, subBytes);
        }
        return mainPackage;
    }

    /**
     * 合并子模版
     *
     * @param data           子模版数据
     * @return 合并后的子模版
     */
    public static File mergeSubDocx(SubTemplateData data, COSClientUtils cosClientUtils) {
        List<Map<String, Object>> dataList = data.getData();
        List<File> subDocxFiles = new ArrayList<>();
        try {
            File tempTemplateFile = File.createTempFile(UUIDGen.getUUID(), ".docx");
            byte[] fileBytesFromUrl = cosClientUtils.getFileBytesFromUrl(data.getTemplatePath());
            FileUtil.writeBytes(fileBytesFromUrl, tempTemplateFile);
            Configure configure = data.getConfigure();
            // 1. 渲染每个子模板为临时 docx 文件（须传入 Configure，否则 HtmlRenderPolicy 等扩展不生效）
            for (Map<String, Object> item : dataList) {
                XWPFTemplate subTemplate = configure == null ? XWPFTemplate.compile(tempTemplateFile).render(item) : XWPFTemplate.compile(tempTemplateFile, configure).render(item);
                File tempFile = File.createTempFile(UUIDGen.getUUID(), ".docx");
                try (FileOutputStream out = new FileOutputStream(tempFile)) {
                    subTemplate.write(out);
                }
                subDocxFiles.add(tempFile);
                subTemplate.close();
            }
            // 2. 用 docx4j 合并所有子模板
            WordprocessingMLPackage merged = mergeDocx(subDocxFiles);
            // 3. 保存合并结果到临时文件（可供后续下载或处理）
            File mergedSubFile = File.createTempFile(UUIDGen.getUUID(), ".docx");
            merged.save(mergedSubFile);
            log.info("合并后的子模板文件路径: {}", mergedSubFile.getAbsolutePath());
            return mergedSubFile;
        } catch (Exception e) {
            log.error("合并子模板失败", e);
            throw new ValidateException("合并子模板失败，请联系系统管理员！");
        } finally {
            // 删除临时文件
            for (File f : subDocxFiles) {
                f.delete();
            }
        }
    }

    /**
     * 支持多个占位符和子模板的插入
     * @param mainFile 主模板字节流
     * @param placeholderToSubFile 占位符->子模板文件
     * @return 合成后文档字节流
     */
    public static byte[] insertDocxAtPlaceholders(byte[] mainFile, Map<String, File> placeholderToSubFile) throws Exception {
        if (CollUtil.isEmpty(placeholderToSubFile)) {
            return mainFile;
        }
        ByteArrayInputStream bis = new ByteArrayInputStream(mainFile);
        WordprocessingMLPackage mainPackage = WordprocessingMLPackage.load(bis);
        Object mainRoot = mainPackage.getMainDocumentPart().getJaxbElement();
        // 记录所有占位符及其所在父节点和索引，递归查找
        List<PlaceholderInfo> placeholderInfos = new ArrayList<>();
        for (Map.Entry<String, File> entry : placeholderToSubFile.entrySet()) {
            String placeholder = entry.getKey();
            findPlaceholders(mainRoot, placeholder, entry.getValue(), placeholderInfos);
        }
        // 按索引倒序处理，避免插入导致后续索引错乱
        placeholderInfos.sort((a, b) -> Integer.compare(b.idx, a.idx));
        // 使用 AltChunk 在占位符位置插入子文档，最大化保留图片/关系
        ObjectFactory factory = new ObjectFactory();
        for (PlaceholderInfo info : placeholderInfos) {
            byte[] subBytes;
            try (InputStream in = Files.newInputStream(info.subFile.toPath())) {
                subBytes = IOUtils.toByteArray(in);
            }
            AlternativeFormatInputPart inputPart = new AlternativeFormatInputPart(AltChunkType.WordprocessingML);
            inputPart.setBinaryData(subBytes);
            inputPart.setPartName(new PartName("/" + info.subFile.getName()));
            Relationship rel = mainPackage.getMainDocumentPart().addTargetPart(inputPart);
            CTAltChunk altChunk = factory.createCTAltChunk();
            altChunk.setId(rel.getId());
            // 在占位符位置插入 AltChunk（直接插入 CTAltChunk 对象）并删除原占位段落
            info.parent.getContent().add(info.idx, altChunk);
            // 占位符段落位于插入位置之后一位
            int removeIndex = Math.min(info.idx + 1, info.parent.getContent().size() - 1);
            info.parent.getContent().remove(removeIndex);
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        mainPackage.save(bos);
        return bos.toByteArray();
    }

    // 递归查找所有包含占位符的段落，记录其父节点和索引
    private static void findPlaceholders(Object obj, String placeholder, File subFile, List<PlaceholderInfo> result) {
        if (obj instanceof JAXBElement) obj = ((JAXBElement<?>) obj).getValue();
        if (obj == null) return;
        if (obj instanceof ContentAccessor) {
            List<Object> children = ((ContentAccessor) obj).getContent();
            for (int i = 0; i < children.size(); i++) {
                Object child = children.get(i);
                Object unwrapped = child instanceof JAXBElement ? ((JAXBElement<?>) child).getValue() : child;
                if (unwrapped instanceof P) {
                    String text = getFullText((P) unwrapped);
                    if (placeholder.equals(text)) {
                        result.add(new PlaceholderInfo(subFile, (ContentAccessor) obj, i));
                    }
                }
                // 递归
                findPlaceholders(child, placeholder, subFile, result);
            }
        }
    }

    // 获取段落所有文本内容
    private static String getFullText(org.docx4j.wml.P p) {
        StringBuilder sb = new StringBuilder();
        List<Object> texts = getAllElementFromObject(p, org.docx4j.wml.Text.class);
        for (Object obj : texts) {
            org.docx4j.wml.Text t = (org.docx4j.wml.Text) obj;
            sb.append(t.getValue());
        }
        return sb.toString();
    }

    // 递归获取对象中所有指定类型元素
    private static List<Object> getAllElementFromObject(Object obj, Class<?> toSearch) {
        List<Object> result = new java.util.ArrayList<>();
        if (obj instanceof javax.xml.bind.JAXBElement) obj = ((javax.xml.bind.JAXBElement<?>) obj).getValue();
        if (obj == null) return result;
        if (toSearch.isAssignableFrom(obj.getClass())) {
            result.add(obj);
        } else if (obj instanceof org.docx4j.wml.ContentAccessor) {
            List<?> children = ((org.docx4j.wml.ContentAccessor) obj).getContent();
            for (Object child : children) {
                result.addAll(getAllElementFromObject(child, toSearch));
            }
        }
        return result;
    }
}
