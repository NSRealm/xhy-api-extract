# `POST /superAdmin/api/undoCodeAudit` — undoCodeAudit

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `8f38fef8188baffb` |
| 声明路径模板 | `/superAdmin/api/undoCodeAudit` |
| 解析后路径 | `/superAdmin/api/undoCodeAudit` |
| 访问边界 | 超管主体（isAdmin ≥ 2） |
| 处理方法 | `com.shy.superAdmin.controller.SuperWxMaController#undoCodeAudit(java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1183-L1195` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-superadmin` | 已登录主体的 isAdmin 必须 ≥ 2（销售 2、超级管理员 3、技术支持 4），普通管理员（1）不可进入。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 否 | - |  |
| `queryOrForm` | `appId` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：超管端撤回小程序代码审核接口：调用微信 undoCodeAudit 接口撤回当前审核后，按 shId 将 `zp_chamber_version` 表对应记录的 auditStatus 更新为 4（已撤回）并返回成功。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 收到 POST /superAdmin/api/undoCodeAudit 请求 | 接收参数 shId 和 appId，获取 WxOpenMaService 实例并调用 wxMaService.undoCodeAudit() 向微信发起代码审核撤回 | 微信开放平台 undoCodeAudit 接口 | 撤回成功继续执行；失败则抛出 WxErrorException | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1183-L1186` |
| 2 | wxMaService.undoCodeAudit() 调用成功未抛异常 | 构造 ZpChamberVersion（shId、appId、auditStatus=4、updateTime），调用 chamberMinaVersionService.updateChamberVersion 按 shId 更新 `zp_chamber_version` 表 | `zp_chamber_version` | 将 `zp_chamber_version` 对应记录审核状态置为 4（已撤回）并更新时间戳 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1187-L1193`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/ChamberMinaVersionService.java#L32-L36` |
| 3 | 数据库更新完成 | 返回 ResponseUtil.ok() | HTTP 响应体 | 返回业务码 0 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1194` |

### 5.2 副作用汇总

- **external_api** `微信开放平台 undoCodeAudit 接口`：调用微信开放平台接口 wxMaService.undoCodeAudit() 撤回小程序代码审核（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1185-L1186`）
- **db_write** ``zp_chamber_version``：按 shId 选择性更新 `zp_chamber_version` 表的 appId、auditStatus（置为 4，已撤回）及 updateTime 字段（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1188-L1193`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/ChamberMinaVersionService.java#L32-L36`）

### 5.3 边界条件与异常分支

- shId 参数类型转换或绑定失败 → 静态契约显示参数类型转换或校验失败交由 GlobeExceptionHandler 返回业务码 445（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1184`）
- wxMaService.undoCodeAudit() 抛出 WxErrorException → 异常直接向外抛出，不执行后续 `zp_chamber_version` 状态更新及 ok 返回（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1184-L1186`）

### 5.4 静态不可判定 / 待核实项

- shId 与 appId 均未标注必填且无空值校验，传 null 时 wxMaService.undoCodeAudit() 与 ZPExample.andEqualTo("shId", null) 的实际运行效果未在切片中展开。
- WxErrorException 抛出后全局异常处理器 GlobeExceptionHandler 的具体响应未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_chamber_version` | 无条件 | `chamberVersionMapper.updateByExampleSelective(version,example)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/ChamberMinaVersionService.java#L35` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperWxMaController#undoCodeAudit(java.lang.Integer,java.lang.String)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWxMaController.java#L1183-L1195`
- `[L1 service]` `com.shy.db.service.ChamberMinaVersionService#updateChamberVersion(com.shy.db.entity.ZpChamberVersion)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/ChamberMinaVersionService.java#L32-L36`
