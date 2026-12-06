package com.shy.db.service;

import com.shy.db.entity.XhyListColumnConfig;
import com.shy.db.vo.ListColumnConfigVo;
import com.shy.db.vo.ListColumnSearchFieldsDto;
import com.shy.common.vo.SearchFieldVo;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface ListColumnConfigService {

    List<XhyListColumnConfig> getUserListColumns(Integer shId);

    /**
     * 获取列表配置
     * @param shId     协会id
     * @param subType 子类型，仅会员列表使用 0 全部 1单位会员 2个人会员
     * @param listType @see ListColumnTypeEnum
     * @param subjectId 列表主体不同时使用，目前仅活动列表使用，为活动id
     * @return 列表表头配置
     */
    List<XhyListColumnConfig> getListColumns(Integer shId, Integer subType, Integer listType, Long subjectId);

    /**
     * @param signUpType {@link com.shy.db.enums.SignUpTypeEnum}，非空时与 subjectId 共同定位报名配置（解决与活动 id 撞号问题）；null 时行为同原四参数方法
     */
    List<XhyListColumnConfig> getListColumns(Integer shId, Integer subType, Integer listType, Long subjectId, Integer signUpType);

    void updateListColumnConfigs(ListColumnConfigVo listColumnConfigVo);

    List<SearchFieldVo> searchAbleFields(ListColumnSearchFieldsDto fieldsDto);

    void copy(Integer shId, Integer subType, Integer listType, long oldSubjectId, Long newSubjectId);

}
