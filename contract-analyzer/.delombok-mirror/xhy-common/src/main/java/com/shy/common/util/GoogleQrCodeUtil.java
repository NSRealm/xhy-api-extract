package com.shy.common.util;

import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class GoogleQrCodeUtil {

    @Resource
    private COSClientUtils cosClientUtils;

    // 谷歌生成二维码存放到cos
    public String getQRCodeImage(String text, int width, int height, Integer shId) {
        byte[] pngData = ZxingUtil.encode(text, width, height);
        if (null == pngData) {
            return null;
        }
        return cosClientUtils.uploadFile(pngData, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
    }

}
