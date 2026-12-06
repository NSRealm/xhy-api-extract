package com.shy.admin.controller;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.ZpCert;
import com.shy.db.service.CertService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.FormService;
import com.shy.db.service.impl.DateTransferService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 数据迁移api
 * @createTime 2023年06月12日 10:44:00
 */
@RestController
@RequestMapping("admin/df")
public class AdminDataTransferController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminDataTransferController.class);
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private DateTransferService dateTransferService;

    @GetMapping("transDtoSingle")
    public Object transDtoSingle(Integer shId) {
        log.error("=====开始迁移会员主体：{}", shId);
        dateTransferService.transDto(shId);
        log.error("=====会员主体数据迁移完毕：{}", shId);
        return ResponseUtil.ok();
    }

    @GetMapping("transFieldPool")
    public Object transFieldPool(@RequestParam(defaultValue = "1") Integer shId) {
        log.error("=====开始迁移会员字段池：{}", shId);
        dateTransferService.transFieldPool(shId);
        log.error("=====会员字段池迁移完毕：{}", shId);
        return ResponseUtil.ok();
    }

    @GetMapping("initMemberOfferForm")
    public Object initMemberOfferForm() {
        List<Integer> shIds = chamberService.selectShIdList(null);
        for (Integer shId : shIds) {
            dateTransferService.initMemberOfferForm(shId);
            log.error("=====初始化任职字段：{}", shId);
        }
        return ResponseUtil.ok();
    }

    @GetMapping("transDyFieldId")
    public Object transDyFieldId() {
        List<Integer> shIds = chamberService.selectShIdList(null);
        for (Integer shId : shIds) {
            if (shId < 821) {
                continue;
            }
            dateTransferService.transDyFieldId(shId);
            log.error("=====迁移名片字段：{}", shId);
        }
        return ResponseUtil.ok();
    }

    @Autowired
    private CertService certService;

    /**
     * 4.6
     * 迁移默认证书数据
     */
    @GetMapping("transDefaultCert")
    public Object transDefaultCert() {
        List<Integer> shIds = chamberService.selectShIdList(null);
        List<ZpCert> certList = certService.getCertByShId(0, null, null);
        Map<Integer, ZpCert> certMap = dateTransferService.getCertMap();
        for (Integer shId : shIds) {
            dateTransferService.transDefaultCert(shId, certList, certMap);
            log.error("=====迁移默认证书数据：{}", shId);
        }
        return ResponseUtil.ok();
    }

    /**
     * 4.6
     * 迁移小程序配置
     */
    @GetMapping("transMinaConfig")
    public Object transMinaConfig() {
        List<Integer> shIds = chamberService.selectShIdList(null);
        for (Integer shId : shIds) {
            dateTransferService.transMinaConfig(shId);
            log.error("=====迁移小程序配置：{}", shId);
        }
        return ResponseUtil.ok();
    }

    /**
     * 4.7 任职职务全局一套
     */
    @GetMapping("transOfferJob")
    public Object transOfferJob() {
        List<Integer> shIds = chamberService.selectShIdList(null);
        for (Integer shId : shIds) {
            dateTransferService.transOfferJob(shId);
            log.error("=====迁移任职职务全局一套：{}", shId);
        }
        return ResponseUtil.ok();
    }

    @GetMapping("resetOfferJob")
    public Object resetOfferJob() {
        List<Integer> shIds = chamberService.selectShIdList(null);
        for (Integer shId : shIds) {
            dateTransferService.resetOfferJob(shId);
            log.error("=====任职职务排序整理：{}", shId);
        }
        return ResponseUtil.ok();
    }

    @GetMapping("initPointApplyProcess")
    public Object initExpertPointProcess() {
        dateTransferService.initPointApplyProcess();
        return ResponseUtil.ok();
    }

    /**
     * 4.7 迁移选项计数
     */
    @GetMapping("transFieldCount")
    public Object transFieldCount() {
        dateTransferService.transFieldCount();
        return ResponseUtil.ok();
    }

    /**
     * 4.8 补充专家评审节点表单
     */
    @GetMapping("fillExpertNodeForm")
    public Object fillExpertNodeForm() {
        dateTransferService.fillExpertNodeForm();
        return ResponseUtil.ok();
    }

    /**
     * 勿删，迁移附件字段答案
     * 最初附件能上传多个，后来弄到表单里是单文件上传，迁移的数据有问题
     * 用来恢复错误数据
     */
    @Autowired
    private FormService formService;

    @GetMapping("transAttachFieldAns")
    public Object transAttachFieldAns(@RequestParam Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> answerList = formService.getAnsByFormId(shId, formConfig.getMemberPool());
        List<XhyFormAnswer> updates = new ArrayList<>();
        answerList.forEach(e -> {
            AtomicBoolean updateFlag = new AtomicBoolean(false);
            e.getAnswers().forEach(a -> {
                if (StaticFieldPool.ATTACHMENT.getFieldProperty().equals(a.getFieldProperty())) {
                    if (CollUtil.isNotEmpty(a.getAnswerItems())) {
                        String answer = a.getAnswerItems().get(0).getAnswer();
                        if (answer != null && answer.contains(",")) {
                            List<FormAnswerItem> itemList = Arrays.stream(answer.split(",")).map(f -> {
                                FormAnswerItem item = new FormAnswerItem();
                                item.setAnswer(f);
                                return item;
                            }).collect(Collectors.toList());
                            a.setAnswerItems(itemList);
                            updateFlag.set(true);
                        }
                    }
                }
            });
            if (updateFlag.get()) {
                XhyFormAnswer answer = new XhyFormAnswer();
                answer.setId(e.getId());
                answer.setAnswer(e.assembleAnswerMap());
                updates.add(answer);
            }
        });
        formService.batchUpdateAnswer(updates);
        return ResponseUtil.ok();
    }

    /**
     * 5.5 补充专家会审得分
     */
    @GetMapping("fillExpertSignScore")
    public Object fillExpertSignScore() {
        dateTransferService.fillExpertSignScore();
        return ResponseUtil.ok();
    }
}
