package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.comparator.VersionComparator;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.CategoryBo;
import com.shy.common.bo.QuestionAndAnswerBo;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.process.ProcessUserGroupBo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.db.context.SubjectSearchContext;
import com.shy.db.bo.MemberServiceSubmitTimeConfig;
import com.shy.common.vo.AbstractSubject;
import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.client.InfoClient;
import com.shy.db.dao.ZpMemberConsultMapper;
import com.shy.db.dao.ZpMemberServiceMapper;
import com.shy.db.dao.ZpMemberServiceTypeMapper;
import com.shy.db.dto.MemberConsultDto;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.*;
import com.shy.db.spi.member.MemberProcessGroupReadSpi;
import com.shy.db.spi.handler.SubjectSearchHandler;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.UserManageVo;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import com.shy.db.service.MemberUserService;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/23
 */
@Service
public class MemberServiceServiceImpl implements MemberServiceService, SortDragEnable {

    private static final ZoneId SUBMIT_TIME_ZONE = ZoneId.of("Asia/Shanghai");

    @Autowired
    private ZpMemberServiceMapper memberServiceMapper;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private ZpMemberServiceTypeMapper serviceTypeMapper;
    @Autowired
    private ZpMemberConsultMapper memberConsultMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private InfoClient infoClient;
    @Autowired
    private FormService formService;
    @Autowired
    private SubjectSearchContext subjectSearchContext;
    @Autowired
    private MemberProcessGroupReadSpi memberProcessGroupReadSpi;
    @Autowired
    private ShortLinkService shortLinkService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public List<ZpMemberServiceType> getTypeList(Integer shId, Integer type, Boolean publishStatus) {
        List<ZpMemberServiceType> typeList = getTypesByShId(shId, type, publishStatus);

        List<Integer> categorySns = typeList.stream().map(ZpMemberServiceType::getCategorySn)
                .distinct().collect(Collectors.toList());
        if (categorySns.isEmpty()) {
            return typeList;
        }
        Map<Integer, CategoryBo> categoryMap = infoClient.getByCategorySns(shId, categorySns, 0, 1);
        typeList.forEach(t -> {
            CategoryBo category = categoryMap.getOrDefault(t.getCategorySn(), new CategoryBo());
            t.setCategoryName(category.getCategoryName());
        });

        return typeList;
    }

    @EventListener(ChamberInitEvent.class)
    public void initDefaultType(ChamberInitEvent event) {
        List<ZpMemberServiceType> typeList = getTypesByShId(0, 1, null);
        Date now = new Date();
        typeList.forEach(e -> {
            e.setShId(event.getChamberBo().getId());
            e.setCreateTime(now);
            e.setUpdateTime(now);
        });
        serviceTypeMapper.batchInsertSelective(typeList);
    }

    @Override
    public List<ZpMemberService> getServiceList(Integer shId, Boolean publishStatus, Integer typeId) {
        ZPExample example = new ZPExample(ZpMemberService.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus);
        }
        if (typeId != null) {
            criteria.andEqualTo("serviceType", typeId);
        }
        example.setOrderByClause("sort_order");
        List<ZpMemberService> services = memberServiceMapper.selectByExample(example);
        if (services.isEmpty()) {
            return services;
        }
        setTypeInfo(services);

        //构造用户组信息
        buildGroupUserInfo(shId, services);

