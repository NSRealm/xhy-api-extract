package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ConcurrentHashSet;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.util.BooleanUtils;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.*;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.common.vo.UserVo;
import com.shy.db.bo.listener.MemberImportNoModelListener;
import com.shy.db.dto.SimpleMemberInfoDto;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static com.shy.common.enums.StaticFieldPool.*;

/**
 * 会员数据导入：会员/单位批量导入 + 任职（报价单）导入。
 * 由 xhy-api 装配层 DataImportServiceImpl 按业务拆出归位会员域。
 *
 * @author : lxl
 * @since : 2020/10/23
 */
@Service
public class MemberDataImportServiceImpl implements MemberDataImportService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberDataImportServiceImpl.class);
    /**
     * 单次导入行数上限：预览阶段直接拦截，不写 Redis、不进入写库链路。
     * 用常量而非配置项——上限要与前端提示、验收口径一致，运行期可调会出现「后台改了页面仍写 5000」的错位。
     */
    private static final int MAX_IMPORT_ROWS = 5000;
    /**
     * 导入写库分批大小：底层批量语句是分号拼接的单条多语句 SQL，整份数据一次提交会生成数 MB 的语句
     * （表单答案的 JSON 大字段最容易撞 max_allowed_packet），按批切分把单条语句压到 1MB 以内。
     */
    private static final int IMPORT_WRITE_BATCH_SIZE = CallerStackUtil.DEFAULT_WRITE_BATCH_SIZE;
    @Autowired
    private JobService jobsService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private UserIndustryService industryService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Resource
    private StatisticsReportTemporaryService statisticsReportTemporaryService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private MemberCommitteeService memberCommitteeService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private OfferNoGenerateService offerNoGenerateService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private FormService formService;
    @Autowired
    private TagService tagService;

    @Override
    public Map<String, Object> fileImportPreview(MultipartFile file, Integer shId, Integer branchId, Integer startRow, Integer memberType) throws IOException {
        Map<String, Object> map = Maps.newHashMap();
        List<MemberFullInfoDto> list = new ArrayList<>();
        List<Integer> rowIsIncorrect = new ArrayList<>();
        Set<String> otherJobNameList = new HashSet<>();
        Set<String> columnNameList = new HashSet<>();
        log.info("=========表头所在行：{}", startRow);
        Map<Integer, Map<String, TKJob>> jobMap = getAllJobMap(shId, branchId);
        //关注专委会
        Map<String, Integer> branchNameMap = chamberBranchService.getBranchNameMap(shId);
        //行业
        Map<String, Integer> industryMap = classificationService.getListByType(shId, ClassificationTypeEnum.INDUSTRY.getType(), null).stream().collect(Collectors.toMap(XhyClassification::getTagName, XhyClassification::getId));
        //管理员
        List<XhyAdmin> adminList = adminService.getAdminList(shId, 1);
        Map<String, Long> adminMobileMap = adminList.stream().collect(Collectors.toMap(XhyAdmin::getMobile, XhyAdmin::getUserId, (a, b) -> a));
        //会员标签
        List<XhyTag> tagList = tagService.getTagsByShId(shId);
        Map<String, Integer> tagMap = tagList.stream().collect(Collectors.toMap(XhyTag::getTagName, XhyTag::getId, (a, b) -> a));
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), new MemberImportNoModelListener(shId, list, startRow, memberType, formService, jobMap, branchNameMap, industryMap, adminMobileMap, tagMap, MAX_IMPORT_ROWS));
        read.headRowNumber(startRow);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        // 兜底：解析阶段已按 MAX_IMPORT_ROWS 提前中断，这里是防御性校验（例如 listener 行为变化）
        if (list.size() > MAX_IMPORT_ROWS) {
            throw new ValidateException("单次最多导入 {} 条会员数据，当前 {} 条，请拆分文件后分批导入", MAX_IMPORT_ROWS, list.size());
        }
        List<Integer> rowIsNull = new ArrayList<>();
        List<Integer> mergeRows = new ArrayList<>();
        // 导入类型由页面按协会会员类型指定（混合型协会才出现个人/单位开关），整份文件统一成该类型；
        // 行的类型不再逐行判断，混导入口已移除，后续维护不要按行猜类型
        list.forEach(e -> {
            MemberFormDto memberFormDto = e.getMember();
            memberFormDto.setMemberType(memberType);
            if (memberFormDto.getBranchId() == null) {
                memberFormDto.setBranchId(branchId);
            }
        });
        List<String> memberNos = list.stream().filter(e -> StringUtils.isNotBlank(e.getMember().getMemberNo())).map(e -> e.getMember().getMemberNo()).collect(Collectors.toList());
        List<XhyMember> existMemberNo = memberService.getByMemberNos(shId, branchId, memberNos);
        if (!existMemberNo.isEmpty()) {
            throw new ValidateException("会员编号已存在：{}", existMemberNo.stream().map(XhyMember::getMemberNo).collect(Collectors.joining(",")));
        }
        // 导入是文件级单一类型：个人会员只校验手机号（必填且唯一），单位会员只校验单位名称（必填且唯一）
        Set<String> uniqueMobile = new HashSet<>();
        Set<String> uniqueCompanyName = new HashSet<>();
        for (MemberFullInfoDto item : list) {
            if (memberType == MemberTypeEnum.PERSONAL.getMemberType()) {
                if (StringUtils.isBlank(item.getUser().getMobile())) {
                    throw new ValidateException("个人会员手机号不能为空，行号：{}", item.getRowIndex());
                }
                if (!uniqueMobile.add(item.getUser().getMobile())) {
                    throw new ValidateException("个人会员手机号{}重复", item.getUser().getMobile());
                }
            } else if (memberType == MemberTypeEnum.COMPANY.getMemberType()) {
                if (StringUtils.isBlank(item.getCompany().getCompanyName())) {
                    throw new ValidateException("单位会员必须填写单位名称，行号：" + item.getRowIndex());
                }
                if (!uniqueCompanyName.add(item.getCompany().getCompanyName())) {
                    throw new ValidateException("单位会员的单位名称重复：" + item.getCompany().getCompanyName());
                }
            }
        }
        //校验导入的手机号是否重复（会员本人 + 联系人）
        List<UserFormDto> allUsers = list.stream().flatMap(e -> e.allUsers().stream()).collect(Collectors.toList());
        HashMap<String, String> mobileUsernameMap = new HashMap<>();
        for (UserFormDto user : allUsers) {
            if (StringUtils.isBlank(user.getMobile())) {
                continue;
            }
            if (mobileUsernameMap.containsKey(user.getMobile()) && !user.getUsername().equals(mobileUsernameMap.get(user.getMobile()))) {
                throw new ValidateException("手机号{}对应多个姓名，请整理后重新导入！", user.getMobile());
            }
            mobileUsernameMap.put(user.getMobile(), user.getUsername());
        }
        // 缓存前按 Excel 行号排序，导入报错时行号与用户手里的表格一致
        List<MemberFullInfoDto> merged = list.stream().sorted(Comparator.comparing(MemberFullInfoDto::getRowIndex)).collect(Collectors.toList());
        //保存文件路径,不能就返回null
        saveFile(file, shId);
        String uuid = UUIDGen.getUUID();
        // 只缓存导入落库需要的字段（见 ImportCacheJsonUtils），避免整份表单元数据撑成大 key
        redisUtil.set(uuid, ImportCacheJsonUtils.toJson(merged), 600);
        map.put("allRowCount", list.size());
        map.put("rightRowCount", merged.size());
        map.put("otherJobNameList", otherJobNameList);
        map.put("columnNameList", columnNameList);
        map.put("saveFilePath", uuid);
        map.put("nullRowsList", rowIsNull);
        map.put("lastRow", list.size() + startRow + 1);
        map.put("rowIsIncorrectList", rowIsIncorrect);
        map.put("mergedRows", mergeRows);
        return map;
    }

    private Map<Integer, Map<String, TKJob>> getAllJobMap(Integer shId, Integer branchId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (!globalConfig.getIndependentBranch()) {
            branchId = 0;
        }
        List<TKJob> jobList = jobsService.findByShId(shId, branchId, 1);
        List<TKJob> offerJobs = jobsService.findByShId(shId, null, 2);
        jobList.addAll(offerJobs);
        return jobList.stream().collect(Collectors.groupingBy(TKJob::getType, Collectors.toMap(TKJob::getJobName, e -> e, (a, b) -> a)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> fileImport(String filePath, Integer shId, Integer branchId) {
        Object cache = redisUtil.get(filePath);
        List<MemberFullInfoDto> importData;
        if (cache != null) {
            try {
                importData = JSON.parseArray(cache.toString(), MemberFullInfoDto.class);
            } catch (JSONException e) {
                // 旧版缓存里可能残留 $ref 引用标记，读不回来时提示重新上传，而不是把底层解析异常抛给前端
                throw new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！");
            }
        } else {
            throw new ValidateException("请重新上传excel文件！");
        }
        if (importData.isEmpty()) {
            throw new ValidateException("未识别到有效数据");
        }
        // 防御性校验：绕过预览直接调导入接口（或旧缓存）时也要挡住超量数据，避免一次性拖垮写库
        if (importData.size() > MAX_IMPORT_ROWS) {
            throw new ValidateException("单次最多导入 {} 条会员数据，当前 {} 条，请拆分文件后导入", MAX_IMPORT_ROWS, importData.size());
        }
        Integer memberType = importData.get(0).getMember().getMemberType();
        int newMemberCount = 0;
        List<Integer> noJobRows = Lists.newArrayList();
        //批量处理对象集合
        List<XhyMember> addMembers = Lists.newArrayList();
        List<XhyMemberOffer> offers = Lists.newArrayList();
        List<XhyMember> updateMembers = Lists.newArrayList();
        List<XhyMemberUser> memberUsers = Lists.newArrayList();
        List<CompanyFormDto> addCompany = Lists.newArrayList();
        List<CompanyFormDto> updateCompany = Lists.newArrayList();
        //独立运营模式取分会自己的职务 非独立运营模式取总会的职务
        List<TKJob> jobs;
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        // bug 7912：代管模式（非独立运营）下会员主体唯一，识别只看 memberTag、不区分分支机构
        // （代管商会按主体唯一管理，分支变更不应导致识别失败/重复新增）
        boolean delegateMode = globalConfig != null && Boolean.FALSE.equals(globalConfig.getIndependentBranch());
        if (globalConfig != null && globalConfig.getIndependentBranch() != null && !globalConfig.getIndependentBranch()) {
            jobs = jobsService.findByShId(shId, 0, 1);
        } else {
            jobs = jobsService.findByShId(shId, branchId, 1);
        }
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        //所有导入的用户
        List<UserFormDto> allUsers = importData.stream().flatMap(e -> e.allUsers().stream()).collect(Collectors.toList());
        //去重之后的手机号
        List<String> mobiles = allUsers.stream().map(UserFormDto::getMobile).distinct().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        //查找已有的手机号
        Map<String, XhyUser> existMobileMap = userService.getByMobiles(shId, mobiles);
        //手机号-> userId的映射，如果db没有这条手机号预设一个新的id
        Map<String, Long> mobileIdMap = mobiles.stream().collect(Collectors.toMap(e -> e, e -> existMobileMap.containsKey(e) ? existMobileMap.get(e).getId() : SequenceUtils.getLongSequence()));
        //设置userId
        for (UserFormDto user : allUsers) {
            if (StringUtils.isBlank(user.getMobile())) {
                user.setUserId(SequenceUtils.getLongSequence());
            } else {
                user.setUserId(mobileIdMap.get(user.getMobile()));
            }
        }
        List<String> companyName = importData.stream().map(e -> e.getCompany().getCompanyName()).collect(Collectors.toList());
        // 单位名称去空去重：既是单位表反查的入参，也是单位会员的会员匹配键
        List<String> companyNames = companyName.stream().filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        // 非单位会员导入时没有单位信息，不必查 xhy_company
        Map<String, Long> existCompanyMap = memberType == MemberTypeEnum.COMPANY.getMemberType() ? companyService.getIdMapByCompanyNames(shId, companyName) : new HashMap<>(0);
        // 已有会员识别改为「键驱动」：只按本次文件里出现的唯一标识反查，不再按分支机构加载整个租户的会员
        // （存量 30 万时原逻辑要 join 出 30 万行，导入 2000 行也会把系统拖死）。
        // 文件是单一类型，所以只需一条语句：单位会员给单位名称、其它类型给手机号，与 memberTag 的定义一致；
        // 查询不带 branch_id 过滤，结果只是超集——匹配键里含分支，多出来的行不会命中。
        List<String> importTags = memberType == MemberTypeEnum.COMPANY.getMemberType() ? companyNames : mobiles;
        List<SimpleMemberInfoDto> allMembers = memberService.getImportCandidates(shId, memberType, importTags).stream().sorted(Comparator.comparing(SimpleMemberInfoDto::getMemberId)).collect(Collectors.toList());
        //已有的会员与负责人的映射
        Map<Long, Long> existPmuMap = allMembers.stream().collect(Collectors.toMap(SimpleMemberInfoDto::getMemberId, SimpleMemberInfoDto::getUserId, (a, b) -> a));
        // 已有会员的负责人集合：dealUser 用它判断用户是「已存在要更新」还是「新增」。
        // 必须取本次被反查命中的会员负责人，不能再用租户全量会员的负责人——否则换负责人的会员会被当成新用户插入而撞主键。
        Set<Long> existMemberUserIds = allMembers.stream().map(SimpleMemberInfoDto::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        //获取已有的会员与联络人的映射
        List<Long> existMemberIds = allMembers.stream().map(SimpleMemberInfoDto::getMemberId).collect(Collectors.toList());
        List<UserVo> concatUsers = new ArrayList<>();
        if (CollUtil.isNotEmpty(existMemberIds)) {
            concatUsers = memberUserService.getConcatUsers(shId, existMemberIds);
        }
        // 已有会员的唯一标识 branchId_tag -> memberId；代管模式下主体在总会唯一，键降级为 tag。
        // 导入是文件级单一类型（预览处已把整份文件的 memberType 统一），所以只需一张表，不再按会员类型分层；
        // tag 为空的会员不进表，避免空键把新会员误配成已有会员
        Map<String, Long> existMemberTagMap = allMembers.stream().filter(e -> StringUtils.isNotBlank(e.getMemberTag())).collect(Collectors.toMap(e -> memberUniqueKey(delegateMode ? null : e.getBranchId(), e.getMemberTag()), SimpleMemberInfoDto::getMemberId, (a, b) -> a));
        //获取默认展现类型
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        for (MemberFullInfoDto data : importData) {
            MemberFormDto memberFormDto = data.getMember();
            data.setShId(shId);
            if (DateUtils.isToday(memberFormDto.getJoinTime())) {
                newMemberCount++;
            }
            XhyMember member = new XhyMember();
            CompanyFormDto company = data.getCompany();
            UserFormDto user = data.getUser();
            BeanUtils.copyProperties(memberFormDto, member);
            member.setShId(shId);
            member.setHasSync(false);
            company.setShId(shId);
            //只有协会的单位会员展示形式为默认展现类型
            if (memberFormDto.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) {
                if (chamberSetting != null && chamberSetting.getShowType() != null) {
                    member.setShowType(chamberSetting.getShowType());
                } else {
                    member.setShowType(2);
                }
            }
            dealMemberJob(memberFormDto, member, jobs, branchMap);
            dealMemberIdForUserOrCompany(data, existMemberTagMap, existCompanyMap, delegateMode);
            member.setId(data.getMember().getMemberId());
            //已有会员
            if (member.getId() != null) {
                Long priId = existPmuMap.get(member.getId());
                if (priId == null) {
                    throw new ValidateException("导入失败，第{}行为已有会员数据但未找到负责人信息", data.getRowIndex());
                }
                user.setUserId(priId);
            }
            //单位信息
            if (member.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) {
                user.setCompanyName(company.getCompanyName());
                company.setAdminId(user.getUserId());
                if (company.getCompanyId() == null) {
                    if (existCompanyMap.containsKey(company.getCompanyName())) {
                        company.setCompanyId(existCompanyMap.get(company.getCompanyName()));
                        updateCompany.add(company);
                    } else {
                        company.setCompanyId(SequenceUtils.getLongSequence());
                        addCompany.add(company);
                    }
                } else {
                    updateCompany.add(company);
                }
            }
            //关联会员单位信息
            member.setCompanyId(company.getCompanyId());
            // 设置上管理员id
            member.setAdminId(data.getAdminId());
            //设置代表人
            member.setUserId(user.getUserId());
            //设置代表人单位信息
            user.setCompanyId(company.getCompanyId());
            user.setAuthStatus(true);
            if (StringUtils.isBlank(user.getCompanyName())) {
                user.setCompanyName(company.getCompanyName());
            }
            //会员信息
            if (member.getId() == null) {
                member.setId(SequenceUtils.getLongSequence());
                addMembers.add(member);
            } else {
                updateMembers.add(member);
            }
            //联系人信息
            data.getContactUserList().forEach(e -> {
                e.setShId(shId);
                e.setCompanyId(company.getCompanyId());
                e.setAuthStatus(true);
                if (StringUtils.isBlank(e.getCompanyName())) {
                    e.setCompanyName(company.getCompanyName());
                }
            });
            //处理会员人员库
            addMemberUser(data.getContactUserList(), shId, member.getId(), memberUsers);
            data.getMember().setMemberId(member.getId());
            if (data.getOfferJob() != null) {
                XhyMemberOffer offer = new XhyMemberOffer();
                offer.setId(SequenceUtils.getLongSequence());
                offer.setShId(shId);
                offer.setMemberId(member.getId());
                offer.setBranchId(data.getOfferBranch());
                offer.setJobId(data.getOfferJob());
                offer.setUserId(user.getUserId());
                offers.add(offer);
            }
        }
        addMembers.stream().filter(e -> Objects.isNull(e.getJobId())).findAny().ifPresent(e -> {
            throw new BizException("导入失败，新增会员未设置会员等级！");
        });
        if (!offers.isEmpty()) {
            dealOffers(shId, offers);
        }
        // 会员基础信息是导入数据的主体，按批写：整份一次提交会生成数 MB 的多语句 SQL，
        // MySQL 要整体解析、撑大 undo/binlog，锁持有时间也随语句体积线性拉长
        doInWriteBatches(addMembers, e -> memberService.batchInsert(shId, e));
        doInWriteBatches(updateMembers, memberService::batchUpdateSelective);
        doInWriteBatches(updateCompany, e -> companyService.batchUpdate(shId, e));
        doInWriteBatches(addCompany, e -> companyService.batchInsert(shId, e));
        //处理用户数据（只把本次命中会员的负责人视为已存在，避免换负责人的会员被当成新增用户）
        dealUser(shId, existMobileMap, allUsers, existMemberUserIds);
        //处理会员行业数据
        dealMemberIndustry(importData, shId);
        //处理会员标签数据
        dealMemberTag(importData, shId);
        //处理专委会
        dealMemberCommittees(importData, shId);
        //处理会员人员库
        dealMemberUsers(memberUsers, shId, concatUsers);
        //处理会员排序（按分支机构分别处理排序）
        addMembers.addAll(updateMembers);
        addMembers.stream().collect(Collectors.groupingBy(e -> e.getBranchId() != null ? e.getBranchId() : 0)).forEach((sortBranchId, members) -> memberService.dealMemberSort(members, shId, sortBranchId, 1));
        //处理登录状态
        memberService.dealMemberLogin(shId, memberUsers);
        //处理自定义字段值
        doUpdateMemberFieldValue(importData, shId, branchMap);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("importCount", importData.size());
        resultMap.put("noJobRows", noJobRows);
        if (newMemberCount > 0) {
            statisticsReportTemporaryService.addStatisticsReportTemporaryByShIdAndCount(shId, 6, newMemberCount);
        }
        redisUtil.del(filePath);
        return resultMap;
    }

    private void dealOffers(Integer shId, List<XhyMemberOffer> offers) {
        List<Long> userIds = offers.stream().map(XhyMemberOffer::getUserId).collect(Collectors.toList());
        List<Integer> jobIds = offers.stream().map(XhyMemberOffer::getJobId).collect(Collectors.toList());
        List<Integer> branchIds = offers.stream().map(XhyMemberOffer::getBranchId).collect(Collectors.toList());
        Map<Long, Map<Integer, XhyMemberOffer>> offerMap = memberOfferService.getByUserIds(userIds).stream().collect(Collectors.groupingBy(XhyMemberOffer::getUserId, Collectors.toMap(XhyMemberOffer::getBranchId, e -> e)));
        List<XhyMemberOffer> addOffers = offers.stream().filter(e -> !offerMap.containsKey(e.getUserId()) || !offerMap.get(e.getUserId()).containsKey(e.getBranchId())).collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = jobsService.getByIds(jobIds);
        Map<Integer, String> branchMap = chamberBranchService.getByIds(branchIds);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (!addOffers.isEmpty()) {
            doInWriteBatches(addOffers, memberOfferService::batchInsert);
            List<XhyFormAnswer> formAnswerList = 
            // 任职编号与会员编号共用字段池字段，随答案一起落库（生成编号时已写入 e.memberNo）
            addOffers.stream().map(e -> {
                XhyFormAnswer formAnswer = new XhyFormAnswer();
                formAnswer.setShId(shId);
                formAnswer.setId(SequenceUtils.getLongSequence());
                formAnswer.setRecordId(e.getId());
                formAnswer.setFormId(formConfig.getMemberPool());
                Map<String, List<FormAnswerItem>> ansMap = new HashMap<>();
                ansMap.put(BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(e.getBranchId()), e.getBranchId().toString())));
                ansMap.put(JOB_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(jobMap.get(e.getJobId()).getJobName(), e.getJobId().toString())));
                if (CommonUtil.isNotBlank(e.getMemberNo())) {
                    ansMap.put(MEMBER_NO.getId().toString(), Collections.singletonList(new FormAnswerItem(e.getMemberNo())));
                }
                formAnswer.setAnswer(ansMap);
                return formAnswer;
            }).collect(Collectors.toList());
            doInWriteBatches(formAnswerList, e -> formService.batchInsertAnswer(e));
        }
        List<XhyMemberOffer> updateOffers = offers.stream().filter(e -> offerMap.containsKey(e.getUserId()) && offerMap.get(e.getUserId()).containsKey(e.getBranchId())).collect(Collectors.toList());
        if (!updateOffers.isEmpty()) {
            updateOffers.forEach(e -> {
                e.setId(offerMap.get(e.getUserId()).get(e.getBranchId()).getId());
            });
            doInWriteBatches(updateOffers, memberOfferService::batchUpdate);
            Map<Long, Integer> offerJobMap = updateOffers.stream().collect(Collectors.toMap(XhyMemberOffer::getId, XhyMemberOffer::getJobId));
            List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(shId, formConfig.getOfferForm(), new ArrayList<>(offerJobMap.keySet()));
            formAnswers.forEach(e -> {
                Integer jobId = offerJobMap.get(e.getRecordId());
                e.getAnswer().put(JOB_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(jobMap.get(jobId).getJobName(), jobId.toString())));
            });
            doInWriteBatches(formAnswers, e -> formService.batchUpdateAnswer(e));
        }
    }

    private void dealUser(Integer shId, Map<String, XhyUser> existMobileMap, List<UserFormDto> allUsers, Collection<Long> primaryIds) {
        List<XhyUser> addUsers = new ArrayList<>();
        List<XhyUser> updateUsers = new ArrayList<>();
        Set<Long> ids = new HashSet<>();
        Date now = new Date();
        for (UserFormDto userFormDto : allUsers) {
            if (!ids.add(userFormDto.getUserId())) {
                continue;
            }
            if (existMobileMap.containsKey(userFormDto.getMobile()) || primaryIds.contains(userFormDto.getUserId())) {
                XhyUser user = new XhyUser();
                BeanUtils.copyProperties(userFormDto, user);
                user.setId(userFormDto.getUserId());
                user.setShId(shId);
                user.setUpdateTime(now);
                updateUsers.add(user);
            } else {
                XhyUser user = new XhyUser();
                BeanUtils.copyProperties(userFormDto, user);
                user.setId(userFormDto.getUserId());
                user.setShId(shId);
                user.setCreateTime(now);
                addUsers.add(user);
            }
        }
        doInWriteBatches(addUsers, userService::batchInsert);
        doInWriteBatches(updateUsers, userService::batchUpdate);
    }

    private void dealMemberTag(List<MemberFullInfoDto> importData, Integer shId) {
        List<Long> memberIds = importData.stream().filter(e -> CollUtil.isNotEmpty(e.getTagIds())).map(e -> e.getMember().getMemberId()).filter(Objects::nonNull).collect(Collectors.toList());
        if (memberIds.isEmpty()) {
            return;
        }
        Map<Long, List<Integer>> existMap = tagService.getTagIdsBySubjectIds(shId, memberIds, 1);
        Date now = new Date();
        List<XhyTagSubject> tagSubjectList = importData.stream().flatMap(e -> {
            List<Integer> memberExistTags = existMap.getOrDefault(e.getMember().getMemberId(), new ArrayList<>(0));
            return e.getTagIds().stream().filter(tag -> !memberExistTags.contains(tag)).map(tag -> {
                XhyTagSubject tagSubject = new XhyTagSubject();
                tagSubject.setShId(shId);
                tagSubject.setId(SequenceUtils.getLongSequence());
                tagSubject.setSubjectId(e.getMember().getMemberId());
                tagSubject.setSubjectType(1);
                tagSubject.setCreateTime(now);
                tagSubject.setUpdateTime(now);
                tagSubject.setTagId(tag);
                return tagSubject;
            });
        }).collect(Collectors.toList());
        doInWriteBatches(tagSubjectList, tagService::batchInsert);
    }

    private void dealMemberJob(MemberFormDto memberFormDto, XhyMember member, List<TKJob> jobs, Map<Integer, String> branchMap) {
        if (CollUtil.isEmpty(memberFormDto.getJobId())) {
            return;
        }
        Map<Integer, Integer> jobSortMap = jobs.stream().collect(Collectors.toMap(TKJob::getId, TKJob::getSortOrder));
        List<Integer> jobIds = memberFormDto.getJobId().stream().sorted(Comparator.comparingInt(jobSortMap::get)).collect(Collectors.toList());
        //职务排序
        List<TKJob> jobList = jobs.stream().filter(e -> jobIds.contains(e.getId())).sorted(Comparator.comparing(TKJob::getSortOrder)).collect(Collectors.toList());
        memberService.setMemberJob(member, jobList, branchMap);
    }

    private void dealMemberUsers(List<XhyMemberUser> memberUsers, Integer shId, List<UserVo> concatUsers) {
        //唯一标识 memberId + userId
        //联络人
        Set<String> uniSet = concatUsers.stream().map(e -> e.getMemberId() + "-" + e.getUserId()).collect(Collectors.toSet());
        //过滤已存在的会员用户关联
        memberUsers.removeIf(e -> uniSet.contains(e.getMemberId() + "-" + e.getUserId()));
        Date date = new Date();
        memberUsers.forEach(e -> {
            e.setShId(shId);
            e.setCreateTime(date);
            e.setUpdateTime(date);
            e.setId(SequenceUtils.getLongSequence());
        });
        if (!memberUsers.isEmpty()) {
            doInWriteBatches(memberUsers, memberUserService::batchInsertMemberUser);
        }
    }

    private void addMemberUser(List<UserFormDto> contacts, Integer shId, Long memberId, List<XhyMemberUser> memberUsers) {
        List<XhyMemberUser> cmu = contacts.stream().map(e -> {
            XhyMemberUser memberUser = new XhyMemberUser();
            memberUser.setShId(shId);
            memberUser.setUserId(e.getUserId());
            memberUser.setMemberId(memberId);
            memberUser.setUserType(3);
            return memberUser;
        }).collect(Collectors.toList());
        memberUsers.addAll(cmu);
    }

    private void dealMemberCommittees(List<MemberFullInfoDto> memberInfos, Integer shId) {
        List<Long> memberIds = memberInfos.stream().map(e -> e.getMember().getMemberId()).filter(Objects::nonNull).collect(Collectors.toList());
        if (memberIds.isEmpty()) {
            return;
        }
        //根据会员id获取所有已存在的关注专委会数据
        Map<Long, Map<Integer, Long>> map = memberCommitteeService.getCommitteesByMemberIds(memberIds);
        Date now = new Date();
        List<ZpMemberCommittee> addList = new ArrayList<>();
        List<Long> deleteIds = new ArrayList<>();
        for (MemberFullInfoDto memberInfo : memberInfos) {
            //如果没有填写所属专委会，跳过
            if (memberInfo.getRowIndex() == -1 || CollUtil.isEmpty(memberInfo.getMember().getCommittees())) {
                continue;
            }
            //获取当前会员已关注的专委会
            Map<Integer, Long> exist = map.getOrDefault(memberInfo.getMember().getMemberId(), new HashMap<>());
            //获取待添加的关注专委会数据
            List<ZpMemberCommittee> committeeList = memberInfo.getMember().getCommittees().stream().filter(e -> !exist.containsKey(e)).map(e -> {
                ZpMemberCommittee committee = new ZpMemberCommittee();
                committee.setMemberId(memberInfo.getMember().getMemberId());
                committee.setShId(shId);
                committee.setBranchId(e);
                committee.setId(SequenceUtils.getLongSequence());
                committee.setCreateTime(now);
                committee.setUpdateTime(now);
                return committee;
            }).collect(Collectors.toList());
            //获取待删除的关注专委会
            List<Long> toBeDelete = exist.entrySet().stream().filter(e -> !memberInfo.getMember().getCommittees().contains(e.getKey())).map(Map.Entry::getValue).collect(Collectors.toList());
            deleteIds.addAll(toBeDelete);
            addList.addAll(committeeList);
        }
        doInWriteBatches(addList, memberCommitteeService::batchInsert);
        doInWriteBatches(deleteIds, memberCommitteeService::deleteByIds);
    }

    private void doUpdateMemberFieldValue(List<MemberFullInfoDto> data, Integer shId, Map<Integer, String> branchMap) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<MemberFormDto> memberForms = data.stream().filter(e -> e.getRowIndex() > 0).map(MemberFullInfoDto::getMember).collect(Collectors.toList());
        List<UserFormDto> userForms = data.stream().filter(e -> e.getRowIndex() > 0).map(MemberFullInfoDto::getUser).collect(Collectors.toList());
        //会员表单
        List<XhyFormAnswer> memberFormAnswers = 
        //分支机构比较特殊，需要单独处理
        memberForms.stream().map(e -> {
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setShId(shId);
            formAnswer.setFormId(formConfig.getMemberPool());
            formAnswer.setRecordId(e.getMemberId());
            formAnswer.setAnswer(e.assembleAnswerMap());
            formAnswer.getAnswer().put(BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(e.getBranchId()), e.getBranchId().toString())));
            return formAnswer;
        }).collect(Collectors.toList());
        doInWriteBatches(memberFormAnswers, e -> formService.batchUpsertAnswer(e, true));
        //个人表单
        Set<Long> uniqUserIds = new ConcurrentHashSet<>();
        List<XhyFormAnswer> userFormAnswers = userForms.stream().map(e -> {
            if (!uniqUserIds.add(e.getUserId())) {
                return null;
            }
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setShId(shId);
            formAnswer.setFormId(formConfig.getUserPool());
            formAnswer.setRecordId(e.getUserId());
            formAnswer.setAnswer(e.assembleAnswerMap());
            return formAnswer;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        doInWriteBatches(userFormAnswers, e -> formService.batchUpsertAnswer(e, true));
        //个人表单
        List<XhyFormAnswer> contactFormAnswers = data.stream().filter(e -> e.getRowIndex() > 0).flatMap(e -> e.getContactUserList().stream()).map(e -> {
            if (!uniqUserIds.add(e.getUserId())) {
                return null;
            }
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setShId(shId);
            formAnswer.setFormId(formConfig.getUserPool());
            formAnswer.setRecordId(e.getUserId());
            formAnswer.setAnswer(e.assembleAnswerMap());
            return formAnswer;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        doInWriteBatches(contactFormAnswers, e -> formService.batchUpsertAnswer(e, true));
    }

    private void dealMemberIndustry(List<MemberFullInfoDto> importedMembers, Integer shId) {
        // 只查本次导入涉及单位的行业关系，避免把整个租户的行业数据加载成 Map
        List<Long> importCompanyIds = importedMembers.stream().filter(e -> e.getRowIndex() != -1).map(e -> e.getCompany().getCompanyId()).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, List<Integer>> existMap = industryService.getMiByCompanyIds(shId, importCompanyIds);
        List<ZpMemberIndustry> addMiList = new ArrayList<>();
        Date now = new Date();
        for (MemberFullInfoDto memberFullInfoDto : importedMembers) {
            if (memberFullInfoDto.getRowIndex() == -1) {
                continue;
            }
            List<Integer> industryIds = memberFullInfoDto.getCompany().getIndustryIds();
            if (CollUtil.isEmpty(industryIds)) {
                continue;
            }
            List<Integer> existIndustryIds = existMap.getOrDefault(memberFullInfoDto.getCompany().getCompanyId(), new ArrayList<>());
            for (Integer industryId : industryIds) {
                if (!existIndustryIds.contains(industryId)) {
                    ZpMemberIndustry mi = new ZpMemberIndustry();
                    mi.setShId(shId);
                    mi.setIndustryId(industryId);
                    mi.setCompanyId(memberFullInfoDto.getCompany().getCompanyId());
                    mi.setId(SequenceUtils.getLongSequence());
                    mi.setCreateTime(now);
                    mi.setUpdateTime(now);
                    addMiList.add(mi);
                }
            }
        }
        if (!addMiList.isEmpty()) {
            doInWriteBatches(addMiList, industryService::batchInsert);
        }
    }

    /**
     * 分批执行导入写库动作：切分只为控制单条多语句 SQL 的体积，任何一批失败都直接抛出，
     * 由外层 {@code @Transactional} 整份回滚——不改变导入「全有或全无」的语义。
     */
    private <T> void doInWriteBatches(List<T> list, Consumer<List<T>> action) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        for (List<T> part : Lists.partition(new ArrayList<>(list), IMPORT_WRITE_BATCH_SIZE)) {
            action.accept(part);
        }
    }

    /**
     * 分支机构 + 唯一标识（手机号/单位名称）组成会员匹配键，避免跨分支机构误匹配
     */
    private String memberUniqueKey(Integer branchId, String memberTag) {
        if (StringUtils.isBlank(memberTag)) {
            return memberTag;
        }
        return (branchId != null ? branchId : 0) + "_" + memberTag;
    }

    /**
     * 按会员类型取唯一标识反查已有会员：个人会员只认手机号，单位会员只认单位名称。
     * 两者不互相兜底——导入是文件级单一类型，混导入口已移除，不需要再猜这一行属于哪种主体。
     */
    private void dealMemberIdForUserOrCompany(MemberFullInfoDto data, Map<String, Long> existMemberTagMap, Map<String, Long> existCompanyMap, boolean delegateMode) {
        // 有记录做覆盖
        Integer dataBranchId = data.getMember().getBranchId();
        // bug 7912：代管模式主体唯一，识别键降级为 tag（忽略分支）；普通模式保持 branchId + tag 防跨分支误配
        Integer keyBranchId = delegateMode ? null : dataBranchId;
        boolean personal = data.getMember().getMemberType() == MemberTypeEnum.PERSONAL.getMemberType();
        String uniqueTag = personal ? data.getUser().getMobile() : data.getCompany().getCompanyName();
        if (StringUtils.isNotBlank(uniqueTag)) {
            Long memberId = existMemberTagMap.get(memberUniqueKey(keyBranchId, uniqueTag));
            if (memberId != null) {
                data.getMember().setMemberId(memberId);
                // 单位会员命中后沿用原单位 id，保持单位名称与单位 id 一致
                if (!personal) {
                    data.getCompany().setCompanyId(existCompanyMap.get(uniqueTag));
                }
            }
        }
        //不存在的会员并且没有会员职务，抛出异常
        if (data.getMember().getMemberId() == null && data.getMember().getJobId() == null) {
            throw new ValidateException("第{}行，会员主体不存在系统，请填写会员等级后导入！", data.getRowIndex());
        }
    }

    public void saveFile(MultipartFile file, Integer shId) throws IOException {
        String filename = file.getOriginalFilename();
        String extension = FilenameUtils.getExtension(filename);
        cosClientUtils.uploadFile(file.getBytes(), shId, CosFilePathEnum.EXCEL, extension);
    }

    @Override
    public String getMemberImportExcel(Integer shId, Integer memberType) {
        List<PageFieldBo> memberPageFields = formService.getMemberPageFields(shId, memberType);
        if (memberType == 2) {
            for (PageFieldBo pageField : memberPageFields) {
                if (Objects.equals(pageField.getFlag(), SubjectEnum.DELEGATE_FIELD_FORM.getSubjectType())) {
                    pageField.getFields().removeIf(e -> StaticFieldPool.COMPANY_NAME.getFieldProperty().equals(e.getFieldProperty()));
                }
            }
        }
        List<FormFieldBo> memberFields = memberPageFields.stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
        String note;
        if (memberType == 4) {
            //任职导入必须填写分支机构
            memberFields.stream().filter(e -> e.getFieldProperty().equals(BRANCH_ID.getFieldProperty())).findAny().ifPresent(e -> e.setRequired(true));
            note = "注意：标红为必填项，单元格如果有多条数据统一使用/分割。";
        } else {
            memberFields.removeIf(e -> BRANCH_ID.getFieldProperty().equals(e.getFieldProperty()));
            note = "注意：标红为必填项，单元格如果有多条数据统一使用/分割。联系人可以填写多个，但信息一定要从上到下一一对应";
        }
        List<List<String>> heads = memberFields.stream().sorted(Comparator.comparing(FormFieldBo::getPageId).thenComparing(FormFieldBo::getSortOrder)).map(e -> {
            List<String> head = new ArrayList<>();
            head.add(note);
            head.add(e.getFieldName());
            return head;
        }).collect(Collectors.toList());
        List<String> required = memberFields.stream().filter(FormFieldBo::getRequired).map(FormFieldBo::getFieldName).collect(Collectors.toList());
        //heads.add(Stream.of(note, "管理员").collect(Collectors.toList()));
        //heads.add(Stream.of(note, "会员标签").collect(Collectors.toList()));
        if (memberType == 1) {
            heads.add(Stream.of(note, "拟任职机构").collect(Collectors.toList()));
            heads.add(Stream.of(note, "拟任职职务").collect(Collectors.toList()));
        }
        byte[] bytes = ExcelUtils.writeExcel(new ArrayList<>(0), "导入模板", heads, null, new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                // 当前事件会在 数据设置到poi的cell里面才会回调
                // 判断不是头的情况 如果是fill 的情况 这里会==null 所以用true
                if (BooleanUtils.isTrue(context.getHead())) {
                    // 第一个单元格
                    // 只要不是头 一定会有数据 当然fill 的情况可能要context.getCellDataList() ,这个需要看模板，因为一个单元格会有多个 WriteCellData
                    WriteCellData<?> cellData = context.getFirstCellData();
                    // 这里需要去cellData 获取样式
                    // 很重要的一个原因是 WriteCellStyle 和 dataFormatData绑定的 简单的说 比如你加了 DateTimeFormat
                    // ，已经将writeCellStyle里面的dataFormatData 改了 如果你自己new了一个WriteCellStyle，可能注解的样式就失效了
                    // 然后 getOrCreateStyle 用于返回一个样式，如果为空，则创建一个后返回
                    if (required.contains(cellData.getStringValue())) {
                        WriteCellStyle writeCellStyle = cellData.getOrCreateStyle();
                        WriteFont font = new WriteFont();
                        font.setFontHeightInPoints((short) 14);
                        font.setColor(IndexedColors.RED1.getIndex());
                        writeCellStyle.setWriteFont(font);
                        // 这里需要指定 FillPatternType 为FillPatternType.SOLID_FOREGROUND
                        writeCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
                    }
                }
                // 这样样式就设置好了 后面有个FillStyleCellWriteHandler 默认会将 WriteCellStyle 设置到 cell里面去 所以可以不用管了
            }
        });
        return cosClientUtils.uploadFile(bytes, shId, "导入模板", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public Map<String, Object> offerPreview(MultipartFile file, Integer shId, Integer startRow, Integer linkType) throws IOException {
        List<MemberFullInfoDto> list = new ArrayList<>();
        Map<Integer, Map<String, TKJob>> jobMap = getAllJobMap(shId, 0);
        // bug 8034：代管模式（非独立运营）下分支机构由总会代管、会员主体唯一，
        // 单位会员的会籍可能挂在被代管的分支机构上，任职导入不能只认总会会籍
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        boolean delegateMode = globalConfig != null && Boolean.FALSE.equals(globalConfig.getIndependentBranch());
        //会员标签
        List<XhyTag> tagList = tagService.getTagsByShId(shId);
        Map<String, Integer> branchNameMap = chamberBranchService.getBranchNameMap(shId);
        Map<String, Integer> tagMap = tagList.stream().collect(Collectors.toMap(XhyTag::getTagName, XhyTag::getId, (a, b) -> a));
        //管理员
        List<XhyAdmin> adminList = adminService.getAdminList(shId, 1);
        Map<String, Long> adminMobileMap = adminList.stream().collect(Collectors.toMap(XhyAdmin::getMobile, XhyAdmin::getUserId, (a, b) -> a));
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), new MemberImportNoModelListener(shId, list, startRow, 4, formService, jobMap, branchNameMap, Collections.emptyMap(), adminMobileMap, tagMap));
        read.headRowNumber(startRow);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        list.stream().filter(e -> e.getMember().getBranchId() == null).findAny().ifPresent(e -> {
            throw new ValidateException("第{}行任职机构不能为空", e.getRowIndex());
        });
        list.stream().filter(e -> e.getMember().getJobId() == null).findAny().ifPresent(e -> {
            throw new ValidateException("第{}行职务不能为空", e.getRowIndex());
        });
        list.forEach(e -> {
            e.getMember().setMemberType(1);
        });
        //个人会员手机号唯一，单位会员单位名称唯一
        Set<String> uniqueMobile = new HashSet<>();
        //校验唯一性，一个人可以通过不同的单位在不同的分支机构任职
        for (MemberFullInfoDto fullInfoDto : list) {
            UserFormDto user = fullInfoDto.getUser();
            Integer branchId = fullInfoDto.getMember().getBranchId();
            if (StringUtils.isBlank(user.getMobile())) {
                throw new BizException("手机号不能为空，行号：{}", fullInfoDto.getRowIndex());
            }
            if (linkType == 1 && !uniqueMobile.add(user.getMobile() + "_" + branchId)) {
                throw new BizException("手机号{}重复", user.getMobile());
            }
            if (linkType == 1) {
                continue;
            }
            if (StringUtils.isBlank(user.getCompanyName())) {
                throw new BizException("第{}行未填写单位名称", fullInfoDto.getRowIndex());
            }
            if (!uniqueMobile.add(user.getMobile() + "_" + branchId + "_" + user.getCompanyName())) {
                throw new BizException("手机号{}重复", user.getMobile());
            }
        }
        //校验导入的手机号是否重复
        List<UserFormDto> allUsers = list.stream().flatMap(e -> e.allUsers().stream()).collect(Collectors.toList());
        if (linkType == 2) {
            List<String> companyNames = allUsers.stream().map(UserFormDto::getCompanyName).distinct().collect(Collectors.toList());
            Map<String, Long> companyNameIdMap = companyService.getIdMapByCompanyNames(shId, companyNames);
            Map<Long, List<XhyMember>> companyMemberMap = memberService.getByCompanyIds(shId, new ArrayList<>(companyNameIdMap.values()));
            for (MemberFullInfoDto fullInfoDto : list) {
                UserFormDto user = fullInfoDto.getUser();
                Long companyId = companyNameIdMap.getOrDefault(user.getCompanyName(), 0L);
                user.setCompanyId(companyId);
                Long linkId = -1L;
                if (companyMemberMap.containsKey(companyId)) {
                    List<XhyMember> companyMembers = companyMemberMap.get(companyId);
                    // 优先总会会籍；代管模式下会籍由分支机构代管，找不到总会会籍时回退取该单位的会籍
                    XhyMember member = companyMembers.stream().filter(e -> e.getBranchId() != null && e.getBranchId() == 0).findAny().orElse(null);
                    if (member == null && delegateMode) {
                        member = companyMembers.stream().findFirst().orElse(null);
                    }
                    if (member == null) {
                        throw new BizException("未找到单位：{}的会籍信息", user.getCompanyName());
                    }
                    linkId = member.getId();
                }
                fullInfoDto.setLinkId(linkId);
            }
        } else {
            List<String> mobiles = allUsers.stream().map(UserFormDto::getMobile).collect(Collectors.toList());
            Map<String, XhyUser> userMap = userService.getByMobiles(shId, mobiles);
            List<String> unExists = allUsers.stream().map(UserFormDto::getMobile).filter(mobile -> !userMap.containsKey(mobile)).collect(Collectors.toList());
            if (!unExists.isEmpty()) {
                throw new BizException("手机号：{}不存在系统", String.join(",", unExists));
            }
            List<String> noMemberMobiles = new ArrayList<>();
            Map<Long, XhyUser> userIdMap = userMap.values().stream().collect(Collectors.toMap(XhyUser::getId, e -> e));
            Map<Long, List<XhyMember>> memberMap = memberUserService.getMemberInfoByUserIds(new ArrayList<>(userIdMap.keySet()));
            for (MemberFullInfoDto fullInfoDto : list) {
                XhyUser user = userMap.get(fullInfoDto.getUser().getMobile());
                if (!memberMap.containsKey(user.getId())) {
                    noMemberMobiles.add(user.getMobile());
                    continue;
                }
                XhyMember personMember = memberMap.get(user.getId()).stream().filter(e -> e.getMemberType() == 1).findAny().orElse(null);
                if (personMember == null) {
                    noMemberMobiles.add(user.getMobile());
                    continue;
                }
                fullInfoDto.setLinkId(personMember.getId());
            }
            if (!noMemberMobiles.isEmpty()) {
                throw new BizException("未找到手机号：{} 的个人会籍", String.join(",", noMemberMobiles));
            }
        }
        List<MemberFullInfoDto> merged = list.stream().sorted(Comparator.comparing(MemberFullInfoDto::getRowIndex)).collect(Collectors.toList());
        //保存文件路径,不能就返回null
        saveFile(file, shId);
        String uuid = UUIDGen.getUUID();
        // 只缓存导入落库需要的字段（见 ImportCacheJsonUtils），避免整份表单元数据撑成大 key
        redisUtil.set(uuid, ImportCacheJsonUtils.toJson(merged), 600);
        Map<String, Object> map = Maps.newHashMap();
        map.put("allRowCount", list.size());
        map.put("saveFilePath", uuid);
        return map;
    }

    @Override
    public int offerImport(String filePath, Integer shId) {
        Object cache = redisUtil.get(filePath);
        List<MemberFullInfoDto> importData;
        if (cache != null) {
            try {
                importData = JSON.parseArray(cache.toString(), MemberFullInfoDto.class);
            } catch (JSONException e) {
                // 旧版缓存里可能残留 $ref 引用标记，读不回来时提示重新上传，而不是把底层解析异常抛给前端
                throw new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！");
            }
        } else {
            throw new ValidateException("请重新上传excel文件！");
        }
        //批量处理对象集合
        List<XhyMemberOffer> addOffers = Lists.newArrayList();
        List<XhyMemberOffer> updateOffers = Lists.newArrayList();
        //所有导入的用户
        List<UserFormDto> allUsers = importData.stream().map(MemberFullInfoDto::getUser).collect(Collectors.toList());
        //去重之后的手机号
        List<String> mobiles = allUsers.stream().map(UserFormDto::getMobile).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        //查找已有的手机号
        Map<String, XhyUser> existMobileMap = userService.getByMobiles(shId, mobiles);
        //手机号-> userId的映射，如果db没有这条手机号预设一个新的id
        Map<String, Long> mobileIdMap = mobiles.stream().collect(Collectors.toMap(e -> e, e -> existMobileMap.containsKey(e) ? existMobileMap.get(e).getId() : SequenceUtils.getLongSequence()));
        //设置userId
        for (UserFormDto user : allUsers) {
            user.setUserId(mobileIdMap.get(user.getMobile()));
        }
        List<Long> userIds = allUsers.stream().map(UserFormDto::getUserId).collect(Collectors.toList());
        //已有的任职与人员的映射列表
        List<XhyMemberOffer> existMus = memberOfferService.getByUserIds(userIds);
        //已有的会员与负责人的映射
        Map<Integer, Map<Long, List<XhyMemberOffer>>> existPmuMap = existMus.stream().collect(Collectors.groupingBy(XhyMemberOffer::getBranchId, Collectors.groupingBy(XhyMemberOffer::getUserId)));
        //处理用户数据
        dealUser(shId, existMobileMap, allUsers, existMus.stream().map(XhyMemberOffer::getUserId).collect(Collectors.toList()));
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        for (MemberFullInfoDto data : importData) {
            MemberFormDto memberFormDto = data.getMember();
            data.setShId(shId);
            XhyMemberOffer offer = new XhyMemberOffer();
            UserFormDto user = data.getUser();
            BeanUtils.copyProperties(memberFormDto, offer);
            offer.setShId(shId);
            offer.setMemberId(data.getLinkId());
            offer.setUserId(user.getUserId());
            offer.setJobId(memberFormDto.getJobId().get(0));
            List<XhyMemberOffer> existOffers = existPmuMap.getOrDefault(offer.getBranchId(), new HashMap<>()).get(user.getUserId());
            Long offerId = null;
            if (existOffers != null) {
                XhyMemberOffer exist = existOffers.stream().filter(e -> Objects.equals(data.getLinkId(), e.getMemberId())).findAny().orElse(null);
                offerId = exist == null ? null : exist.getId();
            }
            //会员信息
            if (offerId == null) {
                offer.setId(SequenceUtils.getLongSequence());
                addOffers.add(offer);
            } else {
                offer.setId(offerId);
                updateOffers.add(offer);
            }
            data.getMember().setMemberId(offer.getId());
        }
        if (!addOffers.isEmpty()) {
            memberOfferService.batchInsert(addOffers);
            // 任职导入没有写任职表单答案，这里单独把任职编号写进字段池答案
            addOffers.forEach(e -> offerNoGenerateService.saveNoAnswer(shId, e.getId(), e.getMemberNo()));
        }
        if (!updateOffers.isEmpty()) {
            memberOfferService.batchUpdate(updateOffers);
        }
        //处理自定义字段值
        doUpdateMemberFieldValue(importData, shId, branchMap);
        redisUtil.del(filePath);
        return importData.size();
    }
}
