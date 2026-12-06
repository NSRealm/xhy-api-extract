# `POST /mina/wx/signUp/getBatchUserFee` — 批量获取多人报名费用

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a3a43ebba8bb33cf` |
| 声明路径模板 | `/${minaCp.name}/wx/signUp/getBatchUserFee` |
| 解析后路径 | `/mina/wx/signUp/getBatchUserFee` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxSignUpController#getBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.lang.String,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L345-L361` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：103） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 会员端多人报名批量预览费用，沿用单人算价接口按协会和 openId 解析当前登录会员。

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `body` | `batchUserSignFeeDto` | `com.shy.db.dto.BatchUserSignFeeDto` | 是 | - |  |
| `queryOrForm` | `wx_user_openid` | `java.lang.String` | 是 | - |  |

#### 请求对象展开：`batchUserSignFeeDto` (`com.shy.db.dto.BatchUserSignFeeDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `suId` | `java.lang.Long` | 是 | NotNull |  |
| `userFeeList` | `java.util.List<com.shy.db.dto.BatchUserSignFeeItemDto>` | 是 | NotEmpty, Size | 按小程序多人报名列表顺序提交，服务端按同一顺序返回费用结果。 |
| `userFeeList[].userInfo` | `com.shy.common.dto.bizForm.UserFormDto` | 是 | NotNull |  |
| `userFeeList[].userInfo.shId` | `java.lang.Integer` | 否 | - |  |
| `userFeeList[].userInfo.userId` | `java.lang.Long` | 否 | - |  |
| `userFeeList[].userInfo.companyId` | `java.lang.Long` | 否 | - | 指定单位：从单位的员工列表里直接加人时必传（按 id 绑定，不看填报的单位名称）。不传时仍按单位名称匹配（常规编辑，名称改了要重新判断换绑）。 |
| `userFeeList[].userInfo.memberId` | `java.lang.Long` | 否 | - |  |
| `userFeeList[].userInfo.delegateCompany` | `java.lang.Long` | 否 | - |  |
| `userFeeList[].userInfo.directCompanyRegister` | `java.lang.Boolean` | 否 | - |  |
| `userFeeList[].userInfo.isCompanyPre` | `java.lang.Boolean` | 否 | - |  |
| `userFeeList[].userInfo.authStatus` | `java.lang.Boolean` | 否 | - |  |
| `userFeeList[].userInfo.contactTagId` | `java.lang.Integer` | 否 | - |  |
| `userFeeList[].userInfo.isLunarCalendar` | `java.lang.Integer` | 否 | - |  |
| `userFeeList[].userInfo.username` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.mobile` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.companyName` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.companyJob` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.gender` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.birthday` | `java.time.LocalDate` | 否 | - |  |
| `userFeeList[].userInfo.nation` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.nativeCode` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.userRegion` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.education` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.politicGroup` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.idCard` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.nickname` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.socialDuty` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.interest` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.fax` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.telephone` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.email` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.zipCode` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.address` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.bornPlace` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.colleges` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.professional` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.wxNo` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.qq` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.idPhoto` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.idCardPicFront` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.idCardPicBack` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.degree` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.graduateTime` | `java.util.Date` | 否 | - |  |
| `userFeeList[].userInfo.specialStudy` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.onJob` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.specialWork` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.englishName` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.positionalTitles` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.ownAvatar` | `java.lang.String` | 否 | - |  |
| `userFeeList[].userInfo.bankNo` | `java.lang.String` | 否 | - | 银行卡号 |
| `userFeeList[].userInfo.bank` | `java.lang.String` | 否 | - | 开户行 |
| `userFeeList[].userInfo.formAnswers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - |  |
| `userFeeList[].userInfo.formAnswers[].id` | `java.lang.Long` | 否 | - |  |
| `userFeeList[].userInfo.formAnswers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `userFeeList[].userInfo.formAnswers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `userFeeList[].userInfo.formAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `userFeeList[].userInfo.formAnswers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `userFeeList[].userInfo.formAnswers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `userFeeList[].userInfo.formAnswers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `401` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（20 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 401
    },
    "errmsg": {
      "const": "登录过期！"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端多人报名批量费用预览接口，POST /mina/wx/signUp/getBatchUserFee，按 wx_user_openid 与 @RequestUser 解析当前登录会员并校验协会归属。服务层先整批校验参数、直接单位报名开关、代表单位与票种归属，再一次性预取用户/单位/会籍/优惠/代金券只读快照，逐人计算费用并返回 SingleUserSignFeeVo 列表。方法标注 @DataSource(WRITE) 但只读算价，无写库与 Feign 副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后先解析登录） | 执行 loginMapper.selectByExampleLimitOne(example) 按 dto.shId 与 wx_user_openid 解析 zp_login 登录记录。 | zp_login | 登录缺失或与 @RequestUser 不一致时返回业务码 401；login.userId=0 抛 NeedLoginException | `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L352-L358` |
| 2 | 无条件（登录解析通过后执行） | 调用 validateBatchUserFeeRequest 逐项断言 dto、shId、suId、userId、userFeeList、signUpCount、multiRegister，失败即整批抛错。 | BatchUserSignFeeDto | 参数合法则继续；任一断言失败抛 ValidateException（HTTP 200、业务码 447） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L376-L390` |
| 3 | 无条件（参数校验通过后执行） | 以 userMapper.selectByPrimaryKey(userId) 校验登录用户协会归属，以 signUpInfoMapper.selectByPrimaryKey(id) 读取 xhy_sign_up_info 校验报名配置。 | xhy_user, xhy_sign_up_info | 登录用户不属于该协会或报名配置不属于当前协会时抛 ValidateException（447） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L392-L398`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 4 | 无条件（登录与报名配置校验通过后执行） | 按人员项 directCompanyRegister 调用 assertDirectCompanyPreviewAllowed 与 assertDirectCompanyRepresentative 校验单位报名开关、代表单位一致性，并校验多人报名开关与限报人数。 | xhy_sign_up_info, xhy_company | 直接单位报名未开启、审核开启、缺代表单位或混用单位、多人报名关闭或超限时抛 ValidateException（447） | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L399-L414`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L437-L447`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L452-L470` |
| 5 | 无条件（配置校验通过后执行） | collectBatchFeeIds 去重收集票种 id 后，feeMapper.getFeeByIdsWithTypeInfo(batch) 批量读取 xhy_sign_up_fee 与 xhy_fee_type，并校验票种协会/报名事项归属。 | xhy_sign_up_fee, xhy_fee_type | 得到 feeMap；票种越权抛 ValidateException（447），票种已删除/已下线抛 BizException | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L475-L479`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L213-L221`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L481-L490` |
| 6 | 仅在 L365 if (feeIds.isEmpty()) 成立时返回空结果 | 调用 buildEmptyBatchFeeResult 按请求人数构造空 SingleUserSignFeeVo 列表并直接返回。 | SingleUserSignFeeVo | HTTP 200、业务码 0，data 为与人数等长的空费用 VO 列表 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L365-L367`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L512-L518` |
| 7 | 无条件（票种校验通过且存在票种时执行） | prepareBatchUserFeeContext 预取 memberService.getMemberById 与 preloadBatchUsers/preloadBatchCompanyData/preloadBatchMemberData/preloadBatchDiscountData、loadBatchVouchers 等只读快照。 | xhy_member, xhy_member_user, xhy_voucher | 人员循环所需的用户、单位、会籍、优惠、代金券数据一次性装入内存上下文 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L534-L552` |
| 8 | 无条件（只读快照建立后执行） | calculateBatchUserFee 逐人调用 calPersonFees 计算票种与附加费，并用 dealVoucher 从券快照做独立抵扣，无票种人员返回零费用 VO。 | SingleUserSignFeeVo | 得到与请求人员下标一一对应的费用预览列表 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L492-L510` |
| 9 | 无条件（算价完成后执行） | return ResponseUtil.ok(费用列表) 输出批量费用预览结果。 | SingleUserSignFeeVo | HTTP 200、业务码 0，data 为每人费用 VO 数组 | `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L359-L360`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **transaction** `SignUpFeeServiceImpl.getBatchUserFee`：方法标注 @DataSource(DataSourceType.WRITE) 走写库数据源上下文，但仅执行只读算价，不产生真实写库（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L357`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 wx_user_openid → HTTP 200、业务码 443，提示缺少必填请求参数（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- openId 无对应登录记录，或 @RequestUser userId 与登录记录不一致 → HTTP 200、业务码 401（ResponseUtil.unauthorized）（`xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L353-L355`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L79-L81`）
- login.getUserId() == 0（会员端登录态失效） → HTTP 200 异常响应，抛出 NeedLoginException 要求重新登录（`xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L356-L358`）
- 上下文注入缺失（如 @RequestUser 解析抛 NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- dto 为空、shId/suId 缺失或 userId 非法 → HTTP 200、业务码 447，提示对应参数不能为空或未找到登录用户（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L377-L380`）
- userFeeList 为空、signUpCount 非法或超 MAX_BATCH_USER_FEE_COUNT、multiRegister 未开启 → HTTP 200、业务码 447，提示报名人员/人数参数错误或未处于多人报名流程（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L382-L390`）
- 登录用户不属于该协会、报名配置不存在或直接单位报名/代表单位校验不通过 → HTTP 200、业务码 447，提示对应校验失败原因（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L393-L398`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L441-L445`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L460-L468`）
- 所选票种不属于当前报名事项、票种已删除或已下线 → HTTP 200、业务码 447（ValidateException 或 BizException）（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L487-L488`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1263`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1266`）

### 5.4 静态不可判定 / 待核实项

- calPersonFees、preloadBatch* 等方法切片被截断，具体 SQL 与字段映射细节未逐一确认。
- MAX_BATCH_USER_FEE_COUNT 的具体取值未在静态事实中给出。
- 优惠/代金券快照的匹配与每人独立抵扣计算细节位于被截断的方法内部。
- 请求签名校验白名单与开发环境内网免登配置依赖运行环境，静态未完全确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_login` | 无条件 | `loginMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L96` |
| `read` (SELECT) | `xhy_sign_up_fee` | 无条件 | `feeMapper.getFeeByIdsWithTypeInfo(batch)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L219` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L25-34` |
| `read` (SELECT) | `xhy_fee_type` | 无条件 | `feeMapper.getFeeByIdsWithTypeInfo(batch)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L219` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpFeeMapper.xml#L25-34` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L28` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member` | L726 if (!companyIds.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L76` |
| `read` (SELECT) | `xhy_member` | L786 if (!additionalMemberIds.isEmpty()) | `memberMapper.getByMemberIds(memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274` |
| `read` (SELECT) | `xhy_user` | L786 if (!additionalMemberIds.isEmpty()) | `memberMapper.getByMemberIds(memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274` |
| `read` (SELECT) | `xhy_company` | L786 if (!additionalMemberIds.isEmpty()) | `memberMapper.getByMemberIds(memberIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L241` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1266-1274` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `zp_expert_info` | L836 if (!context.companyMemberLogin \|\| multiAttendeePricing \|\| activityUnitAttendeePricing) | `expertInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertQueryServiceImpl.java#L32` |
| `read` (SELECT) | `xhy_user` | L635 if (!idCardOnly.isEmpty()) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L160` |
| `read` (SELECT) | `xhy_user` | L641 if (!matchedKeys.contains(idCard) && matchedKeys.stream().anyMatch(key -> idCard.equalsIgnoreCase(String...) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150` |
| `read` (SELECT) | `xhy_company` | L698 if (!companyNames.isEmpty()) | `companyMapper.getExistCompanyMemberByCompanyNames(shId,companyNames)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L188` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L198-208` |
| `read` (SELECT) | `xhy_member` | L698 if (!companyNames.isEmpty()) | `companyMapper.getExistCompanyMemberByCompanyNames(shId,companyNames)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L188` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L198-208` |
| `read` (SELECT) | `xhy_company_employee_permission` | 无条件 | `companyEmployeePermissionMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L58` |
| `read` (SELECT) | `zp_chamber_discount` | L822 if (context.globalConfig != null && Boolean.TRUE.equals(context.globalConfig.getOpenDiscount())) | `chamberDiscountMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L421` |
| `read` (SELECT) | `xhy_voucher` | 无条件 | `voucherMapper.selectByExample(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/VoucherServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_member_user` | L635 if (!idCardOnly.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L635 if (!idCardOnly.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L635 if (!idCardOnly.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L635 if (!idCardOnly.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L635 if (!idCardOnly.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_pay_invoice_setting` | 无条件 | `settingMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-order/src/main/java/com/shy/db/service/impl/PayInvoiceSettingServiceImpl.java#L50` |
| `read` (SELECT) | `zp_job` | L635 if (!idCardOnly.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.NeedLoginException` | `-` | L356 if (login.getUserId() == 0) | `new NeedLoginException()` | `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L357` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto == null,"批量费用预览参数不能为空！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L377` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto.getShId() == null \|\| dto.getShId() <= 0,"shId不能为空！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L378` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto.getSuId() == null \|\| dto.getSuId() <= 0,"suId不能为空！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L379` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(userId == null \|\| userId <= 0,"未找到当前登录用户！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L380` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(userFeeList),"请传入报名人员信息！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L383` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto.getSignUpCount() == null \|\| dto.getSignUpCount() < 1,"报名人数参数错误！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L384` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto.getSignUpCount() > MAX_BATCH_USER_FEE_COUNT,"一次最多预览{}名报名人员！",MAX_BATCH_USER_FEE_COUNT)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L385` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(userFeeList.size() > dto.getSignUpCount(),"报名人数参数错误！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L388` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Boolean.TRUE.equals(dto.getMultiRegister()),"批量费用预览必须处于多人报名流程！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L389` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(loginUser == null \|\| !Objects.equals(loginUser.getShId(),dto.getShId()),"当前登录用户不属于该协会！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L393` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpInfo == null \|\| Boolean.TRUE.equals(signUpInfo.getDeleted()) \|\| !Objects.equals(signUpInfo.getShId(),dto.getShId()),"未找到当前协会的报名配置！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L397` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (!allDirectCompanyRegister) | `AssertUtils.error(Boolean.FALSE.equals(signUpInfo.getCanMultiRegister()),"当前报名事项未开启多人报名！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L409` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L407 if (!allDirectCompanyRegister) | `AssertUtils.error(multiRegisterLimit != null && multiRegisterLimit > 0 && dto.getSignUpCount() > multiRegisterLimit,"报名人数超过多人报名上限！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L412` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(fee.getShId(),shId) \|\| !Objects.equals(fee.getSuId(),suId),"所选票种不属于当前报名事项！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L487` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L441 if (!Boolean.TRUE.equals(signUpInfo.getCanCompanyRegister())) | `new ValidateException("未开启单位报名！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L442` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L444 if (!Boolean.FALSE.equals(signUpInfo.getCompanyAuditRequired())) | `new ValidateException("单位报名审核开启，请走单位预报名！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L445` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L404 if (hasDirectCompanyRegister) | `AssertUtils.error(companyId == null \|\| companyId <= 0,"请选择代表单位！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L460` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L463 if (!Objects.equals(directCompanyId,companyId)) | `new ValidateException("同一批单位报名必须选择同一个代表单位！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L464` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L404 if (hasDirectCompanyRegister) | `AssertUtils.error(company == null \|\| !Objects.equals(company.getShId(),signUpInfo.getShId()),"代表单位不属于当前协会！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L468` |
| `com.shy.common.exception.BizException` | `-` | L1262 if (fee == null \|\| Boolean.TRUE.equals(fee.getDeleted())) | `new BizException("所选票种已删除，请重新选择！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1263` |
| `com.shy.common.exception.BizException` | `-` | L1265 if (Boolean.FALSE.equals(fee.getOnline())) | `new BizException("所选票种已下线，请重新选择！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1266` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L629 if (requireMobile) | `AssertUtils.error(StringUtils.isBlank(userInfo.getMobile()),"用户手机号不能为空！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L630` |
| `com.shy.common.exception.BizException` | `-` | L1549 if (signUpFee == null) | `new BizException("票种/费用不存在或已失效，请重新选择")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1550` |

- **事务/异步/数据源/缓存**：`@DataSource` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L357`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/103 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxSignUpController#getBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.lang.String,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L345-L361`
- `[L1 service]` `com.shy.db.service.impl.LoginServiceImpl#getByOpenId(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginServiceImpl.java#L89-L97`
- `[L1 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#getBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L354-L371`
- `[L2 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#validateBatchUserFeeRequest(com.shy.db.dto.BatchUserSignFeeDto,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L373-L419`
- `[L2 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#collectBatchFeeIds(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L472-L479`
- `[L2 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#getFeeByIds(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L213-L221`
- `[L2 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#validateBatchFeeOwnership(java.lang.Integer,java.lang.Long,java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L481-L490`
- `[L2 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#buildEmptyBatchFeeResult(int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L512-L518`（条件：`L365 if (feeIds.isEmpty())`）
- `[L2 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#prepareBatchUserFeeContext(com.shy.db.dto.BatchUserSignFeeDto,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext,java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L534-L552`
- `[L2 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#calculateBatchUserFee(com.shy.db.dto.BatchUserSignFeeDto,java.util.Map,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L492-L510`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L3 component]` `com.shy.db.service.support.SignUpInfoQuerySupport#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpInfoQuerySupport.java#L24-L29`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#assertDirectCompanyPreviewAllowed(com.shy.db.entity.XhySignUpInfo,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L434-L447`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#assertDirectCompanyRepresentative(com.shy.db.entity.XhySignUpInfo,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L449-L470`（条件：`L404 if (hasDirectCompanyRegister)`）
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#validateOnlineFees(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1255-L1269`
- `[L3 service]` `com.shy.db.service.impl.MemberServiceImpl#getMemberById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#isActiveCompanyMember(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1091-L1095`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#getSignUpCount(java.lang.Integer)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L1772-L1774`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#copyBatchUserInfos(com.shy.db.dto.BatchUserSignFeeDto)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L554-L563`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#preloadBatchUsers(java.lang.Integer,java.util.List,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext,boolean)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L615-L662`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#preloadBatchCompanyData(java.lang.Integer,java.util.List,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L686-L731`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#preloadBatchMemberData(com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L771-L816`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#preloadBatchDiscountData(java.lang.Integer,java.util.List,com.shy.db.service.impl.SignUpFeeServiceImpl.BatchUserFeeContext)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L818-L844`
- `[L3 service]` `com.shy.db.service.impl.SignUpFeeServiceImpl#loadBatchVouchers(com.shy.db.dto.BatchUserSignFeeDto)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpFeeServiceImpl.java#L867-L877`
