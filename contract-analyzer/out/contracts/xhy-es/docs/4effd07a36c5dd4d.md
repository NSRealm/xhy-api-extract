# `GET /admin/es/server/searchMember` — searchByKeyword

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-es` (`xhy-es`, 端口 `8094`) |
| 路由 ID | `4effd07a36c5dd4d` |
| 声明路径模板 | `/admin/es/server/searchMember` |
| 解析后路径 | `/admin/es/server/searchMember` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.es.controller.ServerController#searchByKeyword(java.lang.Integer,java.lang.String,org.springframework.data.domain.Pageable)` |
| 声明返回类型 | `com.shy.common.dto.MemberSearchResult` |
| 源码位置 | `xhy-es/src/main/java/com/es/controller/ServerController.java#L35-L45` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |
| 内部 Feign 调用方 | `EsClient.searchMember(java.lang.Integer,java.lang.String)` |

> Javadoc: 根据关键词搜索会员 @param keyword  关键词 @return 搜索结果

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `keyword` | `java.lang.String` | 是 | - |  |
| `query` | `page,size,sort` | `org.springframework.data.domain.Pageable` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "members": {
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
            "x-jacksonRule": "CustomLongSerializer",
            "description": "会员ID"
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ],
            "description": "shId"
          },
          "formFields": {
            "type": "array",
            "items": {
              "type": "object",
              "properties": {
                "fieldName": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "字段名称"
                },
                "value": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "字段值"
                }
              },
              "x-javaType": "com.shy.common.dto.MemberSearchResult.FieldAnswer"
            },
            "description": "动态表单字段（用于高亮显示）"
          }
        },
        "x-javaType": "com.shy.common.dto.MemberSearchResult.MemberSearchResultItem"
      },
      "description": "会员列表"
    },
    "total": {
      "type": [
        "integer",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "description": "总记录数"
    },
    "pageNum": {
      "type": [
        "integer",
        "null"
      ],
      "description": "当前页码"
    },
    "pageSize": {
      "type": [
        "integer",
        "null"
      ],
      "description": "每页大小"
    },
    "totalPages": {
      "type": [
        "integer",
        "null"
      ],
      "description": "总页数"
    }
  },
  "x-javaType": "com.shy.common.dto.MemberSearchResult"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：免认证公共服务端会员检索接口，根据商户 ID（shId）、关键词（keyword）和分页参数（Pageable），在 Elasticsearch 的 EsMember 嵌套字段 formFields.value 上执行全文检索并启用 <mark> 高亮；对命中会员过滤出与高亮片段匹配的表单字段并替换为高亮文本，返回总数与会员结果列表。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求匹配安全链白名单 /**/server/** 时跳过认证与主体校验 | 放行请求并绑定查询参数 shId（必填）、keyword（必填）及可选分页参数 pageable（page/size/sort） | ServerController#searchByKeyword | 参数绑定成功进入控制器；缺失必填参数返回 HTTP 200 业务码 443，类型或绑定失败返回 HTTP 200 业务码 445 | `xhy-es/src/main/java/com/es/controller/ServerController.java#L41-L42` |
| 2 | 进入控制器方法后顺序执行 | 打印搜索关键词日志并调用 esMemberService.search(shId, keyword, pageable) | EsMemberService#search | 记录 info 日志并将请求转交服务层处理 | `xhy-es/src/main/java/com/es/controller/ServerController.java#L43-L44` |
| 3 | 进入 EsMemberService.search 后执行 | 构建 shId 精确匹配与 nested("formFields", matchQuery("formFields.value", keyword), ScoreMode.Avg) 查询，配置 <mark>/</mark> 高亮（字段 formFields.value，requireFieldMatch=false）并结合 pageable 构建 NativeSearchQuery | NativeSearchQuery, HighlightBuilder | 生成带高亮与分页的 ES 查询对象 | `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L40-L60` |
| 4 | 查询对象构建完成后执行 | 执行 elasticsearchOperations.search(searchQuery, EsMember.class) 并写入总命中数 totalHits | elasticsearchOperations, EsMember, MemberSearchResult | 获取 SearchHits<EsMember> 并初始化 MemberSearchResult 的 total 字段 | `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L62-L65` |
| 5 | 对每条 SearchHit<EsMember> 依次处理，其中通过 matchByHighlightFragments 与 pickHighlightForValue 去除非 mark HTML 标签及 mark 标签后按子串包含关系匹配原字段值 | 遍历命中记录，复制 EsMember 属性到 MemberSearchResultItem，基于高亮片段筛选命中的 formFields 并用高亮片段替换原值 | MemberSearchResult.MemberSearchResultItem, MemberSearchResult.FieldAnswer | 生成只包含命中高亮的 FieldAnswer 列表并组装为 MemberSearchResultItem 列表 | `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L67-L87`, `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L93-L117` |
| 6 | 所有命中文档转换完成后执行 | 设置 members 列表并直接返回 MemberSearchResult（HTTP 200 JSON） | MemberSearchResult | 向客户端返回包含 total 与 members 的 MemberSearchResult JSON 响应 | `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L89-L90`, `xhy-es/src/main/java/com/es/controller/ServerController.java#L44-L44` |

### 5.2 副作用汇总

- **logging** `SLF4J log`：在控制器层记录包含 keyword 的 info 日志（`xhy-es/src/main/java/com/es/controller/ServerController.java#L43-L43`）
- **elasticsearch_read** `elasticsearchOperations (EsMember)`：通过 elasticsearchOperations.search 对 EsMember 索引执行带嵌套查询、分页和高亮的只读搜索（`xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L62-L62`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId 或 keyword 时 → 由 GlobeExceptionHandler 处理，返回 HTTP 200，业务码 443（`xhy-es/src/main/java/com/es/controller/ServerController.java#L41-L42`）
- shId 等参数类型转换或绑定校验失败（含非 String 类型 @RequestParam 空白串转 null 解析器处理）时 → 由 GlobeExceptionHandler 处理，返回 HTTP 200，业务码 445（`xhy-es/src/main/java/com/es/controller/ServerController.java#L41-L42`）
- 命中文档的 hit.getHighlightFields().get("formFields.value") 为 null 或空列表时 → matchByHighlightFragments 返回 false，对应会员项的 formFields 过滤为空列表（`xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L73-L85`, `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L93-L104`）
- EsMember 的 formFields 字段值为 null 时 → 调用 e.getFormFields().stream() 会抛出 NullPointerException（控制器未捕获该异常，将向上抛出）（`xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L74-L75`）
- elasticsearchOperations.search 或服务内发生运行时异常时 → 本接口未设置 try-catch，异常直接从控制器向上抛出（`xhy-es/src/main/java/com/es/controller/ServerController.java#L42-L44`）

### 5.4 静态不可判定 / 待核实项

- 未传 page/size/sort 时 Spring Data Pageable 的默认分页大小与排序规则未在源码切片中体现。
- EsMember、MemberSearchResult 的具体字段结构及 Elasticsearch 索引配置未在源码切片中展开。
- 控制器未捕获服务层可能抛出的异常（如 ES 查询异常或 formFields 为 null 引发的 NPE），GlobeExceptionHandler 对这些未捕获运行时异常的最终 HTTP/业务码映射未在切片中展开。

### 5.5 静态确定性行为证据表

- 数据库读写：未在静态调用闭包中检测到直接表操作。

**调用链源码切片索引**：

- `[L0 controller]` `com.es.controller.ServerController#searchByKeyword(java.lang.Integer,java.lang.String,org.springframework.data.domain.Pageable)` → `xhy-es/src/main/java/com/es/controller/ServerController.java#L35-L45`
- `[L1 service]` `com.es.service.es.EsMemberService#search(java.lang.Integer,java.lang.String,org.springframework.data.domain.Pageable)` → `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L40-L91`
- `[L2 service]` `com.es.service.es.EsMemberService#matchByHighlightFragments(java.lang.String,java.util.List)` → `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L93-L104`
- `[L2 service]` `com.es.service.es.EsMemberService#pickHighlightForValue(java.lang.String,java.util.List)` → `xhy-es/src/main/java/com/es/service/es/EsMemberService.java#L106-L117`
