package com.shy.db.service.impl;

import cn.hutool.core.util.StrUtil;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyMemberDepartApplyTypeMapper;
import com.shy.db.entity.XhyForm;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberDepartApplyType;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberDepartApplyTypeService;
import com.shy.db.service.MemberService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemberDepartApplyFormConfigVo;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MemberDepartApplyTypeServiceImpl implements MemberDepartApplyTypeService {

    private static final int MEMBER_TYPE_PERSON = 1;
    private static final int MEMBER_TYPE_COMPANY = 2;
    private static final String TYPE_NAME_PERSON = "个人会员";
    private static final String TYPE_NAME_COMPANY = "单位会员";
    private static final String FIELD_DEPART_TIME = "departTime";
    private static final String FIELD_NOTE = "note";
    private static final String FIELD_ATTACHMENTS = "attachments";
    /** 与入会申请表相同，xhy-form 凭此字段展示「下载申请表 + 上传扫描件」 */
    private static final String FIELD_APPLY_SCAN = "applyScanResource";
    private static final String ATTACH_FILE_TYPES = "pdf,doc,docx,xls,xlsx,ppt,pptx,jpg,jpeg,png,gif,zip,rar,7z";

    @Resource
    private XhyMemberDepartApplyTypeMapper departApplyTypeMapper;
    @Resource
    private FormService formService;
    @Resource
    private MemberService memberService;

    @EventListener(ChamberInitEvent.class)
    @Transactional(rollbackFor = Exception.class)
    public void initDepartApplyType(ChamberInitEvent event) {
        applyTypes(event.getChamberBo().getId());
    }

    /**
     * 查询退会申请类型列表。固定只有个人会员、单位会员两条，
     * 若当前商会还没有对应记录（或表单丢失），则补齐后再返回。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<XhyMemberDepartApplyType> applyTypes(Integer shId) {
        AssertUtils.error(shId == null, "协会id不能为空");
        fillTypeIfAbsent(shId, MEMBER_TYPE_PERSON, TYPE_NAME_PERSON);
        fillTypeIfAbsent(shId, MEMBER_TYPE_COMPANY, TYPE_NAME_COMPANY);
        return listTypes(shId);
    }

    @Override
    public XhyMemberDepartApplyType getByMemberType(Integer shId, Integer memberType) {
        if (shId == null || memberType == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyMemberDepartApplyType.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("memberType", memberType)
                .andEqualTo("deleted", false);
        return departApplyTypeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public MemberDepartApplyFormConfigVo getFormConfig(Integer shId, Long memberId) {
        AssertUtils.error(shId == null, "协会id不能为空");
        AssertUtils.error(memberId == null || memberId == 0, "请先加入会员");
        XhyMember member = memberService.getMemberById(memberId);
        AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()), "未找到会员信息");
        AssertUtils.error(!shId.equals(member.getShId()), "会员信息不属于当前协会");

        MemberDepartApplyFormConfigVo vo = new MemberDepartApplyFormConfigVo();
        vo.setMemberType(member.getMemberType());
        vo.setHasDocTemplate(false);
        XhyMemberDepartApplyType applyType = getByMemberType(shId, member.getMemberType());
        if (applyType == null || applyType.getFormId() == null || applyType.getFormId() <= 0) {
            return vo;
        }
        vo.setTypeName(applyType.getTypeName());
        vo.setFormId(applyType.getFormId());
        fillDocTemplate(vo, applyType.getFormId());
        return vo;
    }

    @Override
    public List<XhyFormField> getChosenAbleDefaultFields(Integer shId, Long formId) {
        AssertUtils.error(shId == null || formId == null || formId <= 0, "参数错误");
        XhyMemberDepartApplyType applyType = getByFormId(shId, formId);
        AssertUtils.error(applyType == null, "未找到退会申请表单");
        Set<String> existProps = formService.getFields(shId, formId, false).stream()
                .map(XhyFormField::getFieldProperty)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        List<XhyFormField> templates = defaultFieldTemplates();
        long dummyId = -1L;
        for (XhyFormField field : templates) {
            field.setId(dummyId--);
        }
        templates.removeIf(field -> existProps.contains(field.getFieldProperty()));
        return templates;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDocTemplate(Integer shId, Integer id, String docTemplate) {
        AssertUtils.error(shId == null || id == null, "参数错误");
        XhyMemberDepartApplyType applyType = departApplyTypeMapper.selectByPrimaryKey(id);
        AssertUtils.error(applyType == null || Boolean.TRUE.equals(applyType.getDeleted()), "退会申请类型不存在");
        AssertUtils.error(!shId.equals(applyType.getShId()), "无权操作");
        AssertUtils.error(applyType.getFormId() == null || applyType.getFormId() <= 0, "未找到退会申请表单");
        formService.uploadDocTemplate(applyType.getFormId(), docTemplate);
    }

    /**
     * 指定会员类型尚无退会申请类型时新增一条，并创建默认退会表单；
     * 已有类型但表单不存在时，补一张默认表单。
     */
    private void fillTypeIfAbsent(Integer shId, Integer memberType, String typeName) {
        XhyMemberDepartApplyType exist = getByMemberType(shId, memberType);
        Date now = new Date();
        if (exist == null) {
            XhyMemberDepartApplyType applyType = new XhyMemberDepartApplyType();
            applyType.setShId(shId);
            applyType.setMemberType(memberType);
            applyType.setTypeName(typeName);
            applyType.setFormId(createDepartForm(shId, typeName));
            applyType.setDeleted(false);
            applyType.setCreateTime(now);
            applyType.setUpdateTime(now);
            departApplyTypeMapper.insertSelective(applyType);
            return;
        }
        if (needRecreateForm(exist.getFormId())) {
            XhyMemberDepartApplyType update = new XhyMemberDepartApplyType();
            update.setId(exist.getId());
            update.setFormId(createDepartForm(shId, typeName));
            update.setUpdateTime(now);
            departApplyTypeMapper.updateByPrimaryKeySelective(update);
        }
    }

    private List<XhyMemberDepartApplyType> listTypes(Integer shId) {
        ZPExample example = new ZPExample(XhyMemberDepartApplyType.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause("member_type asc, id asc");
        List<XhyMemberDepartApplyType> list = departApplyTypeMapper.selectByExample(example);
        list.forEach(item -> fillDocTemplate(item));
        return list;
    }

    private void fillDocTemplate(XhyMemberDepartApplyType applyType) {
        if (applyType.getFormId() == null || applyType.getFormId() <= 0) {
            return;
        }
        XhyForm form = formService.getForm(applyType.getFormId());
        if (form != null) {
            applyType.setDocTemplate(form.getDocTemplate());
        }
    }

    private void fillDocTemplate(MemberDepartApplyFormConfigVo vo, Long formId) {
        XhyForm form = formService.getForm(formId);
        if (form == null) {
            return;
        }
        vo.setDocTemplate(form.getDocTemplate());
        vo.setHasDocTemplate(StrUtil.isNotBlank(form.getDocTemplate()));
    }

    private boolean needRecreateForm(Long formId) {
        if (formId == null || formId <= 0) {
            return true;
        }
        return formService.getForm(formId) == null;
    }

    private XhyMemberDepartApplyType getByFormId(Integer shId, Long formId) {
        ZPExample example = new ZPExample(XhyMemberDepartApplyType.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("formId", formId)
                .andEqualTo("deleted", false);
        return departApplyTypeMapper.selectByExampleLimitOne(example);
    }

    private Long createDepartForm(Integer shId, String typeName) {
        Long formId = formService.createForm(shId, 1, typeName + "退会申请");
        XhyFormPage page = new XhyFormPage();
        page.setShId(shId);
        page.setFormId(formId);
        page.setPageName("申请信息");
        page.setFlag(-1);
        page.setRequired(true);
        formService.addPage(page);
        formService.batchInsertField(buildDefaultFields(shId, formId, page.getId()));
        return formId;
    }

    private List<XhyFormField> buildDefaultFields(Integer shId, Long formId, Long pageId) {
        Date now = new Date();
        List<XhyFormField> fields = defaultFieldTemplates();
        int sortOrder = 1;
        for (XhyFormField field : fields) {
            field.setId(SequenceUtils.getLongSequence());
            field.setShId(shId);
            field.setFormId(formId);
            field.setPageId(pageId);
            field.setSortOrder(sortOrder++);
            field.setCreateTime(now);
            field.setUpdateTime(now);
        }
        return fields;
    }

    /**
     * 退会表单默认字段模板。删除后可从「添加字段」勾选恢复。
     */
    private List<XhyFormField> defaultFieldTemplates() {
        FormParamLimit dateLimit = new FormParamLimit();
        dateLimit.setDateSize("day");
        XhyFormField departTime = buildField("退会时间", FIELD_DEPART_TIME,
                FormFieldTypeEnum.DATE.getCode(), true, dateLimit);

        FormParamLimit noteLimit = new FormParamLimit();
        noteLimit.setMaxLimitLength(500D);
        XhyFormField note = buildField("退会原因", FIELD_NOTE,
                FormFieldTypeEnum.TEXT_AREA.getCode(), true, noteLimit);

        FormParamLimit attachLimit = new FormParamLimit();
        attachLimit.setFileNum(10);
        attachLimit.setFileSize(200D);
        attachLimit.setAlloweUploadFileType(ATTACH_FILE_TYPES);
        XhyFormField attachments = buildField("附件材料", FIELD_ATTACHMENTS,
                FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode(), false, attachLimit);

        FormParamLimit scanLimit = new FormParamLimit();
        scanLimit.setFileNum(10);
        scanLimit.setFileSize(200D);
        scanLimit.setAlloweUploadFileType(ATTACH_FILE_TYPES);
        XhyFormField applyScan = buildField("退会申请表", FIELD_APPLY_SCAN,
                FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode(), true, scanLimit);
        return new ArrayList<>(Arrays.asList(departTime, note, attachments, applyScan));
    }

    private XhyFormField buildField(String fieldName, String fieldProperty, String paramType,
                                    boolean required, FormParamLimit formParamLimit) {
        XhyFormField field = new XhyFormField();
        field.setRefId(-1L);
        field.setRefForm(0L);
        field.setFieldName(fieldName);
        field.setFieldProperty(fieldProperty);
        field.setParamType(paramType);
        field.setOnShow(1);
        field.setEditable(true);
        field.setRequired(required);
        field.setFixed(false);
        field.setCanExport(true);
        field.setWidth(1);
        field.setDeleted(false);
        field.setFormParamLimit(formParamLimit);
        return field;
    }
}
