# `POST /admin/document/save` — 保存发文（草稿/驳回重填暂存）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `da7ba2ab07eede7c` |
| 声明路径模板 | `/admin/document/save` |
| 解析后路径 | `/admin/document/save` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminDocumentController#save(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.dto.DocumentSaveDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminDocumentController.java#L72-L81` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：50） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `body` | `dto` | `com.shy.db.dto.DocumentSaveDto` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.db.dto.DocumentSaveDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 否 | - | 0 或空 = 新建 |
| `title` | `java.lang.String` | 否 | Size |  |
| `contentUrl` | `java.lang.String` | 否 | - | 正文 COS 地址（必填：连草稿也要求有正文） |
| `signOrg` | `java.lang.String` | 否 | Size |  |
| `signDate` | `java.util.Date` | 否 | - | 成文日期，接口按 yyyy-MM-dd 收发；为空则签发时回填 |
| `docNo` | `java.lang.String` | 否 | - | 发文字号（必填，≤130；禁含 #del） |
| `templateId` | `java.lang.Long` | 否 | - | 公文模板ID：草稿选填；传了必须属本协会且未删除 |
| `attachmentUrls` | `java.lang.String` | 否 | - | 附件 COS 地址：**逗号拼接的整串**（与主表 attachment_urls 同形状，前端 join(',') 后传）。逐个校验归属目录，≤20 个、总长 ≤8000。 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（21 处） |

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
      "additionalProperties": true,
      "x-observedMapKeys": [
        "id",
        "docNo"
      ]
    }
  },
  "required": [
    "data",
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端保存发文接口（POST /admin/document/save），需管理端 Bearer 登录并经 @LoginInfo 注入 XhyPrincipal。先校验 dto、标题/落款长度、正文与附件地址、文号归一化与长度、模板归属；再按 dto.id 分支：为空时 documentMapper.insertSelective 新建草稿写入 xhy_official_document，非空时读行校验本人/状态后 updateByExampleSelective 更新；全程 @Transactional，文号唯一键冲突转 BizException，无 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | AdminDocumentController.save 取 XhyPrincipal 的 shId/userId，调用 documentService.saveDocument(shId,userId,dto)，把返回的 id 与归一化后的 dto.getDocNo() 放入 result 用 ResponseUtil.ok 返回 | XhyPrincipal, DocumentSaveDto | 成功返回 HTTP 200、业务码 0，data 含 {id, docNo} | `xhy-api/src/main/java/com/shy/admin/controller/AdminDocumentController.java#L72-L81` |
| 2 | 无条件（前置校验通过后执行） | saveDocument 用 AssertUtils.error 依次校验 dto 非空、标题非空且不超过 200 字、落款机关不超过 100 字 | DocumentSaveDto.title, DocumentSaveDto.signOrg | 任一项不满足抛 ValidateException，返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L158-L162` |
| 3 | 无条件（前置校验通过后执行） | documentAttachmentSupport.assertContentUrl(shId,userId,contentUrl) 校验正文非空、可信存储域名、路径含 /shy/{shId}/content/{userId}/ 且以 .txt 结尾 | contentUrl | 正文为空抛 447“正文不能为空”，地址不可信/不合规抛 447 或 BizException“正文地址非法” | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L36-L46`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L97-L106` |
| 4 | 无条件（前置校验通过后执行） | normalizeDocNo 去掉全角空格并把全角字母数字转半角，再断言长度不超过 MAX_DOC_NO_LENGTH 且不含 #del 墓碑标记，随后把归一化文号回填 dto | DocumentSaveDto.docNo | 超长抛 447“发文字号过长”，含 #del 抛 447“发文字号不能包含 #del” | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L165-L167`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L816-L833` |
| 5 | 无条件（前置校验通过后执行） | joinAttachmentUrls 拆分逗号串，逐条 trustedPath 校验可信域名并断言路径含 /shy/{shId}/attachment/{userId}/，再校验附件个数与拼接总长，返回可入库串 | DocumentSaveDto.attachmentUrls | 个数/地址/总长不合规抛 447（附件不能超过上限、附件地址非法、附件过多） | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L48-L75`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L168` |
| 6 | 无条件（前置校验通过后执行） | resolveTemplateIdForSave 对 templateId 大于 0 的入参调 loadTemplate（templateMapper.selectOneByExample 读 xhy_official_document_template，本协会且未删）校验归属 | xhy_official_document_template | 模板查不到抛 447“模板不存在”；未传 templateId 时返回 null 继续 | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L835-L842`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L545-L554` |
| 7 | 仅在 L175 if (dto.getId() == null \|\| dto.getId() <= 0) 时触发 | insertDocument 组装草稿记录（status=DRAFT、processId=0、pdfUrl/sealPdfUrl 置空）后调 documentMapper.insertSelective(record) 插入 xhy_official_document | xhy_official_document | 返回新记录 id 作为 data.id；发文字号唯一键冲突由外层 catch 转 BizException | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L608-L631`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L175-L176` |
| 8 | 仅在 dto.getId() 非空且大于 0（L175 if 的 else 分支）时触发 | loadDocumentRow 用 documentMapper.selectOneByExample 按 id+shId+deleted=false 读 xhy_official_document，断言本人拟稿，且状态为草稿或驳回重填 ISSUING | xhy_official_document | 非本人抛 447“只能编辑自己拟的公文”，状态不符抛 447“公文状态已变更，请刷新后重试” | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L641-L645`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L521-L535` |
| 9 | 仅在 L646 if (resubmit) 时触发 | getProcessUser 经 ProcessApplicationService.getCurOperateUserInfo 读 xhy_process/xhy_process_node/xhy_process_log 解析当前节点，断言仍在 start 节点且文号与已提交值一致 | xhy_process, xhy_process_node, xhy_process_log | 非 start 节点抛 447“当前流程不在开始节点，暂不能修改”，改文号抛 447“发文字号提交后不可修改” | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L646-L652`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` |
| 10 | 仅在 dto.getId() 非空且大于 0（L175 if 的 else 分支）时触发 | 组装 update（标题/正文/落款/成文日期/附件，草稿才写 docNo，templateId 非空才写）后 documentMapper.updateByExampleSelective(update,example) 更新 xhy_official_document，example 带原 status 守卫 | xhy_official_document | rows==0 抛 447“公文状态已变更，请刷新后重试”；成功返回 dto.id，唯一键冲突转 447“该发文字号已存在，请修改” | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L654-L675`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L180-L184` |

### 5.2 副作用汇总

- **db_write** `xhy_official_document`：新建分支 documentMapper.insertSelective(record) 插入草稿；编辑分支 documentMapper.updateByExampleSelective(update,example) 更新标题/正文/附件等并带旧 status 守卫（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L629`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L674`）
- **transaction** `DocumentServiceImpl#saveDocument`：@Transactional(rollbackFor=Exception.class) 覆盖保存主流程，插入/更新及唯一键冲突回滚在同一事务（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L156`）

### 5.3 边界条件与异常分支

- 请求体 dto 为空或标题为空 → 返回 HTTP 200、业务码 447（“参数错误”/“标题不能为空”）（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L158-L159`）
- 标题超过 200 字或落款机关超过 100 字 → 返回 HTTP 200、业务码 447（公文标题不能超过200字/落款机关不能超过100字）（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L160-L162`）
- 正文地址为空、非可信存储域名、路径不符本协会本用户 content 目录或非 .txt → 返回 HTTP 200、业务码 447（“正文不能为空”/“正文地址非法”）（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L41`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L44`）
- 发文字号长度超限或包含 #del 墓碑标记 → 返回 HTTP 200、业务码 447（“发文字号过长”/“发文字号不能包含 #del”）（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L166-L167`）
- 附件数量超限、附件地址不可信或拼接后超长 → 返回 HTTP 200、业务码 447（附件不能超过上限/附件地址非法/附件过多）（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L59`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L73`）
- 入参 templateId 大于 0 但不属于本协会或已删除 → 返回 HTTP 200、业务码 447“模板不存在”（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L840`）
- 编辑分支：非本人拟稿、状态非草稿且非驳回重填、驳回重填不在 start 节点、提交后改文号或并发更新 0 行 → 返回 HTTP 200、业务码 447（只能编辑自己拟的公文/公文状态已变更，请刷新后重试/当前流程不在开始节点/发文字号提交后不可修改）（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L642-L651`, `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L675`）
- 发文字号与数据库 uk_sh_docno 唯一键冲突（DataIntegrityViolationException） → 抛 BizException，返回 HTTP 200、业务码 447“该发文字号已存在，请修改”（`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L180-L184`）

### 5.4 静态不可判定 / 待核实项

- 文号长度、附件个数/总长等常量阈值未在切片给出具体数值，超限判定以常量定义为准
- loadTemplate 仅按 id+shId+deleted 校验模板，模板内容字段细节未展开
- 驳回重填时 getProcessUser 内部流程引擎解析切片被截断，nodeType=start 判定细节不确定
- DataIntegrityViolationException 依赖数据库唯一键 uk_sh_docno，索引定义未在切片中

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `xhy_official_document` | L175 if (dto.getId() == null \|\| dto.getId() <= 0) | `documentMapper.insertSelective(record)` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L629` |
| `write` (DML) | `xhy_official_document` | 无条件 | `documentMapper.updateByExampleSelective(update,example)` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L674` |
| `read` (SELECT) | `xhy_official_document_template` | 无条件 | `templateMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L553` |
| `read` (SELECT) | `xhy_official_document` | 无条件 | `documentMapper.selectOneByExample(example)` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L528` |
| `read` (SELECT) | `xhy_process_log` | L646 if (resubmit) | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | L646 if (resubmit) | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | L646 if (resubmit) | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | L646 if (resubmit) | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52` |
| `read` (SELECT) | `xhy_process_node` | L646 if (resubmit) | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `read` (SELECT) | `xhy_admin` | L194 if (!userIds.isEmpty()) | `adminMapper.selectByExample(roleExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198` |
| `read` (SELECT) | `xhy_admin` | L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | `adminMapper.selectByExample(branchExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218` |
| `read` (SELECT) | `xhy_user` | L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_offer` | L160 if (isOffer) | `xhyMemberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224` |
| `read` (SELECT) | `xhy_admin_user_role` | L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | `adminUserRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85` |
| `read` (SELECT) | `zp_chamber_branch` | L209 else !(isCouncilOffer(operateUserType)) | `chamberBranchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(dto == null,"参数错误")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L158` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(dto.getTitle()),"标题不能为空")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L159` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.length(dto.getTitle()) > MAX_TITLE_LENGTH,"公文标题不能超过200字")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L160` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.length(StringUtils.defaultString(dto.getSignOrg())) > MAX_SIGN_ORG_LENGTH,"落款机关不能超过100字")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L161` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(docNo.length() > MAX_DOC_NO_LENGTH,"发文字号过长")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L166` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(docNo.contains(DEL_TOMBSTONE_FLAG),"发文字号不能包含 #del")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L167` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException("该发文字号已存在，请修改")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L183` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(StringUtils.isBlank(contentUrl),"正文不能为空")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L41` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!path.contains(expected) \|\| !path.toLowerCase(Locale.ROOT).endsWith(".txt"),"正文地址非法")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L44` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(split.length > MAX_ATTACHMENT_COUNT,"附件不能超过 " + MAX_ATTACHMENT_COUNT + " 个")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L59` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!path.contains(expected),"附件地址非法")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L67` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(urls.size() > MAX_ATTACHMENT_COUNT,"附件不能超过 " + MAX_ATTACHMENT_COUNT + " 个")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L70` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(joined.length() > MAX_ATTACHMENT_URL_LENGTH,"附件过多，请减少后再保存")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L73` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(loadTemplate(shId,templateId) == null,"模板不存在")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L840` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!Objects.equals(document.getApplyUser(),userId),"只能编辑自己拟的公文")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L642` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!draft && !resubmit,"公文状态已变更，请刷新后重试")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L645` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L646 if (resubmit) | `AssertUtils.error(processUserBo == null \|\| !"start".equals(processUserBo.getNodeType()),"当前流程不在开始节点，暂不能修改")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L649` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L646 if (resubmit) | `AssertUtils.error(!Objects.equals(document.getDocNo(),docNo),"发文字号提交后不可修改")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L651` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(rows == 0,"公文状态已变更，请刷新后重试")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L675` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(url),errorMessage)` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L99` |
| `com.shy.common.exception.BizException` | `-` | - | `new BizException(errorMessage)` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L104` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(id == null,"公文不存在")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L523` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(document == null \|\| draftOfOthers,"公文不存在")` | `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L533` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L156`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/50 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminDocumentController#save(com.shy.common.auth.entity.XhyPrincipal,com.shy.db.dto.DocumentSaveDto)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminDocumentController.java#L72-L81`
- `[L1 service]` `com.shy.db.service.impl.DocumentServiceImpl#saveDocument(java.lang.Integer,java.lang.Long,com.shy.db.dto.DocumentSaveDto)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L155-L185`
- `[L2 component]` `com.shy.db.service.support.DocumentAttachmentSupport#assertContentUrl(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L36-L46`
- `[L2 service]` `com.shy.db.service.impl.DocumentServiceImpl#normalizeDocNo(java.lang.String)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L816-L833`
- `[L2 component]` `com.shy.db.service.support.DocumentAttachmentSupport#joinAttachmentUrls(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L48-L75`
- `[L2 service]` `com.shy.db.service.impl.DocumentServiceImpl#resolveTemplateIdForSave(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L835-L842`
- `[L2 service]` `com.shy.db.service.impl.DocumentServiceImpl#insertDocument(java.lang.Integer,java.lang.Long,com.shy.db.dto.DocumentSaveDto,java.lang.String,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L608-L631`（条件：`L175 if (dto.getId() == null || dto.getId() <= 0)`）
- `[L2 service]` `com.shy.db.service.impl.DocumentServiceImpl#updateEditableDocument(java.lang.Integer,java.lang.Long,com.shy.db.dto.DocumentSaveDto,java.lang.String,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L633-L676`
- `[L3 component]` `com.shy.db.service.support.DocumentAttachmentSupport#trustedPath(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/support/DocumentAttachmentSupport.java#L97-L106`
- `[L3 service]` `com.shy.db.service.impl.DocumentServiceImpl#loadTemplate(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L545-L554`
- `[L3 service]` `com.shy.db.service.impl.DocumentServiceImpl#loadDocumentRow(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L521-L535`
- `[L3 service]` `com.shy.db.service.impl.DocumentServiceImpl#getProcessUser(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-document/src/main/java/com/shy/db/service/impl/DocumentServiceImpl.java#L537-L543`（条件：`L646 if (resubmit)`）
- `[L4 other]` `com.shy.common.util.XhyStorageUrlUtils#isTrustedStorageUrl(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/XhyStorageUrlUtils.java#L34-L50`
- `[L4 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getCurOperateUserInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L498-L500`（条件：`L646 if (resubmit)`）
- `[L5 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#getCurOperateUserInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L42-L102`（条件：`L646 if (resubmit)`）
- `[L6 component]` `com.shy.db.service.support.ProcessInstanceSupport#findProcessById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53`（条件：`L646 if (resubmit)`）
- `[L6 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getNodeById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L832-L835`（条件：`L646 if (resubmit)`）
- `[L6 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#transNode(com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411`（条件：`L69 if (curNode.getPassId() != null && curNode.getPassId() > 0)`）
- `[L6 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#resolve(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L43-L54`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L6 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#buildOperateUserContext(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L208-L223`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L7 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#findResolver(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L134-L144`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L7 other]` `com.shy.db.process.operator.OperateUserResolved#empty()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolved.java#L27-L30`（条件：`L46 if (resolver == null)`）
- `[L7 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#safeUserIds(java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L156-L169`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L7 component]` `com.shy.db.process.operator.resolver.ApplyUserResolver#resolveUserIds(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/resolver/ApplyUserResolver.java#L33-L41`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
