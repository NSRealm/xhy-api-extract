# 接口上下文包（bundleSchema llm-behavior-bundle/0.2）

- handlerKey: `xhy-api::2efcdbd6495be7b7`
- routeId: `2efcdbd6495be7b7`
- service: `xhy-api`
- complexity: `COMPLEX`
- methods: GET
- declaredPath: `/${minaCp.name}/wx/supplyDemand/detail/{id}`
- resolvedPath: `/mina/wx/supplyDemand/detail/{id}`
- controller: `WxSupplyDemandController`
- handlerSignature: `com.shy.wx.controller.WxSupplyDemandController#detail(java.lang.Long)`
- handlerFile: `xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java`
- handlerSummary: 供求详情
- authLevel: `mina_bearer_or_legacy`
- authEvidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`、`xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
- keyCrosscutting:
  - [tenant.dev-inner-access-auth] 开发环境内网直连免登并按 shId 注入租户身份；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L89`、`xhy-common/src/main/java/com/shy/common/auth/filter/InnerAccessAuthFilter.java#L28-L96`、`xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-L103`、`xhy-common/src/main/java/com/shy/common/enums/Constants.java#L146`
  - [auth.bearer-token] Bearer 令牌认证（Redis 会话）；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95`
  - [auth.mina-anonymous] 会员端 /mina/** 匿名准入；evidence: `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L85`
  - [sign.request-signature] 请求签名校验与防重放；evidence: `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46`、`xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L29-L512`、`xhy-common/src/main/java/com/shy/common/prop/RequestSignProperties.java#L16-L86`、`xhy-common/src/main/java/com/shy/common/util/MinaReleaseVersionUtil.java#L20-L102`
  - [mybatis.slow-sql-log] MyBatis 慢 SQL 监控日志（>1000ms）；evidence: `xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L29-L36`、`xhy-common/src/main/java/com/shy/common/mybatis/config/MybatisConfig.java#L21-L44`、`xhy-common/src/main/java/com/shy/common/mybatis/aspect/SlowSqlInterceptor.java#L31-L118`

## requestParams
| wireName | in | javaType | clientRequired | defaultValue | contextKey |
| --- | --- | --- | --- | --- | --- |
| id | path | java.lang.Long | True |  |  |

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
  - responses[4].evidence: `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`、`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`、`xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L80`

## staticFacts（硬约束事实，不得裁剪）
- tablesRead: xhy_classification, xhy_member, xhy_member_offer, xhy_member_user, xhy_user, zp_chamber, zp_chamber_branch, zp_job, zp_supply_demand, zp_supply_demand_tag
- tablesWritten: zp_supply_demand

### dbOps（数据库读写操作）
- #1 | kind=read | sqlOp=SELECT | table=zp_supply_demand | operation=supplyDemandMapper.selectByPrimaryKey(id) | callSite=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L78 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #2 | kind=write | sqlOp=DML | table=zp_supply_demand | operation=supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand) | callSite=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L173 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #3 | kind=write | sqlOp=DML | table=zp_supply_demand | operation=supplyDemandMapper.updateByPrimaryKeySelective(update) | callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L229 | via=UpdateByPrimaryKeySelectiveMapper.updateByPrimaryKeySelective
- #4 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=demandTagMapper.getBySupplyDemandIdWithTagName(shId,supplyDemandId) | branch=L93 if (needCustomerSetting) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L58 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/ZpSupplyDemandTagMapper.xml#L28-40
- #5 | kind=read | sqlOp=SELECT | table=zp_supply_demand_tag | operation=demandTagMapper.getBySupplyDemandIdWithTagName(shId,supplyDemandId) | branch=L93 if (needCustomerSetting) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L58 | xmlEvidence=xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/ZpSupplyDemandTagMapper.xml#L28-40
- #6 | kind=read | sqlOp=SELECT | table=xhy_classification | operation=classificationMapper.selectByExample(example) | branch=L93 if (needCustomerSetting) | callSite=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L448 | via=SelectByExampleMapper.selectByExample
- #7 | kind=read | sqlOp=SELECT | table=zp_chamber | operation=tkChamberMapper.selectByPrimaryKey(shId) | callSite=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #8 | kind=read | sqlOp=SELECT | table=xhy_user | operation=userMapper.selectByPrimaryKey(userId) | callSite=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46 | via=SelectByPrimaryKeyMapper.selectByPrimaryKey
- #9 | kind=read | sqlOp=SELECT | table=xhy_member_user | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #10 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberUserMapper.getMemberInfoByUserId(userId) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127 | xmlEvidence=xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28
- #11 | kind=read | sqlOp=SELECT | table=xhy_member_offer | operation=memberOfferMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37 | via=SelectByExampleMapper.selectByExample
- #12 | kind=read | sqlOp=SELECT | table=xhy_member | operation=memberMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131 | via=SelectByExampleMapper.selectByExample
- #13 | kind=read | sqlOp=SELECT | table=zp_chamber_branch | operation=chamberBranchMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332 | via=SelectByExampleMapper.selectByExample
- #14 | kind=read | sqlOp=SELECT | table=zp_job | operation=jobMapper.selectByExample(example) | callSite=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848 | via=SelectByExampleMapper.selectByExample

