package com.shy.db.handler.listColumn;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.service.FormService;
import com.shy.db.spi.handler.ListColumnFormHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 产品库列表（console 动态表头）的字段来源：产品库表单字段。
 * 与其他列表一致，全部字段都进列池，显示与否交给列设置。
 */
@Component
public class ProductLibListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private FormService formService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        Long formId = formService.getProductFormId(shId);
        if (formId == null) {
            return Collections.emptyList();
        }
        return formService.getFields(shId, formId, false).stream()
                .map(field -> {
                    FormFieldBo bo = field.trans2Bo();
                    // 产品表单没有分页，但列配置/可搜索字段的公共逻辑会直接调用 pageId.equals，这里兜底为 0
                    if (bo.getPageId() == null) {
                        bo.setPageId(0L);
                    }
                    return bo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        Long formId = formService.getProductFormId(shId);
        return formId == null ? Collections.emptyList() : Collections.singletonList(formId);
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Collections.singletonList(ListColumnTypeEnum.PRODUCT_LIB);
    }
}
