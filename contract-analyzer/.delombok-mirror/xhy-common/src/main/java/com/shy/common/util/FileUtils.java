package com.shy.common.util;

import com.shy.common.enums.FileTypeEnum;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Arrays;

/**
 * @author lxl
 * @date 2022/7/23
 * @desc
 */
public class FileUtils {

    //图片资源扩展名数组
    public static final String[] IMG_SUFFIXES = {"JPG", "JPEG", "PNG", "BMP", "GIF", "WEBP", "DIB", "PCP", "DIF",
            "WMF", "TIF", "EPS", "PSD", "CDR", "IFF", "TGA", "PCD", "MPT", "TIFF", "SVG"};
    //视频资源扩展名数组
    public static final String[] VIDEO_SUFFIXES = {"MP4", "AVI", "MPEG", "WMV", "FLV", "MOV"};

    public static File createTmpFile(InputStream inputStream, String ext) throws IOException {
        return createTmpFile(inputStream, UUIDGen.getUUID(), ext, Files.createTempDirectory("xhy-temp").toFile());
    }

    public static File createTmpFile(InputStream inputStream, String name, String ext, File tmpDirFile) throws IOException {
        File resultFile = File.createTempFile(name, '.' + ext, tmpDirFile);
        resultFile.deleteOnExit();
        copyToFile(inputStream, resultFile);
        return resultFile;
    }

    private static void copyToFile(InputStream source, File destination) throws IOException {
        Throwable var3 = null;

        try {
            OutputStream out = org.apache.commons.io.FileUtils.openOutputStream(destination);
            Throwable var5 = null;

            try {
                IOUtils.copy(source, out);
            } catch (Throwable var28) {
                var5 = var28;
                throw var28;
            } finally {
                if (var5 != null) {
                    try {
                        out.close();
                    } catch (Throwable var27) {
                        var5.addSuppressed(var27);
                    }
                } else {
                    out.close();
                }
            }
        } catch (Throwable var30) {
            var3 = var30;
            throw var30;
        } finally {
            if (source != null) {
                if (var3 != null) {
                    try {
                        source.close();
                    } catch (Throwable var26) {
                        var3.addSuppressed(var26);
                    }
                } else {
                    source.close();
                }
            }

        }
    }

    /**
     * 检查文件类型，如果是则返回文件的后缀(扩展名)
     *
     * @param url      例 ： shy/261/chamber/c59e3c3d8145409ea2ba54eaedb961f2_guide.PCP
     * @return 文件后缀
     */
    public static String checkFileTypeByUrl(String url) {
        if (StringUtils.isBlank(url) || !url.contains(".")) {
            return null;
        }
        return getExt(url);
    }

    /**
     * 获取文件类型
     * @param url      例 ： shy/261/chamber/c59e3c3d8145409ea2ba54eaedb961f2_guide.PCP
     * @return 文件后缀
     */
    public static Integer getResourceTypeByUrl(String url) {
        String suffix = checkFileTypeByUrl(url);
        if(suffix != null){
            if(Arrays.asList(FileUtils.IMG_SUFFIXES).contains(suffix.toUpperCase())){
                return FileTypeEnum.IMAGE.getType();
            }else if(Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(suffix.toUpperCase())){
                return FileTypeEnum.VIDEO.getType();
            }
        }
        return FileTypeEnum.OTHER.getType();
    }

    public static String getExt(String url) {
        int index = url.lastIndexOf('.') + 1;
        return url.substring(index);
    }

    /**
     * 获取后缀
     */
    public static String getSuffix(String answers) {
        if (StringUtils.isBlank(answers) || answers.lastIndexOf(COSClientUtils.DOT) == -1) {
            return "";
        }
        if (answers.contains(COSClientUtils.QUESTION_MARK)) {
            return answers.substring(answers.lastIndexOf(COSClientUtils.DOT), answers.lastIndexOf(COSClientUtils.QUESTION_MARK));
        }
        return answers.substring(answers.lastIndexOf(COSClientUtils.DOT));
    }
}
