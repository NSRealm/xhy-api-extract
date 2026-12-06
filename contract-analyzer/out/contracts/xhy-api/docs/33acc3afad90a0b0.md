# `POST /mina/wx/user/addContact` — 添加联络人

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `33acc3afad90a0b0` |
| 声明路径模板 | `/${minaCp.name}/wx/user/addContact` |
| 解析后路径 | `/mina/wx/user/addContact` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxUserController#addContact(com.shy.common.dto.bizForm.UserFormDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java#L321-L327` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：89） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `contact` | `com.shy.common.dto.bizForm.UserFormDto` | 是 | - |  |

#### 请求对象展开：`contact` (`com.shy.common.dto.bizForm.UserFormDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `userId` | `java.lang.Long` | 否 | - |  |
| `companyId` | `java.lang.Long` | 否 | - | 指定单位：从单位的员工列表里直接加人时必传（按 id 绑定，不看填报的单位名称）。不传时仍按单位名称匹配（常规编辑，名称改了要重新判断换绑）。 |
| `memberId` | `java.lang.Long` | 否 | - |  |
| `delegateCompany` | `java.lang.Long` | 否 | - |  |
| `directCompanyRegister` | `java.lang.Boolean` | 否 | - |  |
| `isCompanyPre` | `java.lang.Boolean` | 否 | - |  |
| `authStatus` | `java.lang.Boolean` | 否 | - |  |
| `contactTagId` | `java.lang.Integer` | 否 | - |  |
| `isLunarCalendar` | `java.lang.Integer` | 否 | - |  |
| `username` | `java.lang.String` | 否 | - |  |
| `mobile` | `java.lang.String` | 否 | - |  |
| `companyName` | `java.lang.String` | 否 | - |  |
| `companyJob` | `java.lang.String` | 否 | - |  |
| `gender` | `java.lang.String` | 否 | - |  |
| `birthday` | `java.time.LocalDate` | 否 | - |  |
| `nation` | `java.lang.String` | 否 | - |  |
| `nativeCode` | `java.lang.String` | 否 | - |  |
| `userRegion` | `java.lang.String` | 否 | - |  |
| `education` | `java.lang.String` | 否 | - |  |
| `politicGroup` | `java.lang.String` | 否 | - |  |
| `idCard` | `java.lang.String` | 否 | - |  |
| `nickname` | `java.lang.String` | 否 | - |  |
| `socialDuty` | `java.lang.String` | 否 | - |  |
| `interest` | `java.lang.String` | 否 | - |  |
| `fax` | `java.lang.String` | 否 | - |  |
| `telephone` | `java.lang.String` | 否 | - |  |
| `email` | `java.lang.String` | 否 | - |  |
| `zipCode` | `java.lang.String` | 否 | - |  |
| `address` | `java.lang.String` | 否 | - |  |
| `bornPlace` | `java.lang.String` | 否 | - |  |
| `colleges` | `java.lang.String` | 否 | - |  |
| `professional` | `java.lang.String` | 否 | - |  |
| `wxNo` | `java.lang.String` | 否 | - |  |
| `qq` | `java.lang.String` | 否 | - |  |
| `idPhoto` | `java.lang.String` | 否 | - |  |
| `idCardPicFront` | `java.lang.String` | 否 | - |  |
| `idCardPicBack` | `java.lang.String` | 否 | - |  |
| `degree` | `java.lang.String` | 否 | - |  |
| `graduateTime` | `java.util.Date` | 否 | - |  |
| `specialStudy` | `java.lang.String` | 否 | - |  |
| `onJob` | `java.lang.String` | 否 | - |  |
| `specialWork` | `java.lang.String` | 否 | - |  |
| `englishName` | `java.lang.String` | 否 | - |  |
| `positionalTitles` | `java.lang.String` | 否 | - |  |
| `ownAvatar` | `java.lang.String` | 否 | - |  |
| `bankNo` | `java.lang.String` | 否 | - | 银行卡号 |
| `bank` | `java.lang.String` | 否 | - | 开户行 |
| `formAnswers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - |  |
| `formAnswers[].id` | `java.lang.Long` | 否 | - |  |
| `formAnswers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `formAnswers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `formAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `formAnswers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `formAnswers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `formAnswers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `formAnswers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `formAnswers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（21 处） |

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
      "type": [
        "string",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序端新增会员单位联络人，POST /mina/wx/user/addContact。接口走 /mina/** 匿名准入（Bearer 令牌/内网免登）与请求签名防重放，控制器带 @Idempotent 幂等锁，contact 为必填 body（UserFormDto）。流程在 @Transactional 内校验联系人编辑开关与单位会员、手机号查重后回填单位名与表单字段，经 updatePersonInfo 写/更新 xhy_user 与 xhy_form_answer，再插 xhy_member_user、更新 zp_login 并发布 MemberModifyEvent，返回 userId。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器 addContact 受 @Idempotent 防重后调用 memberService.addContact(contact,true)；MemberWriteServiceImpl 以 @Transactional 开启事务并记录操作日志。 | WxUserController.addContact | 进入添加联络人事务流程 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java#L321-L326`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L373-L375` |
| 2 | 仅在 L377 if (needCheck) 成立时触发 | needCheck=true 时 checkContactEditable(shId) 经 getGlobalConfig 读 xhy_global_config，contactEditable=false 抛 447「不允许修改联系人信息」。 | xhy_global_config | 开关允许编辑联系人，否则 200/447 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59` |
| 3 | 仅在 L380 if (contact.getMemberId() == null) 成立时触发 | getByCompanyId(companyId) 经 memberMapper.selectByExampleLimitOne 读 xhy_member 回填 memberId，查不到抛 447「未找到单位会员信息！」。 | xhy_member | 补全会员 id 或 200/447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L380-L384` |
| 4 | 仅在 L795 if (userType == null) 成立时触发 | getByMemberIdAndUserType(memberId,null) 经 memberUserMapper.getContactUsers/getDelegateUser 读 xhy_member_user、xhy_member、xhy_user 汇总手机号。 | xhy_member_user, xhy_member, xhy_user | 得到单位会员下代表人与联络人列表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L793-L800` |
| 5 | 无条件（前置校验通过后执行） | 断言 memberId、formAnswers 非空（否则 447）；读到的用户按手机号查重：needCheck 抛 447「该手机号已是代表人或联络人！」，userType=3 抛 447「该手机号已是联络人！」。 |  | 手机号查重通过，否则 200/447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L385-L397` |
| 6 | 无条件（前置校验通过后执行） | companyQueryService.findById 读 xhy_company、zp_company_content、zp_honesty_wx_evaluate，回填 companyName 并置 authStatus=true。 | xhy_company, zp_company_content, zp_honesty_wx_evaluate | 联系人 DTO 带上单位名称 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76-L84` |
| 7 | 仅在 L225 if (fieldBo == null) 成立时触发 | ensureContactCompanyNameFormField 缺公司名字段时读 xhy_global_form_config、xhy_form_field，按配置补出公司名答案项。 | xhy_global_form_config, xhy_form_field | 表单答案补全公司名字段 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L220-L237` |
| 8 | 仅在 L297 if (exist == null) 成立时触发新增、L297 else !(exist == null) 成立时触发更新 | updatePersonInfo 经 userMapper.insertSelective(user) 新增或 userMapper.updateByPrimaryKeySelective(user) 更新 xhy_user，并做姓名/手机号/证件冲突校验抛 447。 | xhy_user | 联系人用户记录新增或更新 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71-L80` |
| 9 | 仅在 L3738 if (exist == null) 成立时触发插入、L3738 else !(exist == null) 成立时触发更新、L3254 if (exist.containsKey(entry.getKey())) 成立时触发批量写入 | saveAnswers 写表单答案：answerMapper.insertSelective/updateByPrimaryKeySelective（L3738）、batchInsertSelectiveWithoutGeneratedKeys/batchUpdateSelective/updateByExampleSelective（L3254）写 xhy_form_answer。 | xhy_form_answer | 联系人表单答案落库 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742-L3749`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| 10 | 无条件（事务内顺序执行） | memberUserMapper.insertSelective(memberUser) 写 xhy_member_user；bindingMemberByUserId 经 loginMapper.updateByExampleSelective 更新 zp_login，发布 MemberModifyEvent 后返回 userId。 | xhy_member_user, zp_login | HTTP 200、业务码 0，data=联系人 userId | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1125-L1136`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L63-L71` |

### 5.2 副作用汇总

- **db_write** `xhy_user`：userMapper.insertSelective(user)（L297 if (exist == null)）/updateByPrimaryKeySelective(user)（L297 else !(exist == null)）写 xhy_user。（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71-L80`）
- **db_write** `xhy_form_answer`：answerMapper.insertSelective/updateByPrimaryKeySelective（L3738）、batchInsertSelectiveWithoutGeneratedKeys/batchUpdateSelective/updateByExampleSelective（L3254）写 xhy_form_answer。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`）
- **db_write** `xhy_member_user`：memberUserMapper.insertSelective(memberUser) 新增联络人与会员关联。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1135`）
- **db_write** `zp_login`：loginMapper.updateByExampleSelective(login,example) 更新登录记录的会员绑定。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L70`）
- **transaction** `MemberWriteServiceImpl.addContact`：@Transactional(rollbackFor=Exception.class) 包裹多表写入。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L374`）
- **event** `MemberModifyEvent (SpringUtil.publishEvent)`：发布会员变更事件供下游同步。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L194`）

### 5.3 边界条件与异常分支

- needCheck=true 且协会配置 contactEditable=false → HTTP 200、业务码 447「不允许修改联系人信息」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L477-L479`）
- companyId 查不到未删除的单位会员 → HTTP 200、业务码 447「未找到单位会员信息！」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L381-L382`）
- memberId 为空或 formAnswers 为空 → HTTP 200、业务码 447「会员id不能为空！」/「表单信息不能为空！」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L385-L386`）
- 手机号已是该单位代表人或联络人（needCheck），或已作为联络人（userType=3） → HTTP 200、业务码 447「该手机号已是代表人或联络人！」/「该手机号已是联络人！」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L389-L397`）
- 同一表单重复提交或选项数量已满 → HTTP 200、业务码 447「您已提交，请勿重复提交」/「选项：xxx，数量已满！」（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240`）

