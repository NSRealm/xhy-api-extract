# `POST /admin/df/dealAnswerRepeat` — dealAnswerRepeat

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `20f9dccba61d7fa3` |
| 声明路径模板 | `/admin/df/dealAnswerRepeat` |
| 解析后路径 | `/admin/df/dealAnswerRepeat` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.DateTransferController#dealAnswerRepeat(java.util.List)` |
| 声明返回类型 | `void` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L57-L79` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：1） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `ids` | `java.util.List<java.lang.Long>` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `-` | `empty` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端 POST /admin/df/dealAnswerRepeat 按 ids 清洗 xhy_form_answer 中答案的重复选项，需管理员登录、/admin 主体校验与请求签名校验。控制器先 selectByExample 查回答案，逐条在 answer 非空时对各 key 的选项列表 stream().distinct() 去重，再 updateByPrimaryKeySelective 回写；接口返回 void、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | DateTransferController#dealAnswerRepeat 接收 @RequestParam(name="ids") List<Long>，进入答案去重处理逻辑 | DateTransferController#dealAnswerRepeat | 获得待清洗的答案 id 列表，继续执行 | `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L57-L58` |
| 2 | 无条件（前置校验通过后执行） | 用 ids 构造 ZPExample（andIn("id", ids)），调用 formAnswerMapper.selectByExample(example) 查询 xhy_form_answer | xhy_form_answer | 得到命中的答案记录集合 formAnswers；无命中时集合为空 | `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L61` |
| 3 | 仅在 L64 if (formAnswer.getAnswer() != null && formAnswer.getAnswer().size() > 0) 成立时触发 | 遍历 answer Map 每个 key 的 FormAnswerItem 列表，用 items.stream().distinct() 去重后覆盖 map 值（items 为空则跳过） | XhyFormAnswer.answer | 内存中每个问题的选项列表去除重复项 | `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L64-L72` |
| 4 | 仅在 L64 if (formAnswer.getAnswer() != null && formAnswer.getAnswer().size() > 0) 成立时触发 | 以 formAnswer.getId() 与去重后的 answer 构造 saveItem，调用 formAnswerMapper.updateByPrimaryKeySelective(saveItem) 更新 xhy_form_answer | xhy_form_answer | 该条答案的 answer 字段按去重结果回写；answer 为空的记录跳过不更新 | `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L76`, `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L64` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：formAnswerMapper.updateByPrimaryKeySelective(saveItem) 逐条按主键更新 answer 字段；仅在 L64 if (formAnswer.getAnswer() != null && formAnswer.getAnswer().size() > 0) 成立时执行（`xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L76`, `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L64`）

### 5.3 边界条件与异常分支

- 缺少 ids 请求参数 → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- ids 中元素不是合法 Long（类型转换失败） → 返回 HTTP 200、业务码 445（TypeMismatch 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- ids 未命中任何 xhy_form_answer 记录 → 查询结果为空集合，循环不执行，不产生写库；HTTP 200 且无响应体（`xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L61`）
- 某条答案的 answer 为空或 size 为 0 → 跳过该记录的去重与更新，不写库；其余记录继续处理（`xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L64`）

### 5.4 静态不可判定 / 待核实项

- XhyFormAnswer.answer 的 JSON/TypeHandler 持久化细节未在 digest 源码切片中展开
- 接口返回 void 且无统一包装，成功时响应体形态未在 digest 中给出
- ids 为空列表时 andIn 生成的 SQL 行为未静态判定
- 无事务保护，循环更新中途异常时已更新的记录不会回滚

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `formAnswerMapper.selectByExample(example)` | `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L61` |
| `write` (DML) | `xhy_form_answer` | L64 if (formAnswer.getAnswer() != null && formAnswer.getAnswer().size() > 0) | `formAnswerMapper.updateByPrimaryKeySelective(saveItem)` | `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L76` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.DateTransferController#dealAnswerRepeat(java.util.List)` → `xhy-api/src/main/java/com/shy/admin/controller/DateTransferController.java#L57-L79`
