package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ExpertCoreService;
import com.shy.db.service.ExpertFormService;
import com.shy.db.service.ExpertNoService;
import com.shy.db.service.FormService;
import com.shy.db.service.XhyNoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpertNoServiceImpl implements ExpertNoService {

    @Autowired
    private XhyNoService xhyNoService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ExpertCoreService expertCoreService;
    @Autowired
    private FormService formService;
    @Autowired
    private ExpertFormService expertFormService;

    @Override
    public String genExpertNo(Integer shId, Long expertInfoId) {
        ExpertFormInfo expertFormInfo = expertFormService.expertDetail(shId, expertInfoId);
        List<FormPageBo> formPages = expertFormInfo.getFormPages();
        List<FormFieldBo> fieldBoList = formPages.stream().flatMap(e -> e.getPageFieldAnswers().stream())
                .flatMap(e -> e.getFields().stream())
                .collect(Collectors.toList());
        return xhyNoService.genExpertNo(shId, fieldBoList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchGenExpertNo(Integer shId, List<Long> expertInfoIds, String lockKey) {
        List<ZpExpertInfo> expertInfoList = expertCoreService.findWithOutExpertNo(shId, expertInfoIds);
        if (CommonUtil.collectionIsNull(expertInfoList)) {
            redisUtil.del(lockKey);
            return;
        }
        List<XhyNoRule> sortedNoRuleList = xhyNoService.getNoRuleList(shId, NoTypeEnum.EXPERT_NO.getType(), null);
        if (CommonUtil.collectionIsNull(sortedNoRuleList)) {
            redisUtil.del(lockKey);
            throw new ValidateException("未设置专家编号生成规则！无法生成！");
        }

        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        noBo.setShId(shId);
        noBo.setThrowException(true);
        noBo.setAllFragments(sortedNoRuleList);
        noBo.setUpdateIncr(false);

        Map<Long, List<FormFieldBo>> ansMap = new HashMap<>();
        for (Long expertInfoId : expertInfoIds) {
            ExpertFormInfo expertFormInfo = expertFormService.expertDetail(shId, expertInfoId);
            List<FormPageBo> formPages = expertFormInfo.getFormPages();
            List<FormFieldBo> ans = formPages.stream().flatMap(e -> e.getPageFieldAnswers().stream())
                    .flatMap(e -> e.getFields().stream())
                    .collect(Collectors.toList());
            ansMap.put(expertInfoId, ans);
        }

        List<ZpExpertInfo> expertInfos = new ArrayList<>();
        for (ZpExpertInfo item : expertInfoList) {
            noBo.setFormAnswers(ansMap.get(item.getId()));
            String expertNo = xhyNoService.genNo(noBo);
            noBo.setInc(noBo.getInc() + 1);
            if (CommonUtil.isNotBlank(expertNo)) {
                ZpExpertInfo expertInfo = new ZpExpertInfo();
                expertInfo.setId(item.getId());
                expertInfo.setExpertNo(expertNo);
                expertInfos.add(expertInfo);

                formService.upsertSingleFieldAnswer(shId, StaticFieldPool.EXPERT_NO, SubjectEnum.EXPERT_FIELD_FORM,
                        item.getId(), new FormAnswerItem(expertNo));
            }
        }
        xhyNoService.updateNoRuleCurValue(noBo);

        if (CollUtil.isNotEmpty(expertInfos)) {
            expertCoreService.batchUpdate(expertInfos);
        }

        redisUtil.del(lockKey);
    }
}
