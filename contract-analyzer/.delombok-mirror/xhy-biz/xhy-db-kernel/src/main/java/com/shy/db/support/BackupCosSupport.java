package com.shy.db.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import com.shy.common.util.COSClientUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 全量备份 COS 支撑：将各域导出接口返回的 COS 文件复制到备份临时目录。
 * 由 kernel 提供（COS 管道属装配层能力），各域备份贡献者注入使用——依赖方向「业务域 → kernel」不破。
 */
@Component
public class BackupCosSupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(BackupCosSupport.class);
    @Resource
    private COSClientUtils cosClientUtils;

    /**
     * 将已有导出接口返回的文件复制到全量备份临时目录
     *
     * @param exportUrl 域导出方法返回的 COS url（可为空：无数据）
     * @param destKey   备份临时目录目标 key
     * @param title     备份条目名（日志用）
     */
    public void copyExportUrlToTemp(String exportUrl, String destKey, String title) {
        if (StrUtil.isBlank(exportUrl)) {
            log.info("【全量数据备份】{}导出结果为空，跳过", title);
            return;
        }
        cosClientUtils.copyFile(COSClientUtils.getKey(URLUtil.decode(exportUrl)), destKey);
    }
}
