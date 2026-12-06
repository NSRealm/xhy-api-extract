# `GET /mina/wx/my/industryTags` — getIndustryList

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e80aa7aac3ea99b2` |
| 声明路径模板 | `/${minaCp.name}/wx/my/industryTags` |
| 解析后路径 | `/mina/wx/my/industryTags` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMyInfoController#getIndustryList(java.lang.Integer,java.lang.Boolean)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L275-L279` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：5） |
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
| `query` | `used` | `java.lang.Boolean` | 否 | `false` |  |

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
              "integer",
              "null"
            ]
          },
          "parentId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "type": {
            "type": [
              "integer",
              "null"
            ]
          },
          "tagName": {
            "type": [
              "string",
              "null"
            ]
          },
          "tagImg": {
            "type": [
              "string",
              "null"
            ],
            "description": "标签图片（迁自 zp_supply_tag，供需/产品/协会等分类专用，其它 type 可为空）"
          },
          "btnText": {
            "type": [
              "string",
              "null"
            ],
            "description": "底部按钮文字（迁自 zp_supply_tag，供需专用，最长 20 字符）"
          },
          "unfoldText": {
            "type": [
              "string",
              "null"
            ],
            "description": "展开全文自定义文字（迁自 zp_supply_tag，供需专用）"
          },
          "isShow": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "formId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ]
          },
          "supplyId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "deleted": {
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
          "childNum": {
            "type": [
              "integer",
              "null"
            ],
            "description": "二级子分类数量（一级分类列表回显用，非表字段）"
          },
          "childTags": {
            "type": "array",
            "items": {
              "type": [
                "object",
                "null"
              ],
              "x-ref": "com.shy.db.entity.XhyClassification"
            },
            "description": "二级子分类（树形接口装配用，非表字段）"
          },
          "industryName": {
            "type": [
              "string",
              "null"
            ]
          },
          "categoryName": {
            "type": [
              "string",
              "null"
            ]
          },
          "categorySn": {
            "type": [
              "integer",
              "null"
            ]
          }
        },
        "x-javaType": "com.shy.db.entity.XhyClassification"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端按租户查询行业标签（行业分类）列表，GET /mina/wx/my/industryTags，shId 必填、used 默认 false。会员端 /mina/** 匿名准入，另受 Bearer/开发环境内网免登、参数空白转 null 与请求签名校验等横切规则约束。先无条件按 shId+type=INDUSTRY+deleted=0 查询 xhy_classification 并按 sort_order、id 排序；仅当 used=true 时再查 zp_member_industry 取会员已选行业并过滤分类，最终 ResponseUtil.ok 返回；无写库、无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 绑定 @RequestParam Integer shId（必填）与 @RequestParam(defaultValue = "false") Boolean used，随后调用 userIndustryService.getListByShIdWithMember(shId, used) | GET /mina/wx/my/industryTags, shId, used | 得到 shId 与 used（未传时为 false） | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L275-L279` |
| 2 | 无条件（前置校验通过后执行） | getListByShIdWithMember 先调用 classificationService.getListByType(shId, INDUSTRY, null)，经 classificationMapper.selectByExample(example) 查询 xhy_classification（shId、type、deleted=0，按 sort_order asc, id 排序） | xhy_classification, classificationMapper.selectByExample | 得到该租户下的行业分类列表 industryTagList | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L80-L88` |
| 3 | 仅在 L83 if (used) 成立时触发 | getMemberIndustryByShId(shId) 构造 ZPExample 并调用 memberIndustryMapper.selectByExample(example) 查询 zp_member_industry（shId、deleted=0），映射为 industryId 列表 | zp_member_industry, memberIndustryMapper.selectByExample | 得到会员已选行业 id 列表 memberIndustry | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L273-L277` |
| 4 | 仅在 L83 if (used) 成立时触发 | industryTagList.removeIf(e -> !memberIndustry.contains(e.getId())) 过滤掉会员未选中的行业分类 | industryTagList, memberIndustry | 分类列表仅保留会员已选行业 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L80-L88` |
| 5 | 无条件（前置校验通过后执行） | 控制器调用 ResponseUtil.ok(list) 以统一响应体包装行业分类列表 | ResponseUtil.ok, XhyClassification 列表 | 返回 HTTP 200、业务码 0，data 为行业分类数组 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L277-L279`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 未传必填参数 shId（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443（缺少必填请求参数，由 GlobeExceptionHandler 统一处理）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 或 used 类型转换失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- ClassificationTypeEnum.INDUSTRY 的具体 type 数值未在切片中展开，仅确认以枚举 getType() 传入。
- ZPExample 生成的 SQL 细节由 MyBatis 框架动态拼装；租户不存在时源码无校验分支，将返回空列表。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_member_industry` | L83 if (used) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L276` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMyInfoController#getIndustryList(java.lang.Integer,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L275-L279`
- `[L1 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#getListByShIdWithMember(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L80-L88`
- `[L2 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41`
- `[L2 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#getMemberIndustryByShId(java.lang.Integer)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L273-L277`（条件：`L83 if (used)`）
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`
