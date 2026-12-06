# `GET /admin/homeIcon/activityList` — 活动标题列表，无分页

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `8ab5263c2ee0fddd` |
| 声明路径模板 | `/admin/homeIcon/activityList` |
| 解析后路径 | `/admin/homeIcon/activityList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminHomeIconController#activityList(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L70-L74` |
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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "id": {
            "type": [
              "integer",
              "null"
            ],
            "description": "主键id，确定某一活动"
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ],
            "description": "商会id"
          },
          "title": {
            "type": [
              "string",
              "null"
            ],
            "description": "活动主题"
          },
          "thumbImg": {
            "type": [
              "string",
              "null"
            ],
            "description": "活动配图；编辑时空串表示清空，未传或 null 表示保留原值。"
          },
          "foreword": {
            "type": [
              "string",
              "null"
            ],
            "description": "活动简介"
          },
          "activityStartTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss",
            "description": "活动开始时间"
          },
          "activityEndTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss",
            "description": "活动结束时间"
          },
          "activityAddress": {
            "type": [
              "string",
              "null"
            ],
            "description": "活动地址"
          },
          "organizersIntroduction": {
            "type": [
              "string",
              "null"
            ],
            "description": "主办单位介绍"
          },
          "coOrganizersIntroduction": {
            "type": [
              "string",
              "null"
            ],
            "description": "协办单位介绍"
          },
          "guidanceUnit": {
            "type": [
              "string",
              "null"
            ]
          },
          "sponsor": {
            "type": [
              "string",
              "null"
            ],
            "description": "赞助单位"
          },
          "note": {
            "type": [
              "string",
              "null"
            ]
          },
          "participants": {
            "type": [
              "string",
              "null"
            ],
            "description": "参加人员"
          },
          "publishTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss",
            "description": "发布时间，或上线时间"
          },
          "publishStatus": {
            "type": [
              "integer",
              "null"
            ],
            "description": "发布的状态"
          },
          "orgId": {
            "type": [
              "integer",
              "null"
            ],
            "description": "会员大会指定参与的组织架构"
          },
          "publicStatus": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "checkRepeat": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否允许重复签到"
          },
          "checkIn": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否开启签到打卡：1开启 0关闭打卡与签到分开处理：扫码即记录、免签名免提交，可重复打卡，不回写 check_status"
          },
          "signUpCardConfig": {
            "type": [
              "string",
              "null"
            ],
            "description": "通行证配置"
          },
          "auditStatus": {
            "type": [
              "integer",
              "null"
            ],
            "description": "活动审核状态 -1: 拒绝 0: 待审核 1: 已通过"
          },
          "voteClassification": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "关联表决分组id 默认0无分组"
          },
          "rejectReason": {
            "type": [
              "string",
              "null"
            ],
            "description": "审核拒绝缘由"
          },
          "onTop": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "onHot": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "showRegisters": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "searchRegisterEnable": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "showAgenda": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "showIntro": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "活动介绍入口是否显示（长辈版入口清单用），默认 1"
          },
          "signupSeniorModeEnable": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "活动报名页长辈版展示开关，默认 0（关闭时走原详情页）"
          },
          "signupSeniorEntryOrder": {
            "type": [
              "string",
              "null"
            ],
            "description": "长辈版入口顺序，逗号分隔，元素为内置 key 或 icon:{id}"
          },
          "signupSeniorThemeColor": {
            "type": [
              "string",
              "null"
            ],
            "description": "长辈版主色，空表示跟随协会主题色"
          },
          "showRegistersType": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "branchPartake": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "show
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端首页图标配置的「活动标题列表」接口，返回当前租户已发布活动的 id 与 title，无分页。位于 /admin 前缀下需管理端管理员鉴权（Bearer 令牌 + 主体类型校验，开发环境内网可免登直连），shId 由 @RequestShId 注入。数据流为构造 ZPExample 条件后单次只读查询 xhy_activity 并包装返回，无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（管理端鉴权通过且 @RequestShId 注入 shId 后执行） | 构造 ZPExample：shId 相等、deleted=0、publishStatus=1，按 activity_start_time desc 排序并只 selectProperties(id,title) | ZPExample | 得到活动标题查询条件 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L2016-L2020` |
| 2 | 无条件（查询条件构造完成后执行） | 调用 activityMapper.selectByExample(example) 查询 xhy_activity 表，返回活动 id 与标题列表 | xhy_activity | 返回 List<XhyActivity>（仅含 id、title，无分页） | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L2021`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L2014-L2022` |
| 3 | 无条件（查询正常返回后执行） | 通过 ResponseUtil.ok(activityService.getTitles(shId)) 包装响应 | ResponseUtil | 返回 HTTP 200、业务码 0 的活动标题列表 | `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L70-L74` |

### 5.3 边界条件与异常分支

- @RequestShId 上下文注入缺失（未登录或解析抛 NoAuthorityException） → 由 GlobeExceptionHandler 统一包装为 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 当前租户无已发布（publishStatus=1）且未删除的活动 → 返回空列表，HTTP 200、业务码 0（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L2016-L2021`）

### 5.4 静态不可判定 / 待核实项

- 接口无分页，活动数量多时返回全量列表，静态摘要未给出数量上限。
- ZPExample 生成的具体 SQL 及实体字段映射由框架决定，摘要未展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_activity` | 无条件 | `activityMapper.selectByExample(example)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L2021` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminHomeIconController#activityList(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminHomeIconController.java#L70-L74`
- `[L1 service]` `com.shy.db.service.impl.ActivityServiceImpl#getTitles(java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L2014-L2022`
