# `GET /mina/wx/expertApply/applyTypes` — 申请可选的专家类型

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9dd4bbf52cea2b7e` |
| 声明路径模板 | `/${minaCp.name}/wx/expertApply/applyTypes` |
| 解析后路径 | `/mina/wx/expertApply/applyTypes` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxExpertApplyController#applyTypes(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L75-L79` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |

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
          "actorTypeId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "关联的人员类型id（xhy_actor_type.id）；0=默认专家类型，沿用全局专家表单与模板"
          },
          "typeName": {
            "type": [
              "string",
              "null"
            ],
            "description": "专家类型名称：专家库 tab 名、申请页选项名"
          },
          "docTemplate": {
            "type": [
              "string",
              "null"
            ],
            "description": "该类型的申请表模板；为空表示沿用全局专家表单上的模板"
          },
          "enable": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否启用：停用后不出现在专家库 tab 与申请页选项"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ],
            "description": "排序号：同租户内独立序列，默认类型恒为最小"
          },
          "deleted": {
            "type": [
              "boolean",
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
          }
        },
        "x-javaType": "com.shy.db.entity.XhyExpertApplyType"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端申请可选的专家类型查询接口（GET /mina/wx/expertApply/applyTypes），按必填 shId 返回该商会已启用且未软删的专家类型列表。接口走 /mina/** 匿名准入并叠加 Bearer/内网免登、请求签名与全局 IP+URI 频控。数据流为控制器→ExpertApplyTypeServiceImpl#getEnabledList→selectList，最终 expertApplyTypeMapper.selectByExample 只读查询 xhy_expert_apply_type 并按 sort_order asc, id asc 排序；无写库、Feign、事务与事件副作用，成功返回 HTTP 200、业务码 0。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求到达控制器即执行） | 绑定 @RequestParam 必填参数 shId，并经过 /mina/** 匿名准入、Bearer/内网免登、请求签名与全局 IP+URI 频控横切。 | WxExpertApplyController#applyTypes, shId | 参数合法时进入业务逻辑；缺少 shId 映射业务码 443，类型转换失败映射 445。 | `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L75-L79` |
| 2 | 无条件（前置校验通过后执行） | 控制器调用 expertApplyTypeService.getEnabledList(shId)，服务内转发 selectList(shId, Boolean.TRUE) 查启用类型。 | ExpertApplyTypeServiceImpl#getEnabledList, selectList | 以 enable=true 条件进入列表查询。 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L73-L76` |
| 3 | 无条件（前置校验通过后执行） | selectList 构造 ZPExample：shId 相等、deleted=0、enable=true，排序 sort_order asc, id asc，执行 expertApplyTypeMapper.selectByExample(example) 读 xhy_expert_apply_type。 | xhy_expert_apply_type, expertApplyTypeMapper.selectByExample | 返回该商会已启用的专家类型列表；已软删或停用的类型被条件过滤。 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L361` |
| 4 | 无条件（前置校验通过后执行） | 查询结果 list 为 null 时转为空 ArrayList，控制器用 ResponseUtil.ok(...) 包装返回。 | ResponseUtil.ok | 返回 HTTP 200、业务码 0，data 为专家类型列表（可能为空列表）。 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359-L361`, `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L77-L78` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一映射）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换失败（shId 传入非整数） → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 该商会无已启用（enable=true）的专家类型 → 返回 HTTP 200、业务码 0，data 为空列表。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L361`）
- 专家类型已软删（deleted=1）或未启用（enable≠true） → 该类型不出现在返回列表中（查询条件 deleted=0 且 enable=true）。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L358`）

### 5.4 静态不可判定 / 待核实项

- 返回体 XhyExpertApplyType 的字段明细未在切片中展示，无法静态确认前端可用的完整字段集。
- 接口未校验 shId 对应商会是否存在，未知 shId 预计仅返回空列表而非报错。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxExpertApplyController#applyTypes(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxExpertApplyController.java#L75-L79`
- `[L1 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#getEnabledList(java.lang.Integer)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L73-L76`
- `[L2 service]` `com.shy.db.service.impl.ExpertApplyTypeServiceImpl#selectList(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L351-L361`
