# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::5b5854eab2cf3ccb`
- routeId: `5b5854eab2cf3ccb`
- service: `xhy-api`
- complexity: `SIMPLE_CRUD`
- methods: GET
- declaredPath: `/admin/cert/certListWithPageImg`
- resolvedPath: `/admin/cert/certListWithPageImg`
- controller: `AdminCertController`
- handlerSignature: `com.shy.admin.controller.AdminCertController#certListWithPageImg(java.lang.Integer,java.lang.Integer)`
- handlerFile: `xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java`
- handlerSummary: 获取有底板的证书列表，用于批量出证
- authLevel: `admin_required`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.principal-type-admin] 管理端主体类型校验（/admin、/minaAdmin）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L92`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [param.request-sh-id] @RequestShId 当前登录租户 ID 注入；evidence: `xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L23`、`xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L14-L25`、`xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L17-L39`、`xhy-common/src/main/java/com/shy/common/annotation/RequestShId.java#L18-L30`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| shId | context | java.lang.Integer | False |  | tenant.shId |
| type | query | java.lang.Integer | False |  |  |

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
- tablesRead: zp_cert, zp_cert_page
- tablesWritten: （空）

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_cert_page | operation=certPageMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L856 | via=SelectByExampleMapper.selectByExample
- #2 | kind=read | sqlOp=SELECT | table=zp_cert | operation=certMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L124 | via=SelectByExampleMapper.selectByExample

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

### [1] role=controller depth=0 class=com.shy.admin.controller.AdminCertController sig=certListWithPageImg(java.lang.Integer,java.lang.Integer) file=xhy-api/src/main/java/com/shy/admin/controller/AdminCertController.java#L88-L93 incomingBranch=None
```java
  88:     @GetMapping("certListWithPageImg")
  89:     @Operation(summary = "获取有底板的证书列表，用于批量出证")
  90:     public Object certListWithPageImg(@RequestShId Integer shId, Integer type) {
  91:         List<ZpCert> certs = certService.getCertWithPageImg(shId, type);
  92:         return ResponseUtil.ok(certs);
  93:     }
```

### [2] role=service depth=1 class=com.shy.db.service.impl.CertServiceImpl sig=getCertWithPageImg(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L64-L73 incomingBranch=None
```java
  64:     /**
  65:      * 获取可批量生成证书的证书
  66:      *
  67:      * @param shId 商会id
  68:      * @param type 证书类型
  69:      */
  70:     @Override
  71:     public List<ZpCert> getCertWithPageImg(Integer shId, Integer type) {
  72:         return certTemplateService.getCertWithPageImg(shId, type);
  73:     }
```

### [3] role=service depth=2 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertWithPageImg(java.lang.Integer,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L127-L142 incomingBranch=None
```java
 127:     @Override
 128:     public List<ZpCert> getCertWithPageImg(Integer shId, Integer type) {
 129:         List<ZpCert> certList = getCertByShId(shId, type, null);
 130:         if (certList.isEmpty()) {
 131:             return null;
 132:         }
 133:         List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
 134:         List<ZpCertPage> pages = getCertPages(certIds, shId);
 135:         if (pages.isEmpty()) {
 136:             return null;
 137:         }
 138:         List<Integer> certIdsWithPageImg = pages.stream()
 139:                 .filter(e -> e.getSortOrder() == 1 && StringUtils.isNotBlank(e.getTemplateUrl()))
 140:                 .map(ZpCertPage::getCertId).collect(Collectors.toList());
 141:         return certList.stream().filter(e -> certIdsWithPageImg.contains(e.getId())).collect(Collectors.toList());
 142:     }
```

### [4] role=service depth=3 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertByShId(java.lang.Integer,java.lang.Integer,java.lang.String) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L105-L108 incomingBranch=None
```java
 105:     @Override
 106:     public List<ZpCert> getCertByShId(Integer shId, Integer type, String keyword) {
 107:         return certList(shId, type, keyword, null);
 108:     }
```

### [5] role=service depth=3 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=getCertPages(java.util.List,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L853-L857 incomingBranch=None
```java
 853:     private List<ZpCertPage> getCertPages(List<Integer> certIds, Integer shId) {
 854:         ZPExample example = new ZPExample(ZpCertPage.class);
 855:         example.and().andIn("certId", certIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
 856:         return certPageMapper.selectByExample(example);
 857:     }
```

### [6] role=service depth=4 class=com.shy.db.service.impl.CertTemplateServiceImpl sig=certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer) file=xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L110-L125 incomingBranch=None
```java
 110:     @Override
 111:     public List<ZpCert> certList(Integer shId, Integer type, String keyword, Integer classificationId) {
 112:         ZPExample example = new ZPExample(ZpCert.class);
 113:         Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
 114:         if (type != null) {
 115:             criteria.andEqualTo("type", type);
 116:         }
 117:         if (StringUtils.isNotBlank(keyword)) {
 118:             criteria.andLike("certName", "%" + keyword + "%");
 119:         }
 120:         if (classificationId != null) {
 121:             criteria.andEqualTo("classificationId", classificationId);
 122:         }
 123:         example.setOrderByClause("create_time desc");
 124:         return certMapper.selectByExample(example);
 125:     }
```
