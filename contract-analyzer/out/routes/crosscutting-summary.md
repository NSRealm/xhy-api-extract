# 横切规则套用统计报告

- 规则总数：**43** 条；覆盖路由总数：**4186** 条

## 一、鉴权与访问边界分布（全量 4,186 条路由）

| 访问级别 | 路由数 | 说明 |
| --- | ---: | --- |
| 白名单免认证 (`auth.ignore-path`) | 577 | 完全跳过 Spring Security 链（含 `/server/**` 内部接口、回调、登录、`/pcWeb/**`、`/open/**` 等） |
| 游客只读 (`/mina/**` + `isPublicReadOnly`) | 11 | 朋友圈单页等匿名可达且免签 |
| 会员端令牌 (`auth.mina-anonymous`) | 789 | 需 Bearer Token（线上版本 < 5.8 老租户兼容匿名） |
| 普通 Bearer 令牌 (`auth.bearer-token`) | 398 | 需有效 Redis 会话令牌（如 `/mms/**` 等） |
| 管理员主体 (`auth.principal-type-admin`) | 2190 | 需 ADMIN 令牌或 isAdmin ≥ 1（`/admin/**`、`/minaAdmin/**`） |
| 超管主体 (`auth.principal-type-superadmin`) | 221 | 需 isAdmin ≥ 2（`/superAdmin/**`） |
| 未归类 | 0 | 应为 0 |

## 二、全部横切规则命中统计

