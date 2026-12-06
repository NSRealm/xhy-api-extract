package com.shy.common.dto;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.util.FieldValueMasker;
import com.shy.common.util.FormDateUtils;
import com.shy.common.util.MobileCoverUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * AI/开放接口用的表单答案树：页 → 字段 → {@link FormAnswerItem}，结构与控制台表单展示对齐。
 */
public class SimpleFormAnswer {
    private List<FormPage> pages;

    public static SimpleFormAnswer fromFormPageBos(List<FormPageBo> pageBos) {
        return fromFormPageBos(pageBos, false);
    }

    /**
     * 带"严格脱敏"开关的转换：
     * <ul>
     *   <li>{@code strictMask=false}（既有行为）：只按**字段属性白名单**脱敏（`StaticFieldPool.sensitiveField()`）；</li>
     *   <li>{@code strictMask=true}：走统一的 {@link FieldValueMasker} **三层规则**（属性白名单 + 字段名关键词 + 内容正则兜底，
     *       并把生日派生为年龄段、图片/证照链接隐藏）——**AI/机器人等对外出口必须用严格模式**，
     *       否则客户自定义的"法人身份证号""微信""联系地址""头像"等字段会原样返回（实测漏点）。</li>
     * </ul>
     */
    public static SimpleFormAnswer fromFormPageBos(List<FormPageBo> pageBos, boolean strictMask) {
        SimpleFormAnswer out = new SimpleFormAnswer();
        if (CollUtil.isEmpty(pageBos)) {
            out.setPages(new ArrayList<>());
            return out;
        }
        List<FormPage> pages = new ArrayList<>(pageBos.size());
        for (FormPageBo pb : pageBos) {
            if (pb != null) {
                pages.add(formPageFrom(pb, strictMask));
            }
        }
        out.setPages(pages);
        return out;
    }

    private static FormPage formPageFrom(FormPageBo page, boolean strictMask) {
        FormPage p = new FormPage();
        p.setPageName(page.getPageName());
        // 优先使用 PageFieldBo.id（真正的 answerId，即 XhyFormAnswer.id），
        // 而非 FormPageBo.id（由 BeanUtils 从 XhyFormPage 复制过来的 pageId）。
        // updateMember 接口需要 answerId 来查询 XhyFormAnswer 记录。
        if (CollUtil.isNotEmpty(page.getPageFieldAnswers())) {
            PageFieldBo firstPf = page.getPageFieldAnswers().get(0);
            if (firstPf != null && firstPf.getId() != null) {
                p.setId(firstPf.getId());
            } else {
                p.setId(page.getId());
            }
        } else {
            p.setId(page.getId());
        }
        List<Field> fields = new ArrayList<>();
        if (CollUtil.isNotEmpty(page.getPageFieldAnswers())) {
            for (PageFieldBo pf : page.getPageFieldAnswers()) {
                if (pf == null || CollUtil.isEmpty(pf.getFields())) {
                    continue;
                }
                for (FormFieldBo ff : pf.getFields()) {
                    Field f = fieldFrom(ff, 0, strictMask);
                    if (f != null && CollUtil.isNotEmpty(f.answerItems)) {
                        fields.add(f);
                    }
                }
            }
        }
        p.setFields(fields);
        return p;
    }

    private static final int MAX_SUBFIELD_DEPTH = 12;

    /**
     * 取字段里第一个非空答案值（仅作为"字段无法判定时"的内容兜底依据）
     */
    private static String firstAnswer(List<FormAnswerItem> items) {
        if (CollUtil.isEmpty(items)) {
            return null;
        }
        for (FormAnswerItem item : items) {
            if (item != null && StrUtil.isNotBlank(item.getAnswer())) {
                return item.getAnswer();
            }
        }
        return null;
    }

