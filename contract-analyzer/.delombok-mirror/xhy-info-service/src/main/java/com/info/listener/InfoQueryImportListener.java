package com.info.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.info.dao.XhyInfoQueryDao;
import com.info.dao.XhyInfoSetDao;
import com.info.entity.bo.XhyInfoQueryBo;
import com.info.entity.bo.XhyInfoSetBo;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.client.FormClient;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import org.apache.commons.lang3.StringUtils;
import java.util.*;
import java.util.stream.Collectors;

public class InfoQueryImportListener extends AnalysisEventListener<LinkedHashMap<Integer, String>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InfoQueryImportListener.class);
    public static final int BATCH_COUNT = 2000;
    private final XhyInfoQueryDao infoQueryDao;
    private final XhyInfoSetDao infoSetDao;
    private final FormClient formClient;
    private final Integer infoId;
    private final Map<Integer, FormFieldBo> fieldMap;
    private final List<XhyInfoSetBo> results;
    private long total;
    private XhyInfoQueryBo infoQuery;

    public InfoQueryImportListener(XhyInfoQueryDao infoQueryDao, XhyInfoSetDao infoSetDao, Integer infoId, FormClient formClient, List<FieldSearchConditionBo> conditions) {
        super();
        this.infoQueryDao = infoQueryDao;
        this.infoSetDao = infoSetDao;
        this.formClient = formClient;
        if (conditions.isEmpty()) {
            throw new ValidateException("导入数据之前请先设置好搜索查询条件！");
        }
        this.infoId = infoId;
        fieldMap = new HashMap<>();
        results = new ArrayList<>();
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (rowIndex != 0) {
            return;
        }
        if (headMap == null || headMap.isEmpty()) {
            throw new ValidateException("解析错误，请确认表头是否在excel文件第一行！");
        }
        infoQuery = infoQueryDao.findById(infoId);
        if (infoQuery == null) {
            throw new ValidateException("未找到信息!");
        }
        List<FormFieldBo> fieldList = formClient.getFields(infoQuery.getShId(), infoQuery.getFormId(), false);
        //系统配置的字段
        Map<String, FormFieldBo> map = fieldList.stream().collect(Collectors.toMap(FormFieldBo::getFieldName, e -> e));
        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
            //根据表头获取证书字段
            FormFieldBo field = map.get(entry.getValue());
            if (field == null) {
                throw new ValidateException("未找到表头：" + entry.getValue() + ",对应的字段!");
            }
            fieldMap.put(entry.getKey(), field);
        }
    }

    @Override
    public void invoke(LinkedHashMap<Integer, String> data, AnalysisContext analysisContext) {
        List<String> values = data.values().stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (values.isEmpty()) {
            return;
        }
        int rowNum = analysisContext.readRowHolder().getRowIndex() + 1;
        XhyInfoSetBo set = new XhyInfoSetBo();
        Map<String, String> result = new HashMap<>();
        Date now = new Date();
        for (Map.Entry<Integer, FormFieldBo> entry : fieldMap.entrySet()) {
            FormFieldBo field = entry.getValue();
            String fieldId = field.getId().toString();
            String answer = data.get(entry.getKey());
            //图片上传
            if (FormFieldTypeEnum.needHyperlink(field.getParamType())) {
                continue;
            }
            if (field.getRequired() && StringUtils.isBlank(answer)) {
                throw new ValidateException("第" + rowNum + "行数据" + field.getFieldName() + "不合法，输入不能为空！");
            }
            //选择题类型  处理选项
            if (CommonUtil.isNotBlank(answer)) {
                if (FormFieldTypeEnum.hasOption(field.getParamType())) {
                    List<FormOption> options = field.getOption();
                    if (CollUtil.isEmpty(options)) {
                        throw new ValidateException("请先配置-" + field.getFieldName() + "字段的选项值！");
                    }
                    //查找与excel相同值的选项值
                    String finalAnswer = answer;
                    FormOption option = options.stream().filter(e -> e.getT().equals(finalAnswer)).findAny().orElse(null);
                    if (option == null) {
                        throw new ValidateException("第" + rowNum + "行数据" + field.getFieldName() + "不合法，可选输入为：" + options.stream().map(FormOption::getT).collect(Collectors.joining(",")));
                    }
                    answer = option.getId().toString();
                }
                //日期类型
                if (Objects.equals(field.getParamType(), FormFieldTypeEnum.DATE.getCode())) {
                    List<FormAnswerItem> answerItems = field.dealAnswer(answer, null, true);
                    answer = answerItems.isEmpty() ? "" : answerItems.get(0).getAnswer();
                }
            }
            result.put(fieldId, answer);
        }
        set.setInfoId(infoId);
        set.setId(SequenceUtils.getLongSequence());
        set.setCreateTime(now);
        set.setUpdateTime(now);
        set.setShId(infoQuery.getShId());
        set.setInfoResult(result);
        results.add(set);
        if (results.size() == BATCH_COUNT) {
            infoSetDao.batchInsert(results);
            results.clear();
            total += BATCH_COUNT;
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!results.isEmpty()) {
            infoSetDao.batchInsert(results);
            total += results.size();
            log.error("==========信息查询数据导入完毕，导入数据总条数：{}", total);
            results.clear();
        }
    }
}
