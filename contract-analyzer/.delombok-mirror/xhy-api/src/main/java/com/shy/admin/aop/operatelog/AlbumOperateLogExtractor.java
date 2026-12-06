package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.bo.ZpAlbumDetail;
import com.shy.db.entity.TkAlbum;
import com.shy.db.service.AlbumService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 相册相关操作日志内容提取
 */
@Component
@Order(100)
public class AlbumOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            AdminOperateEnum.DELETE_ALBUM, AdminOperateEnum.PUBLISH_ALBUM, AdminOperateEnum.EDIT_ALBUM)));

    @Autowired
    private AlbumService albumService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        if (param instanceof Integer) {
            TkAlbum album = albumService.findById((Integer) param);
            return album != null ? album.getTitle() : "";
        }
        if (param instanceof ZpAlbumDetail) return ((ZpAlbumDetail) param).getTitle();
        if (param instanceof TkAlbum) return ((TkAlbum) param).getTitle();
        return "";
    }
}