### outboundFeign（跨服务 Feign 调用）
（无跨服务 Feign 调用）

### businessThrows（业务异常/错误分支）
- #1 | type=cn.hutool.core.exceptions.ValidateException | via=throw | code=447 | status=200 | branch=L79 if (supplyDemand == null || supplyDemand.getDeleted() || !supplyDemand.getOnline()) | snippet=new ValidateException("供求已下线!") | ev=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L80

### transactions（事务边界）
- tx#1 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.wx.service.WxSupplyDemandService | method=findById(java.lang.Long,boolean) | evidence=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L76
- tx#2 annotation=DataSource | src=@DataSource(DataSourceType.WRITE) | classFqn=com.shy.db.service.impl.SupplyDemandServiceImpl | method=generateQrCode(com.shy.db.entity.ZpSupplyDemand) | evidence=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L209

### eventsAndInfra（事件/基础设施副作用）
- ev#1 owner=com.shy.common.util.RedisUtil | method=get | snippet=redisUtil.get(Constants.MINA_TOKEN + appId) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52
- ev#2 owner=com.shy.common.util.RedisUtil | method=set | snippet=redisUtil.set(Constants.MINA_TOKEN + appId,token,7000) | evidence=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78
- ev#3 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142
- ev#4 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#5 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144
- ev#6 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 if (time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L187
- ev#7 owner=com.shy.common.util.RedisUtil | method=set | snippet=set(key,value) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L189
- ev#8 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#9 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L196
- ev#10 owner=org.springframework.data.redis.core.RedisTemplate | method=opsForValue | snippet=redisTemplate.opsForValue() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L165
- ev#11 owner=org.springframework.data.redis.core.RedisConnectionUtils | method=unbindConnection | snippet=RedisConnectionUtils.unbindConnection(redisTemplate.getConnectionFactory()) | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171
- ev#12 owner=org.springframework.data.redis.core.RedisAccessor | method=getConnectionFactory | snippet=redisTemplate.getConnectionFactory() | branch=L186 else !(time > 0) | evidence=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L171

### diagnostics
- kind=SLICE_TRUNCATED | severity=info | kept=24 | total=34 | reason=LLM 源码切片仅保留前 24/34 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

## 必须满足的校验清单（核验器硬红线）

### A. sideEffects 必须覆盖的写库表（每张表各写一条 kind="db_write" 条目，target/detail 原样含完整表名）
- 表 zp_supply_demand ← operation=supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand) callSite=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L173
- 表 zp_supply_demand ← operation=supplyDemandMapper.updateByPrimaryKeySelective(update) callSite=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L229

### B. sideEffects 必须覆盖的 Feign 调用（每条各写一条 kind="outbound_feign" 条目，target 含 `客户端短名.方法名 (/完整路径)`）
- （无 Feign，无需 outbound_feign 条目）

### C. 条件锚点（重要）
- 本接口共 3 条写库/Feign 调用带非空 branch（见上方 branch= 字段）。
- 涉及这些调用的 step.condition 必须原样写“仅在 <branch原文> 时触发”，禁止写成“无条件/始终/总是/无前置条件”。
- 无 branch 的前置校验步骤可写“无条件（前置校验通过后执行）”。

### D. 已知业务错误码
- 0, 443, 445, 447

## 源码切片（带行号，最多累计约 12000 字符代码）

