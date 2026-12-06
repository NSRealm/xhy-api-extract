# `POST /admin/expertApplyType/add` — 新增专家类型（关联一个人员类型）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `abab2adbd1c9ebb5` |
| 声明路径模板 | `/admin/expertApplyType/add` |
| 解析后路径 | `/admin/expertApplyType/add` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExpertApplyTypeController#add(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.entity.XhyExpertApplyType)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java#L34-L39` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：5） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `body` | `applyType` | `com.shy.db.entity.XhyExpertApplyType` | 是 | - |  |

#### 请求对象展开：`applyType` (`com.shy.db.entity.XhyExpertApplyType`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - |  |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `actorTypeId` | `java.lang.Long` | 否 | - | 关联的人员类型id（xhy_actor_type.id）；0=默认专家类型，沿用全局专家表单与模板 |
| `typeName` | `java.lang.String` | 否 | - | 专家类型名称：专家库 tab 名、申请页选项名 |
| `docTemplate` | `java.lang.String` | 否 | - | 该类型的申请表模板；为空表示沿用全局专家表单上的模板 |
| `enable` | `java.lang.Boolean` | 否 | - | 是否启用：停用后不出现在专家库 tab 与申请页选项 |
| `sortOrder` | `java.lang.Integer` | 否 | - | 排序号：同租户内独立序列，默认类型恒为最小 |
| `deleted` | `java.lang.Boolean` | 否 | - |  |
| `createTime` | `java.util.Date` | 否 | - |  |
| `updateTime` | `java.util.Date` | 否 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（6 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端新增专家类型并关联一个人员类型：POST /admin/expertApplyType/add。需管理端 Bearer 会话与 /admin 主体类型校验，shId 取 @LoginInfo 登录主体（请求体中的 shId 不参与业务）。依次校验类型名称非空、人员类型有效且为人员类型、人员类型与名称均不重复，最后 insertSelective 写入 xhy_expert_apply_type 并返回新记录 id，方法带 @Transactional(rollbackFor=Exception.class)。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AssertUtils.error(StringUtils.isBlank(typeName),"请填写专家类型名称") 校验专家类型名称非空 | xhy_expert_apply_type | 名称为空时返回 HTTP 200、业务码 447；非空继续校验人员类型 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L92` |
| 2 | 无条件（前置校验通过后执行） | checkActorType 调用 actorTypeService.getById(actorTypeId) 经 actorTypeMapper.selectByPrimaryKey(typeId) 读 xhy_actor_type，校验非默认类型、存在且属本协会、subjectType 为人员类型 | xhy_actor_type | 不满足分别返回 447：请选择人员类型/人员类型不存在/只能关联人员类型 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L345`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L347` |
| 3 | 无条件（前置校验通过后执行） | selectList(shId,null) 以 expertApplyTypeMapper.selectByExample 读 xhy_expert_apply_type（deleted=0），校验 actorTypeId 与 trim 后名称在现有类型中均唯一 | xhy_expert_apply_type | 人员类型或名称重复时返回 447（该人员类型已存在专家类型/该专家类型名称已存在） | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L97`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359` |
| 4 | 无条件（校验通过后执行，事务内） | expertApplyTypeMapper.insertSelective(applyType) 写入 xhy_expert_apply_type：shId、actorTypeId、trimmedName、enable=true、sortOrder=当前最大+1、deleted=false 与创建/更新时间 | xhy_expert_apply_type | 返回新记录 id（HTTP 200、业务码 0），insert 失败整体回滚 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L116`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L90` |

### 5.2 副作用汇总

- **db_write** `xhy_expert_apply_type`：expertApplyTypeMapper.insertSelective(applyType) 新增专家类型记录（唯一一处写库）（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L116`）
- **transaction** `ExpertApplyTypeServiceImpl.add`：@Transactional(rollbackFor=Exception.class) 包住新增类型流程（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L90`）

### 5.3 边界条件与异常分支

- 专家类型名称为空 → 返回 HTTP 200、业务码 447，提示“请填写专家类型名称”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L92`）
- actorTypeId 为空或等于默认专家类型 0 → 返回 HTTP 200、业务码 447，提示“请选择人员类型”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L345`）
- 人员类型不存在或不属于当前协会 → 返回 HTTP 200、业务码 447，提示“人员类型不存在！”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L347`）
- 关联的人员类型 subjectType 不是 1（非人员类型） → 返回 HTTP 200、业务码 447，提示“只能关联人员类型！”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L348`）
- 该人员类型已存在专家类型 → 返回 HTTP 200、业务码 447，提示“该人员类型已存在专家类型，请勿重复添加！”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L97`）
- 专家类型名称重复 → 返回 HTTP 200、业务码 447，提示“该专家类型名称已存在，请换一个名称！”（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L101`）
- 登录上下文注入缺失（@LoginInfo 抛 NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）

### 5.4 静态不可判定 / 待核实项

- XhyExpertApplyType 是否实现 TenantShIdBody 未展示；请求体 shId 即使被覆盖也不影响本接口（控制器只用登录主体 shId）。
- insertSelective 后未回读记录，返回的 id 依赖自增主键回填。
- selectList 仅按 shId 读取未删除记录，名称查重针对的是全部未删除类型（含停用）。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.insertSelective(applyType)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L116` |
| `read` (SELECT) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `actorTypeMapper.selectByPrimaryKey(typeId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(typeName),"请填写专家类型名称")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L92` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(duplicated,"该人员类型已存在专家类型，请勿重复添加！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L97` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(nameDuplicated,"该专家类型名称已存在，请换一个名称！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L101` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(actorTypeId == null \|\| DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId),"请选择人员类型")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L345` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(actorType == null \|\| !Objects.equals(shId,actorType.getShId()),"人员类型不存在！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L347` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(1,actorType.getSubjectType()),"只能关联人员类型！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L348` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L90`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExpertApplyTypeController#add(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.entity.XhyExpertApplyType)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertApplyTypeController.java#L34-L39`
- `[L1 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#add(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L89-L118`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#checkActorType(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L341-L349`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#selectList(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L361`
- `[L3 service]` `com.shy.db.service.impl.ActorTypeServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L72-L80`
