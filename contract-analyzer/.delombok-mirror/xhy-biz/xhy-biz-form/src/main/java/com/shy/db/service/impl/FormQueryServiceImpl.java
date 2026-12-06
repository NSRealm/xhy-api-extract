package com.shy.db.service.impl;

import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.db.dao.XhyFormAnswerMapper;
import com.shy.db.dao.XhyFormFieldMapper;
import com.shy.db.dao.XhyGlobalFormConfigMapper;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.FormQueryService;
import com.shy.db.service.support.FormFieldReadSupport;
import com.shy.db.util.ZPExample;
import tk.mybatis.mapper.entity.Example;

import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * {@link FormQueryService} 默认实现：只依赖 mapper（+ 表单字段只读支撑），不注入任何 Service（#4049）。
 */
@Service
public class FormQueryServiceImpl implements FormQueryService {

    @Autowired
    private XhyGlobalFormConfigMapper formConfigMapper;
    @Autowired
    private XhyFormAnswerMapper answerMapper;
    @Autowired
    private FormFieldReadSupport formFieldReadSupport;
    @Autowired
    private XhyFormFieldMapper fieldMapper;

    @Override
    public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
        // 与 FormServiceImpl#getGlobalFormConfig 逐字一致
        return formConfigMapper.selectByPrimaryKey(shId);
    }

    @Override
    public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
        // 与 FormServiceImpl#getAnsByRecordIdLimitOne 逐字一致（字段池表单取 poolForm，按创建时间倒序取一条）
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long poolForm = formConfig.subjectPoolForm(formId);

        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andEqualTo("recordId", recordId)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        XhyFormAnswer answer = answerMapper.selectByExampleLimitOne(example);
        if (answer == null) {
            return null;
        }
        answer.trans2Answers(formFieldReadSupport.getFormAllFields(shId, formId));
        return answer;
    }

    @Override
    public List<XhyFormAnswer> getAnsByRecordIdExact(Integer shId, Long formId, Long recordId) {
        // 与 FormServiceImpl#getAnsByRecordIdExact 逐字一致
        if (recordId == null) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("formId", formId).andEqualTo("recordId", recordId)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("page_id asc, idx asc");
        List<XhyFormAnswer> formAnswers = answerMapper.selectByExample(example);
        List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
        formAnswers.forEach(answer -> answer.trans2Answers(fields));
        return formAnswers;
    }

    @Override
    public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
        // 与 FormServiceImpl#getFields(3 参) 一致：转发到 4 参重载
        return getFields(shId, formId, onlyShow, null);
    }

    @Override
    public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow, Boolean hiddenSign) {
        // 与 FormServiceImpl#getFields(4 参) 逐字一致
        ZPExample example = new ZPExample(XhyFormField.class);
        Example.Criteria criteria = example.or().andEqualTo("formId", formId).andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        if (onlyShow) {
            criteria.andEqualTo("onShow", 1);
        }
        if(hiddenSign != null && hiddenSign){
            criteria.andNotEqualTo("paramType", FormFieldTypeEnum.HAND_SIGN.getCode());
        }
        example.setOrderByClause("page_id,sort_order");
        List<XhyFormField> formFields = fieldMapper.selectByExample(example);
        formFieldReadSupport.fillOptionCounter(formFields);

        return formFields;
    }

    @Override
    public XhyFormField getFieldByProperty(Integer shId, Long formId, String fieldProperty) {
        // 与 FormServiceImpl#getFieldByProperty 逐字一致
        ZPExample example = new ZPExample(XhyFormField.class);
        example.and().andEqualTo("shId", shId).andEqualTo("formId", formId)
                .andEqualTo("fieldProperty", fieldProperty).andEqualTo("deleted", 0);
        return fieldMapper.selectByExampleLimitOne(example);
    }
}
