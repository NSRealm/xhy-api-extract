package com.shy.common.itfc;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.SubjectEnum;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 动态列表vo
 * @createTime 2024年12月03日 15:51:00
 */
public interface ListColumnItem {

    Long getId();

    void setFieldAnswers(Map<Long, List<FormAnswerItem>> formAnswerMap);

    Map<Long, List<FormAnswerItem>> getFieldAnswers();

    /**
     * @return 是否有引用用户/单位字段
     */
    default Boolean hasRefSubjectFields(){
        return false;
    }

    /**
     * @return 获取用户/单位id
     */
    default SubjectEnum formSubject(){
        return null;
    }

    /**
     * @return 获取用户/单位id
     */
    default Long getSubjectId(){
        return null;
    }

}
