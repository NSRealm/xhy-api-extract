# `POST /server/process/copyTemplateWithForms` — copyTemplateWithForms

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `79f785fd1deeba2b` |
| 声明路径模板 | `/server/process/copyTemplateWithForms` |
| 解析后路径 | `/server/process/copyTemplateWithForms` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.ProcessServer#copyTemplateWithForms(com.shy.common.dto.ProcessTemplateCopyDto)` |
| 声明返回类型 | `java.lang.Integer` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L63-L66` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：42） |
| 内部 Feign 调用方 | `ProcessClient.copyTemplateWithForms(com.shy.common.dto.ProcessTemplateCopyDto)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `body` | `dto` | `com.shy.common.dto.ProcessTemplateCopyDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.common.dto.ProcessTemplateCopyDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `templateId` | `java.lang.Integer` | 否 | - |  |
| `fieldIdMap` | `java.util.Map<java.lang.Long,java.lang.Long>` | 否 | - |  |
| `pageIdMap` | `java.util.Map<java.lang.Long,java.lang.Long>` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（6 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": [
    "integer",
    "null"
  ]
}
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_process_template` | 无条件 | `templateMapper.selectByPrimaryKey(dto.getTemplateId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L32` |
| `write` (DML) | `xhy_process_template` | 无条件 | `templateMapper.insertSelective(template)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L55` |
| `write` (DML) | `xhy_process_node` | L69 if (!nodes.isEmpty()) | `nodeMapper.batchInsertSelectiveWithoutGeneratedKeys(nodes)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L70` |
| `read` (SELECT) | `xhy_process_node` | 无条件 | `processNodeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374` |
| `read` (SELECT) | `xhy_form` | 无条件 | `formMapper.selectByExample(buildExample(XhyForm.class,shId,"id",batch))` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L95` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(buildExample(XhyFormPage.class,shId,"formId",batch))` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L99` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(buildExample(XhyFormField.class,shId,"formId",batch))` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L102` |
| `write` (DML) | `xhy_form` | L221 if (!formList.isEmpty()) | `formMapper.batchInsertSelectiveWithoutGeneratedKeys(formList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L222` |
| `write` (DML) | `xhy_form_page` | L214 if (!pageList.isEmpty()) | `pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215` |
| `write` (DML) | `xhy_form_field` | L207 if (!fieldList.isEmpty()) | `fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(template == null \|\| !Objects.equals(dto.getShId(),template.getShId()) \|\| Boolean.TRUE.equals(template.getDeleted()),"流程模板不存在")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L33` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(depth > 20,"子表单层级过深，无法复制")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L92` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(forms.size() != ids.size(),"原表单不存在，无法复制")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L96` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(source == null \|\| source.length == 0,"节点模板读取失败")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L211` |
| `com.shy.common.exception.BizException` | `-` | - | `exception` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L215` |
| `java.lang.IllegalStateException` | `-` | - | `new IllegalStateException("节点表单模板复制失败，请重试",exception)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L218` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L163 if (field.getFormParamLimit() != null) | `AssertUtils.error(targetId != null && targetId < 0,"模板字段旧ID存在歧义：" + sourceId + "，请改用对应表单的当前字段ID")` | `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L119` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L571 if (StringUtils.isBlank(filePath)) | `new ValidateException("获取图片字节数组失败！")` | `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/42 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.ProcessServer#copyTemplateWithForms(com.shy.common.dto.ProcessTemplateCopyDto)` → `xhy-api/src/main/java/com/shy/server/ProcessServer.java#L63-L66`
- `[L1 service]` `com.shy.db.service.ProcessTemplateCopyService#createTemplateCopy(com.shy.common.dto.ProcessTemplateCopyDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L31-L74`
- `[L2 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1357-L1360`
- `[L2 service]` `com.shy.db.service.FormDefinitionCopyService#createCopies(java.lang.Integer,java.util.Map,java.util.Map,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L58-L84`
- `[L2 service]` `com.shy.db.service.FormDefinitionCopyService#saveCopies(com.shy.db.service.FormDefinitionCopyService.CopyBatch)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L222-L227`
- `[L2 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L3 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#findNodesByTemplateId(java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1362-L1375`
- `[L3 service]` `com.shy.db.service.FormDefinitionCopyService#loadDefinitions(java.lang.Integer,java.util.Set,com.shy.db.service.FormDefinitionCopyService.Definitions,int)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L86-L107`
- `[L3 service]` `com.shy.db.service.FormDefinitionCopyService#cloneDefinition(java.lang.Long,com.shy.db.service.FormDefinitionCopyService.Definitions,com.shy.db.service.FormDefinitionCopyService.CopyBatch,java.util.Map,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L115-L159`
- `[L3 service]` `com.shy.db.service.FormDefinitionCopyService#remapFields(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L161-L175`
- `[L3 service]` `com.shy.db.service.FormDefinitionCopyService#copyTemplates(java.lang.Integer,com.shy.db.service.FormDefinitionCopyService.CopyBatch,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L196-L203`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertForm(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L219-L224`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertPage(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L212-L217`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertField(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L205-L210`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L3 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.FormDefinitionCopyService#buildExample(java.lang.Class,java.lang.Integer,java.lang.String,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L109-L113`
- `[L4 other]` `com.shy.common.util.FormTemplateCopyUtils#replaceFormulaFieldIds(java.lang.String,java.util.Map)` → `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L124-L132`（条件：`L163 if (field.getFormParamLimit() != null)`）
- `[L4 service]` `com.shy.db.service.FormDefinitionCopyService#copyOptions(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L177-L194`
- `[L4 service]` `com.shy.db.service.FormDefinitionCopyService#copyTemplate(java.lang.Integer,java.lang.String,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L205-L220`
- `[L5 other]` `com.shy.common.util.FormTemplateCopyUtils#replaceByPattern(java.lang.String,java.util.regex.Pattern,java.util.function.Function,java.util.function.BiFunction)` → `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L244-L264`（条件：`L163 if (field.getFormParamLimit() != null)`）
- `[L5 other]` `com.shy.common.util.FormTemplateCopyUtils#getMappedId(java.util.regex.Matcher,java.util.Map)` → `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L113-L122`（条件：`L163 if (field.getFormParamLimit() != null)`）
- `[L5 component]` `com.shy.common.util.COSClientUtils#getFileBytesFromUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L557-L559`
- `[L5 other]` `com.shy.common.util.FormTemplateCopyUtils#replaceTemplatePlaceholdersInDocx(byte[],java.util.Map,java.util.Map)` → `xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L27-L40`
