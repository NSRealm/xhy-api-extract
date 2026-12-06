package com.shy.db.service.impl;

import cn.hutool.core.util.StrUtil;
import com.shy.db.dao.TkQuestionnaireMapper;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.spi.attend.UserAttendTitleSpi;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 问卷标题 Provider（questionnaire 域）——「我的参与」读侧（kernel）按 code 自动分派，无需反向依赖问卷域 Service。
 */
@Component
public class QuestionnaireAttendTitleProvider implements UserAttendTitleSpi {

    @Resource
    private TkQuestionnaireMapper questionnaireMapper;

    @Override
    public Map<Long, String> getTitleMapByIds(String code, List<Long> subjectIds, Integer shId) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(TkQuestionnaire.class);
        // 与迁移前装配层查询语义一致：id in + deleted=0
        example.and().andIn("id", subjectIds.stream().map(Long::intValue).collect(Collectors.toList())).andEqualTo("deleted", 0);
        return questionnaireMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(e -> e.getId().longValue(), TkQuestionnaire::getTitle));
    }

    @Override
    public List<Long> getSubjectIdsByTitle(String code, Integer shId, String titleKeyword) {
        if (shId == null || StrUtil.isBlank(titleKeyword)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(TkQuestionnaire.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andLike("title", "%" + titleKeyword + "%");
        return questionnaireMapper.selectByExample(example).stream()
                .map(e -> e.getId().longValue())
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getSupportedCodes() {
        return Collections.singletonList("questionnaire");
    }
}
