package com.shy.db.bo.listener;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.SignUpAdminRemarkImportHeader;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.SignUpUserBasicService;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

public class SignUpAdminRemarkImportListener extends AnalysisEventListener<SignUpAdminRemarkImportHeader> {

    private final Integer shId;
    private final Long suId;
    private final SignUpUserBasicService signUpUserBasicService;

    private List<SignUpAdminRemarkImportHeader> rows = new ArrayList<>();

    public SignUpAdminRemarkImportListener(Integer shId,
                                           Long suId, SignUpUserBasicService signUpUserBasicService) {
        this.shId = shId;
        this.suId = suId;
        this.signUpUserBasicService = signUpUserBasicService;
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (rowIndex != 1) {
            return;
        }
        if (headMap == null || headMap.isEmpty()) {
            throw new ValidateException("解析错误，请确认表头是否在excel文件第一行！");
        }
        if (!headMap.containsValue("手机号码") || !headMap.containsValue("管理员备注")) {
            throw new ValidateException("excel解析失败，缺少必要列手机号和管理员备注！");
        }

    }

    @Override
    public void invoke(SignUpAdminRemarkImportHeader rowItem, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (CommonUtil.isBlank(rowItem.getMobile())) {
            throw new ValidateException("第{}行必填项{}为空，请填写后再进行导入", rowIndex + 1, "手机号");
        }
        if (CommonUtil.isBlank(rowItem.getAdminNote())) {
            throw new ValidateException("第{}行必填项{}为空，请填写后再进行导入", rowIndex + 1, "管理员备注");
        }
        this.rows.add(rowItem);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if(this.rows.size() > 0){
            List<String> mobiles = this.rows.stream().map(SignUpAdminRemarkImportHeader::getMobile).collect(Collectors.toList());
            List<XhySignUpUser> signUpUsers = signUpUserBasicService.findByMobiles(shId, suId, mobiles);
            Map<String, XhySignUpUser> signUpUserMap = signUpUsers.stream().collect(Collectors.toMap(XhySignUpUser::getMobile, e -> e, (a, b) -> a));

            List<XhySignUpUser> updateList = new ArrayList<>();
            Set<String> failMobiles = new HashSet<>();
            for(SignUpAdminRemarkImportHeader importItem : this.rows){
                String mobile = importItem.getMobile();
                if(!signUpUserMap.containsKey(mobile)){
                    failMobiles.add(mobile);
                }else{
                    XhySignUpUser signUpUser = signUpUserMap.get(mobile);
                    XhySignUpUser updateItem = new XhySignUpUser();
                    updateItem.setId(signUpUser.getId());
                    updateItem.setAdminNote(importItem.getAdminNote());
                    updateItem.setUpdateTime(new Date());
                    updateList.add(updateItem);
                }
            }
            if(failMobiles.size() > 0){
                throw new ValidateException("以下手机号未找到报名记录：" + StringUtils.join(failMobiles));
            }
            signUpUserBasicService.batchUpdate(updateList);
        }
    }

}
