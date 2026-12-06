# `GET /mina/wx/expert/showDirectoryFields` — 获取名录表头/详情字段

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e1c4c843b6e6eeee` |
| 声明路径模板 | `/${minaCp.name}/wx/expert/showDirectoryFields` |
| 解析后路径 | `/mina/wx/expert/showDirectoryFields` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxExpertController#showDirectoryFields(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxExpertController.java#L79-L83` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：14） |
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
| `query` | `location` | `java.lang.Integer` | 是 | - |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：获取名录表头/详情字段：先按 shId 读取专家表单配置定位 formId（type=3），再读取动态字段显示配置与字段元数据，最后以静态列表列配置提供的虚拟字段兜底并按 location 排序返回。会员端 /mina/** 匿名准入，支持 Bearer 令牌或开发环境内网直连免登注入租户；shId、location 为必填 query 参数。接口纯查询，无写库、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | 接收 @RequestParam shId、location，调用 dynamicFieldShowService.getShowFieldsByType(shId, 3, location) | WxExpertController#showDirectoryFields, GET /mina/wx/expert/showDirectoryFields | 进入服务层，按专家表单（type=3）组装名录字段 | `xhy-api/src/main/java/com/shy/wx/controller/WxExpertController.java#L79-L83` |
| 2 | 无条件（前置校验通过后执行） | getFormIdByType 调用 formService.getGlobalFormConfig(shId)，即 formConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_form_config，type=3 取 expertForm 作为 formId | xhy_global_form_config, formConfigMapper.selectByPrimaryKey | 返回专家表单 formId | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L383-L394` |
| 3 | 无条件（前置校验通过后执行） | getByFormIdAndLocation 调用 dynamicFieldShowMapper.selectByExample(example)，按 shId、formId、location、deleted=false 读 xhy_dynamic_field_show 并按 sort 排序 | xhy_dynamic_field_show, dynamicFieldShowMapper.selectByExample | 得到该表单指定位置的字段显示配置列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L67-L75` |
| 4 | 仅在 L208 if (showList.isEmpty()) 成立时触发 | showList 为空时直接返回 Collections.emptyList()，不再查询字段元数据 | FormFieldBo 列表 | 返回空列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L207-L210` |
| 5 | 无条件（前置校验通过后执行） | getFieldByIds 调用 fieldMapper.selectByExample(example)（id in fieldIds、deleted=0）读 xhy_form_field，并移除 shId 不匹配的他租户字段 | xhy_form_field, fieldMapper.selectByExample | 得到 fieldId 到字段元数据的映射 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L217-L219` |
| 6 | 无条件（前置校验通过后执行） | virtualTemplateMap 汇总各 VirtualFieldCandidateProvider 模板；Cert 实现调用 staticListColumnConfigMapper.selectByExample 读 xhy_static_list_column_config（listType=CERT、deleted=0） | xhy_static_list_column_config, VirtualFieldCandidateProvider | 得到虚拟字段模板用于兜底 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L57-L75`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L256-L266` |
| 7 | 无条件（前置校验通过后执行） | 对 xhy_form_field 缺失但存在虚拟模板的 fieldId 用 FormFieldBo.copyVirtualTemplate 补回并设置 needCover/markExpired/columnWidth；location 为 2/4 时按 sortMap 排序，否则按 pageId+sortOrder 排序 | FormFieldBo, 排序结果 | 经 ResponseUtil.ok 返回名录表头/详情字段列表（业务码 0） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L229-L254`, `xhy-api/src/main/java/com/shy/wx/controller/WxExpertController.java#L82` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId 或 location → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/location 参数类型转换失败或绑定异常 → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- xhy_dynamic_field_show 无匹配显示配置（showList 为空） → 返回 HTTP 200、业务码 0、data 为空列表，不再查询字段元数据（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L207-L210`）

### 5.4 静态不可判定 / 待核实项

- 虚拟字段 Provider 由 Spring 注入的完整实现集合未在切片中展开，digest 仅给出 CertVirtualFieldCandidateProvider 一个实现。
- location 非 2/4 时按 FormFieldBo.pageId 排序，pageId 为空的虚拟字段排序结果依赖运行时数据。
- xhy_form_field 中被过滤的他租户字段若也无虚拟模板兜底，则不会出现在返回结果中。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_dynamic_field_show` | 无条件 | `dynamicFieldShowMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74` |
| `read` (SELECT) | `xhy_static_list_column_config` | 无条件 | `staticListColumnConfigMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L63` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxExpertController#showDirectoryFields(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxExpertController.java#L79-L83`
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
