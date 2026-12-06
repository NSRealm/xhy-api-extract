package com.shy.common.util;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.plugins.jpeg.JPEGImageWriteParam;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class JpegUtil {

    /**
     * 以JPEG编码保存图片
     *
     * @param dpi             分辨率
     * @param image_to_save   要处理的图像图片
     * @param JPEGcompression 压缩比
     * @param fos             文件输出流
     * @throws IOException
     */
    public static void saveAsJPEG(BufferedImage image_to_save, float JPEGcompression, OutputStream fos) throws IOException {
        // Image writer
        ImageWriter imageWriter = ImageIO.getImageWritersBySuffix("jpg").next();
        ImageOutputStream ios = ImageIO.createImageOutputStream(fos);
        imageWriter.setOutput(ios);
        //and metadata
        IIOMetadata imageMetaData = imageWriter.getDefaultImageMetadata(new ImageTypeSpecifier(image_to_save), null);


        JPEGImageWriteParam jpegParams = (JPEGImageWriteParam) imageWriter.getDefaultWriteParam();
        if (JPEGcompression >= 0 && JPEGcompression <= 1f) {
            jpegParams.setCompressionMode(JPEGImageWriteParam.MODE_EXPLICIT);
            jpegParams.setCompressionQuality(JPEGcompression);

        }

        imageWriter.write(imageMetaData, new IIOImage(image_to_save, null, null), jpegParams);
        ios.close();
        imageWriter.dispose();
    }

    /**
     * 压缩图片到目标大小以内（输出JPEG格式），适用于微信上传等有大小限制的场景
     *
     * @param imageBytes 原始图片字节
     * @param targetSize 目标大小（字节），如 1024 * 1024 = 1MB
     * @return 压缩后的图片字节（JPEG格式），如果不需要压缩则返回原始字节
     */
    public static byte[] compressToTargetSize(byte[] imageBytes, long targetSize) throws IOException {
        if (imageBytes == null || imageBytes.length <= targetSize) {
            return imageBytes;
        }

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (image == null) {
            return imageBytes;
        }

        int width = image.getWidth();
        int height = image.getHeight();

        // Step 1: 如果尺寸过大，先等比缩放（最大边不超过1920）
        int maxDimension = 1920;
        if (Math.max(width, height) > maxDimension) {
            double scale = (double) maxDimension / Math.max(width, height);
            image = scaleImage(image, (int) (width * scale), (int) (height * scale));
        }

        // Step 2: 逐步降低JPEG质量压缩，直到满足目标大小
        float quality = 0.8f;
        byte[] result;
        do {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            saveAsJPEG(image, quality, bos);
            result = bos.toByteArray();
            quality -= 0.1f;
        } while (result.length > targetSize && quality >= 0.3f);

        // Step 3: 如果还是太大，进一步等比缩小尺寸
        if (result.length > targetSize) {
            double scale = Math.sqrt((double) targetSize / result.length);
            int newWidth = Math.max((int) (image.getWidth() * scale), 1);
            int newHeight = Math.max((int) (image.getHeight() * scale), 1);
            image = scaleImage(image, newWidth, newHeight);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            saveAsJPEG(image, 0.7f, bos);
            result = bos.toByteArray();
        }

        return result;
    }

    private static BufferedImage scaleImage(BufferedImage src, int width, int height) {
        Image scaled = src.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        g.drawImage(scaled, 0, 0, null);
        g.dispose();
        return result;
    }

}