    private static Field fieldFrom(FormFieldBo bo, int depth, boolean strictMask) {
        if (bo == null || depth > MAX_SUBFIELD_DEPTH) {
            return null;
        }
        Field f = new Field();
        f.setFieldName(bo.getFieldName());
        f.setId(bo.getId());
        if (CollUtil.isNotEmpty(bo.getAnswerItems())) {
            f.setAnswerItems(new ArrayList<>(bo.getAnswerItems()));
            // 日期字段的「至今」约定值转成展示文案：AI/开放接口给到的是给人看的答案，不应出现 9998-12-31。
            // 复制答案项再改，避免污染来源 FormFieldBo（同一对象可能被其它出口复用）。
            if (FormFieldTypeEnum.DATE.getCode().equals(bo.getParamType())) {
                List<FormAnswerItem> displayItems = new ArrayList<>(f.getAnswerItems().size());
                for (FormAnswerItem src : f.getAnswerItems()) {
                    FormAnswerItem copy = src == null ? new FormAnswerItem() : src.clone();
                    if (src != null) {
                        copy.setRecordId(src.getRecordId());
                    }
                    copy.setAnswer(FormDateUtils.displayAnswer(copy.getAnswer(), bo.getParamType(), bo.getFormParamLimit()));
                    displayItems.add(copy);
                }
                f.setAnswerItems(displayItems);
            }
            if (strictMask) {
                // 严格模式：**先按字段判定整字段策略**，再统一应用到该字段所有答案项
                // （逐值判断会漏：同一字段里某个值的形态不同就原样返回；策略见 FieldValueMasker）
                FieldValueMasker.Strategy strategy = FieldValueMasker.strategyOf(bo.getFieldProperty(), bo.getFieldName(), bo.getParamType(), firstAnswer(f.getAnswerItems()));
                if (FieldValueMasker.isMaskedStrategy(strategy)) {
                    for (FormAnswerItem answerItem : f.getAnswerItems()) {
                        answerItem.setAnswer(FieldValueMasker.apply(strategy, answerItem.getAnswer()));
                    }
                }
            } else if (StaticFieldPool.sensitiveField().contains(bo.getFieldProperty())) {
                // 既有口径：仅按属性白名单脱敏（console/审批摘要等场景保留原行为）
                for (FormAnswerItem answerItem : f.getAnswerItems()) {
                    answerItem.setAnswer(MobileCoverUtil.coverByProperty(bo.getFieldProperty(), answerItem.getAnswer()));
                }
            }
        }
        List<PageFieldBo> subPages = bo.getSubFieldAnswers();
        if (CollUtil.isNotEmpty(subPages)) {
            List<Field> subFields = new ArrayList<>();
            for (PageFieldBo sp : subPages) {
                if (sp == null || CollUtil.isEmpty(sp.getFields())) {
                    continue;
                }
                for (FormFieldBo sub : sp.getFields()) {
                    Field cf = fieldFrom(sub, depth + 1, strictMask);
                    if (cf != null) {
                        subFields.add(cf);
                    }
                }
            }
            if (!subFields.isEmpty()) {
                f.setSubFields(subFields);
            }
        }
        return f;
    }

    /**
     * 仅有答案 map（题目名为字段 id）时使用，如部分 OA 仅有 {@code XhyFormAnswer#answer}。
     */
    public static SimpleFormAnswer fromAnswerMapOnly(String pageName, Map<String, List<FormAnswerItem>> answerMap) {
        SimpleFormAnswer out = new SimpleFormAnswer();
        if (answerMap == null || answerMap.isEmpty()) {
            out.setPages(new ArrayList<>());
            return out;
        }
        FormPage page = new FormPage();
        page.setPageName(pageName != null ? pageName : "表单");
        List<Field> fields = new ArrayList<>();
        for (Map.Entry<String, List<FormAnswerItem>> e : answerMap.entrySet()) {
            Field f = new Field();
            f.setFieldName(e.getKey());
            if (CollUtil.isNotEmpty(e.getValue())) {
                f.setAnswerItems(new ArrayList<>(e.getValue()));
            }
            fields.add(f);
        }
        page.setFields(fields);
        out.setPages(Collections.singletonList(page));
        return out;
    }