        return services;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getWxCode(Integer shId, Integer serviceId) {
        AssertUtils.error(shId == null || shId <= 0 || serviceId == null || serviceId <= 0, "服务窗口参数不正确！");
        // 锁内从写库读取已保存的码，避免不同管理员同时生成；外部出码期间不持有数据库事务。
        RLock lock = redisUtil.getLock("MEMBER_SERVICE_WX_CODE:" + shId + ":" + serviceId);
        boolean locked = false;
        try {
            locked = lock.tryLock(3, TimeUnit.SECONDS);
            AssertUtils.error(!locked, "二维码正在生成，请稍后重试！");
            ZpMemberService service = memberServiceMapper.selectByPrimaryKey(serviceId);
            AssertUtils.error(service == null || Boolean.TRUE.equals(service.getDeleted()), "服务窗口不存在！");
            AssertUtils.error(!Objects.equals(service.getShId(), shId), "服务窗口不属于当前协会！");
            if (StringUtils.isNotBlank(service.getQrCode())) {
                return service.getQrCode();
            }

            TkChamber chamber = chamberService.findById(shId);
            AssertUtils.error(chamber == null || Objects.equals(chamber.getDeleted(), 1), "协会不存在！");
            String code = wxQrCodeUtil.getWxaCodeUnLimitChecked(chamber.getAppid(), chamber.getSecret(),
                    "package-home/pages/memberServe/consult/consult", shId, serviceId.toString(), false);
            AssertUtils.error(StringUtils.isBlank(code), "二维码生成失败，请稍后重试！");

            ZpMemberService update = new ZpMemberService();
            update.setQrCode(code);
            update.setUpdateTime(new Date());
            ZPExample example = new ZPExample(ZpMemberService.class);
            example.and().andEqualTo("id", serviceId).andEqualTo("shId", shId).andEqualTo("deleted", false);
            AssertUtils.error(memberServiceMapper.updateByExampleSelective(update, example) != 1,
                    "服务窗口已变更，请刷新后重试！");
            return code;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ValidateException("二维码生成已中断，请稍后重试！");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 构造用户组信息
     * @param services
     */
    private void buildGroupUserInfo(Integer shId, List<ZpMemberService> services) {
        //获取用户组ids
        List<Long> groupIds = services.stream().map(ZpMemberService::getReceptionistGroupId)
                .distinct()
                .collect(Collectors.toList());
        //获取用户组信息
        List<ProcessUserGroupBo> groupBoList = memberProcessGroupReadSpi.groupDetailByIds(shId, groupIds);
        Map<Long, ProcessUserGroupBo> groupBoMap = groupBoList.stream()
                .collect(Collectors.toMap(ProcessUserGroupBo::getId, p -> p, (o1, o2) -> o1));
        //填充用户组信息
        for (ZpMemberService service : services) {
            Long groupId = service.getReceptionistGroupId();
            if(groupId != null){
                service.setUserGroupBo(groupBoMap.get(groupId));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createService(ZpMemberService service) {
        normalizeSubmitTimeConfig(service);
        int maxSort = memberServiceMapper.getMaxSort(service.getShId());
        service.setSortOrder(maxSort + 1);
        Date now = new Date();
        service.setCreateTime(now);
        service.setUpdateTime(now);

        Long form = formService.initForm(service.getShId(), SubjectEnum.MEMBER_SERVICE, 1);
        service.setFormId(form);
        memberServiceMapper.insertSelective(service);

    }


    @Override
    public void update(ZpMemberService service) {
        // 管理端保存时 service.shId 已由请求体统一填充；按租户查回旧记录，避免按 id 跨租户修改
        ZpMemberService oldService = service.getShId() == null
                ? memberServiceMapper.selectByPrimaryKey(service.getId())
                : memberServiceMapper.selectByPrimaryKeyWithTenant(service.getId(), service.getShId());
        AssertUtils.error(oldService == null || Boolean.TRUE.equals(oldService.getDeleted()), "服务窗口不存在！");
        service.setShId(oldService.getShId());
        normalizeSubmitTimeConfig(service);

        service.setUpdateTime(new Date());

        if (oldService.getFormId() == null || oldService.getFormId() == 0) {
            Long form = formService.initForm(service.getShId(), SubjectEnum.MEMBER_SERVICE, 1);
            service.setFormId(form);
        }
        memberServiceMapper.updateByIdWithNull(service);
    }

    @Override
    public void onlineService(Integer id, Integer shId, Boolean publishStatus) {
        if (shId != null) {
            ZpMemberService exist = memberServiceMapper.selectByPrimaryKeyWithTenant(id, shId);
            AssertUtils.error(exist == null || Boolean.TRUE.equals(exist.getDeleted()), "服务窗口不存在！");
        }
        ZpMemberService service = new ZpMemberService();
        service.setId(id);
        service.setPublishStatus(publishStatus);
        service.setUpdateTime(new Date());
        memberServiceMapper.updateByPrimaryKeySelective(service);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id, Integer shId) {
        ZpMemberService service = shId == null
                ? memberServiceMapper.selectByPrimaryKey(id)
                : memberServiceMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(service == null || Boolean.TRUE.equals(service.getDeleted()), "服务窗口不存在！");
        memberServiceMapper.logicDeleteById(id);
        memberServiceMapper.updateSortByDelete(service.getShId(), service.getSortOrder());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        ZpMemberService service = shId == null
                ? memberServiceMapper.selectByPrimaryKey(id)
                : memberServiceMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (service == null || Boolean.TRUE.equals(service.getDeleted())) {
            throw new ValidateException("未找到服务信息！");
        }
        List<ZpMemberService> serviceList = getServiceList(service.getShId(), null, null);
        arrangeSort(serviceList, sortOrder, id);
        memberServiceMapper.batchUpdateSelective(serviceList);
    }

    @Override
    public void deleteType(Integer id, Integer shId) {
        ZpMemberServiceType type = shId == null
                ? serviceTypeMapper.selectByPrimaryKey(id)
                : serviceTypeMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(type == null || Boolean.TRUE.equals(type.getDeleted()), "服务类型不存在！");
        serviceTypeMapper.logicDeleteById(id);
    }

    @Override
    public ZpMemberServiceType getTypeDetail(Integer id, Integer shId) {
        ZpMemberServiceType type = shId == null
                ? serviceTypeMapper.selectByPrimaryKey(id)
                : serviceTypeMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(type == null || Boolean.TRUE.equals(type.getDeleted()), "服务类型不存在！");
        return type;
    }

    @Override
    public Map<String, Object> getConsultList(Integer shId, Integer status, Integer page, Integer size, Integer serviceId,
                                              Integer type, String keyword, String startTime, String endTime) {
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (status != null) {
            criteria.andEqualTo("status", status);
        }
        if (serviceId != null) {
            criteria.andEqualTo("serviceId", serviceId);
        }
        // 按咨询记录创建时间筛选（与列表 create_time 排序一致）
        if (StringUtils.isNotBlank(startTime)) {
            Date start = DateUtil.parseDate(startTime.trim());
            if (start != null) {
                criteria.andGreaterThanOrEqualTo("createTime", DateUtil.beginOfDay(start));
            }
        }
        if (StringUtils.isNotBlank(endTime)) {
            Date end = DateUtil.parseDate(endTime.trim());
            if (end != null) {
                criteria.andLessThanOrEqualTo("createTime", DateUtil.endOfDay(end));
            }
        }

        // 服务标题搜索
        if (type != null && type == 0 && StringUtils.isNotBlank(keyword)) {
            // 关键字查询
            List<ZpMemberService> list = getServiceByKeyword(shId, keyword);
            if (list == null || list.isEmpty()) {
                return new HashMap<>(0);
            }
            List<Integer> serviceIds = list.stream().map(ZpMemberService::getId).collect(Collectors.toList());
            criteria.andIn("serviceId", serviceIds);
        }

        // 主体名称搜索
        if (type != null && type != 0) {
            if (StringUtils.isNotBlank(keyword)) {
                SubjectSearchHandler handler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.getInstance(type));
                List<Long> subjectIds = handler.getSubjectIdsByKeyword(shId, keyword);
                if (subjectIds == null || subjectIds.isEmpty()) {
                    return new HashMap<>(0);
                }

                criteria.andIn("subjectId", subjectIds);
            }

            criteria.andEqualTo("subjectType", type);
        }

        //按创建时间排序
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<ZpMemberConsult> consults = memberConsultMapper.selectByExample(example);
        if (consults.isEmpty()) {
            return null;
        }
        setServiceType(consults);

        // 设置咨询列表 的来源主体信息
        setOriginSubjectInfo(shId, consults);

        fillReceptionCompanyInfo(shId, consults);

        MemberUserService.disposeJobName(shId, consults);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(consults).getTotal()));
        map.put("list", consults);
        return map;
    }

    private List<ZpMemberService> getServiceByKeyword(Integer shId, String keyword) {
        ZPExample example = new ZPExample(ZpMemberService.class);
        example.and()
                .andEqualTo("shId", shId)
                .andLike("serviceTitle", "%" + keyword + "%")
                .andEqualTo("deleted", 0);
        return memberServiceMapper.selectByExample(example);
    }

    /**
     * 设置咨询列表 的来源主体信息
     *
     * @param shId     商会id
     * @param consults 咨询列表
     */
    private void setOriginSubjectInfo(Integer shId, List<ZpMemberConsult> consults) {
        if (consults == null || consults.isEmpty()) {
            return;
        }

        // 获取所有的查询枚举类型
        List<Integer> typeList = SubjectSearchEnum.getSearchTypeList();
        // 根据类型分组
        Map<Integer, List<ZpMemberConsult>> subjectTypeGroup = consults.stream()
                .filter(e -> e.getSubjectId() != null && typeList.contains(e.getSubjectType()))
                .collect(Collectors.groupingBy(ZpMemberConsult::getSubjectType));
        if (subjectTypeGroup.isEmpty()) {
            return;
        }

        // 类型映射 咨询idmapSubject
        Map<Integer, Map<Long, AbstractSubject>> typeMapConsultSubjectMap = new HashMap<>();
        // 根据每种类型查询对应主体制作映射
        for (Map.Entry<Integer, List<ZpMemberConsult>> eachMap : subjectTypeGroup.entrySet()) {
            Integer subjectType = eachMap.getKey();
            List<ZpMemberConsult> consultList = eachMap.getValue();
            List<Long> subjectIds = consultList.stream().map(ZpMemberConsult::getSubjectId)
                    .collect(Collectors.toList());

            SubjectSearchHandler handler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.getInstance(subjectType));
            Map<Long, AbstractSubject> subjectIdMapSubject = handler.getSubjectMap(shId, subjectIds);

            Map<Long, AbstractSubject> consultIdMapSubject = new HashMap<>();
            for (ZpMemberConsult eachConsult : consultList) {
                Long consultId = eachConsult.getId();
                AbstractSubject subject = subjectIdMapSubject.get(eachConsult.getSubjectId());
                if (subject == null) {
                    continue;
                }
                consultIdMapSubject.put(consultId, subject);
            }

            if (!consultIdMapSubject.isEmpty()) {
                typeMapConsultSubjectMap.put(subjectType, consultIdMapSubject);
            }
        }

        // 映射来源主体为空
        if (typeMapConsultSubjectMap.isEmpty()) {
            return;
        }

        // 给每个咨询设置上主体信息
        for (ZpMemberConsult eachConsult : consults) {
            Integer subjectType = eachConsult.getSubjectType();
            // 正常的服务窗口提交 或者 对应的主体id 未空则跳过
            if (Objects.equals(subjectType, 0) || eachConsult.getSubjectId() == null) {
                continue;
            }
            // 先根据分类找对应的 映射
            Map<Long, AbstractSubject> consultIdMapSubject = typeMapConsultSubjectMap
                    .getOrDefault(subjectType, null);
            if (consultIdMapSubject == null) {
                continue;
            }
            // 根据咨询id 获取对应的来源实体
            AbstractSubject subject = consultIdMapSubject.getOrDefault(eachConsult.getId(), null);
            if (subject == null) {
                continue;
            }

            eachConsult.setOrigin(subject.getSubjectName());
        }
    }

    /**
     * 回复咨询
     * @param id 咨询记录id
     * @param reply 回复内容
     * @param answerPics 携带的图片地址集合
     */
    @Override
    @DataSource(DataSourceType.WRITE)
    public void reply(Long id, String reply, Long replyUserId, List<String> answerPics) {
        reply(id, reply, replyUserId, answerPics, null);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void reply(Long id, String reply, Long replyUserId, List<String> answerPics, Integer shId) {
        ZpMemberConsult consult = shId == null
                ? memberConsultMapper.selectByPrimaryKey(id)
                : memberConsultMapper.selectByPrimaryKeyWithTenant(id, shId);
        checkConsultExists(consult);

        //获取服务窗口详情
        ZpMemberService memberService = memberServiceMapper.selectByPrimaryKey(consult.getServiceId());
        AssertUtils.error(memberService==null, "服务窗口不存在，请确认提交信息是否正确！");
        checkReplyPermission(consult, memberService, replyUserId);

        //判断最新一条记录 是否需要回复
        List<QuestionAndAnswerBo> questionAndAnswerBoList = consult.getQuestionAndAnswerList();
        AssertUtils.error(CollUtil.isEmpty(questionAndAnswerBoList), "该咨询记录不存在，请确认信息是否正确！");

        // 只在那条记录的回复为空时 才设置该属性
        if (StringUtils.isBlank(consult.getAnswer())) {
            consult.setAnswer(reply);
        }
        consult.setStatus(1);
        Date now = new Date();
        consult.setReplyTime(now);
        consult.setUpdateTime(now);
        consult.setViewed(false);

        //获取回复人姓名 单位会员接待设置为单位名称
        String userName = null;
        if(replyUserId != null){
            XhyUser replyUser = userService.getById(replyUserId);
            if(memberService.getReceptionistType() == 3){
                userName = replyUser.getCompanyName();
            }else{
                userName = replyUser.getUsername();
            }
        }

        //4.8版本后变化 为支持多条连续提问/回复 回复和问题分开 各作一条QuestionAndAnswer记录
        QuestionAndAnswerBo theQuestionAndAnswerBo = new QuestionAndAnswerBo();
        theQuestionAndAnswerBo.setAnswer(reply);
        theQuestionAndAnswerBo.setReplyTime(now);
        theQuestionAndAnswerBo.setReplyUserId(replyUserId);
        theQuestionAndAnswerBo.setReplyUserName(userName);
        theQuestionAndAnswerBo.setPics(answerPics);
        questionAndAnswerBoList.add(theQuestionAndAnswerBo);

        consult.setQuestionAndAnswerList(questionAndAnswerBoList);

        updateExistingConsult(consult);

        //发送消息通知
        String messageLink = shortLinkService.getDefaultLink(consult.getShId());
        subscribeTemplateService.push(consult.getShId(), consult.getUserId(), consult.getId(),
                SystemMessageTypeEnum.MEMBER_CONSULT_NOTICE, VarReplaceBo.builder().link(messageLink).build(), null);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public int changeConsultStatus(Integer shId, List<Long> ids, Integer status) {
        AssertUtils.error(shId == null || shId <= 0, "请选择有效的协会！");
        AssertUtils.error(!Objects.equals(status, 0) && !Objects.equals(status, 1), "仅支持标为待处理或已处理！");
        AssertUtils.error(CollUtil.isEmpty(ids) || ids.size() > 100, "请选择1至100条咨询！");
        AssertUtils.error(ids.stream().anyMatch(id -> id == null || id <= 0), "咨询记录ID无效！");
        List<Long> consultIds = ids.stream().distinct().sorted().collect(Collectors.toList());

        // 锁定本批记录后统一校验，避免并发操作导致部分变更；仅标记状态，不产生回复和通知。
        List<ZpMemberConsult> consults = memberConsultMapper.selectForStatusChange(shId, consultIds);
        AssertUtils.error(consults.size() != consultIds.size(), "咨询记录不存在或不属于当前协会，请刷新后重试！");
        List<Long> changedIds = new ArrayList<>();
        List<Integer> allowedStatuses = Objects.equals(status, 1) ? Arrays.asList(0, 1, 2) : Arrays.asList(0, 1);
        for (ZpMemberConsult consult : consults) {
            AssertUtils.error(!allowedStatuses.contains(consult.getStatus()), "当前咨询状态不支持此操作，请刷新后重试！");
            if (Objects.equals(consult.getStatus(), status)) {
                continue;
            }
            changedIds.add(consult.getId());
        }
        if (changedIds.isEmpty()) {
            return 0;
        }
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andIn("status", allowedStatuses).andNotEqualTo("status", status).andIn("id", changedIds);
        ZpMemberConsult update = new ZpMemberConsult();
        update.setStatus(status);
        update.setUpdateTime(new Date());
        int count = memberConsultMapper.updateByExampleSelective(update, example);
        AssertUtils.error(count != changedIds.size(), "咨询状态已变化，请刷新后重试！");
        return count;
    }

    private void checkConsultExists(ZpMemberConsult consult) {
        AssertUtils.error(consult == null || Boolean.TRUE.equals(consult.getDeleted()), "咨询记录不存在！");
    }

    private void updateExistingConsult(ZpMemberConsult consult) {
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        example.or().andEqualTo("id", consult.getId()).andEqualTo("shId", consult.getShId())
                .andEqualTo("deleted", false);
        int count = memberConsultMapper.updateByExampleSelective(consult, example);
        AssertUtils.error(count != 1, "咨询记录已变化，请刷新后重试！");
    }

    private void checkReplyPermission(ZpMemberConsult consult, ZpMemberService memberService, Long replyUserId) {
        if (replyUserId == null || memberService.getReceptionistType() == null) {
            return;
        }
        Integer receptionistType = memberService.getReceptionistType();
        if (Objects.equals(receptionistType, 1) || Objects.equals(receptionistType, 4)) {
            AssertUtils.error(!Objects.equals(consult.getReceiverId(), replyUserId), "当前咨询已不归您处理！");
            return;
        }
        if (Objects.equals(receptionistType, 2)) {
            List<Long> groupReceiverIds = memberProcessGroupReadSpi.findGroupUserSubjectIds(consult.getShId(), consult.getReceiverId());
            AssertUtils.error(CollUtil.isEmpty(groupReceiverIds) || !groupReceiverIds.contains(replyUserId), "当前咨询已不归您处理！");
            return;
        }
        if (Objects.equals(receptionistType, 3)) {
            List<Long> companyContactUser = MemberUserService.getCompanyContactUser(consult.getShId(), consult.getReceiverId());
            AssertUtils.error(CollUtil.isEmpty(companyContactUser) || !companyContactUser.contains(replyUserId), "当前咨询已不归您处理！");
        }
    }

    @Override
    public List<UserManageVo> getReceptionCompanyList(Integer shId, Long consultId) {
        ZpMemberConsult consult = memberConsultMapper.selectByPrimaryKey(consultId);
        AssertUtils.error(consult == null || consult.getDeleted(), "咨询记录不存在！");

        ZpMemberService memberService = memberServiceMapper.selectByPrimaryKey(consult.getServiceId());
        AssertUtils.error(memberService == null, "服务窗口不存在，请确认提交信息是否正确！");
        AssertUtils.error(!Objects.equals(memberService.getReceptionistType(), 3), "当前咨询不支持更换接待单位！");

        Map<String, Object> companyListMap = memberUserService.getCompanyList(shId, null, null, 1, 0, null);
        List<UserManageVo> companyList = (List<UserManageVo>) companyListMap.getOrDefault("list", Collections.emptyList());
        if (CollUtil.isEmpty(companyList)) {
            return Collections.emptyList();
        }
        List<Long> companyIds = companyList.stream()
                .map(UserManageVo::getCompanyId)
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(companyIds)) {
            return Collections.emptyList();
        }
        Map<Long, XhyUser> receptionInfoMap = userQueryService.getReceptionInfoByCompanyIds(shId, companyIds);
        Map<Long, List<XhyMember>> memberMap = memberQueryService.getByCompanyIds(shId, companyIds);
        return companyList.stream()
                .filter(item -> item.getCompanyId() != null && item.getCompanyId() > 0)
                .filter(item -> receptionInfoMap.containsKey(item.getCompanyId())
                        || CollUtil.isNotEmpty(memberMap.get(item.getCompanyId())))
                .sorted(Comparator.comparing(UserManageVo::getCompanyName, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpMemberConsult changeReceptionCompany(Integer shId, Long consultId, Long targetCompanyId) {
        ZpMemberConsult consult = memberConsultMapper.selectByPrimaryKey(consultId);
        checkConsultExists(consult);
        AssertUtils.error(!Objects.equals(consult.getShId(), shId), "咨询记录不属于当前协会！");

        ZpMemberService memberService = memberServiceMapper.selectByPrimaryKey(consult.getServiceId());
        AssertUtils.error(memberService == null, "服务窗口不存在，请确认提交信息是否正确！");
        AssertUtils.error(!Objects.equals(memberService.getReceptionistType(), 3), "当前咨询不支持更换接待单位！");

        XhyCompany targetCompany = companyService.findById(targetCompanyId, false);
        AssertUtils.error(targetCompany == null || !Objects.equals(targetCompany.getShId(), shId), "目标接待单位不存在！");

        consult.setReceiverId(targetCompanyId);
        consult.setStatus(2);
        consult.setUpdateTime(new Date());
        updateExistingConsult(consult);

        sendSms(consult, memberService.getReceptionistType());

        ZpMemberConsult latestConsult = memberConsultMapper.selectByPrimaryKey(consultId);
        fillConsultInfo(latestConsult, memberService, serviceTypeMapper.selectByPrimaryKey(memberService.getServiceType()));
        return latestConsult;
    }


    private void initConsultQuestionAndAnswer(ZpMemberConsult consult) {
        if (consult == null) {
            return;
        }
        // 往列表追加首次提问
        List<QuestionAndAnswerBo> newQuestionAndAnswerBoList = new ArrayList<>();
        QuestionAndAnswerBo newQuestionAndAnswerBo = new QuestionAndAnswerBo();
        newQuestionAndAnswerBo.setQuestion(consult.getQuestion());
        newQuestionAndAnswerBo.setQuestionTime(new Date());
        newQuestionAndAnswerBo.setPics(consult.getPics());

        newQuestionAndAnswerBoList.add(newQuestionAndAnswerBo);
        consult.setQuestionAndAnswerList(newQuestionAndAnswerBoList);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void continueConsult(Long id, String question, List<String> pics) {
        ZpMemberConsult consult = memberConsultMapper.selectByPrimaryKey(id);
        checkConsultExists(consult);

        //获取服务窗口信息
        ZpMemberService memberService = memberServiceMapper.selectByPrimaryKey(consult.getServiceId());
        checkSubmitAllowed(memberService, consult.getShId());

        Date now = new Date();
        // 设置咨询处理状态为 待处理
        consult.setStatus(0);
        // 新的问题 是否查看回复为false
        consult.setViewed(false);
        //设置回复时间，用于排序
        consult.setReplyTime(now);

        // 往问题和回复列表上添加一个提问
        List<QuestionAndAnswerBo> questionAndAnswerBoList = consult.getQuestionAndAnswerList();
        if (questionAndAnswerBoList != null && !questionAndAnswerBoList.isEmpty()) {
            QuestionAndAnswerBo newQuestionAndAnswerBo = new QuestionAndAnswerBo();
            newQuestionAndAnswerBo.setQuestion(question);
            newQuestionAndAnswerBo.setQuestionTime(now);
            newQuestionAndAnswerBo.setPics(pics);

            questionAndAnswerBoList.add(newQuestionAndAnswerBo);
            consult.setQuestionAndAnswerList(questionAndAnswerBoList);
        }

        updateExistingConsult(consult);

        sendSms(consult, memberService.getReceptionistType());
    }

    private void sendSms(ZpMemberConsult consult, Integer receptionistType) {
        //管理员或者挂载主体，此时receiverId 就是userId
        if (receptionistType == 1 || receptionistType == 4) {
            subscribeTemplateService.push(consult.getShId(), consult.getReceiverId(), consult.getId(), SystemMessageTypeEnum.MEMBER_SERVICE_NOTICE, null, null);
        }
        //单位会员，此时receiverId 为companyId，查找单位的联络人
        if (receptionistType == 3) {
            List<Long> companyContactUser = MemberUserService.getCompanyContactUser(consult.getShId(), consult.getReceiverId());
            for (Long receiverId : companyContactUser) {
                if(receiverId.equals(consult.getReceiverId())){
                    continue;
                }
                subscribeTemplateService.push(consult.getShId(), receiverId, consult.getId(), SystemMessageTypeEnum.MEMBER_SERVICE_NOTICE, null, null);
            }
        }
        //处理用户组
        if(receptionistType == 2){
            List<Long> groupReceiverIds = memberProcessGroupReadSpi.findGroupUserSubjectIds(consult.getShId(), consult.getReceiverId());
            for (Long receiverId : groupReceiverIds) {
                if(receiverId.equals(consult.getReceiverId())){
                    continue;
                }
                subscribeTemplateService.push(consult.getShId(), receiverId, consult.getId(), SystemMessageTypeEnum.MEMBER_SERVICE_NOTICE, null, null);
            }
        }
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void updateConsult(ZpMemberConsult consult) {
        ZpMemberConsult existing = memberConsultMapper.selectByPrimaryKey(consult.getId());
        checkConsultExists(existing);
        AssertUtils.error(consult.getServiceId() != null && !Objects.equals(consult.getServiceId(), existing.getServiceId()),
                "不能更换咨询记录所属的服务窗口！");
        AssertUtils.error(consult.getShId() != null && !Objects.equals(consult.getShId(), existing.getShId()),
                "咨询记录不属于当前协会！");
        checkSubmitAllowed(memberServiceMapper.selectByPrimaryKey(existing.getServiceId()), existing.getShId());
        consult.setShId(existing.getShId());
        consult.setUpdateTime(new Date());
        updateExistingConsult(consult);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void updateConsultStatus(Long consultId, Integer status) {
        ZpMemberConsult existing = memberConsultMapper.selectByPrimaryKey(consultId);
        // 阅读历史通知不能覆盖管理员手动标记的已处理状态。
        if (existing == null || Boolean.TRUE.equals(existing.getDeleted())
                || Objects.equals(existing.getStatus(), 1)) {
            return;
        }
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        example.or().andEqualTo("id", consultId).andEqualTo("shId", existing.getShId())
                .andEqualTo("deleted", false)
                .andEqualTo("status", existing.getStatus());
        ZpMemberConsult consult = new ZpMemberConsult();
        consult.setStatus(status);
        memberConsultMapper.updateByExampleSelective(consult, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConsult(Integer shId, Long id, Long requestUser) {
        ZpMemberConsult memberConsult = memberConsultMapper.selectByPrimaryKey(id);
        if (memberConsult == null) {
            throw new ValidateException("未找到咨询记录！");
        }
        if (!requestUser.equals(memberConsult.getUserId())) {
            throw new ValidateException("无操作权限！");
        }
        memberConsultMapper.logicDeleteById(id);
        ZpMemberService memberService = memberServiceMapper.selectByPrimaryKey(memberConsult.getServiceId());
        //删除对应的问卷答案
        formService.deleteAnswer(memberService.getFormId(), id);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<ZpMemberConsult> getConsultByUserId(Long userId, Integer page, Integer size, String minaVersion) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("userId", userId);
        example.setOrderByClause("reply_time desc, create_time desc");
        List<ZpMemberConsult> consults = memberConsultMapper.selectByExample(example);
        if (consults.isEmpty()) {
            return null;
        }
        setServiceType(consults);
        updateViewStatus(userId);
        //兼容4.8.0前旧版小程序
        if(StrUtil.isNotBlank(minaVersion) && VersionComparator.INSTANCE.compare(minaVersion, "4.8.0") < 0){
            compatibleWithAnswer(consults);
        }
        return consults;
    }

    /**
     * 兼容旧版本 问题答案一对一的数据结构
     * @param consults
     */
    private void compatibleWithAnswer(List<ZpMemberConsult> consults){
        for (ZpMemberConsult consult : consults) {
            List<QuestionAndAnswerBo> questionAndAnswerList = consult.getQuestionAndAnswerList();
            if(CollUtil.isEmpty(questionAndAnswerList)){
                continue;
            }
            List<QuestionAndAnswerBo> compatibleList = new ArrayList<>();
            for(int i = 0; i < questionAndAnswerList.size(); i++){
                QuestionAndAnswerBo questionAndAnswerBo = questionAndAnswerList.get(i);
                //发现问题项 向后找一个与之匹配的答案
                if(questionAndAnswerBo.getQuestion() != null
                        && questionAndAnswerList.size() > i+1
                        && questionAndAnswerList.get(i+1).getAnswer() != null){
                    QuestionAndAnswerBo answerBo = questionAndAnswerList.get(i + 1);
                    questionAndAnswerBo.setAnswer(answerBo.getAnswer());
                    questionAndAnswerBo.setReplyTime(answerBo.getReplyTime());
                    questionAndAnswerBo.setReplyUserId(answerBo.getReplyUserId());
                    questionAndAnswerBo.setReplyUserName(answerBo.getReplyUserName());
                    i++;
                }
                compatibleList.add(questionAndAnswerBo);
            }
            consult.setQuestionAndAnswerList(compatibleList);
        }
    }

    private void updateViewStatus(Long userId) {
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("userId", userId)
                .andEqualTo("viewed", false);
        ZpMemberConsult consult = new ZpMemberConsult();
        consult.setViewed(true);
        memberConsultMapper.updateByExampleSelective(consult, example);
    }

    private void setServiceType(List<ZpMemberConsult> consults) {
        List<Integer> serviceIds = consults.stream().map(ZpMemberConsult::getServiceId).collect(Collectors.toList());
        //会员服务信息
        Map<Integer, ZpMemberService> serviceMap = getServiceByIds(serviceIds);

        List<Integer> typeIds = serviceMap.values().stream().map(ZpMemberService::getServiceType).collect(Collectors.toList());
        //服务类型信息
        Map<Integer, ZpMemberServiceType> typeMap = getTypeByIds(typeIds);
        //咨询带表单的id
        consults.forEach(e -> {
            ZpMemberService service = serviceMap.get(e.getServiceId());
            ZpMemberServiceType serviceType = typeMap.get(service.getServiceType());
            fillConsultInfo(e, service, serviceType);
        });
    }

    private void fillReceptionCompanyInfo(Integer shId, List<ZpMemberConsult> consults) {
        if (CollUtil.isEmpty(consults)) {
            return;
        }
        List<Long> companyIds = consults.stream()
                .filter(e -> Objects.equals(e.getReceptionistType(), 3))
                .map(ZpMemberConsult::getReceiverId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(companyIds)) {
            return;
        }

        Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
        Map<Long, XhyUser> receptionInfoMap = userQueryService.getReceptionInfoByCompanyIds(shId, companyIds);
        consults.forEach(consult -> {
            if (!Objects.equals(consult.getReceptionistType(), 3)) {
                return;
            }
            Long companyId = consult.getReceiverId();
            consult.setCompanyId(companyId);
            XhyCompany company = companyMap.get(companyId);
            if (company != null) {
                consult.setCompanyName(company.getCompanyName());
            }
            XhyUser receptionUser = receptionInfoMap.get(companyId);
            if (receptionUser != null) {
                consult.setReceptionUserId(receptionUser.getId());
                consult.setReceptionUserName(receptionUser.getUsername());
            }
        });
    }

    private String getReceptionist(ZpMemberService service, ZpMemberConsult consult) {
        String defaultName = "接待人";
        //管理员或者挂载主体，此时receiverId 就是userId
        if (service.getReceptionistType() == 1 || service.getReceptionistType() == 4) {
            XhyUser user = userService.getById(consult.getReceiverId());
            return user != null ? user.getUsername() : defaultName;
        }
        //单位会员，此时receiverId 为companyId，查找单位的联络人
        if (service.getReceptionistType() == 3) {
            XhyCompany company = companyService.findById(consult.getReceiverId(), false);
            return company != null ? company.getCompanyName() : defaultName;
        }
        //处理用户组
        if(service.getReceptionistType() == 2){
            String groupName = memberProcessGroupReadSpi.getGroupName(consult.getReceiverId());
            return groupName != null ? groupName : defaultName;
        }
        return defaultName;
    }

    @Override
    public void scoreConsult(Long id, Integer score) {
        ZpMemberConsult consult = new ZpMemberConsult();
        consult.setScore(score.byteValue());
        consult.setUpdateTime(new Date());
        consult.setId(id);
        memberConsultMapper.updateByPrimaryKeySelective(consult);
    }

    @Override
    public void createType(ZpMemberServiceType type) {
        ZpMemberServiceType exist = getTypeByName(type.getShId(), type.getName(), type.getType());
        if (exist != null) {
            throw new ValidateException("服务名称已存在！");
        }
        Date now = new Date();
        type.setCreateTime(now);
        type.setUpdateTime(now);
        serviceTypeMapper.insertSelective(type);
    }

    @Override
    public void updateType(ZpMemberServiceType type) {
        ZpMemberServiceType oldType = type.getShId() == null
                ? serviceTypeMapper.selectByPrimaryKey(type.getId())
                : serviceTypeMapper.selectByPrimaryKeyWithTenant(type.getId(), type.getShId());
        AssertUtils.error(oldType == null || Boolean.TRUE.equals(oldType.getDeleted()), "服务类型不存在！");
        type.setShId(oldType.getShId());
        if (StringUtils.isNotBlank(type.getName())) {
            ZpMemberServiceType exist = getTypeByName(type.getShId(), type.getName(), type.getType());
            if (exist != null && !exist.getId().equals(type.getId())) {
                throw new ValidateException("服务名称已存在！");
            }
        }
        type.setUpdateTime(new Date());
        serviceTypeMapper.updateByPrimaryKeySelective(type);
    }

    @Override
    public Boolean hasUnViewedConsult(Long userId) {
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0).andEqualTo("viewed", false);
        return memberConsultMapper.selectByExampleLimitOne(example) != null;
    }

    @Override
    public int getUnProcessedCount(Integer shId) {
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        example.or().andEqualTo("shId", shId).andEqualTo("status", 0).andEqualTo("deleted", 0);

        return memberConsultMapper.selectCountByExample(example);
    }

    /**
     * 获取咨询信息详情
     * @param id 咨询id
     * @return
     */
    @Override
    public ZpMemberService getServiceDetail(Integer id) {
        return getServiceDetail(id, null);
    }

    @Override
    public ZpMemberService getServiceDetail(Integer id, Integer shId) {
        //获取服务对象
        ZpMemberService service = shId == null
                ? memberServiceMapper.selectByPrimaryKey(id)
                : memberServiceMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(service == null || Boolean.TRUE.equals(service.getDeleted()), "服务窗口不存在！");
        fillSubmitTimeInfo(service, LocalDateTime.now(SUBMIT_TIME_ZONE));
        //判断是否存在提交按钮名称
        if(StringUtils.isBlank(service.getSubmitName())){
            service.setSubmitName(Constants.DEFAULT_SUBMIT_NAME);
        }
        service.setContent(service.articleContent());
        //获取服务类型名称；类型也必须限定在服务所属租户内，避免脏数据带出其它协会配置
        Integer serviceType = service.getServiceType();
        ZpMemberServiceType type = serviceTypeMapper.selectByPrimaryKeyWithTenant(serviceType, service.getShId());
        AssertUtils.error(type == null || Boolean.TRUE.equals(type.getDeleted()), "服务类型不存在！");
        service.setServiceName(type.getName());

        //前端根据是否有题目来判断是否需要跳转
        List<XhyFormField> questions = formService.getFields(service.getShId(), service.getFormId(),  true);
        if (questions != null && !questions.isEmpty()) {
            //兼容老的小程序判断，新的用hasQuestion来判断
            service.setQuestionList(questions);
            service.setHasQuestion(true);
        }

        //获取精选问答
        List<MemberConsultDto> qualityConsults = getQuality(service.getId());
        service.setQualityConsults(qualityConsults);

        //构造用户组信息
        buildGroupUserInfo(service.getShId(), Collections.singletonList(service));

        return service;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpMemberConsult createConsultNew(ZpMemberConsult consult) {
        if (consult.getUserId() == null || consult.getUserId() == 0) {
            throw new ValidateException("请先登录系统！");
        }
        XhyUser user = MemberUserService.getByIdWithMemberInfo(consult.getUserId());
        if (user == null) {
            throw new ValidateException("用户不存在！");
        }

        //获取服务窗口信息
        ZpMemberService memberService = memberServiceMapper.selectByPrimaryKey(consult.getServiceId());
        checkSubmitAllowed(memberService, consult.getShId());

        if (memberService.getReceptionistType() == 1) {
            consult.setReceiverId(memberService.getAdminId());
        }else if (memberService.getReceptionistType() == 2) {
            consult.setReceiverId(memberService.getReceptionistGroupId());
        }
        if (consult.getReceiverId() == null || consult.getReceiverId() <= 0) {
            throw new ValidateException("未找到接待人信息，请联系秘书处或系统管理员！");
        }

        if (Objects.equals(consult.getReceiverId(), consult.getUserId())) {
            throw new ValidateException("不支持自我咨询！");
        }


        initConsultQuestionAndAnswer(consult);

        consult.setUsername(StrUtil.isNotBlank(user.getUsername()) ? user.getUsername() :
                StrUtil.isNotBlank(consult.getUsername()) ? consult.getUsername() : "匿名");
        consult.setMobile(user.getMobile());
        consult.setJobName(user.getJobName());
        consult.setId(SequenceUtils.getLongSequence());
        consult.setFormId(memberService.getFormId());
        consult.setUserId(user.getId());
        consult.setReplyTime(new Date());
        Date now = new Date();
        consult.setCreateTime(now);
        consult.setUpdateTime(now);
        //单位会员接待 状态更新为待接收 接收人查看后状态变为待处理
        consult.setStatus(memberService.getReceptionistType() == 3 ? 2 : 0);
        memberConsultMapper.insertSelective(consult);

        sendSms(consult, memberService.getReceptionistType());

        return consult;
    }

    @Override
    public ZpMemberConsult getConsultDetail(Long id, Long requestUserId) {
        return getConsultDetail(id, requestUserId, null);
    }

    @Override
    public ZpMemberConsult getConsultDetail(Long id, Long requestUserId, Integer shId) {
        ZpMemberConsult consult = shId == null
                ? memberConsultMapper.selectByPrimaryKey(id)
                : memberConsultMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(consult == null || Boolean.TRUE.equals(consult.getDeleted()), "咨询记录不存在！");
        ZpMemberService service = memberServiceMapper.selectByPrimaryKeyWithTenant(consult.getServiceId(), consult.getShId());
        AssertUtils.error(service == null, "服务窗口不存在，请确认提交信息是否正确！");
        checkConsultDetailPermission(consult, service, requestUserId);
        ZpMemberServiceType serviceType = serviceTypeMapper.selectByPrimaryKeyWithTenant(service.getServiceType(), service.getShId());
        AssertUtils.error(serviceType == null || Boolean.TRUE.equals(serviceType.getDeleted()), "服务类型不存在！");
        fillConsultInfo(consult, service, serviceType);
        XhyUser user = userService.getById(consult.getUserId());
        if (user != null) {
            consult.setUsername(user.getUsername());
            consult.setOwnAvatar(user.getOwnAvatar());
        }
        return consult;
    }

    private void checkConsultDetailPermission(ZpMemberConsult consult, ZpMemberService memberService, Long requestUserId) {
        if (requestUserId == null || Objects.equals(consult.getUserId(), requestUserId)) {
            return;
        }
        checkReplyPermission(consult, memberService, requestUserId);
    }

    private void fillConsultInfo(ZpMemberConsult consult, ZpMemberService service, ZpMemberServiceType serviceType) {
        fillSubmitTimeInfo(service, LocalDateTime.now(SUBMIT_TIME_ZONE));
        consult.setSubmitAllowed(service.getSubmitAllowed());
        consult.setSubmitTimeText(service.getSubmitTimeText());
        consult.setSubmitUnavailableReason(service.getSubmitUnavailableReason());
        consult.setServiceLogo(service.getServiceLogo());
        consult.setServiceName(serviceType.getName());
        consult.setReceptionistType(service.getReceptionistType());
        consult.setReceptionist(getReceptionist(service, consult));
        consult.setReceptionistMobile(service.getMobile());
        consult.setFormId(service.getFormId());
        consult.setServiceTitle(service.getServiceTitle());
        consult.setAllowMultiple(service.getAllowMultiple());
        if (service.getFormId() > 0) {
            //判断服务窗口是否有问卷表单
            List<XhyFormField> fields = formService.getFields(service.getShId(), service.getFormId(), false);
            consult.setHasForm(!fields.isEmpty());
            consult.setQuestionnaireId(service.getFormId());
        } else {
            consult.setHasForm(false);
        }
        if (Objects.equals(service.getReceptionistType(), 3)) {
            consult.setCompanyId(consult.getReceiverId());
            XhyCompany company = companyService.findById(consult.getReceiverId(), false);
            if (company != null) {
                consult.setCompanyName(company.getCompanyName());
            }
            Map<Long, XhyUser> receptionInfoMap = userQueryService.getReceptionInfoByCompanyIds(consult.getShId(), Collections.singletonList(consult.getReceiverId()));
            XhyUser receptionUser = receptionInfoMap.get(consult.getReceiverId());
            if (receptionUser != null) {
                consult.setReceptionUserId(receptionUser.getId());
                consult.setReceptionUserName(receptionUser.getUsername());
            }
        }
    }

    private ZpMemberServiceType getTypeByName(Integer shId, String name, Integer type) {
        type = type == null ? 1 : type;
        ZPExample example = new ZPExample(ZpMemberServiceType.class);
        example.or().andEqualTo("shId", shId).andEqualTo("name", name)
                .andEqualTo("type", type)
                .andEqualTo("deleted", 0);

        return serviceTypeMapper.selectByExampleLimitOne(example);
    }

    private Map<Integer, ZpMemberService> getServiceByIds(List<Integer> serviceIds) {
        ZPExample example = new ZPExample(ZpMemberService.class);
        example.or().andIn("id", serviceIds);
        List<ZpMemberService> services = memberServiceMapper.selectByExample(example);
        return services.stream().collect(Collectors.toMap(ZpMemberService::getId, e -> e));
    }

    private Map<Integer, ZpMemberServiceType> getTypeByIds(List<Integer> typeIds) {
        ZPExample example = new ZPExample(ZpMemberServiceType.class);
        example.or().andIn("id", typeIds);
        List<ZpMemberServiceType> types = serviceTypeMapper.selectByExample(example);
        return types.stream().collect(Collectors.toMap(ZpMemberServiceType::getId, e -> e));
    }

    private List<ZpMemberServiceType> getTypesByShId(Integer shId, Integer type, Boolean publishStatus) {
        ZPExample example = new ZPExample(ZpMemberServiceType.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("type", type)
                .andEqualTo("deleted", 0);
        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus);
        }
        return serviceTypeMapper.selectByExample(example);
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        ZPExample example = new ZPExample(ZpMemberService.class);
        example.or().andIn("id", ids);
        List<ZpMemberService> services = memberServiceMapper.selectByExample(example);
        return services.stream().collect(Collectors.toMap(e -> e.getId().toString(), ZpMemberService::getServiceTitle));
    }

    @Override
    public void setQuality(Long consultId, Boolean isQuality, Integer shId) {
        ZpMemberConsult existing = shId == null
                ? memberConsultMapper.selectByPrimaryKey(consultId)
                : memberConsultMapper.selectByPrimaryKeyWithTenant(consultId, shId);
        AssertUtils.error(existing == null || Boolean.TRUE.equals(existing.getDeleted()), "咨询记录不存在！");
        if (Boolean.TRUE.equals(isQuality)) {
            AssertUtils.error(existing.getLastReply() == null && StrUtil.isBlank(existing.getAnswer()),
                    "暂无回复内容，不能设为精选问答！");
        }
        ZpMemberConsult consult = new ZpMemberConsult();
        consult.setId(consultId);
        consult.setIsQuality(isQuality);
        consult.setUpdateTime(new Date());
        memberConsultMapper.updateByPrimaryKeySelective(consult);
    }

    /**
     * 获取精选问答
     * @param serviceId 咨询服务id
     */
    @Override
    public List<MemberConsultDto> getQuality(Integer serviceId){
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        example.or().andEqualTo("serviceId",serviceId)
                    .andEqualTo("deleted", false)
                    .andEqualTo("isQuality", true);
        return memberConsultMapper.selectByExample(example).stream()
                .map(e -> MemberConsultDto.builder()
                        .id(e.getId())
                        .shId(e.getShId())
                        .serviceId(e.getServiceId())
                        .question(e.getQuestion())
                        .answer(e.getAnswer())
                        .questionAndAnswerList(e.getQuestionAndAnswerList())
                        .score(e.getScore())
                        .subjectType(e.getSubjectType())
                        .createTime(e.getCreateTime())
                        .replyTime(e.getReplyTime())
                        .isQuality(e.getIsQuality())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public String exportFormAnswer(Integer shId, Integer serviceId, String startTime, String endTime) {
        ZpMemberService memberService = memberServiceMapper.selectByPrimaryKey(serviceId);
        if (memberService == null || memberService.getFormId() == null) {
            throw new ValidateException("未找到表单信息，无法下载");
        }
        List<ZpMemberConsult> consultList = getConsultListByServiceId(shId, serviceId, startTime, endTime);
        if (consultList.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }

        // 设置咨询列表 的来源主体信息
        setOriginSubjectInfo(shId, consultList);
        Map<Long, String> orginMap = consultList.stream().filter(e -> StringUtils.isNotBlank(e.getOrigin()))
                .collect(Collectors.toMap(ZpMemberConsult::getId, ZpMemberConsult::getOrigin));

        //单位会员接待的接待人名称存的单位名称 需要重新查询接待人姓名
        Map<Long, XhyUser> userMap = Collections.emptyMap();
        if(memberService.getReceptionistType() == 3){
            List<Long> userIds = consultList.stream().filter(e -> CollUtil.isNotEmpty(e.getQuestionAndAnswerList()))
                    .flatMap(e -> e.getQuestionAndAnswerList().stream())
                    .map(QuestionAndAnswerBo::getReplyUserId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            userMap = MemberUserService.getByIds(userIds);
        }

        //构造导出数据（接待单位/接待人：有回复时沿用原逻辑；两列均为空时按服务窗口接待类型回填）
        List<String> customerHeaders = Stream.of("提交人", "提交时间", "来源", "接待单位名称", "接待人", "回复内容", "回复完成时间").collect(Collectors.toList());
        Map<Long, XhyUser> finalUserMap = userMap;
        Map<Long, String> companyReceptionistPersonCache = new HashMap<>();
        Map<Long, List<Object>> customerData = consultList.stream().collect(Collectors.toMap(ZpMemberConsult::getId,
                e -> {
                    String[] reception = exportReceptionUnitAndPersonForFormExport(shId, memberService, e, finalUserMap,
                            companyReceptionistPersonCache);
                    QuestionAndAnswerBo lastReply = e.getLastReply();
                    return Arrays.asList(
                            e.getUsername(),
                            DateUtil.formatDateTime(e.getCreateTime()),
                            orginMap.getOrDefault(e.getId(), memberService.getServiceTitle()),
                            reception[0],
                            reception[1],
                            lastReply == null ? "" : StrUtil.nullToDefault(lastReply.getAnswer(), ""),
                            lastReply == null ? "" : DateUtil.format(lastReply.getReplyTime(), DatePattern.NORM_DATETIME_PATTERN)
                    );
                }));

        FormExportDto formExportDto = FormExportDto.builder()
                .formId(memberService.getFormId())
                .recordIds(consultList.stream().map(ZpMemberConsult::getId).collect(Collectors.toList()))
                .needAttachments(false)
                .shId(shId)
                .customerHeaders(customerHeaders)
                .customerData(customerData)
                .exportTitle(memberService.getServiceTitle())
                .needCommitInfo(false)
                .build();
        return formService.exportExcel(formExportDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpMemberConsult consultCommit(ZpMemberConsult consult) {
        createConsultNew(consult);
        if (CollUtil.isNotEmpty(consult.getAnswers())) {
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setFormId(consult.getFormId());
            formAnswer.setRecordId(consult.getId());
            formAnswer.setAnswers(consult.getAnswers());
            formAnswer.setShId(consult.getShId());
            formService.saveAnswers(formAnswer, false);
        }
        return consult;
    }

    @Override
    public List<ZpMemberService> getWxServiceList(Integer shId, Integer typeId) {
        ZPExample example = new ZPExample(ZpMemberService.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("publishStatus", 1)
                .andNotEqualTo("receptionistType", 4)
                .andEqualTo("deleted", 0);
        if (typeId != null) {
            criteria.andEqualTo("serviceType", typeId);
        }
        example.setOrderByClause("sort_order");
        List<ZpMemberService> services = memberServiceMapper.selectByExample(example);
        if (services.isEmpty()) {
            return services;
        }

        setTypeInfo(services);
        //构造用户组信息
        buildGroupUserInfo(shId, services);

        return services;
    }

    private void setTypeInfo(List<ZpMemberService> services) {
        List<Integer> typeIds = services.stream().map(ZpMemberService::getServiceType).collect(Collectors.toList());
        Map<Integer, ZpMemberServiceType> typeMap = getTypeByIds(typeIds);
        LocalDateTime now = LocalDateTime.now(SUBMIT_TIME_ZONE);
        services.forEach(e -> {
            ZpMemberServiceType type = typeMap.getOrDefault(e.getServiceType(), new ZpMemberServiceType());
            e.setServiceName(type.getName());
            fillSubmitTimeInfo(e, now);
        });
    }

    private void normalizeSubmitTimeConfig(ZpMemberService service) {
        // 旧管理端未传新字段时保留原配置，显式选择unlimited才解除限制。
        if (service.getSubmitTimeConfig() != null) {
            service.setSubmitTimeConfig(JSON.toJSONString(MemberServiceSubmitTimeConfig.parse(service.getSubmitTimeConfig())));
        }
    }

    private void fillSubmitTimeInfo(ZpMemberService service, LocalDateTime now) {
        MemberServiceSubmitTimeConfig config = MemberServiceSubmitTimeConfig.parse(service.getSubmitTimeConfig());
        service.setSubmitTimeText(config.describe());
        String reason = "";
        if (Boolean.TRUE.equals(service.getDeleted())) {
            reason = "服务窗口不存在！";
        } else if (!Boolean.TRUE.equals(service.getPublishStatus())) {
            reason = "服务窗口已下线，暂不能提交咨询！";
        } else if (!config.allows(now)) {
            reason = "当前不在咨询提交时间内，请在开放时段提交！";
        }
        service.setSubmitAllowed(reason.isEmpty());
        service.setSubmitUnavailableReason(reason);
    }

    private void checkSubmitAllowed(ZpMemberService service, Integer shId) {
        AssertUtils.error(service == null || Boolean.TRUE.equals(service.getDeleted()), "服务窗口不存在，请检查提交信息！");
        AssertUtils.error(!Objects.equals(service.getShId(), shId), "服务窗口不属于当前协会！");
        // 提交和追问均重新读取规则，以服务器时间为准，避免页面停留跨过截止时间后仍可提交。
        fillSubmitTimeInfo(service, LocalDateTime.now(SUBMIT_TIME_ZONE));
        AssertUtils.error(!Boolean.TRUE.equals(service.getSubmitAllowed()), service.getSubmitUnavailableReason());
    }

    private List<ZpMemberConsult> getConsultListByServiceId(Integer shId, Integer serviceId,
                                                            String startTime, String endTime) {
        ZPExample example = new ZPExample(ZpMemberConsult.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("serviceId", serviceId)
                .andEqualTo("deleted", 0);
        // 按咨询记录创建时间筛选（与咨询列表一致）
        if (StringUtils.isNotBlank(startTime)) {
            Date start = DateUtil.parseDate(startTime.trim());
            if (start != null) {
                criteria.andGreaterThanOrEqualTo("createTime", DateUtil.beginOfDay(start));
            }
        }
        if (StringUtils.isNotBlank(endTime)) {
            Date end = DateUtil.parseDate(endTime.trim());
            if (end != null) {
                criteria.andLessThanOrEqualTo("createTime", DateUtil.endOfDay(end));
            }
        }
        example.setOrderByClause("create_time desc");
        return memberConsultMapper.selectByExample(example);
    }

    /**
     * 表单导出「接待单位名称」「接待人」：优先最后一条有效回复；两列均为空时按服务窗口接待类型展示配置/提交数据。
     */
    private String[] exportReceptionUnitAndPersonForFormExport(Integer shId, ZpMemberService memberService,
            ZpMemberConsult consult, Map<Long, XhyUser> replyUserMap,
            Map<Long, String> companyReceptionistPersonCache) {
        Integer receptionistType = memberService.getReceptionistType();
        QuestionAndAnswerBo lastReply = consult.getLastReply();
        String unitName = "";
        String personName = "";
        if (Objects.equals(receptionistType, 3) && lastReply != null) {
            unitName = StrUtil.nullToEmpty(lastReply.getReplyUserName());
            XhyUser replyUser = replyUserMap.get(lastReply.getReplyUserId());
            personName = replyUser != null ? StrUtil.nullToEmpty(replyUser.getUsername()) : "";
        } else if (lastReply != null) {
            personName = StrUtil.nullToEmpty(lastReply.getReplyUserName());
        }
        if (StrUtil.isNotBlank(unitName) || StrUtil.isNotBlank(personName)) {
            return new String[]{unitName, personName};
        }
        if (receptionistType == null) {
            return new String[]{"", ""};
        }
        switch (receptionistType) {
            case 1:
                personName = StrUtil.nullToEmpty(memberService.getReceptionist());
                if (StrUtil.isBlank(personName) && memberService.getAdminId() != null) {
                    XhyUser admin = userService.getById(memberService.getAdminId());
                    personName = admin != null ? StrUtil.nullToEmpty(admin.getUsername()) : "";
                }
                break;
            case 2:
                if (memberService.getReceptionistGroupId() != null) {
                    personName = StrUtil.nullToEmpty(memberProcessGroupReadSpi.getGroupName(memberService.getReceptionistGroupId()));
                }
                break;
            case 3:
                if (consult.getReceiverId() != null) {
                    XhyCompany company = companyService.findById(consult.getReceiverId(), false);
                    unitName = company != null ? StrUtil.nullToEmpty(company.getCompanyName()) : "";
                    personName = companyReceptionistPersonCache.computeIfAbsent(consult.getReceiverId(),
                            cid -> resolveCompanyReceptionistPersonForExport(shId, cid));
                }
                break;
            case 4:
                if (consult.getReceiverId() != null) {
                    XhyUser mountedUser = userService.getById(consult.getReceiverId());
                    personName = mountedUser != null ? StrUtil.nullToEmpty(mountedUser.getUsername()) : "";
                }
                break;
            default:
                break;
        }
        return new String[]{unitName, personName};
    }

    /**
     * 单位会员：咨询人选择的单位；接待人取单位接待/联络会员（与通知下发逻辑一致），兜底法人姓名。
     */
    private String resolveCompanyReceptionistPersonForExport(Integer shId, Long companyId) {
        if (companyId == null) {
            return "";
        }
        try {
            List<Long> contactUserIds = MemberUserService.getCompanyContactUser(shId, companyId);
            if (CollUtil.isEmpty(contactUserIds)) {
                return "";
            }
            Map<Long, XhyUser> users = MemberUserService.getByIds(contactUserIds);
            for (Long uid : contactUserIds) {
                XhyUser u = users.get(uid);
                if (u != null && StrUtil.isNotBlank(u.getUsername())) {
                    return u.getUsername();
                }
            }
        } catch (Exception ignored) {
            // 与导出场景兼容：无会员/联络人信息时兜底
        }
        XhyCompany company = companyService.findById(companyId, false);
        return company != null ? StrUtil.nullToEmpty(company.getCorpName()) : "";
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Collections.singletonList(OrderTypeEnum.CONSULT_FEE.getOrderType());
    }
}
