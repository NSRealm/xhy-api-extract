package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.*;
import com.shy.db.bo.MemberApplySetting;
import com.shy.db.dao.TkApplyDescribeMapper;
import com.shy.db.dao.XhyMemberApplyTypeMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActorTypeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/21
 */
@Service
public class UserApplyConfigServiceImpl implements UserApplyConfigService, SortDragEnable {

    @Autowired
    private TkApplyDescribeMapper describeMapper;
    @Autowired
    private UserApplyQueryService userApplyQueryService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private FormService formService;
    @Autowired
    private XhyMemberApplyTypeMapper memberApplyTypeMapper;
    @Resource
    private CompanyService companyService;
    @Resource
    private PractitionerTypeService practitionerTypeService;
    @Resource
    private UserService userService;

    @Override
    public void addApplyDescribe(TkApplyDescribe desc) {
        if (desc.getDescribeType() == null) {
            desc.setDescribeType(TkApplyDescribe.DESCRIBE_TYPE_JOIN);
        }
        TkApplyDescribe exist = getDescribeByShId(desc.getShId(), desc.getDescribeType());
        if (exist != null) {
            throw new ValidateException("申请问卷前言已存在");
        }

        describeMapper.insertSelective(desc);
    }

    private TkApplyDescribe getDescribeByShId(Integer shId, Integer describeType) {
        ZPExample example = new ZPExample(TkApplyDescribe.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("describeType", describeType)
                .andEqualTo("deleted", 0);
        return describeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updateApplyDescribe(TkApplyDescribe desc) {
        TkApplyDescribe exist = describeMapper.selectByPrimaryKey(desc.getId());
        AssertUtils.error(exist == null, "前言配置不存在");
        AssertUtils.error(desc.getShId() != null && !desc.getShId().equals(exist.getShId()), "无权操作");
        Integer existType = exist.getDescribeType() == null
                ? TkApplyDescribe.DESCRIBE_TYPE_JOIN : exist.getDescribeType();
        if (desc.getDescribeType() != null) {
            AssertUtils.error(!desc.getDescribeType().equals(existType), "前言类型不匹配");
        }
        desc.setDescribeType(null);
        describeMapper.updateByPrimaryKeySelective(desc);
    }

    @Override
    public TkApplyDescribe getApplyDescribeByShId(Integer shId) {
        return getApplyDescribeByShId(shId, TkApplyDescribe.DESCRIBE_TYPE_JOIN);
    }

    @Override
    public TkApplyDescribe getApplyDescribeByShId(Integer shId, Integer describeType) {
        Integer type = describeType == null ? TkApplyDescribe.DESCRIBE_TYPE_JOIN : describeType;
        return getDescribeByShId(shId, type);
    }

    @Override
    public MemberApplySetting getMemberApplySetting(Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (CommonUtil.isNotBlank(globalConfig.getApplyConfig())) {
            return JsonUtils.jsonToPojo(globalConfig.getApplyConfig(), MemberApplySetting.class);
        }
        return new MemberApplySetting();
    }

    @Override
    public String exportUserInfoToWordNew(Integer shId, Long applyId) {
        XhyMemberApply apply = userApplyQueryService.getByIdAndShId(applyId, shId);
        if (apply == null) {
            throw new ValidateException("没有找到申请信息!");
        }
        List<FormFieldBo> answers = getApplyAnswers(shId, apply);
        if (answers == null) {
            throw new ValidateException("没有找到申请提交的答案!");
        }

        String applySubject = resolveApplySubject(apply);
        return genApplyDoc(shId, apply.getMemberType(), apply.getPractitionerType(), applySubject, answers);
    }

    private List<FormFieldBo> getApplyAnswers(Integer shId, XhyMemberApply apply) {
        XhyMemberApplyType applyType = getApplyType(shId, apply.getMemberType(), apply.getPractitionerType());
        if (applyType == null) {
            return null;
        }
        Map<Long, List<XhyFormAnswer>> map = formService.getAnsByRecordId(shId, applyType.getFormId(), apply.getId());
        if (map == null) {
            throw new ValidateException("未找到申请表单!");
        }
        return map.values().stream().flatMap(Collection::stream).map(XhyFormAnswer::getAnswers)
                .flatMap(Collection::stream).peek(e -> fillSubFormAnswer(e, apply.getId()))
                .collect(Collectors.toList());
    }

    private void fillSubFormAnswer(FormFieldBo fieldBo, Long id) {
        if (fieldBo.getRefForm() > 0) {
            Map<Long, List<XhyFormAnswer>> map = formService.getAnsByRecordId(fieldBo.getShId(), fieldBo.getRefForm(), id);
            List<FormFieldBo> subAnswer = map.values().stream().flatMap(Collection::stream).map(XhyFormAnswer::getAnswers)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toList());
            fieldBo.setSubFormAnswers(subAnswer);
        }
    }

    @Override
    public String genApplyDoc(Integer shId, Integer memberType, Long practitionerType, String applySubject, List<FormFieldBo> answers) {
        //获取XhyMemberApplyType对象
        XhyMemberApplyType applyType = getApplyType(shId, memberType, practitionerType);
        //XhyMemberApplyType对象为空 直接返回空字符串
        if (applyType == null) {
            return "";
        }
        return formService.exportFormDoc(shId, applyType.getFormId(), answers, applySubject);
    }

    private XhyMemberApplyType getApplyType(Integer shId, Integer memberType, Long practitionerType) {
        ZPExample example = new ZPExample(XhyMemberApplyType.class);
        example.and().andEqualTo("shId", shId).andEqualTo("memberType", memberType)
                .andEqualTo("practitionerType", practitionerType);
        example.setOrderByClause("id desc");

        return memberApplyTypeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public TkApplyDescribe getUserApplyDesc(Integer shId) {
        return getApplyDescribeByShId(shId, TkApplyDescribe.DESCRIBE_TYPE_JOIN);
    }

    @EventListener(ChamberInitEvent.class)
    public void initApplyType(ChamberInitEvent event) {
        Integer shId = event.getChamberBo().getId();
        XhyMemberApplyType applyType = new XhyMemberApplyType();
        applyType.setShId(shId);
        applyType.setMemberType(2);
        applyType.setTypeName("单位会员");
        applyType.setCreateTime(new Date());
        applyType.setUpdateTime(new Date());
        applyType.setSortOrder(getNextSortOrder(shId));
        applyType.setFormId(formService.initApplyForm(shId, applyType.getMemberType(), applyType.getTypeName()));
        applyType.setEnable(true);
        memberApplyTypeMapper.insertSelective(applyType);

        applyType.setId(null);
        applyType.setMemberType(1);
        applyType.setTypeName("个人会员");
        applyType.setEnable(true);
        applyType.setSortOrder(getNextSortOrder(shId));
        applyType.setFormId(formService.initApplyForm(shId, applyType.getMemberType(), applyType.getTypeName()));
        memberApplyTypeMapper.insertSelective(applyType);
    }

    @Override
    public List<XhyMemberApplyType> getApplyTypes(Integer shId, Boolean enable) {
        ZPExample example = new ZPExample(XhyMemberApplyType.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (enable != null) {
            criteria.andEqualTo("enable", enable);
        }
        // 按排序号升序排列，保证同一商会下有稳定的显示顺序
        example.setOrderByClause("sort_order asc, id asc");
        List<XhyMemberApplyType> applyTypes = memberApplyTypeMapper.selectByExample(example);
        applyTypes.forEach(e -> {
            XhyForm form = formService.getForm(e.getFormId());
            e.setDocTemplate(form.getDocTemplate());
        });
        return applyTypes;
    }

    @Override
    public void addApplyType(XhyMemberApplyType applyType) {
        checkPractitionerType(applyType.getShId(), applyType.getPractitionerType());
        applyType.setFormId(createPractitionerApplyForm(applyType.getShId(),applyType.getMemberType(),applyType.getPractitionerType()));
        applyType.setCreateTime(new Date());
        applyType.setUpdateTime(new Date());
        // 根据 shId 维护独立排序序列，新增类型排在最后
        applyType.setSortOrder(getNextSortOrder(applyType.getShId()));
        memberApplyTypeMapper.insertSelective(applyType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveApplyType(Integer id, Integer sortOrder) {
        moveApplyType(id, sortOrder, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveApplyType(Integer id, Integer sortOrder, Integer shId) {
        XhyMemberApplyType applyType = shId == null
                ? memberApplyTypeMapper.selectByPrimaryKey(id)
                : memberApplyTypeMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (applyType == null) {
            throw new ValidateException("未找到申请类型！");
        }
        // 同一商会下的申请类型作为一个独立序列进行排序
        List<XhyMemberApplyType> applyTypes = getApplyTypes(applyType.getShId(), null);
        arrangeSort(applyTypes, sortOrder, id);
        memberApplyTypeMapper.batchUpdateSelective(applyTypes);
    }

    /**
     * 获取下一个排序号：同一商会(shId)下已存在最大 sortOrder + 1，若不存在则从 1 开始
     */
    private Integer getNextSortOrder(Integer shId) {
        ZPExample example = new ZPExample(XhyMemberApplyType.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order desc, id desc");
        XhyMemberApplyType last = memberApplyTypeMapper.selectByExampleLimitOne(example);
        if (last == null || last.getSortOrder() == null) {
            return 1;
        }
        return last.getSortOrder() + 1;
    }

    /**
     * 删除类型后，按 sort_order 重新排 1..n
     */
    private void resetSortOrder(Integer shId) {
        ZPExample example = new ZPExample(XhyMemberApplyType.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order asc, id asc");
        List<XhyMemberApplyType> list = memberApplyTypeMapper.selectByExample(example);
        if (list == null || list.isEmpty()) {
            return;
        }
        int sort = 1;
        for (XhyMemberApplyType type : list) {
            type.setSortOrder(sort++);
        }
        memberApplyTypeMapper.batchUpdateSelective(list);
    }

    private void checkPractitionerType(Integer shId, Long practitionerType) {
        if (practitionerType == null) {
            practitionerType = 0L;
        }
        ZPExample example = new ZPExample(XhyMemberApplyType.class);
        example.or().andEqualTo("shId", shId).andEqualTo("practitionerType", practitionerType)
                .andEqualTo("deleted", 0);
        XhyMemberApplyType exist = memberApplyTypeMapper.selectByExampleLimitOne(example);
        if (exist != null) {
            throw new ValidateException("请勿重复添加申请类型！");
        }
    }

    private Long createPractitionerApplyForm(Integer shId, Integer memberType, Long practitionerType) {
        //获取默认申请表单
        Long formId = getMemberApplyFormId(shId, memberType, 0L);
        //获取从业类型
        ActorTypeVo type = practitionerTypeService.getTypeInfo(practitionerType);
        //复制表单
        Integer flag = memberType == 1 ? SubjectEnum.PERSON_FIELD_FORM.getSubjectType() : SubjectEnum.COMPANY_FIELD_FORM.getSubjectType();
        return formService.copyForm(formId, type.getTypeName(), flag, type.getFormId());
    }

    @Override
    public Long getMemberApplyFormId(Integer shId, Integer memberType, Long practitionerType) {
        ZPExample example = new ZPExample(XhyMemberApplyType.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberType", memberType)
                .andEqualTo("practitionerType",practitionerType)
                .andEqualTo("deleted", 0);
        XhyMemberApplyType applyType = memberApplyTypeMapper.selectByExampleLimitOne(example);
        AssertUtils.error(applyType == null || applyType.getFormId() == 0, "未找到对应会员类型的申请表单！");
        return applyType.getFormId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApplyType(XhyMemberApplyType applyType) {
        updateApplyType(applyType, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApplyType(XhyMemberApplyType applyType, Integer shId) {
        XhyMemberApplyType exist = shId == null
                ? memberApplyTypeMapper.selectByPrimaryKey(applyType.getId())
                : memberApplyTypeMapper.selectByPrimaryKeyWithTenant(applyType.getId(), shId);
        if (exist == null) {
            throw new ValidateException("未找到申请类型！");
        }
        if (applyType.getDeleted() != null && applyType.getDeleted()) {
            if (exist.getPractitionerType() == 0) {
                throw new ValidateException("默认类型无法删除！");
            }else{
                XhyMemberApply apply = userApplyQueryService.getByPractitionerType(applyType.getShId(), applyType.getPractitionerType());
                if (apply != null) {
                    throw new ValidateException("该类型已存在申请记录，无法删除！");
                }
            }
        }
        if (applyType.getDocTemplate() != null) {
            formService.uploadDocTemplate(exist.getFormId(), applyType.getDocTemplate());
        }

        applyType.setUpdateTime(new Date());
        memberApplyTypeMapper.updateByPrimaryKeySelective(applyType);
        // 删除类型后重排当前商会下的 sortOrder，保持连续性
        if (Boolean.TRUE.equals(applyType.getDeleted())) {
            resetSortOrder(exist.getShId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApplyEnable(Integer id) {
        updateApplyEnable(id, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApplyEnable(Integer id, Integer shId) {
        XhyMemberApplyType applyType = shId == null
                ? memberApplyTypeMapper.selectByPrimaryKey(id)
                : memberApplyTypeMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (applyType == null) {
            throw new ValidateException("未找到申请类型！");
        }
        applyType.setEnable(!applyType.getEnable());
        applyType.setUpdateTime(new Date());
        memberApplyTypeMapper.updateByPrimaryKeySelective(applyType);
        //如果是默认申请类型，需要修改chamberSetting，兼容小程序
        if (applyType.getPractitionerType() == 0) {
            XhyGlobalConfig applyConfig = new XhyGlobalConfig();
            applyConfig.setId(applyType.getShId());
            applyConfig.setUpdateTime(new Date());

            ZPExample example = new ZPExample(XhyMemberApplyType.class);
            example.or().andEqualTo("shId", applyType.getShId()).andEqualTo("deleted", 0)
                    .andEqualTo("practitionerType", 0).andEqualTo("enable", 1);
            List<XhyMemberApplyType> enableTypes = memberApplyTypeMapper.selectByExample(example);
            if (enableTypes.isEmpty()) {
                applyConfig.setAccessMemberType("4");
            } else if (enableTypes.size() == 1) {
                applyConfig.setAccessMemberType(enableTypes.get(0).getMemberType().toString());
            } else {
                applyConfig.setAccessMemberType("3");
            }

            chamberConfigService.updateGlobalConfig(applyConfig);
        }
    }

    @Override
    public void updateApplyConfig(Integer shId, MemberApplySetting applySetting) {
        AssertUtils.check(!(applySetting.isPay() && applySetting.isPayAfterAudit()), "缴纳会费节点互斥，无法全部开启！");
        //如果开了入会缴费，申请职务字段必填
        XhyGlobalConfig globalConfig = new XhyGlobalConfig();
        globalConfig.setId(shId);
        globalConfig.setApplyConfig(JsonUtils.objectToJson(applySetting));
        chamberConfigService.updateGlobalConfig(globalConfig);
    }

    @Override
    public String getApplyDocByApplyId(Integer shId, Long applyId) {
        XhyMemberApply memberApply = userApplyQueryService.getById(applyId);
        AssertUtils.error(memberApply == null, "未找到入会申请记录！");

        List<FormFieldBo> answers = getApplyAnswers(shId, memberApply);
        AssertUtils.error(answers == null, "未找到入会申请提交的答案！");

        return genApplyDoc(shId, memberApply.getMemberType(), memberApply.getPractitionerType(),
                resolveApplySubject(memberApply), answers);
    }

    private String resolveApplySubject(XhyMemberApply memberApply) {
        if (memberApply.getMemberType() == 2) {
            XhyCompany company = companyService.findById(memberApply.getSubjectId(), false);
            return company == null ? "" : company.getCompanyName();
        }
        XhyUser user = userService.getById(memberApply.getSubjectId());
        return user == null ? "" : user.getUsername();
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getApplyFields(Integer shId, Long myUserId, Long formId, Long applyId) {
        if (applyId == null) {
            XhyMemberApply lastRecord = userApplyQueryService.getLastRecord(shId, myUserId);
            applyId = lastRecord == null ? null : lastRecord.getId();
        }
        return formService.getFieldsWithAnswer(shId, formId, applyId, true);
    }

    @Override
    public List<FormPageBo> getApplyPageFields(Integer shId, Long myUserId, Long formId, Long applyId, Long practitionerType) {
        if (applyId == null) {
            XhyMemberApply lastRecord = userApplyQueryService.getLastRecord(shId, myUserId);
            applyId = lastRecord == null ? null : lastRecord.getId();
        }
        return formService.getPagesWithAnswer(shId, formId, applyId, true);
    }


}
