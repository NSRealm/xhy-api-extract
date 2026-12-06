# `POST /admin/dashboard/formStat` — 表单统计结果（数据看板）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f2fb7d68efea4ac2` |
| 声明路径模板 | `/admin/dashboard/formStat` |
| 解析后路径 | `/admin/dashboard/formStat` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.admin.controller.AdminDashboardController#formStat(com.shy.db.vo.FormStatReqVo)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<com.shy.db.vo.FormStatRespVo>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminDashboardController.java#L132-L138` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：20） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 60 | `tenant` | `tenant.sh-id-param-match` | 校验 /admin/dashboard/** 与 /admin/dataSpace/** 请求参数中的 shId 必须为合法整数且与 Authorization Bearer 令牌对应 Redis 会话中的 principal.shId 一致（超管/平台身份 shId<=0 或为空除外），防止租户管理员篡改 shId 跨租户查数。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `reqVo` | `com.shy.db.vo.FormStatReqVo` | 是 | - |  |

#### 请求对象展开：`reqVo` (`com.shy.db.vo.FormStatReqVo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `formStatId` | `java.lang.Integer` | 否 | - | 统计表id |
| `searchVos` | `java.util.List<com.shy.db.vo.FormStatSearchVo>` | 否 | - | 字段查询条件集合 |
| `searchVos[].fieldId` | `java.lang.Long` | 否 | - | 查询的字段id |
| `searchVos[].keyword` | `java.lang.String` | 否 | - | 查询关键字，查询区域字段时传区域编码，查询下拉选项时传选项id，其它传查询关键字 |
| `searchVos[].canVague` | `java.lang.Boolean` | 否 | - | 是否模糊查询 |
| `searchVos[].startTime` | `java.util.Date` | 否 | - | 时间范围查询（当前支持yyyy-MM-dd） 开始时间 |
| `searchVos[].endTime` | `java.util.Date` | 否 | - | 时间范围查询 结束时间 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（4 处） |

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
        "formStat": {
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
            "statName": {
              "type": [
                "string",
                "null"
              ],
              "description": "统计名称"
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
            },
            "searchFields": {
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
                    "type": [
                      "object",
                      "null"
                    ],
                    "x-ref": "com.shy.common.entity.FormParamLimit"
                  },
                  "options": {
                    "type": "array",
                    "items": {
                      "type": [
                        "object",
                        "null"
                      ],
                      "x-ref": "com.shy.common.entity.FormOption"
                    }
                  },
                  "bzType": {
                    "type": [
                      "string",
                      "null"
                    ]
                  }
                },
                "x-javaType": "com.shy.common.vo.SearchFieldVo"
              },
              "description": "筛选条件"
            },
            "groupFields": {
              "type": "array",
              "items": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "description": "分组字段"
            },
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_stat` | 无条件 | `formStatMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L357` |
| `read` (SELECT) | `xhy_form_stat` | 无条件 | `formStatMapper.selectByPrimaryKey(formStatId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4668` |
| `read` (SELECT) | `xhy_form_stat` | 无条件 | `formStatMapper.selectByPrimaryKeyWithTenant(searchBo.getFormStatId(),searchBo.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4530` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.getFormStat(searchBo.getShId(),formStat,searchConditions)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4545` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L143-191` |
| `read` (SELECT) | `xhy_form_field` | L6830 if (CollUtil.isNotEmpty(searchVos)) | `fieldMapper.selectByPrimaryKey(fieldId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.getUnionStat(shId,formStat.getFormId(),groupFields,cfg.getFieldIds(),aggFunc,resultField,searchConditions)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4638` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L198-229` |
| `read` (SELECT) | `xhy_form_field` | L4542 if (CollUtil.isNotEmpty(searchConditions)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(id == null \|\| formStatMapper.selectByPrimaryKeyWithTenant(id,shId) == null,"未找到统计报表！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L357` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formStat == null,"获取表单统计配置失败！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6614` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L6830 if (CollUtil.isNotEmpty(searchVos)) | `AssertUtils.error(field == null,"查询字段信息为空！请检查参数")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6836` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4531 if (formStat == null) | `new ValidateException("未找到统计报表！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4532` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminDashboardController#formStat(com.shy.db.vo.FormStatReqVo)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminDashboardController.java#L132-L138`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#assertFormStatTenant(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L355-L358`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#formStatDashboard(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6606-L6626`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFormStatById(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4666-L4669`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#buildFormStatSearchBo(com.shy.db.entity.XhyFormStat,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6820-L6871`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFormStat(com.shy.db.bo.FormStatSearchBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4528-L4599`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#dealRegion(java.util.List,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6897-L6963`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471`（条件：`L6830 if (CollUtil.isNotEmpty(searchVos))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#buildRegionCodeFormat(java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6873-L6895`（条件：`L6846 if (FormFieldTypeEnum.REGION.getCode().equals(field.getParamType()) || FormFieldTypeEnum.ADDRESS.getCode...)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#setStaticFieldId(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4354-L4370`（条件：`L4542 if (CollUtil.isNotEmpty(searchConditions))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#mergeUnionStat(java.lang.Integer,com.shy.db.entity.XhyFormStat,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4610-L4652`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L3 other]` `com.shy.common.util.RegionCache#getRegionInfoByFullName(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L84-L103`（条件：`L6952 if (regionName instanceof String)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`（条件：`L4542 if (CollUtil.isNotEmpty(searchConditions))`）
- `[L4 other]` `com.shy.common.util.RegionCache#getDistrictsByCodeLike(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142`（条件：`L4363 if (FormFieldTypeEnum.REGION.getCode().equals(formField.getParamType()) && StrUtil.isNumeric(e.getKeywor...)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#buildGroupKey(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4654-L4664`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L6 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）
