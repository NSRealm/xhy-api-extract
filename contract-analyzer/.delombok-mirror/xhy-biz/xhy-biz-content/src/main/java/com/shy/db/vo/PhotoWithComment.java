package com.shy.db.vo;

import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.entity.ZpComment;

import javax.persistence.Transient;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/23
 */
public class PhotoWithComment extends TkAlbumPhoto {

    @Transient
    private List<ZpComment> comments;

    public List<ZpComment> getComments() {
        return comments;
    }

    public void setComments(List<ZpComment> comments) {
        this.comments = comments;
    }
}
