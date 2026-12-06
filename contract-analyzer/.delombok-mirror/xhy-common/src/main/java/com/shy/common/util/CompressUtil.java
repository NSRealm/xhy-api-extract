package com.shy.common.util;

import cn.hutool.core.exceptions.ValidateException;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry;
import org.apache.commons.compress.archivers.sevenz.SevenZFile;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.compress.compressors.CompressorInputStream;
import org.apache.commons.compress.compressors.CompressorStreamFactory;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 通用压缩文件工具类，支持多种压缩格式
 * 支持格式：zip, 7z, tar, gz, tar.gz等
 *
 * @author DoubleZ
 */
public class CompressUtil {
    private static final Logger log = LoggerFactory.getLogger(CompressUtil.class);
    
    // 文件魔数映射表，用于根据文件头识别文件类型
    private static final Map<String, byte[]> FILE_SIGNATURES = new HashMap<>();
    
    static {
        // ZIP文件的魔数
        FILE_SIGNATURES.put("zip", new byte[]{0x50, 0x4B, 0x03, 0x04});
        // 7Z文件的魔数
        FILE_SIGNATURES.put("7z", new byte[]{0x37, 0x7A, (byte) 0xBC, (byte) 0xAF, 0x27, 0x1C});
        // RAR文件的魔数 (RAR5)
        FILE_SIGNATURES.put("rar", new byte[]{0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x01, 0x00});
        // RAR文件的魔数 (RAR4)
        FILE_SIGNATURES.put("rar4", new byte[]{0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x00});
        // TAR文件的魔数 (ustar格式)
        FILE_SIGNATURES.put("tar", new byte[]{0x75, 0x73, 0x74, 0x61, 0x72});
        // GZ文件的魔数
        FILE_SIGNATURES.put("gz", new byte[]{0x1F, (byte) 0x8B, 0x08});
    }