| 规则 ID | 分类 | 标题 | 生效服务 | 命中路由数 | 来源文件 |
| --- | --- | --- | --- | ---: | --- |
| `auth.ignore-path` | authentication | 安全链白名单（完全跳过认证与主体校验） | all | 577 | `auth.yaml` |
| `filter.console-version-auto-refresh` | other | 管理端控制台版本检测与自动刷新过滤器 | xhy-api | 1731 | `sign-ratelimit.yaml` |
| `ratelimit.global-ip-uri` | rateLimit | 全局 IP+URI 频控与官网关闭开关过滤器 | all | 775 | `sign-ratelimit.yaml` |
| `tenant.dev-inner-access-auth` | authentication | 开发环境内网直连免登并按 shId 注入租户身份 | all | 3609 | `tenant-injection.yaml` |
| `auth.bearer-token` | authentication | Bearer 令牌认证（Redis 会话） | all | 3609 | `auth.yaml` |
| `auth.principal-type-admin` | authorization | 管理端主体类型校验（/admin、/minaAdmin） | all | 2190 | `auth.yaml` |
| `auth.principal-type-superadmin` | authorization | 超管端主体类型校验（/superAdmin） | all | 221 | `auth.yaml` |
| `auth.public-read-only` | authentication | 游客只读接口（匿名可达且免签） | all | 11 | `auth.yaml` |
| `auth.mina-anonymous` | authentication | 会员端 /mina/** 匿名准入 | all | 800 | `auth.yaml` |
| `body.request-body-cache` | bodyRewrite | 请求体缓存与 JSON 参数合并过滤器 | all | 1927 | `sign-ratelimit.yaml` |
| `masking.desensitization-data` | dataMasking | 响应数据脱敏拦截器与 Jackson 字段脱敏 | xhy-api,xhy-declare-service,xhy-es,xhy-info-service,xhy-open-api | 103 | `sign-ratelimit.yaml` |
| `sign.request-signature` | signature | 请求签名校验与防重放 | xhy-api,xhy-declare-service,xhy-es,xhy-info-service | 3449 | `sign-ratelimit.yaml` |
| `tenant.sh-id-param-match` | tenant | 看板与数据空间请求参数 shId 与令牌租户一致性校验 | xhy-api | 13 | `tenant-injection.yaml` |
| `param.blank-non-string-null` | paramInjection | 非 String 类型 @RequestParam 空白串转 null 解析器 | all | 2923 | `tenant-injection.yaml` |
| `param.domain-mapping-api` | paramInjection | 官网域名映射租户/站点注入（xhy-api @DomainMapping） | xhy-api | 103 | `tenant-injection.yaml` |
| `param.domain-mapping-info` | paramInjection | 官网域名映射租户/站点注入（xhy-info-service @DomainMapping） | xhy-info-service | 16 | `tenant-injection.yaml` |
| `param.login-info` | paramInjection | @LoginInfo 完整登录主体 XhyPrincipal 注入 | all | 361 | `tenant-injection.yaml` |
| `param.request-sh-id` | paramInjection | @RequestShId 当前登录租户 ID 注入 | all | 1727 | `tenant-injection.yaml` |
| `param.request-user` | paramInjection | @RequestUser 当前登录用户 ID 注入 | all | 476 | `tenant-injection.yaml` |
| `tenant.body-sh-id-rewrite` | bodyRewrite | 管理端请求体 TenantShIdBody.shId 登录租户覆盖 | all | 334 | `tenant-injection.yaml` |
| `aop.log-info-init` | other | 控制器日志 MDC 客户端 IP 初始化 | xhy-api | 3170 | `annotation-aspects.yaml` |
| `aop.api-timing` | other | 接口耗时日志与管理端令牌续期 | all | 4186 | `annotation-aspects.yaml` |
| `mybatis.datasource-rw-routing` | other | MyBatis 读写分离数据源切面（@DataSource 与方法名前缀路由） | xhy-api,xhy-super-admin,xhy-open-api | 3666 | `tenant-injection.yaml` |
| `ratelimit.token-aspect` | rateLimit | 基于 Bearer Token 的接口方法级限速切面 | all | 3 | `sign-ratelimit.yaml` |
| `aop.idempotent` | idempotent | 并发防重幂等锁（@Idempotent） | all | 293 | `annotation-aspects.yaml` |
| `aop.admin-perm` | authorization | 管理端按钮/路由权限与租户 shId 绑定（@AdminPerm） | xhy-api | 18 | `annotation-aspects.yaml` |
| `aop.role-limit` | authorization | 小程序角色资源权限校验（@RoleLimit） | xhy-api | 6 | `annotation-aspects.yaml` |
| `aop.sec-check` | other | 微信内容安全检测（@NeedSecCheck / @SecCheck） | all | 15 | `annotation-aspects.yaml` |
| `aop.audit-record` | audit | 活动审核状态控制与审核记录切面（@AuditOperate） | xhy-api | 3 | `annotation-aspects.yaml` |
| `aop.op-log` | audit | 用户/会员资料变更日志与联系人编辑校验（@OpLogAnnotation） | xhy-api | 11 | `annotation-aspects.yaml` |
| `aop.admin-operate-log` | audit | 管理员操作审计日志（@AdminOperateLog / @OperateLogParam） | all | 63 | `annotation-aspects.yaml` |
| `aop.member-task-complete` | other | 会员任务完成后置更新（@TaskExecute） | xhy-api,xhy-open-api | 0 | `annotation-aspects.yaml` |
| `mybatis.update-time-autofill` | other | MyBatis UPDATE 语句自动填充 updateTime | xhy-api,xhy-super-admin,xhy-declare-service,xhy-info-service,xhy-open-api | 4174 | `tenant-injection.yaml` |
| `response.json-view` | dataMasking | 响应 DTO 字段按 Jackson @JsonView 视图裁剪 | all | 10 | `sign-ratelimit.yaml` |
| `mybatis.slow-sql-log` | audit | MyBatis 慢 SQL 监控日志（>1000ms） | xhy-api,xhy-super-admin,xhy-declare-service,xhy-info-service,xhy-open-api | 4174 | `tenant-injection.yaml` |
| `tenant.info-set-sharding` | tenant | 信息集 xhy_info_set 按 sh_id 分表路由（ShardingSphere） | xhy-info-service | 253 | `tenant-injection.yaml` |
| `meta.api-deprecated` | other | 接口弃用版本标记（仅元数据，无运行时拦截） | all | 94 | `sign-ratelimit.yaml` |
| `exception.admin-common-menu-local-handler` | exceptionMapping | 常用菜单控制器局部参数异常覆盖 | xhy-api | 2 | `exception-mapping.yaml` |
| `serialization.jackson-global` | other | 全局 Jackson 序列化/反序列化与日期参数转换定制 | all | 4186 | `exception-mapping.yaml` |
| `response.envelope` | other | 统一响应信封结构（ResponseUtil 与 ApiResult） | all | 4186 | `exception-mapping.yaml` |
| `exception.global-handler` | exceptionMapping | 全局异常映射与 traceId 归档 | all | 4186 | `exception-mapping.yaml` |
| `exception.project-exceptions` | exceptionMapping | 项目自定义异常类清单与最终错误码映射 | all | 4186 | `exception-mapping.yaml` |
| `exception.mvc-and-validation` | exceptionMapping | Bean Validation 校验、MVC 协议错误与 404 响应行为 | all | 4186 | `exception-mapping.yaml` |
