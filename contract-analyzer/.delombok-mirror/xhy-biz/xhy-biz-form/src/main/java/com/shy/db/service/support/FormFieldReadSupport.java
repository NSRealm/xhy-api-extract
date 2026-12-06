package com.shy.db.service.support;

import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.db.dao.XhyFormFieldMapper;
import com.shy.db.entity.XhyFormField;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 表单字段只读支撑（xhy_form_field）：只依赖 XhyFormFieldMapper 与 RedisUtil，不注入任何 Service。
 * <p>
 * 原为 FormServiceImpl 的私有方法 getFormAllFields / fillOptionCounter，因需要在 FormQueryService
 * （表单只读面）与 FormServiceImpl 之间共用一份实现而下沉到本类：放 support 包可保持"不被
 * DataSourceAspect 切点命中、继承外层已设数据源"的原有行为，读写库路由不变
 * （xhy Bean 循环依赖治理 #4049）。
 */
@Component
public class FormFieldReadSupport {

    @Autowired
    private XhyFormFieldMapper fieldMapper;
    @Autowired
    private RedisUtil redisUtil;

    /**
     * 取表单的全部字段（含协会级 shId=0 的系统字段）；与原 FormServiceImpl#getFormAllFields 逐字一致
     */
    public List<XhyFormField> getFormAllFields(Integer shId, Long formId) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andIn("shId", Arrays.asList(shId, 0)).andEqualTo("formId", formId);
        List<XhyFormField> formFields = fieldMapper.selectByExample(example);
        fillOptionCounter(formFields);
        return formFields;
    }

    /**
     * 回填选项计数（存 redis）；与原 FormServiceImpl#fillOptionCounter 逐字一致（异常静默吞掉）
     */
    public void fillOptionCounter(List<XhyFormField> formFields) {
        try {
            formFields.forEach(e -> {
                if (e.getCounterEnable() && e.getOption() != null) {
                    e.getOption().forEach(a -> {
                        Object count = redisUtil.get(Constants.FIELD_OPTION_COUNT + e.getId() + ":" + a.getId());
                        a.setC(count != null ? Integer.parseInt(count.toString()) : null);
                    });
                }
            });
        }catch (Exception ignored){
        }
    }
}
