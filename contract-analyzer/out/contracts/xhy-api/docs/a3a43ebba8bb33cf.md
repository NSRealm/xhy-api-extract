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
| 行为复杂度 | `COMPLEX`（调用闭包方法数：101） |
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
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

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

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/101 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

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
