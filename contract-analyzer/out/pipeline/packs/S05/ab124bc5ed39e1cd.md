# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::ab124bc5ed39e1cd`
- routeId: `ab124bc5ed39e1cd`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/message/receiptDetail`
- resolvedPath: `/mina/wx/message/receiptDetail`
- controller: `WxMessageController`
- handlerSignature: `com.shy.wx.controller.WxMessageController#receiptDetail(java.lang.Long,java.lang.Long,java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java`
- handlerSummary: 
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [param.request-user] @RequestUser 当前登录用户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L20`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`、`xhy-common/src/main/java/com/shy/common/annotation/RequestUser.java#L14-L23`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| receiptId | query | java.lang.Long | True |  |  |
| userId | context | java.lang.Long | False |  | auth.user |
| messageId | query | java.lang.Long | False |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 426 | json | application/json | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| 5 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（3 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L718`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L730`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L455`
  - responses[5].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L718`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L730`、`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L455`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_company_employee_permission, xhy_meeting_seat, xhy_meeting_seat_layout, xhy_member, xhy_member_offer, xhy_member_user, xhy_sign_up_user, xhy_user, xhy_user_message, zp_activity_resource, zp_chamber_branch, zp_job, zp_receipt_message
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_receipt_message | operation=receiptMessageMapper.selectByPrimaryKey(receiptId) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L716 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=read | sqlOp=SELECT | table=xhy_user_message | operation=userMessageMapper.selectByPrimaryKey(messageId) | branch=L724 if (messageId != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L452 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #3 | kind=read | sqlOp=SELECT | table=xhy_user_message | operation=userMessageMapper.selectByExampleLimitOne(example) | branch=L724 else !(messageId != null) | callSite=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L338 | via=dao-method-heuristic
- #4 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #5 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #6 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #7 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #8 | kind=read | sqlOp=SELECT | table=zp_activity_resource | operation=zpActivityResourceUserMapper.getMsgVarInfo(shId,resourceId) | branch=L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L44 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/ZpActivityResourceUserMapper.xml#L151-170
- #9 | kind=read | sqlOp=SELECT | table=xhy_meeting_seat | operation=xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221
- #10 | kind=read | sqlOp=SELECT | table=xhy_sign_up_user | operation=xhyMeetingSeatMapper.getMsgVarInfo(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L56 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatMapper.xml#L207-221
- #11 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=xhy_meeting_seat_layout | operation=xhyMeetingSeatLayoutMapper.selectByActivity(shId,activityId) | branch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) | callSite=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L74 | xmlEvidence=xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyMeetingSeatLayoutMapper.xml#L20-28
- #14 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample
- #15 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByPrimaryKey(jobId) | branch=L818 else !(memberInfos == null || memberInfos.isEmpty()) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #16 | kind=read | sqlOp=SELECT | table=xhy_company_employee_permission | operation=companyEmployeePermissionMapper.selectByExampleLimitOne(example) | branch=L127 if (member.getMemberType() == 1) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1093 | via=dao-method-heuristic
- #17 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExampleLimitOne(example) | branch=L1056 if (Boolean.TRUE.equals(user.getAuthStatus()) && user.getCompanyId() != null && user.getCompanyId() > 0) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L161 | via=dao-method-heuristic
- #18 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L1055 if (hasEmployeeFeeDiscount(authPermission)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #19 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | branch=L1055 if (hasEmployeeFeeDiscount(authPermission)) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L1080 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L717 if (message == null) | snippet=new ValidateException("未找到消息详情！") | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L718
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L729 if (userMessage == null) | snippet=new ValidateException("未找到对应消息！") | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L730
- #3 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L454 if (message != null && CONSOLE_ONLY_TYPES.contains(message.getType())) | snippet=new ValidateException("请在管理后台查看此提醒！") | ev=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L455

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
（无事件/基础设施副作用）

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=48 | reason=LLM 源码切片仅保留前 24/48 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- （tablesWritten 为空，无需 db_write 条目）

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 11 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 426, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxMessageController sig=receiptDetail(java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxMessageController.java#L55-L59 incomingBranch=None
```java
  55:     @GetMapping("receiptDetail")
  56:     public Object receiptDetail(@RequestParam Long receiptId, @RequestUser Long userId, Long messageId) {
  57:         ZpReceiptMessage message = receiptMessageService.getDetailWithUser(receiptId, userId, messageId);
  58:         return ResponseUtil.ok(message);
  59:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.ReceiptMessageServiceImpl sig=getDetailWithUser(java.lang.Long,java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L714-L743 incomingBranch=None
```java
 714:     @Override
 715:     public ZpReceiptMessage getDetailWithUser(Long receiptId, Long userId, Long messageId) {
 716:         ZpReceiptMessage message = receiptMessageMapper.selectByPrimaryKey(receiptId);
 717:         if (message == null) {
 718:             throw new ValidateException("未找到消息详情！");
 719:         }
 720:         UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
 721:         replaceVarIfNecessary(message, user);
 722: 
 723:         XhyUserMessage userMessage;
 724:         if (messageId != null) {
 725:             userMessage = messageService.getById(messageId);
 726:         } else {
 727:             userMessage = messageService.getByMessageAndUserId(receiptId, userId);
 728:         }
 729:         if (userMessage == null) {
 730:             throw new ValidateException("未找到对应消息！");
 731:         }
 732:         if (userMessage.getContentId() > 0 || StringUtils.isNotBlank(userMessage.getContentUrl())) {
 733:             message.setContent(userMessage.articleContent());
 734:         }
 735: 
 736:         message.setReadStatus(userMessage.getReadStatus());
 737:         message.setReply(userMessage.getReply());
 738:         message.setCanDeal(1);
 739:         message.setMsgId(userMessage.getId());
 740:         message.setPagePath(SystemMessageTypeEnum.getPagePathByType(message.getType()) + (userMessage.getLinkId() > 0 ? userMessage.getLinkId() : ""));
 741: 
 742:         return message;
 743:     }
```

### [3] role=service depth=2 class=com.shy.db.member.spi.MemberUserSpiImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84 incomingBranch=None
```java
  66:     @Override
  67:     public UserBo getByIdWithMemberInfo(Long userId) {
  68:         if (userId == null) {
  69:             return null;
  70:         }
  71:         XhyUser user = memberUserQueryService.getByIdWithMemberInfo(userId);
  72:         if (user == null) {
  73:             return null;
  74:         }
  75:         UserBo bo = new UserBo();
  76:         BeanUtils.copyProperties(user, bo, "memberInfos");
  77:         List<XhyMember> memberInfos = user.getMemberInfos();
  78:         if (memberInfos != null && !memberInfos.isEmpty()) {
  79:             bo.setMemberInfos(memberInfos.stream().map(XhyMember::toBo).collect(Collectors.toList()));
  80:         } else {
  81:             bo.setMemberInfos(new ArrayList<>(0));
  82:         }
  83:         return bo;
  84:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ReceiptMessageServiceImpl sig=replaceVarIfNecessary(com.shy.db.entity.ZpReceiptMessage,com.shy.common.bo.UserBo) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L796-L851 incomingBranch=None
```java
 796:     private void replaceVarIfNecessary(ZpReceiptMessage message, UserBo user) {
 797:         if (user == null) {
 798:             return;
 799:         }
 800:         String content = message.articleContent();
 801:         if (StringUtils.isNotBlank(content)) {
 802:             Document document = Jsoup.parse(content);
 803:             List<TextNode> textNode = JsoupUtil.getTextNode(document);
 804:             Map<Long, ActivityResourceMsgBo> activityResourceMsgBoMap = new HashMap<>();
 805:             if (CommonUtil.isNotBlank(message.getParamCode()) && message.getParamId() != null) {
 806:                 // 按 paramCode 经注册分发解析变量列表（贡献者为空时返回空集合）
 807:                 List<ActivityResourceMsgBo> bos = receiptResourceVarResolver.resolveVarList(
 808:                         message.getShId(), message.getParamCode(), message.getParamId().intValue());
 809:                 activityResourceMsgBoMap = bos.stream().collect(Collectors.toMap(ActivityResourceMsgBo::getUserId, e -> e, (a, b) -> a));
 810:             }
 811:             for (TextNode node : textNode) {
 812:                 if (node.text().contains(Constants.MSG_VAR_COMPANY)) {
 813:                     node.text(node.text().replace(Constants.MSG_VAR_COMPANY, ifNull(user.getCompanyName())));
 814:                 }
 815:                 if (node.text().contains(Constants.MSG_VAR_MEMBER_FEE)) {
 816:                     BigDecimal fees;
 817:                     List<MemberBo> memberInfos = user.getMemberInfos();
 818:                     if (memberInfos == null || memberInfos.isEmpty()) {
 819:                         fees = null;
 820:                     } else {
 821:                         fees = memberFeeReadSpi.getMembershipFeeByMemberId(memberInfos.get(0).getId());
 822:                     }
 823:                     node.text(node.text().replace(Constants.MSG_VAR_MEMBER_FEE, fees == null ? "暂无" : fees.toString()));
 824:                 }
 825:                 if (node.text().contains(Constants.MSG_VAR_JOB_NAME)) {
 826:                     node.text(node.text().replace(Constants.MSG_VAR_JOB_NAME, ifNull(user.getJobName())));
 827:                 }
 828:                 if (node.text().contains(Constants.MSG_VAR_USERNAME)) {
 829:                     node.text(node.text().replace(Constants.MSG_VAR_USERNAME, ifNull(user.getUsername())));
 830:                 }
 831:                 if (node.text().contains(Constants.MSG_VAR_RESOURCE_TABLE_NAME)) {
 832:                     node.text(node.text().replace(Constants.MSG_VAR_RESOURCE_TABLE_NAME,
 833:                             ifNull(activityResourceMsgBoMap.getOrDefault(user.getId(), new ActivityResourceMsgBo()).getTableName())));
 834:                 }
 835:                 if (node.text().contains(Constants.MSG_VAR_RESOURCE_GROUP_NO)) {
 836:                     node.text(node.text().replace(Constants.MSG_VAR_RESOURCE_GROUP_NO,
 837:                             ifNull(activityResourceMsgBoMap.getOrDefault(user.getId(), new ActivityResourceMsgBo()).getGroupNo())));
 838:                 }
 839:                 if (node.text().contains(Constants.MSG_VAR_EXPIRE_DATE)) {
 840:                     List<MemberBo> memberInfos = user.getMemberInfos();
 841:                     if (memberInfos != null && !memberInfos.isEmpty()) {
 842:                         MemberBo member = memberInfos.get(0);
 843:                         if (member.getPayedTo() != null) {
 844:                             node.text(node.text().replace(Constants.MSG_VAR_EXPIRE_DATE, DateUtils.formatDate(member.getPayedTo(), "yyyy-MM-dd")));
 845:                         }
 846:                     }
 847:                 }
 848:             }
 849:             message.setContent(document.toString());
 850:         }
 851:     }
```

### [5] role=service depth=2 class=com.shy.db.service.impl.MessageServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L450-L458 incomingBranch=L724 if (messageId != null)
```java
 450:     @Override
 451:     public XhyUserMessage getById(Long messageId) {
 452:         XhyUserMessage message = userMessageMapper.selectByPrimaryKey(messageId);
 453:         // 此查询供小程序按 ID 阅读/回执详情使用，Console 专用提醒不走旧入口。
 454:         if (message != null && CONSOLE_ONLY_TYPES.contains(message.getType())) {
 455:             throw new ValidateException("请在管理后台查看此提醒！");
 456:         }
 457:         return message;
 458:     }
```

### [6] role=service depth=2 class=com.shy.db.service.impl.MessageServiceImpl sig=getByMessageAndUserId(java.lang.Long,java.lang.Long) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/MessageServiceImpl.java#L333-L339 incomingBranch=L724 else !(messageId != null)
```java
 333:     @Override
 334:     public XhyUserMessage getByMessageAndUserId(Long receiptId, Long userId) {
 335:         ZPExample example = new ZPExample(XhyUserMessage.class);
 336:         example.or().andEqualTo("userId", userId).andEqualTo("receiptId", receiptId)
 337:                 .andEqualTo("deleted", 0).andNotIn("type", CONSOLE_ONLY_TYPES);
 338:         return userMessageMapper.selectByExampleLimitOne(example);
 339:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=None
```java
  42:     @Override
  43:     public XhyUser getByIdWithMemberInfo(Long userId) {
  44:         XhyUser user = userQueryService.getById(userId);
  45:         if (user == null) {
  46:             return null;
  47:         }
  48:         setMemberInfos(user);
  49:         return user;
  50:     }
```

### [8] role=other depth=3 class=com.shy.common.util.JsoupUtil sig=getTextNode(org.jsoup.nodes.Document) file=xhy-common/src/main/java/com/shy/common/util/JsoupUtil.java#L35-L52 incomingBranch=L801 if (StringUtils.isNotBlank(content))
```java
  35:     public static List<TextNode> getTextNode(Document document) {
  36:         List<TextNode> nodes = new ArrayList<>();
  37:         Queue<Node> queue = new LinkedList<>();
  38:         queue.add(document);
  39:         while (!queue.isEmpty()) {
  40:             Node node = queue.poll();
  41:             if (node instanceof TextNode) {
  42:                 TextNode textNode = (TextNode) node;
  43:                 if (!textNode.isBlank()) {
  44:                     nodes.add(textNode);
  45:                 }
  46:             }
  47:             if (node.childNodes() != null) {
  48:                 queue.addAll(node.childNodes());
  49:             }
  50:         }
  51:         return nodes;
  52:     }
```

### [9] role=component depth=3 class=com.shy.db.service.impl.ReceiptResourceVarResolver sig=resolveVarList(java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptResourceVarResolver.java#L35-L46 incomingBranch=L805 if (CommonUtil.isNotBlank(message.getParamCode()) && message.getParamId() != null)
```java
  35:     /**
  36:      * 解析资源消息变量列表：首个返回非空列表的贡献者结果
  37:      */
  38:     public List<ActivityResourceMsgBo> resolveVarList(Integer shId, String paramCode, Integer paramId) {
  39:         for (ReceiptResourceVarSpi spi : resourceVarSpis) {
  40:             List<ActivityResourceMsgBo> varList = spi.resolveVarList(shId, paramCode, paramId);
  41:             if (varList != null && !varList.isEmpty()) {
  42:                 return varList;
  43:             }
  44:         }
  45:         return Collections.emptyList();
  46:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.ReceiptMessageServiceImpl sig=ifNull(java.lang.String) file=xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/ReceiptMessageServiceImpl.java#L853-L855 incomingBranch=L812 if (node.text().contains(Constants.MSG_VAR_COMPANY))
```java
 853:     private String ifNull(String str) {
 854:         return str == null ? "" : str;
 855:     }
```

### [11] role=service depth=3 class=com.shy.db.service.impl.spi.MemberFeeReadSpiImpl sig=getMembershipFeeByMemberId(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/spi/MemberFeeReadSpiImpl.java#L19-L29 incomingBranch=L818 else !(memberInfos == null || memberInfos.isEmpty())
```java
  19:     @Override
  20:     public BigDecimal getMembershipFeeByMemberId(Long memberId) {
  21:         if (memberId == null) {
  22:             return null;
  23:         }
  24:         List<XhyMember> list = memberService.getByIds(Collections.singletonList(memberId));
  25:         if (list == null || list.isEmpty()) {
  26:             return null;
  27:         }
  28:         return memberService.getMembershipFeeByMemberId(list.get(0));
  29:     }
```

### [12] role=service depth=4 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
```java
  41:     @Override
  42:     public XhyUser getById(Long userId) {
  43:         if (userId == null) {
  44:             return null;
  45:         }
  46:         return userMapper.selectByPrimaryKey(userId);
  47:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91 incomingBranch=None
```java
  61:     @Override
  62:     public void setMemberInfos(XhyUser user) {
  63:         if (user == null) {
  64:             return;
  65:         }
  66:         //获取用户所有关联的会员信息
  67:         List<XhyMember> memberList = getMemberInfoByUserId(user.getId(), null);
  68:         memberList = new ArrayList<>(memberList.stream()
  69:                 .collect(Collectors.toMap(XhyMember::getId, e -> e, (o1, o2) -> o1))
  70:                 .values());
  71:         user.setMemberInfos(memberList);
  72:         List<XhyMemberOffer> offerList = memberOfferQuerySupport.getByUserId(user.getShId(), user.getId());
  73:         // 补「分支名+职务」：jobName 是 @Transient，不补前端会显示 null
  74:         memberOfferJobNameSupport.fillJobName(offerList);
  75:         user.setOffers(offerList);
  76: 
  77:         if (!memberList.isEmpty()) {
  78:             XhyMember member = memberQueryService.getNotExpiredMemberId(memberList);
  79:             if (member != null) {
  80:                 user.setMemberId(member.getId());
  81:                 user.setJobName(member.getJobName());
  82:                 user.setUserType(member.getUserType());
  83:             } else {
  84:                 user.setMemberId(0L);
  85:                 user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
  86:             }
  87:         } else {
  88:             user.setMemberId(0L);
  89:             user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
  90:         }
  91:     }
```

### [14] role=service depth=4 class=com.shy.db.activity.spi.ActivityResourceReadSpiImpl sig=resolveVarList(java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L137-L149 incomingBranch=L805 if (CommonUtil.isNotBlank(message.getParamCode()) && message.getParamId() != null)
```java
 137:     /**
 138:      * 回执消息资源变量列表解析（SPI 注册分发）：按 paramCode 分派到本域两种资源维度
 139:      */
 140:     @Override
 141:     public List<ActivityResourceMsgBo> resolveVarList(Integer shId, String paramCode, Integer paramId) {
 142:         if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) {
 143:             return getMsgVarInfo(shId, paramId);
 144:         }
 145:         if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) {
 146:             return getMeetingSeatMsgVarInfo(shId, paramId);
 147:         }
 148:         return Collections.emptyList();
 149:     }
```

### [15] role=service depth=4 class=com.shy.db.service.impl.MemberServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L904-L907 incomingBranch=L818 else !(memberInfos == null || memberInfos.isEmpty())
```java
 904:     @Override
 905:     public List<XhyMember> getByIds(List<Long> memberIds) {
 906:         return memberQueryService.getByIds(memberIds);
 907:     }
```

### [16] role=service depth=4 class=com.shy.db.service.impl.MemberServiceImpl sig=getMembershipFeeByMemberId(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L125-L128 incomingBranch=L818 else !(memberInfos == null || memberInfos.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [17] role=service depth=5 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=component depth=5 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=component depth=5 class=com.shy.db.service.support.MemberOfferJobNameSupport sig=fillJobName(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=service depth=5 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getNotExpiredMemberId(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90 incomingBranch=L77 if (!memberList.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=service depth=5 class=com.shy.db.activity.spi.ActivityResourceReadSpiImpl sig=getMsgVarInfo(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L39-L49 incomingBranch=L142 if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=service depth=5 class=com.shy.db.activity.spi.ActivityResourceReadSpiImpl sig=getMeetingSeatMsgVarInfo(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/activity/spi/ActivityResourceReadSpiImpl.java#L51-L71 incomingBranch=L145 if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode))
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=5 class=com.shy.db.service.impl.MemberQueryServiceImpl sig=getByIds(java.util.List) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58 incomingBranch=L818 else !(memberInfos == null || memberInfos.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=service depth=5 class=com.shy.db.service.impl.MemberFeeServiceImpl sig=getMembershipFeeByMemberId(com.shy.db.entity.XhyMember) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L110-L114 incomingBranch=L818 else !(memberInfos == null || memberInfos.isEmpty())
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
