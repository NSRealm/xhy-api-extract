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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：复制流程模板及其表单定义。接口命中安全链白名单（public_ignore_path），完全跳过认证与主体校验，请求体由缓存过滤器解析。核心数据流为读取并校验 xhy_process_template、查询模板节点、递归读取并克隆 xhy_form/xhy_form_page/xhy_form_field，随后在编程式事务内批量写入三张表单表、插入 xhy_process_template 与 xhy_process_node 副本并返回新模板 ID。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（安全链白名单放行，跳过认证与主体校验，请求体由缓存过滤器解析） | 读取流程模板：templateMapper.selectByPrimaryKey(dto.getTemplateId()) | xhy_process_template | 得到模板实体或 null，供后续归属校验使用 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L32`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200` |
| 2 | 无条件（读取模板后执行） | 校验模板存在、shId 与请求一致且未逻辑删除，失败抛 AssertUtils.error(...,"流程模板不存在") | xhy_process_template | 失败抛出 ValidateException，经全局异常处理返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L33` |
| 3 | 无条件（模板校验通过后执行） | 查询模板节点：processNodeMapper.selectByExample(example)，按 shId/deleted/templateId 过滤并按 sort_order 排序 | xhy_process_node | 得到节点列表，用于构建节点 ID 到源表单 ID 的 sources/uses 映射 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1374`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L35` |
| 4 | 仅在 sources 非空（存在待复制表单来源）时执行 | 批量读取 xhy_form：formMapper.selectByExample(buildExample(XhyForm.class,shId,"id",batch)) | xhy_form | 得到源表单定义；层级过深或记录数不符时抛 447 异常 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L95`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L92` |
| 5 | 仅在 sources 非空（存在待复制表单来源）时执行 | 批量读取 xhy_form_page：pageMapper.selectByExample(buildExample(XhyFormPage.class,shId,"formId",batch)) | xhy_form_page | 按 formId 分组得到源分页配置 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L99` |
| 6 | 仅在 sources 非空（存在待复制表单来源）时执行 | 批量读取 xhy_form_field：fieldMapper.selectByExample(buildExample(XhyFormField.class,shId,"formId",batch)) | xhy_form_field | 得到字段定义；随后 cloneDefinition/remapFields/copyTemplates 在内存中生成带新 ID 的表单、分页、字段副本及 docx 模板 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L102` |
| 7 | 仅在 L221 if (!formList.isEmpty()) 成立时触发 | 事务内批量写入 xhy_form：formMapper.batchInsertSelectiveWithoutGeneratedKeys(formList) | xhy_form | 插入克隆后的表单定义记录 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L222` |
| 8 | 仅在 L214 if (!pageList.isEmpty()) 成立时触发 | 事务内批量写入 xhy_form_page：pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) | xhy_form_page | 插入克隆后的表单分页记录 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215` |
| 9 | 仅在 L207 if (!fieldList.isEmpty()) 成立时触发 | 事务内批量写入 xhy_form_field：fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) | xhy_form_field | 插入克隆后的表单字段记录 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208` |
| 10 | 无条件（事务内表单副本写入后执行） | template.setId(null) 后插入模板副本：templateMapper.insertSelective(template) | xhy_process_template | 得到模板副本主键 template.getId() | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L55` |
| 11 | 仅在 L69 if (!nodes.isEmpty()) 成立时触发 | 重映射节点 formId/passId/rejectId 等后批量写入 xhy_process_node：nodeMapper.batchInsertSelectiveWithoutGeneratedKeys(nodes) | xhy_process_node | 用 SequenceUtils.getLongSequence 生成节点新 ID 并插入节点副本，最终返回新模板 ID | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L70`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L57` |

### 5.2 副作用汇总

- **db_write** `xhy_form`：formMapper.batchInsertSelectiveWithoutGeneratedKeys(formList) 批量插入克隆后的表单定义（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L222`）
- **db_write** `xhy_form_page`：pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList) 批量插入克隆后的表单分页（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L215`）
- **db_write** `xhy_form_field`：fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList) 批量插入克隆后的表单字段（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L208`）
- **db_write** `xhy_process_template`：templateMapper.insertSelective(template) 插入流程模板副本（清空原主键后插入）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L55`）
- **db_write** `xhy_process_node`：nodeMapper.batchInsertSelectiveWithoutGeneratedKeys(nodes) 批量插入重映射后的流程节点副本（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L70`）

### 5.3 边界条件与异常分支

- 模板不存在、模板 shId 与请求不一致或模板已逻辑删除 → 返回 HTTP 200、业务码 447（流程模板不存在）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/ProcessTemplateCopyService.java#L33`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 子表单依赖层级 depth 超过 20 → 返回 HTTP 200、业务码 447（子表单层级过深，无法复制）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L92`）
- 按 ID 批量查询到的表单数量与期望 ids 数量不一致 → 返回 HTTP 200、业务码 447（原表单不存在，无法复制）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L96`）
- 节点模板读取失败（source 为 null 或长度为 0） → 返回 HTTP 200、业务码 447（节点模板读取失败）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/FormDefinitionCopyService.java#L211`）
- 模板字段旧 ID 存在歧义（targetId 为负且字段 formParamLimit 非空） → 返回 HTTP 200、业务码 447（模板字段旧ID存在歧义，请改用对应表单的当前字段ID）（`xhy-common/src/main/java/com/shy/common/util/FormTemplateCopyUtils.java#L119`）
- 复制 docx 模板时取图片字节数组失败（filePath 为空） → 返回 HTTP 200、业务码 447（获取图片字节数组失败！）（`xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L572`）

### 5.4 静态不可判定 / 待核实项

- FormTemplateCopyUtils.remapFields/copyOptions/copyTemplate 切片被截断，字段与 docx 占位符替换细节未展开。
- COS 文件复制（getFileBytesFromUrl）在编程式事务外执行，失败时是否残留已复制文件不确定。
- transactions 静态事实标为无事务，但源码使用 transactionTemplate.execute 编程式事务，边界以源码切片 L52 为准。
- 节点 forkNodes 未参与现有流转计算、仅保留原配置，其对复制结果的实际影响未在切片展开。
- BizException/IllegalStateException 的全局 HTTP 状态与业务码未在 digest 的 responses 中给出。
- SequenceUtils 时钟回拨会抛 RuntimeException，此场景的回滚表现未在 digest 说明。

### 5.5 静态确定性行为证据表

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
