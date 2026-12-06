package com.shy.common.util;

import com.luciad.imageio.webp.WebPReadParam;
import me.chanjar.weixin.common.util.fs.FileUtils;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * @author lxl
 * @Description webp转换工具
 * @createTime 2023年02月16日 11:54:00
 */
public class WebpUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WebpUtil.class);

    /**
     * webp格式的图片转换成jpg
     * @param src webp图片字节数组
     * @return jpg图片字节数组
     */
    public static byte[] webp2Jpg(byte[] src, String format) {
        ImageReader imageReader = ImageIO.getImageReadersByMIMEType("image/webp").next();
        WebPReadParam readParam = new WebPReadParam();
        readParam.setBypassFiltering(true);
        try (
            ByteArrayInputStream bis = new ByteArrayInputStream(src);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            FileImageInputStream fis = new FileImageInputStream(FileUtils.createTmpFile(bis, UUIDGen.getUUID(), "webp"))) {
            imageReader.setInput(fis);
            BufferedImage bufferedImage = imageReader.read(0, readParam);
            ImageIO.write(bufferedImage, format, bos);
            return bos.toByteArray();
        } catch (Exception e) {
            log.error("webp转换失败", e);
            return new byte[0];
        }
    }
}
