# `GET /minaAdmin/activity/user/list` — 参与人员列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `938a7fa3cda25cbc` |
| 声明路径模板 | `/minaAdmin/activity/user/list` |
| 解析后路径 | `/minaAdmin/activity/user/list` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaActivityUserController#getList(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L47-L58` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：52） |

> Javadoc: 新增条件过滤

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `activityId` | `java.lang.Integer` | 否 | - |  |
| `query` | `suId` | `java.lang.Long` | 是 | - |  |
| `query` | `registerStatus` | `java.lang.Integer` | 否 | - |  |
| `query` | `checkStatus` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：MinaActivityUserController 的管理端参与人员列表接口（GET /minaAdmin/activity/user/list），需 admin_required 管理端登录与 /minaAdmin 主体校验，并经全局 IP+URI 频控与请求签名。流程为分页联表查询报名人员，列表非空后回填会员、标签、报名表单答案、议程与费用信息，最终返回 list/total；纯读接口，无写库与 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入控制器方法即执行） | getList 接收 shId、suId 等 8 个查询参数，调用 activityUserService.getWxConsoleUsers 后 ResponseUtil.ok 返回 | MinaActivityUserController.getList | 成功返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L50-L57` |
| 2 | 无条件（进入服务方法后执行） | PageHelper.startPage(page,size) 设置分页；keyword 空白则置 null，否则前后拼 % 转为模糊匹配参数 | PageHelper.startPage, keyword | 分页参数生效，keyword 变为 %keyword% 或 null | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L384-L389` |
| 3 | 无条件（分页与关键字处理后执行） | signUpUserMapper.getWxConsoleUsers 联表读 xhy_sign_up_user、xhy_user、xhy_member；返回空列表时直接 return null | xhy_sign_up_user, xhy_user, xhy_member | 得到报名人员列表；空列表时 service 返回 null，接口 data 为 null | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2270-L2273`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L390-L393` |
| 4 | 仅在 L55 if (!users.isEmpty()) 成立时触发 | setMemberInfo 调 memberUserService.getByIdsWithMemberInfo 读 xhy_member_user、xhy_member，回填 memberType、userType、isMember | xhy_member_user, xhy_member | 列表行带上会员类型与是否会员标记 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1282-L1294`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59` |
| 5 | 仅在 L1295 if (withTagInfo) 成立时触发 | setTagInfo 调 tagMapper.selectByExample 读 zp_activity_tag、xhy_sign_user_tag 并回填标签名 | zp_activity_tag, xhy_sign_user_tag | 列表行带上活动标签名称 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityTagReadSpiImpl.java#L23-L26`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314` |
| 6 | 无条件（成员信息回填后执行） | signUpInfoService.getSignUpInfoById(suId) 调 signUpInfoMapper.selectByPrimaryKey 读 xhy_sign_up_info 报名配置 | xhy_sign_up_info | 返回报名配置实体，可能为 null（后续跳过表单回填） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L395-L397` |
| 7 | 仅在 L396 if (signUpInfo != null) 成立时触发 | fillPersonalInfoFromSignFormForList 先清空 username/mobile/companyName 等行字段，再调 fillPersonalInfoFromSignForm 按表单字段回填展示信息 | fillPersonalInfoFromSignFormForList | 列表行展示字段来自报名表单答案（无答案则为空串） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L181-L190`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L139-L163` |
| 8 | 仅在 L157 if (needLoadAnswers) 成立时触发 | setListColumnFormAnswers 加载表单答案，经 FormFieldReadSupport 读 xhy_global_form_config、xhy_form_field（计数字段读 Redis） | xhy_global_form_config, xhy_form_field | 字段答案装载完成，供列表展示字段回填 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| 9 | 无条件（表单回填完成后执行） | setAgendaInfo 读 zp_activity_agenda_user；setFeeInfo 调 getSignUserFeeNameBySignUserIds 读 xhy_sign_user_fee/xhy_sign_up_fee | zp_activity_agenda_user, xhy_sign_user_fee, xhy_sign_up_fee | 列表行带上议程 id 列表与费用、套餐展示字段 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L361-L369`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2199-L2214` |
| 10 | 无条件（数据组装完成后执行） | 将 list 与 PageInfo.of(list).getTotal() 放入 map，controller 通过 ResponseUtil.ok(map) 返回 | ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 含 list 与 total | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L402-L405`, `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L56-L57` |

### 5.2 副作用汇总

