package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.excel.annotation.ExcelProperty;
import com.shy.common.dto.ApplyUserDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.DateUtils;
import com.shy.db.bo.UserApplyExportBo;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.MemberBranchScopeGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 入会申请导出服务实现
 *
 * @author : lxl
 * @since : 2020/8/6
 */
@Service
public class UserApplyExportServiceImpl implements UserApplyExportService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserApplyExportServiceImpl.class);
    @Autowired
    private UserApplyService userApplyService;
    @Resource
    private MemberBranchScopeGuard branchScopeGuard;
    @Autowired
    private UserApplyConfigService userApplyConfigService;
    @Autowired
    private FormService formService;
    @Autowired
    private ChamberBranchService branchService;
    @Autowired
    private COSClientUtils cosClientUtils;

    @Override
    public String export(ApplyUserDto applyUserDto) {
        if (applyUserDto.getMemberType() == null) {
            throw new cn.hutool.core.exceptions.ValidateException("请选择申请类型！");
        }
        Long formId = userApplyConfigService.getMemberApplyFormId(applyUserDto.getShId(), applyUserDto.getMemberType(), applyUserDto.getPractitionerType());
        applyUserDto.setNeedPage(false);
        applyUserDto.setExportTitle("入会申请审核列表");
        List<XhyMemberApply> list = userApplyService.getMemberApplies(applyUserDto);
        AssertUtils.error(CollUtil.isEmpty(list), "暂无数据!");
        List<UserApplyExportBo> exportBos = buildApplyExportBos(list, applyUserDto.getShId());
        List<Field> fieldList = Arrays.stream(ReflectUtil.getFields(UserApplyExportBo.class)).filter(f -> f.isAnnotationPresent(ExcelProperty.class)).collect(Collectors.toList());
        List<String> customerHeaders = fieldList.stream().map(e -> {
            ExcelProperty annotation = e.getAnnotation(ExcelProperty.class);
            return annotation.value()[0];
        }).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, List<Object>> customerData = new HashMap<>();
        for (UserApplyExportBo exportBo : exportBos) {
            List<Object> data = fieldList.stream().map(f -> {
                f.setAccessible(true);
                try {
                    Object object = f.get(exportBo);
                    return object == null ? "-" : object.toString();
                } catch (Exception ignored) {
                }
                return "-";
            }).collect(Collectors.toList());
            customerData.put(exportBo.getId(), data);
        }
        List<Long> recordIds = list.stream().map(XhyMemberApply::getId).collect(Collectors.toList());
        FormExportDto formExportDto = FormExportDto.builder().shId(applyUserDto.getShId()).formId(formId).recordIds(recordIds).customerHeaders(customerHeaders).customerData(customerData).needAttachments(false).needCommitInfo(false).build();
        return formService.exportExcel(formExportDto);
    }

    @Override
    public String export(Integer shId, String saveKey) {
        List<XhyMemberApply> list = userApplyService.getListByShId(shId);
        List<UserApplyExportBo> exportBos = buildApplyExportBos(list, shId);
        byte[] bytes = ExcelUtils.writeExcel(exportBos, "入会申请审核列表", null, UserApplyExportBo.class);
        return cosClientUtils.uploadFile(bytes, saveKey + "入会申请审核列表.xlsx");
    }

    @Override
    public String exportOffers(ApplyUserDto applyUserDto) {
        applyUserDto.setNeedPage(false);
        applyUserDto.setExportTitle("任职申请审核列表");
        // 导出申请列表同样按机构收口：分会管理员未传按本机构，传了别的机构直接无访问权限
        applyUserDto.setBranchId(branchScopeGuard.scopeBranch(applyUserDto.getBranchId()));
        List<XhyMemberApply> list = userApplyService.getMemberApplies(applyUserDto);
        AssertUtils.error(CollUtil.isEmpty(list), "暂无数据!");
        Integer shId = applyUserDto.getShId();
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<Long> applyIds = list.stream().map(XhyMemberApply::getId).collect(Collectors.toList());
        FormExportDto formExportDto = FormExportDto.builder().shId(shId).formId(formConfig.getOfferForm()).recordIds(applyIds).exportTitle("任职申请审核列表").needCommitInfo(false).isUpdateAttachmentSize(true).needAttachments(false).build();
        return formService.exportExcel(formExportDto);
    }

    /**
     * 构造导出excel对象
     */
    private List<UserApplyExportBo> buildApplyExportBos(List<XhyMemberApply> list, Integer shId) {
        Map<Integer, String> branchMap = branchService.getBranchMap(shId, true);
        return list.stream().map(e -> {
            UserApplyExportBo bo = new UserApplyExportBo();
            bo.setId(e.getId());
            bo.setApplyJob(e.getApplyJobName());
            bo.setApplyTime(DateUtils.formatDate(e.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            bo.setBranch(branchMap.getOrDefault(e.getBranchId(), ""));
            bo.setApplySubject(e.getApplySubject());
            bo.setOpUsername(e.getOpUsername());
            bo.setMobile(e.getMobile());
            if (e.getPayType() != null) {
                bo.setPayInfo(e.getPayActualFee() + "元（" + PayTypeEnum.getInstance(e.getPayType()).getDesc() + "）");
                bo.setPayStatus(e.getPayResult());
            }
            bo.setShareUser(e.getShareUsername());
            if (e.getAuditTime() != null) {
                bo.setAuditTime(DateUtils.formatDate(e.getAuditTime(), "yyyy-MM-dd HH:mm:ss"));
            }
            if (e.getProcessUserBo() != null) {
                bo.setAuditUser(e.getProcessUserBo().getName());
                bo.setProcessStatus(e.getProcessUserBo().getProcessStatus() == 1 ? "通过" : (e.getProcessUserBo().getProcessStatus() == -1 ? "拒绝" : e.getProcessUserBo().getNodeName()));
            }
            return bo;
        }).collect(Collectors.toList());
    }
}
