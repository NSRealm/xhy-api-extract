package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.UserIdentityDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.event.TrainingStudentChangedEvent;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.ClassHourYearUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.enums.Constants;
import com.shy.common.enums.TrainingTypeEnum;
import com.shy.db.bo.ClassHourApplyRecordBo;
import com.shy.db.entity.XhyCertAudit;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.service.CertAuditService;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.bo.listener.ClassHourImportListener;
import com.shy.db.dao.XhyMemberClassHourMapper;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.dto.ClassHourImportDto;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberClassHour;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ExpertQueryService;
import com.shy.db.service.MemberClassHourService;
import com.shy.db.service.MemberUserService;
import com.shy.db.spi.cert.CertClassHourApplyBo;
import com.shy.db.spi.cert.CertClassHourRecordBo;
import com.shy.db.spi.point.PointImportLookupSpi;
import com.shy.db.vo.ClassHourDeleteVo;
import com.shy.db.vo.ClassHourExportVo;
import com.shy.db.vo.ClassHourRecordVo;
import com.shy.db.vo.ClassHourUserSumVo;
import com.shy.db.vo.MemberClassHourVo;
import com.shy.db.vo.UserManageVo;
import com.shy.db.vo.WxClassHourVo;
import com.shy.db.util.ZPExample;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MemberClassHourServiceImpl implements MemberClassHourService {

    /** 手工录入 / Excel 导入 */
    private static final int SOURCE_TYPE_MANUAL = 1;
    /** 在线课堂视频学完 */
    private static final int SOURCE_TYPE_ONLINE = 2;
    /** 视频学时发放短锁（毫秒） */
    private static final long GRANT_FROM_VIDEO_LOCK_MS = 10_000L;
    /** 小程序勾选学时暂存（秒） */
    private static final long APPLY_STASH_SECONDS = 30 * 60L;

    @Resource
    private XhyMemberClassHourMapper classHourMapper;

    @Resource
    private XhyMemberMapper memberMapper;

    @Resource
    private XhyUserMapper userMapper;

    @Resource
    private PointImportLookupSpi pointImportLookupSpi;

    @Resource
    private MemberUserService memberUserService;

    @Resource
    private ExpertQueryService expertQueryService;

    @Resource
    private COSClientUtils cosClientUtils;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private ChamberConfigService chamberConfigService;

    @Resource
    private CertAuditService certAuditService;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public Map<String, Object> getClassHourListByShId(Integer shId, Integer page, Integer limit,
                                                      String keyword, Integer classHourYear, Integer branchId) {
        PageHelper.startPage(page, limit);
        List<MemberClassHourVo> list = classHourMapper.getAllClassHourListByShId(
                shId, keyword, classHourYear, 0, branchId);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        return map;
    }

    @Override
    public Map<String, Object> getClassHourDetail(Integer shId, Long memberId, Long userId, Integer page, Integer limit,
                                                  Integer classHourYear, String keyword) {
        AssertUtils.error(memberId == null && userId == null, "主体不存在");

        PageHelper.startPage(page, limit);
        List<ClassHourRecordVo> list;
        BigDecimal sum;
        if (memberId != null && memberId > 0) {
            list = classHourMapper.getClassHourListByMemberId(shId, memberId, keyword, classHourYear);
            sum = classHourMapper.getClassHourSum(shId, memberId, classHourYear);
        } else {
            // 学员详情按用户汇总全部流水，不能再因 memberId 是否存在把同一人拆开。
            list = classHourMapper.getClassHourListByUserId(shId, userId, keyword, classHourYear);
            sum = classHourMapper.getClassHourSumByUserId(shId, userId, classHourYear);
        }
        if (sum == null) {
            sum = BigDecimal.ZERO;
        }
        sum = sum.setScale(2, RoundingMode.HALF_EVEN);

        Map<String, Object> map = new HashMap<>(4);
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        map.put("classHourSum", sum);
        map.put("classHourTotal", userId == null ? sum
                : classHourMapper.getClassHourSumByUserId(shId, userId, null));
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addClassHour(Integer shId, XhyMemberClassHour record) {
        AssertUtils.error(shId == null, "协会不存在");
        // 不信任请求体中的租户字段，后续校验和入库统一使用登录主体的协会。
        record.setShId(shId);
        AssertUtils.error(record.getEventTime() == null, "请选择时间");
        AssertUtils.error(record.getClassHours() == null, "请填写学时");
        AssertUtils.error(record.getClassHours().compareTo(BigDecimal.ZERO) <= 0, "学时须大于0");
        AssertUtils.error(StrUtil.isBlank(record.getContent()), "请填写学时事项");
        AssertUtils.error(record.getMemberId() == null && record.getUserId() == null, "主体不存在");
        // 学时类型缺省=常规培训（兼容旧前端）；年度可空=通用学时，但填了必须合法
        if (record.getClassHourType() == null) {
            record.setClassHourType(TrainingTypeEnum.NORMAL.getType());
        }
        validateClassHourTypeAndYear(record.getClassHourType(), record.getClassHourYear());

        if (record.getMemberId() != null && record.getMemberId() > 0) {
            XhyMember member = memberMapper.selectByPrimaryKey(record.getMemberId());
            AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()), "会员不存在");
            AssertUtils.error(!Objects.equals(member.getShId(), shId), "会员归属异常");
            record.setUserId(member.getUserId());
        } else {
            XhyUser user = userMapper.selectByPrimaryKey(record.getUserId());
            AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted())
                    || !Objects.equals(user.getShId(), shId), "用户不存在");
            record.setMemberId(null);
        }

        record.setId(SequenceUtils.getLongSequence());
        record.setDeleted(false);
        // 手工添加没有来源课程，course_id 保持空（与导入一致），不信任请求体传入的课程
        record.setCourseId(null);
        if (record.getSourceType() == null) {
            record.setSourceType(SOURCE_TYPE_MANUAL);
        }
        record.setCreateTime(new Date());
        record.setUpdateTime(new Date());
        classHourMapper.insertSelective(record);
        // 公共事件保持模块解耦；同步监听在当前事务内重算累计，失败时新增流水一并回滚。
        eventPublisher.publishEvent(TrainingStudentChangedEvent.classHour(
                record.getShId(), Collections.singletonList(record.getUserId())));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteClassHour(Integer shId, List<ClassHourDeleteVo> list) {
        AssertUtils.error(shId == null, "协会不存在");
        if (list == null || list.isEmpty()) {
            throw new ValidateException("请选择要删除的记录");
        }
        List<Long> ids = list.stream().map(ClassHourDeleteVo::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyMemberClassHour.class);
        // 查询和逻辑删除共用租户条件，跨协会 id 即使传入也不会命中。
        example.or().andEqualTo("shId", shId).andIn("id", ids).andEqualTo("deleted", false);
        List<XhyMemberClassHour> records = classHourMapper.selectByExample(example);
        boolean occupied = records.stream().anyMatch(r -> r.getMemberCertId() != null);
        AssertUtils.error(occupied, "所选学时已被证书申请占用，无法删除");
        XhyMemberClassHour update = new XhyMemberClassHour();
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        classHourMapper.updateByExampleSelective(update, example);
        records.stream().filter(record -> record.getShId() != null && record.getUserId() != null)
                .collect(Collectors.groupingBy(XhyMemberClassHour::getShId,
                        Collectors.mapping(XhyMemberClassHour::getUserId, Collectors.toList())))
                .forEach((eventShId, userIds) -> {
                    // 删除与累计重算共用当前事务，监听失败必须阻止删除提交，不能留下不一致状态。
                    eventPublisher.publishEvent(TrainingStudentChangedEvent.classHour(eventShId, userIds));
                });
    }

    @Override
    public void updateContent(Integer shId, Long id, String content) {
        AssertUtils.error(shId == null, "协会不存在");
        AssertUtils.error(id == null, "记录不存在");
        AssertUtils.error(StrUtil.isBlank(content), "学时事项不能为空");
        XhyMemberClassHour record = new XhyMemberClassHour();
        record.setContent(content.trim());
        record.setUpdateTime(new Date());
        ZPExample example = new ZPExample(XhyMemberClassHour.class);
        // 编辑必须同时限定协会、主键和未删除状态，避免利用 id 修改其他租户或历史数据。
        example.or().andEqualTo("shId", shId).andEqualTo("id", id).andEqualTo("deleted", false);
        int updated = classHourMapper.updateByExampleSelective(record, example);
        AssertUtils.error(updated == 0, "记录不存在");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateClassHour(Integer shId, Long id, String content, Integer classHourType, Integer classHourYear) {
        AssertUtils.error(shId == null, "协会不存在");
        AssertUtils.error(id == null, "记录不存在");
        AssertUtils.error(StrUtil.isBlank(content), "学时事项不能为空");
        // 类型缺省按常规培训处理，年度允许为空（通用学时）
        Integer type = classHourType == null ? TrainingTypeEnum.NORMAL.getType() : classHourType;
        validateClassHourTypeAndYear(type, classHourYear);
        String trimmedContent = content.trim();
        // 先按「未被证书占用」条件更新：并发下证书刚占用时条件不成立，类型/年度不会被改乱
        int updated = classHourMapper.updateClassHourIfFree(shId, id, trimmedContent, type, classHourYear);
        if (updated > 0) {
            return;
        }
        // 更新失败要区分「记录不存在」与「已占用」：已占用仅允许改事项，类型/年度保持不变
        XhyMemberClassHour exist = getClassHourById(shId, id);
        AssertUtils.error(exist == null, "记录不存在");
        boolean typeOrYearChanged = !Objects.equals(exist.getClassHourType(), type)
                || !Objects.equals(exist.getClassHourYear(), classHourYear);
        AssertUtils.error(typeOrYearChanged, "已用于证书的学时不能修改学时类型/年度");
        // 类型/年度未变化，走只改事项的原接口语义
        updateContent(shId, id, trimmedContent);
    }

    private XhyMemberClassHour getClassHourById(Integer shId, Long id) {
        ZPExample example = new ZPExample(XhyMemberClassHour.class);
        example.or().andEqualTo("shId", shId).andEqualTo("id", id).andEqualTo("deleted", false);
        return classHourMapper.selectByExampleLimitOne(example);
    }

    /**
     * 学时类型/年度统一校验：类型只能是 1/2；年度可空，非空需不小于 2000（不限制未来年度）。
     */
    private void validateClassHourTypeAndYear(Integer classHourType, Integer classHourYear) {
        AssertUtils.error(!TrainingTypeEnum.isValid(classHourType), "学时类型不正确");
        // 年度边界统一走 ClassHourYearUtils（空值=通用学时，合法），与课程/导入校验保持一致
        AssertUtils.error(!ClassHourYearUtils.isValid(classHourYear), "学时年度不正确");
    }

    @Override
    public Map<String, Object> excelImport(Integer shId, MultipartFile file) throws IOException {
        List<Integer> memberErrors = new ArrayList<>();
        List<Integer> otherErrors = new ArrayList<>();
        List<Integer> noDataList = new ArrayList<>();
        ClassHourImportListener listener = new ClassHourImportListener(this, memberErrors, pointImportLookupSpi,
                memberUserService, shId, otherErrors, noDataList);
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), ClassHourImportDto.class, listener);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.headRowNumber(2);
        read.sheet().doReadSync();

        List<Integer> memberErrorList = memberErrors.stream().distinct().collect(Collectors.toList());
        List<Integer> otherErrorList = otherErrors.stream().distinct().collect(Collectors.toList());
        List<Integer> noDataErrorList = noDataList.stream().distinct().collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("memberErrorList", memberErrorList);
        result.put("otherErrorList", otherErrorList);
        result.put("noDataErrorList", noDataErrorList);
        result.put("memberErrorNum", memberErrorList.size());
        result.put("otherErrorNum", otherErrorList.size());
        result.put("noDateErrorNum", noDataErrorList.size());
        result.put("totalErrorNum", memberErrorList.size() + otherErrorList.size() + noDataErrorList.size());
        // 旧版模板没有学时类型/学时年度列：明确提示按默认值导入，避免用户以为两列已生效
        if (listener.isLegacyTemplate()) {
            result.put("templateTip", "模板为旧版，已按默认值导入");
        }
        return result;
    }

    @Override
    public String excelExport(Integer shId, Integer classHourYear, String keyword) {
        String searchKeyword = StrUtil.isBlank(keyword) ? null : keyword.trim();
        // 按「用户」汇总全部未删除流水：与学员列表「累计学时」同一口径，一人一行，不再按会员身份拆行
        List<ClassHourUserSumVo> rows = classHourMapper.sumClassHourByUser(shId, searchKeyword, classHourYear);
        if (rows.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }
        // 身份仍要展示，但同一人的多个身份合并进一格，不再为每个身份各出一行
        Map<Long, String> identityMap = buildUserIdentityTexts(shId,
                rows.stream().map(ClassHourUserSumVo::getUserId).collect(Collectors.toList()));

        List<ClassHourExportVo> exportList = new ArrayList<>(rows.size());
        for (ClassHourUserSumVo row : rows) {
            ClassHourExportVo vo = new ClassHourExportVo();
            vo.setUsername(row.getUsername());
            // 没有任何身份时显示「用户」，与学员列表的空身份兜底一致
            vo.setIdentity(identityMap.getOrDefault(row.getUserId(), "用户"));
            vo.setMobile(row.getMobile());
            vo.setCompanyName(row.getCompanyName());
            vo.setCompanyJob(row.getCompanyJob());
            vo.setClassHours(row.getClassHours());
            exportList.add(vo);
        }

        byte[] bytes = ExcelUtils.writeExcel(exportList, "学时统计", null, ClassHourExportVo.class);
        return cosClientUtils.uploadFile(bytes, shId, "学时统计", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 组装导出用的「身份」文本：复用学员列表的身份装配实现，把同一人的多个身份用「、」合成一格。
     * 按批查询/装配，避免一次 IN 上千个用户。
     */
    private Map<Long, String> buildUserIdentityTexts(Integer shId, List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        // 先按批取用户基础信息（companyId/companyName 都是用户表列），只用于装配身份，
        // 导出行的姓名/手机号/单位/职务已由取数 SQL 一并带出，这里不再重复取会员信息
        List<UserManageVo> personRows = BatchExecutor.batch(userIds, batch -> {
            Map<Long, XhyUser> userMap = memberUserService.getByIds(batch);
            // 专家身份与学员列表同源：漏了这一步，纯专家用户会显示成「用户」
            Map<Long, ZpExpertInfo> expertMap = expertQueryService.getExpertMapByUserIds(batch);
            List<UserManageVo> rows = new ArrayList<>(userMap.size());
            userMap.forEach((userId, user) -> {
                if (user == null) {
                    // 用户已被删除时不补身份，导出仍保留流水合计，身份显示「用户」
                    return;
                }
                UserManageVo row = new UserManageVo();
                row.setShId(shId);
                row.setUserId(userId);
                row.setCompanyId(user.getCompanyId());
                row.setCompanyName(user.getCompanyName());
                ZpExpertInfo expert = expertMap.get(userId);
                row.setExpertId(expert == null ? null : expert.getId());
                rows.add(row);
            });
            return rows;
        });
        // 与学员列表同一套身份装配（会员/任职/单位），保证两边「身份」列的展示口径一致；
        // 借用分批能力控制 IN 规模，装配结果写回 batch 内的行，返回值不使用
        BatchExecutor.batch(personRows, batch -> {
            memberUserService.buildPersonalIdentity(batch, shId, true);
            return Collections.<UserManageVo>emptyList();
        });
        Map<Long, String> result = new HashMap<>(personRows.size());
        for (UserManageVo row : personRows) {
            String text = row.getIdentityList() == null ? null : row.getIdentityList().stream()
                    .map(UserIdentityDto::getIdentity)
                    .filter(StrUtil::isNotBlank)
                    .distinct()
                    .collect(Collectors.joining("、"));
            result.put(row.getUserId(), StrUtil.isBlank(text) ? "用户" : text);
        }
        return result;
    }

    @Override
    public void batchInsertClassHour(List<XhyMemberClassHour> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        // 导入监听器会在同一 Bean 内回调该方法，显式事务保证批量流水与累计重算始终原子提交。
        transactionTemplate.executeWithoutResult(status -> {
            classHourMapper.batchInsertSelectiveWithoutGeneratedKeys(records);
            // 导入可能包含多租户数据，按可信 shId 分组并同步重算，任一组失败则整批回滚。
            records.stream().filter(record -> record.getShId() != null && record.getUserId() != null)
                    .collect(Collectors.groupingBy(XhyMemberClassHour::getShId,
                            Collectors.mapping(XhyMemberClassHour::getUserId, Collectors.toList())))
                    .forEach((shId, userIds) -> eventPublisher.publishEvent(
                            TrainingStudentChangedEvent.classHour(shId, userIds)));
        });
    }

    @Override
    public Map<String, Long> matchMemberIdByCompanyNames(Integer shId, List<String> companyNames) {
        if (CollUtil.isEmpty(companyNames)) {
            return Collections.emptyMap();
        }
        return classHourMapper.getMemberIdByCompanyNames(shId, companyNames).stream()
                .filter(item -> item.getMemberId() != null && item.getMemberId() > 0)
                .collect(Collectors.toMap(
                        item -> item.getCompanyName(),
                        item -> item.getMemberId(),
                        (a, b) -> a));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantFromVideo(Integer shId, Long userId, Long memberId, Long videoId, String content, BigDecimal classHours,
                               Integer classHourType, Integer classHourYear, Long courseId) {
        if (shId == null || userId == null || userId <= 0 || videoId == null) {
            return;
        }
        // 模型 2：同一课时在不同课程下各发一次学时，锁与判重都要带课程维度
        String lockKey = "class_hour:grant:" + shId + ":" + userId + ":" + videoId
                + ":" + (courseId == null ? 0 : courseId);
        if (!redisUtil.tryLock(lockKey, GRANT_FROM_VIDEO_LOCK_MS)) {
            return;
        }
        boolean releaseLockInFinally = true;
        try {
            if (classHourMapper.countBySource(shId, userId, SOURCE_TYPE_ONLINE, videoId, courseId) > 0) {
                return;
            }
            Long resolvedMemberId = memberId;
            if (resolvedMemberId == null || resolvedMemberId <= 0) {
                resolvedMemberId = memberUserService.getMemberIdByUserId(userId);
            }
            BigDecimal hours = classHours;
            if (hours == null || hours.compareTo(BigDecimal.ZERO) <= 0) {
                return;
            }
            Date now = new Date();
            XhyMemberClassHour record = new XhyMemberClassHour();
            record.setId(SequenceUtils.getLongSequence());
            record.setShId(shId);
            record.setUserId(userId);
            if (resolvedMemberId != null && resolvedMemberId > 0) {
                record.setMemberId(resolvedMemberId);
            }
            record.setSourceType(SOURCE_TYPE_ONLINE);
            record.setSourceId(videoId);
            record.setContent(content);
            record.setClassHours(hours);
            // 学时类型/年度取「学员报名课程」的快照：之后课程改配置不影响已发学时与已发证书
            record.setClassHourType(TrainingTypeEnum.isValid(classHourType)
                    ? classHourType : TrainingTypeEnum.NORMAL.getType());
            record.setClassHourYear(classHourYear);
            record.setCourseId(courseId);
            record.setEventTime(now);
            record.setDeleted(false);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            classHourMapper.insertSelective(record);
            // 视频学时与学员累计在当前本地事务内同步落库，重算失败时流水必须一并回滚。
            eventPublisher.publishEvent(TrainingStudentChangedEvent.classHour(
                    shId, Collections.singletonList(userId)));
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                releaseLockInFinally = false;
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        redisUtil.del(lockKey);
                    }
                });
            }
        } finally {
            if (releaseLockInFinally) {
                redisUtil.del(lockKey);
            }
        }
    }

    @Override
    public void attachLegacyOnlineClassHours(Integer shId, Long userId, Long courseId, List<Long> sourceIds) {
        if (shId == null || userId == null || userId <= 0 || courseId == null || courseId <= 0
                || CollUtil.isEmpty(sourceIds)) {
            return;
        }
        // 只补 course_id，不改学时类型/年度：历史学时按存量口径（常规培训/空）保留，避免回刷改变已发记录
        classHourMapper.attachLegacyOnlineClassHours(shId, userId, courseId, sourceIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTrainingClassHoursOwner(Integer shId, Long oldUserId, Long newUserId, Long courseId,
                                              List<Long> classroomIds) {
        if (shId == null || oldUserId == null || newUserId == null || oldUserId.equals(newUserId)
                || CollUtil.isEmpty(classroomIds)) {
            return;
        }
        // 先锁定本次迁移范围，避免并发证书申请在校验后又占用学时。
        List<Integer> occupationList = classHourMapper.lockOnlineClassHourOccupation(
                shId, oldUserId, classroomIds);
        boolean occupied = occupationList.stream().anyMatch(status -> Integer.valueOf(1).equals(status));
        AssertUtils.error(occupied, "原报名人的课程学时已用于证书，无法更换报名人员");
        // 会员身份按当前协会解析；无有效身份时 SQL 会写 NULL，不能沿用旧用户的 member_id。
        Long newMemberId = classHourMapper.getCurrentMemberId(shId, newUserId);
        // 先删除业务键重复的旧流水，再一次性转移剩余流水，保证同课程换人结果不产生重复。
        // 模型 2 下同一课时可能在多门课各有一条流水，去重与转移都必须限定报名课程。
        classHourMapper.deleteDuplicateOnlineClassHours(shId, oldUserId, newUserId, courseId, classroomIds);
        classHourMapper.transferOnlineClassHours(shId, oldUserId, newUserId, newMemberId, courseId, classroomIds);
    }

    @Override
    public Map<String, Object> getWxClassHourList(Integer shId, Long userId, Integer page, Integer limit,
                                                  Long resubmitMemberCertId, Integer classHourType, Integer classHourYear) {
        AssertUtils.error(userId == null || userId <= 0, "用户不存在");
        PageHelper.startPage(page, limit);
        List<WxClassHourVo> list = classHourMapper.getWxClassHourList(
                shId, userId, resubmitMemberCertId, classHourType, classHourYear);
        BigDecimal availableSum = classHourMapper.getAvailableSumByUserId(shId, userId);
        if (availableSum == null) {
            availableSum = BigDecimal.ZERO;
        }
        availableSum = availableSum.setScale(2, RoundingMode.HALF_EVEN);
        // 年度选项只在首页返回：翻页时结果不变，少一次查询（H5 只在首屏使用 years）
        List<Integer> years = page == null || page <= 1
                ? classHourMapper.getClassHourYears(shId, userId, classHourType) : null;
        Map<String, Object> map = new HashMap<>(4);
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        map.put("availableSum", availableSum);
        map.put("years", years == null ? Collections.emptyList() : years);
        return map;
    }

    @Override
    public BigDecimal getSumByUserIdAll(Integer shId, Long userId) {
        BigDecimal sum = classHourMapper.getAvailableSumByUserId(shId, userId);
        if (sum == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);
        }
        return sum.setScale(2, RoundingMode.HALF_EVEN);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindClassHoursForCert(Integer shId, Long userId, Long mcId, List<Long> classHourIds,
                                      Integer classHourType, Integer classHourYear) {
        if (CollUtil.isEmpty(classHourIds)) {
            return;
        }
        AssertUtils.error(userId == null || userId <= 0, "请选择证书所属用户");
        AssertUtils.error(mcId == null, "证书实例不存在");

        List<Long> ids = classHourIds.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        AssertUtils.error(ids.isEmpty(), "请选择学时记录");

        // 占用条件再带学时类型/年度：防止「校验通过后管理员改了学时年度」导致证书年度与学时不一致
        int updated = classHourMapper.bindByIdsIfFree(shId, userId, mcId, ids, classHourType, classHourYear);
        AssertUtils.error(updated != ids.size(), "所选学时已不可用，请刷新后重选");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseClassHoursForCert(Integer shId, List<Long> mcIds) {
        if (shId == null || CollUtil.isEmpty(mcIds)) {
            return;
        }
        // 过滤无效 id，重复 id 由 BatchExecutor 内部保序去重
        List<Long> ids = mcIds.stream()
                .filter(mcId -> mcId != null && mcId > 0)
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return;
        }
        // selective 更新会跳过 null，不能用 batchUpdateSelective 置空 member_cert_id；
        // 分批执行避免超长 IN 列表，每批都按 sh_id + member_cert_id 走索引区间。
        BatchExecutor.batch(ids, batch -> {
            classHourMapper.releaseByMcIds(shId, batch);
            return Collections.emptyList();
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmClassHoursForCert(Long mcId) {
        // 申请提交时已写入 member_cert_id 完成占用；审核通过后保持占用。
        // 驳回重填 / 终审驳回 / 取消 / 删证时走 releaseClassHoursForCert 释放。
    }

    @Override
    public List<CertClassHourRecordBo> getClassHourRecordsByMcId(Integer shId, Long mcId) {
        // shId 是索引的最左列，缺失会退化成全表扫描；调用方从证书记录取 shId，这里判空兜底
        if (shId == null || mcId == null) {
            return Collections.emptyList();
        }
        List<CertClassHourRecordBo> records = classHourMapper.getClassHourRecordsByMcId(shId, mcId);
        return records == null ? Collections.emptyList() : records;
    }

    @Override
    public CertClassHourApplyBo resolveApplyClassHours(Integer shId, Long userId, List<Long> classHourIds,
                                                       Long allowOccupiedMcId) {
        if (shId == null || userId == null || userId <= 0 || CollUtil.isEmpty(classHourIds)) {
            return null;
        }
        List<Long> ids = classHourIds.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return null;
        }
        // 一次查出所选学时的金额/类型/年度/占用状态，后续校验与写证书字段都复用这份结果
        List<ClassHourApplyRecordBo> records = classHourMapper.selectApplyClassHours(
                shId, userId, ids, allowOccupiedMcId);
        AssertUtils.error(records.size() != ids.size(), "所选学时已不可用，请刷新后重选");

        // 只有继续教育可申请；年度必须非空且同一张证书只能同一年度
        boolean hasNormalType = records.stream().anyMatch(record ->
                !TrainingTypeEnum.CONTINUE_EDUCATION.getType().equals(record.getClassHourType()));
        AssertUtils.error(hasNormalType, "所选学时包含非继续教育学时，不能申请学时证书");
        boolean hasEmptyYear = records.stream().anyMatch(record -> record.getClassHourYear() == null);
        AssertUtils.error(hasEmptyYear, "学时年度为空，不能申请学时证书");
        Set<Integer> years = records.stream()
                .map(ClassHourApplyRecordBo::getClassHourYear)
                .collect(Collectors.toSet());
        AssertUtils.error(years.size() > 1, "所选学时不属于同一年度，请按年度分别申请");

        CertClassHourApplyBo applyBo = new CertClassHourApplyBo();
        applyBo.setClassHourType(TrainingTypeEnum.CONTINUE_EDUCATION.getType());
        applyBo.setClassHourTypeName(TrainingTypeEnum.CONTINUE_EDUCATION.getDesc());
        applyBo.setClassHourYear(years.iterator().next());
        BigDecimal total = records.stream()
                .map(ClassHourApplyRecordBo::getClassHours)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        applyBo.setTotalClassHours(total);
        return applyBo;
    }

    @Override
    public void stashWxApplyClassHourIds(Integer shId, Long userId, List<String> classHourIds) {
        AssertUtils.error(shId == null || userId == null || userId <= 0, "用户不存在");
        AssertUtils.error(CollUtil.isEmpty(classHourIds), "请选择学时记录");
        String key = Constants.CLASS_HOUR_APPLY_STASH + shId + ":" + userId;
        String value = String.join(",", classHourIds);
        redisUtil.set(key, value, APPLY_STASH_SECONDS);
    }

    @Override
    public List<String> consumeWxApplyClassHourIds(Integer shId, Long userId) {
        if (shId == null || userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        String key = Constants.CLASS_HOUR_APPLY_STASH + shId + ":" + userId;
        Object raw = redisUtil.get(key);
        redisUtil.del(key);
        if (raw == null || StrUtil.isBlank(String.valueOf(raw))) {
            return Collections.emptyList();
        }
        return Arrays.stream(String.valueOf(raw).split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getWxApplyConfig(Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        Integer defaultClassHourCert = globalConfig == null ? null : globalConfig.getDefaultClassHourCert();
        boolean canApply = false;
        if (defaultClassHourCert != null) {
            XhyCertAudit certAudit = certAuditService.getByCertId(shId, defaultClassHourCert, 1);
            canApply = certAudit != null;
        }
        Map<String, Object> map = new HashMap<>(2);
        map.put("defaultClassHourCert", defaultClassHourCert);
        map.put("canApply", canApply);
        return map;
    }
}