### [1] role=controller depth=0 class=com.shy.wx.controller.WxSupplyDemandController sig=detail(java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/controller/WxSupplyDemandController.java#L45-L53 incomingBranch=None
```java
  45:     @GetMapping("detail/{id}")
  46:     @Operation(summary="供求详情",parameters = {
  47:             @Parameter(name = "id", description = "供求id")
  48:     })
  49:     public Object detail(@PathVariable Long id) {
  50:         ZpSupplyDemand supplyDemand = wxSupplyDemandService.findById(id, true);
  51:         supplyDemand.setPhone(null);
  52:         return ResponseUtil.ok(supplyDemand);
  53:     }
```

### [2] role=service depth=1 class=com.shy.wx.service.WxSupplyDemandService sig=findById(java.lang.Long,boolean) file=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L76-L117 incomingBranch=None
```java
  76:     @DataSource(DataSourceType.WRITE)
  77:     public ZpSupplyDemand findById(Long id, boolean needCustomerSetting) {
  78:         ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByPrimaryKey(id);
  79:         if (supplyDemand == null || supplyDemand.getDeleted() || !supplyDemand.getOnline()) {
  80:             throw new ValidateException("供求已下线!");
  81:         }
  82: 
  83:         supplyDemand.setViewCount(supplyDemand.getViewCount() + 1);
  84:         if (supplyDemand.getViewDisplay() == null || supplyDemand.getViewDisplay() < 0) {
  85:             supplyDemand.setViewDisplay(supplyDemand.getViewCount());
  86:         }
  87:         // 检测是否存在分享二维码，不存在则生成
  88:         generateQrCode(supplyDemand);
  89: 
  90:         supplyDemand.setViewDisplay(supplyDemand.getViewDisplay() + 1);
  91:         updateById(supplyDemand);
  92: 
  93:         if (needCustomerSetting) {
  94:             String btnText = null;
  95:             String unfoldText = null;
  96:             try {
  97:                 List<XhyClassification> text = getText(supplyDemand.getShId(), id);
  98:                 if (text != null && text.size() != 0) {
  99:                     List<String> btnTexts = text.stream().map(XhyClassification::getBtnText).filter(CommonUtil::isNotBlank).collect(Collectors.toList());
 100:                     List<String> unfoldTexts = text.stream().map(XhyClassification::getUnfoldText).filter(CommonUtil::isNotBlank).collect(Collectors.toList());
 101:                     if (btnTexts.size() > 0) {
 102:                         btnText = btnTexts.get(0);
 103:                     }
 104:                     if (unfoldTexts.size() > 0) {
 105:                         unfoldText = unfoldTexts.get(0);
 106:                     }
 107:                 }
 108:                 supplyDemand.setBtnText(btnText);
 109:                 supplyDemand.setUnfoldText(unfoldText);
 110:             } catch (Exception ignored) {
 111:             }
 112:         }
 113:         //给发布人设置会员类型
 114:         setMemberType(supplyDemand);
 115: 
 116:         return supplyDemand;
 117:     }
```

### [3] role=service depth=2 class=com.shy.wx.service.WxSupplyDemandService sig=generateQrCode(com.shy.db.entity.ZpSupplyDemand) file=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L226-L231 incomingBranch=None
```java
 226:     /**
 227:      * 生成供求分享二维码
 228:      */
 229:     public void generateQrCode(ZpSupplyDemand supplyDemand) {
 230:         supplyDemandService.generateQrCode(supplyDemand);
 231:     }
```

### [4] role=service depth=2 class=com.shy.wx.service.WxSupplyDemandService sig=updateById(com.shy.db.entity.ZpSupplyDemand) file=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L172-L174 incomingBranch=None
```java
 172:     public void updateById(ZpSupplyDemand supplyDemand) {
 173:         supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand);
 174:     }
```

### [5] role=service depth=2 class=com.shy.wx.service.WxSupplyDemandService sig=getText(java.lang.Integer,java.lang.Long) file=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L208-L224 incomingBranch=L93 if (needCustomerSetting)
```java
 208:     /**
 209:      * 根据商会id  和供需id 获取标签分类的 btnText和unfoldText等信息
 210:      *
 211:      * @param shId 商会id
 212:      * @param id   供需id
 213:      * @return btnText
 214:      */
 215:     public List<XhyClassification> getText(Integer shId, Long id) {
 216:         // 获取分类记录
 217:         List<ZpSupplyDemandTag> supplyDemandTags = supplyDemandTagService.getBySupplyDemandId(shId, id);
 218:         if (supplyDemandTags.size() == 0) {
 219:             return null;
 220:         }
 221:         List<Integer> tagIds = supplyDemandTags.stream().map(ZpSupplyDemandTag::getSupplyTagId).collect(Collectors.toList());
 222:         // 获取分类记录对应的标签记录（迁移后从 xhy_classification 取）
 223:         return classificationService.getByIds(shId, tagIds);
 224:     }
```

