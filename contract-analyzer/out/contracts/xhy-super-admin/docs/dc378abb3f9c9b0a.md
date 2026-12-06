# `GET /superAdmin/admin/list` — list

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `dc378abb3f9c9b0a` |
| 声明路径模板 | `/superAdmin/admin/list` |
| 解析后路径 | `/superAdmin/admin/list` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperAdminController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L45-L58` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：6） |

> Javadoc: 获取管理员账号列表 @param type  管理员身份标识 0普通用户 1普通管理员 2高级管理员(销售) 3超级管理员 4技术支持 @return

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `page` | `java.lang.Integer` | 是 | - |  |
| `query` | `size` | `java.lang.Integer` | 是 | - |  |
| `query` | `type` | `java.lang.Integer` | 否 | `2` |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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
      "type": "object",
      "additionalProperties": true,
      "x-observedMapKeys": [
        "total",
        "list"
      ]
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端 GET /superAdmin/admin/list 接口，分页查询 `xhy_admin` 中 shId=0、未删除且指定 isAdmin 类型的管理员列表，并分批关联查询用户表补全 username 与 mobile 后返回 total 和 list。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 通过全局频控、Bearer 令牌认证及 /superAdmin 超管主体校验且参数绑定成功 | 校验并接收查询参数 page、size（必填）与 type（默认 "2"），调用 PageHelper.startPage(page, size) 开启分页，随后调用 adminService.getAdminListByType(type) | SuperAdminController#list, PageHelper.startPage, AdminServiceImpl#getAdminListByType | 开启分页拦截并进入管理员列表查询逻辑 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L50-L53` |
| 2 | 无前置分支 | 构造 ZPExample(XhyAdmin.class)，按 shId=0、isAdmin=type、deleted=false 条件调用 adminMapper.selectByExample(aex) 查询 `xhy_admin` 表 | `xhy_admin`, adminMapper.selectByExample | 获得分页后的 XhyAdmin 列表；若为空则在 L97-L99 直接返回空列表 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L93-L96` |
| 3 | adminRows 非空且去重后的 userIds 非空 | 提取 userIds 并通过 userService.getByIds -> userQueryService.getByIds -> BatchExecutor.batchMap 按批去重分片，以 andIn("id", batch) 调用 userMapper.selectByExample 查询 XhyUser 并组装为 Map<Long, XhyUser> | UserQueryServiceImpl#getByIds, BatchExecutor.batchMap, userMapper.selectByExample | 得到 userId 到 XhyUser 的映射；若 userIds 为空则返回空 Map | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L100-L106`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`, `xhy-common/src/main/java/com/shy/common/util/BatchExecutor.java#L76-L91` |
| 4 | adminRows 非空 | 遍历 adminRows，调用 applyUserInfo 将匹配用户的 username 和 mobile 填充到各 XhyAdmin 对象（无匹配用户时置为 null） | AdminServiceImpl#applyUserInfo | 补全管理员列表中的用户名与手机号信息 | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L107-L118` |
| 5 | getAdminListByType 正常返回 | 使用 PageInfo.of(sales).getTotal() 获取总条数并与 list 一起封装进 Map，通过 ResponseUtil.ok(map) 返回 | PageInfo.of, ResponseUtil.ok | 返回 HTTP 200、业务码 0 且包含 total 与 list 的 JSON 响应 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L54-L58` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 page 或 size → 触发 MissingServletRequestParameterException，由 GlobeExceptionHandler 处理返回 HTTP 200、业务码 443（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L51`）
- 请求参数 page、size 或 type 类型转换/绑定失败 → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 处理返回 HTTP 200、业务码 445（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L51`）
- 按条件未查询到任何管理员记录（adminRows.isEmpty()） → 直接返回空 ArrayList，不再执行 setUserInfo 及后续用户查询（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L97-L99`）
- 未匹配到对应 XhyUser 记录（user == null） → 将管理员对象的 username 和 mobile 字段设为 null（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L111-L115`）

### 5.4 静态不可判定 / 待核实项

- CallerStackUtil.DEFAULT_BATCH_SIZE 的具体数值及 BatchExecutor.warnIfOversize 的告警阈值未在源码切片中展开
- XhyUser 对应的物理表名未在 staticFacts.tablesRead 中列出，仅从切片代码可见通过 userMapper.selectByExample 查询 XhyUser
- PageHelper.startPage 对后续查询的分页 SQL 改写及 count 查询细节属于框架拦截器行为，未在源码切片中展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExample(aex)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L96` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperAdminController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminController.java#L45-L58`
- `[L1 service]` `com.shy.db.service.impl.AdminServiceImpl#getAdminListByType(java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L92-L102`
- `[L2 service]` `com.shy.db.service.impl.AdminServiceImpl#setUserInfo(java.util.List)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L104-L108`
- `[L3 service]` `com.shy.db.service.impl.UserServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L123-L126`
- `[L3 service]` `com.shy.db.service.impl.AdminServiceImpl#applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118`
- `[L4 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L57-L69`
