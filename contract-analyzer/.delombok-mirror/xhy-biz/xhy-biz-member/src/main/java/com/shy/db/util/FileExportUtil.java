package com.shy.db.util;

import cn.hutool.core.util.URLUtil;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.entity.FormExportResult;
import com.shy.common.export.excel.exp.FixedSheetData;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.COSClientUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class FileExportUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FileExportUtil.class);
    private final COSClientUtils cosClientUtils;

    public FileExportUtil(COSClientUtils cosClientUtils) {
        this.cosClientUtils = cosClientUtils;
    }

    /**
     * 构造导出dto 多sheet页导出Excel
     * @return
     */
    public FormExportResult buildFormExportDataDto(String title, List<FixedSheetData> data, Map<String, String> attachments) {
        // 构造导出dto
        FormExportResult exportDto = new FormExportResult();
        // 设置文件名
        exportDto.setTitle(title);
        // 添加附件
        exportDto.setAttachments(attachments);
        //转换字段
        List<PageFieldBo> pageFieldBos = data.stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
        exportDto.setPageFiledList(pageFieldBos);
        // 获取当前sheet组 excel 的byte
        byte[] bytes = ExcelUtils.writeExcel(data, exportDto);
        exportDto.setBytes(bytes);
        return exportDto;
    }

    /**
     * 处理导出文件带附件 （复制到cos同一路径下）
     */
    public void exportWithAttachment(List<FormExportResult> exportDataList, String saveKey) {
        //遍历所有要导出的文件
        for (FormExportResult exportDto : exportDataList) {
            //导出excel到cos
            cosClientUtils.uploadFile(exportDto.getBytes(), saveKey + exportDto.getTitle() + "/" + exportDto.getTitle() + ".xlsx");
            //附件复制到同一路径下
            Map<String, String> attachments = exportDto.getAttachments();
            if (!CollectionUtils.isEmpty(attachments)) {
                for (Map.Entry<String, String> entry : attachments.entrySet()) {
                    String fileName = entry.getKey();
                    String fileUrl = entry.getValue();
                    //附件复制到同级目录下
                    cosClientUtils.copyFile(COSClientUtils.getKey(URLUtil.decode(fileUrl)), saveKey + exportDto.getTitle() + "/附件/" + fileName);
                }
            }
        }
    }
}
