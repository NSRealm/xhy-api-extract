# `POST /admin/expert/batchDelete` — 批量删除专家库

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `63bfca2bc66f4b2a` |
| 声明路径模板 | `/admin/expert/batchDelete` |
| 解析后路径 | `/admin/expert/batchDelete` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExpertController#batchDelete(java.util.List,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L104-L112` |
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
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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
| `queryOrForm` | `ids` | `java.util.List<java.lang.Long>` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 456
    },
    "errmsg": {
      "const": "请选择需要删除的数据！"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端批量删除专家库接口（POST /admin/expert/batchDelete），需管理端 Bearer 令牌、admin 主体类型或开发环境内网直连鉴权，并由 @RequestShId 注入当前租户 shId。ids 为空时直接返回业务码 456；否则在 ExpertCoreServiceImpl.batchDelete 事务内依次软删除专家标签、重排专家、软删除并重排专家攻略、最后软删除专家主记录。成功返回业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 仅在 ids 为空时触发 | 校验 @RequestParam List<Long> ids，为空时短路返回，不进入业务层 | ids | 返回 HTTP 200、业务码 456，提示请选择需要删除的数据 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L107-L109` |
| 2 | 无条件（前置校验通过后执行） | 在 @Transactional(rollbackFor=Exception.class) 事务内调用 expertTagService.deleteExpertTags，按 expertId in ids 将 zp_expert_tag 置 deleted=1 | zp_expert_tag | 专家标签关联被逻辑删除 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L60`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L101` |
| 3 | 无条件（前置校验通过后执行） | 调用 reSortExpert：expertInfoMapper.selectByExample 查 shId 下 deleted=0、状态正常的 zp_expert_info（只取 id，按 sort_order），非空时 expertInfoMapper.batchUpdateSelective 重置 sort_order | zp_expert_info | 剩余专家排序号被重排为 1..n | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L263`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L269` |
| 4 | 无条件（前置校验通过后执行） | 调用 expertGuideService.deleteExpertGuideByExpertIds：expertGuideMapper.updateByExampleSelective 将 shId 下 expertId in ids 的 zp_expert_guide 置 deleted=true 并刷新 updateTime，返回影响行数 update | zp_expert_guide | 返回受影响行数 update | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L361`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L65` |
| 5 | 仅在 L66 if (update > 0) 时触发 | 调用 reSortGuide：expertGuideMapper.selectByExample 查询 shId 下 deleted=0 的 zp_expert_guide，非空时 expertGuideMapper.batchUpdateSelective 重置 sort_order | zp_expert_guide | 专家攻略排序号被重排 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L380`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L386` |
| 6 | 无条件（前置校验通过后执行） | 调用 deleteExpertByIds：expertInfoMapper.updateByExampleSelective 按 id in ids 将 zp_expert_info 置 deleted=true 并更新 updateTime | zp_expert_info | 专家主记录逻辑删除 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L312-L315` |
| 7 | 无条件（前置校验通过后执行） | 事务提交后控制器统一封装成功响应 | /admin/expert/batchDelete | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L110-L111` |

### 5.2 副作用汇总

- **db_write** `zp_expert_tag`：expertTagMapper.updateByExampleSelective(expertTag,example)：按 expertId in ids 将 deleted 置 1（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L101`）
- **db_write** `zp_expert_info`：expertInfoMapper.batchUpdateSelective(expertInfos) 重排 sort_order；expertInfoMapper.updateByExampleSelective(expertInfo,example) 按 id in ids 置 deleted=true 并更新 updateTime（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L269`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L315`）
- **db_write** `zp_expert_guide`：expertGuideMapper.updateByExampleSelective(guide,example) 按 expertId in ids + shId 置 deleted=true；仅在 L66 if (update > 0) 时 expertGuideMapper.batchUpdateSelective(expertGuides) 重排 sort_order（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L361`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L386`）
- **transaction** `ExpertCoreServiceImpl.batchDelete`：@Transactional(rollbackFor=Exception.class) 覆盖标签删除、专家与攻略排序重排及逻辑删除（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L60`）

### 5.3 边界条件与异常分支

- ids 为空 → 返回 HTTP 200、业务码 456，提示请选择需要删除的数据（`xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L107-L109`）
- 缺少必填请求参数 ids → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- ids 参数类型转换失败（非 Long 列表） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- reSortExpert/reSortGuide 在查询结果为空时直接返回、不产生重排写库，是否为空依赖运行时数据。
- deleteExpertTags 仅按 expertId in ids 过滤，未附加 shId 条件，跨租户隔离依赖上层入参校验。
- 删除逻辑未校验专家 status，非正常状态专家是否可被批量删除由前端/上层约束，静态切片无法确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_expert_tag` | 无条件 | `expertTagMapper.updateByExampleSelective(expertTag,example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L101` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L263` |
| `write` (DML) | `zp_expert_info` | 无条件 | `expertInfoMapper.batchUpdateSelective(expertInfos)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L269` |
| `write` (DML) | `zp_expert_guide` | 无条件 | `expertGuideMapper.updateByExampleSelective(guide,example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L361` |
| `read` (SELECT) | `zp_expert_guide` | L66 if (update > 0) | `expertGuideMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L380` |
| `write` (DML) | `zp_expert_guide` | L66 if (update > 0) | `expertGuideMapper.batchUpdateSelective(expertGuides)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L386` |
| `write` (DML) | `zp_expert_info` | 无条件 | `expertInfoMapper.updateByExampleSelective(expertInfo,example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L315` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L60`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExpertController#batchDelete(java.util.List,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L104-L112`
- `[L1 service]` `com.shy.db.service.impl.ExpertServiceImpl#batchDelete(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L196-L199`
- `[L2 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#batchDelete(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L59-L70`
- `[L3 service]` `com.shy.db.service.impl.ExpertTagServiceImpl#deleteExpertTags(java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertTagServiceImpl.java#L95-L102`
- `[L3 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#reSortExpert(java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L257-L270`
- `[L3 service]` `com.shy.db.service.impl.ExpertGuideServiceImpl#deleteExpertGuideByExpertIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L353-L362`
- `[L3 service]` `com.shy.db.service.impl.ExpertGuideServiceImpl#reSortGuide(java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertGuideServiceImpl.java#L374-L387`（条件：`L66 if (update > 0)`）
- `[L3 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#deleteExpertByIds(java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L309-L316`
