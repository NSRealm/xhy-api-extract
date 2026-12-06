package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.UserIdentityDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.MemberFollowTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.db.bo.listener.MemberFollowImportListener;
import com.shy.db.dao.XhyMemberFollowTypeMapper;
import com.shy.db.dao.ZpMemberFollowUpMapper;
import com.shy.db.dto.MemberFollowByMemberDto;
import com.shy.db.dto.MemberFollowDto;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemberFollowReqVo;
import com.shy.db.vo.MemberFollowRespVo;
import com.shy.db.vo.UserManageVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @date 2021/12/30
 * @desc
 */
@Service
public class MemberFollowServiceImpl implements MemberFollowService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberFollowServiceImpl.class);
    @Autowired
    private ZpMemberFollowUpMapper memberFollowUpMapper;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private XhyMemberFollowTypeMapper memberFollowTypeMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberSearchService memberSearchService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private FormService formService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private CompanyService companyService;

    /**
     * 会员/单位跟进列表
     * @param memberFollowDto 跟进记录dto
     * @return
     */
    @Override
    public MemberFollowRespVo getList(MemberFollowDto memberFollowDto) {
        MemberFollowRespVo resp = new MemberFollowRespVo();
        //初始化时间
        Date startTime = memberFollowDto.getStartTime() != null ? DateUtil.beginOfDay(memberFollowDto.getStartTime()) : null;
        Date endTime = memberFollowDto.getEndTime() != null ? DateUtil.endOfDay(memberFollowDto.getEndTime()) : null;
        //初始化type和subjectId字段
        Long subjectId = null;
        if (memberFollowDto.getCompanyId() != null) {
            memberFollowDto.setType(MemberFollowTypeEnum.COMPANY.getType());
            subjectId = memberFollowDto.getCompanyId();
        } else if (memberFollowDto.getUserId() != null) {
            memberFollowDto.setType(MemberFollowTypeEnum.PERSONAL.getType());
            subjectId = memberFollowDto.getUserId();
        }
        //查询用户/单位名称
        if (memberFollowDto.getCompanyId() != null && MemberFollowTypeEnum.COMPANY.getType().equals(memberFollowDto.getType())) {
            XhyCompany company = companyService.findById(memberFollowDto.getCompanyId(), false);
            // 名称只回显当前租户单位，避免按 id 读到其他协会的单位名称
            if (company != null && Objects.equals(memberFollowDto.getShId(), company.getShId())) {
                resp.setCompanyName(company.getCompanyName());
            }
        } else if (memberFollowDto.getUserId() != null && MemberFollowTypeEnum.PERSONAL.getType().equals(memberFollowDto.getType())) {
            XhyUser user = userService.getById(memberFollowDto.getUserId());
            // 名称只回显当前租户人员，避免按 id 读到其他协会的用户名
            if (user != null && Objects.equals(memberFollowDto.getShId(), user.getShId())) {
                resp.setUserName(user.getUsername());
            }
        }
        //开启分页
        if (memberFollowDto.getNeedPage() == null || memberFollowDto.getNeedPage()) {
            PageHelper.startPage(memberFollowDto.getPage(), memberFollowDto.getSize());
        }
        //获取跟进记录list
        List<ZpMemberFollowUp> followUps = memberFollowUpMapper.getList(memberFollowDto.getShId(), subjectId, memberFollowDto.getType(), memberFollowDto.getSearchType(), startTime, endTime, memberFollowDto.getAdminId(), memberFollowDto.getKeyword(), memberFollowDto.getTypeId(), memberFollowDto.getIsMember());
        //跟进记录list为空 直接返回
        if (CollectionUtils.isEmpty(followUps)) {
            return resp;
        }
        //获取身份信息
        buildIdentity(followUps, memberFollowDto.getShId());
        //获取管理员信息
        buildAdminInfo(followUps);
        resp.setList(followUps);
        if (memberFollowDto.getNeedPage()) {
            resp.setTotal(((int) PageInfo.of(followUps).getTotal()));
        }
        return resp;
    }

    /**
     * 构造身份信息
     * @param followUps
     */
    private void buildIdentity(List<ZpMemberFollowUp> followUps, Integer shId) {
        //个人
        List<UserManageVo> userVoList = followUps.stream().filter(e -> MemberFollowTypeEnum.PERSONAL.getType().equals(e.getType())).map(e -> {
            UserManageVo userManageVo = new UserManageVo();
            userManageVo.setUserId(e.getSubjectId());
            return userManageVo;
        }).collect(Collectors.toList());
        Map<Long, UserManageVo> identityMap = userVoList.stream().collect(Collectors.toMap(UserManageVo::getUserId, e -> e, (o1, o2) -> o1));
        if (!CollectionUtils.isEmpty(userVoList)) {
            memberUserService.buildPersonalIdentity(userVoList, shId, false);
        }
        //单位
        List<UserIdentityDto> identityDtoList = new ArrayList<>();
        UserIdentityDto identityDto = new UserIdentityDto();
        identityDto.setIdentity("单位");
        identityDtoList.add(identityDto);
        //构造对象
        for (ZpMemberFollowUp followUp : followUps) {
            if (MemberFollowTypeEnum.COMPANY.getType().equals(followUp.getType())) {
                followUp.setIdentityDtoList(identityDtoList);
            } else if (MemberFollowTypeEnum.PERSONAL.getType().equals(followUp.getType())) {
                followUp.setIdentityDtoList(identityMap.getOrDefault(followUp.getSubjectId(), new UserManageVo()).getIdentityList());
            }
        }
    }

    /**
     * 构造管理员信息
     * @param followUps
     */
    private void buildAdminInfo(List<ZpMemberFollowUp> followUps) {
        //获取管理员信息
        Map<Long, XhyUser> adminMap = new HashMap<>();
        List<Long> adminIds = followUps.stream().map(ZpMemberFollowUp::getAdminId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(adminIds)) {
            adminMap = MemberUserService.getByIds(adminIds);
        }
        //构造响应对象
        for (ZpMemberFollowUp followUp : followUps) {
            //管理员信息
            XhyUser admin = adminMap.getOrDefault(followUp.getAdminId(), new XhyUser());
            followUp.setAdminName(admin.getUsername());
        }
    }

    /**
     * 根据会员获取跟进列表
     * @param memberFollowDto 跟进记录dto
     * @return
     */
    @Override
    public MemberFollowRespVo getListByMember(MemberFollowByMemberDto memberFollowDto) {
        //构造查询对象
        MemberFollowDto queryDto = new MemberFollowDto();
        BeanUtils.copyProperties(memberFollowDto, queryDto);
        //如存在memberId则转化为userId或companyId
        Long memberId = memberFollowDto.getMemberId();
        if (memberId != null) {
            // 会员 id 必须落在当前租户，防止借会员 id 查询其他协会的跟进关系
            XhyMember member = memberQueryService.getByIdAndShId(memberId, memberFollowDto.getShId());
            //查询不到直接返回
            if (member == null) {
                return new MemberFollowRespVo();
            }
            //单位会员获取companyId
            if (MemberTypeEnum.COMPANY.getMemberType() == member.getMemberType()) {
                queryDto.setCompanyId(member.getCompanyId());
                queryDto.setType(MemberFollowTypeEnum.COMPANY.getType());
            } else if (MemberTypeEnum.PERSONAL.getMemberType() == member.getMemberType()) {
                //个人会员获取userId
                List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(memberId, UserTypeEnum.CHARGE_PERSON.getUserType());
                if (!CollectionUtils.isEmpty(userList)) {
                    queryDto.setUserId(userList.get(0).getId());
                    queryDto.setType(MemberFollowTypeEnum.PERSONAL.getType());
                }
            }
        }
        //查询结果
        return getList(queryDto);
    }

    /**
     * 创建跟进记录
     * @param followUp
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ZpMemberFollowUp followUp, Long adminId) {
        AssertUtils.error(followUp.getAnswers() == null, "表单信息不能为空");
        AssertUtils.error(followUp.getShId() == null, "协会ID不能为空");
        followUp.setCreateTime(new Date());
        followUp.setUpdateTime(new Date());
        //获取表单答案映射Map <映射字段,表单答案内容>
        Map<String, String> propertyAnswerMap = formService.getFieldPropertyAnswer(followUp.getAnswers().getAnswers());
        // 跟进类型和跟进对象都必须属于当前租户
        XhyMemberFollowType followType = requireType(followUp.getTypeId(), followUp.getShId());
        validateSubjects(followUp, followUp.getShId());
        //单个插入
        if (followUp.getSubjectId() != null) {
            followUp.setNote(propertyAnswerMap.getOrDefault("followUpNote", null));
            followUp.setId(SequenceUtils.getLongSequence());
            //保存记录
            memberFollowUpMapper.insertSelective(followUp);
            //保存动态表单数据
            XhyFormAnswer answers = followUp.getAnswers();
            if (answers != null && CollUtil.isNotEmpty(answers.getAnswers())) {
                answers.setUserId(adminId);
                answers.setRecordId(followUp.getId());
                answers.setFormId(followType.getFormId());
                answers.setCreateTime(new Date());
                answers.setUpdateTime(new Date());
                answers.setDeleted(false);
                formService.saveAnswers(answers, false);
            }
        } else if (!CollectionUtils.isEmpty(followUp.getSubjectIds())) {
            //批量插入
            List<XhyFormAnswer> answerList = new ArrayList<>();
            //遍历要批量保存的id
            List<ZpMemberFollowUp> followUpList = 
            //构造动态表单对象
            followUp.getSubjectIds().stream().map(subjectId -> {
                ZpMemberFollowUp memberFollowUp = new ZpMemberFollowUp();
                BeanUtils.copyProperties(followUp, memberFollowUp);
                memberFollowUp.setSubjectId(subjectId);
                memberFollowUp.setNote(propertyAnswerMap.getOrDefault("followUpNote", null));
                memberFollowUp.setId(SequenceUtils.getLongSequence());
                memberFollowUp.setAdminId(adminId);
                XhyFormAnswer answers = new XhyFormAnswer();
                BeanUtils.copyProperties(followUp.getAnswers(), answers);
                if (CollUtil.isNotEmpty(answers.getAnswers())) {
                    answers.setUserId(adminId);
                    answers.setRecordId(memberFollowUp.getId());
                    answers.setFormId(followType.getFormId());
                    answers.setCreateTime(new Date());
                    answers.setUpdateTime(new Date());
                    answers.setDeleted(false);
                    answerList.add(answers);
                }
                return memberFollowUp;
            }).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(followUpList)) {
                ////保存跟进记录
                memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList);
            }
            //保存动态表单
            if (CommonUtil.collectionIsNotNull(answerList)) {
                for (XhyFormAnswer answer : answerList) {
                    formService.saveAnswers(answer, false);
                }
            }
        }
    }

    /**
     * 批量创建跟进记录
     * @param followUpList
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreate(List<ZpMemberFollowUp> followUpList, Long adminId) {
        if (CollUtil.isEmpty(followUpList)) {
            return;
        }
        List<XhyFormAnswer> answerList = new ArrayList<>();
        //根据类型分类
        Map<Long, List<ZpMemberFollowUp>> followTypeMap = followUpList.stream().filter(e -> e.getTypeId() != null).collect(Collectors.groupingBy(ZpMemberFollowUp::getTypeId));
        //遍历每种类型的跟进记录
        for (Map.Entry<Long, List<ZpMemberFollowUp>> entry : followTypeMap.entrySet()) {
            Long typeId = entry.getKey();
            List<ZpMemberFollowUp> followUps = entry.getValue();
            Integer shId = followUps.get(0).getShId();
            //获取跟进表单类型（导入批次只允许一个租户）
            AssertUtils.error(shId == null, "协会ID不能为空");
            //同一类型的批量数据也必须同租户，避免混入其他协会的跟进记录
            AssertUtils.error(followUps.stream().anyMatch(e -> !Objects.equals(shId, e.getShId())), "跟进记录租户不一致！");
            XhyMemberFollowType followType = requireType(typeId, shId);
            //获取表单字段
            List<Long> fieldIds = followUps.stream().map(ZpMemberFollowUp::getAnswers).flatMap(e -> e.getAnswers().stream()).map(FormFieldBo::getId).distinct().collect(Collectors.toList());
            Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
            Date now = new Date();
            for (ZpMemberFollowUp followUp : followUps) {
                //获取表单答案映射Map <映射字段,表单答案内容>
                Map<String, String> propertyAnswerMap = formService.getFieldPropertyAnswer(followUp.getAnswers().getAnswers(), fieldMap);
                followUp.setNote(propertyAnswerMap.getOrDefault("followUpNote", null));
                followUp.setId(SequenceUtils.getLongSequence());
                followUp.setCreateTime(now);
                followUp.setUpdateTime(now);
                followUp.setDeleted(false);
                //保存动态表单数据
                XhyFormAnswer answers = followUp.getAnswers();
                if (answers != null && CollUtil.isNotEmpty(answers.getAnswers())) {
                    answers.setUserId(adminId);
                    answers.setRecordId(followUp.getId());
                    answers.setFormId(followType.getFormId());
                    answers.setCreateTime(now);
                    answers.setUpdateTime(now);
                    answers.setDeleted(false);
                    answerList.add(answers);
                }
            }
        }
        if (!CollectionUtils.isEmpty(followUpList)) {
            ////保存跟进记录
            memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList);
        }
        //保存动态表单
        if (CommonUtil.collectionIsNotNull(answerList)) {
            for (XhyFormAnswer answer : answerList) {
                formService.saveAnswers(answer, false);
            }
        }
    }

    /**
     * 创建跟进记录
     * @param req
     * @param adminId 提交人userId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createByMember(MemberFollowReqVo req, Long adminId) {
        List<ZpMemberFollowUp> followUpList = new ArrayList<>();
        AssertUtils.error(req.getShId() == null, "协会ID不能为空");
        // 跟进类型必须属于当前租户
        XhyMemberFollowType followType = requireType(req.getTypeId(), req.getShId());
        //获取表单答案映射Map <映射字段,表单答案内容>
        Map<String, String> propertyAnswerMap = formService.getFieldPropertyAnswer(req.getAnswers().getAnswers());
        //获取所有会员对象，并过滤掉其他租户的会员 id
        List<Long> memberIds = req.getMemberIds();
        List<XhyMember> memberList = memberQueryService.getByIds(memberIds).stream().filter(e -> Objects.equals(req.getShId(), e.getShId())).collect(Collectors.toList());
        //组装所有个人会员的member
        List<Long> personalMemberIds = memberList.stream().filter(e -> MemberTypeEnum.PERSONAL.getMemberType() == e.getMemberType()).map(XhyMember::getId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(personalMemberIds)) {
            //查用户对象
            List<XhyUser> userList = memberUserService.getByMemberIds(personalMemberIds);
            //构造跟进对象
            for (XhyUser user : userList) {
                ZpMemberFollowUp followUp = buildFollowByReq(req, MemberFollowTypeEnum.PERSONAL, user.getId(), adminId, propertyAnswerMap.getOrDefault("followUpNote", null));
                followUpList.add(followUp);
            }
        }
        //组装所有单位会员的member
        List<Long> companyIds = memberList.stream().filter(e -> MemberTypeEnum.COMPANY.getMemberType() == e.getMemberType()).map(XhyMember::getCompanyId).distinct().collect(Collectors.toList());
        for (Long companyId : companyIds) {
            ZpMemberFollowUp followUp = buildFollowByReq(req, MemberFollowTypeEnum.COMPANY, companyId, adminId, propertyAnswerMap.getOrDefault("followUpNote", null));
            followUpList.add(followUp);
        }
        //保存所有跟进对象
        if (!CollectionUtils.isEmpty(followUpList)) {
            memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList);
        }
        //构造动态表单对象
        List<XhyFormAnswer> answerList = new ArrayList<>();
        Date now = new Date();
        for (ZpMemberFollowUp followUp : followUpList) {
            //构造动态表单对象
            XhyFormAnswer answers = new XhyFormAnswer();
            BeanUtils.copyProperties(req.getAnswers(), answers);
            if (CollUtil.isNotEmpty(answers.getAnswers())) {
                answers.setUserId(adminId);
                answers.setRecordId(followUp.getId());
                answers.setFormId(followType.getFormId());
                answers.setCreateTime(now);
                answers.setUpdateTime(now);
                answers.setDeleted(false);
                answerList.add(answers);
            }
        }
        //保存动态表单
        if (CommonUtil.collectionIsNotNull(answerList)) {
            for (XhyFormAnswer answer : answerList) {
                formService.saveAnswers(answer, false);
            }
        }
    }

    /**
     * 根据req对象构造follow对象
     * @param req
     * @return
     */
    private ZpMemberFollowUp buildFollowByReq(MemberFollowReqVo req, MemberFollowTypeEnum type, Long subjectId, Long adminId, String note) {
        ZpMemberFollowUp followUp = new ZpMemberFollowUp();
        followUp.setId(SequenceUtils.getLongSequence());
        followUp.setShId(req.getShId());
        followUp.setSubjectId(subjectId);
        followUp.setType(type.getType());
        followUp.setAdminId(adminId);
        followUp.setNote(note);
        followUp.setTypeId(req.getTypeId());
        followUp.setPublishTime(req.getPublishTime());
        Date now = new Date();
        followUp.setCreateTime(now);
        followUp.setUpdateTime(now);
        followUp.setDeleted(false);
        return followUp;
    }

    /**
     * 修改跟进记录
     * @param followUp
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ZpMemberFollowUp followUp) {
        AssertUtils.error(followUp.getShId() == null, "协会ID不能为空");
        // 编辑前先确认跟进记录和类型都属于当前租户
        requireFollowUp(followUp.getId(), followUp.getShId());
        XhyMemberFollowType followType = requireType(followUp.getTypeId(), followUp.getShId());
        validateSubjects(followUp, followUp.getShId());
        Map<String, String> propertyAnswerMap = formService.getFieldPropertyAnswer(followUp.getAnswers().getAnswers());
        followUp.setNote(propertyAnswerMap.getOrDefault("followUpNote", null));
        followUp.setUpdateTime(new Date());
        memberFollowUpMapper.updateByPrimaryKeySelective(followUp);
        //保存动态表单数据
        XhyFormAnswer answers = followUp.getAnswers();
        answers.setRecordId(followUp.getId());
        answers.setFormId(followType.getFormId());
        answers.setCreateTime(new Date());
        answers.setUpdateTime(new Date());
        answers.setDeleted(false);
        formService.saveAnswers(answers, false);
    }

    /**
     * 根据会员ids查询最新跟进记录
     * @param shId 协会id
     * @param memberIds 会员ids
     * @return
     */
    @Override
    public Map<Long, ZpMemberFollowUp> getByMemberIds(Integer shId, List<Long> memberIds) {
        if (CollectionUtils.isEmpty(memberIds)) {
            return new HashMap<>();
        }
        Map<Long, ZpMemberFollowUp> followUpMap = new HashMap<>();
        //获取所有会员对象，并过滤掉其他租户的会员 id
        List<XhyMember> memberList = memberQueryService.getByIds(memberIds).stream().filter(e -> Objects.equals(shId, e.getShId())).collect(Collectors.toList());
        //个人会员
        List<Long> personalMemberIds = memberList.stream().filter(e -> MemberTypeEnum.PERSONAL.getMemberType() == e.getMemberType()).map(XhyMember::getId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(personalMemberIds)) {
            //查用户对象
            List<XhyUser> userList = memberUserService.getByMemberIds(personalMemberIds);
            List<Long> userIds = userList.stream().map(XhyUser::getId).filter(Objects::nonNull).collect(Collectors.toList());
            //构造userId和memberId的映射关系
            Map<Long, Long> userMemberIdMap = userList.stream().collect(Collectors.toMap(XhyUser::getId, XhyUser::getMemberId, (o1, o2) -> o1));
            if (!CollectionUtils.isEmpty(personalMemberIds)) {
                //根据用户id查跟进记录
                List<ZpMemberFollowUp> followUpList = getByUserIds(shId, userIds);
                //组装响应对象
                if (!CollectionUtils.isEmpty(followUpList)) {
                    Map<Long, ZpMemberFollowUp> collect = followUpList.stream().collect(Collectors.toMap(e -> userMemberIdMap.get(e.getSubjectId()), e -> e, (o1, o2) -> o1));
                    followUpMap.putAll(collect);
                }
            }
        }
        //单位会员
        List<Long> companyIds = memberList.stream().filter(e -> MemberTypeEnum.COMPANY.getMemberType() == e.getMemberType()).map(XhyMember::getCompanyId).distinct().collect(Collectors.toList());
        //构造companyId和member的映射关系
        Map<Long, List<XhyMember>> companyIdMemberMap = memberList.stream().collect(Collectors.groupingBy(XhyMember::getCompanyId));
        if (!CollectionUtils.isEmpty(companyIds)) {
            //根据单位id查跟进记录
            List<ZpMemberFollowUp> followUpList = getByCompanyIds(shId, companyIds);
            //组装响应对象
            for (ZpMemberFollowUp followUp : followUpList) {
                for (XhyMember member : companyIdMemberMap.get(followUp.getSubjectId())) {
                    followUpMap.put(member.getId(), followUp);
                }
            }
        }
        return followUpMap;
    }

    /**
     * 根据用户id查询最新跟进记录
     * @param shId 协会id
     * @param userIds 用户ids
     * @return
     */
    @Override
    public List<ZpMemberFollowUp> getByUserIds(Integer shId, List<Long> userIds) {
        return memberFollowUpMapper.getBySubjectIds(shId, MemberFollowTypeEnum.PERSONAL.getType(), userIds);
    }

    /**
     * 根据单位id查询最新跟进记录
     * @param shId 协会id
     * @param companyIds 单位ids
     * @return
     */
    @Override
    public List<ZpMemberFollowUp> getByCompanyIds(Integer shId, List<Long> companyIds) {
        return memberFollowUpMapper.getBySubjectIds(shId, MemberFollowTypeEnum.COMPANY.getType(), companyIds);
    }

    @Override
    public Map<String, Object> getTypeList(Integer shId, Boolean isOpen, Integer page, Integer size) {
        ZPExample example = new ZPExample(XhyMemberFollowType.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (isOpen != null) {
            criteria.andEqualTo("isOpen", isOpen);
        }
        example.setOrderByClause(" create_time desc ");
        PageHelper.startPage(page, size);
        List<XhyMemberFollowType> list = memberFollowTypeMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public List<XhyMemberFollowType> getTypeList(Integer shId, Boolean isOpen) {
        ZPExample example = new ZPExample(XhyMemberFollowType.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (isOpen != null) {
            criteria.andEqualTo("isOpen", isOpen);
        }
        example.setOrderByClause(" create_time desc ");
        return memberFollowTypeMapper.selectByExample(example);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void typeCreate(XhyMemberFollowType followType) {
        AssertUtils.error(followType.getShId() == null, "协会ID不能为空");
        //创建表单
        Long formId = formService.initForm(followType.getShId(), SubjectEnum.FOLLOW_FORM, 1);
        followType.setFormId(formId);
        followType.setId(SequenceUtils.getLongSequence());
        memberFollowTypeMapper.insertSelective(followType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void typeUpdate(XhyMemberFollowType followType) {
        AssertUtils.error(followType.getShId() == null, "协会ID不能为空");
        requireType(followType.getId(), followType.getShId());
        memberFollowTypeMapper.updateByPrimaryKeySelective(followType);
    }

    @Override
    public void typeDelete(Long typeId, Integer shId) {
        requireType(typeId, shId);
        memberFollowTypeMapper.logicDeleteById(typeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Integer shId) {
        ZpMemberFollowUp followUp = requireFollowUp(id, shId);
        memberFollowUpMapper.logicDeleteById(id);
        //删除对应的表单
        XhyMemberFollowType followType = requireType(followUp.getTypeId(), shId);
        formService.deleteAnswer(followUp.getId(), followType.getFormId());
    }

    /**
     * 校验跟进类型归属，返回当前租户下的类型。
     */
    private XhyMemberFollowType requireType(Long typeId, Integer shId) {
        AssertUtils.error(shId == null, "协会ID不能为空");
        AssertUtils.error(typeId == null, "跟进类型不能为空！");
        XhyMemberFollowType followType = memberFollowTypeMapper.selectByPrimaryKeyWithTenant(typeId, shId);
        AssertUtils.error(followType == null || Boolean.TRUE.equals(followType.getDeleted()), "跟进类型不存在！");
        return followType;
    }

    /**
     * 校验跟进记录归属，返回当前租户下的记录。
     */
    private ZpMemberFollowUp requireFollowUp(Long id, Integer shId) {
        AssertUtils.error(shId == null, "协会ID不能为空");
        AssertUtils.error(id == null, "跟进记录不存在！");
        ZpMemberFollowUp followUp = memberFollowUpMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(followUp == null || Boolean.TRUE.equals(followUp.getDeleted()), "跟进记录不存在！");
        return followUp;
    }

    /**
     * 校验跟进对象（个人或单位）是否属于当前租户，避免借 id 写入其他协会的数据。
     */
    private void validateSubjects(ZpMemberFollowUp followUp, Integer shId) {
        if (followUp.getSubjectId() != null) {
            validateSubjectTenant(followUp.getType(), followUp.getSubjectId(), shId);
        }
        if (CollUtil.isNotEmpty(followUp.getSubjectIds())) {
            for (Long subjectId : followUp.getSubjectIds()) {
                validateSubjectTenant(followUp.getType(), subjectId, shId);
            }
        }
    }

    private void validateSubjectTenant(Integer type, Long subjectId, Integer shId) {
        AssertUtils.error(subjectId == null, "跟进对象不能为空！");
        if (MemberFollowTypeEnum.COMPANY.getType().equals(type)) {
            XhyCompany company = companyService.findById(subjectId, false);
            AssertUtils.error(company == null || !Objects.equals(shId, company.getShId()), "跟进对象不存在！");
        } else {
            XhyUser user = userService.getById(subjectId);
            AssertUtils.error(user == null || !Objects.equals(shId, user.getShId()), "跟进对象不存在！");
        }
    }

    /**
     * 导出会员跟进列表
     * @param memberFollowDto
     * @return
     */
    @Override
    public String export(MemberFollowDto memberFollowDto) {
        if (memberFollowDto.getTypeId() == null) {
            throw new RuntimeException("请选择导出的跟进类型！");
        }
        XhyMemberFollowType followType = requireType(memberFollowDto.getTypeId(), memberFollowDto.getShId());
        memberFollowDto.setNeedPage(false);
        MemberFollowRespVo respVo = getList(memberFollowDto);
        List<ZpMemberFollowUp> followUps = respVo.getList();
        AssertUtils.error(CollUtil.isEmpty(followUps), "暂无数据!");
        formService.setListColumnFormAnswers(memberFollowDto.getShId(), followType.getFormId(), followUps, false);
        List<XhyFormField> fields = formService.getFields(followType.getShId(), followType.getFormId(), false);
        Map<String, Long> fieldNameIdMap = fields.stream().collect(Collectors.toMap(XhyFormField::getFieldName, XhyFormField::getId));
        Map<Long, XhyFormField> fieldIdMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e, (a, b) -> a));
        List<List<String>> headers = Stream.of("跟进时间", "会员名称", "跟进人").map(e -> Arrays.asList("基本信息", e)).collect(Collectors.toList());
        for (String s : fieldNameIdMap.keySet()) {
            headers.add(Arrays.asList("表单信息", s));
        }
        List<List<String>> exportBos = 
        //获取表单答案
        // 日期字段的「至今」约定值导出时输出展示文案，避免 Excel 里出现 9998-12-31
        //url需要转换为不设限的导出域名
        followUps.stream().map(e -> {
            List<String> exportBo = new ArrayList<>();
            exportBo.add(DateUtil.formatDate(e.getPublishTime()));
            exportBo.add(e.getCompanyName() == null ? e.getUserName() : e.getCompanyName());
            exportBo.add(e.getAdminName());
            for (List<String> header : headers) {
                if (header.get(0).equals("基本信息")) {
                    continue;
                }
                Long fieldId = fieldNameIdMap.get(header.get(1));
                String answer = FormAnswerUtils.getAnswer(e.getFieldAnswers().get(fieldId));
                XhyFormField field = fieldIdMap.get(fieldId);
                if (field != null) {
                    answer = FormDateUtils.displayAnswer(answer, field.getParamType(), field.getFormParamLimit());
                }
                exportBo.add(COSClientUtils.dealExportAddress(answer));
            }
            return exportBo;
        }).collect(Collectors.toList());
        String typeName = followType.getTypeName() == null ? "" : followType.getTypeName();
        byte[] bytes = ExcelUtils.writeExcel(exportBos, typeName + "跟进记录列表", headers, null);
        return cosClientUtils.uploadFile(bytes, memberFollowDto.getShId(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 导入会员跟进记录
     */
    @Override
    public void importMemberFollow(Integer shId, Long optUserId, MultipartFile file) {
        try {
            EasyExcel.read(file.getInputStream(), new MemberFollowImportListener(shId, optUserId, this, formService, memberSearchService)).sheet().headRowNumber(2).doRead();
        } catch (Exception e) {
            throw new ValidateException(e.getCause() == null ? e.getMessage() : e.getCause().getMessage());
        }
    }
}
