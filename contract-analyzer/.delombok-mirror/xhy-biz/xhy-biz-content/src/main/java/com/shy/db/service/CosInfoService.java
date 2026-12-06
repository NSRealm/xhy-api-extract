package com.shy.db.service;

import com.shy.db.dto.CosInfoDto;
import com.shy.db.entity.ZpCosInfo;

import java.util.List;
import java.util.Map;

public interface CosInfoService {

    void insertCosInfo(CosInfoDto dto);

    Object getCosFileSize();

    Float getCosFileSizeByShId(Integer shId);

    Map<String, Object> getFileListByShId(Integer shId, String remark, Byte commonlyUsed, Integer page, Integer size);

    void removeCommonlyUsedList(Integer shId, Integer[] ids);

    void addCommonlyUsedList(Integer shId, Integer[] ids);

    void updateRemark(Integer id, String remark, Integer shId);

    String getFileName(String url);

    ZpCosInfo getFileInfo(String url);

    Map<String, String> getFileNames(List<String> urls);

    Map<String, Object> getVideoList(Integer shId, Integer page, Integer size);
}
