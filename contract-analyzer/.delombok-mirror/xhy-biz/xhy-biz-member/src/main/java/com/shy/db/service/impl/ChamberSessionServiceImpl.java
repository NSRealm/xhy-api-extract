package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.ReflectIgnore;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.*;
import com.shy.db.bo.listener.MemberSessionImportListener;
import com.shy.db.dao.TKJobMapper;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.ZpChamberSessionSettingMapper;
import com.shy.db.dao.ZpMemberSessionMapper;
import com.shy.db.entity.*;
import com.shy.common.enums.GenderEnum;
import com.shy.db.enums.MemberSessionFixedFields;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.ChamberSessionService;
import com.shy.db.service.CompanyService;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberUserService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/2/23
 */
@Service
public class ChamberSessionServiceImpl implements ChamberSessionService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ZpChamberSessionSettingMapper sessionSettingMapper;
    @Autowired
    private ZpMemberSessionMapper memberSessionMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private JobService jobService;
    @Autowired
    private TKJobMapper jobMapper;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private TkChamberMapper chamberMapper;

    @Override
    public void insert(ZpChamberSessionSetting session) {
        session.setCreateTime(new Date());
        sessionSettingMapper.insertSelective(session);
    }

    @Override
    public Map<String, Object> getList(Integer shId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpChamberSessionSetting.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("session_num");
        List<ZpChamberSessionSetting> sessionSettings = sessionSettingMapper.selectByExample(example);

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(sessionSettings).getTotal()));
        map.put("list", sessionSettings);
        return map;
    }

    @Override
    public List<ZpMemberSession> getByShIdAndSessionNum(Integer shId, Integer sessiomNum) {
        ZPExample example = new ZPExample(ZpMemberSession.class);
        example.or().andEqualTo("shId", shId).andEqualTo("sessionNum", sessiomNum).andEqualTo("deleted", 0);
        return memberSessionMapper.selectByExample(example);
    }

    @Override
    public void update(ZpChamberSessionSetting session) {
        session.setUpdateTime(new Date());
        sessionSettingMapper.updateByPrimaryKeySelective(session);
    }

    @Override
    public void update(ZpChamberSessionSetting session, Integer shId) {
        // 先按 id + sh_id 确认归属，再执行修改
        requireSessionSetting(session.getId(), shId);
        session.setShId(shId);
        update(session);
    }

    @Override
    public Map<String, Object> getMembers(Integer shId, Integer sessionNum, String username, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpMemberSession.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("sessionNum", sessionNum).andEqualTo("deleted", 0);
        if (StringUtils.isNotBlank(username)) {
            criteria.andCondition("(username like '%" + username + "%' or company_name like '%" + username + "%')");
        }
        example.setOrderByClause("job_sort,id");
        List<ZpMemberSession> members = memberSessionMapper.selectByExample(example);
        members.forEach(e -> e.setMobile(MobileCoverUtil.cover(e.getMobile())));

        List<String> companyNames = members.stream()
                .map(ZpMemberSession::getCompanyName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (!companyNames.isEmpty()) {
            Map<String, Long> companyNameIdMap = companyService.getIdMapByCompanyNames(shId, companyNames);
            members.forEach(e -> {
                if (StringUtils.isNotBlank(e.getCompanyName())) {
                    e.setCompanyId(companyNameIdMap.get(e.getCompanyName()));
                }
            });
        }

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(members).getTotal()));
        map.put("list", members);
        return map;
    }

    @Override
    public ZpChamberSessionSetting getSessionByTime(Integer shId, Date date) {
        ZPExample example = new ZPExample(ZpChamberSessionSetting.class);
        example.or().andEqualTo("shId", shId).andGreaterThan("endTime", date)
                .andLessThanOrEqualTo("startTime", date).andEqualTo("deleted", 0);
        return sessionSettingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void changeSession(Integer shId, Integer sessionId) {
        ZpChamberSessionSetting session = requireSessionSetting(sessionId, shId);
        ZpChamberSessionSetting lastSession = getLastSession(session.getShId(), session.getSessionNum() - 1);
        if (lastSession == null) {
            return;
        }
        Date lastSessionEndTime = lastSession.getEndTime();
        List<Long> existMemberId = getExistMemberId(shId, lastSession.getSessionNum());
        List<ZpMemberSession> currentMembers = memberQueryService.getCurrentMembers(shId);
        if (!existMemberId.isEmpty()) {
            currentMembers.removeIf(e -> e.getMemberId() == null || existMemberId.contains(e.getMemberId()));
        }
        //未设置入会时间或入会时间小于当前换届其实时间则将该会员添加到往届会员中并改变当前届数
        List<ZpMemberSession> currentOldMembers = currentMembers.stream().filter(e -> {
            if (e.getStartTime() != null) {
                return e.getStartTime().before(lastSessionEndTime);
            }
            return true;
        }).collect(Collectors.toList());
        Date now = new Date();
        currentOldMembers.forEach(e -> {
            e.setId(SequenceUtils.getLongSequence());
            e.setStartTime(e.getStartTime() == null || e.getStartTime().before(lastSession.getStartTime())
                    ? lastSession.getStartTime() : e.getStartTime());
            e.setEndTime(lastSession.getEndTime());
            e.setShId(shId);
            e.setCreateTime(now);
            e.setSessionNum(lastSession.getSessionNum());
        });
        if (!currentOldMembers.isEmpty()) {
            //换届时，将会员的拓展字段添加到历届会员中
            memberSessionMapper.batchInsertSelectiveWithoutGeneratedKeys(currentOldMembers);
        }
    }

    private ZpChamberSessionSetting getLastSession(Integer shId, Integer sessionNum) {
        ZPExample example = new ZPExample(ZpChamberSessionSetting.class);
        example.or().andEqualTo("shId", shId).andEqualTo("sessionNum", sessionNum).andEqualTo("deleted", 0);
        return sessionSettingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpChamberSessionSetting getConflictSession(ZpChamberSessionSetting session) {
        ZPExample example = new ZPExample(ZpChamberSessionSetting.class);
        String startTime = DateUtil.formatDate(session.getStartTime());
        String endTime = DateUtil.formatDate(session.getEndTime());
        Example.Criteria criteria = example.or().andEqualTo("shId", session.getShId()).andEqualTo("deleted", 0).
                andCondition("(('" + startTime + "' between start_time and end_time or '" + endTime + "'  between start_time and end_time) or ('" +
                        startTime + "' <= start_time and '" + endTime + "' >= end_time))");
        if (session.getId() != null) {
            criteria.andNotEqualTo("id", session.getId());
        }
        return sessionSettingMapper.selectByExampleLimitOne(example);
    }

    /**
     * 逻辑删除
     * @param memberId
     * @param shId
     * @param sessionNum
     */
    @Override
    public void deleteMemberByLogical(Long memberId, Integer shId, Integer sessionNum) {
        ZPExample example = new ZPExample(ZpMemberSession.class);
        example.or().andEqualTo("memberId", memberId)
                .andEqualTo("shId", shId)
                .andEqualTo("sessionNum", sessionNum);
        //构造更新对象
        ZpMemberSession zpMemberSession = new ZpMemberSession();
        zpMemberSession.setDeleted(Constants.DELETED_YES);
        //更新逻辑删除
        memberSessionMapper.updateByExampleSelective(zpMemberSession, example);
    }

    @Override
    public void addMembers(XhyUser primary, XhyMember member, TKJob oldJob, String note, Integer sessionNum) {
        //构造MemberSession
        ZpMemberSession memberSession = buildMemberSession(primary, member, oldJob, note, sessionNum);
        if(memberSession==null){
            return;
        }
        //保存
        ZPExample example = new ZPExample(ZpMemberSession.class);
        example.or().andEqualTo("memberId", memberSession.getMemberId()).andEqualTo("sessionNum", memberSession.getSessionNum())
                .andEqualTo("memberType", memberSession.getMemberType());
        ZpMemberSession session1 = memberSessionMapper.selectByExampleLimitOne(example);
        if (session1 != null) {
            memberSession.setId(session1.getId());
            memberSessionMapper.updateByPrimaryKeySelective(memberSession);
        } else {
            memberSession.setId(SequenceUtils.getLongSequence());
            memberSessionMapper.insertSelective(memberSession);
        }
    }

    /**
     * 构造MemberSession
     * @param primary 负责人用户
     * @param member 会员
     * @param oldJob 职责
     * @param note 备注
     * @param sessionNum
     * @return
     */
    private ZpMemberSession buildMemberSession(XhyUser primary, XhyMember member, TKJob oldJob, String note, Integer sessionNum){
        ZpChamberSessionSetting session;
        if (sessionNum != null) {
            Date joinTime = member.getJoinTime();
            if (joinTime == null) {
                joinTime = new Date();
            }
            session = getSessionByTime(primary.getShId(), joinTime);
            if (session != null) {
                if (session.getSessionNum() > sessionNum) {
                    throw new ValidateException("该用户在第" + session.getSessionNum() + "届才加入协会");
                }
            }
        } else {
            Date date = new Date();
            session = getSessionByTime(primary.getShId(), date);
        }

        if (session == null) {
            return null;
        }
        ZpMemberSession memberSession = new ZpMemberSession();
        BeanUtils.copyProperties(member, memberSession);
        BeanUtils.copyProperties(primary, memberSession);

        memberSession.setId(null);
        memberSession.setMemberId(member.getId());
        memberSession.setCreateTime(new Date());
        memberSession.setUpdateTime(new Date());
        memberSession.setStartTime(member.getJoinTime() == null || member.getJoinTime().before(session.getStartTime())
                ? session.getStartTime() : member.getJoinTime());
        memberSession.setEndTime(new Date());
        memberSession.setJobName(member.getJobName());
        memberSession.setJobSort(oldJob.getSortOrder());
        memberSession.setSessionNum(session.getSessionNum());
        memberSession.setMemberType(member.getMemberType());

        memberSession.setNote(note);
        memberSession.setDeleted(Constants.DELETED_NO);

        return memberSession;
    }

    /**
     * 退会成员批量导入历届信息
     * @param departUserList 退会会员list
     * @param memberMap 会员Map<会员id, 会员对象>
     * @param userMap 负责人用户Map<会员id, 用户对象>
     * @param jobMap 职责Map<职责id, 职责对象>
     * @param noteMap 备注Map<会员id, 备注>
     * @param sessionNum
     */
    @Override
    public void batchAddSession(List<TkUserDepart> departUserList,
                                Map<Long, XhyMember> memberMap,
                                Map<Long, XhyUser> userMap,
                                Map<Integer, TKJob> jobMap,
                                Map<Long, String> noteMap,
                                Integer sessionNum) {
        List<ZpMemberSession> saveMemberSessionList = new ArrayList<>();
        List<ZpMemberSession> updateMemberSessionList = new ArrayList<>();
        //遍历退会成员 构造历届信息
        for (TkUserDepart departUser : departUserList) {
            //会员id
            Long memberId = departUser.getMemberId();
            //会员对象
            XhyMember member = memberMap.get(memberId);
            //负责人用户对象
            XhyUser primary = userMap.get(memberId);
            //职责对象
            TKJob oldJob = jobMap.get(member.getJobId());
            //备注
            String note = noteMap.get(memberId);

            //构造MemberSession
            ZpMemberSession memberSession = buildMemberSession(primary, member, oldJob, note, sessionNum);
            if(memberSession != null){
                //判断是否已存在记录 已存在则更新
                ZPExample example = new ZPExample(ZpMemberSession.class);
                example.or().andEqualTo("memberId", memberSession.getMemberId()).andEqualTo("sessionNum", memberSession.getSessionNum())
                        .andEqualTo("memberType", memberSession.getMemberType());
                ZpMemberSession oldMemberSession = memberSessionMapper.selectByExampleLimitOne(example);
                if(oldMemberSession != null){
                    memberSession.setId(oldMemberSession.getId());
                    updateMemberSessionList.add(memberSession);
                }else{
                    saveMemberSessionList.add(memberSession);
                }
            }
        }
        //保存或更新历届信息
        if(!CollectionUtils.isEmpty(saveMemberSessionList)){
            memberSessionMapper.batchInsertSelective(saveMemberSessionList);
        }
        if(!CollectionUtils.isEmpty(updateMemberSessionList)){
            memberSessionMapper.batchUpdateSelective(updateMemberSessionList);
        }

    }

    @Override
    public Long addChamberSession(ZpMemberSession memberSession, Integer shId) {
        // 添加历届会员以登录租户为准，覆盖请求体伪造值
        memberSession.setShId(shId);
        return addChamberSession(memberSession);
    }

    @Override
    public Long addChamberSession(ZpMemberSession memberSession) {
        ZPExample sessionExample = new ZPExample(ZpMemberSession.class);
        // 手机号重复校验限定在本租户内，避免跨租户误判
        sessionExample.or().andEqualTo("shId", memberSession.getShId())
                .andEqualTo("mobile", memberSession.getMobile()).andEqualTo("deleted", 0);
        int count = memberSessionMapper.selectCountByExample(sessionExample);
        if (count > 0) {
            throw new ValidateException("该用户已添加到系统中");
        }
        Long memberId = null;
        XhyUser user = memberUserService.getOneByMobile(memberSession.getShId(), memberSession.getMobile());
        if (user != null) {
            memberId = user.getMemberId();
        }

        if (memberId != null) {
            TKJob job = new TKJob();
            XhyMember member;
            member = memberQueryService.getMemberById(memberId);
            if (member == null) {
                member = new XhyMember();
                BeanUtils.copyProperties(memberSession, member);
                member.setId(memberId);
                member.setMemberType(memberSession.getMemberType());
            }
            if (member.getJobId() != null) {
                job = jobService.findById(member.getJobId());
            }
            addMembers(user, member, job, "", memberSession.getSessionNum());
        } else {
            memberId = SequenceUtils.getLongSequence();
            memberSession.setId(SequenceUtils.getLongSequence());
            memberSession.setMemberId(memberId);
            memberSession.setCreateTime(new Date());
            memberSession.setUpdateTime(new Date());
            memberSessionMapper.insertSelective(memberSession);
        }
        return memberId;
    }

    @Override
    public void deleteChamberSession(Long memberSessionId, Integer shId, Long memberId, Integer sessionNum) {
        // 删除前按 id + sh_id 校验，避免跨租户逻辑删除
        requireMemberSession(memberSessionId, shId);
        memberSessionMapper.logicDeleteById(memberSessionId);
    }

    @Override
    public void updateChamberSession(ZpMemberSession memberSession) {
        ZPExample example = new ZPExample(ZpMemberSession.class);
        example.or().andEqualTo("shId", memberSession.getShId()).andEqualTo("mobile", memberSession.getMobile())
                .andEqualTo("memberId", memberSession.getMemberId()).andEqualTo("deleted", 0);
        ZpMemberSession session = memberSessionMapper.selectByExampleLimitOne(example);
        if (session != null && !session.getId().equals(memberSession.getId())) {
            throw new ValidateException("该用户已添加到系统中");
        }
        memberSessionMapper.updateByPrimaryKeySelective(memberSession);
    }

    @Override
    public void updateChamberSession(ZpMemberSession memberSession, Integer shId) {
        // 先按 id + sh_id 确认归属，再执行修改
        requireMemberSession(memberSession.getId(), shId);
        memberSession.setShId(shId);
        updateChamberSession(memberSession);
    }

    @Override
    public Map<String, Object> getDetail(Integer shId, Long memberSessionId) {
        ZpMemberSession memberSession = requireMemberSession(memberSessionId, shId);
        Long memberId = memberSession.getMemberId();
        Integer sessionNum = memberSession.getSessionNum();
        //获取拓展字段的值
        Map<String, Object> map = new HashMap<>(2);
        map.put("memberSession", memberSession);
        return map;
    }

    @Override
    public Map<String, Object> importSessionFilePreview(Integer shId, Integer sessionNum, MultipartFile multipartFile) throws IOException {
        //固定字段的集合
        Map<Integer, ZpMemberSession> fixedFields = new HashMap<>();

        ExcelReaderBuilder read = EasyExcel.read(multipartFile.getInputStream(), new MemberSessionImportListener(fixedFields));
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();

        Set<String> otherJobNameList = new HashSet<>();

        List<ZpMemberSession> existPersonalMember = getExistPersonalMember(shId, sessionNum);
        List<ZpMemberSession> existCompanyMember = getExistCompanyMember(shId, sessionNum);
        List<String> existMobile = existPersonalMember.stream().map(ZpMemberSession::getMobile).collect(Collectors.toList());
        List<String> existCompany = existCompanyMember.stream().map(ZpMemberSession::getCompanyName).collect(Collectors.toList());

        Set<String> uniqueMobile = new HashSet<>();
        Set<String> uniqueCompany = new HashSet<>();
        //校验固定字段
        for (Map.Entry<Integer, ZpMemberSession> entry : fixedFields.entrySet()) {
            ZpMemberSession fixedField = entry.getValue();
            //校验是否有必填数据为空的信息
            checkNullField(fixedField, entry.getKey());

            String mobile = fixedField.getMobile();
            String username = fixedField.getUsername();
            String companyName = fixedField.getCompanyName();
            Integer memberType = fixedField.getMemberType();

            //校验手机号的合法性
            validMobile(mobile, entry.getKey());
            //校验会员是否已被导入
            checkIsExist(existMobile, existCompany, entry.getKey(), memberType, mobile, companyName);
            //校验是否有重复信息
            checkIsUnique(mobile, companyName, memberType, uniqueMobile, uniqueCompany);
            //校验填写的会员职务是否存在
            reviseUserJob(fixedField, shId, otherJobNameList);

            //将拓展字段与memberId绑定，不存在memberId的随机一个
            if (memberType == 1) {
                Long memberId = null;
                XhyUser user = memberUserService.getOneByMobile(shId, mobile);
                if (user != null) {
                    memberId = user.getMemberId();
                }
                fixedField.setMemberId(memberId);
                fixedField.setShId(shId);
            }
            if (memberType == 2) {
                Long memberId = memberQueryService.getMemberIdByCompanyName(shId, companyName);
                if (memberId == null) {
                    memberId = SequenceUtils.getLongSequence();
                }
                fixedField.setMemberId(memberId);
                fixedField.setShId(shId);
            }
        }

        //将要导入的数据暂存到redis，在前端放出预检信息，用户确认导入时导入到数据库
        fixedFields.values().forEach(e -> e.setSessionNum(sessionNum));
        List<ZpMemberSession> memberSessionList = new ArrayList<>(fixedFields.values());
        String key = UUIDGen.getUUID();
        // 只缓存导入落库需要的字段（见 ImportCacheJsonUtils），避免整份表单元数据撑成大 key
        redisUtil.set(key, ImportCacheJsonUtils.toJson(memberSessionList), 600);

        Map<String, Object> map = new HashMap<>();
        map.put("allRowCount", fixedFields.size());
        map.put("rightRowCount", fixedFields.size());
        map.put("saveFilePath", key);
        return map;
    }

    @Override
    public String importSessionFile(String filePath, Integer shId, Integer sessionNum) {
        Object infos = redisUtil.get(filePath);
        // 缓存已过期/被清理时直接给业务提示：下面 infos.toString() 会 NPE，且 NPE 不是 JSONException，catch 接不住
        AssertUtils.error(infos == null, "导入预检数据已失效，请重新点击上传！");

        List<ZpMemberSession> memberSessions;
        try {
            memberSessions = JSON.parseArray(infos.toString(), ZpMemberSession.class);
        } catch (JSONException e) {
            // 旧版缓存里可能残留 $ref 引用标记，读不回来时提示重新上传，而不是把底层解析异常抛给前端
            throw new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！");
        }
        //导入固定字段
        memberSessionMapper.batchInsertSelective(memberSessions);

        redisUtil.del(filePath);

        return String.valueOf(memberSessions.size());
    }

    @Override
    public String exportMemberSession(Integer shId, Integer sessionNum) {

        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (null == chamber) {
            throw new ValidateException("未找到协会信息！");
        }

        List<String> allAttributes = MemberSessionFixedFields.getAllAttributes();
        List<String> collect = allAttributes.stream().distinct().collect(Collectors.toList());
        List<List<String>> headers = collect.stream().map(Collections::singletonList).collect(Collectors.toList());

        //查询mysql，MongoDB
        List<ZpMemberSession> memberSessionList = getByShIdAndSessionNum(shId, sessionNum);

        Map<String, String> allFixedFields = MemberSessionFixedFields.getAllFields();
        List<List<String>> data = new ArrayList<>();
        for (ZpMemberSession memberInfo : memberSessionList) {
            setRowData(shId, memberInfo, data, collect, allFixedFields, sessionNum);
        }

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ExcelWriter excelWriter = EasyExcel.write(bos)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy()).build();
            WriteSheet memberSheet = EasyExcel.writerSheet(0, "历届会员信息").head(headers).build();
            excelWriter.write(data, memberSheet);
            //千万别忘记finish 会帮忙关闭流
            excelWriter.finish();
            return cosClientUtils.uploadFile(bos.toByteArray(), shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
        return null;
    }

    @Override
    public void updateSessionNote(Long id, String note) {
        ZpMemberSession session = memberSessionMapper.selectByPrimaryKey(id);
        session.setNote(note);
        memberSessionMapper.updateByPrimaryKeySelective(session);
    }

    @Override
    public void updateSessionNote(Long id, String note, Integer shId) {
        // 先按 id + sh_id 确认归属，再修改备注
        ZpMemberSession session = requireMemberSession(id, shId);
        session.setNote(note);
        memberSessionMapper.updateByPrimaryKeySelective(session);
    }

    /**
     * 按主键 + 登录租户查询届设置，查不到即视为不存在或不属于当前租户
     */
    private ZpChamberSessionSetting requireSessionSetting(Integer id, Integer shId) {
        ZpChamberSessionSetting session = sessionSettingMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (session == null) {
            throw new ValidateException("届设置不存在！");
        }
        return session;
    }

    /**
     * 按主键 + 登录租户查询历届会员，查不到即视为不存在或不属于当前租户
     */
    private ZpMemberSession requireMemberSession(Long id, Integer shId) {
        ZpMemberSession session = memberSessionMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (session == null) {
            throw new ValidateException("历届会员不存在！");
        }
        return session;
    }

    private void checkIsUnique(String mobile, String companyName, Integer memberType, Set<String> uniqueMobile, Set<String> uniqueCompany) {
        if (memberType == 2) {
            if (StringUtils.isNotBlank(companyName) && !uniqueCompany.add(companyName)) {
                throw new ValidateException("单位会员单位名称重复：" + companyName);
            }
        }
        if (memberType == 1) {
            if (StringUtils.isNotBlank(mobile) && !uniqueMobile.add(mobile)) {
                throw new ValidateException("个人会员手机号重复：" + mobile);
            }
        }
    }

    private void checkIsExist(List<String> existMobile, List<String> existCompany, Integer rowNum, Integer memberType, String mobile, String companyName) {
        if (memberType == 2) {
            if (existCompany.contains(companyName)) {
                throw new ValidateException("该会员已导入到历届会员，行号:" + rowNum);
            }
        }
        if (memberType == 1) {
            if (existMobile.contains(mobile)) {
                throw new ValidateException("该会员已导入到历届会员，行号:" + rowNum);
            }
        }
    }

    /**
     * 校验必填字段是否为空
     */
    private void checkNullField(ZpMemberSession fixedField, Integer rowNum) {
        Integer memberType = fixedField.getMemberType();
        if (StringUtils.isBlank(memberType.toString())) {
            throw new ValidateException("请填写导入的会员类型，行号：" + rowNum);
        }
        if (memberType == 2) {
            if (StringUtils.isBlank(fixedField.getCompanyName())) {
                throw new ValidateException("请填写导入的单位名称，行号：" + rowNum);
            }
        }
        if (memberType == 1) {
            if (StringUtils.isBlank(fixedField.getUsername())) {
                throw new ValidateException("请填写导入的姓名，行号：" + rowNum);
            }
            if (StringUtils.isBlank(fixedField.getMobile())) {
                throw new ValidateException("请填写导入的手机号，行号：" + rowNum);
            }
        }
        if (StringUtils.isBlank(fixedField.getJobName())) {
            throw new ValidateException("请填写导入的会员等级，行号：" + rowNum);
        }
    }

    private List<ZpMemberSession> getExistPersonalMember(Integer shId, Integer sessionNum) {
        ZPExample example = new ZPExample(ZpMemberSession.class);
        example.or().andEqualTo("shId", shId).andEqualTo("sessionNum", sessionNum).andEqualTo("memberType", 1).andEqualTo("deleted", 0);
        return memberSessionMapper.selectByExample(example);
    }

    private List<ZpMemberSession> getExistCompanyMember(Integer shId, Integer sessionNum) {
        ZPExample example = new ZPExample(ZpMemberSession.class);
        example.or().andEqualTo("shId", shId).andEqualTo("sessionNum", sessionNum).andEqualTo("memberType", 2).andEqualTo("deleted", 0);
        return memberSessionMapper.selectByExample(example);
    }

    private List<Long> getExistMemberId(Integer shId, Integer sessionNum) {
        ZPExample example = new ZPExample(ZpMemberSession.class);
        example.or().andEqualTo("shId", shId).andEqualTo("sessionNum", sessionNum).andEqualTo("deleted", 0);
        example.selectProperties("memberId");
        List<ZpMemberSession> memberSessions = memberSessionMapper.selectByExample(example);
        if (memberSessions.isEmpty()) {
            return new ArrayList<>();
        }
        return memberSessions.stream().filter(Objects::nonNull).map(ZpMemberSession::getMemberId).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private void validMobile(String mobile, Integer rowIndex) {
        if (StringUtils.isNotBlank(mobile)) {
            if (!PhoneUtil.isMobile(mobile)) {
                throw new ValidateException("第" + rowIndex + "行，手机号码不合法！");
            }
        }
    }

    private void reviseUserJob(ZpMemberSession data, Integer shId, Set<String> otherJobNameList) {
        List<TKJob> jobList = getJobs(shId);
        Set<String> jobNames = jobList.stream().map(TKJob::getJobName).filter(StringUtils::isNotBlank).collect(Collectors.toSet());

        String jobName = data.getJobName();
        if (StringUtils.isBlank(jobName)) {
            return;
        }
        String std = jobName.replaceAll("\\(", ",").replaceAll("\\)", "")
                .replaceAll("（", ",").replaceAll("）", "")
                .replaceAll(",", ",").replaceAll("，", ",")
                .replaceAll(" ", "").replaceAll("/", ",")
                .replaceAll("\\\\", ",");
        data.setJobName(std);
        String[] jobs = std.split(",");
        for (String job : jobs) {
            if (!jobNames.contains(job)) {
                otherJobNameList.add(job);
            }
        }
    }

    private List<TKJob> getJobs(Integer shId) {
        TKJob record = new TKJob();
        record.setShId(shId);
        record.setDeleted(0);
        record.setBranchId(0);
        record.setForbidden(0);
        return jobMapper.select(record);
    }

    public String saveFile(MultipartFile file, Integer shId) throws IOException {
        String filename = file.getOriginalFilename();
        return cosClientUtils.uploadFile(file.getBytes(), shId, filename, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private void setRowData(Integer shId, ZpMemberSession memberSession, List<List<String>> data,
                            List<String> headers, Map<String, String> headerFields, Integer sessionNum) {
        List<String> row = new ArrayList<>();
        //通过反射获取对象字段值
        Map<String, String> fieldValueMap = getFieldValueMap(memberSession);
        //获取拓展字段值
        for (String header : headers) {
            String fieldName = headerFields.get(header);
            String val = fieldValueMap.get(fieldName);
            if (val != null) {
                if ("gender".equals(fieldName)) {
                    val = GenderEnum.getByGender(val);
                }
            }
            row.add(val == null ? "" : val);
        }
        data.add(row);
    }

    private Map<String, String> getFieldValueMap(ZpMemberSession memberSession) {
        Field[] fields = ReflectUtil.getFields(memberSession.getClass());
        Map<String, String> map = new HashMap<>();
        for (Field field : fields) {
            field.setAccessible(true);
            if (field.isAnnotationPresent(ReflectIgnore.class)) {
                continue;
            }
            try {
                Object val = field.get(memberSession);
                if (val != null) {
                    if (field.getType().isAssignableFrom(Integer.class)) {
                        if ("memberType".equals(field.getName())) {
                            int memberType = (int) val;
                            map.put(field.getName(), MemberTypeEnum.getDescByType(memberType));
                        } else {
                            map.put(field.getName(), val.toString());
                        }
                    } else if (field.getType().isAssignableFrom(Date.class)) {
                        map.put(field.getName(), DateUtil.format(((Date) val), "yyyy-MM-dd"));
                    } else {
                        map.put(field.getName(), val.toString());
                    }
                }
            } catch (IllegalAccessException ignored) {
            }
        }
        return map;
    }

}
