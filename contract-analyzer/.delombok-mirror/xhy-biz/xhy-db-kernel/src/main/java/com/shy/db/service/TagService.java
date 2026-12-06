package com.shy.db.service;

import com.shy.common.dto.SubjectTagDto;
import com.shy.db.entity.XhyTag;
import com.shy.db.entity.XhyTagGroup;
import com.shy.db.entity.XhyTagSubject;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 标签api
 * @createTime 2024年05月24日 10:41:00
 */
public interface TagService {

    Map<String, Object> groupList(Integer shId, Integer page, Integer size);

    List<XhyTag> getTagsByShId(Integer shId);

    void addGroup(XhyTagGroup record);

    void updateGroup(XhyTagGroup record);

    void deleteGroup(Integer groupId);

    /**
     * 管理端删除标签组：先按登录租户校验分组归属。
     */
    void deleteGroup(Integer groupId, Integer shId);

    void moveGroup(Integer shId, Integer groupId, Integer sortOrder);

    void addTag(XhyTag tag);

    void updateTag(XhyTag tag);

    void deleteTag(Integer tag);

    /**
     * 管理端删除标签：先按登录租户校验标签归属。
     */
    void deleteTag(Integer tag, Integer shId);

    void processSubjectTag(Integer shId, Long subjectId, Integer subjectType, List<Integer> tagIds);

    List<Integer> getTagIdsBySubjectId(Long subjectId,Integer subjectType);

    Map<Long,List<Integer>> getTagIdsBySubjectIds(Integer shId, List<Long> subjectIds, Integer subjectType);

    List<XhyTagSubject> getBySubjectIds(Integer shId, List<Long> subjectIds, Integer subjectType);

    void batchInsert(List<XhyTagSubject> tags);

    List<Long> getSubjectIdsByTagIds(Integer shId, List<Integer> tagIds, Integer subjectType);

    List<XhyTag> getTagByIds(List<Integer> tagIds);

    List<XhyTagSubject> getTagInfos(Long subjectId, Integer subjectType);

    /**
     * 管理端主体标签：按登录租户过滤，避免只凭主体 ID 读取其他协会的标签。
     */
    List<XhyTagSubject> getTagInfos(Long subjectId, Integer subjectType, Integer shId);

    void addSubjectTag(XhyTagSubject tagSubject);

    void deleteSubjectTag(Long tsId);

    /**
     * 管理端删除主体标签：先按登录租户校验记录归属。
     */
    void deleteSubjectTag(Long tsId, Integer shId);

    void batchAddSubjectTags(SubjectTagDto subjectTagDto);

    void batchDeleteSubjectTags(SubjectTagDto subjectTagDto);

    List<Integer> batchGetSubjectTags(Integer shId, List<Long> subjectIds, Integer subjectType);

    /**
     * 小程序会员名录：标签分组及组内标签（二级结构）
     */
    List<XhyTagGroup> listMemberTagTreeForWx(Integer shId);

    /**
     * 某分组下未删除的标签列表（按商会隔离）
     */
    List<XhyTag> listTagsByGroupId(Integer shId, Long groupId);
}
