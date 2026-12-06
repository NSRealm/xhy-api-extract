# `GET /admin/form/chosenAbleApplyFields` — 获取申请表单页可添加的字段

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `93fa6cba21b2a2bf` |
| 声明路径模板 | `/admin/form/chosenAbleApplyFields` |
| 解析后路径 | `/admin/form/chosenAbleApplyFields` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminFormController#chosenAbleApplyFields(java.lang.Integer,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L449-L454` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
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
| `query` | `formId` | `java.lang.Long` | 是 | - |  |
| `query` | `pageId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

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
          "formId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "所属表单的id"
          },
          "pageId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "表单分页的id"
          },
          "refForm": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "子表单字段使用，引用的表单id，默认为0"
          },
          "refId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "fieldName": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段名"
          },
          "fieldProperty": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段属性名"
          },
          "paramType": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段类型，选择填空等，详见枚举"
          },
          "bzType": {
            "type": [
              "string",
              "null"
            ],
            "description": "业务类型"
          },
          "originFieldName": {
            "type": [
              "string",
              "null"
            ],
            "description": "原始字段名"
          },
          "scoreLimit": {
            "type": [
              "number",
              "null"
            ],
            "description": "得分上限"
          },
          "scoreCalcType": {
            "type": [
              "integer",
              "null"
            ],
            "description": "计分方式：1加分 2减分（整题统一）"
          },
          "tipMsg": {
            "type": [
              "string",
              "null"
            ],
            "description": "提示信息"
          },
          "fullTips": {
            "type": [
              "string",
              "null"
            ],
            "description": "详细说明"
          },
          "sampleFileUrl": {
            "type": [
              "string",
              "null"
            ],
            "description": "示例文件链接"
          },
          "defaultValue": {
            "type": [
              "string",
              "null"
            ],
            "description": "默认值"
          },
          "onShow": {
            "type": [
              "integer",
              "null"
            ],
            "description": "是否对外展示 0 不展示 1 展示"
          },
          "fixed": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否固定字段，固定字段无法删除隐藏"
          },
          "editable": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否可编辑"
          },
          "canExport": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否可导出"
          },
          "counterEnable": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否开启选项计数"
          },
          "modifyAudit": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否需要审核"
          },
          "required": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否必填"
          },
          "checkUnique": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否校验唯一性，如果同一个表单有多个字段需要校验，则组合校验"
          },
          "expertShow": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "评审是否可见"
          },
          "regEx": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段输入正则表达式"
          },
          "width": {
            "type": [
              "integer",
              "null"
            ],
            "description": "字段宽度 1标准宽度 2双倍宽度"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ],
            "description": "字段排序号"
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
          "oldId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "option": {
            "type": "array",
            "ite
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端获取申请表单页可添加的字段：GET /admin/form/chosenAbleApplyFields，需管理端 Bearer 令牌、管理端主体类型校验与请求签名防重放，@RequestShId 注入登录租户 shId。先按 shId+formId+pageId 取当前页字段，再按 formId 取已有申请字段，过滤掉已添加与不展示（onShow=0）的字段后返回剩余可选字段；只读无写库。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | formService.getChosenAbleApplyFields 内 getPageFields(shId, formId, pageId)：fieldMapper.selectByExample(example) 按 shId+formId+pageId+deleted=0 查 xhy_form_field，按 sort_order 升序 | xhy_form_field | 得到当前页全部字段列表 pageFields | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2260-L2262`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6509-L6515` |
| 2 | 无条件（前置校验通过后执行） | getApplyFields(formId)：applyFieldMapper.selectByExample(example) 按 formId+deleted=0 查 xhy_apply_field，取已存在的申请字段 | xhy_apply_field | 得到已添加字段集合 existIds | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2232-L2237`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236` |
| 3 | 无条件（前置校验通过后执行） | 对 pageFields 执行 removeIf：字段 id 已在 existIds 中或 e.getOnShow() == 0 的条目被移除，返回剩余字段 | xhy_form_field, xhy_apply_field | 返回当前页可添加到申请表单的字段列表（可能为空数组） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2263-L2266` |
| 4 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok(chosenAbleFields) | ResponseUtil | HTTP 200、业务码 0，data 为可选字段数组 | `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L452-L453`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 formId 或 pageId → HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- formId/pageId 参数类型不匹配（如非数字） → HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（如未登录或无租户身份） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 当前页字段全部已加入申请字段，或全部 onShow=0 → 过滤后列表为空，返回 HTTP 200、业务码 0、空数组（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2265`）
- 当前页无未删除字段（getPageFields 返回空列表） → 返回 HTTP 200、业务码 0、空数组（无业务异常分支）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2260-L2266`）

### 5.4 静态不可判定 / 待核实项

- getApplyFields 仅按 formId+deleted=0 查询、未带 shId 过滤，跨租户影响取决于表单 id 的唯一性。
- 若字段 onShow 为 null，removeIf 中 e.getOnShow() == 0 自动拆箱可能抛 NPE（实体默认值未在 digest 给出）。
- xhy_apply_field 与 xhy_form_field 的 id 对应关系未在 digest 中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6514` |
| `read` (SELECT) | `xhy_apply_field` | 无条件 | `applyFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminFormController#chosenAbleApplyFields(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminFormController.java#L449-L454`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#getChosenAbleApplyFields(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2260-L2267`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getPageFields(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6509-L6515`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getApplyFields(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2232-L2237`
