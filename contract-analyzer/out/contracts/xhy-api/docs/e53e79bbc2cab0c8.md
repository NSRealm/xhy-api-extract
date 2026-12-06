# `POST /mms/listColumnConfig/searchAbleFields` — 获取可搜索的字段

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e53e79bbc2cab0c8` |
| 声明路径模板 | `/mms/listColumnConfig/searchAbleFields` |
| 解析后路径 | `/mms/listColumnConfig/searchAbleFields` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsListColumnConfigController#searchAbleFields(com.shy.db.vo.ListColumnSearchFieldsDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsListColumnConfigController.java#L55-L60` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：8） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `fieldsDto` | `com.shy.db.vo.ListColumnSearchFieldsDto` | 是 | - |  |

#### 请求对象展开：`fieldsDto` (`com.shy.db.vo.ListColumnSearchFieldsDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - | 登录协会ID，服务端覆盖 |
| `listType` | `java.lang.Integer` | 是 | NotNull | 列表类型 |
| `subType` | `java.lang.Integer` | 是 | NotNull | 列表子类型 |
| `fieldIds` | `java.util.List<java.lang.Long>` | 是 | NotNull | 表头字段的id |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |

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
          "staticFieldId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "默认字段的常量id"
          },
          "fieldId": {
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
            ]
          },
          "fieldProperty": {
            "type": [
              "string",
              "null"
            ]
          },
          "canVague": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否支持模糊查询"
          },
          "select": {
            "type": "boolean",
            "description": "是否是下拉选择"
          },
          "region": {
            "type": "boolean",
            "description": "是否是区域选择"
          },
          "isBiz": {
            "type": "boolean",
            "description": "是否是业务字段"
          },
          "keyword": {
            "type": [
              "string",
              "null"
            ],
            "description": "输入的关键字"
          },
          "optionId": {
            "type": [
              "string",
              "null"
            ],
            "description": "选项id"
          },
          "optionIds": {
            "type": "array",
            "items": {
              "type": [
                "string",
                "null"
              ]
            },
            "description": "多选条件的选项id列表；同一字段内按任一选项命中"
          },
          "paramType": {
            "type": [
              "string",
              "null"
            ],
            "description": "字段类型"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ]
          },
          "idxName": {
            "type": [
              "string",
              "null"
            ]
          },
          "startTime": {
            "type": [
              "string",
              "null"
            ],
            "description": "日期类型的字段选择的时区间"
          },
          "endTime": {
            "type": [
              "string",
              "null"
            ]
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
              "maxLimitLength": {
                "type": [
           
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：MMS 端获取列表可搜索字段（POST /mms/listColumnConfig/searchAbleFields），需 Bearer 令牌并经过请求签名与请求体缓存过滤器，开发环境内网直连免登。服务先按 listType/subType 读取静态列配置，再按 body.fieldIds 读取表单字段、读取全局表单配置以定位联络人表单页，随后过滤不支持搜索的字段、会员编号字段与联络人页字段，并把 searchAble 静态列与表单字段合并为 SearchFieldVo 列表返回。接口只读库，无写库与跨服务 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 @RequestBody ListColumnSearchFieldsDto，调用 listColumnConfigService.searchAbleFields；服务先执行 getStaticListColumnConfigs，通过 staticListColumnConfigMapper.selectByExample(example) 查 xhy_static_list_column_config（deleted=0，按 sort_order）。 | xhy_static_list_column_config, ListColumnConfigServiceImpl.searchAbleFields | 得到基本列配置 defaultColumns | `xhy-api/src/main/java/com/shy/mms/controller/MmsListColumnConfigController.java#L57-L59`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L296` |
| 2 | 无条件（前置校验通过后执行） | 按 body.fieldIds 批量读取表单字段：formService.getFieldByIds → fieldMapper.selectByExample(example) 查 xhy_form_field（id in fieldIds、deleted=0；fieldIds 为空时直接返回空 Map）。 | xhy_form_field, FormServiceImpl.getFieldByIds | 得到 fieldId→XhyFormField 的 fieldMap | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1481-L1487`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L298` |
| 3 | 无条件（前置校验通过后执行） | 读取全局表单配置 formConfigMapper.selectByPrimaryKey(shId) 查 xhy_global_form_config，再按 companyMemberForm 读取表单页 pageMapper.selectByExample(example) 查 xhy_form_page，定位 flag=CONTACT_FIELD_FORM 的联络人页 id。 | xhy_global_form_config, xhy_form_page, FormServiceImpl.getContactPageId | 得到 contactPageId，可能为 null | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| 4 | 无条件（前置校验通过后执行） | 组装表单可搜索字段：过滤 fieldMap 中不存在的字段、FormFieldTypeEnum.canSearch(paramType) 不支持的字段、fieldProperty=MEMBER_NO 的字段及 contactPageId 联络人页字段，转为 SearchFieldVo。 | SearchFieldVo, FormFieldTypeEnum.canSearch | 得到表单字段可搜索列表 fieldSearch | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L303-L316` |
| 5 | 无条件（前置校验通过后执行） | 组装业务静态可搜索列：取 defaultColumns 中 searchAble=true 的列，填充 fieldType/fieldId/biz/fieldName/fieldProperty/options，并用 propertyFieldMap 补 formParamLimit；合并 fieldSearch 后返回 ResponseUtil.ok。 | XhyStaticListColumnConfig.searchAble, ResponseUtil.ok | 返回 HTTP 200、业务码 0 的 SearchFieldVo 列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L317-L333`, `xhy-api/src/main/java/com/shy/mms/controller/MmsListColumnConfigController.java#L57-L59` |

### 5.4 静态不可判定 / 待核实项

- fieldsDto 为 null 或 fieldIds 为 null 时 L298 直接解引用，源码未见空值校验，实际异常表现未在 responses 中给出。
- formConfig 为 null（协会无全局表单配置）时 L301 取 companyMemberForm 可能 NPE，digest 未给出该分支异常映射。
- 静态列 searchAble 与 FormFieldTypeEnum.canSearch 的枚举取值未在切片中展开。
- L303-L309 的综合搜索过滤代码已被注释，最终只按 MEMBER_NO 与联络人页过滤。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_static_list_column_config` | 无条件 | `staticListColumnConfigMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L119` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsListColumnConfigController#searchAbleFields(com.shy.db.vo.ListColumnSearchFieldsDto)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsListColumnConfigController.java#L55-L60`
- `[L1 service]` `com.shy.db.service.impl.ListColumnConfigServiceImpl#searchAbleFields(com.shy.db.vo.ListColumnSearchFieldsDto)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L293-L334`
- `[L2 service]` `com.shy.db.service.impl.ListColumnConfigServiceImpl#getStaticListColumnConfigs(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/ListColumnConfigServiceImpl.java#L112-L120`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getContactPageId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L7036-L7041`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`
