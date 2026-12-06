# `GET /mms/infoApp/article/templates` — 模板列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-info-service` (`xhy-info-service`, 端口 `8096`) |
| 路由 ID | `2b3fac9e696eecf5` |
| 声明路径模板 | `/mms/${application.prefix}/article/templates` |
| 解析后路径 | `/mms/infoApp/article/templates` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.info.controller.mms.MmsArticleController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-info-service/src/main/java/com/info/controller/mms/MmsArticleController.java#L86-L94` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：3） |
| 路径占位符 | `${application.prefix}` → `infoApp` (local) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 155 | `tenant` | `tenant.info-set-sharding` | xhy-info-service 通过 ShardingSphere 对逻辑表 xhy_info_set 按 sh_id 做物理分表（租户 500 独占 xhy_info_set_500，其余租户共用 xhy_info_set_0），不提供自动行级租户隔离。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shId` | `java.lang.Integer` | 否 | - |  |
| `query` | `type` | `java.lang.Integer` | 否 | - |  |
| `query` | `useType` | `java.lang.Integer` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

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
    },
    "data": {
      "type": "object",
      "properties": {
        "countId": {
          "type": [
            "string",
            "null"
          ]
        },
        "current": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "maxLimit": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "optimizeCountSql": {
          "type": "boolean"
        },
        "orders": {
          "type": "array",
          "items": {
            "x-javaType": "com.baomidou.mybatisplus.core.metadata.OrderItem"
          }
        },
        "searchCount": {
          "type": "boolean"
        },
        "size": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "total": {
          "type": "integer",
          "x-javaType": "J"
        },
        "pages": {
          "type": "string",
          "x-javaType": "J",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "list": {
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
                "description": "商会id，0为通用，非0为指定商会专用"
              },
              "templateName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "模板名称"
              },
              "thumbImg": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "模板缩略图"
              },
              "template": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "模板内容"
              },
              "type": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "模板类型  1商会要闻 2公告通知 3招商资讯 4党建活动 5工作报告     11样式标题  12样式正文  13样式首尾"
              },
              "useType": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "用途 1模板 2样式"
              },
              "usage": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "模板用途  1覆盖 2追加"
              },
              "deleted": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "是否删除  0未删除 1删除"
              },
              "createTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "模板创建时间"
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
            "x-javaType": "com.info.entity.bo.XhyNewsTemplateBo"
          }
        },
        "count": {
          "type": [
            "integer",
            "null"
          ]
        }
      },
      "x-javaType": "com.info.entity.common.XhyPage<com.info.entity.bo.XhyNewsTemplateBo>"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：后台管理端按商会 ID、新闻类型与使用类型分页查询自定义文章模板列表（固定 isCustom=1，按 shId、type、id 降序）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过 Bearer 认证、签名校验与防重放且参数绑定成功 | 接收 GET /mms/infoApp/article/templates 请求，绑定可选参数 shId、type、useType 及默认分页参数 page=1、size=10，并固定传入 isCustom=1 调用 newsTemplateService.findByShIdAndType(shId, type, useType, 1, page, size) | MmsArticleController#list, NewsTemplateServiceImpl#findByShIdAndType | 透传参数至 Service 与 DAO 层 | `xhy-info-service/src/main/java/com/info/controller/mms/MmsArticleController.java#L86-L94` |
| 2 | isCustom != null && isCustom == 1（当前入口固定传入 1）；type/useType 不为 null 时追加对应等值条件 | NewsTemplateServiceImpl#findByShIdAndType 调用 newsTemplateDao.findPage 构建 LambdaQueryWrapper<XhyNewsTemplate>：按非空的 type、useType 过滤；因 isCustom 固定为 1 命中 wrapper.eq(XhyNewsTemplate::getShId, shId)；按 shId、type、id 降序排列后执行 this.selectPage(page, size, wrapper) | XhyNewsTemplateDaoImpl#findPage | 返回 XhyPage<XhyNewsTemplateBo> 分页模板列表 | `xhy-info-service/src/main/java/com/info/service/impl/NewsTemplateServiceImpl.java#L26-L29`, `xhy-info-service/src/main/java/com/info/dao/impl/XhyNewsTemplateDaoImpl.java#L22-L38` |
| 3 | 查询完成 | Controller 将分页结果包装为 ResponseUtil.ok 返回 | MmsArticleController#list | 返回 HTTP 200，业务码 0 及模板分页数据 | `xhy-info-service/src/main/java/com/info/controller/mms/MmsArticleController.java#L93` |

### 5.3 边界条件与异常分支

- 请求参数类型转换或绑定失败（MethodArgumentTypeMismatchException） → 由 GlobeExceptionHandler 处理，返回 HTTP 200，业务码 445（`xhy-info-service/src/main/java/com/info/controller/mms/MmsArticleController.java#L91-L94`）

### 5.4 静态不可判定 / 待核实项

- staticFacts 未解析出 XhyNewsTemplate 对应的物理表名，且 this.selectPage 的底层分页及逻辑删除拦截器细节未在源码切片中展开。
- 当请求未传入 shId（shId == null）时，XhyNewsTemplateDaoImpl.java#L32 执行 wrapper.eq(XhyNewsTemplate::getShId, null) 的 SQL 语义依赖 MyBatis-Plus 具体行为，静态无法确定。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.info.controller.mms.MmsArticleController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/controller/mms/MmsArticleController.java#L86-L94`
- `[L1 service]` `com.info.service.impl.NewsTemplateServiceImpl#findByShIdAndType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/service/impl/NewsTemplateServiceImpl.java#L26-L29`
- `[L2 service]` `com.info.dao.impl.XhyNewsTemplateDaoImpl#findPage(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-info-service/src/main/java/com/info/dao/impl/XhyNewsTemplateDaoImpl.java#L22-L38`
