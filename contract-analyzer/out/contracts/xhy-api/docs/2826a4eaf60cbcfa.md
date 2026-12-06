# `POST /mina/wx/form_new/savePageAnswer` — 保存答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2826a4eaf60cbcfa` |
| 声明路径模板 | `/${minaCp.name}/wx/form_new/savePageAnswer` |
| 解析后路径 | `/mina/wx/form_new/savePageAnswer` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxFormV2Controller#saveAnswers(java.util.List,java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L212-L218` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：66） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `pageAnswers` | `java.util.List<com.shy.common.bo.FormPageBo>` | 是 | - |  |
| `queryOrForm` | `formId` | `java.lang.Long` | 是 | - |  |
| `queryOrForm` | `recordId` | `java.lang.Long` | 是 | - |  |

#### 请求对象展开：`pageAnswers` (`java.util.List`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `[].id` | `java.lang.Long` | 否 | - | 入参时为pageId出参时为answerId |
| `[].shId` | `java.lang.Integer` | 是 | NotNull | 商会id |
| `[].formId` | `java.lang.Long` | 是 | NotNull | 关联主体的id |
| `[].flag` | `java.lang.Integer` | 否 | - | 项目申报用 tab类型，对应SubjectEnum枚举 |
| `[].pageName` | `java.lang.String` | 是 | NotBlank | 该页的tab名称 |
| `[].multiAble` | `java.lang.Boolean` | 否 | - | 此表单 tab页 是否能提交多份 |
| `[].sortOrder` | `java.lang.Integer` | 否 | - | 排序号 |
| `[].createTime` | `java.util.Date` | 否 | - | 创建时间 |
| `[].updateTime` | `java.util.Date` | 否 | - | 更新时间 |
| `[].deleted` | `java.lang.Boolean` | 否 | - | 逻辑删除 |
| `[].recordId` | `java.lang.Long` | 否 | - |  |
| `[].docTemplate` | `java.lang.String` | 否 | - |  |
| `[].required` | `java.lang.Boolean` | 否 | - | 此页是否必须提交 |
| `[].scoreLimit` | `java.lang.Double` | 否 | - |  |
| `[].scoreMin` | `java.lang.Double` | 否 | - | 页得分下限（打分表单） |
| `[].nodeId` | `java.lang.Long` | 否 | - |  |
| `[].showType` | `java.lang.Integer` | 否 | - | 展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个（i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致） |
| `[].pageFieldAnswers` | `java.util.List<com.shy.common.bo.PageFieldBo>` | 否 | - | tab页答案数据没有答案时返回字段数据 |
| `[].pageFieldAnswers[].id` | `java.lang.Long` | 否 | - | answerId |
| `[].pageFieldAnswers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `[].pageFieldAnswers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `[].pageFieldAnswers[].userId` | `java.lang.Long` | 否 | - |  |
| `[].pageFieldAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `[].pageFieldAnswers[].recordId` | `java.lang.Long` | 是 | NotNull |  |
| `[].pageFieldAnswers[].idx` | `java.lang.Integer` | 是 | NotNull |  |
| `[].pageFieldAnswers[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `[].pageFieldAnswers[].flag` | `java.lang.Integer` | 否 | - |  |
| `[].pageFieldAnswers[].pageName` | `java.lang.String` | 否 | - |  |
| `[].pageFieldAnswers[].fields` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 是 | NotEmpty |  |
| `[].pageFieldAnswers[].fields[].id` | `java.lang.Long` | 否 | - |  |
| `[].pageFieldAnswers[].fields[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `[].pageFieldAnswers[].fields[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `[].pageFieldAnswers[].fields[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `[].pageFieldAnswers[].fields[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `[].pageFieldAnswers[].fields[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `[].pageFieldAnswers[].fields[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `[].pageFieldAnswers[].fields[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `[].pageFieldAnswers[].fields[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `[].pageFieldAnswers[].fields[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `[].pageFieldAnswers[].fields[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `[].pageFieldAnswers[].fields[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `[].pageFieldAnswers[].fields[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `[].pageFieldAnswers[].fields[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `[].pageFieldAnswers[].fields[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `[].pageFieldAnswers[].fields[].sampleFileUrl` | `java.lang.String` | 否 | - | 示例文件链接。多个示例时出参仍是第一个真实地址，完整列表见 sampleFileUrls。 |
| `[].pageFieldAnswers[].fields[].sampleFileUrls` | `java.util.List<java.lang.String>` | 否 | - | 示例文件列表，不入库。仅多文件上传字段使用。 |
| `[].pageFieldAnswers[].fields[].fieldProperty` | `java.lang.String` | 否 | - | 表单对应字段名 |
| `[].pageFieldAnswers[].fields[].tipMsg` | `java.lang.String` | 否 | - | 提示信息 |
| `[].pageFieldAnswers[].fields[].fullTips` | `java.lang.String` | 否 | - | 详细说明 |
| `[].pageFieldAnswers[].fields[].width` | `java.lang.Integer` | 否 | - | 字段宽度 1标准宽度 2双倍宽度 |
| `[].pageFieldAnswers[].fields[].scoreLimit` | `java.lang.Double` | 否 | - | 字段得分上限 |
| `[].pageFieldAnswers[].fields[].scoreCalcType` | `java.lang.Integer` | 否 | - | 计分方式：1加分 2减分 |
| `[].pageFieldAnswers[].fields[].option` | `java.util.List<com.shy.common.entity.FormOption>` | 否 | - | 题目选项  格式：[{"t":"你好"},{"t":"我好"},{"t":"大家好","i":1},{"t":"大家好","j":"123"}]t表示text,i表示input用于判断是否带输入框,j表示跳转到指定题目 |
| `[].pageFieldAnswers[].fields[].paramType` | `java.lang.String` | 是 | NotBlank | 参数类型 |
| `[].pageFieldAnswers[].fields[].bzType` | `java.lang.String` | 否 | - |  |
| `[].pageFieldAnswers[].fields[].originFieldName` | `java.lang.String` | 否 | - | 原始字段名 |
| `[].pageFieldAnswers[].fields[].regEx` | `java.lang.String` | 否 | - | 字段输入正则表达式 |
| `[].pageFieldAnswers[].fields[].required` | `java.lang.Boolean` | 否 | - | 是否必填 |
| `[].pageFieldAnswers[].fields[].fixed` | `java.lang.Boolean` | 否 | - | 固定字段，无法修改 |
| `[].pageFieldAnswers[].fields[].defaultValue` | `java.lang.String` | 否 | - | 默认值 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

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
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：Mina 会员端 POST /mina/wx/form_new/savePageAnswer 保存整页表单答案：@Idempotent 并发防重，/mina/** 匿名准入、Bearer 令牌与开发环境内网直连租户身份注入由安全配置和过滤器完成。服务层 saveAnswer 带 @Transactional(rollbackFor=Exception.class)，先断言 recordId/formId/pageAnswers，再读 xhy_form、xhy_form_field、xhy_form_page、xhy_global_form_config、xhy_form_answer，按页分新增/更新批量写 xhy_form_answer，并用 Redis 选项计数。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 会员端准入与 @Idempotent 并发防重后，WxFormV2Controller#saveAnswers 接收 pageAnswers/formId/recordId，经 @RequestUser 注入 userId，组装 FormBo 调用 formService.saveAnswer。 | WxFormV2Controller#saveAnswers, IdempotentAspect, FormBo(pageAnswers,formId,recordId,userId) | 进入 FormServiceImpl.saveAnswer 处理 | `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L212-L218`, `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64` |
| 2 | 无条件（前置校验通过后执行） | AssertUtils.error 依次校验 recordId、formId、pageAnswers 非空，任一为空抛 ValidateException。 | recordId, formId, pageAnswers | 通过后继续；失败返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044-L3046` |
| 3 | 无条件（前置校验通过后执行） | 读取表单定义：getForm 调 formMapper.selectByPrimaryKey(formId) 查 xhy_form，getFields 查 xhy_form_field，getPageList 调 pageMapper.selectByExample(example) 按 sort_order 查 xhy_form_page，并建立字段/页 Map。 | xhy_form, xhy_form_field, xhy_form_page | 得到表单实体、字段列表与页列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3047-L3053`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| 4 | 无条件（前置校验通过后执行） | 遍历 pageAnswers 填充页面 flag/score 配置，并按 multiAble/multiLimit 计算多份上限，pageMultiNum > multiLimit 抛 ValidateException；再按字段定义回填字段属性并丢弃已删除字段。 | pageMultiNum, multiLimit, fieldMap | 超限返回 HTTP 200、业务码 447；否则得到清洗后的 answerFields | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3057-L3084`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3068-L3069` |
| 5 | 无条件（前置校验通过后执行） | getAnsByRecordId 先 getGlobalFormConfig → formConfigMapper.selectByPrimaryKey(shId) 查 xhy_global_form_config 取池表单，再 answerMapper.selectByExample(example) 按 shId/池表单/recordId 查 xhy_form_answer 并按 pageId 分组。 | xhy_global_form_config, xhy_form_answer, existing answer map | 得到该 recordId 下已存在的页答案分组 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3086-L3087`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| 6 | 无条件（前置校验通过后执行） | dealSubFormAnswer 对 SUB_FORM 类型字段的 subFieldAnswers 组装 FormBo 并逐条递归调用 saveAnswer（子表单 formId），递归内重复同样的读写流程。 | FormFieldTypeEnum.SUB_FORM, saveAnswer | 子表单答案递归保存；子表单字段为空时直接返回 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3088-L3091`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3217-L3226` |
| 7 | 仅在 L3094 if (exist.containsKey(pageBo.getId())) 成立时触发 | doUpdatePageAns 先 dealOptionCounter：redisUtil.get(Constants.FIELD_OPTION_COUNT+...) 读选项计数，diff != 0 时 redisUtil.incr 回写，并按需查询 xhy_form_field/xhy_form_answer 补充数据。 | RedisUtil.get/incr, FIELD_OPTION_COUNT, xhy_form_answer | 选项计数更新，答案按已有/新增/删除分类 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3125-L3131`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1294-L1305` |
| 8 | 仅在 L3094 if (exist.containsKey(pageBo.getId())) 成立时触发 | batchInsertAnswer/batchUpdateAnswer/batchDeleteAnswer 批量写 xhy_form_answer：answerMapper.batchInsertSelectiveWithoutGeneratedKeys 插入、answerMapper.batchUpdateSelective 更新、answerMapper.updateByExampleSelective 软删。 | xhy_form_answer, answerMapper | 新增/更新/删除答案落库，页分数汇总到 formBo | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| 9 | 仅在 L3094 else !(exist.containsKey(pageBo.getId())) 成立时触发 | doAddPageAns 为新页面构造答案、clampPageScore 汇总页分数，dealOptionCounter 增量更新 Redis 计数，再 batchInsertAnswer → answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) 写 xhy_form_answer。 | xhy_form_answer, RedisUtil.incr, pageBo.score | 新页答案批量插入，formBo 累计分数 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3103-L3123`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| 10 | 无条件（前置校验通过后执行） | 全部页处理完成后控制器返回 ResponseUtil.ok()，不携带数据体。 | ResponseUtil.ok | HTTP 200、业务码 0 的 JSON 成功响应 | `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L216-L218` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)（L3456）、answerMapper.batchUpdateSelective(updateList)（L3572）、answerMapper.updateByExampleSelective(answer,example)（L3564），均受 L3094 if (exist.containsKey(pageBo.getId())) 控制（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`）
- **redis** `FIELD_OPTION_COUNT`：redisUtil.get/incr 读写选项计数，键为 Constants.FIELD_OPTION_COUNT + 字段ID + ':' + 选项ID；diff != 0 时 incr（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）
- **transaction** `FormServiceImpl.saveAnswer`：@Transactional(rollbackFor=Exception.class) 包裹表单答案保存全过程（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`）

### 5.3 边界条件与异常分支

- recordId 为空 → HTTP 200、业务码 447，提示 recordId不能为空！（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044`）
- formId 为空或 pageAnswers 为空 → HTTP 200、业务码 447，提示 formId不能为空！/表单答案不能为空！（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045-L3046`）
- 某页提交份数 pageMultiNum 超过 multiLimit（multiAble=false 时上限 1） → HTTP 200、业务码 447，提示超过【页名】表单页多份数量限制（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3068-L3069`）
- 选项计数已满（现有计数 + diff < 0） → HTTP 200、业务码 447，提示选项数量已满（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1294-L1296`）
- 缺少必填 Query 参数 formId/recordId，或参数类型/绑定失败 → HTTP 200、业务码 443（缺参）或 445（类型转换/绑定失败），由 GlobeExceptionHandler 统一封装（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- @RequestUser 上下文注入失败（无法取得当前登录用户） → HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 统计字段触发统计公式解析失败（多余字符/括号未闭合/数字格式错误/无法解析因子） → HTTP 200、业务异常 BizException（统计计算公式…），具体业务码由 GlobeExceptionHandler 映射（`xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L178-L179`, `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L309-L310`）
- SequenceUtils 生成 ID 时检测到时钟回拨（nowTime < lastStamp） → HTTP 200、系统异常 RuntimeException: Clock moved backwards. Refusing to generate id（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）

### 5.4 静态不可判定 / 待核实项

- dealOptionCounter/dealAns 源码切片被截断（L4307、L3179），选项计数与答案字段处理细节无法静态确认。
- recalcStatisticsFields/applyStatistics 等统计计算实现被截断，页分数与统计字段最终取值不确定。
- Redis 选项计数在数据库事务回滚时不会回滚，事务与缓存一致性行为未静态确认。
- 子表单递归 saveAnswer 的深度限制、事务传播与循环引用处理未在切片中体现。
- 多份数量限制的阈值语义依赖页配置数据，仅按源码默认分支推断。
- SequenceUtils 生成 ID 依赖 appId/时间戳初始化，多节点唯一性未静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form` | 无条件 | `formMapper.selectByPrimaryKey(formId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L326` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3094 if (exist.containsKey(pageBo.getId())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | L3145 if (existMap.containsKey(pageFieldBo.getId())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111` |
| `read` (SELECT) | `xhy_form_field` | L3145 if (existMap.containsKey(pageFieldBo.getId())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120` |
| `read` (SELECT) | `xhy_form_answer` | L3145 if (existMap.containsKey(pageFieldBo.getId())) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3044` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3045` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formBo.getPageAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3046` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3068 if (pageMultiNum > multiLimit) | `new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据",formPage.getPageName()))` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `com.shy.common.exception.BizException` | `-` | L178 if (parser.pos != s.length()) | `new BizException("统计计算公式解析异常：存在多余字符")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179` |
| `com.shy.common.exception.BizException` | `-` | L309 if (pos >= s.length() \|\| s.charAt(pos) != ')') | `new BizException("统计计算公式：括号未闭合")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L310` |
| `com.shy.common.exception.BizException` | `-` | L3145 if (existMap.containsKey(pageFieldBo.getId())) | `new BizException("统计计算公式：无法解析的因子")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L318` |
| `com.shy.common.exception.BizException` | `-` | L325 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L326` |
| `com.shy.common.exception.BizException` | `-` | L332 if (pos >= s.length() \|\| !Character.isDigit(s.charAt(pos))) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L333` |
| `com.shy.common.exception.BizException` | `-` | L315 if (pos < s.length() && (Character.isDigit(s.charAt(pos)) \|\| s.charAt(pos) == '.')) | `new BizException("统计计算公式：数字格式错误")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L347` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/66 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxFormV2Controller#saveAnswers(java.util.List,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxFormV2Controller.java#L212-L218`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswer(com.shy.common.bo.FormBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3041-L3100`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getForm(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L324-L327`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#dealSubFormAnswer(java.util.List,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3217-L3227`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#doUpdatePageAns(java.lang.Integer,com.shy.common.bo.FormPageBo,java.util.Map,java.util.List,com.shy.common.bo.FormBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3125-L3177`（条件：`L3094 if (exist.containsKey(pageBo.getId()))`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#doAddPageAns(java.lang.Integer,com.shy.common.bo.FormPageBo,java.util.Map,com.shy.common.bo.FormBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3103-L3123`（条件：`L3094 else !(exist.containsKey(pageBo.getId()))`）
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L3 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptionCounter(java.util.Map,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4307-L4321`（条件：`L3094 if (exist.containsKey(pageBo.getId()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealAns(com.shy.common.bo.PageFieldBo,com.shy.db.entity.XhyFormAnswer,java.util.Map,com.shy.common.bo.FormBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3179-L3215`（条件：`L3145 if (existMap.containsKey(pageFieldBo.getId()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealAns(com.shy.common.bo.PageFieldBo,com.shy.db.entity.XhyFormAnswer,java.util.Map,com.shy.common.bo.FormBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3179-L3215`（条件：`L3145 else !(existMap.containsKey(pageFieldBo.getId()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3451-L3457`（条件：`L3094 if (exist.containsKey(pageBo.getId()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#batchUpdateAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3567-L3573`（条件：`L3094 if (exist.containsKey(pageBo.getId()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#batchDeleteAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3555-L3565`（条件：`L3094 if (exist.containsKey(pageBo.getId()))`）
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L4 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309`（条件：`L3094 if (exist.containsKey(pageBo.getId()))`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L3145 if (existMap.containsKey(pageFieldBo.getId()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#recalcStatisticsFields(java.util.List,java.util.List,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4808-L4821`（条件：`L3145 if (existMap.containsKey(pageFieldBo.getId()))`）
