# `GET /mms/apply/template/applyEnableTemplates` — 当前用户可发起的申请中心模板

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b4c119fd58d4efeb` |
| 声明路径模板 | `/mms/apply/template/applyEnableTemplates` |
| 解析后路径 | `/mms/apply/template/applyEnableTemplates` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsApplyTemplateController#applyEnableTemplates(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsApplyTemplateController.java#L30-L35` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |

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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "id": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "title": {
            "type": [
              "string",
              "null"
            ]
          },
          "iconImg": {
            "type": [
              "string",
              "null"
            ]
          },
          "processType": {
            "type": [
              "integer",
              "null"
            ],
            "description": "ProcessTypeEnum.type"
          },
          "bizRefId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "业务关联 id，含义随 process_type（如 OA 为 xhy_oa_template.id）"
          },
          "processTemplateId": {
            "type": [
              "integer",
              "null"
            ],
            "description": "绑定的流程模板ID（当前退会申请使用）"
          },
          "applyRole": {
            "type": [
              "integer",
              "null"
            ],
            "description": "0 用户 1 会员 2 管理员"
          },
          "applyBranch": {
            "type": [
              "integer",
              "null"
            ],
            "description": "0 总会 -1 不限制 -2 所有分支机构 其他为 branchId"
          },
          "online": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ]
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
          },
          "bizRefName": {
            "type": [
              "string",
              "null"
            ],
            "description": "关联业务展示名（列表回填，非库字段）"
          }
        },
        "x-javaType": "com.shy.db.entity.XhyApplyTemplate"
      }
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/apply/template/applyEnableTemplates 查询当前登录用户可发起的申请中心模板列表，要求 Bearer 令牌登录并通过 @LoginInfo 注入 XhyPrincipal、必填 query 参数 shId。服务按 shId、deleted=0、online=1 构造查询条件：管理员按 applyBranch 白名单（-1/-2/当前管理分支，adminBranch<=0 时为 -1/0）且 applyRole=2 过滤，非管理员按 isMember 取 applyRole=1 或 0。仅读取 xhy_apply_template 一张表，无写库、无跨服务调用，返回 ResponseUtil.ok(列表)。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器绑定 @RequestParam Integer shId 与 @LoginInfo XhyPrincipal principal，随后调用 applyTemplateService.applyEnableTemplates(shId, principal) | MmsApplyTemplateController.applyEnableTemplates, XhyPrincipal | 参数与登录态就绪后进入服务；缺 shId 走 443、类型错误走 445、上下文缺失走 426 | `xhy-api/src/main/java/com/shy/mms/controller/MmsApplyTemplateController.java#L30-L34` |
| 2 | 无条件（前置校验通过后执行） | 构造 ZPExample：shId、deleted=0、online=1；principalType 为 ADMIN 时按 adminBranch 追加 applyBranch in 列表且 applyRole=2，否则按 isMember 设 applyRole=1/0 | xhy_apply_template, XhyPrincipal.principalType | 得到按租户、上架状态与发起人身份过滤的查询条件 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ApplyTemplateServiceImpl.java#L302-L311` |
| 3 | 无条件（前置校验通过后执行） | applyTemplateMapper.selectByExample(example) 从 xhy_apply_template 查询符合条件的模板，再由 ResponseUtil.ok 包装返回 | xhy_apply_template | 返回 HTTP 200、业务码 0 与模板列表 JSON；无匹配时返回空列表 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ApplyTemplateServiceImpl.java#L312`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 请求缺少必填参数 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException → badArgument）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 不是合法整数 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException → badArgumentValue）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @LoginInfo 登录上下文缺失（无法解析 XhyPrincipal） → 返回 HTTP 200、业务码 426（NoAuthorityException → noResource）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- principal.getPrincipalType() 与 isMember() 的取值语义由登录主体构建逻辑决定，本接口闭包内未展示。
- 查询未分页也未显式排序，返回列表顺序依赖数据库默认行为，无法静态确定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_apply_template` | 无条件 | `applyTemplateMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ApplyTemplateServiceImpl.java#L312` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsApplyTemplateController#applyEnableTemplates(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsApplyTemplateController.java#L30-L35`
- `[L1 service]` `com.shy.db.service.impl.ApplyTemplateServiceImpl#applyEnableTemplates(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ApplyTemplateServiceImpl.java#L300-L313`
