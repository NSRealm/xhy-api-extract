# 横切规则 YAML 格式（crosscutting rules）

每个机制（过滤器、拦截器、切面、参数解析器、Advice、异常处理）只人工建模一次，由 `scripts/apply_rules.py` 机械地套用到每条路由。
规则只写“源码证实的事实”，推测必须写进 `assumptions`。

```yaml
- id: sign.request-signature            # 唯一，点分小写
  kind: authentication | authorization | signature | rateLimit | idempotent | tenant |
        paramInjection | bodyRewrite | exceptionMapping | audit | dataMasking | other
  title: 请求签名校验                    # 中文短名
  component: com.shy.common.interceptor.SignValidInterceptor   # 实现类 FQN
  services: [xhy-api, xhy-declare-service]   # 实际注册/生效的服务；全部写 all
  registration: "xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L46"  # 注册点（相对 xhy-5.11/xhy）
  order: 30                              # 在请求链中的相对次序（小=先执行），见下方建议值
  match:                                 # 何时作用到一条路由；多个键之间为 AND，列表内为 OR
    pathAnt: ["/admin/**"]               # Spring AntPathMatcher 语义，作用于完整请求 URI
    pathAntExclude: ["/admin/login"]
    uriContains: ["/wx/"]                # String.contains 语义
    uriContainsExclude: ["/open/", "notify"]
    uriContainsExcludeIgnoreCase: ["notify", "callback"]
    uriStartsWith: ["/admin/"]
    httpMethods: [POST, PUT]             # 不写=全部
    methodAnnotation: com.shy.common.annotation.Idempotent   # 处理方法上有该注解
    classAnnotation: com.shy.admin.aop.AdminPerm              # 或类上有
    annotationOnMethodOrClass: com.xxx.Ann                    # 方法或类任一
    paramAnnotation: com.shy.common.annotation.RequestShId    # 某个形参有该注解
    paramType: com.shy.common.entity.LoginUser                # 某个形参是该类型
    bodyHasField: shId                   # @RequestBody DTO（含父类）有该字段
    packagePrefix: ["com.shy.admin."]    # 处理类所在包
    always: true                         # 无条件
  runtimeConditions:                     # 静态无法判定、运行时才决定的条件（profile/IP/版本/头）
    - "非 dev 环境或请求带 Authorization 头"
  annotationAttributes:                  # 注解型规则：注解有哪些属性、默认值、含义（套用时读取路由上的实际值）
    - name: value
      default: ""
      meaning: 权限码
  effect:
    summary: 中文一句话，调用方需要知道的行为
    requires:                            # 调用方必须提供的东西
      - {in: header, name: sign, required: true, desc: "MD5(...)"}
    injects:                             # 服务端注入到处理方法的上下文（调用方不传）
      - {target: "param:@RequestShId", source: "Redis 会话 XhyPrincipal.shId", desc: ...}
    rewrites:                            # 对请求体/参数的覆盖改写
      - {target: "body.shId", source: "登录态 shId", desc: ...}
    sideEffects:                         # 写日志、写 Redis 键等
      - "Redis SETNX sign:replay:{method}:{uri}:{sign} TTL=600s"
    failures:                            # 失败时调用方看到什么
      - when: 缺少 sign 或 signTimeStamp 头
        httpStatus: 200                  # 实际 HTTP 状态码（经全局异常处理后的）
        errno: 400                       # 业务码
        errmsg: "签名检验失败！"
        via: "ValidateException -> GlobeExceptionHandler#L80"
  assumptions: ["..."]                   # 未证实的推断
  evidence:                              # 关键源码位置
    - "xhy-common/src/main/java/com/shy/common/interceptor/SignValidInterceptor.java#L60-L120"
```

建议 order：CORS 0 · 安全链(InnerAccess 10 / 认证 20 / 主体类型 25 / 授权 28) · Servlet 过滤器(限流等 5~40 按实际 Order) · MVC 拦截器 50~70 · 参数解析/RequestBodyAdvice 80 · AOP 切面 90~120 · 处理方法 · 异常处理 200。
