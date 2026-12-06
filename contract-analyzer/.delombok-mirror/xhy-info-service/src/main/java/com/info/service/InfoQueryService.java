package com.info.service;

import com.info.entity.bo.XhyInfoQueryBo;
import com.info.entity.bo.XhyInfoSetBo;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyInfoSet;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.vo.SearchFieldVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月28日 09:34:00
 */
public interface InfoQueryService {

    XhyPage<XhyInfoQueryBo> getList(Integer shId, Integer page, Integer size);

    void update(Integer shId, XhyInfoQueryBo infoQuery);

    void create(XhyInfoQueryBo infoQuery);

    List<SearchFieldVo> getSearchField(Integer shId, Integer subjectId);

    void updateInfoSet(Integer shId, XhyInfoSetBo infoSet);

    List<XhyInfoSetBo> getByConditions(Integer shId, Integer infoId, boolean showAllField, List<Long> ids);
    /**
     * 导入信息查询结果集
     * @param infoId 信息查询id
     * @param file excel文件
     * @param conditions 已设置的查询条件
     * @return 动态字段结果
     */
    void importInfoSet(Integer infoId, MultipartFile file, List<FieldSearchConditionBo> conditions) throws IOException;

    void delete(Integer shId, Integer id);

    void deleteInfoSet(Integer shId, Long id);

    XhyPage<XhyInfoSetBo> searchInfoQueryByCondition(Integer shId, List<SearchFieldVo> conditions, Integer infoId,
                                                     Integer page, Integer size, boolean showAllField);

    XhyInfoQueryBo getById(Integer infoId);

    List<SearchFieldVo> getSortFields(Integer shId, Integer subjectId);

    List<XhyInfoSetBo> findInfoSetNeedSyncEs(Integer shId, Integer size);

    Boolean updateEsSyncStatus(Integer shId, List<Long> ids);
}
