package com.shy.db.service;

import com.shy.common.dto.AcitivityTagDto;
import com.shy.db.spi.activity.TagInfoInclude;
import com.shy.db.entity.TkActivityTag;
import com.shy.db.entity.XhySignUpUser;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/18
 */
public interface ActivityTagService {

    List<TkActivityTag> getList(int shId, Integer type);

    int updateActivityTagById(TkActivityTag record, Integer shId);

    int deleteLogic(Integer shId, Long id);

    int addTag(TkActivityTag record);

    TkActivityTag getById(Long tagId);

    void syncJob(Integer shId);

    void saveTagSort(List<TkActivityTag> list, Integer shId);

    TkActivityTag findByJobId(Integer shId, Integer jobId);

    /**
     * 填充活动身份
     */
    void setTagInfo(List<? extends TagInfoInclude> list);

    /**
     * 修改活动身份
     */
    void updateUserTag(XhySignUpUser activityUser);

    Map<Long, TkActivityTag> getByIds(List<Long> tagIds);

    List<Long> getCommonTags(Integer shId, List<Long> signUserIds);

    void batchAddTags(AcitivityTagDto acitivityTagDto);

    void batchDeleteTags(AcitivityTagDto acitivityTagDto);
}
