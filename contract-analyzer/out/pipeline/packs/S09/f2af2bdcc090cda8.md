# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::f2af2bdcc090cda8`
- routeId: `f2af2bdcc090cda8`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/admin/user/userAttendList`
- resolvedPath: `/admin/user/userAttendList`
- controller: `AdminMemberController`
- handlerSignature: `com.shy.admin.controller.AdminMemberController#attends(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java`
- handlerSummary: 会员动态列表，按 memberId 查询；year 为空查全部，有值按自然年
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| memberId | query | java.lang.Long | True |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| subjectType | query | java.lang.Integer | False |  |  |
| year | query | java.lang.Integer | False |  |  |
| keyword | query | java.lang.String | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（2 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L399`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L176`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L399`、`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L176`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_continue_education, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, xhy_user_attend, zp_chamber_branch, zp_examination, zp_job, zp_questionnaire, zp_training_course
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.getCompanyAttendList(shId,companyId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds) | branch=L200 if (Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L207 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L89-103 | dynamicTags=choose/foreach/if/when
- #2 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.getUserAttendList(shId,member.getUserId(),subjectType,startTime,endTime,nameUserIds,titleSubjectIds) | branch=L200 else !(Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L214 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72 | dynamicTags=choose/foreach/if/when
- #3 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.getUserAttendList(shId,userId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds) | branch=L194 else !(memberId != null && memberId > 0) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L219 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72 | dynamicTags=choose/foreach/if/when
- #4 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=trainingCourseMapper.selectByExample(example) | branch=L71 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L75 | via=SelectByExampleMapper.selectByExample
- #5 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByExample(example) | branch=L71 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L82 | via=SelectByExampleMapper.selectByExample
- #6 | kind=read | sqlOp=SELECT | table=xhy_continue_education | operation=continueEducationMapper.selectByExample(example) | branch=L71 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L89 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByExample(example) | branch=L332 if (titleService.getSupportedCodes().contains(code)) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L46 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=xhy_member | operation=xhyMemberMapper.selectByPrimaryKey(memberId) | branch=L194 if (memberId != null && memberId > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L57 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=xhy_user_attend | operation=userAttendMapper.selectByExample(example) | branch=L411 if (companyId != null && companyId > 0) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L452 | via=SelectByExampleMapper.selectByExample
- #10 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByExample(example) | branch=L181 if (keywordSearch) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191 | via=SelectByExampleMapper.selectByExample
- #11 | kind=read | sqlOp=SELECT | table=zp_training_course | operation=trainingCourseMapper.selectByExample(example) | branch=L39 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L45 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_examination | operation=examinationMapper.selectByExample(example) | branch=L39 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L51 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_continue_education | operation=continueEducationMapper.selectByExample(example) | branch=L39 switch (code) | callSite=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L57 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=zp_questionnaire | operation=questionnaireMapper.selectByExample(example) | branch=L158 if (titleService.getSupportedCodes().contains(code)) | callSite=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L33 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #16 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserIds(userIds) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239 | dynamicTags=foreach
- #17 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138 | via=SelectByExampleMapper.selectByExample
- #19 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | branch=L55 if (!users.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | branch=L317 if (year != null) | snippet=AssertUtils.error(year == null || year < 2000 || year > 2100,"年份不正确") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L399
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=AssertUtils.error | code=447 | status=200 | snippet=AssertUtils.error((memberId == null || memberId == 0) && (userId == null || userId == 0),"参数错误") | ev=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L176

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=39 | reason=LLM 源码切片仅保留前 24/39 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 20 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminMemberController sig=attends(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L162-L175 incomingBranch=None
```java
 162:     @Operation(summary = "会员动态列表，按 memberId 查询；year 为空查全部，有值按自然年", parameters = {
 163:             @Parameter(name = "subjectType", description = "参与对象类型：1现场活动、6在线培训、7在线考试、8问卷调查、9信息收集、10投票评选、11会员投稿、12供求、14项目合作、15数据上报"),
 164:             @Parameter(name = "year", description = "自然年，不传则不限年份"),
 165:             @Parameter(name = "keyword", description = "搜索词。未选类型按参与者姓名；已选类型按事项标题或参与者姓名")
 166:     })
 167:     @GetMapping("/userAttendList")
 168:     public ApiResult<PageRespVo<UserAttendListVo>> attends(@RequestShId Integer shId,
 169:                                           @RequestParam Long memberId,
 170:                                           @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
 171:                                           @RequestParam(required = false) Integer subjectType, @RequestParam(required = false) Integer year,
 172:                                           @RequestParam(required = false) String keyword) {
 173:         List<UserAttendListVo> attendList = userAttendService.getAttendListByYear(shId, memberId, year, subjectType, page, size, keyword);
 174:         return ApiResult.ok(PageRespVo.page(attendList));
 175:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserAttendServiceImpl sig=getAttendListByYear(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L312-L323 incomingBranch=None
```java
 312:     @Override
 313:     public List<UserAttendListVo> getAttendListByYear(Integer shId, Long memberId, Integer year, Integer subjectType,
 314:                                                       Integer page, Integer size, String keyword) {
 315:         Date startTime = null;
 316:         Date endTime = null;
 317:         if (year != null) {
 318:             Date[] yearRange = buildYearRange(year);
 319:             startTime = yearRange[0];
 320:             endTime = yearRange[1];
 321:         }
 322:         return queryAttendList(shId, memberId, null, page, size, subjectType, startTime, endTime, keyword);
 323:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.UserAttendServiceImpl sig=buildYearRange(java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L398-L402 incomingBranch=L317 if (year != null)
```java
 398:     private Date[] buildYearRange(Integer year) {
 399:         AssertUtils.error(year == null || year < 2000 || year > 2100, "年份不正确");
 400:         Date yearDate = DateUtil.parse(year + "-01-01");
 401:         return new Date[]{DateUtil.beginOfYear(yearDate), DateUtil.endOfYear(yearDate)};
 402:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.UserAttendServiceImpl sig=queryAttendList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.util.Date,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L171-L230 incomingBranch=None
```java
 171:     /**
 172:      * 获取动态列表：传 memberId 时按会员类型查（单位会员按 companyId，个人会员按 userId），或直接传 userId 查询。
 173:      */
 174:     private List<UserAttendListVo> queryAttendList(Integer shId, Long memberId, Long userId, Integer page, Integer size,
 175:                                                    Integer subjectType, Date startTime, Date endTime, String keyword) {
 176:         AssertUtils.error((memberId == null || memberId == 0) && (userId == null || userId == 0), "参数错误");
 177: 
 178:         List<Long> nameUserIds = null;
 179:         List<Long> titleSubjectIds = null;
 180:         boolean keywordSearch = StrUtil.isNotBlank(keyword);
 181:         if (keywordSearch) {
 182:             String searchText = toLikeKeyword(keyword.trim());
 183:             nameUserIds = limitKeywordIds(() -> memberUserSpi.getIdsByUsername(shId, searchText));
 184:             if (subjectType != null) {
 185:                 titleSubjectIds = limitKeywordIds(() -> listSubjectIdsByTitle(shId, subjectType, searchText));
 186:             }
 187:             if (nameUserIds == null && titleSubjectIds == null) {
 188:                 return emptyAttendPage(page, size);
 189:             }
 190:         }
 191: 
 192:         List<XhyUserAttend> list;
 193:         Long companyId = null;
 194:         if (memberId != null && memberId > 0) {
 195:             // 先查会员信息，再 startPage，避免 PageHelper 被会员查询消耗导致不分页
 196:             MemberBo member = getMemberById(memberId);
 197:             if (member == null) {
 198:                 return emptyAttendPage(page, size);
 199:             }
 200:             if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())) {
 201:                 if (member.getCompanyId() == null || member.getCompanyId() <= 0) {
 202:                     return emptyAttendPage(page, size);
 203:                 }
 204:                 companyId = member.getCompanyId();
 205:                 PageHelper.startPage(page, size);
 206:                 // 单位会员：同一参与主体(subjectType+subjectId)只展示最新一条
 207:                 list = userAttendMapper.getCompanyAttendList(shId, companyId, subjectType, startTime, endTime,
 208:                         nameUserIds, titleSubjectIds);
 209:             } else {
 210:                 if (member.getUserId() == null || member.getUserId() <= 0) {
 211:                     return emptyAttendPage(page, size);
 212:                 }
 213:                 PageHelper.startPage(page, size);
 214:                 list = userAttendMapper.getUserAttendList(shId, member.getUserId(), subjectType, startTime, endTime,
 215:                         nameUserIds, titleSubjectIds);
 216:             }
 217:         } else {
 218:             PageHelper.startPage(page, size);
 219:             list = userAttendMapper.getUserAttendList(shId, userId, subjectType, startTime, endTime,
 220:                     nameUserIds, titleSubjectIds);
 221:         }
 222:         if (CollUtil.isEmpty(list)) {
 223:             return toAttendListVos(list);
 224:         }
 225: 
 226:         Map<String, List<XhyUserAttend>> codeMap = list.stream().collect(Collectors.groupingBy(XhyUserAttend::getSubjectTypeCode));
 227:         setTitle(codeMap);
 228:         fillParticipantNames(shId, companyId, list);
 229:         return toAttendListVos(list);
 230:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=toLikeKeyword(java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L353-L356 incomingBranch=L181 if (keywordSearch)
```java
 353:     /** LIKE 通配符转义，避免用户输入 %/_ 匹配全部。 */
 354:     private String toLikeKeyword(String keyword) {
 355:         return keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
 356:     }
```

### [6] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=limitKeywordIds(java.util.function.Supplier) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L344-L351 incomingBranch=L181 if (keywordSearch)
```java
 344:     private List<Long> limitKeywordIds(Supplier<List<Long>> query) {
 345:         PageHelper.startPage(1, KEYWORD_ID_LIMIT, false);
 346:         try {
 347:             return emptyToNull(query.get());
 348:         } finally {
 349:             PageHelper.clearPage();
 350:         }
 351:     }
```

### [7] role=service depth=3 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getIdsByUsername(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L169-L176 incomingBranch=L181 if (keywordSearch)
```java
 169:     @Override
 170:     public List<Long> getIdsByUsername(Integer shId, String keyword) {
 171:         if (shId == null || keyword == null || keyword.trim().isEmpty()) {
 172:             return Collections.emptyList();
 173:         }
 174:         List<Long> userIds = userService.getIdsByUsername(shId, keyword.trim());
 175:         return userIds == null ? Collections.emptyList() : userIds;
 176:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=listSubjectIdsByTitle(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L325-L338 incomingBranch=L184 if (subjectType != null)
```java
 325:     private List<Long> listSubjectIdsByTitle(Integer shId, Integer subjectType, String titleKeyword) {
 326:         UserAttendSubjectTypeEnum typeEnum = UserAttendSubjectTypeEnum.getByType(subjectType);
 327:         if (typeEnum == null || StrUtil.isBlank(typeEnum.getCode())) {
 328:             return Collections.emptyList();
 329:         }
 330:         String code = typeEnum.getCode();
 331:         for (UserAttendTitleSpi titleService : attendTitleServices) {
 332:             if (titleService.getSupportedCodes().contains(code)) {
 333:                 List<Long> subjectIds = titleService.getSubjectIdsByTitle(code, shId, titleKeyword);
 334:                 return subjectIds == null ? Collections.emptyList() : subjectIds;
 335:             }
 336:         }
 337:         return Collections.emptyList();
 338:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=emptyAttendPage(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L358-L364 incomingBranch=L187 if (nameUserIds == null && titleSubjectIds == null)
```java
 358:     private List<UserAttendListVo> emptyAttendPage(Integer page, Integer size) {
 359:         int pageNum = page == null || page < 1 ? 1 : page;
 360:         int pageSize = size == null || size < 1 ? 10 : size;
 361:         Page<UserAttendListVo> empty = new Page<>(pageNum, pageSize);
 362:         empty.setTotal(0);
 363:         return empty;
 364:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=getMemberById(java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L726-L731 incomingBranch=L194 if (memberId != null && memberId > 0)
```java
 726:     /**
 727:      * 按 id 查单个会员：经 SPI 主键直查（不过滤 deleted，与原装配层 getMemberById 语义一致）。
 728:      */
 729:     private MemberBo getMemberById(Long memberId) {
 730:         return memberReadSpi.getById(memberId);
 731:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=toAttendListVos(java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L366-L382 incomingBranch=L222 if (CollUtil.isEmpty(list))
```java
 366:     private List<UserAttendListVo> toAttendListVos(List<XhyUserAttend> list) {
 367:         if (list == null) {
 368:             return Collections.emptyList();
 369:         }
 370:         List<UserAttendListVo> vos = new ArrayList<>(list.size());
 371:         for (XhyUserAttend attend : list) {
 372:             vos.add(toAttendListVo(attend));
 373:         }
 374:         if (list instanceof Page) {
 375:             Page<?> src = (Page<?>) list;
 376:             Page<UserAttendListVo> page = new Page<>(src.getPageNum(), src.getPageSize());
 377:             page.setTotal(src.getTotal());
 378:             page.addAll(vos);
 379:             return page;
 380:         }
 381:         return vos;
 382:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=setTitle(java.util.Map) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L139-L150 incomingBranch=None
```java
 139:     public void setTitle(Map<String, List<XhyUserAttend>> codeMap){
 140:         for(String code : codeMap.keySet()){
 141:             List<XhyUserAttend> list = codeMap.get(code);
 142:             List<Long> subjectIds = list.stream().map(XhyUserAttend::getSubjectId).collect(Collectors.toList());
 143:             Map<Long, String> titleMap = getTitleByCodeAndSubjectId(list.get(0).getShId(), code, subjectIds);
 144:             if(titleMap != null){
 145:                 for(XhyUserAttend attend : list){
 146:                     attend.setTitle(titleMap.getOrDefault(attend.getSubjectId(), ""));
 147:                 }
 148:             }
 149:         }
 150:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.UserAttendServiceImpl sig=fillParticipantNames(java.lang.Integer,java.lang.Long,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L404-L430 incomingBranch=None
```java
 404:     /**
 405:      * 回填参与者姓名。单位会员按主体聚合全部参与者，个人会员为当前记录对应用户。
 406:      */
 407:     private void fillParticipantNames(Integer shId, Long companyId, List<XhyUserAttend> list) {
 408:         if (CollUtil.isEmpty(list)) {
 409:             return;
 410:         }
 411:         if (companyId != null && companyId > 0) {
 412:             fillCompanyParticipantNames(shId, list);
 413:             return;
 414:         }
 415:         List<Long> userIds = list.stream()
 416:                 .map(XhyUserAttend::getUserId)
 417:                 .filter(uid -> uid != null && uid > 0)
 418:                 .distinct()
 419:                 .collect(Collectors.toList());
 420:         if (CollUtil.isEmpty(userIds)) {
 421:             return;
 422:         }
 423:         Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
 424:         for (XhyUserAttend attend : list) {
 425:             UserBo user = userMap.get(attend.getUserId());
 426:             if (user != null && StrUtil.isNotBlank(user.getUsername())) {
 427:                 attend.setParticipantNames(user.getUsername());
 428:             }
 429:         }
 430:     }
```

### [14] role=service depth=4 class=com.shy.db.service.impl.UserAttendServiceImpl sig=emptyToNull(java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L340-L342 incomingBranch=L181 if (keywordSearch)
```java
 340:     private List<Long> emptyToNull(List<Long> ids) {
 341:         return CollUtil.isEmpty(ids) ? null : ids;
 342:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.UserServiceImpl sig=getIdsByUsername(java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L177-L180 incomingBranch=L181 if (keywordSearch)
```java
 177:     @Override
 178:     public List<Long> getIdsByUsername(Integer shId, String keyword) {
 179:         return userQueryService.getIdsByUsername(shId, keyword);
 180:     }
```

### [16] role=component depth=4 class=com.shy.db.service.impl.TrainingAttendTitleProvider sig=getSupportedCodes() file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L98-L101 incomingBranch=L184 if (subjectType != null)
```java
  98:     @Override
  99:     public List<String> getSupportedCodes() {
 100:         return Arrays.asList("training", "exam", "continueEducation");
 101:     }
```

### [17] role=component depth=4 class=com.shy.db.service.impl.QuestionnaireAttendTitleProvider sig=getSupportedCodes() file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L51-L54 incomingBranch=L184 if (subjectType != null)
```java
  51:     @Override
  52:     public List<String> getSupportedCodes() {
  53:         return Collections.singletonList("questionnaire");
  54:     }
```

### [18] role=component depth=4 class=com.shy.db.service.impl.TrainingAttendTitleProvider sig=getSubjectIdsByTitle(java.lang.String,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L65-L96 incomingBranch=L332 if (titleService.getSupportedCodes().contains(code))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=4 class=com.shy.db.service.impl.QuestionnaireAttendTitleProvider sig=getSubjectIdsByTitle(java.lang.String,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L37-L49 incomingBranch=L332 if (titleService.getSupportedCodes().contains(code))
```java
  37:     @Override
  38:     public List<Long> getSubjectIdsByTitle(String code, Integer shId, String titleKeyword) {
  39:         if (shId == null || StrUtil.isBlank(titleKeyword)) {
  40:             return Collections.emptyList();
  41:         }
  42:         ZPExample example = new ZPExample(TkQuestionnaire.class);
  43:         example.and().andEqualTo("shId", shId)
  44:                 .andEqualTo("deleted", 0)
  45:                 .andLike("title", "%" + titleKeyword + "%");
  46:         return questionnaireMapper.selectByExample(example).stream()
  47:                 .map(e -> e.getId().longValue())
  48:                 .collect(Collectors.toList());
  49:     }
```

### [20] role=service depth=4 class=com.shy.db.member.spi.MemberReadSpiImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L51-L58 incomingBranch=L194 if (memberId != null && memberId > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.UserAttendServiceImpl sig=toAttendListVo(com.shy.db.entity.XhyUserAttend) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L384-L396 incomingBranch=L222 if (CollUtil.isEmpty(list))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=4 class=com.shy.db.service.impl.UserAttendServiceImpl sig=getTitleByCodeAndSubjectId(java.lang.Integer,java.lang.String,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L152-L163 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=4 class=com.shy.db.service.impl.UserAttendServiceImpl sig=fillCompanyParticipantNames(java.lang.Integer,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L432-L489 incomingBranch=L411 if (companyId != null && companyId > 0)
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=4 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
