# `GET /pcWeb/memberOffer/searchFields` — 获取任职名录搜索条件

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `fada6f8f3bd024f8` |
| 声明路径模板 | `/pcWeb/memberOffer/searchFields` |
| 解析后路径 | `/pcWeb/memberOffer/searchFields` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcMemberOfferController#searchFields(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L62-L69` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：27） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.domain-mapping-api` | 为 xhy-api 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（WebDomainSiteBo）：生产环境依据请求来源域名经 Redis/InfoClient 映射，非生产或预览白名单域名依据请求参数 siteId 或 xhId 定位。 |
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
| `mappingShId` | `pcWeb.domainShId` | 是 | `java.lang.Integer` |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：PC 官网任职名录搜索条件查询（GET /pcWeb/memberOffer/searchFields），安全链白名单 public_ignore_path 跳过认证，但受全局频控、签名与域名映射横切约束，shId 由 @DomainMapping 注入。先取全局表单配置的 offerForm，读取展示字段与字段定义（含虚拟列兜底），过滤出可搜索字段后按字段属性补充职位、行业、专家分类、分支机构等选项，返回 SearchFieldVo 列表。全流程只读，无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（安全链白名单放行后，取 @DomainMapping mappingShId） | 控制器依次调用 formService.getGlobalFormConfig、dynamicFieldShowService.getShowFields2Search(shId, offerForm, 2) 与 fillOfferDirectorySearchOptions，最后 ResponseUtil.ok 返回字段列表。 | PcMemberOfferController#searchFields | 进入只读查询流程，无认证要求但受全局横切约束。 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L62-L69`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200` |
| 2 | 无条件（入口调用后执行） | formConfigMapper.selectByPrimaryKey(shId) 查询 xhy_global_form_config，取 offerForm 作为名录表单 id。 | xhy_global_form_config | 得到 offerForm 供字段配置查询使用。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39` |
| 3 | 无条件（offerForm 取得后执行） | getShowFields(shId, offerForm, 2) 调 dynamicFieldShowMapper.selectByExample(example) 查 xhy_dynamic_field_show（shId/formId/location/deleted，按 sort 排序）；结果为空直接返回空列表。 | xhy_dynamic_field_show | 得到展示字段配置；无配置时搜索条件为空。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L205-L210`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L67-L75` |
| 4 | 无条件（展示配置非空时执行） | getFieldByIds→fieldMapper.selectByExample(example) 查 xhy_form_field（id in、deleted=0），过滤非本租户字段并 trans2Bo，注入 needCover/markExpired/columnWidth，location=2 按配置 sort 排序。 | xhy_form_field | 得到本次可展示的 FormFieldBo 集合。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L217-L227` |
| 5 | 无条件（字段元数据装配后执行） | 配置中存在但 xhy_form_field 无记录的字段，由 VirtualFieldCandidateProvider 虚拟模板补回；Cert 提供方经 staticListColumnConfigMapper.selectByExample(example) 查 xhy_static_list_column_config（listType=CERT、deleted=0）。 | xhy_static_list_column_config | 虚拟列（证书类）字段以固定模板参与搜索条件。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L54-L75` |
| 6 | 无条件（字段列表生成后执行） | 用 FormFieldTypeEnum.canSearch 过滤可搜索字段，再逐项 SearchFieldVo.fromField 构造返回项。 | SearchFieldVo | 得到初步搜索字段列表。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L178-L182` |
| 7 | 仅在 L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) \|\| StaticFieldPool.APPLY_JOB....) 成立时触发 | job_id/apply_job 字段经 SubjectSearchContext.getSubjectSearchHandler(JOB_SEARCH).getSubjectList 取职位选项；industry_ids/classification_id_list 经 CLASSIFICATION_SEARCH 处理器取行业/专家分类选项。 | SubjectSearchContext, SearchFieldVo | 搜索字段带上对应下拉选项 FormOption。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L183-L200` |
| 8 | 仅在 L105 if (branchOptions == null) 成立时触发 | 字段为 branch_id/offer_branch 时调用 chamberBranchService.getChamberBranchesWithoutSettle(shId)，即 chamberBranchMapper.selectByExample(example) 查 zp_chamber_branch（deleted=0、branchType!=3、上线条件），branchToOption 后 setOptions。 | zp_chamber_branch | 分支类字段返回分支机构选项并复用缓存。 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L98-L112`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L341-L349` |
| 9 | 仅在 L116 if (offerJobOptions == null) 成立时触发 | 字段为 job_id/apply_job/offer_job 时调用 jobService.findByShId(shId,null,2)（getByShId→jobMapper.selectByExample(example) 查 zp_job），jobToOption 后 setOptions。 | zp_job | 职位类字段返回职位选项并复用缓存，最终返回 SearchFieldVo 列表（HTTP 200、业务码 0）。 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L113-L122`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265` |

### 5.3 边界条件与异常分支

- 未配置名录展示字段（xhy_dynamic_field_show 查询为空） → 返回空数组 []，HTTP 200、业务码 0。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L207-L210`）
- 字段 paramType 不可搜索（FormFieldTypeEnum.canSearch=false） → 该字段被过滤，不出现在返回列表。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L180-L181`）
- SubjectSearchContext 未注册对应 SubjectSearchEnum 处理器 → 抛 BizException("不支持搜索该类型")，返回 HTTP 200、业务码 447。（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L46-L51`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- @DomainMapping 域名映射上下文缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- JobServiceImpl.getByShId 与 ClassificationServiceImpl 切片被截断，职位范围与分类过滤细节未确认。
- FormFieldTypeEnum.canSearch 支持的 paramType 集合未展开。
- virtualFieldCandidateProviders 的 Bean 全集（除证书虚拟列外）未枚举。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `zp_chamber_branch` | L105 if (branchOptions == null) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L348` |
| `read` (SELECT) | `zp_job` | L116 if (offerJobOptions == null) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L265` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_dynamic_field_show` | 无条件 | `dynamicFieldShowMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74` |
| `read` (SELECT) | `xhy_classification` | L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) \|\| StaticFieldPool.APPLY_JOB....) | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |
| `read` (SELECT) | `zp_chamber_branch` | L252 if (branchType == null) | `chamberBranchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |
| `read` (SELECT) | `xhy_static_list_column_config` | 无条件 | `staticListColumnConfigMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L63` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L47 if (!map.containsKey(subjectType.getKey())) | `new BizException("不支持搜索该类型")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L48` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/27 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcMemberOfferController#searchFields(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L62-L69`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L1 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getShowFields2Search(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L173-L176`
- `[L1 controller]` `com.shy.pcWeb.controller.PcMemberOfferController#fillOfferDirectorySearchOptions(java.lang.Integer,java.util.List)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L98-L124`
- `[L2 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L2 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getShowFields2Search(java.lang.Integer,java.lang.Long,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L178-L203`
- `[L2 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getChamberBranchesWithoutSettle(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L341-L349`（条件：`L105 if (branchOptions == null)`）
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#findByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L268-L271`（条件：`L116 if (offerJobOptions == null)`）
- `[L3 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getShowFields(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L205-L254`
- `[L3 component]` `com.shy.db.context.SubjectSearchContext#getSubjectSearchHandler(com.shy.common.enums.SubjectSearchEnum)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/context/SubjectSearchContext.java#L46-L51`（条件：`L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)`）
- `[L3 component]` `com.shy.db.abstracts.search.handler.ClassificationSearchHandler#getSubjectList(java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/abstracts/search/handler/ClassificationSearchHandler.java#L32-L41`（条件：`L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)`）
- `[L3 component]` `com.shy.db.abstracts.search.handler.CompanySearchHandler#getSubjectList(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/abstracts/search/handler/CompanySearchHandler.java#L31-L45`（条件：`L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)`）
- `[L3 service]` `com.shy.db.service.impl.JobServiceImpl#getByShId(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L239-L266`（条件：`L116 if (offerJobOptions == null)`）
- `[L4 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L62-L65`
- `[L4 other]` `com.shy.common.util.FunctionUtils#mapMerge()` → `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L14-L16`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`
- `[L4 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#virtualTemplateMap()` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L256-L266`
- `[L4 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41`（条件：`L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)`）
- `[L4 service]` `com.shy.db.service.impl.CompanyServiceImpl#getCompanyListDataSource(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L138-L141`（条件：`L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)`）
- `[L4 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getBranchType(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L422-L432`（条件：`L252 if (branchType == null)`）
- `[L5 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#queryByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L67-L75`
- `[L5 component]` `com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider#virtualTemplatesByFieldId()` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L33-L36`
- `[L5 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`（条件：`L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)`）
- `[L5 service]` `com.shy.db.service.CompanyQueryService#getCompanyListDataSource(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L54-L54`（条件：`L183 if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB....)`）
