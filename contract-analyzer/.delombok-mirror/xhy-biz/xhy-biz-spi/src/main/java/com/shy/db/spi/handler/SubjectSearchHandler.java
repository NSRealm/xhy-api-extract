package com.shy.db.spi.handler;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.shy.common.vo.AbstractSubject;
import com.shy.common.enums.SubjectSearchEnum;

/**
 * @author lxl
 * @Description 系统主体搜索处理器
 * @createTime 2026年05月13日 10:19:00
 */
public interface SubjectSearchHandler {

    Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds);

    List<AbstractSubject> getSubjectList(Integer shId, String keyword);

    /**
     * 对外场景可切换主体名称；未区分内外名称的数据源沿用原结果，主体 ID 不变。
     */
    default List<AbstractSubject> getSubjectList(Integer shId, String keyword, boolean externalDisplay) {
        return getSubjectList(shId, keyword);
    }

    default List<AbstractSubject> getSubjectList(Integer shId, String keyword, Integer subType) {
        return getSubjectList(shId, keyword);
    }

    default List<Long> getSubjectIdsByKeyword(Integer shId, String keyword) {
        List<AbstractSubject> subjectList = this.getSubjectList(shId, keyword);
        return subjectList.stream().map(AbstractSubject::getSubjectId).collect(Collectors.toList());
    }

    String getDataById(Integer shId, Long dataSourceId);

    SubjectSearchEnum searchSubject();
}
