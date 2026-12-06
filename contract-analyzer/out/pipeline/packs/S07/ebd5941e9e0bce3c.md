# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ebd5941e9e0bce3c`
- routeId: `ebd5941e9e0bce3c`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/admin/activity/importMatchTable`
- resolvedPath: `/admin/activity/importMatchTable`
- controller: `AdminActivityAgendaController`
- handlerSignature: `com.shy.admin.controller.AdminActivityAgendaController#importMatchTable(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,org.springframework.web.multipart.MultipartFile)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java`
- handlerSummary: 导入对阵表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| activityId | queryOrForm | java.lang.Integer | True |  |  |
| groupId | queryOrForm | java.lang.Long | True |  |  |
| roundNum | queryOrForm | java.lang.Integer | True |  |  |
| file | multipart | org.springframework.web.multipart.MultipartFile | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（5 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L194`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L203`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L209`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L194`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L203`、`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L209`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_activity, xhy_activity_round_info, xhy_activity_round_table, xhy_activity_round_table_user, xhy_member, xhy_point_relation, xhy_sign_up_info, xhy_sign_up_request, xhy_sign_up_user, xhy_sign_user_tag, xhy_user, zp_activity_tag, zp_cert, zp_cert_page, zp_cert_page_content
- tablesWritten: xhy_activity_round_info, xhy_activity_round_table, xhy_activity_round_table_user

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_activity_round_table | operation=roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableList) | branch=L245 if (!insertRoundTableList.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L246 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_activity_round_table_user | operation=roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableUserList) | branch=L249 if (!insertRoundTableUserList.isEmpty()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L250 | via=dao-method-heuristic
- #3 | kind=read | sqlOp=SELECT | table=xhy_sign_up_info | operation=signUpInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81 | via=dao-method-heuristic
- #4 | kind=write | sqlOp=DML | table=xhy_activity_round_info | operation=roundInfoMapper.insertSelective(newRoundInfo) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L434 | via=InsertSelectiveMapper.insertSelective
- #5 | kind=read | sqlOp=SELECT | table=xhy_activity | operation=activityMapper.selectByPrimaryKey(activityId) | branch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #6 | kind=read | sqlOp=SELECT | table=xhy_point_relation | operation=pointRelationMapper.selectByExampleLimitOne(example) | branch=L90 if (type == SignUpTypeEnum.TRAINING.getType()) | callSite=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583 | via=dao-method-heuristic
- #7 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=signUpUserMapper.getActivityUserList(searchBo) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659 | dynamicTags=foreach/if
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=signUpUserMapper.getActivityUserList(searchBo) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659 | dynamicTags=foreach/if
- #9 | kind=read | sqlOp=SELECT | table=xhy_member | operation=signUpUserMapper.getActivityUserList(searchBo) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659 | dynamicTags=foreach/if
- #10 | kind=read | sqlOp=SELECT | table=xhy_sign_up_request | operation=signUpUserMapper.getActivityUserList(searchBo) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659 | dynamicTags=foreach/if
- #11 | kind=read | sqlOp=SELECT | table=zp_activity_tag | operation=signUpUserMapper.getActivityUserList(searchBo) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659 | dynamicTags=foreach/if
- #12 | kind=read | sqlOp=SELECT | table=xhy_sign_user_tag | operation=signUpUserMapper.getActivityUserList(searchBo) | callSite=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L407 | xmlEvidence=xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L646-659 | dynamicTags=foreach/if
- #13 | kind=read | sqlOp=SELECT | table=xhy_activity_round_info | operation=roundInfoMapper.selectByExampleLimitOne(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L161 | via=dao-method-heuristic
- #14 | kind=read | sqlOp=SELECT | table=xhy_activity_round_table | operation=roundTableMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L141 | via=SelectByExampleMapper.selectByExample
- #15 | kind=write | sqlOp=DML | table=xhy_activity_round_table | operation=roundTableMapper.updateByExampleSelective(deletedRecord,example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L382 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #16 | kind=write | sqlOp=DML | table=xhy_activity_round_table_user | operation=roundTableUserMapper.updateByExampleSelective(deletedRecord,example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L399 | via=UpdateByExampleSelectiveMapper.updateByExampleSelective
- #17 | kind=read | sqlOp=SELECT | table=xhy_activity_round_table_user | operation=roundTableUserMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L181 | via=SelectByExampleMapper.selectByExample
- #18 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByPrimaryKey(certId) | branch=L102 if (signUpInfo.getCertId() != null) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #19 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | branch=L259 if (cert != null && Boolean.TRUE.equals(needContent)) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335 | via=SelectByExampleMapper.selectByExample
- #20 | kind=read | sqlOp=SELECT | table=zp_cert_page_content | operation=certPageContentMapper.selectByExample(example) | branch=L336 if (withContent && pages != null && !pages.isEmpty()) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L193 if (signUpInfo == null) | snippet=new ValidateException("活动信息异常！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L194
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L202 if (signUpUserList == null || signUpUserList.isEmpty()) | snippet=new ValidateException("该活动报名人数为空！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L203
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L208 if (signUpUserList.isEmpty()) | snippet=new ValidateException("该活动该组报名人数为空！") | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L209
- #4 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L82 if (signUpInfo == null) | snippet=new ValidateException("参数错误-223") | ev=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83
- #5 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L525 if (!headers.contains(eachMustColum)) | snippet=new ValidateException("缺少必要列：{}！",eachMustColum) | ev=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L526
- #6 | type=java.lang.RuntimeException | via=throw | status=200 | branch=L102 if (nowTime < lastStamp) | snippet=new RuntimeException("Clock moved backwards. Refusing to generate id") | ev=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=44 | reason=LLM 源码切片仅保留前 24/44 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_activity_round_table ← operation=roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableList) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L246；branch=L245 if (!insertRoundTableList.isEmpty())
- 表 xhy_activity_round_table_user ← operation=roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableUserList) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L250；branch=L249 if (!insertRoundTableUserList.isEmpty())
- 表 xhy_activity_round_info ← operation=roundInfoMapper.insertSelective(newRoundInfo) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L434
- 表 xhy_activity_round_table ← operation=roundTableMapper.updateByExampleSelective(deletedRecord,example) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L382
- 表 xhy_activity_round_table_user ← operation=roundTableUserMapper.updateByExampleSelective(deletedRecord,example) callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L399

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 7 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminActivityAgendaController sig=importMatchTable(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,org.springframework.web.multipart.MultipartFile) file=xhy-api/src/main/java/com/shy/admin/controller/AdminActivityAgendaController.java#L150-L159 incomingBranch=None
```java
 150:     @PostMapping("importMatchTable")
 151:     @Operation(summary="导入对阵表")
 152:     public Object importMatchTable( @RequestShId Integer shId,
 153:                                     @RequestParam Integer activityId,
 154:                                     @RequestParam Long groupId,
 155:                                     @RequestParam Integer roundNum,
 156:                                     @RequestPart MultipartFile file) {
 157:         Map<String, Object> map = activityRaceRoundService.importMatchTable(shId, activityId, groupId, roundNum, file);
 158:         return ResponseUtil.ok(map);
 159:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=importMatchTable(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,org.springframework.web.multipart.MultipartFile) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L184-L260 incomingBranch=None
```java
 184:     @Override
 185:     public Map<String, Object> importMatchTable(Integer shId, Integer activityId, Long groupId, Integer roundNum,
 186:                                                 MultipartFile file) {
 187:         // 结果集合
 188:         Map<String, Object> map = new HashMap<>(2);
 189: 
 190:         // 查询该活动的报名信息
 191:         XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(activityId.longValue(),
 192:                 SignUpTypeEnum.ACTIVITY.getType());
 193:         if (signUpInfo == null) {
 194:             throw new ValidateException("活动信息异常！");
 195:         }
 196:         // 查询该活动的报名用户
 197:         SignUpSearchBo searchBo = new SignUpSearchBo();
 198:         searchBo.setShId(shId);
 199:         searchBo.setSuId(signUpInfo.getId());
 200:         searchBo.setRegistrationStatus(1);
 201:         List<XhySignUpUser> signUpUserList = signUpUserService.getActivityUserList(searchBo);
 202:         if (signUpUserList == null || signUpUserList.isEmpty()) {
 203:             throw new ValidateException("该活动报名人数为空！");
 204:         }
 205:         // 过滤出该组的报名用户
 206:         signUpUserList = signUpUserList.stream()
 207:                 .filter(e -> Objects.equals(e.getGroupId(), groupId)).collect(Collectors.toList());
 208:         if (signUpUserList.isEmpty()) {
 209:             throw new ValidateException("该活动该组报名人数为空！");
 210:         }
 211: 
 212:         // 制作报名用户的手机号映射用户id
 213:         Map<String, Long> mobileMapUserId = signUpUserList.stream()
 214:                 .collect(Collectors.toMap(XhySignUpUser::getMobile, XhySignUpUser::getUserId, (a, b) -> a));
 215:         // 从excel解析的对阵表记录
 216:         List<ActivityMatchTableBo> matchTableListFromExcel = new ArrayList<>();
 217:         // 错误提示信息列表
 218:         List<String> failList = new ArrayList<>();
 219: 
 220:         // 从excel中读取数据
 221:         try {
 222:             readMatchTableData(file, matchTableListFromExcel, new ArrayList<>(mobileMapUserId.keySet()), failList);
 223:         } catch (Exception e) {
 224:             log.error(e.getMessage());
 225:         }
 226:         // 没有有效数据
 227:         if (matchTableListFromExcel.isEmpty()) {
 228:             map.put("successList", new ArrayList<>());
 229:             map.put("failList", failList);
 230:             return map;
 231:         }
 232:         Date now = new Date();
 233:         // 查询或创建轮次信息
 234:         XhyActivityRoundInfo roundInfo = getOrCreateRaceRoundInfo(shId, activityId, groupId, roundNum, now);
 235:         // 导入成功的对阵记录
 236:         List<ActivityMatchTableBo> successList = new ArrayList<>();
 237:         // 根据excel中读出的对阵记录制作插入的结果集
 238:         List<XhyActivityRoundTableUser> insertRoundTableUserList = new ArrayList<>();
 239:         // 根据excel中读出的对阵结果制作更新结果集
 240:         List<XhyActivityRoundTable> insertRoundTableList = new ArrayList<>();
 241:         setRoundTableAndMatchUserList(shId, roundInfo.getId(), matchTableListFromExcel, mobileMapUserId,
 242:                 insertRoundTableUserList, insertRoundTableList, successList, failList, now);
 243: 
 244:         // 插入对阵桌次
 245:         if (!insertRoundTableList.isEmpty()) {
 246:             roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableList);
 247:         }
 248:         // 插入对阵用户
 249:         if (!insertRoundTableUserList.isEmpty()) {
 250:             roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableUserList);
 251:         }
 252: 
 253:         // 失败信息根据行数升序排列
 254:         failList = failList.stream()
 255:                 .sorted(Comparator.comparingInt(a -> Integer.parseInt(a.substring(1, 2))))
 256:                 .collect(Collectors.toList());
 257:         map.put("successList", successList);
 258:         map.put("failList", failList);
 259:         return map;
 260:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.SignUpInfoServiceImpl sig=getSignUpInfoBySubjectIdAndType(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L73-L111 incomingBranch=None
```java
  73:     /**
  74:      * @param type  1 活动 2 培训  3 考试 4 展会
  75:      */
  76:     @Override
  77:     public XhySignUpInfo getSignUpInfoBySubjectIdAndType(Long subjectId, Integer type) {
  78:         ZPExample example = new ZPExample(XhySignUpInfo.class);
  79:         example.or().andEqualTo("subjectId", subjectId)
  80:                 .andEqualTo("type", type);
  81:         XhySignUpInfo signUpInfo = signUpInfoMapper.selectByExampleLimitOne(example);
  82:         if (signUpInfo == null) {
  83:             throw new ValidateException("参数错误-223");
  84:         }
  85:         signUpInfo.setAuditStatus(1);
  86:         if (type == SignUpTypeEnum.ACTIVITY.getType()) {
  87:             ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), subjectId);
  88:             signUpInfo.setActivityType(activity.getActivityType());
  89:             signUpInfo.setAuditStatus(activity.getAuditStatus());
  90:         } else if (type == SignUpTypeEnum.TRAINING.getType()){
  91:             XhyPointRelation pointRelation = userPointService.findBySubjectId(signUpInfo.getSubjectId(), UserPointEnum.ONLINE_CLASS_ROOM.getAutoType());
  92:             if (pointRelation != null) {
  93:                 signUpInfo.setPointRuleId(pointRelation.getPointRuleId());
  94:             }
  95:         } else if (type == SignUpTypeEnum.EXAM.getType()) {
  96:             XhyPointRelation pointRelation = userPointService.findBySubjectId(signUpInfo.getSubjectId(), UserPointEnum.EXAM.getAutoType());
  97:             if (pointRelation != null) {
  98:                 signUpInfo.setPointRuleId(pointRelation.getPointRuleId());
  99:             }
 100:         }
 101:         //获取证书名称
 102:         if(signUpInfo.getCertId() != null){
 103:             ZpCert cert = certService.getCertById(signUpInfo.getCertId());
 104:             signUpInfo.setCertName(cert == null ? null : cert.getCertName());
 105:         }
 106:         if(signUpInfo.getNeedCertId() != null){
 107:             ZpCert cert = certService.getCertById(signUpInfo.getNeedCertId());
 108:             signUpInfo.setNeedCertName(cert == null ? null : cert.getCertName());
 109:         }
 110:         return signUpInfo;
 111:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.SignUpUserServiceImpl sig=getActivityUserList(com.shy.db.bo.SignUpSearchBo) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L240-L243 incomingBranch=None
