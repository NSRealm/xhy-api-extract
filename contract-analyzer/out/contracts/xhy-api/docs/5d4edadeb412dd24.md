# `POST /mina/wx/my/updateBasicInfo` — updateBasicInfo

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5d4edadeb412dd24` |
| 声明路径模板 | `/${minaCp.name}/wx/my/updateBasicInfo` |
| 解析后路径 | `/mina/wx/my/updateBasicInfo` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMyInfoController#updateBasicInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L251-L255` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：33） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `body` | `dto` | `com.shy.common.dto.bizForm.UserFormDto` | 是 | - |  |
| `queryOrForm` | `xh_id` | `java.lang.Integer` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.common.dto.bizForm.UserFormDto`)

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
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端提交个人基本信息接口（POST /mina/wx/my/updateBasicInfo）。会员端 /mina/** 匿名准入、Bearer 令牌可选，开发环境内网直连时按 shId 注入租户身份，并受请求签名、请求体缓存与参数校验横切。方法级事务内校验 userId/formAnswers（失败抛业务码 447），按需校验手机号占用，更新 xhy_user 并绑定单位（读 xhy_company 后再写 xhy_user），最后按全局表单配置读取 xhy_form_field 并插入或更新 xhy_form_answer；无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器 updateBasicInfo 接收 @RequestBody UserFormDto dto 与 @RequestParam("xh_id") shId，调用 wxMyInfoService.updateBasicInfo(shId, dto) | WxMyInfoController.updateBasicInfo, WxMyInfoService.updateBasicInfo | 进入 @Transactional 服务方法；缺少 xh_id 返回 443，请求体/参数类型错误返回 445 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L251-L255` |
| 2 | 无条件（前置校验通过后执行） | 先校验 userId 为空则抛 "userId不能为空！"，再校验 formAnswers 为空则抛 "表单信息不能为空！" | userFormDto | 校验失败返回 HTTP 200、业务码 447 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L745`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L746` |
| 3 | 无条件（前置校验通过后执行） | userService.getById(userId) 经 userMapper.selectByPrimaryKey(userId) 读取当前用户记录 | xhy_user | 得到 XhyUser 原记录（userId 为 null 时返回 null） | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 4 | 仅在 L749 if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(),user.getMobile())) 成立时触发 | 手机号变更时调用 getExistMobile(shId,mobile,userId) 经 userMapper.selectByExampleLimitOne(example) 查重；mobileOwner 非空则抛 ValidateException（手机号码已被占用） | xhy_user | 号码被占用返回 HTTP 200、业务码 447；未占用则继续 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L108`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L752` |
| 5 | 无条件（前置校验通过后执行） | BeanUtils.copyProperties(userFormDto, user) 并设置 id/shId/updateTime 后 userService.updateById → userMapper.updateByPrimaryKeySelective(user) 更新 xhy_user | xhy_user | 用户基本信息落库 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| 6 | 无条件（前置校验通过后执行） | bindingCompany → bindUserCompany：resolveCompanyId 查询 xhy_company（companyPoolMapper.selectByExampleLimitOne），再 userMapper.updateByPrimaryKeySelective(user) 写入公司名与 companyId | xhy_company, xhy_user | 用户单位绑定信息落库 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801` |
| 7 | 无条件（前置校验通过后执行） | 读取全局表单配置 formConfigMapper.selectByPrimaryKey(shId)，再按 userBasicInfoForm 与 onlyShow=true 调用 fieldMapper.selectByExample(example) 取 xhy_form_field | xhy_global_form_config, xhy_form_field | 得到可见表单字段定义 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| 8 | 无条件（前置校验通过后执行） | saveUserFieldAnswer 内 getAnsByRecordIdLimitOne 再读全局配置后按 create_time desc 调用 answerMapper.selectByExampleLimitOne(example) 查已有答案 | xhy_form_answer | 得到 exist 答案对象或 null | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57` |
| 9 | 仅在 L3738 if (exist == null) 成立时触发 | exist 为空时用 SequenceUtils.getLongSequence() 取号并 answerMapper.insertSelective(formAnswer) 插入 xhy_form_answer | xhy_form_answer | 新增用户基本信息表单答案记录 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| 10 | 仅在 L3738 else !(exist == null) 成立时触发 | exist 非空时 getFields 读 xhy_form_field 并 resetAnswerMapKey 后 answerMapper.updateByPrimaryKeySelective(exist) 更新 xhy_form_answer | xhy_form_field, xhy_form_answer | 更新已有表单答案记录 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：按已有答案存在与否写入：exist==null 时 answerMapper.insertSelective(formAnswer)（L3742），否则读取字段重置答案键后 answerMapper.updateByPrimaryKeySelective(exist)（L3749）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749`）
- **db_write** `xhy_user`：userMapper.updateByPrimaryKeySelective(user) 更新基本信息（UserWriteServiceImpl#L71），bindingCompany 内再次更新公司信息（UserWriteServiceImpl#L577）（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`）
- **transaction** `WxMyInfoService.updateBasicInfo`：@Transactional(rollbackFor=Exception.class) 覆盖用户信息、单位绑定与表单答案的整段更新，异常时整体回滚（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L743`）
- **redis** `Constants.FIELD_OPTION_COUNT + 字段/选项 id`：表单字段回填选项计数时，在 counterEnable 且 option 非空分支内 redisUtil.get 读取 Redis 计数（ev#1-ev#4）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`）

