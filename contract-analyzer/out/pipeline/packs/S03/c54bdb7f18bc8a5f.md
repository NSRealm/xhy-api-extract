# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::c54bdb7f18bc8a5f`
- routeId: `c54bdb7f18bc8a5f`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: POST
- declaredPath: `/minaAdmin/user_apply_config/updateApplyConfig`
- resolvedPath: `/minaAdmin/user_apply_config/updateApplyConfig`
- controller: `MinaAdminMemberApplyConfigController`
- handlerSignature: `com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController#updateApplyConfig(com.shy.db.bo.MemberApplySetting,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java`
- handlerSummary: 编辑入会申请流程
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [ratelimit.global-ip-uri] 全局 IP+URI 频控与官网关闭开关过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L45-L48`、`xhy-common/src/main/java/com/shy/common/config/RateLimitConfig.java#L33-L179`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L66`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L181`
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [body.request-body-cache] 请求体缓存与 JSON 参数合并过滤器；evidence: `xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L20-L21`、`xhy-common/src/main/java/com/shy/common/config/RequestBodyFilter.java#L19-L80`、`xhy-common/src/main/java/com/shy/common/util/CachedJsonRequestWrapper.java#L28-L173`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| applySetting | body | com.shy.db.bo.MemberApplySetting | True |  |  |
| shId | queryOrForm | java.lang.Integer | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| 3 | binding | 200 | 445 | json | application/json | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| 4 | exception | 200 | 447 | json | application/json | 业务校验/异常抛出（1 处） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - responses[3].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11`、`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L215`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: xhy_global_config

### dbOps（数据库读写操作）
- #1 | kind=write | sqlOp=DML | table=xhy_global_config | operation=globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig,Collections.singletonList("memberFeeArrearsDays")) | branch=L192 if (updateArrearsDays) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L194 | via=dao-method-heuristic
- #2 | kind=write | sqlOp=DML | table=xhy_global_config | operation=globalConfigMapper.updateByPrimaryKeySelective(globalConfig) | branch=L192 else !(updateArrearsDays) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L197 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=com.shy.common.exception.BizException | via=throw | status=200 | branch=L10 if (!expression) | snippet=new BizException(message) | ev=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L11
- #2 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L214 if (days < 0 || days > MEMBER_FEE_ARREARS_DAYS_MAX) | snippet=new ValidateException("允许欠费时长须为 0 到 3650 的整数，留空表示不启用") | ev=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L215

### transactions（事务边界）
（无事务）

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=batchDel | snippet=redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + globalConfig.getId() + ":") | branch=L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != nul...) | evidence=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L203
- ev#2 owner=com.shy.common.util.RedisUtil | method=del | snippet=redisUtil.del(Constants.ARTICLE_NEW_FLAG + globalConfig.getId()) | branch=L205 if (globalConfig.getArticleNewFlag() != null) | evidence=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L206
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=execute | snippet=redisTemplate.execute((RedisCallback<Void>)connection -> { ScanOptions options=ScanOptions.scanOptions().match(prefix + "*").count(1000).bui... | branch=L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != nul...) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112
- ev#4 owner=org.springframework.data.redis.connection.RedisKeyCommands | method=scan | snippet=connection.scan(options) | branch=L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != nul...) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117
- ev#5 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(keys) | branch=L124 if (!keys.isEmpty()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125
- ev#6 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != nul...) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128
- ev#7 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != nul...) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128
- ev#8 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete(key[0]) | branch=L93 if (key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L95
- ev#9 owner=org.springframework.data.redis.core.RedisTemplate | method=delete | snippet=redisTemplate.delete((Collection<String>)CollectionUtils.arrayToList(key)) | branch=L93 else !(key.length == 1) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L97
- ev#10 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L205 if (globalConfig.getArticleNewFlag() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101
- ev#11 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L205 if (globalConfig.getArticleNewFlag() != null) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L101

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 xhy_global_config ← operation=globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig,Collections.singletonList("memberFeeArrearsDays")) callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L194；branch=L192 if (updateArrearsDays)
- 表 xhy_global_config ← operation=globalConfigMapper.updateByPrimaryKeySelective(globalConfig) callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L197；branch=L192 else !(updateArrearsDays)

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 2 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.minaAdmin.controller.MinaAdminMemberApplyConfigController sig=updateApplyConfig(com.shy.db.bo.MemberApplySetting,java.lang.Integer) file=xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyConfigController.java#L35-L40 incomingBranch=None
```java
  35:     @PostMapping("updateApplyConfig")
  36:     @Operation(summary = "编辑入会申请流程")
  37:     public Object updateApplyConfig(@RequestBody MemberApplySetting applySetting,@RequestParam Integer shId){
  38:         userApplyConfigService.updateApplyConfig(shId, applySetting);
  39:         return ResponseUtil.ok();
  40:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.UserApplyConfigServiceImpl sig=updateApplyConfig(java.lang.Integer,com.shy.db.bo.MemberApplySetting) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L388-L396 incomingBranch=None
```java
 388:     @Override
 389:     public void updateApplyConfig(Integer shId, MemberApplySetting applySetting) {
 390:         AssertUtils.check(!(applySetting.isPay() && applySetting.isPayAfterAudit()), "缴纳会费节点互斥，无法全部开启！");
 391:         //如果开了入会缴费，申请职务字段必填
 392:         XhyGlobalConfig globalConfig = new XhyGlobalConfig();
 393:         globalConfig.setId(shId);
 394:         globalConfig.setApplyConfig(JsonUtils.objectToJson(applySetting));
 395:         chamberConfigService.updateGlobalConfig(globalConfig);
 396:     }
```

### [3] role=other depth=2 class=com.shy.common.util.AssertUtils sig=check(boolean,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/AssertUtils.java#L9-L13 incomingBranch=None
```java
   9:     public static void check(boolean expression, String message) {
  10:         if (!expression) {
  11:             throw new BizException(message);
  12:         }
  13:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=updateGlobalConfig(com.shy.db.entity.XhyGlobalConfig) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L185-L208 incomingBranch=None
```java
 185:     @Override
 186:     public void updateGlobalConfig(XhyGlobalConfig globalConfig) {
 187:         boolean updateArrearsDays = Boolean.TRUE.equals(globalConfig.getMemberFeeArrearsDaysSet());
 188:         if (updateArrearsDays) {
 189:             validateMemberFeeArrearsDays(globalConfig.getMemberFeeArrearsDays());
 190:         }
 191:         globalConfig.setUpdateTime(new Date());
 192:         if (updateArrearsDays) {
 193:             // selective 会跳过 null。缴费设置保存时强制写入允许欠费时长，留空也能清空。
 194:             globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig,
 195:                     Collections.singletonList("memberFeeArrearsDays"));
 196:         } else {
 197:             globalConfigMapper.updateByPrimaryKeySelective(globalConfig);
 198:         }
 199: 
 200:         // 修改了入会申请配置的 申请类型 和默认值需要清空缓存
 201:         if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) ||
 202:                 globalConfig.getApplyTypeConfig() != null) {
 203:             redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + globalConfig.getId() + ":");
 204:         }
 205:         if (globalConfig.getArticleNewFlag() != null) {
 206:             redisUtil.del(Constants.ARTICLE_NEW_FLAG + globalConfig.getId());
 207:         }
 208:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.ChamberConfigServiceImpl sig=validateMemberFeeArrearsDays(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L210-L217 incomingBranch=L188 if (updateArrearsDays)
```java
 210:     private void validateMemberFeeArrearsDays(Integer days) {
 211:         if (days == null) {
 212:             return;
 213:         }
 214:         if (days < 0 || days > MEMBER_FEE_ARREARS_DAYS_MAX) {
 215:             throw new ValidateException("允许欠费时长须为 0 到 3650 的整数，留空表示不启用");
 216:         }
 217:     }
```

### [6] role=other depth=3 class=com.shy.common.util.RedisUtil sig=batchDel(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L106-L130 incomingBranch=L201 if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != nul...)
```java
 106:     /**
 107:      * 根据通配符删除key,key自动追加通配符*
 108:      */
 109:     public void batchDel(String prefix) {
 110:         try {
 111:             Set<String> keys = new HashSet<>();
 112:             redisTemplate.execute((RedisCallback<Void>) connection -> {
 113:                 ScanOptions options = ScanOptions.scanOptions()
 114:                         .match(prefix + "*")
 115:                         .count(1000)
 116:                         .build();
 117:                 try (Cursor<byte[]> cursor = connection.scan(options)) {
 118:                     while (cursor.hasNext()) {
 119:                         keys.add(new String(cursor.next()));
 120:                     }
 121:                 }
 122:                 return null;
 123:             });
 124:             if (!keys.isEmpty()) {
 125:                 redisTemplate.delete(keys);
 126:             }
 127:         } finally {
 128:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 129:         }
 130:     }
```

### [7] role=other depth=3 class=com.shy.common.util.RedisUtil sig=del(java.lang.String[]) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L84-L104 incomingBranch=L205 if (globalConfig.getArticleNewFlag() != null)
```java
  84:     /**
  85:      * 删除缓存
  86:      *
  87:      * @param key 可以传一个值 或多个
  88:      */
  89:     @SuppressWarnings("unchecked")
  90:     public void del(String... key) {
  91:         try {
  92:             if (key != null && key.length > 0) {
  93:                 if (key.length == 1) {
  94:                     log.info("删除redis--key:{}", key[0]);
  95:                     redisTemplate.delete(key[0]);
  96:                 } else {
  97:                     redisTemplate.delete((Collection<String>) CollectionUtils.arrayToList(key));
  98:                 }
  99:             }
 100:         } finally {
 101:             RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory());
 102:         }
 103: 
 104:     }
```
