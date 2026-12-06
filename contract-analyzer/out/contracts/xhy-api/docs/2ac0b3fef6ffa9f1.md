# `GET /pcWeb/expert/showDirectoryFields` — 获取名录表头/详情字段

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2ac0b3fef6ffa9f1` |
| 声明路径模板 | `/pcWeb/expert/showDirectoryFields` |
| 解析后路径 | `/pcWeb/expert/showDirectoryFields` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcExpertController#showDirectoryFields(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcExpertController.java#L51-L55` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：14） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.domain-mapping-api` | 为 xhy-api 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（WebDomainSiteBo）：生产环境依据请求来源域名经 Redis/InfoClient 映射，非生产或预览白名单域名依据请求参数 siteId 或 xhId 定位。 |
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
| `query` | `location` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `mappingShId` | `pcWeb.domainShId` | 是 | `java.lang.Integer` |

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
          "pageId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "formId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "配置关联主体的id，可能为活动、新闻、培训"
          },
          "refForm": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "子表单类型使用，引用的formId"
          },
          "refId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "引用的字段id，如果没有则是0"
          },
          "fieldName": {
            "type": [
              "string",
              "null"
            ],
            "description": "题目名"
          },
          "checkUnique": {
            "type": "boolean",
            "description": "校验是否唯一"
          },
          "modifyAudit": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "needCover": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "markExpired": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "名录列表是否标识\"已过期\"（仅日期字段生效）"
          },
          "columnWidth": {
            "type": [
              "string",
              "null"
            ],
            "description": "名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关"
          },
          "expertShow": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "canExport": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否导出"
          },
          "formParamLimit": {
            "type": "object",
            "properties": {
              "openWatermark": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "图片上传字段水印配置"
              },
              "watermark": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "watermarkType": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "alloweUploadFileType": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "文件上传格式"
              },
              "fileSize": {
                "type": [
                  "number",
                  "null"
                ],
                "description": "文件大小 图片 10-50M 文件 50-200M 视频 200-1000M"
              },
              "minFileSize": {
                "type": [
                  "number",
                  "null"
                ],
                "description": "文件大小 图片 10-50M 文件 50-200M 视频 200-1000M"
              },
              "fileNum": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "文件数量 0-9"
              },
              "numberType": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "输入数字类型"
              },
              "imgScale": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "图片上传比例限制"
              },
              "imgSource": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "图片上传来源"
              },
              "decimalLength": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "小数点位数"
              },
              "stepValue": {
                "type": [
                  "number",
                  "null"
                ],
                "description": "数字输入框步进值"
              },
              "minFileNum": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "最小文件数量"
              },
              "allowZip": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "是否允许上传压缩"
              },
              "allowDownloadTemplate": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "是否上传模板"
              },
              "limitLength": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "输入框限定长度 0 - 128 || 或数据库标准"
              },
              "minLimitLength": {
                "type": [
                  "number",
                  "null"
                ],
                "description": "输入框限定长度 0 - 128 || 或数据库标准"
              },
              "ma
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：官网 PC 名录表头/详情字段接口（GET /pcWeb/expert/showDirectoryFields），白名单路径跳过认证，受 @DomainMapping 租户注入及全局频控、签名防重放约束。固定 type=3 取专家表单：读 xhy_global_form_config 得 expertForm，按 location 读 xhy_dynamic_field_show 展示配置与 xhy_form_field 字段元数据，缺失字段用 xhy_static_list_column_config 虚拟模板兜底，按 location 决定排序后返回字段列表。只读，无写库、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入服务层后执行） | getShowFieldsByType(shId,3,location) 调 getFormIdByType：getGlobalFormConfig 经 FormQueryService 的 formConfigMapper.selectByPrimaryKey 查 xhy_global_form_config，type=3 取 expertForm | xhy_global_form_config | 得到专家表单 ID | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L377-L394`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39` |
| 2 | 无条件（表单 ID 就绪后执行） | getByFormIdAndLocation 按 shId/formId/location/deleted=false 查 xhy_dynamic_field_show（sort 排序），结果为空返回空列表 | xhy_dynamic_field_show | showList 为空时直接返回 []，不再查字段 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L205-L210`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L62-L75` |
| 3 | 无条件（showList 非空时执行） | getFieldByIds 按 fieldId 集合查 xhy_form_field（id in、deleted=0），剔除 shId 不一致行后转 FormFieldBo 并回填 needCover/markExpired/columnWidth | xhy_form_field | 得到字段元数据列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L211-L227`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488` |
| 4 | 无条件（存在查不到的字段时兜底） | virtualTemplateMap 汇总各 VirtualFieldCandidateProvider；CertVirtualFieldCandidateProvider 以 listType=CERT、deleted=0 查 xhy_static_list_column_config 生成虚拟模板补回缺失字段 | xhy_static_list_column_config | 缺失字段以虚拟列模板补齐并设置 formId/shId/sort/needCover | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L229-L242`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L54-L88` |
| 5 | 无条件（字段集合最终确定后执行） | location 为 2 或 4 时按 sortMap 自定义 sort 排序，否则按 pageId+sortOrder 排序，结果经 ResponseUtil.ok 包装返回 | ResponseUtil.ok | HTTP 200、业务码 0，返回字段列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L244-L253`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 location → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- location 非整数或类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- xhy_dynamic_field_show 无该表单/location 的展示配置 → 返回空字段数组（HTTP 200、业务码 0）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L207-L210`）
- mappingShId 上下文注入缺失（如 @DomainMapping 解析抛 NoAuthorityException） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- location 仅 2/4 走自定义 sort，其余取值走 pageId+sortOrder；其它业务取值的语义未静态确认。
- 虚拟模板汇总全部 VirtualFieldCandidateProvider，除 CERT 外其它 Provider 未在闭包展开。
- 同一 fieldId 多 location 行时按 FunctionUtils.mapMerge 保留首值，重复配置实际取舍未确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_dynamic_field_show` | 无条件 | `dynamicFieldShowMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74` |
| `read` (SELECT) | `xhy_static_list_column_config` | 无条件 | `staticListColumnConfigMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L63` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcExpertController#showDirectoryFields(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcExpertController.java#L51-L55`
- `[L1 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getShowFieldsByType(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L377-L381`
- `[L2 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getFormIdByType(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L383-L394`
- `[L2 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getShowFields(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L205-L254`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L62-L65`
- `[L3 other]` `com.shy.common.util.FunctionUtils#mapMerge()` → `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L14-L16`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`
- `[L3 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#virtualTemplateMap()` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L256-L266`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#queryByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L67-L75`
- `[L4 component]` `com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider#virtualTemplatesByFieldId()` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L33-L36`
- `[L5 component]` `com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider#loadFromStaticListColumnConfig()` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L54-L75`
- `[L6 component]` `com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider#rowToTemplate(com.shy.db.entity.XhyStaticListColumnConfig)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L77-L88`
