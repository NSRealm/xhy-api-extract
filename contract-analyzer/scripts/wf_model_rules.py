from pathlib import Path

BASE = Path(__file__).resolve().parents[1] if "__file__" in globals() else Path.cwd()
if (BASE / "contract-analyzer").is_dir():
    BASE /= "contract-analyzer"
RULES = BASE / "rules"
REPO = BASE.parent / "xhy-5.11" / "xhy"

common = f"""
You are modeling cross-cutting request mechanisms of a Spring Boot 2.7 microservice repo (Java 8) so that a script can apply them to ~4,200 HTTP routes.
Repo root (read-only, NEVER modify): {REPO}
Services: xhy-api, xhy-super-admin, xhy-declare-service, xhy-info-service, xhy-open-api, xhy-resource-service, xhy-es (all depend on xhy-common; xhy-api/super-admin/open-api also on xhy-biz/* modules).
Rule format spec: READ FIRST {RULES / "RULE-SCHEMA.md"} and follow it exactly.

Your job: read the source of the mechanisms listed below (and anything they call that changes the outcome: helper utils, properties classes with defaults, exception classes, config files under src/main/resources), then WRITE ONE YAML file (a YAML list of rules) to the output path given. Requirements:
- Only facts proven by source; put guesses in `assumptions`.
- `match` must be precise and machine-applicable (copy exact path lists / contains lists from code; if logic cannot be expressed with the match keys, use the closest keys AND explain the residual in runtimeConditions).
- Determine `services` by finding where each component is actually registered/active (WebMvcConfigurer.addInterceptors in each service, @SpringBootApplication scanBasePackages / @ComponentScan of each service, @ConditionalOn..., FilterRegistrationBean). Check every service's WebMvcConfig and Application class.
- For failures, trace what the caller actually receives: thrown exception -> GlobeExceptionHandler (xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java) -> ResponseUtil (xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java) errno/errmsg and HTTP status; or direct response writes.
- For annotation-driven rules, list every annotation attribute with default and meaning in annotationAttributes, and describe how attribute values change behavior.
- evidence paths relative to repo root with #Lx-Ly line ranges, verified by reading.
- Use Chinese for title/summary/desc/meaning text.
- Write the file, then validate it parses: python -c "import yaml,sys;print(len(yaml.safe_load(open(sys.argv[1],encoding='utf-8'))))" <path>   (if PyYAML missing: python -m pip install pyyaml -q).
- Do not modify any other file. When done, reply with: output path, number of rules, and a short list of open questions/uncertainties.
"""