```java
 240:     @Override
 241:     public List<XhySignUpUser> getActivityUserList(SignUpSearchBo searchBo) {
 242:         return signUpUserBasicService.getActivityUserList(searchBo);
 243:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=readMatchTableData(org.springframework.web.multipart.MultipartFile,java.util.List,java.util.List,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L439-L537 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [6] role=service depth=2 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=getOrCreateRaceRoundInfo(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.util.Date) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L409-L437 incomingBranch=None
```java
 409:     /**
 410:      * 查询或者创建一个赛事轮次
 411:      *
 412:      * @param shId       商户id
 413:      * @param activityId 活动id
 414:      * @param groupId    分组id
 415:      * @param roundNum   轮次
 416:      * @param now        当前时间
 417:      * @return 赛事轮次信息
 418:      */
 419:     private XhyActivityRoundInfo getOrCreateRaceRoundInfo(Integer shId, Integer activityId, Long groupId, Integer roundNum, Date now) {
 420:         XhyActivityRoundInfo theRoundInfo = getRoundInfo(shId, activityId, groupId, roundNum);
 421:         if (theRoundInfo != null) {
 422:             return theRoundInfo;
 423:         }
 424:         // 新建一个赛事轮次信息
 425:         XhyActivityRoundInfo newRoundInfo = new XhyActivityRoundInfo();
 426:         newRoundInfo.setId(SequenceUtils.getLongSequence());
 427:         newRoundInfo.setShId(shId);
 428:         newRoundInfo.setActivityId(activityId);
 429:         newRoundInfo.setGroupId(groupId);
 430:         newRoundInfo.setRoundNum(roundNum);
 431:         newRoundInfo.setCreateTime(now);
 432:         newRoundInfo.setUpdateTime(now);
 433:         newRoundInfo.setDeleted(false);
 434:         roundInfoMapper.insertSelective(newRoundInfo);
 435: 
 436:         return newRoundInfo;
 437:     }
