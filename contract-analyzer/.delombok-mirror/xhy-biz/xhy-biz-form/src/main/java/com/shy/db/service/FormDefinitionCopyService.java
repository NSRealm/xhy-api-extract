package com.shy.db.service;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.exception.BizException;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.FormTemplateCopyUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyFormMapper;
import com.shy.db.dao.XhyFormPageMapper;
import com.shy.db.dao.XhyFormFieldMapper;
import com.shy.db.entity.XhyForm;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.entity.XhyFormField;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 批量准备互相独立的表单副本，文件复制在数据库事务之外完成。
 */
@Service
public class FormDefinitionCopyService {
    @Resource
    private XhyFormMapper formMapper;
    @Resource
    private XhyFormPageMapper pageMapper;
    @Resource
    private XhyFormFieldMapper fieldMapper;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private FormService formService;


    public static class CopyBatch {
        private List<XhyForm> forms = new ArrayList<>();
        private List<XhyFormPage> pages = new ArrayList<>();
        private List<XhyFormField> fields = new ArrayList<>();
        private Map<Long, Long> formIds = new LinkedHashMap<>();

        public CopyBatch() {
        }

        public List<XhyForm> getForms() {
            return this.forms;
        }

        public List<XhyFormPage> getPages() {
            return this.pages;
        }

        public List<XhyFormField> getFields() {
            return this.fields;
        }

        public Map<Long, Long> getFormIds() {
            return this.formIds;
        }

        public void setForms(final List<XhyForm> forms) {
            this.forms = forms;
        }

        public void setPages(final List<XhyFormPage> pages) {
            this.pages = pages;
        }

        public void setFields(final List<XhyFormField> fields) {
            this.fields = fields;
        }

        public void setFormIds(final Map<Long, Long> formIds) {
            this.formIds = formIds;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof FormDefinitionCopyService.CopyBatch)) return false;
            final FormDefinitionCopyService.CopyBatch other = (FormDefinitionCopyService.CopyBatch) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$forms = this.getForms();
            final Object other$forms = other.getForms();
            if (this$forms == null ? other$forms != null : !this$forms.equals(other$forms)) return false;
            final Object this$pages = this.getPages();
            final Object other$pages = other.getPages();
            if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
            final Object this$fields = this.getFields();
            final Object other$fields = other.getFields();
            if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
            final Object this$formIds = this.getFormIds();
            final Object other$formIds = other.getFormIds();
            if (this$formIds == null ? other$formIds != null : !this$formIds.equals(other$formIds)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof FormDefinitionCopyService.CopyBatch;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $forms = this.getForms();
            result = result * PRIME + ($forms == null ? 43 : $forms.hashCode());
            final Object $pages = this.getPages();
            result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
            final Object $fields = this.getFields();
            result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
            final Object $formIds = this.getFormIds();
            result = result * PRIME + ($formIds == null ? 43 : $formIds.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "FormDefinitionCopyService.CopyBatch(forms=" + this.getForms() + ", pages=" + this.getPages() + ", fields=" + this.getFields() + ", formIds=" + this.getFormIds() + ")";
        }
    }


    private static class Definitions {
        private Map<Long, XhyForm> forms = new HashMap<>();
        private Map<Long, List<XhyFormPage>> pages = new HashMap<>();
        private Map<Long, List<XhyFormField>> fields = new HashMap<>();

        public Definitions() {
        }

        public Map<Long, XhyForm> getForms() {
            return this.forms;
        }

        public Map<Long, List<XhyFormPage>> getPages() {
            return this.pages;
        }

        public Map<Long, List<XhyFormField>> getFields() {
            return this.fields;
        }

        public void setForms(final Map<Long, XhyForm> forms) {
            this.forms = forms;
        }

        public void setPages(final Map<Long, List<XhyFormPage>> pages) {
            this.pages = pages;
        }