### [6] role=service depth=2 class=com.shy.wx.service.WxSupplyDemandService sig=setMemberType(com.shy.db.entity.ZpSupplyDemand) file=xhy-api/src/main/java/com/shy/wx/service/WxSupplyDemandService.java#L119-L135 incomingBranch=None
```java
 119:     /**
 120:      * 给发布人设置会员类型
 121:      *
 122:      * @param supplyDemand 供求
 123:      */
 124:     public void setMemberType(ZpSupplyDemand supplyDemand) {
 125:         Long userId = supplyDemand.getUserId();
 126:         if (userId == null) {
 127:             return;
 128:         }
 129: 
 130:         XhyUser memberUser = MemberUserService.getByIdWithMemberInfo(userId);
 131:         if (memberUser != null && memberUser.getMemberId() != null && memberUser.getMemberId() > 0) {
 132:             XhyMember member = memberUser.getMemberInfos().get(0);
 133:             supplyDemand.setMemberType(member.getMemberType());
 134:         }
 135:     }
```

### [7] role=service depth=3 class=com.shy.db.service.impl.SupplyDemandServiceImpl sig=generateQrCode(com.shy.db.entity.ZpSupplyDemand) file=xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SupplyDemandServiceImpl.java#L208-L230 incomingBranch=None
```java
 208:     @Override
 209:     @DataSource(DataSourceType.WRITE)
 210:     public void generateQrCode(ZpSupplyDemand supplyDemand) {
 211:         if (supplyDemand == null || supplyDemand.getId() == null || supplyDemand.getShId() == null) {
 212:             return;
 213:         }
 214:         if (CommonUtil.isNotBlank(supplyDemand.getQrCode())) {
 215:             return;
 216:         }
 217: 
 218:         String path = "package-supplydemand/pages/detail/detail";
 219:         ChamberBo chamber = chamberReadSpi.getById(supplyDemand.getShId());
 220:         String code = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path,
 221:                 chamber.getId(), supplyDemand.getId().toString(), false);
 222:         supplyDemand.setQrCode(code);
 223:         supplyDemand.setUpdateTime(new Date());
 224: 
 225:         ZpSupplyDemand update = new ZpSupplyDemand();
 226:         update.setId(supplyDemand.getId());
 227:         update.setQrCode(code);
 228:         update.setUpdateTime(supplyDemand.getUpdateTime());
 229:         supplyDemandMapper.updateByPrimaryKeySelective(update);
 230:     }
```

### [8] role=service depth=3 class=com.shy.db.service.impl.SupplyDemandTagServiceImpl sig=getBySupplyDemandId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/SupplyDemandTagServiceImpl.java#L49-L59 incomingBranch=L93 if (needCustomerSetting)
```java
  49:     /**
  50:      * 根据商会id 和 供需id 获取供需分类表的记录
  51:      *
  52:      * @param shId 商会id
  53:      * @param supplyDemandId   供需 id
  54:      * @return 供需分类表的记录
  55:      */
  56:     @Override
  57:     public List<ZpSupplyDemandTag> getBySupplyDemandId(Integer shId, Long supplyDemandId) {
  58:         return demandTagMapper.getBySupplyDemandIdWithTagName(shId, supplyDemandId);
  59:     }
```

### [9] role=service depth=3 class=com.shy.db.service.impl.ClassificationServiceImpl sig=getByIds(java.lang.Integer,java.util.List) file=xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L440-L449 incomingBranch=L93 if (needCustomerSetting)
```java
 440:     @Override
 441:     public List<XhyClassification> getByIds(Integer shId, List<Integer> ids) {
 442:         if (ids.isEmpty()) {
 443:             return new ArrayList<>(0);
 444:         }
 445:         ZPExample example = new ZPExample(XhyClassification.class);
 446:         example.or().andEqualTo("shId", shId).andIn("id", ids)
 447:                 .andEqualTo("deleted", 0);
 448:         return classificationMapper.selectByExample(example);
 449:     }
```

