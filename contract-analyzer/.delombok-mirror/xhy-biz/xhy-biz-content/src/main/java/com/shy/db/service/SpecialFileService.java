package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.entity.ZpSpecialFile;

import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/9/30
 */
public interface SpecialFileService {

    Map<String, Object> getList(Integer shId, Integer page, Integer size, Integer tagId, String keyword);

    void save(ZpSpecialFile specialFile);

    void delete(Integer id, Integer shId);

    /**
     * 批量删除文件（校验均属当前协会，依次执行与单条删除相同的逻辑删除与排序修正）
     *
     * @param shId    商会 id
     * @param fileIds 文件主键 id 列表
     */
    void batchDelete(Integer shId, List<Integer> fileIds);

    ZpSpecialFile read(Integer shId, Integer id, Long memberId, Long userId);

    ZpSpecialFile findById(Integer id);

    Map<String, Object> getListWithRoleCode(Integer shId, Integer page, Integer size, XhyPrincipal principal, Integer tagId, String keyword);

    Map<String, Object> getListWithRoleCode(Integer shId, Integer page, Integer size, Long userId, Long memberId, Integer tagId, String keyword);

    void initSort(Integer shId);

    void move(Integer id, Integer sortOrder, Integer shId);

    void batchSave(List<ZpSpecialFile> specialFiles);
}
