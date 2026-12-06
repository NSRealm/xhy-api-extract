# `GET /mina/wx/memberSupplement/pageFields` — 单位会员信息补录表单（单位/代表人/联络人，空表）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bb0bff7bb3218efa` |
| 声明路径模板 | `/${minaCp.name}/wx/memberSupplement/pageFields` |
| 解析后路径 | `/mina/wx/memberSupplement/pageFields` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMemberSupplementController#pageFields(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMemberSupplementController.java#L21-L25` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：27） |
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
        "memberApplyTypeId": {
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
          "x-jacksonRule": "CustomLongSerializer"
        },
        "pages": {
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
                "description": "入参时为pageId出参时为answerId"
              },
              "shId": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "商会id"
              },
              "formId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer",
                "description": "关联主体的id"
              },
              "flag": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "项目申报用 tab类型，对应SubjectEnum枚举"
              },
              "pageName": {
                "type": [
                  "string",
                  "null"
                ],
                "description": "该页的tab名称"
              },
              "multiAble": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "此表单 tab页 是否能提交多份"
              },
              "sortOrder": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "排序号"
              },
              "createTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "创建时间"
              },
              "updateTime": {
                "type": [
                  "string",
                  "null"
                ],
                "format": "date-time",
                "x-pattern": "yyyy-MM-dd HH:mm:ss",
                "description": "更新时间"
              },
              "deleted": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "逻辑删除"
              },
              "recordId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "docTemplate": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "required": {
                "type": [
                  "boolean",
                  "null"
                ],
                "description": "此页是否必须提交"
              },
              "scoreLimit": {
                "type": [
                  "number",
                  "null"
                ]
              },
              "scoreMin": {
                "type": [
                  "number",
                  "null"
                ],
                "description": "页得分下限（打分表单）"
              },
              "nodeId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "showType": {
                "type": [
                  "integer",
                  "null"
                ],
                "description": "展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个（i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致）"
              },
              "pageFieldAnswers": {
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
                      "description": "answerId"
                    },
                    "pageId": {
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
                    "userId": {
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
            
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：单位会员信息补录表单（空表）查询接口（GET /mina/wx/memberSupplement/pageFields），会员端 /mina/** 匿名准入叠加 Bearer 令牌与请求签名校验，shId 由 @RequestParam 传入。流程：校验 shId→读取并筛选单位入会申请类型（读 xhy_member_apply_type、xhy_form）→读全局表单配置判断联络人旧表单分支→按分支读取表单页面/字段/答案组装空表页面→排序并过滤会员信息页后返回 formId 与 pages；无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入 pageFields 与 getCompanySupplementApplyPageFields 后首先执行） | 校验 shId：为空或 <=0 抛 ValidateException；参数缺失/类型错误由 GlobeExceptionHandler 统一映射 | shId | 校验通过；失败返回 HTTP 200 业务码 447（缺失 443、类型错误 445） | `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L145` |
| 2 | 无条件（前置校验通过后执行） | userApplyConfigService.getApplyTypes(shId,true) 执行 memberApplyTypeMapper.selectByExample(example) 读 xhy_member_apply_type，并逐个 formMapper.selectByPrimaryKey(formId) 读 xhy_form 取 docTemplate；筛单位会员类型，为空抛 447 | xhy_member_apply_type, xhy_form | 得到单位入会申请表配置 formId；无配置时返回 HTTP 200 业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L205`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L147-L150` |
| 3 | 无条件（前置校验通过后执行） | formService.getPagesWithAnswer 先 getGlobalFormConfig(shId)，经 formConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_form_config，用于判断联络人旧表单兼容 | xhy_global_form_config | 得到 contactForm/companyMemberForm 等全局表单配置 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1603-L1607` |
| 4 | 仅在 L1607 if (Objects.equals(formConfig.getContactForm(),formId)) 成立时触发 | 调用 getBizFormAnswers 读取表单页面与答案：pageMapper.selectByExample 读 xhy_form_page、读 xhy_form_field 与 xhy_form_answer，并按 pageFlag 过滤后组装页面 | xhy_form_page, xhy_form_field, xhy_form_answer | 返回联络人表单页面列表；formId 为空时 getBizFormAnswers 抛 447（表单id不能为空！） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1607-L1614`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5229-L5232` |
| 5 | 仅在 L1607 if (Objects.equals(formConfig.getContactForm(),formId)) 不成立（else 分支 L1616）时触发 | 调用 getPagesWithAnswer(shId,formId,null,true,false)：getPageListWithDefault→pageMapper.selectByExample 读 xhy_form_page；recordId 为 null 时 getAnsByRecordId 直接返回空 Map，dealPageFieldMap 读 xhy_form_field（isApply=false，不读 xhy_apply_field） | xhy_form_page, xhy_form_field | 按字段生成空答案页面列表并回填到 FormPageBo | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1616-L1632`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| 6 | 无条件（前置校验通过后执行） | 断言 pages 非空（为空抛 447），按 sortOrder 以 nullsLast 升序排序，并 filter 掉 flag==MEMBER_FIELD_FORM 的会员信息页 | FormPageBo | 得到待返回页面列表；表单无任何页面时返回 HTTP 200 业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L152-L158` |
| 7 | 无条件（前置校验通过后执行） | new CompanySupplementApplyFieldsDto，设置 memberApplyTypeId=0L、formId、pages，ResponseUtil.ok 包装返回 | CompanySupplementApplyFieldsDto | 返回 HTTP 200、业务码 0，data 为单位补录表单空表页面 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L160-L164`, `xhy-api/src/main/java/com/shy/wx/controller/WxMemberSupplementController.java#L21-L24` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId（MissingServletRequestParameterException） → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 参数类型转换或绑定失败（MethodArgumentTypeMismatchException） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- shId 为 null 或 <=0（含空白串经参数解析器转 null） → 返回 HTTP 200、业务码 447（shId不能为空！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L145`, `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`）
- 单位入会申请类型未配置（applyType 为 null） → 返回 HTTP 200、业务码 447（未找到入会申请表单配置！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L149`）
- 单位入会申请表单未配置任何页面 → 返回 HTTP 200、业务码 447（单位入会申请表单未配置任何页面！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L153`）
- L1607 联络人旧表单分支下 getBizFormAnswers 的表单 id 为空 → 返回 HTTP 200、业务码 447（表单id不能为空！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227`）
- 页面过滤后全部为会员信息页 flag → 不报错，返回 pages 为空列表（过滤发生在非空断言之后，不再二次断言）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L156-L158`）

### 5.4 静态不可判定 / 待核实项

- contactForm 是否等于 formId 取决于 xhy_global_form_config 数据，无法静态判定走哪条页面组装分支。
- getPagesWithAnswer 5 参与 buildPageFieldAnswer、getBizFormAnswers 内部切片被截断，字段与答案填充细节未展开。
- isApply=false，xhy_apply_field 过滤分支（L1654 if (isApply)）不会触发，该表仅出现在静态闭包 tablesRead。
- xhy_form_answer 的 limitOne 读取（L5279 if page.flag==PERSON_FIELD_FORM）位于截断方法内，是否触发取决于页面 flag。
- shId 缺失时 443、空白串经 CustomerBeanPostProcessor 转 null 后 447，最终以实际请求形态为准。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_apply_type` | 无条件 | `memberApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L205` |
| `read` (SELECT) | `xhy_form` | 无条件 | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_page` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_answer` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_apply_field` | L1654 if (isApply) | `applyFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236` |
| `read` (SELECT) | `xhy_form_field` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId == null \|\| shId <= 0,"shId不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L145` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(applyType == null,"未找到入会申请表单配置！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L149` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(pages),"单位入会申请表单未配置任何页面！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L153` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `AssertUtils.error(composite.getFormId() == null,"表单id不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/27 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMemberSupplementController#pageFields(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMemberSupplementController.java#L21-L25`
- `[L1 service]` `com.shy.db.service.impl.MemberSupplementServiceImpl#getCompanySupplementApplyPageFields(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSupplementServiceImpl.java#L143-L165`
- `[L2 service]` `com.shy.db.service.impl.UserApplyConfigServiceImpl#getApplyTypes(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L196-L211`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1603-L1617`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getForm(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L324-L327`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getBizFormAnswers(com.shy.common.bo.BizFormRecordIdComposite)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1619-L1633`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#buildPageFieldAnswer(java.lang.Integer,com.shy.common.bo.BizFormRecordIdComposite,com.shy.db.entity.XhyFormPage,java.util.Map,java.util.List,com.shy.db.entity.XhyGlobalFormConfig)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5251-L5320`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getPageListWithDefault(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1668-L1682`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#dealPageFieldMap(java.lang.Integer,java.lang.Long,boolean,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1652-L1665`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#setPageField(com.shy.common.bo.FormPageBo,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2740-L2750`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`（条件：`L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#buildPageFields(com.shy.db.entity.XhyFormAnswer,java.util.List,int,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5322-L5349`（条件：`L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`（条件：`L5297 if (page.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getPageFields(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5351-L5358`（条件：`L5307 if (fieldAnswerBos.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getApplyFields(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2232-L2237`（条件：`L1654 if (isApply)`）
- `[L6 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
