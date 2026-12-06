package com.shy.db.service;

import com.shy.common.vo.DataSourceVo;
import com.shy.db.entity.XhyClassification;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 标签service
 *
 * @author liujinhua
 * @since 2.7.7
 */
public interface ClassificationService {

    /**
     * 根据标签类型获取全部标签
     *
     * @param shId   shId
     * @param type   标签类型 1-专家风采 2-分支机构 3-相册视频 4 会刊 5文件库
     * @param isShow
     * @return 标签
     */
    List<XhyClassification> getListByType(Integer shId, Integer type, Boolean isShow);

    List<XhyClassification> getListByType(Integer shId, Integer type, Integer parentId, Boolean isShow, String sortField, String sortType);

    /**
     * 添加一个标签
     *
     * @param tag 标签
     */
    void addOne(XhyClassification classification);

    /**
     * 修改一个标签
     *
     * @param tag 标签
     */
    void updateOne(XhyClassification classification);

    /**
     * 修改分类：先按 id + sh_id 校验归属，避免跨租户改写。
     */
    void updateOne(XhyClassification classification, Integer shId);

    /**
     * 删除一个标签，使用该标签的对象会根据实际情况对标签进行置空或同步删除等
     *
     * @param tagId 标签id
     */
    void logicDeleteOne(Integer tagId);

    /**
     * 删除分类：先按 id + sh_id 校验归属。
     */
    void logicDeleteOne(Integer tagId, Integer shId);

    /**
     * 上移下移
     *
     * @param tagId  标签id
     * @param upDown 1 上移 -1 下移
     */
    void moveUpOrDown(Integer tagId, Integer sortOrder);

    /**
     * 上移下移：先按 id + sh_id 校验归属。
     */
    void moveUpOrDown(Integer tagId, Integer sortOrder, Integer shId);

    Map<String, Object> getListWithTotal(Integer shId, int type, Integer page, Integer size);

    Map<String, Object> getListWithTotal(Integer shId, int type, Integer parentId, Integer page, Integer size, String sortField, String sortType);

    void batchUpdate(List<XhyClassification> tagList);

    /**
     * 批量修改分类：逐条按 id + sh_id 校验归属。
     */
    void batchUpdate(List<XhyClassification> tagList, Integer shId);

    Map<Integer, String> getTagNameByIds(Integer shId, List<Integer> ids);

    void sortByWord(Integer shId, Integer type);

    Map<String, Integer> getTagNameIdMap(Integer shId, Integer type);

    LinkedHashMap<Integer, String> getTagIdNameMap(Integer shId, Integer type);

    List<XhyClassification> getTagByIds(List<? extends Number> usedTagId);

    void batchInsertTags(List<XhyClassification> tagList);

    List<XhyClassification> getByTypeAndName(Integer shId, Integer type, List<String> tagName);

    XhyClassification createCommonOne(Integer shId, Integer type, String tagName, Boolean isShow, Integer sortOrder);

    /**
     * 修改标签是否显示的状态
     *
     * @param id     标签id
     * @param isShow 是否显示 false-不显示 true-显示
     */
    void updateIsShowStatus(Integer id, Boolean isShow);

    /**
     * 修改标签显示状态：先按 id + sh_id 校验归属。
     */
    void updateIsShowStatus(Integer id, Boolean isShow, Integer shId);

    Map<Integer, String> getIdTagNameMap(Integer shId, Integer type);

    List<DataSourceVo> getClassificationDataSource(Integer shId, Integer type, Integer parentId);

    List<XhyClassification> getByIds(Integer shId, List<Integer> ids);

    XhyClassification getById(Integer classificationId);

    /**
     * 按 id + sh_id 查询未删除的分类，供管理端更新前校验归属。
     */
    XhyClassification getById(Integer classificationId, Integer shId);

    /**
     * 分类树形结构（一级 + 二级 childTags），通用化方法，任意 type 可用。
     * 当某 type 的业务还没启用二级时，返回结果中所有节点 childTags 为空，行为等价于纯一级列表。
     *
     * @param shId 商会 id
     * @param type 标签类型（{@link com.shy.common.enums.ClassificationTypeEnum}）
     * @return 一级分类列表，每个一级的 childTags 字段挂载其二级
     */
    List<XhyClassification> getTagTree(Integer shId, Integer type);
}