```

### [7] role=service depth=2 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=setRoundTableAndMatchUserList(java.lang.Integer,java.lang.Long,java.util.List,java.util.Map,java.util.List,java.util.List,java.util.List,java.util.List,java.util.Date) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L262-L338 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [8] role=component depth=3 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=getSignUpInfo(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  35:     @Override
  36:     public ActivitySignUpBo getSignUpInfo(Integer shId, Long activityId) {
  37:         // 与 ActivityService.getById 等价：同为 activityMapper.selectByPrimaryKey
  38:         XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
  39:         return toBo(activity);
  40:     }
```

### [9] role=other depth=3 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getActivityType() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L51-L53 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  51:     public Integer getActivityType() {
  52:         return activityType;
  53:     }
```

### [10] role=other depth=3 class=com.shy.db.spi.activity.ActivitySignUpBo sig=getAuditStatus() file=xhy-biz/xhy-biz-spi/src/main/java/com/shy/db/spi/activity/ActivitySignUpBo.java#L55-L57 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
```java
  55:     public Integer getAuditStatus() {
  56:         return auditStatus;
  57:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.UserPointServiceImpl sig=findBySubjectId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L578-L584 incomingBranch=L90 if (type == SignUpTypeEnum.TRAINING.getType())
```java
 578:     @Override
 579:     public XhyPointRelation findBySubjectId(Long subjectId, Integer subjectType) {
 580:         ZPExample example = new ZPExample(XhyPointRelation.class);
 581:         example.and().andEqualTo("subjectId", subjectId)
 582:                 .andEqualTo("subjectType", subjectType).andEqualTo("deleted", false);
 583:         return pointRelationMapper.selectByExampleLimitOne(example);
 584:     }
```

### [12] role=service depth=3 class=com.shy.db.service.impl.CertServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L463-L466 incomingBranch=L102 if (signUpInfo.getCertId() != null)
```java
 463:     @Override
 464:     public ZpCert getCertById(Integer certId) {
 465:         return certTemplateService.getCertById(certId);
 466:     }
```

### [13] role=service depth=3 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=getActivityUserList(com.shy.db.bo.SignUpSearchBo) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L405-L410 incomingBranch=None
```java
 405:     @Override
 406:     public List<XhySignUpUser> getActivityUserList(SignUpSearchBo searchBo) {
 407:         List<XhySignUpUser> signUpUserList = signUpUserMapper.getActivityUserList(searchBo);
 408:         setDelegateCompanyName(signUpUserList);
 409:         return signUpUserList;
 410:     }
```

### [14] role=service depth=3 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=getRoundInfo(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L144-L162 incomingBranch=None
```java
 144:     /**
 145:      * 查询轮次信息
 146:      *
 147:      * @param shId       商会id
 148:      * @param activityId 活动id
 149:      * @param groupId    分组id
 150:      * @param roundNum   轮次
 151:      * @return 轮次信息
 152:      */
 153:     private XhyActivityRoundInfo getRoundInfo(Integer shId, Integer activityId, Long groupId, Integer roundNum) {
 154:         ZPExample example = new ZPExample(XhyActivityRoundInfo.class);
 155:         example.and()
 156:                 .andEqualTo("shId", shId)
 157:                 .andEqualTo("deleted", 0)
 158:                 .andEqualTo("activityId", activityId)
 159:                 .andEqualTo("groupId", groupId)
 160:                 .andEqualTo("roundNum", roundNum);
 161:         return roundInfoMapper.selectByExampleLimitOne(example);
 162:     }
```

### [15] role=other depth=3 class=com.shy.common.util.SequenceUtils sig=getLongSequence() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125 incomingBranch=None
```java
  95:     /**
  96:      * 产生下一个ID
  97:      *
  98:      * @return long
  99:      */
 100:     public static synchronized long getLongSequence() {
 101:         long nowTime = getNowTime();
 102:         if (nowTime < lastStamp) {
 103:             throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
 104:         }
 105: 
 106:         if (nowTime == lastStamp) {
 107:             // 相同毫秒内，序列号自增
 108:             sequence = (sequence + 1) & MAX_SEQUENCE;
 109:             // 同一毫秒的序列数已经达到最大
 110:             if (sequence == 0L) {
 111:                 nowTime = getNextMill();
 112:             }
 113:         } else {
 114:             // 不同毫秒内，序列号置为0
 115:             sequence = 0L;
 116:         }
 117: 
 118:         lastStamp = nowTime;
 119:         // 时间戳部分
 120:         return (nowTime - START_STAMP) << TIMESTAMP_LEFT
 121:                 // 应用标识部分
 122:                 | appId << APP_LEFT
 123:                 // 序列号部分
 124:                 | sequence;
 125:     }
```

### [16] role=service depth=3 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=getTableListByRoundId(java.lang.Integer,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L125-L142 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=3 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=getMatchedUserIds(java.lang.Integer,java.util.List,java.util.List) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L340-L365 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=3 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=removeRoundTableList(java.lang.Integer,java.util.List,java.util.Date) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L367-L383 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=service depth=3 class=com.shy.db.service.impl.XhyActivityRaceRoundServiceImpl sig=removeRoundTableUsers(java.lang.Integer,java.util.List,java.util.Date) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/XhyActivityRaceRoundServiceImpl.java#L385-L400 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=component depth=4 class=com.shy.db.spi.activity.ActivitySignUpReadSpiImpl sig=toBo(com.shy.db.entity.XhyActivity) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L94-L113 incomingBranch=L86 if (type == SignUpTypeEnum.ACTIVITY.getType())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertById(java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245 incomingBranch=L102 if (signUpInfo.getCertId() != null)
```java
 242:     @Override
 243:     public ZpCert getCertById(Integer certId) {
 244:         return getCertById(certId, false);
 245:     }
```

### [22] role=service depth=4 class=com.shy.db.service.impl.SignUpUserBasicServiceImpl sig=setDelegateCompanyName(java.util.List) file=xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L185-L207 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNowTime() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171 incomingBranch=None
```java
 169:     private static long getNowTime() {
 170:         return System.currentTimeMillis();
 171:     }
```

### [24] role=other depth=4 class=com.shy.common.util.SequenceUtils sig=getNextMill() file=xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167 incomingBranch=L110 if (sequence == 0L)
```java
 161:     private static long getNextMill() {
 162:         long mill = getNowTime();
 163:         while (mill <= lastStamp) {
 164:             mill = getNowTime();
 165:         }
 166:         return mill;
 167:     }
```
