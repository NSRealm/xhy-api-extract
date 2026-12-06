package com.shy.db.spi.activity;

import java.util.List;

/**
 * @author lxl
 * @Description 抽象接口
 * @createTime 2023年07月20日 15:21:00
 */
public interface TagInfoInclude {

    Long selfSignUserId();

    default void putTagIds(List<Long> tagIds){}

    void putTagName(String tagName);
}