### 5.4 静态不可判定 / 待核实项

- updatePersonInfo 内 xhy_user 的 L599、UserPoolFormSupport#L348 等更新路径触发条件未展示。
- @Idempotent 幂等键生成规则（IdempotentKeyUtil）未展开。
- 表单答案批量写入（L3254）与 bindingMemberByUserId 的查询条件未展示源码。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member` | L380 if (contact.getMemberId() == null) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `read` (SELECT) | `xhy_member_user` | L795 if (userType == null) | `memberUserMapper.getContactUsers(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362` |
| `read` (SELECT) | `xhy_user` | L795 if (userType == null) | `memberUserMapper.getContactUsers(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L796` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362` |
| `read` (SELECT) | `xhy_member` | L795 if (userType == null) | `memberUserMapper.getDelegateUser(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356` |
| `read` (SELECT) | `xhy_user` | L795 if (userType == null) | `memberUserMapper.getDelegateUser(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L797` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356` |
| `read` (SELECT) | `xhy_member` | L802 if (userType == 1) | `memberUserMapper.getDelegateUser(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356` |
| `read` (SELECT) | `xhy_user` | L802 if (userType == 1) | `memberUserMapper.getDelegateUser(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L803` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L352-356` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getContactUsers(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberUserMapper.getContactUsers(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L806` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L357-362` |
| `write` (DML) | `xhy_member_user` | 无条件 | `memberUserMapper.insertSelective(memberUser)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1135` |
| `read` (SELECT) | `xhy_global_config` | L377 if (needCheck) | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_company` | 无条件 | `companyMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76` |
| `read` (SELECT) | `zp_company_content` | 无条件 | `companyContentMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L80` |
| `read` (SELECT) | `zp_honesty_wx_evaluate` | 无条件 | `companyMapper.getAverage(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L84` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L61-63` |
| `write` (DML) | `zp_login` | 无条件 | `loginMapper.updateByExampleSelective(login,example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_global_form_config` | L225 if (fieldBo == null) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | L225 if (fieldBo == null) | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |
| `read` (SELECT) | `zp_member_industry` | 无条件 | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L129` |
| `write` (DML) | `xhy_user` | L297 if (exist == null) | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80` |
| `write` (DML) | `xhy_user` | L297 else !(exist == null) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599` |
| `read` (SELECT) | `xhy_user` | L635 if (id != null) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_user` | L647 if (StringUtils.isNotBlank(user.getMobile())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `write` (DML) | `xhy_user` | L81 if (StringUtils.isBlank(user.getPassword())) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348` |
| `read` (SELECT) | `xhy_company` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611` |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| `write` (DML) | `xhy_form_answer` | L3738 else !(exist == null) | `answerMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| `read` (SELECT) | `xhy_user` | L656 if (StringUtils.isNotBlank(user.getIdCard())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150` |
| `read` (SELECT) | `xhy_company` | L589 else !(requestCompanyId != null && requestCompanyId > 0) | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801` |
| `read` (SELECT) | `xhy_form_answer` | L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_form_answer` | L93 else !(CollUtil.isNotEmpty(user.getFormAnswers())) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_form_field` | L3738 else !(exist == null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | L4436 if (CollUtil.isNotEmpty(conditions)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L380 if (contact.getMemberId() == null) | `AssertUtils.error(member == null,"未找到单位会员信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L382` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(contact.getMemberId() == null,"会员id不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L385` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(contact.getFormAnswers()),"表单信息不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L386` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("该手机号已是代表人或联络人！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L392` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("该手机号已是联络人！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L396` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L377 if (needCheck) | `AssertUtils.error(!globalConfig.getContactEditable(),"不允许修改联系人信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L479` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | `new ValidateException("手机号/身份证不能为空")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L297 else !(exist == null) | `AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L637 if (exist == null \|\| exist.getId() == null) | `new ValidateException("参数错误，未找到用户信息！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | `new ValidateException("保存失败，用户手机号已存在")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | `new ValidateException("请输入手机号码！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L93 if (CollUtil.isNotEmpty(user.getFormAnswers())) | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L374`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L194`); `publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/89 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxUserController#addContact(com.shy.common.dto.bizForm.UserFormDto)` → `xhy-api/src/main/java/com/shy/wx/controller/WxUserController.java#L321-L327`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#addContact(com.shy.common.dto.bizForm.UserFormDto,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L256-L259`
- `[L2 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#addContact(com.shy.common.dto.bizForm.UserFormDto,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L373-L414`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#checkContactEditable(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L477-L480`（条件：`L377 if (needCheck)`）
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyId(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L150-L155`（条件：`L380 if (contact.getMemberId() == null)`）
- `[L3 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#fillPropertyValues()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L230-L312`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByMemberIdAndUserType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L793-L807`
- `[L3 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#findById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L57-L60`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#ensureContactCompanyNameFormField(com.shy.common.dto.bizForm.UserFormDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L220-L237`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L66-L69`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#add(com.shy.common.dto.bizForm.UserFormDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1125-L1136`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#bindingMemberByUserId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L81-L84`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#publishMemberModify(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L192-L195`
- `[L4 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`（条件：`L377 if (needCheck)`）
- `[L4 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#getFormAnswers()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L34-L38`
- `[L4 other]` `com.shy.common.util.FunctionUtils#mapMergeThrow(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L18-L22`
- `[L4 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L71-L88`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L225 if (fieldBo == null)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByProperty(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1586-L1590`（条件：`L225 if (fieldBo == null)`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L506-L510`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L4 service]` `com.shy.db.service.impl.LoginWriteServiceImpl#bindingMemberByUserId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L63-L71`
- `[L5 component]` `com.shy.db.service.support.CompanyPoolFormSupport#enrichCompanyDetail(com.shy.db.entity.XhyCompany)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L57-L67`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`（条件：`L225 if (fieldBo == null)`）
