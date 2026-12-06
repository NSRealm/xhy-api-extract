# `POST /admin/activity_user/updateUserTag` — updateUserTag

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5feb17dd21a5fc0c` |
| 声明路径模板 | `/admin/activity_user/updateUserTag` |
| 解析后路径 | `/admin/activity_user/updateUserTag` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminActivityUserController#updateUserTag(com.shy.db.entity.XhySignUpUser)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L164-L168` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `record` | `com.shy.db.entity.XhySignUpUser` | 是 | - |  |

#### 请求对象展开：`record` (`com.shy.db.entity.XhySignUpUser`)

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
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端整体替换报名人员的活动标签。接口要求 admin 主体鉴权，经签名校验，请求体 shId 由管理端登录租户覆盖；服务按 tagIds 是否为空分支：为空则逻辑删除该报名人全部 xhy_sign_user_tag，否则比对已有标签批量新增缺失项、逻辑删除多余项，并用 zp_activity_tag 中 sortOrder 最小的标签回填对象 tagId（仅回填内存，不落库）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器以 @Validated(Valid.Update.class) 接收请求体 XhySignUpUser，TenantBodyShIdAdvice 用登录租户覆盖 shId 后交服务取 tagIds。 | XhySignUpUser | 得到入参记录与 tagIds；校验不通过按全局异常处理返回错误响应 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L164-L168`, `xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L24-L86` |
| 2 | 仅在 L270 if (tagIds == null \|\| tagIds.isEmpty()) 成立时触发 | deleteUserTagBySignUserId：按 signUserId 条件执行 userTagMapper.updateByExampleSelective(tag,example)，将 xhy_sign_user_tag.deleted 置 true。 | xhy_sign_user_tag | 该报名人全部标签关系被逻辑删除 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L345-L352`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351` |
| 3 | 仅在 L270 else !(tagIds == null \|\| tagIds.isEmpty()) 成立时触发 | getSignUserTagBySignUserId 执行 userTagMapper.selectByExample(example) 读取该报名人 deleted=0 的 xhy_sign_user_tag 作为已有标签集合。 | xhy_sign_user_tag | 得到已有标签关系 exist 与 existTagIds | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L339-L343`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L342` |
| 4 | 仅在 L287 if (!addList.isEmpty()) 成立时触发 | 构造缺失标签关系（SequenceUtils.getLongSequence 生成主键）后 userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList) 批量插入 xhy_sign_user_tag。 | xhy_sign_user_tag | 缺失的报名人-标签关系被批量插入 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305` |
| 5 | 仅在 L293 if (!deleteIds.isEmpty()) 成立时触发 | 对入参已移除的标签关系按 id in 条件执行 userTagMapper.updateByExampleSelective(tag,example)，将 xhy_sign_user_tag.deleted 置 true 并更新 updateTime。 | xhy_sign_user_tag | 多余标签关系被逻辑删除 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305` |
| 6 | 无条件（前置校验通过后执行） | getMinTagId 计算冗余标签：多标签时 tagMapper.selectByExample 读取 zp_activity_tag，取 sortOrder 最小者 id 回填 signUpUser.tagId。 | zp_activity_tag | 回填 tagId（未找到为 0）；该回填不写库 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L317-L337`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L331` |
| 7 | 无条件（前置校验通过后执行） | 控制器调用服务后直接 ResponseUtil.ok() 返回，响应体不含业务数据。 | ResponseUtil.ok | HTTP 200、业务码 0，data 为空 | `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L164-L168`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_sign_user_tag`：按 tagIds 差异写 xhy_sign_user_tag：batchInsertSelectiveWithoutGeneratedKeys 新增缺失关系；updateByExampleSelective 将删除项或全部标签逻辑删除（deleted=true）（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351`）

### 5.3 边界条件与异常分支

- tagIds 为 null 或空列表 → 走删除分支，逻辑删除该报名人全部 xhy_sign_user_tag 后返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L345-L352`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305`）
- tagIds 非空且与已有标签完全一致 → addList 与 deleteIds 均为空，仅执行查询不写库，返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305`）
- tagIds 中含 null 元素 → 新增列表过滤 null；若过滤后为空则 getMinTagId 返回 0 并回填 tagId=0，仍返回成功（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L317-L337`）
- tagIds 中的 tagId 在 zp_activity_tag 中不存在 → xhy_sign_user_tag 关系仍被写入；getMinTagId 记录 error 日志并回填 tagId=0（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L331`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288`）
- SequenceUtils 发生时钟回拨（nowTime < lastStamp） → 抛 RuntimeException「Clock moved backwards. Refusing to generate id」，新增标签整体失败（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- XhySignUpUser 的 @Validated(Valid.Update.class) 具体约束未在 digest 中给出，id/shId 是否必填无法确认。
- 回填的 signUpUser.tagId 是否被持久化或在返回中体现，切片未展示（本接口无 xhy_sign_up_user 写库）。
- TenantBodyShIdAdvice 覆盖请求体 shId 的生效条件（是否要求实现 TenantShIdBody）未展开。
- getMinTagId 中 zp_activity_tag.sortOrder 的排序语义与同值处理未在切片中说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_sign_user_tag` | L287 if (!addList.isEmpty()) | `userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L288` |
| `write` (DML) | `xhy_sign_user_tag` | L293 if (!deleteIds.isEmpty()) | `userTagMapper.updateByExampleSelective(tag,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L299` |
| `write` (DML) | `xhy_sign_user_tag` | L270 if (tagIds == null \|\| tagIds.isEmpty()) | `userTagMapper.updateByExampleSelective(tag,example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L351` |
| `read` (SELECT) | `xhy_sign_user_tag` | L270 else !(tagIds == null \|\| tagIds.isEmpty()) | `userTagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L342` |
| `read` (SELECT) | `zp_activity_tag` | 无条件 | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L331` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminActivityUserController#updateUserTag(com.shy.db.entity.XhySignUpUser)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminActivityUserController.java#L164-L168`
- `[L1 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#updateUserTag(com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L267-L305`
- `[L2 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#deleteUserTagBySignUserId(java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L345-L352`（条件：`L270 if (tagIds == null || tagIds.isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#getSignUserTagBySignUserId(java.lang.Long)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L339-L343`（条件：`L270 else !(tagIds == null || tagIds.isEmpty())`）
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L270 else !(tagIds == null || tagIds.isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.ActivityTagServiceImpl#getMinTagId(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityTagServiceImpl.java#L317-L337`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L270 else !(tagIds == null || tagIds.isEmpty())`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