### [10] role=service depth=3 class=com.shy.db.service.impl.MemberUserServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136 incomingBranch=None
```java
 132:     @Override
 133:     public XhyUser getByIdWithMemberInfo(Long userId) {
 134:         // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
 135:         return memberUserQueryService.getByIdWithMemberInfo(userId);
 136:     }
```

### [11] role=service depth=4 class=com.shy.db.chamber.spi.ChamberReadSpiImpl sig=getById(java.lang.Integer) file=xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L23-L35 incomingBranch=None
```java
  23:     @Override
  24:     public ChamberBo getById(Integer shId) {
  25:         if (shId == null) {
  26:             return null;
  27:         }
  28:         TkChamber chamber = tkChamberMapper.selectByPrimaryKey(shId);
  29:         if (chamber == null) {
  30:             return null;
  31:         }
  32:         ChamberBo bo = new ChamberBo();
  33:         BeanUtils.copyProperties(chamber, bo);
  34:         return bo;
  35:     }
```

### [12] role=component depth=4 class=com.shy.common.util.WxQrCodeUtil sig=getWxaCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,boolean) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L202-L216 incomingBranch=None
```java
 202:     /**
 203:      * 获取不限制的小程序码
 204:      * @param isHyaLine 是否透明
 205:      * @param scene 最大32个可见字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~，其它字符请自行编码为合法字符
 206:      * @return
 207:      */
 208:     public String getWxaCodeUnLimit(String appId, String appKey, String path, Integer shId, String scene,boolean isHyaLine) {
 209:         String accessToken = getAccessToken(appId, appKey);
 210:         if (StringUtils.isBlank(accessToken)) {
 211:             return "";
 212:         }
 213: 
 214:         byte[] bytes = getQrCodeUnLimit(scene, accessToken, path, isHyaLine);
 215:         return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
 216:     }
```

### [13] role=service depth=4 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getByIdWithMemberInfo(java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50 incomingBranch=None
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

### [14] role=component depth=5 class=com.shy.common.util.WxQrCodeUtil sig=getAccessToken(java.lang.String,java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L47-L81 incomingBranch=None
```java
  47:     public String getAccessToken(String appId, String appKey) {
  48:         if (StringUtils.isBlank(appId)) {
  49:             return "";
  50:         }
  51:         //缓存
  52:         Object cache = redisUtil.get(Constants.MINA_TOKEN + appId);
  53:         if (cache != null) {
  54:             return cache.toString();
  55:         }
  56: 
  57:         String requestUrl = "https://api.weixin.qq.com/cgi-bin/stable_token";
  58:         HashMap<String, String> body = new HashMap<>(4);
  59:         body.put("appid", appId);
  60:         body.put("grant_type", "client_credential");
  61:         body.put("secret", appKey);
  62: 
  63:         HttpEntity<Map<String, String>> entity = new HttpEntity<>(body);
  64: 
  65:         ResponseEntity<JSONObject> responseEntity = restTemplate.postForEntity(requestUrl, entity, JSONObject.class);
  66:         JSONObject result = responseEntity.getBody();
  67:         if (result == null) {
  68:             log.error("获取小程序令牌失败，appId：{},result:{}", appId, responseEntity.getStatusCodeValue());
  69:             return "";
  70:         }
  71:         String token = result.getString(ACCESS_TOKEN);
  72: 
  73:         if (StringUtils.isBlank(token)) {
  74:             log.error("获取小程序令牌失败，appId：{},result:{}", appId, result);
  75:             return "";
  76:         }
  77:         //缓存
  78:         redisUtil.set(Constants.MINA_TOKEN + appId, token, 7000);
  79: 
  80:         return token;
  81:     }
```

