package com.shy.common.itfc;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 将动态表单答案转换成StringMap，用于兼容旧版本
 * @createTime 2024年06月24日 10:27:00
 */
public interface FormAnswerTransfer {

    List<FormFieldBo> getFieldAnswers();

    default Map<String, String> transferToExtValues(){
        if (this.getFieldAnswers() == null) {
            return null;
        }
        return this.getFieldAnswers().stream().filter(e -> StringUtils.isBlank(e.getFieldProperty())).collect(Collectors.toMap(e -> e.getId().toString(),
                e -> e.getAnswerItems().stream().map(FormAnswerItem::getAnswer).collect(Collectors.joining())));
    }
}
