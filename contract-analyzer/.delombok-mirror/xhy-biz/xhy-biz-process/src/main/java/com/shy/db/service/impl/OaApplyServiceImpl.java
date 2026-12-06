package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ChamberBranchBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.ReflectUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.xhyOaApplyMapper;
import com.shy.db.dao.XhyOaTemplateMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyOaTemplate;
import com.shy.db.entity.xhyOaApply;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.spi.member.ChamberBranchReadSpi;
import com.shy.db.spi.offer.MemberOfferReadSpi;
import com.shy.db.spi.offer.OfferBranchJobBo;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.OaTodoListMeta;
import com.shy.db.vo.ProcessFormSubmitVo;
import com.shy.db.vo.XhyOaApplyVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/9/27
 */
@Service
public class OaApplyServiceImpl implements OaApplyService {

    @Resource
    private XhyOaTemplateMapper templateMapper;
    @Autowired
    private FormService formService;
    @Resource
    private xhyOaApplyMapper applyMapper;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessApplicationService applicationService;
    @Resource
    private AdminService adminService;

    /** 任职只读（待办匹配「机构任职」节点：分支机构任职 / 理事会任职） */
    @Resource
    private MemberOfferReadSpi memberOfferReadSpi;

    /** 分支机构只读（列表回填发起分会名称） */
    @Resource
    private ChamberBranchReadSpi chamberBranchReadSpi;