### 5.3 边界条件与异常分支

- userFormDto.getUserId() 为 null → 返回 HTTP 200、业务码 447，提示“userId不能为空！”（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L745`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- userFormDto.getFormAnswers() 为空集合（CollUtil.isEmpty） → 返回 HTTP 200、业务码 447，提示“表单信息不能为空！”（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L746`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 手机号变更且 mobileOwner != null（号码已被他人占用） → 返回 HTTP 200、业务码 447，提示“提交失败，手机号码已被占用！…请联系秘书处！”（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L752`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 请求缺少必填参数 xh_id → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- xh_id 等参数类型无法转换或绑定校验失败 → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 生成表单答案 ID 时系统时钟回拨（nowTime < lastStamp） → 返回 HTTP 200，抛出 RuntimeException("Clock moved backwards. Refusing to generate id")（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- formAnswer.setFormId(formConfig.getUserPool()) 与 getFields 使用 userBasicInfoForm，字段与表单 ID 的对应由全局表单配置决定。
- resetAnswerMapKey 与 FormQueryServiceImpl 的答案转换源码被截断，答案合并细节无法完全确认。
- bindingCompany 的 resolveCompanyId 依据公司名称匹配/新建逻辑未展开，仅静态证实读取 xhy_company。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| `write` (DML) | `xhy_form_answer` | L3738 else !(exist == null) | `answerMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_user` | L749 if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(),user.getMobile())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L108` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_company` | 无条件 | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(userFormDto.getUserId() == null,"userId不能为空！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L745` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(userFormDto.getFormAnswers()),"表单信息不能为空！")` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L746` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L751 if (mobileOwner != null) | `new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}，请联系秘书处！",mobileOwner.getUsername(),mobileOwner.getCompanyName())` | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L752` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L743`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/33 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMyInfoController#updateBasicInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L251-L255`
- `[L1 service]` `com.shy.wx.service.WxMyInfoService#updateBasicInfo(java.lang.Integer,com.shy.common.dto.bizForm.UserFormDto)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L743-L776`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#getExistMobile(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L83-L86`（条件：`L749 if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(),user.getMobile()))`）
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#updateById(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L78-L81`
- `[L2 service]` `com.shy.db.service.impl.UserServiceImpl#bindingCompany(java.lang.Integer,java.lang.Long,java.lang.String,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L221-L224`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#saveUserFieldAnswer(com.shy.db.entity.XhyFormAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getExistMobile(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L97-L109`（条件：`L749 if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(),user.getMobile()))`）
- `[L3 service]` `com.shy.db.service.impl.UserWriteServiceImpl#updateById(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L63-L72`
- `[L3 service]` `com.shy.db.service.impl.UserWriteServiceImpl#bindingCompany(java.lang.Integer,java.lang.Long,java.lang.String,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L259-L270`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L3738 if (exist == null)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#resetAnswerMapKey(com.shy.db.entity.XhyFormAnswer,com.shy.db.entity.XhyFormAnswer,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3753-L3755`（条件：`L3738 else !(exist == null)`）
- `[L4 service]` `com.shy.db.service.impl.UserWriteServiceImpl#bindUserCompany(com.shy.db.entity.XhyUser,java.lang.Boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L575-L578`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L3738 if (exist == null)`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#resetAnswerMapKey(com.shy.db.entity.XhyFormAnswer,com.shy.db.entity.XhyFormAnswer,java.util.Map,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3757-L3788`（条件：`L3738 else !(exist == null)`）
