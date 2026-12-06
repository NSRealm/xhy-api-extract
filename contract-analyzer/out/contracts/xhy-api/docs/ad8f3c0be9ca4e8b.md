# `GET /admin/chamberConfig/processConfig` — processConfig

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ad8f3c0be9ca4e8b` |
| 声明路径模板 | `/admin/chamberConfig/processConfig` |
| 解析后路径 | `/admin/chamberConfig/processConfig` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminChamberConfigController#processConfig(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java#L55-L59` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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
      "properties": {
        "id": {
          "type": [
            "integer",
            "null"
          ]
        },
        "articleSecret": {
          "type": [
            "integer",
            "null"
          ],
          "description": "秘书处发文审核的流程模板ID"
        },
        "articleBranch": {
          "type": [
            "integer",
            "null"
          ],
          "description": "分支机构发文审核的流程模板ID"
        },
        "articleMember": {
          "type": [
            "integer",
            "null"
          ],
          "description": "会员投稿审核的流程模板ID"
        },
        "memberApply": {
          "type": [
            "integer",
            "null"
          ],
          "description": "入会申请的流程模板ID"
        },
        "memberOfferApply": {
          "type": [
            "integer",
            "null"
          ],
          "description": "会员任职申请流程"
        },
        "companyMemberApply": {
          "type": [
            "integer",
            "null"
          ],
          "description": "单位入会申请的流程模板ID"
        },
        "expertApply": {
          "type": [
            "integer",
            "null"
          ],
          "description": "专家申请的流程模板ID"
        },
        "expertModify": {
          "type": [
            "integer",
            "null"
          ],
          "description": "专家修改的流程模板ID"
        },
        "expertPointApply": {
          "type": [
            "integer",
            "null"
          ],
          "description": "专家积分申请 流程模板ID"
        },
        "memberPointApply": {
          "type": [
            "integer",
            "null"
          ],
          "description": "会员积分申请 流程模板ID"
        },
        "memberChangeApply": {
          "type": [
            "integer",
            "null"
          ],
          "description": "会员变更申请 流程模板ID"
        },
        "memberJobChangeApply": {
          "type": [
            "integer",
            "null"
          ],
          "description": "会员等级变更申请 流程模板ID从 member_change_apply 拆分而来，上线后历史数据默认复制保持一致"
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "updateTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "deleted": {
          "type": [
            "boolean",
            "null"
          ]
        }
      },
      "x-javaType": "com.shy.db.entity.XhyGlobalProcessConfig"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端查询全局流程配置：GET /admin/chamberConfig/processConfig，@RequestShId 注入当前租户 shId，属管理端接口，需 Bearer 令牌、管理端主体类型与请求签名校验。控制器调用 processTemplateService.getProcessConfig(shId)，以 shId 为主键读取 xhy_global_process_config 后由 ResponseUtil.ok 原样返回，无写库、无跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求进入后执行 | 控制器 processConfig(@RequestShId Integer shId) 接收 GET 请求，由 @RequestShId 解析器注入当前登录租户 ID | shId | 进入流程配置查询；shId 注入缺失时由全局异常处理器返回业务码 426 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java#L55-L59`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 前置校验通过后执行 | processTemplateService.getProcessConfig(shId) 调用 processConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_process_config | xhy_global_process_config | 返回 XhyGlobalProcessConfig 配置对象；无对应记录时返回 null | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042` |
| 3 | 前置校验通过后执行 | 控制器 ResponseUtil.ok(processConfig) 将配置对象包装为统一响应返回 | ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 为全局流程配置（可能为 null） | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java#L57-L58`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- @RequestShId 上下文注入缺失（未登录或管理端主体类型不符） → 返回 HTTP 200、业务码 426（NoAuthorityException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- shId 在 xhy_global_process_config 中无对应记录 → selectByPrimaryKey 返回 null，接口仍返回 HTTP 200、业务码 0，data 为 null（无显式空值处理）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042`, `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java#L57-L58`）

### 5.4 静态不可判定 / 待核实项

- XhyGlobalProcessConfig 返回字段与默认值处理未在 digest 中展开。
- 查询未附加额外租户/状态过滤，唯一条件为主键 shId，其数据初始化方式未在 digest 中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_global_process_config` | 无条件 | `processConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1041` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminChamberConfigController#processConfig(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberConfigController.java#L55-L59`
- `[L1 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getProcessConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1039-L1042`
