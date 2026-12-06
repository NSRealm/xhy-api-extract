# `POST /admin/expertApplyType/saveDocTemplate` — 上传该类型的申请表模板（传模板文件地址，文件先由上传链路落到 COS）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `85e54d1aaaff3eae` |
| 声明路径模板 | `/admin/expertApplyType/saveDocTemplate` |
| 解析后路径 | `/admin/expertApplyType/saveDocTemplate` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExpertApplyTypeController#saveDocTemplate(com.shy.common.auth.entity.XhyPrincipal,java.lang.Long,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java#L61-L67` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：52） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `queryOrForm` | `actorTypeId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `docTemplate` | `java.lang.String` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（16 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：上传并保存指定专家类型的申请表模板地址：/admin 管理端接口，需 Bearer 令牌、管理端主体类型与请求签名校验，@LoginInfo 注入主体并取租户 shId。按 actorTypeId 查询该协会未软删的专家类型配置行，复用 update 逻辑做默认类型与模板占位符校验（下载 COS 模板并与申请页、人员类型字段比对），最后以 updateByPrimaryKeySelective 单条更新 xhy_expert_apply_type.docTemplate，无事务、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入控制器且已通过管理端鉴权与请求签名校验时 | 绑定 @RequestParam actorTypeId、docTemplate 与 @LoginInfo XhyPrincipal，调用 expertApplyTypeService.saveDocTemplate(principal.getShId(), actorTypeId, docTemplate) | AdminExpertApplyTypeController#saveDocTemplate | 参数绑定成功进入服务层；缺少参数或类型错误由全局异常处理器转 443/445 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java#L61-L67` |
| 2 | 无条件（参数绑定成功进入服务层后执行） | 前置校验：AssertUtils.error(StringUtils.isBlank(docTemplate), "请先上传模板文件")、AssertUtils.error(actorTypeId == null, "请选择专家类型") | ExpertApplyTypeServiceImpl#saveDocTemplate | 任一校验失败返回 HTTP 200、业务码 447（请先上传模板文件 / 请选择专家类型） | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L204-L205` |
| 3 | 无条件（前置参数校验通过后执行） | findByActorTypeId 执行 expertApplyTypeMapper.selectByExample(example)，按 shId+actorTypeId+deleted=0 查询 xhy_expert_apply_type 配置行 | xhy_expert_apply_type | 查到则继续；为空抛 447 未找到专家类型！ | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L269`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L207-L208` |
| 4 | 无条件（前置校验通过后执行） | 以 exist.getId() 调 update(shId, update)：getById 再执行 expertApplyTypeMapper.selectByExample 查 xhy_expert_apply_type，回写 shId/actorTypeId 后进入分支校验 | xhy_expert_apply_type, ExpertApplyTypeServiceImpl#update | getById 为空抛 447 未找到专家类型！；查询成功继续 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L85`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L128-L134` |
| 5 | 仅在 L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) 成立时触发 | 删除分支内（deleted=true 时 L139 先拦默认类型）执行 actorTypeRefMapper.selectSubjectIdsByType 读 xhy_actor_type_ref、expertApplyMapper.selectCountByExample 读 zp_expert_apply，非空则 447 | xhy_actor_type_ref, zp_expert_apply | 有专家或有申请记录时返回 447（不能删除，请改为停用！） | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L115`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L149` |
| 6 | 仅在 L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) 成立时触发 | validateDocTemplate 先 formService.getGlobalFormConfig → formConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_form_config，取 expertForm 表单 id | xhy_global_form_config | 未配置专家表单（expertFormId 为空）时直接返回，跳过占位符校验 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L306-L311` |
| 7 | 仅在 L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) 成立时触发 | getApplyPageFields 读 xhy_apply_field、xhy_form_field、xhy_form_page 组装申请页；非默认类型再 getTypeFormId 读 xhy_actor_type、loadTypeFields 读 xhy_form_field 替换个人信息页 | xhy_apply_field, xhy_form_field, xhy_form_page | 得到模板占位符比对用的页与字段集合 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77` |
| 8 | 仅在 L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) 成立时触发 | 依次执行 validateDocTemplateAliases、validateDocTemplatePlaceholders：COSClientUtils.getFileBytesFromUrl 下载模板，FormTemplateCopyUtils.collectTemplatePlaceholderIds 解析占位符并与字段集合比对 | COS 模板文件, FormTemplateCopyUtils | 下载为空或占位符/别名不匹配时抛 447（模板文件下载失败或文件为空！/ 模板里的占位符找不到对应字段…） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1820`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1829` |
| 9 | 无条件（全部分支校验通过后执行） | 设置 updateTime 后执行 expertApplyTypeMapper.updateByPrimaryKeySelective(applyType)，仅把 id、docTemplate、updateTime 写入 xhy_expert_apply_type | xhy_expert_apply_type | 更新成功；控制器返回 ResponseUtil.ok()，HTTP 200、业务码 0 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L161-L162`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.2 副作用汇总

- **db_write** `xhy_expert_apply_type`：expertApplyTypeMapper.updateByPrimaryKeySelective(applyType) 单条更新 xhy_expert_apply_type 的 docTemplate 与 updateTime（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L162`）
- **redis** `Redis FIELD_OPTION_COUNT 计数缓存`：读取字段时仅在 counterEnable 且有 option 的情况下 redisUtil.get 读取选项计数缓存，本接口不写缓存（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）
- **other** `COS 模板文件`：COSClientUtils.getFileBytesFromUrl 只读下载模板文件用于占位符校验，不落盘、不回写（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559`）

### 5.3 边界条件与异常分支

- docTemplate 为空或全空白 → HTTP 200、业务码 447，提示请先上传模板文件（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L204`）
- actorTypeId 未传或为空白 → HTTP 200、业务码 447，提示请选择专家类型（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L205`）
- 缺少 actorTypeId 或 docTemplate 请求参数 → HTTP 200、业务码 443（MissingServletRequestParameterException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- actorTypeId 非数字等类型转换/绑定失败 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- shId+actorTypeId 查不到未软删的专家类型配置行 → HTTP 200、业务码 447，提示未找到专家类型！（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L208`）
- 模板文件下载失败或下载内容为空 → HTTP 200、业务码 447，提示模板文件下载失败或文件为空！（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1820`）
- 模板占位符在该专家类型字段集合中找不到对应字段 → HTTP 200、业务码 447，提示模板里的占位符找不到对应字段…（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1829`）
- @LoginInfo 登录主体/租户上下文注入缺失 → HTTP 200、业务码 426（NoAuthorityException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- saveDocTemplate 复用 update：仅设置 id 与 docTemplate，deleted/enable 为 null，故 L137/L154 的删除、停用校验分支在本接口不会进入，静态闭包仍包含其分支读表。
- validateDocTemplatePlaceholders 的别名与占位符比较底层实现（FormServiceImpl#L1812-L1833、FormTemplateCopyUtils）切片被截断，完整校验规则未静态确认。
- COS 文件下载的底层访问与异常映射（FormServiceImpl#L1920 抛 BizException、无业务码）未在切片中展开。
- 未配置专家表单（expertFormId 为空）时直接跳过占位符校验，是否符合预期取决于线上配置数据。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L269` |
| `read` (SELECT) | `zp_expert_apply` | L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) | `expertApplyMapper.selectCountByExample(applyExample)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L149` |
| `write` (DML) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.updateByPrimaryKeySelective(applyType)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L162` |
| `read` (SELECT) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L85` |
| `read` (SELECT) | `xhy_actor_type_ref` | L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) | `actorTypeRefMapper.selectSubjectIdsByType(shId,subjectType,typeId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L115` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyActorTypeRefMapper.xml#L44-51` |
| `read` (SELECT) | `xhy_global_form_config` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_apply_field` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `applyFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236` |
| `read` (SELECT) | `xhy_form_field` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_form_page` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_actor_type` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `actorTypeMapper.selectByPrimaryKey(typeId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_form_field` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(docTemplate),"请先上传模板文件")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L204` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(actorTypeId == null,"请选择专家类型")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L205` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exist == null,"未找到专家类型！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L208` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(applyType == null \|\| applyType.getId() == null,"未找到专家类型！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L128` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(exist == null,"未找到专家类型！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L131` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L137 if (Boolean.TRUE.equals(applyType.getDeleted())) | `AssertUtils.error(isDefault,"默认专家类型无法删除！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L139` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) | `AssertUtils.error(CollUtil.isNotEmpty(subjectIds),"该专家类型下已有专家，不能删除，请改为停用！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L144` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) | `AssertUtils.error(applyCount > 0,"该专家类型下已有专家申请记录，不能删除，请改为停用！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L150` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L154 if (Boolean.FALSE.equals(applyType.getEnable())) | `AssertUtils.error(isDefault,"默认专家类型无法停用！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L156` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `AssertUtils.error(fileBytes == null \|\| fileBytes.length == 0,"模板文件下载失败或文件为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1820` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `new ValidateException("模板字段校验失败，请检查模板文件",exception)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1825` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1828 if (!usedIds.isEmpty()) | `new ValidateException("模板里的占位符找不到对应字段：" + usedIds.stream().map(String::valueOf).collect(Collectors.joining("、")) + "。请确认模板与该专家类型的资料字段一致后重新上传")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1829` |
| `com.shy.common.exception.BizException` | `-` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `exception` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1920` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `new ValidateException("模板字段校验失败，请检查模板文件",exception)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1922` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L571 if (StringUtils.isBlank(filePath)) | `new ValidateException("获取图片字节数组失败！")` | `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L158 if (StringUtils.isNotBlank(applyType.getDocTemplate())) | `AssertUtils.error(depth > 16,"子表单层级过深")` | `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L224` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L72 if (bodyElement instanceof XWPFParagraph) | `AssertUtils.error(targetId != null && targetId < 0,"模板字段旧ID存在歧义：" + sourceId + "，请改用对应表单的当前字段ID")` | `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L119` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/52 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExpertApplyTypeController#saveDocTemplate(com.shy.common.auth.entity.XhyPrincipal,java.lang.Long,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java#L61-L67`
- `[L1 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#saveDocTemplate(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L199-L214`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#findByActorTypeId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L260-L271`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#update(java.lang.Integer,com.shy.db.entity.XhyExpertApplyType)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L120-L163`
- `[L3 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#getById(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L78-L87`
- `[L3 service]` `com.shy.db.service.impl.ActorTypeRefServiceImpl#listSubjectIdsByType(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L113-L116`（条件：`L141 if (!DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId()))`）
- `[L3 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#validateDocTemplate(com.shy.db.entity.XhyExpertApplyType,java.lang.String)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L301-L325`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getApplyPageFields(java.lang.Integer,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2206-L2230`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L4 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#getTypeFormId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L185-L197`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L4 component]` `com.shy.db.service.support.ExpertApplyTypeSupport#loadTypeFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L116-L131`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L4 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#buildTypePage(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L327-L339`（条件：`L315 if (!typeFields.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#validateDocTemplateAliases(java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1806-L1810`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#validateDocTemplatePlaceholders(java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1812-L1833`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getApplyFields(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2232-L2237`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 service]` `com.shy.db.service.impl.ActorTypeServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L72-L80`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#validateTemplateAliases(java.util.List,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1907-L1925`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#collectDocTemplateKnownIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1835-L1905`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 component]` `com.shy.common.util.COSClientUtils#getFileBytesFromUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
- `[L5 other]` `com.shy.common.util.FormTemplateCopyUtils#collectTemplatePlaceholderIds(byte[])` → `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L134-L156`（条件：`L158 if (StringUtils.isNotBlank(applyType.getDocTemplate()))`）