    public static class FormPage {
        private Long id;
        private String pageName;
        private List<Field> fields;

        public FormPage() {
        }

        public Long getId() {
            return this.id;
        }

        public String getPageName() {
            return this.pageName;
        }

        public List<Field> getFields() {
            return this.fields;
        }

        public void setId(final Long id) {
            this.id = id;
        }

        public void setPageName(final String pageName) {
            this.pageName = pageName;
        }

        public void setFields(final List<Field> fields) {
            this.fields = fields;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof SimpleFormAnswer.FormPage)) return false;
            final SimpleFormAnswer.FormPage other = (SimpleFormAnswer.FormPage) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$pageName = this.getPageName();
            final Object other$pageName = other.getPageName();
            if (this$pageName == null ? other$pageName != null : !this$pageName.equals(other$pageName)) return false;
            final Object this$fields = this.getFields();
            final Object other$fields = other.getFields();
            if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof SimpleFormAnswer.FormPage;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $pageName = this.getPageName();
            result = result * PRIME + ($pageName == null ? 43 : $pageName.hashCode());
            final Object $fields = this.getFields();
            result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "SimpleFormAnswer.FormPage(id=" + this.getId() + ", pageName=" + this.getPageName() + ", fields=" + this.getFields() + ")";
        }
    }


    public static class Field {
        private Long id;
        private String fieldName;
        private List<FormAnswerItem> answerItems;
        private List<Field> subFields;

        public Field() {
        }

        public Long getId() {
            return this.id;
        }

        public String getFieldName() {
            return this.fieldName;
        }

        public List<FormAnswerItem> getAnswerItems() {
            return this.answerItems;
        }

        public List<Field> getSubFields() {
            return this.subFields;
        }

        public void setId(final Long id) {
            this.id = id;
        }

        public void setFieldName(final String fieldName) {
            this.fieldName = fieldName;
        }

        public void setAnswerItems(final List<FormAnswerItem> answerItems) {
            this.answerItems = answerItems;
        }

        public void setSubFields(final List<Field> subFields) {
            this.subFields = subFields;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof SimpleFormAnswer.Field)) return false;
            final SimpleFormAnswer.Field other = (SimpleFormAnswer.Field) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$fieldName = this.getFieldName();
            final Object other$fieldName = other.getFieldName();
            if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
            final Object this$answerItems = this.getAnswerItems();
            final Object other$answerItems = other.getAnswerItems();
            if (this$answerItems == null ? other$answerItems != null : !this$answerItems.equals(other$answerItems)) return false;
            final Object this$subFields = this.getSubFields();
            final Object other$subFields = other.getSubFields();
            if (this$subFields == null ? other$subFields != null : !this$subFields.equals(other$subFields)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof SimpleFormAnswer.Field;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $fieldName = this.getFieldName();
            result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
            final Object $answerItems = this.getAnswerItems();
            result = result * PRIME + ($answerItems == null ? 43 : $answerItems.hashCode());
            final Object $subFields = this.getSubFields();
            result = result * PRIME + ($subFields == null ? 43 : $subFields.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "SimpleFormAnswer.Field(id=" + this.getId() + ", fieldName=" + this.getFieldName() + ", answerItems=" + this.getAnswerItems() + ", subFields=" + this.getSubFields() + ")";
        }
    }

    public SimpleFormAnswer() {
    }

    public List<FormPage> getPages() {
        return this.pages;
    }

    public void setPages(final List<FormPage> pages) {
        this.pages = pages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SimpleFormAnswer)) return false;
        final SimpleFormAnswer other = (SimpleFormAnswer) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pages = this.getPages();
        final Object other$pages = other.getPages();
        if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SimpleFormAnswer;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pages = this.getPages();
        result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SimpleFormAnswer(pages=" + this.getPages() + ")";
    }
}
