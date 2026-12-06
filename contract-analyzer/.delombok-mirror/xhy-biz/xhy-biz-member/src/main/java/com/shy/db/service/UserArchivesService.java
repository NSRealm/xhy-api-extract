package com.shy.db.service;

import com.shy.db.entity.TkUserArchives;
import com.shy.db.entity.TkUserDepart;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/13
 */
public interface UserArchivesService {

    int insert(TkUserArchives record);

    List<TkUserArchives> selectList(Integer shId, Long memberId);

    int update(TkUserArchives userArchives);

    void deleteLastArchive(Long memberId, Integer shId);

    /**
     * 批量插入
     * @param archivesList
     * @return
     */
    int batchInsertSelectiveWithReturnId(List<TkUserArchives> archivesList);

    void addArchivesWhenDepart(Integer shId, Long memberId);

    void batchAddArchivesWhenDepart(List<TkUserDepart> departUserList);

    void addArchivesWhenBranchChange(Integer shId, Long memberId, Integer oldBranchId, Integer newBranchId);
}