groups = [
 ("签名与限流", RULES / "sign-ratelimit.yaml", """Mechanisms:
1. com.shy.common.interceptor.SignValidInterceptor (xhy-common): full urlNeedSign() exclusion list (copy exactly, in order), isPublicReadOnly(), token-sign logic (isTokenSignEnabled), signature algorithm (which params, encoding, secret key source per client type mina vs others, RequestSignProperties), timestamp window, replay protection. Registered in each service's WebMvcConfig (xhy-api com/shy/pcWeb/config/WebMvcConfig.java, xhy-declare-service, xhy-es, xhy-info-service; check all 7) - capture addPathPatterns/excludePathPatterns of each registration.
2. RateLimitFilter inside com.shy.common.config.RateLimitConfig: paths, keys, thresholds, window, order, response when limited.
3. com.shy.common.mybatis.aspect.TokenRateLimitAspect and its annotation (@TokenRateLimit).
4. com.shy.common.config.RequestBodyFilter, com.shy.common.interceptor.DesensitizationContextInterceptor together with @DesensitizationData / @DomainMapping / @JsonView effects on responses, xhy-api com.shy.admin.aop.ConsoleVersionAutoRefreshFilter, @ApiDeprecated (find its handler).
5. Any other interceptor registered in each service WebMvcConfig except TenantShIdInterceptor (covered by another worker)."""),
 ("租户与参数注入", RULES / "tenant-injection.yaml", """Mechanisms:
1. Argument resolvers registered in com.shy.common.config.WebConfig: RequestUserResolver, LoginInfoResolver, RequestShIdResolver, plus annotations @RequestUser, @LoginInfo, @RequestShId (attributes, required semantics, supportsParameter conditions incl. parameter types), com.shy.common.auth.AuthContext / XhyPrincipal / PrincipalType: what each injected value is, where it comes from, what happens when missing (exception -> response). Check whether other services register their own resolvers.
2. com.shy.common.interceptor.TenantShIdInterceptor (registered in xhy-api WebMvcConfig with path patterns): exact behavior regarding request param shId.
3. com.shy.common.config.TenantBodyShIdAdvice (RequestBodyAdvice): which DTOs/fields get overwritten, package/annotation exceptions, exact conditions.
4. MyBatis interceptors in com.shy.common.mybatis.config.MybatisConfig (UpdateTimeInterceptor and the other interceptor), any tenant SQL interceptor / tk.mybatis / MyBatis-Plus tenant plugin; com.shy.common.mybatis.aspect.DataSourceAspect with @DataSource.
5. com.shy.common.auth.filter.InnerAccessAuthFilter (dev-only tenant from shId param).
Model resolvers with match.paramAnnotation / paramType."""),
 ("注解切面", RULES / "annotation-aspects.yaml", """Mechanisms (annotation/@Aspect driven):
1. xhy-api com.shy.admin.aop.AdminPerm + AdminPermAspect (permission codes, where admin permissions come from, failure response).
2. com.shy.common.annotation.RoleLimit + the aspect handling it (likely xhy-api com.shy.wx.aop.AuthorityInterceptor; search all modules): role semantics, failure.
3. com.shy.common.annotation.Idempotent + com.shy.common.mybatis.aspect.IdempotentAspect: key composition, TTL, duplicate behavior, release on exception.
4. com.shy.common.interceptor.SecCheckInterceptor with @NeedSecCheck / @SecCheck (content security check: pointcut, fields, failure).
5. Logging/audit aspects: xhy-api OpLogInterceptor (@OpLogAnnotation), AuditRecordInterceptor (@AuditOperate + operatelog extractors), LogInfoInitAspect, xhy-common AdminOperateLogInterceptor (@AdminOperateLog, @OperateLogParam), ApiTimingInterceptor, xhy-biz-task MemberTaskAspect. Record pointcuts precisely (express as methodAnnotation / packagePrefix), side effects, and whether they can change the response or block the request.
For each aspect find exact pointcut expressions and which services include it (aspect class module visible + component-scanned)."""),
 ("异常映射与序列化", RULES / "exception-mapping.yaml", """Mechanisms:
1. com.shy.common.config.GlobeExceptionHandler: every @ExceptionHandler -> exception types, HTTP status (@ResponseStatus or default 200), errno/errmsg (via ResponseUtil), traceId handling. Also any other @ControllerAdvice with @ExceptionHandler in any module, and @ExceptionHandler methods inside controllers.
2. All project exception classes thrown by business code (search xhy-common and xhy-biz for classes extending RuntimeException/Exception) and the errno each ends up as.
3. Bean validation failures (MethodArgumentNotValidException, BindException, ConstraintViolationException), MissingServletRequestParameterException, type mismatch, HttpMessageNotReadable, method not supported, 404 -> what response.
4. Jackson/serialization customization affecting all requests/responses: com.shy.common.config.LongToJsonConfig, CustomLongSerializer, ObjectMapper customizers, date formats, null handling, fastjson converters (search HttpMessageConverter registrations). Model as kind: other, match.always, describe rules precisely.
5. ResponseUtil complete factory list with errno/errmsg and com.shy.common.entity.ApiResult structure -> one rule id response.envelope with an extra key `envelopes` (list of {factory, fields, errno, errmsg}).
Exception rules: kind exceptionMapping, match.always true, each mapping under effect.failures."""),
]

results = await parallel(groups, lambda g: agent(
    f"{common}\nGROUP: {g[0]}\nOUTPUT PATH: {g[1]}\n{g[2]}",
    {"type": "object", "properties": {"outputPath": {"type": "string"}, "ruleCount": {"type": "integer"},
     "openQuestions": {"type": "array", "items": {"type": "string"}}}, "required": ["outputPath", "ruleCount", "openQuestions"]},
    role=g[0] + "建模"))
return results
