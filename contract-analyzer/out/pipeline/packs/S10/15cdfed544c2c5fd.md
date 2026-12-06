# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::15cdfed544c2c5fd`
- routeId: `15cdfed544c2c5fd`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/admin/api/resetTemplateMsg`
- resolvedPath: `/admin/api/resetTemplateMsg`
- controller: `AdminWxMpController`
- handlerSignature: `com.shy.admin.controller.AdminWxMpController#resetTemplateMsg(java.lang.String)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java`
- handlerSummary: 
- authLevel: `public_ignore_path`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
- keyCrosscutting:
  - [auth.ignore-path] 安全链白名单（完全跳过认证与主体校验）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L291`
  - [param.blank-non-string-null] 非 String 类型 @RequestParam 空白串转 null 解析器；evidence: `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54`、`xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L37-L113`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| appId | query | java.lang.String | True |  |  |

## responses（已知返回/异常映射分支）
| # | trigger | httpStatus | businessCode | bodyKind | mediaType | description |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | return | 200 | 0 | json | application/json |  |
| 2 | binding | 200 | 443 | json | application/json | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
证据：
  - responses[1].evidence: `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`
  - responses[2].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`、`xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: （空）
- tablesWritten: （空）

### dbOps（数据库读写操作）
（无数据库操作）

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
- 0, 443

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminWxMpController sig=resetTemplateMsg(java.lang.String) file=xhy-api/src/main/java/com/shy/admin/controller/AdminWxMpController.java#L173-L179 incomingBranch=None
```java
 173:     @GetMapping("resetTemplateMsg")
 174:     public Object resetTemplateMsg(@RequestParam String appId) {
 175:         WxMpService mpService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId);
 176:         openFansService.setIndustry(mpService);
 177:         openFansService.addTemplate(mpService);
 178:         return ResponseUtil.ok();
 179:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.WxOpenFansServiceImpl sig=setIndustry(me.chanjar.weixin.mp.api.WxMpService) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L160-L170 incomingBranch=None
```java
 160:     @Override
 161:     public void setIndustry(WxMpService wxMpService) {
 162:         WxMpTemplateIndustry industry = new WxMpTemplateIndustry();
 163:         industry.setPrimaryIndustry(WxMpTemplateIndustryEnum.PUBLIC_WORKS_NONPROFIT);
 164:         industry.setSecondIndustry(WxMpTemplateIndustryEnum.INTERMEDIARY_SERVICES);
 165:         try {
 166:             wxMpService.getTemplateMsgService().setIndustry(industry);
 167:         } catch (WxErrorException e) {
 168:             logger.error("设置公众号行业失败！", e);
 169:         }
 170:     }
```

### [3] role=service depth=1 class=com.shy.db.service.impl.WxOpenFansServiceImpl sig=addTemplate(me.chanjar.weixin.mp.api.WxMpService) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L181-L201 incomingBranch=None
```java
 181:     @Override
 182:     public void addTemplate(WxMpService wxMpService) {
 183:         try {
 184:             List<WxMpTemplate> privateTemplate = getPrivateTemplate(wxMpService);
 185:             List<String> existTmp;
 186:             if (privateTemplate == null) {
 187:                 existTmp = new ArrayList<>();
 188:             } else {
 189:                 existTmp = privateTemplate.stream().map(WxMpTemplate::getTitle).collect(Collectors.toList());
 190:             }
 191:             for (WxMpTemplateShortIdEnum wxMpTemplateShortIdEnum : WxMpTemplateShortIdEnum.values()) {
 192:                 if (!existTmp.contains(wxMpTemplateShortIdEnum.getTitle())) {
 193:                     String template = wxMpService.getTemplateMsgService()
 194:                             .addTemplate(wxMpTemplateShortIdEnum.getShortId());
 195:                     logger.info("===========add_template result:{}", template);
 196:                 }
 197:             }
 198:         } catch (WxErrorException e) {
 199:             logger.error(e.getMessage(), e);
 200:         }
 201:     }
```

### [4] role=service depth=2 class=com.shy.db.service.impl.WxOpenFansServiceImpl sig=getPrivateTemplate(me.chanjar.weixin.mp.api.WxMpService) file=xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WxOpenFansServiceImpl.java#L172-L179 incomingBranch=None
```java
 172:     public List<WxMpTemplate> getPrivateTemplate(WxMpService wxMpService) {
 173:         try {
 174:             return wxMpService.getTemplateMsgService().getAllPrivateTemplate();
 175:         } catch (WxErrorException e) {
 176:             logger.error(e.getMessage(), e);
 177:         }
 178:         return Lists.newArrayList();
 179:     }
```
