package com.shy.resource.util;

import cn.hutool.core.io.FileUtil;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.PdfUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.client.PeriodicalClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 异步处理
 * @createTime 2024年04月10日 17:02:00
 */
@Component
public class AsyncUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AsyncUtil.class);
    @Resource
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Resource
    private PeriodicalClient periodicalClient;

    @Async("heavyTaskExecutor")
    public void pdf2Images(Integer shId, String url, String title, Long id) {
        try {
            log.info("==========开始生成电子会刊图片：{}", title);
            long startTime = System.currentTimeMillis();
            byte[] fileBytes = cosClientUtils.getFileBytesFromUrl(url);
            File[] files = PdfUtils.pdfToImg(fileBytes);
            AtomicInteger no = new AtomicInteger(1);
            String img = Arrays.stream(files).map(e -> {
                byte[] bytes = FileUtil.readBytes(e);
                return cosClientUtils.uploadFile(bytes, shId, title + no.getAndIncrement(), CosFilePathEnum.PERIODICAL, FileSuffixEnum.PNG);
            }).collect(Collectors.joining(","));
            log.info("==========电子会刊图片完成：{}，耗时：{}s", title, (System.currentTimeMillis() - startTime) / 1000);
            Map<String, String> imgMap = new HashMap<>();
            imgMap.put("img", img);
            periodicalClient.updatePdfImages(id, imgMap);
        } finally {
            redisUtil.del(Constants.PERIODICAL_IMG + shId);
        }
    }
}