- **redis** `Redis FIELD_OPTION_COUNT 表单字段选项计数缓存`：表单字段回填时在字段启用计数且配置了 option 的条件下读取 redisUtil.get(Constants.FIELD_OPTION_COUNT + fieldId + ":" + activityId) 缓存值，仅读不写。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- 请求缺少必填参数 shId 或 suId → 返回 HTTP 200、业务码 443（缺少必填请求参数，GlobeExceptionHandler 兜底）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- page/size 等参数类型转换失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 查询结果列表为空 → 返回 HTTP 200、业务码 0，data 为 null（service 直接 return null）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L391-L393`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`）
- suId 对应的报名配置不存在（signUpInfo 为 null） → 返回 HTTP 200、业务码 0，跳过表单字段回填，其余人员信息正常返回（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L396-L398`）

### 5.4 静态不可判定 / 待核实项

- getWxConsoleUsers 的 XML if 动态条件未展开，过滤细节按参数透传推断
- setListColumnFormAnswers 下层实现切片被截断，答案加载与字段计数细节未完全可见
- setFeeInfo 中培训套餐/课程字段映射实现未展开
- tagMapper 与会员查询的具体过滤条件未在切片中展示

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.getWxConsoleUsers(shId,suId,registerStatus,checkStatus,keyword)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2272` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L705-734` |
| `read` (SELECT) | `xhy_user` | 无条件 | `signUpUserMapper.getWxConsoleUsers(shId,suId,registerStatus,checkStatus,keyword)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2272` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L705-734` |
| `read` (SELECT) | `xhy_member` | 无条件 | `signUpUserMapper.getWxConsoleUsers(shId,suId,registerStatus,checkStatus,keyword)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2272` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpUserMapper.xml#L705-734` |
| `read` (SELECT) | `zp_activity_agenda_user` | 无条件 | `activityAgendaUserMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L366` |
| `read` (SELECT) | `xhy_sign_user_fee` | 无条件 | `signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35` |
| `read` (SELECT) | `xhy_sign_up_fee` | 无条件 | `signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35` |
| `read` (SELECT) | `xhy_training_package` | 无条件 | `signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35` |
| `read` (SELECT) | `xhy_training_package_course` | 无条件 | `signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35` |
| `read` (SELECT) | `zp_training_course` | 无条件 | `signUserFeeMapper.getSignUserFeeNameBySignUserIds(signUserIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2229` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUserFeeMapper.xml#L18-35` |
| `read` (SELECT) | `zp_activity_tag` | L1295 if (withTagInfo) | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L314` |
| `read` (SELECT) | `xhy_global_form_config` | L157 if (needLoadAnswers) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | L396 if (signUpInfo != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_sign_user_tag` | L1295 if (withTagInfo) | `userTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L364` |
| `read` (SELECT) | `xhy_form_field` | L157 if (needLoadAnswers) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/52 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaActivityUserController#getList(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L47-L58`
- `[L1 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#getWxConsoleUsers(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L370-L406`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getWxConsoleUsers(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L639-L642`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#setMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L608-L611`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#fillPersonalInfoFromSignFormForList(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L499-L502`（条件：`L396 if (signUpInfo != null)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#setAgendaInfo(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L766-L773`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#setFeeInfo(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L457-L460`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#getWxConsoleUsers(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2270-L2273`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1277-L1280`
- `[L3 service]` `com.shy.db.service.impl.SignUpFormServiceImpl#fillPersonalInfoFromSignFormForList(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L181-L190`（条件：`L396 if (signUpInfo != null)`）
- `[L3 service]` `com.shy.db.service.impl.ActivityAgendaServiceImpl#getByActUserIdsAndActivityId(java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityAgendaServiceImpl.java#L361-L369`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#setFeeInfo(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2199-L2214`
- `[L4 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#setMemberInfo(java.util.List,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L1282-L1298`
- `[L4 service]` `com.shy.db.service.impl.SignUpFormServiceImpl#fillPersonalInfoFromSignForm(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L135-L179`（条件：`L396 if (signUpInfo != null)`）
- `[L4 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#getSignUserFeeDtoBySignUserIds(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L2227-L2231`
- `[L5 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L138-L142`
- `[L5 component]` `com.shy.db.spi.activity.ActivityTagReadSpiImpl#setTagInfo(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivityTagReadSpiImpl.java#L23-L26`（条件：`L1295 if (withTagInfo)`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#setListColumnFormAnswers(java.lang.Integer,java.lang.Long,java.util.List,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4372-L4399`（条件：`L157 if (needLoadAnswers)`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L396 if (signUpInfo != null)`）
- `[L5 service]` `com.shy.db.service.impl.SignUpFormServiceImpl#joinFormAnswer(java.util.Map,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFormServiceImpl.java#L192-L204`（条件：`L396 if (signUpInfo != null)`）
- `[L6 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdsWithMemberInfo(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L52-L59`
- `[L6 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#setTagInfo(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L237-L265`（条件：`L1295 if (withTagInfo)`）
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldAnswers(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4040-L4052`（条件：`L157 if (needLoadAnswers)`）