    /**
     * 创建一个临时目录
     * @return 临时目录File对象
     */
    public static File createTempDir() {
        String tempDirPath = System.getProperty("java.io.tmpdir");
        File tempDir = new File(tempDirPath, UUIDGen.getUUID());
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }
        return tempDir;
    }

    /**
     * 解压各种格式的压缩文件到默认临时目录
     * 通过检测文件魔数自动识别文件类型
     *
     * @param inputStream 压缩文件输入流
     * @return 解压后的目录File对象
     * @throws Exception 解压过程中的异常
     */
    public static File decompress(InputStream inputStream) throws Exception {
        File tempDir = createTempDir();
        File unzipDir = decompress(inputStream, tempDir);
        if (unzipDir.listFiles() == null || Objects.requireNonNull(unzipDir.listFiles()).length == 0) {
            throw new ValidateException("未读取到文件！");
        }
        return unzipDir;
    }

    /**
     * 解压各种格式的压缩文件到指定目录
     * 通过检测文件魔数自动识别文件类型
     *
     * @param inputStream 压缩文件输入流
     * @param destDir 解压目标目录
     * @return 解压后的目录File对象
     * @throws Exception 解压过程中的异常
     */
    public static File decompress(InputStream inputStream, File destDir) throws Exception {
        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        // 创建临时文件并保存输入流内容
        File tempFile = File.createTempFile("compressed", ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            // 将输入流的内容复制到临时文件，同时确保可以重新读取
            byte[] buffer = new byte[8192];
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
                baos.write(buffer, 0, bytesRead);
            }
            
            // 检测文件类型
            String fileType = detectFileType(baos.toByteArray());
            log.info("检测到文件类型: {}", fileType);
            
            // 根据文件类型选择不同的解压方法
            switch (fileType) {
                case "zip":
                    return unzip(tempFile, destDir);
                case "7z":
                    return un7z(tempFile, destDir);
                case "rar":
                case "rar4":
                    throw new UnsupportedOperationException("RAR格式需要第三方库支持，请考虑使用junrar库");
                case "tar":
                    return untar(Files.newInputStream(tempFile.toPath()), destDir);
                case "gz":
                    // 检查是否为tar.gz (通过读取gz内容的前几个字节)
                    try (CompressorInputStream gzIn = new CompressorStreamFactory()
                            .createCompressorInputStream(CompressorStreamFactory.GZIP, Files.newInputStream(tempFile.toPath()));
                         BufferedInputStream bis = new BufferedInputStream(gzIn)) {
                        byte[] tarCheck = new byte[5];
                        bis.mark(5);
                        bis.read(tarCheck, 0, 5);
                        bis.reset();
                        
                        // 检查解压后的内容是否为tar文件
                        if (matchesSignature(tarCheck, FILE_SIGNATURES.get("tar"))) {
                            return untargz(Files.newInputStream(tempFile.toPath()), destDir);
                        } else {
                            return ungzip(Files.newInputStream(tempFile.toPath()), destDir, "decompressed");
                        }
                    } catch (Exception e) {
                        // 如果无法检测是否为tar.gz，则尝试作为普通gz处理
                        return ungzip(Files.newInputStream(tempFile.toPath()), destDir, "decompressed");
                    }
                default:
                    // 尝试通过通用方法处理
                    return extractArchive(tempFile, destDir);
            }
        } finally {
            // 确保临时文件被删除
            if (!tempFile.delete()) {
                tempFile.deleteOnExit();
            }
        }
    }
    
    /**
     * 检测文件类型
     * 通过文件头部的魔数识别文件类型
     *
     * @param header 文件头部字节
     * @return 文件类型
     */
    public static String detectFileType(byte[] header) {
        // 确保有足够的字节进行检查
        if (header == null || header.length < 4) {
            return "";
        }
        
        // 检查每种文件类型的魔数
        for (Map.Entry<String, byte[]> entry : FILE_SIGNATURES.entrySet()) {
            if (matchesSignature(header, entry.getValue())) {
                return entry.getKey();
            }
        }
        
        return "";
    }
    
    /**
     * 检查文件头是否匹配指定的魔数
     *
     * @param header 文件头部字节
     * @param signature 魔数字节数组
     * @return 是否匹配
     */
    private static boolean matchesSignature(byte[] header, byte[] signature) {
        if (header.length < signature.length) {
            return false;
        }
        
        for (int i = 0; i < signature.length; i++) {
            if (header[i] != signature[i]) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * 获取文件扩展名
     */
    private static String getFileExtension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return fileName.substring(lastDotIndex + 1);
    }

    /**
     * 获取文件基本名称（不含扩展名）
     */
    private static String getBaseName(String fileName) {
        if (fileName == null) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return fileName;
        }
        return fileName.substring(0, lastDotIndex);
    }

    /**
     * 解压ZIP文件
     */
    private static File unzip(File zipFile, File destDir) throws Exception {
        // 尝试用UTF-8编码打开
        try (ZipFile zip = new ZipFile(zipFile, "UTF-8")) {
            copyFile(destDir, zip);
        } catch (Exception e) {
            // 如果UTF-8失败，尝试GBK编码
            try (ZipFile zip = new ZipFile(zipFile, "GBK")) {
                copyFile(destDir, zip);
            }
        }
        return destDir;
    }

    private static void copyFile(File destDir, ZipFile zip) throws IOException {
        Enumeration<ZipArchiveEntry> entries = zip.getEntries();
        while (entries.hasMoreElements()) {
            ZipArchiveEntry entry = entries.nextElement();
            File outputFile = new File(destDir, entry.getName());
            if (entry.isDirectory()) {
                outputFile.mkdirs();
                continue;
            }
            outputFile.getParentFile().mkdirs();
            try (InputStream in = zip.getInputStream(entry);
                 FileOutputStream out = new FileOutputStream(outputFile)) {
                IOUtils.copy(in, out);
            }
        }
    }

    /**
     * 解压7Z文件
     */
    private static File un7z(File sevenZFile, File destDir) throws Exception {
        try (SevenZFile sevenZ = new SevenZFile(sevenZFile)) {
            SevenZArchiveEntry entry;
            while ((entry = sevenZ.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    new File(destDir, entry.getName()).mkdirs();
                } else {
                    File outputFile = new File(destDir, entry.getName());
                    // 确保父目录存在
                    outputFile.getParentFile().mkdirs();
                    
                    try (FileOutputStream out = new FileOutputStream(outputFile)) {
                        byte[] content = new byte[(int) entry.getSize()];
                        sevenZ.read(content);
                        out.write(content);
                    }
                }
            }
        }
        return destDir;
    }

    /**
     * 解压TAR文件
     */
    private static File untar(InputStream inputStream, File destDir) throws Exception {
        try (TarArchiveInputStream tarIn = new TarArchiveInputStream(inputStream)) {
            return extractArchiveStream(tarIn, destDir);
        }
    }

    /**
     * 解压GZIP文件
     */
    private static File ungzip(InputStream inputStream, File destDir, String fileName) throws Exception {
        try (CompressorInputStream gzIn = new CompressorStreamFactory()
                .createCompressorInputStream(CompressorStreamFactory.GZIP, inputStream)) {
            File outputFile = new File(destDir, fileName);
            try (FileOutputStream out = new FileOutputStream(outputFile)) {
                org.apache.commons.io.IOUtils.copy(gzIn, out);
            }
        }
        return destDir;
    }

    /**
     * 解压TAR.GZ文件
     */
    private static File untargz(InputStream inputStream, File destDir) throws Exception {
        try (CompressorInputStream gzIn = new CompressorStreamFactory()
                .createCompressorInputStream(CompressorStreamFactory.GZIP, inputStream);
             TarArchiveInputStream tarIn = new TarArchiveInputStream(gzIn)) {
            return extractArchiveStream(tarIn, destDir);
        }
    }

    /**
     * 通用解压方法
     */
    private static File extractArchive(File archiveFile, File destDir) throws Exception {
        try {
            String format = ArchiveStreamFactory.detect(new BufferedInputStream(Files.newInputStream(archiveFile.toPath())));
            try (ArchiveInputStream archiveInputStream = new ArchiveStreamFactory()
                    .createArchiveInputStream(format, Files.newInputStream(archiveFile.toPath()))) {
                return extractArchiveStream(archiveInputStream, destDir);
            }
        } catch (Exception e) {
            log.error("不支持的压缩格式或文件损坏", e);
            throw new Exception("不支持的压缩格式或文件损坏", e);
        }
    }

    /**
     * 从ArchiveInputStream提取文件
     */
    private static File extractArchiveStream(ArchiveInputStream archiveInputStream, File destDir) throws IOException {
        ArchiveEntry entry;
        while ((entry = archiveInputStream.getNextEntry()) != null) {
            if (!archiveInputStream.canReadEntryData(entry)) {
                continue;
            }
            
            File outputFile = new File(destDir, entry.getName());
            if (entry.isDirectory()) {
                if (!outputFile.exists()) {
                    outputFile.mkdirs();
                }
            } else {
                // 确保父目录存在
                File parent = outputFile.getParentFile();
                if (!parent.exists()) {
                    parent.mkdirs();
                }
                
                try (FileOutputStream out = new FileOutputStream(outputFile)) {
                    IOUtils.copy(archiveInputStream, out);
                }
            }
        }
        return destDir;
    }
} 