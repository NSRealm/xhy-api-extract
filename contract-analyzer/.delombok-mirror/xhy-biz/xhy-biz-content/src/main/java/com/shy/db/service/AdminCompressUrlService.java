package com.shy.db.service;

import com.shy.common.vo.CompressUrlListVo;
import com.shy.db.entity.XhyCompressUrl;

import java.util.List;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/6/19
 */
public interface AdminCompressUrlService {

    List<CompressUrlListVo> getList(Integer shId, Integer status, String title, String courseTitle);

    /**
     * 批量开始压缩，仅处理 status=0（待压缩）的记录
     *
     * @param ids 压缩记录ID列表
     */
    void startCompress(List<Integer> ids);

    void modifySourceUrl(Integer id);

    void deleteCompress(Integer id);

    XhyCompressUrl findByJobId(String jobId);

    void update(XhyCompressUrl compressUrl);
}
