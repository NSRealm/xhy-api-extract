package com.shy.common.itfc;

import com.shy.common.bo.FormFieldBo;

import java.util.List;

/**
 * 职务名称对外展示接口
 */
public interface JobNameExternalDisplay {

    /**
     * 获取会员id
     * @return
     */
    Long getMemberId();

    /**
     * 设置职务名称
     * @return
     */
    void setJobName(String jobName);

    /**
     * 获取表单答案
     * @return
     */
    List<FormFieldBo> getFormAnswers();

}