    @Override
    public List<XhyOaTemplate> getFormList(Integer shId) {
        ZPExample example = new ZPExample(XhyOaTemplate.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause(" create_time desc ");
        return templateMapper.selectByExample(example);
    }

    private boolean checkTitleExist(Integer shId, String title, Long id){
        ZPExample example = new ZPExample(XhyOaTemplate.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("title", title);
        if(id != null){
            criteria.andNotEqualTo("id", id);
        }
        return templateMapper.selectCountByExample(example) > 0;
    }

    /**
     * 校验表单属于当前租户且未删除
     */
    private XhyOaTemplate requireTemplate(Long id, Integer shId) {
        XhyOaTemplate template = templateMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(template == null || Boolean.TRUE.equals(template.getDeleted()), "表单不存在！");
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertTemplate(XhyOaTemplate oaTemplate) {

        //查询表单名称是否已存在
        boolean exist = checkTitleExist(oaTemplate.getShId(), oaTemplate.getTitle(), oaTemplate.getId());
        AssertUtils.error(exist, "标题已存在");

        oaTemplate.setUpdateTime(new Date());
        if(oaTemplate.getId() == null){
            Long id = SequenceUtils.getLongSequence();
            oaTemplate.setId(id);
            oaTemplate.setCreateTime(new Date());
            oaTemplate.setDeleted(false);
            Long formId = formService.initForm(oaTemplate.getShId(), SubjectEnum.OA_PROCESS_FORM, 1);
            oaTemplate.setFormId(formId);

            templateMapper.insertSelective(oaTemplate);

        }else{
            templateMapper.updateByPrimaryKeySelective(oaTemplate);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertTemplate(XhyOaTemplate oaTemplate, Integer shId) {
        // 编辑时先按 id + sh_id 校验归属；新增时直接覆盖登录租户
        if (oaTemplate.getId() != null) {
            requireTemplate(oaTemplate.getId(), shId);
        }
        oaTemplate.setShId(shId);
        upsertTemplate(oaTemplate);
    }

    @Override
    public void online(Long id, Boolean online) {
        XhyOaTemplate oaTemplate = new XhyOaTemplate();
        oaTemplate.setId(id);
        oaTemplate.setOnline(online);
        templateMapper.updateByPrimaryKeySelective(oaTemplate);
    }

    @Override
    public void online(Long id, Boolean online, Integer shId) {
        // 管理端上下线前先确认表单归属
        requireTemplate(id, shId);
        online(id, online);
    }

    @Override
    public void bindProcessTemplate(Long id, Integer templateId) {
        XhyOaTemplate oaTemplate = new XhyOaTemplate();
        oaTemplate.setId(id);
        oaTemplate.setProcessTemplateId(templateId);
        templateMapper.updateByPrimaryKeySelective(oaTemplate);
    }

    @Override
    public void bindProcessTemplate(Long id, Integer templateId, Integer shId) {
        // 表单与流程模板都必须属于当前租户，避免绑定其他协会的流程
        requireTemplate(id, shId);
        AssertUtils.error(processTemplateService.getById(templateId, shId) == null, "流程模板不存在！");
        bindProcessTemplate(id, templateId);
    }

    @Override
    public HashMap<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit) {
        return getMyApply(shId, userId, page, limit, null);
    }

    @Override
    public HashMap<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit, Long templateId) {
        PageHelper.startPage(page, limit);
        List<XhyOaApplyVo> myApply = applyMapper.getMyApply(shId, userId, templateId);
        fillProcessUserBo(shId, myApply);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", myApply);
        map.put("count", ((int) PageInfo.of(myApply).getTotal()));
        return map;
    }

    @Override
    public List<XhyOaApplyVo> getMyTodo(Integer shId, Long userId) {
        //查找我所在的流程组
        List<Long> operateUsers = processTemplateService.getOperateUsers(shId, userId);
        //查找操作人正在处理的流程（含分会管理员 / 分支机构任职两类机构维度）
        return applyMapper.getMyTodo(shId, operateUsers, resolveAdminBranch(userId),
                resolveOfferBranchJobPairs(shId, userId));
    }

    private Integer resolveAdminBranch(Long userId) {
        XhyAdmin admin = adminService.getByUserId(userId);
        return admin == null ? null : admin.getAdminBranch();
    }

    /** 「我在任任职的(机构, 职务)」组合；取不到返回 null，SQL 里用 != null 判断，避免空 in 语法错误 */
    private List<OfferBranchJobBo> resolveOfferBranchJobPairs(Integer shId, Long userId) {
        List<OfferBranchJobBo> pairs = memberOfferReadSpi.listActiveOfferBranchJobsByUserId(shId, userId);
        return CollUtil.isEmpty(pairs) ? null : pairs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(ProcessFormSubmitVo processFormSubmitVo) {

        XhyOaTemplate processForm = processFormSubmitVo.getShId() == null
                ? templateMapper.selectByPrimaryKey(processFormSubmitVo.getProcessFormId())
                : templateMapper.selectByPrimaryKeyWithTenant(processFormSubmitVo.getProcessFormId(), processFormSubmitVo.getShId());

        AssertUtils.notNull(processForm, "表单");

        //设置表单信息
        Long applyId = SequenceUtils.getLongSequence();
        xhyOaApply processFormApply = new xhyOaApply();
        processFormApply.setId(applyId);
        processFormApply.setApplyTemplateId(processForm.getId());
        processFormApply.setShId(processForm.getShId());
        processFormApply.setApplyUser(processFormSubmitVo.getUserId());

        //设置固定字段
        XhyFormAnswer formAnswers = processFormSubmitVo.getFormAnswers();
        Map<String, String> answerMap = formService.getFieldPropertyAnswer(formAnswers.getAnswers());
        try {
            ReflectUtils.setProps(answerMap, processFormApply);
        } catch (Exception e) {
            throw new ValidateException("参数保存错误");
        }
        //保存动态表单信息
        XhyFormAnswer answer = new XhyFormAnswer();
        BeanUtils.copyProperties(formAnswers, answer);
        answer.setRecordId(applyId);
        answer.setFormId(processForm.getFormId());
        formService.saveAnswers(answer, true);

        //保存表单
        // 先落申请记录再启动流程：流程第一个节点就可能需要读「发起分会」（xhy_oa_apply.branch_id），
        // 若沿用「先启动后插入」，节点解析时申请记录还不存在，会取不到分会而把签字节点静默跳过。
        processFormApply.setBranchId(processFormSubmitVo.getApplyBranchId() == null
                ? 0 : processFormSubmitVo.getApplyBranchId());
        applyMapper.insertSelective(processFormApply);

        //启动流程
        StartProcessRequest request = StartProcessRequest.builder()
                .shId(processForm.getShId()).subjectId(applyId)
                .processType(ProcessTypeEnum.OA_APPLY.getType())
                .processTemplateId(processForm.getProcessTemplateId())
                .applyUserId(processFormSubmitVo.getUserId()).build();
        XhyProcess process = applicationService.start(request);

        // 回填流程 id
        processFormApply.setProcessId(process.getId());
        applyMapper.updateByPrimaryKeySelective(processFormApply);

    }

    @Override
    public List<XhyOaApplyVo> getApplyList(Integer shId, Long applyTemplateId, Integer branchId) {
        List<XhyOaApplyVo> formApplyVos = applyMapper.getApplyList(shId, applyTemplateId, branchId);
        fillProcessUserBo(shId, formApplyVos);
        fillBranchName(shId, formApplyVos);
        return formApplyVos;
    }

    /**
     * 回填发起分会名称（列表展示用，不落库）。
     * 走 SPI 取名称而不是 JOIN 会员域表，保持流程域只碰自己的表。
     */
    private void fillBranchName(Integer shId, List<XhyOaApplyVo> applyList) {
        if (CommonUtil.collectionIsNull(applyList)) {
            return;
        }
        Map<Integer, String> branchNameCache = new HashMap<>(8);
        for (XhyOaApplyVo item : applyList) {
            Integer branchId = item.getBranchId();
            if (branchId == null || branchId <= 0) {
                item.setBranchName("总会");
                continue;
            }
            String name = branchNameCache.computeIfAbsent(branchId, id -> {
                ChamberBranchBo branch = chamberBranchReadSpi.getById(id);
                return branch == null ? null : branch.getBranchName();
            });
            item.setBranchName(name == null ? "总会" : name);
        }
    }

    @Override
    public XhyOaApplyVo applyDetail(Integer shId, Long id) {
        XhyOaApplyVo formApplyVo = applyMapper.getApplyDetail(shId, id);
        if(formApplyVo != null){
            setProcessAndFormInfo(shId, formApplyVo);
        }
        return formApplyVo;
    }

    private void setProcessAndFormInfo(Integer shId, XhyOaApplyVo formApplyVo) {
        if (formApplyVo.getProcessId() != null) {
            formApplyVo.setProcessUserBo(applicationService.getCurOperateUserInfo(shId, formApplyVo.getProcessId()));
        }
        //获取动态表单的数据
        XhyFormAnswer formAnswers = formService.getAnsByRecordIdLimitOne(shId, formApplyVo.getFormId(), formApplyVo.getId());
        formApplyVo.setFormAnswers(formAnswers);
    }

    private void fillProcessUserBo(Integer shId, List<XhyOaApplyVo> applyList) {
        if (CommonUtil.collectionIsNull(applyList)) {
            return;
        }
        List<Long> processIds = applyList.stream()
                .map(XhyOaApplyVo::getProcessId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CommonUtil.collectionIsNull(processIds)) {
            return;
        }
        Map<Long, ProcessUserBo> processUserBoMap = applicationService.getCurOperateUserInfoBatch(shId, processIds);
        if (processUserBoMap == null) {
            return;
        }
        for (XhyOaApplyVo item : applyList) {
            item.setProcessUserBo(processUserBoMap.get(item.getProcessId()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long formApplyId, Long userId) {
        cancel(formApplyId, userId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long formApplyId, Long userId, Integer shId) {

        // 管理端按登录租户查回申请，避免仅凭申请 ID 撤销其他协会的流程
        xhyOaApply oaApply = shId == null
                ? applyMapper.selectByPrimaryKey(formApplyId)
                : applyMapper.selectByPrimaryKeyWithTenant(formApplyId, shId);

        AssertUtils.error(oaApply == null, "申请不存在");
        AssertUtils.error(!oaApply.getApplyUser().equals(userId), "没有权限");

        oaApply.setId(formApplyId);
        oaApply.setStatus(-2);
        applyMapper.updateByPrimaryKeySelective(oaApply);

        //取消流程
                    applicationService.cancel(oaApply.getProcessId());
    }

    @Override
    public int countMyTodo(Integer shId, Long userId) {
        //查找我所在的流程组
        List<Long> operateUsers = processTemplateService.getOperateUsers(shId, userId);
        //查找操作人正在处理的流程
        return applyMapper.countMyTodo(shId, operateUsers, resolveAdminBranch(userId),
                resolveOfferBranchJobPairs(shId, userId));
    }

    @Override
    public void deleteProcessForm(Integer shId, Long id) {
        // 删除前先确认表单归属，避免仅凭 id 删除其他租户表单
        requireTemplate(id, shId);
        templateMapper.logicDeleteById(id);
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> ids) {
        List<xhyOaApply> formApplyList = getByIds(shId, ids);
        Map<Long, String> result = new HashMap<>();
        if (CommonUtil.collectionIsNotNull(formApplyList)) {
            result = formApplyList.stream()
                    .filter(e -> CommonUtil.isNotBlank(e.getApplyReason()))
                    .collect(Collectors.toMap(xhyOaApply::getId, xhyOaApply::getApplyReason, (a, b) -> a));
        }
        return result;
    }

    @Override
    public OaTodoListMeta getTodoListMeta(Integer shId, List<Long> applyIds) {
        OaTodoListMeta meta = new OaTodoListMeta();
        if (shId == null || CollUtil.isEmpty(applyIds)) {
            return meta;
        }
        List<xhyOaApply> formApplyList = getByIds(shId, applyIds);
        if (CollUtil.isEmpty(formApplyList)) {
            return meta;
        }
        Map<Long, String> subjectMap = new HashMap<>();
        List<Long> templateIds = new ArrayList<>();
        for (xhyOaApply apply : formApplyList) {
            if (CommonUtil.isNotBlank(apply.getApplyReason())) {
                subjectMap.put(apply.getId(), apply.getApplyReason());
            }
            if (apply.getApplyTemplateId() != null) {
                templateIds.add(apply.getApplyTemplateId());
            }
        }
        meta.setApplySubjectMap(subjectMap);
        if (CollUtil.isEmpty(templateIds)) {
            return meta;
        }
        List<Long> distinctTemplateIds = templateIds.stream().distinct().collect(Collectors.toList());
        Map<Long, String> titleByTemplateId = getTemplateByIds(shId, distinctTemplateIds).stream()
                .filter(template -> CommonUtil.isNotBlank(template.getTitle()))
                .collect(Collectors.toMap(XhyOaTemplate::getId, XhyOaTemplate::getTitle, (a, b) -> a));
        Map<Long, String> titleByApplyId = new HashMap<>();
        for (xhyOaApply apply : formApplyList) {
            String title = titleByTemplateId.get(apply.getApplyTemplateId());
            if (CommonUtil.isNotBlank(title)) {
                titleByApplyId.put(apply.getId(), title);
            }
        }
        meta.setTemplateTitleMap(titleByApplyId);
        return meta;
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || CommonUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return applyMapper.searchProcessIdsByApplySubject(shId, applySubject);
    }

    @Override
    public List<xhyOaApply> getByIds(Integer shId, List<Long> ids){
        if (shId == null || CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(xhyOaApply.class);
        example.and().andEqualTo("shId", shId).andIn("id", ids).andEqualTo("deleted", 0);
        return applyMapper.selectByExample(example);
    }

    @Override
    public void reSubmit(ProcessFormSubmitVo processFormSubmitVo) {

        AssertUtils.error(processFormSubmitVo.getApplyId() == null, "参数错误");

        XhyOaTemplate oaTemplate = processFormSubmitVo.getShId() == null
                ? templateMapper.selectByPrimaryKey(processFormSubmitVo.getProcessFormId())
                : templateMapper.selectByPrimaryKeyWithTenant(processFormSubmitVo.getProcessFormId(), processFormSubmitVo.getShId());

        AssertUtils.notNull(oaTemplate, "模板");

        xhyOaApply processFormApply = processFormSubmitVo.getShId() == null
                ? applyMapper.selectByPrimaryKey(processFormSubmitVo.getApplyId())
                : applyMapper.selectByPrimaryKeyWithTenant(processFormSubmitVo.getApplyId(), processFormSubmitVo.getShId());
        AssertUtils.notNull(processFormApply, "申请");
        processFormApply.setApplyTemplateId(oaTemplate.getId());
        processFormApply.setShId(oaTemplate.getShId());
        processFormApply.setApplyUser(processFormSubmitVo.getUserId());

        //设置固定字段
        XhyFormAnswer formAnswers = processFormSubmitVo.getFormAnswers();
        Map<String, String> answerMap = formService.getFieldPropertyAnswer(formAnswers.getAnswers());
        try {
            ReflectUtils.setProps(answerMap, processFormApply);
        } catch (Exception e) {
            throw new ValidateException("参数保存错误");
        }
        //保存动态表单信息
        formAnswers.setRecordId(processFormApply.getId());
        formAnswers.setFormId(oaTemplate.getFormId());
        formService.saveAnswers(formAnswers, true);

        //自动审核
        ProcessAuditDto oaAuditDto = new ProcessAuditDto(processFormApply.getProcessId(), processFormSubmitVo.getUserId(), 1, "修改材料，重新提交");
                    applicationService.audit(oaAuditDto);

        //保存表单
        applyMapper.updateByPrimaryKeySelective(processFormApply);
    }

    @Override
    public List<XhyOaTemplate> getEnableTemplate(Integer shId, XhyPrincipal principal) {
        ZPExample example = new ZPExample(XhyOaTemplate.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId)
                .andEqualTo("online", true)
                .andEqualTo("deleted", false);

        //判断当前登录用户是否是管理员（实时查库：会话里的 is_admin 是登录那一刻的快照，
        //后台新授权管理员后在 token 有效期内不会刷新，旧实现会让刚被授权的用户拿不到管理员申请）
        //游客（userId=0）不查库，避免 user_id=0 的脏数据被误判成管理员
        Long userId = principal.getUserId();
        XhyAdmin admin = userId > 0 ? adminService.getByUserId(userId) : null;
        boolean isAdmin = admin != null && admin.getIsAdmin() != null && admin.getIsAdmin() > 0;
        boolean isMember = principal.getMemberId() != null && principal.getMemberId() > 0;
        //权限控制
        if(!isAdmin && !isMember){
            //普通用户
            criteria.andEqualTo("applyRole", 0);
        }else if(isAdmin && !isMember){
            //是管理员但不是会员
            criteria.andIn("applyRole", Lists.newArrayList(0, 2));
        }else if(!isAdmin){
            //是会员但不是管理员
            criteria.andIn("applyRole", Lists.newArrayList(0, 1));
        }

        example.setOrderByClause(" create_time desc ");
        return templateMapper.selectByExample(example);
    }

    @Override
    public List<XhyOaTemplate> getTemplateByIds(Integer shId, List<Long> templateIds) {
        if (CollUtil.isEmpty(templateIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyOaTemplate.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("deleted", false)
                .andIn("id", templateIds);
        return templateMapper.selectByExample(example);
    }

    @Override
    public XhyOaApplyVo getLastApply(Integer shId, Long userId, Long templateId) {
        List<XhyOaApplyVo> myApply = applyMapper.getMyApply(shId, userId, templateId);
        if (CollUtil.isEmpty(myApply)) {
            return null;
        }
        setProcessAndFormInfo(shId,myApply.get(0));
        return myApply.get(0);
    }

}
