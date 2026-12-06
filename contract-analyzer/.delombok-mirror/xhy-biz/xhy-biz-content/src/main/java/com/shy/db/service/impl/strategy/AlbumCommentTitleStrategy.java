package com.shy.db.service.impl.strategy;

import com.shy.db.entity.ZpComment;
import com.shy.db.service.AlbumPhotoService;
import com.shy.db.service.AlbumService;
import com.shy.db.service.strategy.CommentTitleStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 相册评论标题策略（type=3）
 *
 * @author lxl
 * @since 2026-07-22
 */
@Component
public class AlbumCommentTitleStrategy implements CommentTitleStrategy {

    @Autowired
    private AlbumPhotoService photoService;
    @Autowired
    private AlbumService albumService;

    @Override
    public int getType() {
        return 3;
    }

    @Override
    public String getTitle(ZpComment comment) {
        Integer albumId = photoService.getDetail(comment.getSubjectId().intValue()).getAlbumId();
        return albumService.findById(albumId).getTitle();
    }
}
