package com.shy.db.service;

import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;

import java.util.List;

/**
 * 表单只读查询服务（form 域，mapper-only）。
 * <p>
 * 背景：FormService 是 form 域的枢纽门面（161 个方法），几乎所有模块的只读装配都要注入它，
 * 使它在 Bean 图里成为多个环的公共粘连点。本服务承接其中"只依赖 mapper"的只读方法，
 * 调用方改注入本服务即可消除对整张 FormService 的依赖（xhy Bean 循环依赖治理 #4049）。
 * <p>
 * 约定：本服务只放只读方法且只依赖 mapper；写方法与事务一律留在 FormService。
 * 实现类放在 {@code com.shy.db.service.impl} 以保持被 DataSourceAspect 切点命中，
 * 方法名保持 get/find/query 前缀，读写库路由与改造前一致。
 */
public interface FormQueryService {

    /**
     * 取协会全局表单配置（原 FormServiceImpl 实现为一行的 formConfigMapper.selectByPrimaryKey）
     */
    XhyGlobalFormConfig getGlobalFormConfig(Integer shId);

    /**
     * 按表单+记录取最新一条答案（含字段回填）：原 FormServiceImpl#getAnsByRecordIdLimitOne 原样下沉，
     * 只依赖 mapper 与 FormFieldReadSupport，供只读装配方（如从业登记、入会申请导出）使用（#4049）
     */
    XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId);

    /**
     * 按表单+记录取全部答案（不做字段池映射）：原 FormServiceImpl#getAnsByRecordIdExact 原样下沉
     */
    List<XhyFormAnswer> getAnsByRecordIdExact(Integer shId, Long formId, Long recordId);

    /**
     * 表单字段查询（仅展示 / 排除手签字段）：原 FormServiceImpl#getFields 两个重载原样下沉
     */
    List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow);

    List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow, Boolean hiddenSign);

    /**
     * 按字段属性取单个字段：原 FormServiceImpl#getFieldByProperty 原样下沉
     */
    XhyFormField getFieldByProperty(Integer shId, Long formId, String fieldProperty);
}
