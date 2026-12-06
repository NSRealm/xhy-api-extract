package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.client.DeclareClient;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyApplyTemplateMapper;
import com.shy.db.dao.XhyProcessTemplateMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyApplyTemplate;
import com.shy.db.entity.XhyOaTemplate;
import com.shy.db.service.AdminService;
import com.shy.db.service.ApplyTemplateService;
import com.shy.db.service.OaApplyService;
import com.shy.db.spi.cert.CertTemplateTitleSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ApplyTemplateServiceImpl implements ApplyTemplateService, SortDragEnable {

    @Resource
    private XhyApplyTemplateMapper applyTemplateMapper;
    @Resource
    private OaApplyService oaApplyService;
    @Resource
    private XhyProcessTemplateMapper processTemplateMapper;
    @Autowired
    private DeclareClient declareClient;
    @Resource
    private CertTemplateTitleSpi certTemplateTitleSpi;
    @Resource
    private AdminService adminService;

    @Override
    public Map<String, Object> pageList(Integer shId, Integer page, Integer limit, Integer applyRole) {
        PageHelper.startPage(page, limit);
        List<XhyApplyTemplate> list = queryList(shId, applyRole);
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("count", (int) PageInfo.of(list).getTotal());
        return result;
    }

    @Override
    public List<XhyApplyTemplate> getList(Integer shId) {
        return queryList(shId, null);
    }

    private List<XhyApplyTemplate> queryList(Integer shId, Integer applyRole) {
        ZPExample example = new ZPExample(XhyApplyTemplate.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (applyRole != null) {
            criteria.andEqualTo("applyRole", applyRole);
        }
        example.setOrderByClause(" sort_order asc, create_time desc ");
        List<XhyApplyTemplate> list = applyTemplateMapper.selectByExample(example);
        fillBizRefName(shId, list);
        return list;
    }

    private void fillBizRefName(Integer shId, List<XhyApplyTemplate> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> declareIds = new ArrayList<>();
        List<Long> formIds = new ArrayList<>();
        List<Integer> certIds = new ArrayList<>();
        List<Integer> processTemplateIds = new ArrayList<>();
        for (XhyApplyTemplate row : list) {
            if (row.getProcessType() == null) {
                continue;
            }
            int processType = row.getProcessType();
            if (processType == ProcessTypeEnum.PROJECT_APPLY.getType()) {
                if (row.getBizRefId() != null) {
                    declareIds.add(row.getBizRefId());
                }
            } else if (processType == ProcessTypeEnum.OA_APPLY.getType()) {
                if (row.getBizRefId() != null) {
                    formIds.add(row.getBizRefId());
                }
            } else if (processType == ProcessTypeEnum.CERT_AUDIT.getType()) {
                if (row.getBizRefId() != null) {
                    certIds.add(row.getBizRefId().intValue());
                }
            } else if (Arrays.asList(
                    ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType(),
                    ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType(),
                    ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType()).contains(processType)) {
                Integer processTemplateId = resolveTemplateBindingProcessTemplateId(row);
                if (processTemplateId != null) {
                    processTemplateIds.add(processTemplateId);
                }
            }
        }
        Map<Long, String> declareNameMap = loadDeclareNameMap(shId, declareIds);
        Map<Long, String> formNameMap = loadProcessFormNameMap(shId, formIds);
        Map<Long, String> certNameMap = loadCertNameMap(shId, certIds);
        Map<Long, String> processTemplateNameMap = loadProcessTemplateNameMap(shId, processTemplateIds);
        for (XhyApplyTemplate row : list) {
            if (row.getProcessType() == null) {
                continue;
            }
            int processType = row.getProcessType();
            if (processType == ProcessTypeEnum.PROJECT_APPLY.getType()) {
                if (row.getBizRefId() != null) {
                    row.setBizRefName(declareNameMap.get(row.getBizRefId()));
                }
            } else if (processType == ProcessTypeEnum.OA_APPLY.getType()) {
                if (row.getBizRefId() != null) {
                    row.setBizRefName(formNameMap.get(row.getBizRefId()));
                }
            } else if (processType == ProcessTypeEnum.CERT_AUDIT.getType()) {
                if (row.getBizRefId() != null) {
                    row.setBizRefName(certNameMap.get(row.getBizRefId()));
                }
            } else if (Arrays.asList(
                    ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType(),
                    ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType(),
                    ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType()).contains(processType)) {
                Integer processTemplateId = resolveTemplateBindingProcessTemplateId(row);
                if (processTemplateId != null) {
                    row.setBizRefName(processTemplateNameMap.get(processTemplateId.longValue()));
                }
            }
        }
    }

    private Integer resolveTemplateBindingProcessTemplateId(XhyApplyTemplate template) {
        if (template == null) {
            return null;
        }
        if (template.getProcessTemplateId() != null && template.getProcessTemplateId() > 0) {
            return template.getProcessTemplateId();
        }
        Long bizRefId = template.getBizRefId();
        if (bizRefId == null || bizRefId <= 0) {
            return null;
        }
        return bizRefId.intValue();
    }

    private Map<Long, String> loadDeclareNameMap(Integer shId, List<Long> declareIds) {
        if (CollUtil.isEmpty(declareIds)) {
            return new HashMap<>(0);
        }
        List<Long> distinctIds = declareIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(distinctIds)) {
            return new HashMap<>(0);
        }
        Map<Long, String> remote = declareClient.getDeclareByIds(shId, distinctIds);
        return remote != null ? remote : new HashMap<>(0);
    }

    private Map<Long, String> loadProcessFormNameMap(Integer shId, List<Long> formIds) {
        if (CollUtil.isEmpty(formIds)) {
            return new HashMap<>(0);
        }
        List<Long> distinctIds = formIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());

        List<XhyOaTemplate> forms = oaApplyService.getTemplateByIds(shId, distinctIds);
        if (CollUtil.isEmpty(forms)) {
            return new HashMap<>(0);
        }
        return forms.stream().collect(Collectors.toMap(XhyOaTemplate::getId, XhyOaTemplate::getTitle, (a, b) -> a));
    }

    private Map<Long, String> loadCertNameMap(Integer shId, List<Integer> certIds) {
        if (CollUtil.isEmpty(certIds)) {
            return new HashMap<>(0);
        }
        List<Integer> distinctIds = certIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(distinctIds)) {
            return new HashMap<>(0);
        }
        Map<Long, String> map = certTemplateTitleSpi.getCertNameMapByIds(shId, distinctIds);
        return map != null ? map : new HashMap<>(0);
    }

    private Map<Long, String> loadProcessTemplateNameMap(Integer shId, List<Integer> templateIds) {
        if (CollUtil.isEmpty(templateIds)) {
            return new HashMap<>(0);
        }
        List<Integer> distinctIds = templateIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(distinctIds)) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(com.shy.db.entity.XhyProcessTemplate.class);
        example.and().andEqualTo("shId", shId).andIn("id", distinctIds).andEqualTo("deleted", false);
        List<com.shy.db.entity.XhyProcessTemplate> templates = processTemplateMapper.selectByExample(example);
        return templates.stream().collect(Collectors.toMap(item -> item.getId().longValue(), com.shy.db.entity.XhyProcessTemplate::getName, (a, b) -> a));
    }

    private boolean checkTitleExist(Integer shId, String title, Long id) {
        ZPExample example = new ZPExample(XhyApplyTemplate.class);
        Example.Criteria criteria = example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", false)
                .andEqualTo("title", title);
        if (id != null) {
            criteria.andNotEqualTo("id", id);
        }
        return applyTemplateMapper.selectCountByExample(example) > 0;
    }

    private XhyApplyTemplate requireTemplate(Long id, Integer shId) {
        XhyApplyTemplate template = applyTemplateMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(template == null || Boolean.TRUE.equals(template.getDeleted()), "未找到申请模板！");
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrUpdate(XhyApplyTemplate template, Integer shId) {
        // 编辑时先校验归属；新增也统一覆盖为登录协会，避免请求体写入其他租户
        if (template.getId() != null) {
            requireTemplate(template.getId(), shId);
        }
        template.setShId(shId);
        addOrUpdate(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrUpdate(XhyApplyTemplate template) {
        boolean exist = checkTitleExist(template.getShId(), template.getTitle(), template.getId());
        AssertUtils.error(exist, "模板名称已存在");

        boolean useProcessTemplateBinding = Arrays.asList(
                ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType(),
                ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType(),
                ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType(),
                ProcessTypeEnum.MEMBER_DEPART_APPLY.getType(),
                // 公文发文与上面几个一样：审核流程模板由本行绑死，必须在白名单里，
                // 否则保存时下面的 else 分支会把 processTemplateId 置 null，提交时永远取不到流程模板
                ProcessTypeEnum.DOCUMENT_APPLY.getType()
        ).contains(template.getProcessType());
        if (useProcessTemplateBinding) {
            AssertUtils.error(template.getProcessTemplateId() == null || template.getProcessTemplateId() <= 0, "请选择审核流程模板");
            if (!Objects.equals(template.getProcessType(), ProcessTypeEnum.MEMBER_DEPART_APPLY.getType())) {
                if (template.getBizRefId() != null && template.getBizRefId() <= 0) {
                    template.setBizRefId(null);
                }
            }
        } else {
            template.setProcessTemplateId(null);
        }

        if (template.getId() == null) {
            template.setId(SequenceUtils.getLongSequence());
            template.setSortOrder(applyTemplateMapper.getMaxSort(template.getShId()));
            applyTemplateMapper.insertSelective(template);
        } else {
            applyTemplateMapper.updateByPrimaryKeySelective(template);
            // 前端清空从业类型等关联时显式置空（updateByPrimaryKeySelective 不会更新 null 字段）
            if (template.getBizRefId() == null) {
                applyTemplateMapper.cleanBizRefId(template.getId());
            }
            if (template.getProcessTemplateId() == null) {
                applyTemplateMapper.cleanProcessTemplateId(template.getId());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Long id, Integer sortOrder, Integer shId) {
        // 管理端排序前先确认模板归属，避免移动其他协会的模板
        requireTemplate(id, shId);
        move(id, sortOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Long id, Integer sortOrder) {
        XhyApplyTemplate row = applyTemplateMapper.selectByPrimaryKey(id);
        if (row == null || Boolean.TRUE.equals(row.getDeleted())) {
            throw new ValidateException("未找到申请模板！");
        }
        List<XhyApplyTemplate> list = getList(row.getShId());
        arrangeSort(list, sortOrder, id);
        applyTemplateMapper.batchUpdateSelective(list);
    }

    @Override
    public List<XhyApplyTemplate> applyEnableTemplates(Integer shId, XhyPrincipal principal) {
        ZPExample example = new ZPExample(XhyApplyTemplate.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("online", 1);
        if (principal.getPrincipalType() == PrincipalType.ADMIN.getType()) {
            int adminBranch = principal.getAdminBranch();
            List<Integer> applyBranches = principal.getAdminBranch() > 0 ? Arrays.asList(-1, -2, adminBranch) : Arrays.asList(-1, 0);
            criteria.andIn("applyBranch", applyBranches).andEqualTo("applyRole", 2);
        } else {
            criteria.andEqualTo("applyRole", principal.isMember() ? 1 : 0);
        }
        return applyTemplateMapper.selectByExample(example);
    }

    @Override
    public XhyApplyTemplate getEnabledTemplate(Integer shId, Long applyTemplateId, XhyPrincipal principal) {
        AssertUtils.error(applyTemplateId == null || applyTemplateId <= 0, "申请模板不存在！");
        List<XhyApplyTemplate> enableTemplates = applyEnableTemplates(shId, principal);
        return enableTemplates.stream()
                .filter(item -> Objects.equals(item.getId(), applyTemplateId))
                .findFirst()
                .orElseThrow(() -> new ValidateException("当前申请模板不可用或无权限发起！"));
    }

    @Override
    public XhyApplyTemplate getById(Long id) {
        if (id == null) {
            return null;
        }
        XhyApplyTemplate template = applyTemplateMapper.selectByPrimaryKey(id);
        if (template == null || Boolean.TRUE.equals(template.getDeleted())) {
            return null;
        }
        return template;
    }

    @Override
    public void online(Long id, Boolean online, Integer shId) {
        // 管理端上下线前先确认模板归属
        requireTemplate(id, shId);
        online(id, online);
    }

    @Override
    public void online(Long id, Boolean online) {
        XhyApplyTemplate row = new XhyApplyTemplate();
        row.setId(id);
        row.setOnline(online);
        applyTemplateMapper.updateByPrimaryKeySelective(row);
    }

    @Override
    public void delete(Integer shId, Long id) {
        // 删除前先确认模板属于当前协会，避免仅凭 id 删除其他租户模板
        requireTemplate(id, shId);
        applyTemplateMapper.logicDeleteById(id);
    }
}
