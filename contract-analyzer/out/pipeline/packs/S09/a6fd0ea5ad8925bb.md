# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::a6fd0ea5ad8925bb`
- routeId: `a6fd0ea5ad8925bb`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/admin/receiptMessage/list`
- resolvedPath: `/admin/receiptMessage/list`
- controller: `AdminReceiptMessageController`
- handlerSignature: `com.shy.admin.controller.AdminReceiptMessageController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java`
- handlerSummary: 已发送的通知列表
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.login-info] @LoginInfo 完整登录主体 XhyPrincipal 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L21`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/LoginInfoResolver.java#L30-L57`、`xhy-common/src/main/java/com/shy/common/annotation/LoginInfo.java#L14-L18`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| branchId | query | java.lang.Integer | False |  |  |
| page | query | java.lang.Integer | False | 1 |  |
| size | query | java.lang.Integer | False | 10 |  |
| sendStatus | query | java.lang.Boolean | False |  |  |
| title | query | java.lang.String | False |  |  |
| type | query | java.lang.Integer | False |  |  |
| principal | context | com.shy.common.auth.entity.XhyPrincipal | False |  | auth.loginInfo |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 3 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_user_message, zp_receipt_message
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_receipt_message | operation=receiptMessageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L141 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=xhy_user_message | operation=userMessageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L133 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
（无业务异常）

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 0 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 445

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminReceiptMessageController sig=list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal) file=xhy-api/src/main/java/com/shy/admin/controller/AdminReceiptMessageController.java#L52-L61 incomingBranch=None
```java
  52:     @GetMapping("list")
  53:     @Operation(summary = "已发送的通知列表")
  54:     public Object list(@RequestShId Integer shId, Integer branchId, @RequestParam(defaultValue = "1") Integer page,
  55:                        @RequestParam(defaultValue = "10") Integer size, Boolean sendStatus, String title, Integer type,
  56:                        @LoginInfo XhyPrincipal principal) {
  57:         // 发送机构过滤：分支机构管理员由登录身份强制收口，总会可按机构筛（0=本会，null=全部）
  58:         Map<String, Object> list = receiptMessageService.getList(shId, branchId, principal.getAdminBranch(),
  59:                 sendStatus, type, title, page, size);
  60:         return ResponseUtil.ok(list);
  61:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ReceiptMessageServiceImpl sig=getList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L114-L157 incomingBranch=None
```java
 114:     @Override
 115:     public Map<String, Object> getList(Integer shId, Integer branchId, Integer adminBranch, Boolean sendStatus,
 116:                                        Integer type, String title, Integer page, Integer size) {
 117:         ZPExample example = new ZPExample(ZpReceiptMessage.class);
 118:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 119:         // 分支机构管理员只看本机构发出的消息：以登录身份为准，忽略前端传的机构
 120:         if (adminBranch != null && adminBranch > 0) {
 121:             criteria.andEqualTo("branchId", adminBranch);
 122:         } else if (branchId != null) {
 123:             // 总会：null=全部，0=本会，>0=指定机构
 124:             criteria.andEqualTo("branchId", branchId);
 125:         }
 126:         if (StringUtils.isNotBlank(title)) {
 127:             criteria.andLike("title", "%" + title + "%");
 128:         }
 129:         if (sendStatus != null) {
 130:             if (sendStatus) {
 131:                 criteria.andIsNotNull("sendTime");
 132:             } else {
 133:                 criteria.andIsNull("sendTime");
 134:             }
 135:         }
 136:         if (type != null) {
 137:             criteria.andEqualTo("type", type);
 138:         }
 139:         example.setOrderByClause("send_time desc");
 140:         PageHelper.startPage(page, size);
 141:         List<ZpReceiptMessage> messages = receiptMessageMapper.selectByExample(example);
 142:         if (messages.isEmpty()) {
 143:             return null;
 144:         }
 145:         List<Long> receiptIds = messages.stream().map(ZpReceiptMessage::getId).collect(Collectors.toList());
 146:         Map<Long, List<XhyUserMessage>> messageMap = messageService.getByReceiptIdsAndType(receiptIds, type);
 147:         for (ZpReceiptMessage message : messages) {
 148:             List<XhyUserMessage> messageList = messageMap.getOrDefault(message.getId(), new ArrayList<>());
 149:             message.setSendCount(messageList.size());
 150:             message.setReadCount(((int) messageList.stream().filter(e -> e.getReadStatus() != 0).count()));
 151:         }
 152:         Map<String, Object> map = new HashMap<>();
 153:         map.put("total", ((int) PageInfo.of(messages).getTotal()));
 154:         map.put("list", messages);
 155: 
 156:         return map;
 157:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.MessageServiceImpl sig=getByReceiptIdsAndType(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L126-L135 incomingBranch=None
```java
 126:     @Override
 127:     public Map<Long, List<XhyUserMessage>> getByReceiptIdsAndType(List<Long> receiptIds, Integer type) {
 128:         ZPExample example = new ZPExample(XhyUserMessage.class);
 129:         Example.Criteria criteria = example.or().andEqualTo("deleted", 0).andIn("receiptId", receiptIds);
 130:         if (type != null) {
 131:             criteria.andEqualTo("type", type);
 132:         }
 133:         List<XhyUserMessage> messages = userMessageMapper.selectByExample(example);
 134:         return messages.stream().collect(Collectors.groupingBy(XhyUserMessage::getReceiptId));
 135:     }
```
