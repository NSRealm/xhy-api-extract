package com.shy.db.spi.handler;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;

import java.util.List;

/**
 * @author lxl
 * @Description 动态表头-表单处理器
 * @createTime 2026年05月12日 15:35:00
 */
public interface ListColumnFormHandler {

    List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId,Integer subType);

    default List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType, Integer signUpType) {
        return getColumnFormFields(shId, subjectId, subType);
    }

    List<Long> getColumnFormIds(Integer shId, Long subjectId,Integer subType);

    default List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType, Integer signUpType) {
        return getColumnFormIds(shId, subjectId, subType);
    }

    List<ListColumnTypeEnum> getListType();
}
