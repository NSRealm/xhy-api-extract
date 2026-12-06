# `POST /admin/activity/add_v3` — addActivityWithAgendaListNew

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ddaef6bf3c372fad` |
| 声明路径模板 | `/admin/activity/add_v3` |
| 解析后路径 | `/admin/activity/add_v3` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityController#addActivityWithAgendaListNew(com.shy.db.entity.XhyActivity,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityController.java#L120-L136` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：122） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 108 | `audit` | `aop.audit-record` | 拦截活动新增/编辑/审核接口，校验分会归属、租户与审核记录一致性及待审状态，改写 XhyActivity.auditStatus，并在数据库中新增或更新 xhy_audit_record 审核记录；可拦截并阻断非法请求。 |
| 112 | `audit` | `aop.admin-operate-log` | 在业务执行前提取操作摘要并在 finally 中异步记录管理员操作日志（操作人、内容、shId、类型、客户端 IP）；全程异常吞掉并记日志，不会阻断请求也不会修改返回值。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `activity` | `com.shy.db.entity.XhyActivity` | 是 | - |  |

#### 请求对象展开：`activity` (`com.shy.db.entity.XhyActivity`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Integer` | 否 | - | 主键id，确定某一活动 |
| `shId` | `java.lang.Integer` | 是 | NotNull | 商会id |
| `title` | `java.lang.String` | 是 | NotBlank | 活动主题 |
| `thumbImg` | `java.lang.String` | 否 | - | 活动配图；编辑时空串表示清空，未传或 null 表示保留原值。 |
| `foreword` | `java.lang.String` | 否 | - | 活动简介 |
| `activityStartTime` | `java.util.Date` | 否 | - | 活动开始时间 |
| `activityEndTime` | `java.util.Date` | 否 | - | 活动结束时间 |
| `activityAddress` | `java.lang.String` | 否 | - | 活动地址 |
| `organizersIntroduction` | `java.lang.String` | 否 | - | 主办单位介绍 |
| `coOrganizersIntroduction` | `java.lang.String` | 否 | - | 协办单位介绍 |
| `guidanceUnit` | `java.lang.String` | 否 | - |  |
| `sponsor` | `java.lang.String` | 否 | - | 赞助单位 |
| `note` | `java.lang.String` | 否 | - |  |
| `participants` | `java.lang.String` | 否 | - | 参加人员 |
| `publishTime` | `java.util.Date` | 否 | - | 发布时间，或上线时间 |
| `publishStatus` | `java.lang.Integer` | 否 | - | 发布的状态 |
| `orgId` | `java.lang.Integer` | 否 | - | 会员大会指定参与的组织架构 |
| `publicStatus` | `java.lang.Boolean` | 否 | - |  |
| `checkRepeat` | `java.lang.Boolean` | 否 | - | 是否允许重复签到 |
| `checkIn` | `java.lang.Boolean` | 否 | - | 是否开启签到打卡：1开启 0关闭打卡与签到分开处理：扫码即记录、免签名免提交，可重复打卡，不回写 check_status |
| `signUpCardConfig` | `java.lang.String` | 否 | - | 通行证配置 |
| `auditStatus` | `java.lang.Integer` | 否 | - | 活动审核状态 -1: 拒绝 0: 待审核 1: 已通过 |
| `voteClassification` | `java.lang.Long` | 否 | - | 关联表决分组id 默认0无分组 |
| `rejectReason` | `java.lang.String` | 否 | - | 审核拒绝缘由 |
| `onTop` | `java.lang.Boolean` | 否 | - |  |
| `onHot` | `java.lang.Boolean` | 否 | - |  |
| `showRegisters` | `java.lang.Boolean` | 否 | - |  |
| `searchRegisterEnable` | `java.lang.Boolean` | 否 | - |  |
| `showAgenda` | `java.lang.Boolean` | 否 | - |  |
| `showIntro` | `java.lang.Boolean` | 否 | - | 活动介绍入口是否显示（长辈版入口清单用），默认 1 |
| `signupSeniorModeEnable` | `java.lang.Boolean` | 否 | - | 活动报名页长辈版展示开关，默认 0（关闭时走原详情页） |
| `signupSeniorEntryOrder` | `java.lang.String` | 否 | - | 长辈版入口顺序，逗号分隔，元素为内置 key 或 icon:{id} |
| `signupSeniorThemeColor` | `java.lang.String` | 否 | - | 长辈版主色，空表示跟随协会主题色 |
| `showRegistersType` | `java.lang.Boolean` | 否 | - |  |
| `branchPartake` | `java.lang.Boolean` | 否 | - |  |
| `showUserNum` | `java.lang.Boolean` | 否 | - |  |
| `deleted` | `java.lang.Integer` | 否 | - | 是否软删除1表示删除 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `classificationId` | `java.lang.String` | 否 | - | 活动分类 id，多个逗号分隔 |
| `allowDonate` | `java.lang.Integer` | 否 | - | 0-不用捐赠，1-可以捐赠 |
| `branchId` | `java.lang.Integer` | 否 | - | 分会id，默认为0 |
| `activityType` | `java.lang.Integer` | 是 | NotNull | 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事 |
| `undertakerIntroduction` | `java.lang.String` | 否 | - | 承办方介绍 |
| `forbidComment` | `java.lang.Integer` | 否 | - | 1-禁止评论 |
| `tag` | `java.lang.String` | 否 | - | 活动标签 |
| `liveImg` | `java.lang.String` | 否 | - | 活动live现场背景图 |
| `liveCheck` | `java.lang.String` | 否 | - | 是否可以现场直接签到 |
| `gps` | `java.lang.Integer` | 否 | - |  |
| `checkOutGps` | `java.lang.Integer` | 否 | - |  |
| `longitude` | `java.lang.String` | 否 | - |  |
| `latitude` | `java.lang.String` | 否 | - |  |
| `checkRange` | `java.lang.Integer` | 否 | - |  |
| `needRegistration` | `java.lang.Integer` | 否 | - | 0-不用报名，1-需要报名 |
| `needSign` | `java.lang.Integer` | 否 | - |  |
| `article` | `java.lang.String` | 否 | - | 活动预告 |
| `photoStartTime` | `java.util.Date` | 否 | - |  |
| `photoEndTime` | `java.util.Date` | 否 | - |  |
| `preventionAudit` | `java.lang.Boolean` | 否 | - |  |
| `agendaCentralized` | `java.lang.Boolean` | 否 | - | 报名时的活动环节(议程)是否集中显示 1:集中显示 0:分开显示 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（22 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 0
    },
    "errmsg": {
      "const": "成功"
    },
    "data": {
      "type": "object",
      "additionalProperties": true,
      "x-observedMapKeys": [
        "id",
        "messageNotice"
      ]
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端新增活动（含议程）接口，admin_required：需 Bearer 会话、管理端主体校验、@RequestShId/@RequestUser 注入租户与操作人，并受 @AdminOperateLog、@AuditOperate 及签名/请求体过滤链约束。核心在 @Transactional 的 addActivityWithAgenda 中落库：写 xhy_activity、报名配置与表单、组织者、免责声明、议程、现场、费用、腾讯会议、跳转、分组，初始化 zp_activity_resource 与积分关系，最后更新活动并发布微信码生成事件。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器（@Validated 入参）覆盖 shId/createUserId 后调用 addActivityWithAgenda：activityMapper.insertSelective(activity) 写入 xhy_activity，随后 signUpInfoMapper.insertSelective 写入 xhy_sign_up_info | xhy_activity, xhy_sign_up_info | 活动主记录与报名配置主键生成，suId 回填活动 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityController.java#L120-L130`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1203-L1207` |
| 2 | 仅在 L207 if (!fieldList.isEmpty()) 及 L214 if (!pageList.isEmpty()) 成立时触发 | dealForm/createForm 调用 formMapper.insertSelective(form) 写 xhy_form，并批量写入 xhy_form_field 与 xhy_form_page | xhy_form, xhy_form_field, xhy_form_page | 报名表单、字段、分页落库，formId/expertForm 回填报名配置 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208` |
| 3 | 仅在 L58 if (exist == null) 或 L58 else !(exist == null) 或 L65 if (setting.getCompanyDiscount() == null) 成立时触发 | savePayForNewActivity 对 zp_pay_invoice_setting 按存在与否 insertSelective 或 updateByPrimaryKeySelective，companyDiscount 为空时 clearCompanyDiscount | zp_pay_invoice_setting | 活动收款/发票设置写入或更新 | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L58-L66` |
| 4 | 仅在 L1212 if (activity.getOrganizersConfigs() != null && !activity.getOrganizersConfigs().isEmpty()) 成立时触发 | organizersConfigService.batchInsert 过滤 organizersName 非空后调用 organizersConfigMapper.batchInsertSelective(configs) 写入 zp_activity_organizers_config | zp_activity_organizers_config | 组织者自定义配置批量落库 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1211-L1216`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityOrganizersConfigServiceImpl.java#L29-L39` |
| 5 | 仅在活动信息不存在且免责声明/报名须知/取消须知非空（L1473 if 分支）或活动信息已存在（L1472 else !(activityInfo == null)）时触发 | saveOrUpdateDisclaimer 按 xhy_activity_info 是否存在调用 activityInfoMapper.insertSelective 插入或 updateDisclaimerAndNotice 更新 | xhy_activity_info | 免责声明、报名须知、取消须知写入或更新 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1470-L1497` |
| 6 | 仅在 L1600 if (agendaList != null && !agendaList.isEmpty()) 成立时触发 | addAgendaIfNecessary 补 shId/activityId/主键后 activityAgendaMapper.batchInsertSelectiveWithoutGeneratedKeys(agendaList) 写入 zp_activity_agenda | zp_activity_agenda | 议程批量落库；赛事类型发布态无议程则抛 447 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1589-L1610`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L409-L412` |
| 7 | 仅在 L1579 if (activity.getActivityLive() != null) 及 L1613 if (activity.getFeeList() != null && !activity.getFeeList().isEmpty()) 各自成立时触发 | addLiveIfNecessary 以 activityLiveMapper.insertSelective 写 zp_activity_live；addActivityFeeIfNecessary 批量写 xhy_sign_up_fee | zp_activity_live, xhy_sign_up_fee | 现场信息与报名费用批量落库 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1578-L1587`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1612-L1627` |
| 8 | 仅在 L1571 if (tencentMeeting != null) 成立，或活动类型为考级/棋类且非复制时按 L1551 if (existJumpSetting == null)/L1551 else !(existJumpSetting == null) 分支触发 | addTencentMeetingIfNecessary 调 tencentMeetingService.create 写 zp_tencent_meeting；addOrUpdateJumpIfNecessary 按存在与否写 zp_activity_jump | zp_tencent_meeting, zp_activity_jump | 腾讯会议配置与活动跳转配置落库；考级缺跳转配置抛 447 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1569-L1576`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1554` |
| 9 | 仅在 L1516 if (groupList != null && !groupList.isEmpty()) 成立时触发 | addGroupIfNecessary 对支持分组的活动类型补 id/shId/suId 后 groupMapper.batchInsertSelectiveWithoutGeneratedKeys(groupList) 写入 xhy_sign_up_group | xhy_sign_up_group | 报名分组批量落库；发布态无分组抛 447 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1506-L1527` |
| 10 | 无条件（前置校验通过后执行） | initActivityResource 以 @DataSource(WRITE) 调用 activityResourceMapper.batchInsertSelective(resourceList) 批量写入 zp_activity_resource | zp_activity_resource | 活动资源初始化数据落库 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L573`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L582` |
| 11 | 仅在 L596 if (userPointEnum != null)、L607 if (relation == null)、L613 if (!relation.getPointRuleId().equals(pointRuleId)) 成立时触发 | addPointRelation 先 clearPointRelation 清理，再按需 pointRelationMapper.insertSelective 或 updateByPrimaryKeySelective 写 xhy_point_relation | xhy_point_relation | 活动积分关系清理/新增/更新完成 | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L596-L615` |
| 12 | 仅在 L244 if (activity.getId() != null) 成立时触发（首页图标批量写入）；活动主表更新与事件发布随主流程执行 | activityMapper.updateByPrimaryKeySelective 更新 xhy_activity，homeIconMapper.batchInsertSelective 写 xhy_home_icon，并发布 WxCodeGenEvent 异步生成微信码 | xhy_activity, xhy_home_icon | 事务提交后返回活动 id，接口返回 map{id,messageNotice=0}、HTTP 200、业务码 0 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1239-L1244`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L276` |

### 5.2 副作用汇总

- **db_write** `xhy_activity`：activityMapper.insertSelective(activity) 插入活动主记录；activityMapper.updateByPrimaryKeySelective(activity) 在末尾更新同一活动（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1205`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1239`）
- **db_write** `xhy_sign_up_info`：signUpInfoMapper.insertSelective(signUpInfo) 新增活动报名配置并回填 suId（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1272`）
- **db_write** `xhy_form`：formMapper.insertSelective(form) 创建报名表单与专家表单（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166`）
- **db_write** `xhy_form_field`：fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) 批量写入表单字段（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208`）
- **db_write** `xhy_form_page`：pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) 批量写入表单分页（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215`）
- **db_write** `zp_pay_invoice_setting`：settingMapper.insertSelective/updateByPrimaryKeySelective 维护发票设置，companyDiscount 为空时 clearCompanyDiscount（`xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L60`, `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L63`）
- **db_write** `zp_activity_organizers_config`：organizersConfigMapper.batchInsertSelective(configs) 批量写入活动组织者配置（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityOrganizersConfigServiceImpl.java#L38`）
- **db_write** `xhy_activity_info`：activityInfoMapper.insertSelective(activityInfo) 或 updateDisclaimerAndNotice(...) 维护免责声明/报名须知（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1485`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1489`）
- **db_write** `zp_activity_agenda`：activityAgendaMapper.batchInsertSelectiveWithoutGeneratedKeys(agendaList) 批量写入活动议程（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L411`）
- **db_write** `zp_activity_live`：activityLiveMapper.insertSelective(activityLive) 写入活动现场信息（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1585`）
- **db_write** `xhy_sign_up_fee`：feeMapper.batchInsertSelectiveWithoutGeneratedKeys(activity.getFeeList()) 批量写入报名费用（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1625`）
- **db_write** `zp_tencent_meeting`：tencentMeetingMapper.insertSelective(meeting) 写入活动腾讯会议配置（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L71`）
- **db_write** `zp_activity_jump`：activityJumpMapper.insertSelective/updateByPrimaryKeySelective 维护活动跳转配置（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1554`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1558`）
- **db_write** `xhy_sign_up_group`：groupMapper.batchInsertSelectiveWithoutGeneratedKeys(groupList) 批量写入报名分组（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1525`）
- **db_write** `zp_activity_resource`：activityResourceMapper.batchInsertSelective(resourceList) 初始化活动资源数据（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L582`）
- **db_write** `xhy_point_relation`：pointRelationMapper.clearPointRelation/insertSelective/updateByPrimaryKeySelective 维护活动积分规则关系（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612`）
- **db_write** `xhy_home_icon`：homeIconMapper.batchInsertSelective(targetList) 批量写入活动首页工具栏图标（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L276`）
- **transaction** `ActivityServiceImpl.addActivityWithAgenda`：@Transactional(rollbackFor = Exception.class) 包裹活动创建全流程；initActivityResource 另标注 @DataSource(WRITE)（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1186`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L573`）
- **event** `WxCodeGenEvent`：applicationContext.publishEvent(new WxCodeGenEvent(shId, WX_CODE_ACTIVITY, id)) 在事务提交后异步生成活动微信码（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1243`）

### 5.3 边界条件与异常分支

- 赛事类型且 publishStatus == 1 但 agendaList 为空 → 返回 HTTP 200、业务码 447，ValidateException「未添加赛事项目，活动无法发布上线！」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1592-L1596`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 活动类型为考级且 activityJump 为空 → 返回 HTTP 200、业务码 447，ValidateException「请配置跳转内容！」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1531-L1539`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- 支持分组的活动类型且 publishStatus == 1 但 groupList 为空 → 返回 HTTP 200、业务码 447，ValidateException「未添加赛事分组，活动无法发布上线！」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1507-L1514`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 报名缴费时段未成对填写、格式非 HH:mm 或结束时间不晚于开始时间 → 返回 HTTP 200、业务码 447，RegPayTimeUtils 抛出对应 ValidateException（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L49-L55`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L104-L105`）
- 活动自动发证条件 certAwardCondition 不属于 0/1/3 → 返回 HTTP 200、业务码 447，「活动自动发证条件不正确」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1380`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 同一活动已存在腾讯会议配置时再次添加 → 返回 HTTP 200、业务码 447，ValidateException「活动腾讯会议配置已存在，请勿重复添加！」（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L64-L65`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 设置模板不存在、所属与当前身份不符或活动类别与模板不符 → 返回 HTTP 200、业务码 447（模板不存在或无权查看/模板所属与当前身份不符/模板活动类别与当前创建类型不符）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578-L586`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- @RequestShId/@RequestUser 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- digest 源码切片仅保留 24/120 个方法，saveNewActivitySettings、initSignUpInfoFromAddPage、dealForm 等内部细节未完整展示。
- xhy_home_icon 批量写入的确切调用入口在截断切片中，仅能确认 branch=L244 if (activity.getId() != null)。
- xhy_form_field/xhy_form_page 写入点来自 FormServiceImpl 闭包，具体由哪个上层方法触发未在切片中展示。
- WxCodeGenEvent 的监听方与微信码生成/COS 上传为异步外部调用，digest 未给出细节。
- initActivityResource 的 @DataSource(WRITE) 与主事务是否同一数据源未在 digest 中说明。
- 共 26 条 businessThrows，仅择要列出关键分支，其余校验收敛在各自步骤与 summary 中。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_activity` | 无条件 | `activityMapper.insertSelective(activity)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1205` |
| `write` (DML) | `xhy_activity` | 无条件 | `activityMapper.updateByPrimaryKeySelective(activity)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1239` |
| `write` (DML) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.insertSelective(signUpInfo)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1272` |
| `write` (DML) | `zp_activity_organizers_config` | L1212 if (activity.getOrganizersConfigs() != null && !activity.getOrganizersConfigs().isEmpty()) | `organizersConfigMapper.batchInsertSelective(configs)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityOrganizersConfigServiceImpl.java#L38` |
| `write` (DML) | `xhy_activity_info` | L1473 if (CommonUtil.isNotBlank(activity.getDisclaimer()) \|\| CommonUtil.isNotBlank(activity.getRegistrationNot...) | `activityInfoMapper.insertSelective(activityInfo)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1485` |
| `write` (UPDATE) | `xhy_activity_info` | L1472 else !(activityInfo == null) | `activityInfoMapper.updateDisclaimerAndNotice(activityInfo.getId(),activity.getDisclaimer(),activity.getRegistrationNotice(),activity.getCanc...` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1489` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityInfoMapper.xml#L18-25` |
| `write` (DML) | `zp_activity_live` | L1579 if (activity.getActivityLive() != null) | `activityLiveMapper.insertSelective(activityLive)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1585` |
| `write` (DML) | `xhy_sign_up_fee` | L1613 if (activity.getFeeList() != null && !activity.getFeeList().isEmpty()) | `feeMapper.batchInsertSelectiveWithoutGeneratedKeys(activity.getFeeList())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1625` |
| `write` (DML) | `xhy_sign_up_group` | L1516 if (groupList != null && !groupList.isEmpty()) | `groupMapper.batchInsertSelectiveWithoutGeneratedKeys(groupList)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1525` |
| `write` (DML) | `zp_activity_resource` | 无条件 | `activityResourceMapper.batchInsertSelective(resourceList)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L582` |
| `write` (DML) | `xhy_point_relation` | L607 if (relation == null) | `pointRelationMapper.insertSelective(relation)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L612` |
| `write` (DML) | `xhy_point_relation` | L613 if (!relation.getPointRuleId().equals(pointRuleId)) | `pointRelationMapper.updateByPrimaryKeySelective(relation)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L615` |
| `read` (SELECT) | `xhy_sign_up_info` | L1253 if (oldId != null) | `signUpInfoMapper.selectByPrimaryKey(oldSignUp.getId())` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1283` |
| `write` (DML) | `xhy_sign_up_info` | L1253 if (oldId != null) | `signUpInfoMapper.insertSelective(signUpInfo)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1300` |
| `write` (DML) | `xhy_form` | 无条件 | `formMapper.insertSelective(form)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L166` |
| `read` (SELECT) | `xhy_activity_info` | 无条件 | `activityInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1502` |
| `write` (DML) | `zp_activity_agenda` | L1600 if (agendaList != null && !agendaList.isEmpty()) | `activityAgendaMapper.batchInsertSelectiveWithoutGeneratedKeys(agendaList)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L411` |
| `write` (DML) | `zp_tencent_meeting` | L1571 if (tencentMeeting != null) | `tencentMeetingMapper.insertSelective(meeting)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L71` |
| `write` (DML) | `zp_activity_jump` | L1551 if (existJumpSetting == null) | `activityJumpMapper.insertSelective(activityJump)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1554` |
| `write` (DML) | `zp_activity_jump` | L1551 else !(existJumpSetting == null) | `activityJumpMapper.updateByPrimaryKeySelective(activityJump)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1558` |
| `read` (SELECT) | `zp_activity_resource` | 无条件 | `activityResourceMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L569` |
| `write` (UPDATE) | `xhy_point_relation` | L596 if (userPointEnum != null) | `pointRelationMapper.clearPointRelation(subjectId,userPointEnum.getAutoType())` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L597` / XML `xhy-biz/xhy-biz-point/src/main/resources/com/shy/db/dao/XhyPointRelationMapper.xml#L17-23` |
| `read` (SELECT) | `xhy_point_relation` | L603 else !(pointRuleId == null) | `pointRelationMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L583` |
| `read` (SELECT) | `xhy_sign_up_info` | L1253 if (oldId != null) | `signUpInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L81` |
| `read` (SELECT) | `xhy_form` | L1285 if (signUpInfo.getFormId() != null) | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `write` (DML) | `xhy_home_icon` | L244 if (activity.getId() != null) | `homeIconMapper.batchInsertSelective(targetList)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L276` |
| `write` (DML) | `zp_pay_invoice_setting` | L58 if (exist == null) | `settingMapper.insertSelective(setting)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L60` |
| `write` (DML) | `zp_pay_invoice_setting` | L58 else !(exist == null) | `settingMapper.updateByPrimaryKeySelective(setting)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L63` |
| `write` (UPDATE) | `zp_pay_invoice_setting` | L65 if (setting.getCompanyDiscount() == null) | `settingMapper.clearCompanyDiscount(exist.getId())` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L66` / XML `xhy-biz/xhy-biz-order/src/main/resources/com/shy/db/dao/ZpPayInvoiceSettingMapper.xml#L22-27` |
| `read` (SELECT) | `zp_tencent_meeting` | L62 if (Objects.equals(2,meeting.getType())) | `tencentMeetingMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L96` |
| `read` (SELECT) | `zp_activity_jump` | 无条件 | `activityJumpMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1566` |
| `read` (SELECT) | `xhy_activity` | L86 if (type == SignUpTypeEnum.ACTIVITY.getType()) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `read` (SELECT) | `xhy_activity_setting_template` | L230 if (activity.getSettingTemplateId() != null) | `templateMapper.selectByExampleLimitOne(buildOwnedExample(id,shId))` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L577` |
| `read` (SELECT) | `xhy_home_icon` | L244 if (activity.getId() != null) | `homeIconMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L65` |
| `write` (DML) | `xhy_form_field` | L207 if (!fieldList.isEmpty()) | `fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208` |
| `read` (SELECT) | `zp_pay_invoice_setting` | 无条件 | `settingMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L50` |
| `read` (SELECT) | `xhy_static_form_field` | 无条件 | `staticFormFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L309` |
| `read` (SELECT) | `zp_pay_mch` | 无条件 | `payMchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L61` |
| `read` (SELECT) | `zp_pay_mch` | 无条件 | `payMchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayMchServiceImpl.java#L69` |
| `read` (SELECT) | `zp_training_course` | L1571 if (tencentMeeting != null) | `courseMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1594 if (activity.getPublishStatus() != null && activity.getPublishStatus() == 1) | `new ValidateException("未添加赛事项目，活动无法发布上线！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1595` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1538 if (Objects.equals(activity.getActivityType(),ActivityTypeEnum.LEVEL_EXAMINATION.getType())) | `new ValidateException("请配置跳转内容！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1539` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1512 if (activity.getPublishStatus() != null && activity.getPublishStatus() == 1) | `new ValidateException("未添加赛事分组，活动无法发布上线！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1513` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1253 if (oldId != null) | `AssertUtils.error(signUpInfo == null,"报名信息不存在！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1284` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3,"活动自动发证条件不正确")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1380` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L49 if (start == null \|\| end == null) | `new ValidateException("报名时段需同时填写开始和结束时间！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L50` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L54 if (!startTime.isBefore(endTime)) | `new ValidateException("报名时段的结束时间必须晚于开始时间！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L55` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1305 if (oldId != null) | `AssertUtils.error(signUpInfo == null,"未找到原活动报名配置！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1312 if (sourceFormId != null) | `AssertUtils.error(form == null \|\| !activity.getShId().equals(form.getShId()),"报名表单无效")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1314` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L64 if (exist != null) | `new ValidateException("活动腾讯会议配置已存在，请勿重复添加！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/TencentMeetingServiceImpl.java#L65` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L82 if (signUpInfo == null) | `new ValidateException("参数错误-223")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L83` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L230 if (activity.getSettingTemplateId() != null) | `AssertUtils.error(!row.getBelongType().equals(belongType),"模板所属与当前身份不符")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L585` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L230 if (activity.getSettingTemplateId() != null) | `AssertUtils.error(!row.getActivityType().equals(activityType),"模板活动类别与当前创建类型不符")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L586` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L225 if (toLocation == null \|\| toSubjectId == null) | `new ValidateException("目标工具栏位置或主体id不能为空！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L226` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L104 if (!TIME_PATTERN.matcher(value).matches()) | `new ValidateException("报名时段的" + label + "时间格式不正确，应为 HH:mm！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L105` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L230 if (activity.getSettingTemplateId() != null) | `AssertUtils.notNull(id,"id")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L575` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L230 if (activity.getSettingTemplateId() != null) | `AssertUtils.notNull(shId,"shId")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L576` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L230 if (activity.getSettingTemplateId() != null) | `AssertUtils.error(row == null,"模板不存在或无权查看")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L578` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1287 if (form != null) | `AssertUtils.error(formId == null \|\| formId <= 0,"未找到表单信息！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L366` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1287 if (form != null) | `AssertUtils.error(form == null,"未找到表单信息！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L368` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1571 if (tencentMeeting != null) | `AssertUtils.error(course == null,"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1571 if (tencentMeeting != null) | `AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1186`), `@DataSource` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L573`), `@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L221`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1243`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/122 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityController#addActivityWithAgendaListNew(com.shy.db.entity.XhyActivity,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityController.java#L120-L136`
- `[L1 service]` `com.shy.db.service.impl.ActivityServiceImpl#addActivityWithAgenda(com.shy.db.entity.XhyActivity,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1186-L1247`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#addSignUpInfo(com.shy.db.entity.XhyActivity,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1249-L1275`
- `[L2 service]` `com.shy.db.service.impl.ActivityOrganizersConfigServiceImpl#batchInsert(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityOrganizersConfigServiceImpl.java#L29-L39`（条件：`L1212 if (activity.getOrganizersConfigs() != null && !activity.getOrganizersConfigs().isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#saveOrUpdateDisclaimer(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1470-L1497`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#addAgendaIfNecessary(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1589-L1610`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#addLiveIfNecessary(com.shy.db.entity.XhyActivity,java.util.Date)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1578-L1587`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#addActivityFeeIfNecessary(com.shy.db.entity.XhyActivity,java.util.Date,boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1612-L1627`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#addTencentMeetingIfNecessary(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1569-L1576`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#addOrUpdateJumpIfNecessary(com.shy.db.entity.XhyActivity,boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1529-L1546`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#addGroupIfNecessary(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1506-L1527`
- `[L2 service]` `com.shy.db.service.impl.ActivityResourceServiceImpl#initActivityResource(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityResourceServiceImpl.java#L572-L583`
- `[L2 service]` `com.shy.db.service.impl.UserPointServiceImpl#addPointRelation(java.lang.Integer,java.lang.Long,com.shy.common.enums.UserPointEnum)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L601-L618`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#addSignUpInfoWhenCopyActivity(java.lang.Integer,com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1277-L1302`（条件：`L1253 if (oldId != null)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.service.impl.ActivitySettingTemplateServiceImpl#saveNewActivitySettings(com.shy.db.entity.XhyActivity,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivitySettingTemplateServiceImpl.java#L225-L283`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#resolveAdminPrincipalQuietly()` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1461-L1468`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#initSignUpInfoFromAddPage(com.shy.db.entity.XhyActivity,com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1322-L1392`
- `[L3 other]` `com.shy.db.util.RegPayTimeUtils#assertValidConfig(com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/util/RegPayTimeUtils.java#L34-L60`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#dealForm(com.shy.db.entity.XhyActivity,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1304-L1320`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#createForm(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L163-L168`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#savePayForNewActivity(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1394-L1417`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#findByActivityId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1499-L1503`
- `[L3 service]` `com.shy.db.service.impl.ActivityAgendaServiceImpl#batchInsert(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L409-L412`（条件：`L1600 if (agendaList != null && !agendaList.isEmpty())`）
