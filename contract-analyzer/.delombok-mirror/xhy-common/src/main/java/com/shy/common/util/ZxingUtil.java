package com.shy.common.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lxl
 * @description 谷歌开源图形码工具类
 */
public class ZxingUtil {

    private static final Logger logger = LoggerFactory.getLogger(ZxingUtil.class);

    /**
     * 生成二维码字节数组
     *
     * @param contents 二维码文字内容
     * @param width    宽
     * @param height   高
     * @return
     */
    public static byte[] encode(String contents, int width, int height, String title) {
        BufferedImage bufImg = null;
        byte[] bs = null;
        Map<EncodeHintType, Object> hints = new HashMap<>();
        // 指定纠错等级
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 1);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        ByteArrayOutputStream out = null;
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(contents, BarcodeFormat.QR_CODE, width, height, hints);
            MatrixToImageConfig config = new MatrixToImageConfig(0xFF000001, 0xFFFFFFFF);
            bufImg = MatrixToImageWriter.toBufferedImage(bitMatrix, config);
            // 添加二维码的标题
            if (StringUtils.isNotBlank(title)) {
                bufImg = addTitleToQRCode(bufImg, title);
            }

            out = new ByteArrayOutputStream();
            ImageIO.write(bufImg, "jpg", out);
            bs = out.toByteArray();
        } catch (Exception e) {
            logger.error("", e);
        } finally {
            //释放资源
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    logger.error("", e);
                }
            }
            if (bufImg != null) {
                bufImg.flush();
                bufImg.getGraphics().dispose();
            }
        }
        return bs;
    }

    /**
     * 给 source 顶部添加居中文字
     */
    public static BufferedImage addTitleToQRCode(BufferedImage qrCodeImage, String declareText) {
        // 假定字体和大小
        Font font = new Font(null, Font.BOLD, 15);
        BufferedImage dummyImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2dDummy = (Graphics2D) dummyImage.getGraphics();
        g2dDummy.setFont(font);
        FontMetrics fontMetrics = g2dDummy.getFontMetrics();

        // 计算文本所需的最大宽度和总高度
        int textWidth = 0;
        int lineHeight = fontMetrics.getHeight();
        String[] lines = declareText.split("\n");
        for (String line : lines) {
            int lineWidth = fontMetrics.stringWidth(line);
            if (lineWidth > textWidth) {
                textWidth = lineWidth;
            }
        }
        int textHeight = lineHeight * lines.length + 10;

        // 创建新的BufferedImage，宽度为文本和二维码宽度的较大者，高度为两者之和
        int newWidth = Math.max(qrCodeImage.getWidth(), textWidth) + 20;
        int newHeight = textHeight + qrCodeImage.getHeight();
        BufferedImage newImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);

        Graphics2D g2 = (Graphics2D) newImage.getGraphics();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 设置背景颜色为白色并填充
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, newWidth, newHeight);

        // 设置文本颜色为黑色
        g2.setColor(Color.BLACK);
        g2.setFont(font);

        // 在新图片的顶部区域绘制文本
        int y = fontMetrics.getAscent() + 10;
        for (String line : lines) {
            int lineWidth = fontMetrics.stringWidth(line);
            int x = (newWidth - lineWidth) / 2; // 居中绘制
            g2.drawString(line, x, y);
            y += lineHeight;
        }

        // 在下面绘制原始的二维码图片
        g2.drawImage(qrCodeImage, (newWidth - qrCodeImage.getWidth()) / 2, textHeight, null);
        g2.dispose();

        return newImage;
    }

    /**
     * 生成二维码字节数组
     *
     * @param contents 二维码文字内容
     * @param width    宽
     * @param height   高
     */
    public static byte[] encode(String contents, int width, int height) {
        return encode(contents, width, height, null);
    }
}
