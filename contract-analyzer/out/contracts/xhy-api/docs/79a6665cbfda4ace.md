# `POST /minaAdmin/activity/user/update` — 编辑活动

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `79a6665cbfda4ace` |
| 声明路径模板 | `/minaAdmin/activity/user/update` |
| 解析后路径 | `/minaAdmin/activity/user/update` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaActivityUserController#update(com.shy.db.entity.XhySignUpUser)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L134-L144` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：106） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `modelAttribute` | `recode` | `com.shy.db.entity.XhySignUpUser` | 否 | - |  |

#### 请求对象展开：`recode` (`com.shy.db.entity.XhySignUpUser`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull | 主键id，确定某一活动 |
| `shId` | `java.lang.Integer` | 是 | NotNull | 商会id |
| `suId` | `java.lang.Long` | 否 | - |  |
| `tagId` | `java.lang.Long` | 否 | - |  |
| `requestId` | `java.lang.Long` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - | 人员id |
| `memberId` | `java.lang.Long` | 否 | - | 会员id |
| `companyId` | `java.lang.Long` | 否 | - | 报名单位 |
| `companyMemberId` | `java.lang.Long` | 否 | - | 本场报名单位的有效会员身份；0 表示无单位会籍，历史未记录时为 null。 |
| `companyDelegateSignUp` | `java.lang.Boolean` | 否 | - | 单位报名是否代表单位行使会员单位参会权利；1=投票人，0=普通参会。 |
| `scanCode` | `java.lang.String` | 否 | - |  |
| `reminder` | `java.lang.String` | 否 | - |  |
| `certLevel` | `java.lang.String` | 否 | - |  |
| `scanCodeUrl` | `java.lang.String` | 否 | - |  |
| `registrationTime` | `java.util.Date` | 否 | - | 报名时间 |
| `registrationStatus` | `java.lang.Integer` | 否 | - | 报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5现场支付（待审核） 6 报名成功（现场支付） |
| `drawNo` | `java.lang.Integer` | 否 | - | 抽签号/考号 |
| `passed` | `java.lang.Integer` | 否 | - | 考试是否通过 -1未通过 0待批改  1 已通过 |
| `checkTime` | `java.util.Date` | 否 | - | 签到时间 |
| `checkAdmin` | `java.lang.Long` | 否 | - | 签到管理员 |
| `checkOutTime` | `java.util.Date` | 否 | - | 签退时间 |
| `nameCardPrintTime` | `java.util.Date` | 否 | - | 胸卡打印时间（null 表示未打印） |
| `expireTime` | `java.util.Date` | 否 | - | 到期时间 |
| `checkStatus` | `java.lang.Integer` | 否 | - | 签到状态1-已签到0-未签到 2已签退 |
| `sortOrder` | `java.lang.Integer` | 否 | - | 自定义排序号 |
| `adminNote` | `java.lang.String` | 否 | - | 备注 |
| `deleted` | `java.lang.Integer` | 否 | - | 是否软删除1表示删除 |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |
| `cost` | `java.math.BigDecimal` | 否 | - | 实际支付金额 |
| `mcId` | `java.lang.Long` | 否 | - | 参与报名颁发的证书id |
| `registrationId` | `java.lang.Long` | 否 | - | 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名 |
| `groupId` | `java.lang.Long` | 否 | - | 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名 |
| `signPic` | `java.lang.String` | 否 | - | 手签图片 |
| `isLive` | `java.lang.Boolean` | 否 | - |  |
| `gender` | `java.lang.String` | 否 | - |  |
| `tagName` | `java.lang.String` | 否 | - |  |
| `userType` | `java.lang.Integer` | 否 | - |  |
| `memberType` | `java.lang.Integer` | 否 | - |  |
| `delegateCompanyName` | `java.lang.String` | 否 | - |  |
| `activityTitle` | `java.lang.String` | 否 | - |  |
| `auditStatus` | `java.lang.Integer` | 否 | - |  |
| `feeNames` | `java.lang.String` | 否 | - |  |
| `packageClassHours` | `java.math.BigDecimal` | 否 | - | 继续教育培训套餐：学时（与 {@link com.shy.db.dto.SignUserFeeNameDto#getPackageClassHours()} 同步） |
| `packageStudyCredit` | `java.math.BigDecimal` | 否 | - | 继续教育培训套餐：学分 |
| `packageCourses` | `java.lang.String` | 否 | - | 继续教育培训套餐：课程名称（逗号分隔） |
| `memberName` | `java.lang.String` | 否 | - |  |
| `multiFees` | `java.util.List<com.shy.db.dto.MultiFeeDto>` | 否 | - | 多项缴费明细 |
| `multiFees[].buyNum` | `java.lang.Integer` | 否 | - |  |
| `multiFees[].feeId` | `java.lang.Long` | 否 | - |  |
| `multiFees[].originalFee` | `java.math.BigDecimal` | 否 | - | 票种原价 |
| `multiFees[].changeFee` | `java.math.BigDecimal` | 否 | - | 票种实际支付金额 |
| `multiFees[].totalFee` | `java.math.BigDecimal` | 否 | - | 票种总金额 |
| `multiFees[].discountSource` | `java.lang.String` | 否 | - | 折扣来源 none/member/group |
| `multiFees[].feeName` | `java.lang.String` | 否 | - |  |
| `multiFees[].feeDesc` | `java.lang.String` | 否 | - |  |
| `multiFees[].requestId` | `java.lang.Long` | 否 | - |  |
| `multiFees[].signUserId` | `java.lang.Long` | 否 | - |  |
| `multiFees[].proofUrl` | `java.lang.String` | 否 | - | 上传凭证图片地址 |
| `delegateCompany` | `java.lang.Long` | 否 | - | 单位报名时选择的代表单位；直接单位报名整批共用同一个代表单位，投票人另见 companyDelegateSignUp历史遗留：该列 4.4 版本引入（曾表示「参会代表单位」），当前 4.9 已把单位口径收敛到 companyId，但老版本小程序/历史数据仍依赖 delegateCompany，暂不删除列，观察后随老端全量升级再退场。 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `443` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（14 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 443
    },
    "errmsg": {
      "const": "参数不对"
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：编辑活动报名人信息，POST /minaAdmin/activity/user/update，属管理端接口（需 Bearer 令牌、/minaAdmin 管理端主体校验、请求签名与全局 IP+URI 频控）。控制器以 modelAttribute 绑定 XhySignUpUser recode，id 为空返回 443；否则调 ActivityUserServiceImpl.update（@Transactional）：读 xhy_sign_up_user/xhy_sign_up_info 校验 → 手机号非空时查重 → 遍历表单字段先读 xhy_form_field 再 upsert 写 xhy_form_answer → companyChanged 回填资料快照 → 同步标签 xhy_sign_user_tag → 主键更新 xhy_sign_up_user → companyChanged 时批量更新 xhy_user_attend。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 仅在 L137 if (recode.getId() == null) 成立时触发 | controller 校验 modelAttribute 绑定的 recode.id，为空调用 ResponseUtil.badArgument() 直接返回 | XhySignUpUser.id | 返回 HTTP 200、业务码 443（参数错误），不进入服务层 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L136-L139`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85` |
| 2 | 无条件（id 非空后进入 @Transactional update） | getById 读 xhy_sign_up_user（selectByPrimaryKey）与 xhy_sign_up_info（selectByPrimaryKey）；旧记录为空或 deleted=1 抛 447 | xhy_sign_up_user, xhy_sign_up_info | 得到 old 报名人；不存在时抛 447「未找到报名信息！」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L842-L847`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84` |
| 3 | 无条件（取到 old 报名人后执行） | signUpInfoService.getSignUpInfoById(old.suId) 读 xhy_sign_up_info；为空或 type 非活动报名抛 447 | xhy_sign_up_info | 确认是活动报名；不满足抛 447「未找到活动报名信息！」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L848-L851`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L61` |
| 4 | 无条件（回填 shId/suId/userId/memberId；mobile 非空时进入手机号校验） | 回填归属字段；mobile 非空调 validUserMobile 查 xhy_sign_up_user/xhy_user 判重，重复或待审核抛 447，其余状态软删旧报名单 | xhy_sign_up_user, xhy_user | 手机号冲突抛 447；可覆盖的旧重复报名单被逻辑删除 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L852-L858`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2575-L2590` |
| 5 | 仅在 L867 if (value != null) 成立时触发 | 遍历 formService.getFields 读 xhy_form_field，对 username/mobile/companyName/companyJob 非空字段调 upsertSingleFieldAnswer 定位 xhy_form_answer | xhy_form_field, xhy_form_answer | 逐字段准备答案更新；按 answerId+租户查不到答案抛 447「未找到表单答案！」 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L865-L874`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081-L4085` |
| 6 | 仅在 L867 if (value != null) 成立时触发 | upsertSingleFieldAnswer 处理选项计数/得分/统计/跳题后 answerMapper.updateByPrimaryKeySelective(answer) 更新 xhy_form_answer，并发布 MemberModifyEvent | xhy_form_answer, MemberModifyEvent | 答案与得分落库并发布会员修改事件；得分计算异常抛 447「保存失败，计算得分异常！」 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4132-L4136`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4121-L4124` |
| 7 | 仅在 L877 if (companyChanged) 成立时触发 | 单位名称变化时调 fillRegistrationProfileSnapshot 回填报名资料快照（读 xhy_member/xhy_sign_up_info 等）并重置 companyName | xhy_member, xhy_sign_up_info | 报名资料快照按新单位刷新，供后续写入报名人 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L875-L881`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L232` |
| 8 | 仅在 L270 if (tagIds == null \|\| tagIds.isEmpty()) 成立时触发 | tagIds 为空时 deleteUserTagBySignUserId → userTagMapper.updateByExampleSelective 逻辑删除 xhy_sign_user_tag | xhy_sign_user_tag | 报名人标签全部逻辑删除，回填 tagId 为 null | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L269-L271`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351` |
| 9 | 仅在 L270 else !(tagIds == null \|\| tagIds.isEmpty()) 成立时触发 | 读 xhy_sign_user_tag 现有标签，batchInsertSelectiveWithoutGeneratedKeys 新增、updateByExampleSelective 逻辑删除多余标签，并回填最小 tagId | xhy_sign_user_tag, zp_activity_tag | 标签增删与主标签冗余同步；新增受 L287 if (!addList.isEmpty())、删除受 L293 if (!deleteIds.isEmpty()) 控制 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L272-L305`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288` |
| 10 | 无条件（标签同步完成后执行） | 调 signUpUserService.updateById → signUpUserMapper.updateByPrimaryKeySelective 更新 xhy_sign_up_user（资料、姓名字母、tagId） | xhy_sign_up_user | 报名人资料按主键落库，控制器随后返回 HTTP 200、业务码 0 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L884-L888`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L36-L38` |
| 11 | 仅在 L889 if (companyChanged) 成立时触发 | userAttendWriteService.updateRegistrationCompany 经 UserAttendRegistrationWriteSupport 调 userAttendMapper.batchUpdateSelective 更新 xhy_user_attend 单位 | xhy_user_attend | 参会记录单位与报名人保持一致；批次为空时不写库（L91） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L889-L891`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L92` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：answerMapper.updateByPrimaryKeySelective(answer) 在逐字段答案 upsert（FormServiceImpl#L4134）与统计字段处理（FormServiceImpl#L4785）中写入，均仅在 L867 if (value != null) 时触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785`）
- **db_write** `xhy_sign_user_tag`：userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList)（仅在 L287 if (!addList.isEmpty())）、updateByExampleSelective（仅在 L293 if (!deleteIds.isEmpty())、L270 if (tagIds == null || tagIds.isEmpty())）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351`）
- **db_write** `xhy_sign_up_user`：signUpUserMapper.updateByPrimaryKeySelective(signUpUser) 主键更新报名资料（无分支）；validUserMobile 软删重复手机号报名单亦经该支撑类（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38`）
- **db_write** `xhy_user_attend`：userAttendMapper.batchUpdateSelective(updates) 同步单位，仅在 L91 if (!updates.isEmpty()) 时触发（外层 L889 if (companyChanged)）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L92`）
- **transaction** `ActivityUserServiceImpl.update / FormServiceImpl.upsertSingleFieldAnswer`：两处均标注 @Transactional(rollbackFor=Exception.class)，报名人更新与表单答案 upsert 分别处于独立事务（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L842`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`）
- **event** `MemberModifyEvent`：SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build()) 发布会员资料修改事件，仅在 L867 if (value != null) 时触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`）
- **redis** `Constants.FIELD_OPTION_COUNT + fieldId + ':' + recordId`：dealOptionCounter 以 redisUtil.get/incr 维护选项计数，分别在 L1294 if (diff < 0) 与 L1304 if (diff != 0) 时触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- L137 recode.id 为空 → HTTP 200、业务码 443（ResponseUtil.badArgument）（`xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L137-L138`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- L845 old 为空或 deleted=1 → HTTP 200、业务码 447「未找到报名信息！」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L845-L846`）
- L849 报名信息为空或 type 非 SignUpTypeEnum.ACTIVITY → HTTP 200、业务码 447「未找到活动报名信息！」（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L849-L850`）
- L2576 新手机号已有报名单且 registrationStatus>=1 → HTTP 200、业务码 447「该手机号已报名此活动！」（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2576-L2578`）
- L2580 新手机号已有报名单且 registrationStatus==-1（待审核） → HTTP 200、业务码 447「该手机号已报名活动，处于待审核状态，请前往-活动审核/对公转账页面处理！」（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2580-L2581`）
- L2584 新手机号已有报名单且 registrationStatus==WAIT_PAY_AUDIT（对公待复核） → HTTP 200、业务码 447「该手机号已报名活动，对公转账待审核，请前往-对公转账页面处理！」（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2584-L2585`）
- L4082 按 answerId+字段租户未查到表单答案 → HTTP 200、业务码 447「未找到表单答案！」（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081-L4083`）
- L4121-L4124 答案得分计算抛出异常 → HTTP 200、业务码 447「保存失败，计算得分异常！」（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4121-L4124`）

### 5.4 静态不可判定 / 待核实项

- fillRegistrationProfileSnapshot 源码被截断，内部补写哪些字段/表无法静态确认。
- dealOptionCounter/dealAnswerScore/updateStatAns/dealJump 实现被截断，答案结构与统计写入细节不确定。
- SpringUtil.publishEvent 事件是否同步执行、是否在事务提交后触达会员侧无法静态确认。
- validUserMobile 中 getActUserByMobile 的查询条件（软删/租户/同表单）未完整展示。
- 共 14 处业务码 447 异常未逐条穷举；StatFormulaUtil 解析异常等内部工具分支未展开。
- 表单答案更新依赖 XhyFormAnswer.answer JSON 结构，字段 key 映射规则未静态展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_form_answer` | L4079 if (fieldAnswer.getAnswerId() != null) | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081` |
| `write` (DML) | `xhy_form_answer` | L867 if (value != null) | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134` |
| `write` (DML) | `xhy_sign_user_tag` | L287 if (!addList.isEmpty()) | `userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288` |
| `write` (DML) | `xhy_sign_user_tag` | L293 if (!deleteIds.isEmpty()) | `userTagMapper.updateByExampleSelective(tag,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299` |
| `read` (SELECT) | `xhy_form_answer` | L4079 else !(fieldAnswer.getAnswerId() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271` |
| `read` (SELECT) | `xhy_form_answer` | L867 if (value != null) | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773` |
| `write` (DML) | `xhy_form_answer` | L867 if (value != null) | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785` |
| `read` (SELECT) | `xhy_activity` | L267 if (Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType())) | `activityMapper.selectByPrimaryKey(activityId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L38` |
| `write` (DML) | `xhy_sign_user_tag` | L270 if (tagIds == null \|\| tagIds.isEmpty()) | `userTagMapper.updateByExampleSelective(tag,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351` |
| `read` (SELECT) | `xhy_sign_user_tag` | L270 else !(tagIds == null \|\| tagIds.isEmpty()) | `userTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L342` |
| `read` (SELECT) | `zp_activity_tag` | 无条件 | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L331` |
| `write` (DML) | `xhy_user_attend` | L91 if (!updates.isEmpty()) | `userAttendMapper.batchUpdateSelective(updates)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L92` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84` |
| `read` (SELECT) | `xhy_sign_up_user` | L856 if (signUpUser.getMobile() != null) | `signUpUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L3794` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | L4091 if (answerList.isEmpty()) | `fieldMapper.selectByPrimaryKey(fieldId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470` |
| `read` (SELECT) | `xhy_member` | L877 if (companyChanged) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76` |
| `write` (DML) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.updateByPrimaryKeySelective(signUpUser)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserWriteSupport.java#L38` |
| `read` (SELECT) | `xhy_sign_up_info` | L889 if (companyChanged) | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L28` |
| `read` (SELECT) | `xhy_user_attend` | L889 if (companyChanged) | `userAttendMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendRegistrationWriteSupport.java#L126` |
| `read` (SELECT) | `xhy_user` | L856 if (signUpUser.getMobile() != null) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `read` (SELECT) | `xhy_form_field` | L867 if (value != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111` |
| `read` (SELECT) | `xhy_form_field` | L867 if (value != null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120` |
| `read` (SELECT) | `xhy_form_answer` | L867 if (value != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L845 if (old == null \|\| Objects.equals(old.getDeleted(),1)) | `new ValidateException("未找到报名信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L846` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L849 if (info == null \|\| !Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType())) | `new ValidateException("未找到活动报名信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L850` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1616 if (signUpUser == null) | `new ValidateException("未找到报名人员信息！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1617` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4082 if (answer == null) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4095 if (answerList.isEmpty()) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4104 if (pageAnswers.size() != 1) | `new ValidateException("修改失败！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4109 if (answer == null) | `new ValidateException("参数错误，未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L867 if (value != null) | `new ValidateException("保存失败，计算得分异常！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L267 if (Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType())) | `AssertUtils.error(activity == null,"活动不存在！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L269` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2577 if (exist.getRegistrationStatus() >= 1) | `new ValidateException("该手机号已报名此活动！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2578` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2580 if (exist.getRegistrationStatus() == -1) | `new ValidateException("该手机号已报名活动，处于待审核状态，请前往-活动审核/对公转账页面处理！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2581` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2584 if (exist.getRegistrationStatus() == RegistrationStatusEnum.WAIT_PAY_AUDIT.getStatus()) | `new ValidateException("该手机号已报名活动，对公转账待审核，请前往-对公转账页面处理！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2585` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4774 if (answer == null) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `com.shy.common.exception.BizException` | `-` | L178 if (parser.pos != s.length()) | `new BizException("统计计算公式解析异常：存在多余字符")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179` |
| `com.shy.common.exception.BizException` | `-` | L309 if (pos >= s.length() \|\| s.charAt(pos) != ')') | `new BizException("统计计算公式：括号未闭合")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310` |
| `com.shy.common.exception.BizException` | `-` | L867 if (value != null) | `new BizException("统计计算公式：无法解析的因子")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318` |
| `com.shy.common.exception.BizException` | `-` | L325 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326` |
| `com.shy.common.exception.BizException` | `-` | L332 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333` |
| `com.shy.common.exception.BizException` | `-` | L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) \|\| s.charAt(pos) == '.')) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L842`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/106 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaActivityUserController#update(com.shy.db.entity.XhySignUpUser)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaActivityUserController.java#L134-L144`
- `[L1 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#update(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L841-L893`
- `[L2 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L1613-L1622`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#validUserMobile(com.shy.db.entity.XhySignUpUser,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L664-L667`（条件：`L856 if (signUpUser.getMobile() != null)`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4137`（条件：`L867 if (value != null)`）
- `[L2 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#fillRegistrationProfileSnapshot(com.shy.db.entity.XhySignUpInfo,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L232-L290`（条件：`L877 if (companyChanged)`）
- `[L2 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#updateUserTag(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#updateById(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L124-L127`
- `[L2 service]` `com.shy.db.service.impl.UserAttendWriteServiceImpl#updateRegistrationCompany(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/UserAttendWriteServiceImpl.java#L95-L99`（条件：`L889 if (companyChanged)`）
- `[L3 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147`
- `[L3 service]` `com.shy.db.service.impl.SignUpRegistrationServiceImpl#validUserMobile(com.shy.db.entity.XhySignUpUser,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpRegistrationServiceImpl.java#L2573-L2592`（条件：`L856 if (signUpUser.getMobile() != null)`）
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L3 other]` `com.shy.common.util.FormAnswerUtils#normalizePresentAnswers(java.util.List,java.lang.String,com.shy.common.entity.FormParamLimit)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L75-L88`（条件：`L867 if (value != null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272`（条件：`L4079 else !(fieldAnswer.getAnswerId() != null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getRootField(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669`（条件：`L4091 if (answerList.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309`（条件：`L867 if (value != null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealAnswerScore(com.shy.db.entity.XhyFormAnswer,java.util.List,java.util.List,com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4279-L4305`（条件：`L867 if (value != null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#updateStatAns(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4757-L4786`（条件：`L867 if (value != null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealJump(com.shy.db.entity.XhyFormField,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4139-L4157`（条件：`L867 if (value != null)`）
- `[L3 service]` `com.shy.db.service.impl.CompanyServiceImpl#getIdMapByCompanyNames(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L103-L106`（条件：`L877 if (companyChanged)`）
- `[L3 service]` `com.shy.db.service.impl.MemberServiceImpl#getByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L459-L462`（条件：`L877 if (companyChanged)`）
- `[L3 component]` `com.shy.db.spi.activity.ActivitySignUpReadSpiImpl#getSignUpInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/spi/activity/ActivitySignUpReadSpiImpl.java#L35-L40`（条件：`L267 if (Objects.equals(info.getType(),SignUpTypeEnum.ACTIVITY.getType()))`）
