package com.shy.db.spi.activity;

import java.util.List;
import java.util.Map;

/**
 * 活动标签只读 SPI —— 供 signup 域读取标签信息，解除 signup -> activity 的编译期依赖。
 */
public interface ActivityTagReadSpi {

    /** 填充活动标签信息到列表 */
    void setTagInfo(List<? extends TagInfoInclude> list);

    /** 批量查标签 */
    Map<Long, ActivityTagBo> getByIds(List<Long> tagIds);

    /** 查标签列表 */
    List<ActivityTagBo> getList(int shId, Integer type);

    /** 按职务查标签 */
    ActivityTagBo findByJobId(Integer shId, Integer jobId);
}
