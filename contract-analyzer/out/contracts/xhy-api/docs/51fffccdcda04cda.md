# `GET /server/member/getMemberGuideRoleList` — getMemberGuideRoleList

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `51fffccdcda04cda` |
| 声明路径模板 | `/server/member/getMemberGuideRoleList` |
| 解析后路径 | `/server/member/getMemberGuideRoleList` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.MemberServer#getMemberGuideRoleList(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.util.List<com.shy.common.bo.RoleBo>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/MemberServer.java#L67-L82` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：2） |
| 内部 Feign 调用方 | `MemberClient.getMemberGuideRoleList(java.lang.Integer,java.lang.Integer)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `branchId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "array",
  "items": {
    "type": "object",
    "properties": {
      "id": {
        "type": [
          "integer",
          "null"
        ]
      },
      "roleName": {
        "type": [
          "string",
          "null"
        ]
      },
      "roleCode": {
        "type": [
          "integer",
          "null"
        ]
      }
    },
    "x-javaType": "com.shy.common.bo.RoleBo"
  }
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开白名单接口（SecurityConfig 忽略路径，免认证），GET /server/member/getMemberGuideRoleList 按 shId、branchId 返回会员风采可用角色列表 List<RoleBo>。经 memberGuideMapper.getDataRoles 联表读取 zp_role、zp_job、xhy_member、zp_member_guide，再把 ZpRole 转为 RoleBo（id/roleName/roleCode）；结果为空时返回空列表。只读查询，无写库、无跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | MemberServer#getMemberGuideRoleList 接收 @RequestParam shId、branchId，调用 memberGuideService.getDataRoles(shId, branchId) | MemberServer#getMemberGuideRoleList | 取得 ZpRole 列表，准备转换为 RoleBo | `xhy-api/src/main/java/com/shy/server/MemberServer.java#L67-L82`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L197-L200` |
| 2 | 无条件（前置校验通过后执行） | memberGuideMapper.getDataRoles(shId, branchId) 执行联表 SELECT，读取 zp_role、zp_job、xhy_member、zp_member_guide | zp_role, zp_job, zp_member_guide | 得到会员风采可用角色列表，可能为 null | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281` |
| 3 | 仅在 L71 if (roleList == null) 成立时触发 | roleList 为 null 时直接 return 空的 roleBoList，不再遍历转换 | RoleBo | 返回 HTTP 200 与空数组 | `xhy-api/src/main/java/com/shy/server/MemberServer.java#L71-L73` |
| 4 | 无条件（前置校验通过后执行） | 遍历 ZpRole 组装 RoleBo（setId/setRoleName/setRoleCode）并返回 roleBoList | RoleBo | 返回 HTTP 200 的 List<RoleBo> | `xhy-api/src/main/java/com/shy/server/MemberServer.java#L74-L81` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId 或 branchId → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/branchId 传入非整型等类型转换失败 → 返回 HTTP 200、业务码 445（参数类型转换失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- getDataRoles 返回 null → 返回 HTTP 200 与空角色数组，不抛业务异常（`xhy-api/src/main/java/com/shy/server/MemberServer.java#L71-L73`）

### 5.4 静态不可判定 / 待核实项

- TkMemberGuideMapper.xml#L258-281 的联表条件（branchId 过滤、deleted、租户）未展开
- 角色列表的分页、去重与排序顺序由 SQL 决定，包内未展示
- RoleBo 仅回填 id/roleName/roleCode，其余字段在响应中为 null

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_role` | 无条件 | `memberGuideMapper.getDataRoles(shId,branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281` |
| `read` (SELECT) | `zp_job` | 无条件 | `memberGuideMapper.getDataRoles(shId,branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberGuideMapper.getDataRoles(shId,branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281` |
| `read` (SELECT) | `zp_member_guide` | 无条件 | `memberGuideMapper.getDataRoles(shId,branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L543` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/TkMemberGuideMapper.xml#L258-281` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.MemberServer#getMemberGuideRoleList(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/server/MemberServer.java#L67-L82`
- `[L1 service]` `com.shy.db.service.impl.MemberGuideServiceImpl#getDataRoles(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberGuideServiceImpl.java#L541-L544`