        public void setFields(final Map<Long, List<XhyFormField>> fields) {
            this.fields = fields;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof FormDefinitionCopyService.Definitions)) return false;
            final FormDefinitionCopyService.Definitions other = (FormDefinitionCopyService.Definitions) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$forms = this.getForms();
            final Object other$forms = other.getForms();
            if (this$forms == null ? other$forms != null : !this$forms.equals(other$forms)) return false;
            final Object this$pages = this.getPages();
            final Object other$pages = other.getPages();
            if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
            final Object this$fields = this.getFields();
            final Object other$fields = other.getFields();
            if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof FormDefinitionCopyService.Definitions;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $forms = this.getForms();
            result = result * PRIME + ($forms == null ? 43 : $forms.hashCode());
            final Object $pages = this.getPages();
            result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
            final Object $fields = this.getFields();
            result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "FormDefinitionCopyService.Definitions(forms=" + this.getForms() + ", pages=" + this.getPages() + ", fields=" + this.getFields() + ")";
        }
    }

    public CopyBatch createCopies(Integer shId, Map<Long, Long> sources, Map<Long, Integer> uses, Map<Long, Long> externalFields, Map<Long, Long> externalPages) {
        CopyBatch batch = new CopyBatch();
        if (sources.isEmpty()) {
            return batch;
        }
        Definitions definitions = new Definitions();
        loadDefinitions(shId, new HashSet<>(sources.values()), definitions, 0);
        // 各个配置键使用独立映射，同一源表被多个节点使用时也不会共享新表。
        for (Map.Entry<Long, Long> entry : sources.entrySet()) {
            Map<Long, Long> formIds = new HashMap<>();
            Map<Long, Long> pageIds = new HashMap<>(externalPages == null ? Collections.emptyMap() : externalPages);
            Map<Long, Long> fieldIds = new HashMap<>(externalFields == null ? Collections.emptyMap() : externalFields);
            CopyBatch current = new CopyBatch();
            cloneDefinition(entry.getValue(), definitions, current, formIds, pageIds, fieldIds);
            Long newFormId = formIds.get(entry.getValue());
            current.getForms().stream().filter(form -> Objects.equals(form.getId(), newFormId)).forEach(form -> form.setUseTo(uses.getOrDefault(entry.getKey(), form.getUseTo())));
            remapFields(current.getFields(), fieldIds);
            copyTemplates(shId, current, fieldIds, pageIds);
            batch.getForms().addAll(current.getForms());
            batch.getPages().addAll(current.getPages());
            batch.getFields().addAll(current.getFields());
            batch.getFormIds().put(entry.getKey(), newFormId);
        }
        return batch;
    }

    /**
     * 按子表单依赖层批量读取，不能按节点逐个查询相同定义。
     */
    private void loadDefinitions(Integer shId, Set<Long> ids, Definitions target, int depth) {
        ids.removeAll(target.getForms().keySet());
        if (ids.isEmpty()) {
            return;
        }
        AssertUtils.error(depth > 20, "子表单层级过深，无法复制");
        List<Long> keys = new ArrayList<>(ids);
        List<XhyForm> forms = BatchExecutor.batch(keys, batch -> formMapper.selectByExample(buildExample(XhyForm.class, shId, "id", batch)));
        AssertUtils.error(forms.size() != ids.size(), "原表单不存在，无法复制");
        forms.forEach(form -> target.getForms().put(form.getId(), form));
        List<XhyFormPage> pages = BatchExecutor.batch(keys, batch -> pageMapper.selectByExample(buildExample(XhyFormPage.class, shId, "formId", batch)));
        target.getPages().putAll(pages.stream().collect(Collectors.groupingBy(XhyFormPage::getFormId)));
        List<XhyFormField> fields = BatchExecutor.batch(keys, batch -> fieldMapper.selectByExample(buildExample(XhyFormField.class, shId, "formId", batch)));
        target.getFields().putAll(fields.stream().collect(Collectors.groupingBy(XhyFormField::getFormId)));
        Set<Long> children = fields.stream().map(XhyFormField::getRefForm).filter(id -> id != null && id > 0).collect(Collectors.toSet());
        loadDefinitions(shId, children, target, depth + 1);
    }

    private ZPExample buildExample(Class<?> type, Integer shId, String key, List<Long> ids) {
        ZPExample example = new ZPExample(type);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn(key, ids);
        return example;
    }

    private void cloneDefinition(Long sourceId, Definitions source, CopyBatch target, Map<Long, Long> formIds, Map<Long, Long> pageIds, Map<Long, Long> fieldIds) {
        if (formIds.containsKey(sourceId)) {
            return;
        }
        XhyForm form = BeanUtil.copyProperties(source.getForms().get(sourceId), XhyForm.class);
        form.setId(SequenceUtils.getLongSequence());
        form.setCreateTime(new Date());
        form.setUpdateTime(new Date());
        formIds.put(sourceId, form.getId());
        target.getForms().add(form);
        List<XhyFormPage> pages = source.getPages().getOrDefault(sourceId, Collections.emptyList());
        pages.forEach(page -> pageIds.put(page.getId(), SequenceUtils.getLongSequence()));
        for (XhyFormPage page : pages) {
            XhyFormPage copy = BeanUtil.copyProperties(page, XhyFormPage.class);
            copy.setId(pageIds.get(page.getId()));
            copy.setFormId(form.getId());
            copy.setRefPageId(pageIds.get(page.getRefPageId()));
            copy.setCreateTime(new Date());
            copy.setUpdateTime(new Date());
            target.getPages().add(copy);
        }
        for (XhyFormField field : source.getFields().getOrDefault(sourceId, Collections.emptyList())) {
            XhyFormField copy = BeanUtil.copyProperties(field, XhyFormField.class);
            copy.setId(SequenceUtils.getLongSequence());
            copy.setFormId(form.getId());
            copy.setPageId(pageIds.getOrDefault(field.getPageId(), field.getPageId()));
            copy.setCreateTime(new Date());
            copy.setUpdateTime(new Date());
            fieldIds.merge(field.getId(), copy.getId(), (previous, current) -> Objects.equals(previous, current) ? current : -1L);
            if (field.getOldId() != null && field.getOldId() > 0) {
                Long previous = fieldIds.putIfAbsent(field.getOldId(), copy.getId());
                if (previous != null && !Objects.equals(previous, copy.getId())) {
                    fieldIds.put(field.getOldId(), -1L);
                }
            }
            copy.setOldId(field.getOldId() == null || field.getOldId() <= 0 ? field.getId() : field.getOldId());
            if (field.getRefForm() != null && field.getRefForm() > 0) {
                cloneDefinition(field.getRefForm(), source, target, formIds, pageIds, fieldIds);
                copy.setRefForm(formIds.get(field.getRefForm()));
            }
            target.getFields().add(copy);
        }
    }

    private void remapFields(List<XhyFormField> fields, Map<Long, Long> fieldIds) {
        for (XhyFormField field : fields) {
            if (field.getFormParamLimit() != null) {
                FormParamLimit limit = BeanUtil.copyProperties(field.getFormParamLimit(), FormParamLimit.class);
                limit.setStatFormula(FormTemplateCopyUtils.replaceFormulaFieldIds(limit.getStatFormula(), fieldIds));
                limit.setAutoCalcFormula(FormTemplateCopyUtils.replaceFormulaFieldIds(limit.getAutoCalcFormula(), fieldIds));
                field.setFormParamLimit(limit);
            }
            Long reference = fieldIds.get(field.getRefId());
            if (reference != null && reference > 0) {
                field.setRefId(reference);
            }
            field.setOption(copyOptions(field.getOption(), fieldIds));
        }
    }

    private List<FormOption> copyOptions(List<FormOption> source, Map<Long, Long> fieldIds) {
        if (source == null) {
            return null;
        }
        List<FormOption> result = new ArrayList<>();
        for (FormOption original : source) {
            FormOption option = BeanUtil.copyProperties(original, FormOption.class);
            if (StringUtils.isNotBlank(option.getJ())) {
                option.setJ(Arrays.stream(option.getJ().split(",")).map(String::trim).map(Long::valueOf).map(fieldIds::get).filter(id -> id != null && id > 0).map(String::valueOf).collect(Collectors.joining(",")));
            }
            option.setPage(null);
            option.setChildren(copyOptions(original.getChildren(), fieldIds));
            result.add(option);
        }
        return result;
    }

    private void copyTemplates(Integer shId, CopyBatch batch, Map<Long, Long> fieldIds, Map<Long, Long> pageIds) {
        for (XhyForm form : batch.getForms()) {
            form.setDocTemplate(copyTemplate(shId, form.getDocTemplate(), fieldIds, pageIds));
        }
        for (XhyFormPage page : batch.getPages()) {
            page.setDocTemplate(copyTemplate(shId, page.getDocTemplate(), fieldIds, pageIds));
        }
    }

    private String copyTemplate(Integer shId, String url, Map<Long, Long> fieldIds, Map<Long, Long> pageIds) {
        if (StringUtils.isBlank(url)) {
            return url;
        }
        try {
            byte[] source = cosClientUtils.getFileBytesFromUrl(url);
            AssertUtils.error(source == null || source.length == 0, "节点模板读取失败");
            byte[] bytes = FormTemplateCopyUtils.replaceTemplatePlaceholdersInDocx(source, fieldIds, pageIds);
            return cosClientUtils.uploadFile(bytes, shId, "节点表单模板", CosFilePathEnum.WORD, FileSuffixEnum.DOCX);
        } catch (BizException exception) {
            throw exception;
        } catch (Exception exception) {
            // 不能在复制失败时静默沿用源模板，否则字段会继续指向源表。
            throw new IllegalStateException("节点表单模板复制失败，请重试", exception);
        }
    }

    /**
     * 调用方与新节点一起提交，避免出现只保存部分定义的流程副本。
     */
    public void saveCopies(CopyBatch batch) {
        formService.batchInsertForm(batch.getForms());
        formService.batchInsertPage(batch.getPages());
        formService.batchInsertField(batch.getFields());
    }
}