### [15] role=component depth=5 class=com.shy.common.util.WxQrCodeUtil sig=getQrCodeUnLimit(java.lang.String,java.lang.String,java.lang.String,boolean) file=xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L142-L183 incomingBranch=None
```java
 142:     /**
 143:      * 获取小程序码，适用于需要的码数量极多的业务场景。通过该接口生成的小程序码，永久有效，数量暂无限制
 144:      * @param sceneStr 最大32个可见字符，只支持数字，大小写英文以及部分特殊字符：!#$&'()*+,/:;=?@-._~，
 145:      *                 其它字符请自行编码为合法字符（因不支持%，中文无法使用 urlencode 处理，请使用其他编码方式）
 146:      *
 147:      * @param pageUrl 页面 page，例如 pages/index/index，根路径前不要填加 /，不能携带参数（参数请放在scene字段里），
 148:      *                如果不填写这个字段，默认跳主页面
 149:      *
 150:      * @param isHyaLine 是否需要透明底色，为 true 时，生成透明底色的小程序
 151:      *
 152:      * @return
 153:      */
 154:     public byte[] getQrCodeUnLimit(String sceneStr, String accessToken, String pageUrl,boolean isHyaLine) {
 155:         String requestUrl = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=" + accessToken;
 156:         HttpHeaders headers = new HttpHeaders();
 157:         headers.setContentType(Constants.APPLICATION_JSON_UTF8);
 158: 
 159:         ObjectMapper mapper = new ObjectMapper();
 160:         Map<String, Object> params = new HashMap<>(8);
 161:         //必传且不能为空 长度不超过32个字符
 162:         params.put("scene", sceneStr);
 163:         if (StringUtils.isBlank(sceneStr)) {
 164:             params.put("scene", "-");
 165:         }
 166:         params.put("page", pageUrl);
 167:         params.put("width", 1280);
 168:         // 未配置 env_version 时交给微信默认（线上版），不能把 null 传给微信
 169:         if (StringUtils.isNotBlank(envVersion)) {
 170:             params.put("env_version", envVersion);
 171:         }
 172:         params.put("check_path", false);
 173:         params.put("auto_color", false);
 174:         params.put("is_hyaline", isHyaLine);
 175:         String value = "";
 176:         try {
 177:             value = mapper.writeValueAsString(params);
 178:         } catch (Exception e) {
 179:             log.error("getQrCode throw ex:", e);
 180:         }
 181:         HttpEntity<String> requestEntity = new HttpEntity<>(value, headers);
 182:         return restTemplate.postForEntity(requestUrl, requestEntity, byte[].class).getBody();
 183:     }
```

### [16] role=component depth=5 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.Integer,com.shy.common.enums.CosFilePathEnum,com.shy.common.enums.FileSuffixEnum) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L1112-L1121 incomingBranch=None
```java
1112:     /**
1113:      * 上传文件，后缀为枚举
1114:      * @param bytes 字节数组
1115:      * @param filePath 文件夹路径
1116:      * @return cos地址
1117:      */
1118:     public String uploadFile(byte[] bytes, Integer shId, CosFilePathEnum filePath, FileSuffixEnum suffix) {
1119:         String fileName = "shy/" + shId + filePath.getPath() + UUIDGen.getUUID() + "." + suffix.getSuffix();
1120:         return uploadFile(bytes, fileName);
1121:     }
```

### [17] role=service depth=5 class=com.shy.db.service.impl.UserQueryServiceImpl sig=getById(java.lang.Long) file=xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [18] role=service depth=5 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=setMemberInfos(com.shy.db.entity.XhyUser) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [19] role=other depth=6 class=com.shy.common.util.RedisUtil sig=get(java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [20] role=other depth=6 class=com.shy.common.util.RedisUtil sig=set(java.lang.String,java.lang.Object,long) file=xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L176-L198 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [21] role=other depth=6 class=com.shy.common.util.UUIDGen sig=getUUID() file=xhy-common/src/main/java/com/shy/common/util/UUIDGen.java#L16-L18 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [22] role=component depth=6 class=com.shy.common.util.COSClientUtils sig=uploadFile(byte[],java.lang.String) file=xhy-common/src/main/java/com/shy/common/util/COSClientUtils.java#L273-L296 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [23] role=service depth=6 class=com.shy.db.service.impl.MemberUserQueryServiceImpl sig=getMemberInfoByUserId(java.lang.Long,java.lang.Integer) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）

### [24] role=component depth=6 class=com.shy.db.service.support.MemberOfferQuerySupport sig=getByUserId(java.lang.Integer,java.lang.Long) file=xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38 incomingBranch=None
（源码已按预算截断，仅保留元数据；请依据上方静态事实与已展示切片推断，无法确定处写入 uncertainties）
