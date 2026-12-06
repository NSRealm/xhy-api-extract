# `GET /mms/homeIcon/list` — homeIconList

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `57f4eabfecddf8c7` |
| 声明路径模板 | `/mms/homeIcon/list` |
| 解析后路径 | `/mms/homeIcon/list` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsChamberController#homeIconList(java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsChamberController.java#L65-L72` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

> Javadoc: 工具栏列表（由 /admin/homeIcon/list 迁移：mms 端统一走 /mms 前缀，参数与 admin 接口一致）

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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
| `query` | `location` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `subjectId` | `java.lang.Long` | 否 | - |  |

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
          "shId": {
            "type": [
              "integer",
              "null"
            ],
            "description": "商会id"
          },
          "typeName": {
            "type": [
              "string",
              "null"
            ],
            "description": "icon类型"
          },
          "pagePath": {
            "type": [
              "string",
              "null"
            ],
            "description": "跳转路径"
          },
          "iconName": {
            "type": [
              "string",
              "null"
            ],
            "description": "图标的名字"
          },
          "imageUrl": {
            "type": [
              "string",
              "null"
            ],
            "description": "icon图片路径"
          },
          "iconClass": {
            "type": [
              "string",
              "null"
            ],
            "description": "css类名"
          },
          "iconType": {
            "type": [
              "integer",
              "null"
            ],
            "description": "1 常规图  2矢量图带边框 3矢量图无边框"
          },
          "location": {
            "type": [
              "integer",
              "null"
            ],
            "description": "icon位置  1首页 2我的页面 3活动工具栏 4 名片工具栏 5 首页自定义模块 6 mms首页 8 活动模板工具栏其余值为对应盒子（收纳盒）的id"
          },
          "online": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "1-上线，0-下线"
          },
          "categorySn": {
            "type": [
              "integer",
              "null"
            ],
            "description": "收纳盒绑定栏目的sn"
          },
          "disclaimer": {
            "type": [
              "string",
              "null"
            ],
            "description": "免责声明"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ],
            "description": "排序号"
          },
          "subjectId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "主体id"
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
            ],
            "description": "1-删除，0-不删除"
          },
          "otherSet": {
            "type": "object",
            "properties": {
              "showType": {
                "type": [
                  "integer",
                  "null"
                ]
              },
              "powerType": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "h5跳转进入权限 visitor - 访客 user - 用户"
              },
              "val": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "groupType": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "会员名录（单位会员）：分类展示 none / industry / tag"
              },
              "memberTagGroupIds": {
                "type": "array",
                "items": {
                  "type": [
                    "integer",
                    "null"
                  ]
                },
                "description": "会员名录（单位会员 + 会员标签）：限定展示的一级标签分组 id；空或空列表表示展示全部分组"
              },
              "wxFinderUserNameId": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "wxOfficialAccountId": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "wxStoreAppId": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "微信小店ID"
              },
              "valList": {
                "type": "array",
                "items": {
                  "type": [
                    "string",
                    "null"
                  ]
                }
              },
              "appId": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "appPath": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "liveType": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "直播工具项：1 视频号、2 直播小程序、3 腾讯会议 APP、4 腾讯会议小程序"
              },
              "meetingNo": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "album": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "orientation": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "albumId": {
                "type": [
                  "integer",
                  "null"
                ]
              },
    
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：mms 端工具箱列表查询接口（GET /mms/homeIcon/list，MmsChamberController）。需 Bearer 令牌认证，并受开发环境内网直连免登、请求签名、非 String 空白串转 null 与慢 SQL 监控等横切规则约束。按 shId、deleted=0 构造条件，location 非空时按位置过滤、为空时排除活动工具栏(3)与活动模板工具栏(8)，subjectId 非空时追加过滤，按 sort_order 排序后读取 xhy_home_icon 并以 ResponseUtil.ok 返回；只读无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器并完成鉴权、参数绑定后执行） | 完成 Bearer 令牌鉴权后绑定参数：shId 必填，location 缺省为 1，subjectId 可选 | shId, location, subjectId | 缺少 shId 时全局异常处理返回业务码 443，参数类型错误返回 445 | `xhy-api/src/main/java/com/shy/mms/controller/MmsChamberController.java#L65-L72`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置参数校验通过后执行） | 构造 ZPExample 条件：shId 相等、deleted=0；location 非空时 andEqualTo(location)，为空时 andNotEqualTo 排除活动工具栏与活动模板工具栏 | xhy_home_icon, ZPExample | 得到工具栏查询条件 criteria | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L50-L60` |
| 3 | 无条件（查询条件构造完成后执行） | subjectId 非空时追加 andEqualTo(subjectId)，并 setOrderByClause("sort_order") 设置排序 | xhy_home_icon, subjectId | 查询条件与排序最终确定 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L61-L64` |
| 4 | 无条件（查询条件构造完成后执行） | homeIconMapper.selectByExample(example) 查询 xhy_home_icon 工具栏列表 | xhy_home_icon | 返回按 sort_order 排序的工具栏记录列表 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L65` |
| 5 | 无条件（查询返回后执行） | ResponseUtil.ok(...) 包装列表结果返回 | 响应体 | HTTP 200、业务码 0，data 为工具栏列表 | `xhy-api/src/main/java/com/shy/mms/controller/MmsChamberController.java#L71`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/location/subjectId 参数类型转换失败 → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- location 缺省为 1，若显式传空白串会被非 String 空白串转 null 解析器转成 null，从而进入排除活动工具栏(3)与活动模板工具栏(8)的分支。
- xhy_home_icon 中 location 取 3/8 之外值以及 sort_order 重复时的最终顺序未在摘要中说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_home_icon` | 无条件 | `homeIconMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L65` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsChamberController#homeIconList(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsChamberController.java#L65-L72`
- `[L1 service]` `com.shy.db.service.impl.HomeIconServiceImpl#getList(java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/HomeIconServiceImpl.java#L48-L66`
