# `GET /admin/expert/expertDetail` — 专家详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `c76cf4044ecaee5a` |
| 声明路径模板 | `/admin/expert/expertDetail` |
| 解析后路径 | `/admin/expert/expertDetail` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExpertController#getExpertDetail(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L67-L72` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：43） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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
| `query` | `expertId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（3 处） |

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
        "shId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "expertId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "userId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "expertNo": {
          "type": [
            "string",
            "null"
          ]
        },
        "formPages": {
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
           
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端专家详情查询接口（GET /admin/expert/expertDetail），需 Bearer 令牌、管理端主体类型校验与请求签名，@RequestShId 注入当前租户 shId、@RequestParam 注入 expertId。请求在 @Transactional(rollbackFor=Exception.class) 内按租户读取专家信息，再读取全局表单配置、页签、字段与答案组装页签；对历史审核通过但未复制子表单答案的专家从关联申请记录补全并批量写 xhy_form_answer，最后按专家类型替换个人信息页字段，返回 ExpertFormInfo（formPages/expertTypePages）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收 @RequestShId shId 与 @RequestParam Long expertId，调用 expertService.expertDetail(shId, expertId)，结果经 ResponseUtil.ok 返回。 | AdminExpertController#getExpertDetail, ResponseUtil.ok | 返回 HTTP 200、业务码 0 的 JSON（ExpertFormInfo）。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L67-L72` |
| 2 | 无条件（前置校验通过后执行） | 事务内调用 expertInfoMapper.selectByPrimaryKeyWithTenant(expertId, shId) 读取 zp_expert_info；为空时 AssertUtils.error 抛 447“未找到专家信息！”。 | zp_expert_info | 取到专家信息后继续组装；不存在则返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L76`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L77` |
| 3 | 无条件（前置校验通过后执行） | 读取全局表单配置 xhy_global_form_config，以 expertForm 构造 BizFormRecordIdComposite 并调 getBizFormAnswers 读取 xhy_form_page、xhy_form_field、xhy_form_answer 组装页签。 | xhy_global_form_config, xhy_form_page, xhy_form_answer | 得到专家表单各页字段与已存答案的页签列表。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238` |
| 4 | 无条件（前置校验通过后执行） | repairSubFormAnswersFromApplyIfNeeded 以 shId/expertId/applyStatus=1/deleted=false 调 expertApplyMapper.selectByExampleLimitOne(example) 查 zp_expert_apply，无申请则跳过补全。 | zp_expert_apply | 存在审核通过申请时进入子表单答案检查；否则返回 false、页签不变。 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L518-L525` |
| 5 | 仅在 L542 if (!hasAnswers) 成立时触发 | 无答案的子表单调用 formService.copyFormAnswer 从申请记录复制答案到专家记录；补全后主流程重新 getBizFormAnswers 取页签。 | xhy_form_answer, FormServiceImpl#copyFormAnswer | 子表单答案被补全，repaired=true 且重新读取页签。 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L540-L545` |
| 6 | 仅在 L6722 if (!answerList.isEmpty()) 成立时触发 | copyFormAnswer 内副本重置 id/recordId/createTime/updateTime 后执行 answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList) 批量写 xhy_form_answer。 | xhy_form_answer | 新复制的答案行落库到 xhy_form_answer。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6722-L6724` |
| 7 | 无条件（前置校验通过后执行） | listExpertApplyTypes 按 userId 调 actorTypeRefService.listTypeIdsBySubject 读 xhy_actor_type_ref，再 expertApplyTypeService.getList 读 xhy_expert_apply_type 并按类型过滤。 | xhy_actor_type_ref, xhy_expert_apply_type | 得到该专家归属的专家类型；为空时 formPages 保持原专家表单页签。 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L110`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359` |
| 8 | 无条件（前置校验通过后执行） | 每个专家类型取 actorTypeService.getById（xhy_actor_type），用 ExpertApplyTypeSupport.replacePersonPage 替换个人信息页字段，组装 formPages 与 expertTypePages。 | xhy_actor_type, ExpertFormInfo#formPages, ExpertFormInfo#expertTypePages | 返回按专家类型分组页签的 ExpertFormInfo。 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L103-L125`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：copyFormAnswer 中 answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList) 批量插入修复的子表单答案行（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723`）
- **transaction** `ExpertFormServiceImpl#expertDetail / FormServiceImpl#copyFormAnswer`：@Transactional(rollbackFor=Exception.class) 事务边界，异常回滚（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L74`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6708`）
- **redis** `Redis 字段选项计数缓存`：字段启用计数且配置选项时 redisUtil.get(Constants.FIELD_OPTION_COUNT+字段id+':'+选项id) 读取选项计数（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 expertId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- expertId 参数类型转换失败（非 Long） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- @RequestShId 上下文注入缺失（NoAuthorityException） → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 按租户查不到专家（expertInfo == null） → 返回 HTTP 200、业务码 447，提示“未找到专家信息！”。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L77`）
- 全局配置未设置专家表单，composite.formId 为空 → 返回 HTTP 200、业务码 447，提示“表单id不能为空！”。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227`）
- 专家类型资料字段存在重复的 fieldProperty → 返回 HTTP 200、业务码 447，提示字段重复属性。（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L230`）
- SequenceUtils 生成 id 时检测到时钟回拨（nowTime < lastStamp） → 返回 HTTP 200，抛出 RuntimeException（无业务码）。（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- buildPageFieldAnswer、replacePersonPage、copyPages 等方法源码被截断，页内字段与答案装配细节无法静态确认。
- repairSubFormAnswersFromApplyIfNeeded 仅针对审核通过(applyStatus=1)的申请补全子表单答案，实际命中依赖存量数据。
- FormQueryServiceImpl 中带分支的答案查询（L5279 if page.flag 为人员字段表单、L168 用户池条件）触发细节未完整展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByPrimaryKeyWithTenant(expertId,shId)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L76` |
| `read` (SELECT) | `zp_expert_apply` | 无条件 | `expertApplyMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L523` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `write` (DML) | `xhy_form_answer` | L6722 if (!answerList.isEmpty()) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6723` |
| `read` (SELECT) | `xhy_actor_type` | 无条件 | `actorTypeMapper.selectByPrimaryKey(typeId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_answer` | L542 if (!hasAnswers) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271` |
| `read` (SELECT) | `xhy_form_answer` | L542 if (!hasAnswers) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |
| `read` (SELECT) | `xhy_actor_type_ref` | 无条件 | `actorTypeRefMapper.selectTypeIdsBySubject(shId,subjectType,subjectId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeRefServiceImpl.java#L110` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyActorTypeRefMapper.xml#L31-38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_expert_apply_type` | 无条件 | `expertApplyTypeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertApplyTypeServiceImpl.java#L359` |
| `read` (SELECT) | `xhy_form_answer` | L168 if (userPool != null && userId != null && userId > 0) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L69` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(expertInfo == null,"未找到专家信息！")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L77` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(composite.getFormId() == null,"表单id不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L229 if (!duplicated.isEmpty()) | `new ValidateException("该专家类型的资料字段存在重复的属性：" + String.join("、",duplicated) + "，请先在人员类型的字段管理里处理后再申请")` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L230` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L74`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6708`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/43 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExpertController#getExpertDetail(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExpertController.java#L67-L72`
- `[L1 service]` `com.shy.db.service.impl.ExpertServiceImpl#expertDetail(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L326-L329`
- `[L2 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#expertDetail(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L73-L96`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getBizFormAnswers(com.shy.common.bo.BizFormRecordIdComposite)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238`
- `[L3 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#repairSubFormAnswersFromApplyIfNeeded(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L514-L548`
- `[L3 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#fillExpertTypePages(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.util.List,com.shy.common.dto.ExpertFormInfo)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L98-L125`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#buildPageFieldAnswer(java.lang.Integer,com.shy.common.bo.BizFormRecordIdComposite,com.shy.db.entity.XhyFormPage,java.util.Map,java.util.List,com.shy.db.entity.XhyGlobalFormConfig)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5251-L5320`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#copyFormAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6707-L6725`（条件：`L542 if (!hasAnswers)`）
- `[L4 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#listExpertApplyTypes(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L153-L171`
- `[L4 service]` `com.shy.db.service.impl.ActorTypeServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/ActorTypeServiceImpl.java#L72-L80`
- `[L4 component]` `com.shy.db.service.support.ExpertApplyTypeSupport#replacePersonPage(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/support/ExpertApplyTypeSupport.java#L51-L114`
- `[L4 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#copyPages(java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L173-L200`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`（条件：`L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#buildPageFields(com.shy.db.entity.XhyFormAnswer,java.util.List,int,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5322-L5349`（条件：`L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`（条件：`L5297 if (page.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getPageFields(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5351-L5358`（条件：`L5307 if (fieldAnswerBos.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272`（条件：`L542 if (!hasAnswers)`）
