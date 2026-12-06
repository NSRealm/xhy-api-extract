# `xhy-5.11` 环境、依赖、Lombok 与 Classpath 盘点报告

> 盘点时间：2026-12-05 | 业务源码路径：`e:\CodeToSummary\xhy-5.11\xhy`（严格只读，未做任何修改）

## 1. 运行与编译环境

| 项目 | 实测结果 | 说明 |
|------|----------|------|
| 目标项目 JDK 版本 | `1.8`（`maven.compiler.source/target=1.8`） | Spring Boot `2.7.18` / Spring Cloud `2021.0.3` / Spring Cloud Alibaba `2021.0.5.0` |
| 本机 JDK | OpenJDK `11.0.16.1` (`java` + `javac`) | 可直接编译运行 Java 11 分析器，并兼容解析 Java 8 源码 |
| 本机 Python | Python `3.14.5` | 用于编排、基准校验、覆盖率统计与渲染 |
| 本机 Maven | 未预装（`~/.m2/repository` 不存在） | **Maven Central 可直连（HTTP 200）**，可在独立工具目录安装便携 Maven 3.9 并在隔离 `.m2` 中解析三方依赖 |
| 生成源码 / APT | 无 `.proto` / `.g4` / MapStruct / QueryDSL | 唯一源码级编译期代码生成为 **Lombok** |

## 2. Maven 模块规模与内部依赖拓扑

仓库共 **40 个 `pom.xml`**（根聚合 + `xhy-common` + `xhy-biz` 含 29 个子模块 + 7 个可部署微服务 + 1 个未启用的 `xhy-gateway`），主代码共 **4,464 个 `.java` 文件**、**473 个 Controller**（4,645 个 Mapping 注解）、**24 个 `@FeignClient`**、**377 个 `*Mapper*.xml`**。

| 模块 | 角色 | 主源码 `.java` | Controller 数 | Mapping 数 | 资源 XML | 直接内部模块依赖 |
|------|------|---------------:|--------------:|-----------:|---------:|------------------|
| `xhy-api` | 核心业务微服务 | 482 | 361 | 3,741 | 1 | 28 个 `xhy-biz-*` + `xhy-db-kernel`（传递 `xhy-common`、`xhy-kayak`） |
| `xhy-open-api` | 开放/AI接口微服务 | 41 | 20 | 74 | 0 | 7 个 `xhy-biz-*`（传递 `xhy-common`） |
| `xhy-super-admin` | 超管微服务 | 67 | 31 | 260 | 0 | 15 个 `xhy-biz-*` + `xhy-db-kernel` |
| `xhy-declare-service` | 项目申报微服务 | 295 | 28 | 272 | 0* | `xhy-common` |
| `xhy-info-service` | 信息资讯微服务 | 219 | 29 | 282 | 0* | `xhy-common` |
| `xhy-resource-service` | 资源存储微服务 | 23 | 3 | 12 | 0 | `xhy-common` |
| `xhy-es` | ES 搜索微服务 | 24 | 1 | 4 | 0 | `xhy-common`, `xhy-db-kernel` |
| `xhy-common` | 公共基础库 | 671 | 0 | 0 | 1 | 无（含 24 个 FeignClient、Security/AOP/ResponseUtil） |
| `xhy-biz` (29 子模块) | 领域业务与 DAO 层 | 2,640 | 0 | 0 | 336 | 内部交叉依赖 + `xhy-common` + `xhy-kayak` |
| `xhy-gateway` | 已停用网关（未纳入构建） | 2 | 0 | 0 | 0 | — |

> 注：`xhy-declare-service` 与 `xhy-info-service` 的部分 Mapper XML 位于 `src/main/java` 或 `resources/mapper` 子路径，后续解析器需同时扫描 `src/main/resources` 与 `src/main/java` 中的 `.xml`。

## 3. Lombok 使用情况（核心风险项）

**1,940 / 4,464 个主源码文件（43.5%）引入了 `lombok.*`**，远高于一般项目，直接决定静态分析引擎的符号解析成败：

| Lombok 注解 | 出现次数 | 对符号解析的直接影响 |
|------------|---------:|----------------------|
| `@Data` | 1,358 | 合成所有字段 getter/setter、`equals`/`hashCode`/`toString`/必需参构造 |
| `@Slf4j` | 397 | 合成静态字段 `log`（`org.slf4j.Logger`） |
| `@Getter` | 247 | 合成 getter（含 `isXxx()` for `boolean`） |
| `@Setter` | 99 | 合成 setter |
| `@AllArgsConstructor` / `@NoArgsConstructor` / `@RequiredArgsConstructor` | 172 | 合成构造器（影响 `new Xxx(...)` 与构造注入） |
| `@Value` | 59 | 不可变类 + 全参构造 + getter |
| `@Builder` | 36 | 合成 `builder()` 及内部 `XxxBuilder` 链式方法 |
| `@SneakyThrows` / `@EqualsAndHashCode` / `@ToString` | 63 | 异常处理与对象方法 |

> **关键结论**：纯源码模式下若不处理 Lombok（如 Delombok 或 AST 合成成员），任何调用 `@Data` DTO/Entity 的 `getXxx()/setXxx()/builder()` 或 `log.info(...)` 都将出现大量 `UNRESOLVED`。本次三引擎 Spike 必须将 **Lombok 兼容性（原生 vs Delombok/合成）** 作为核心对比项。

## 4. 私有依赖与完整 Classpath 可用性

- **仓库声明**：40 个 `pom.xml` 均**未声明私有 Nexus/内网 Maven 仓库**。
- **三方依赖核验**：对全部可疑国内/垂直 SDK（`com.huifu.bspay.sdk:dg-java-sdk:3.0.14`、`com.nuonuo:open-sdk:1.0.5.2`、`com.github.binarywang:weixin-java-pay:4.6.3.B`、`weixin-java-mp:4.6.7.B`、`com.alibaba:fastjson:1.2.84`、`fastjson2:2.0.63`、`jedis-lock:1.0.0`）逐一验证，**全部在 Maven Central 可用（HTTP 200）**。
- **本地私有 jar**：全库仅有 3 个非中央库 jar，且**均已随仓库提交**在 `xhy-biz/xhy-biz-order/src/main/resources/huaXiaBank/lib/`：
  - `bcprov-jdk15on-1.59.jar`
  - `bcpkix-jdk15on-1.59.jar`
  - `kayak-envelope-1.0.jar`
- **无侵入 Classpath 构建策略**：将 `xhy-5.11` 的 `pom.xml` 层级只读镜像到工具临时目录（绝不写入 `xhy-5.11`），利用便携 Maven + 独立 `.m2` 仓库安装上述 3 个本地 jar 并拉取三方依赖 jar，从而可为 7 个微服务分别构造**真实的完整 Classpath**，与**缺失依赖降级模式（零三方 jar）**进行严格对照实验。

## 5. 持久层与横切机制概览

- **持久层三栈并存**：377 个 Mapper XML + 300 个文件使用 `QueryWrapper`/`LambdaQueryWrapper`/`tk.mybatis Example` + MyBatis-Plus `BaseMapper` / `IService`。
- **切面与安全机制**：12 个 `@Aspect` 类、`SecurityConfig.ignorePath()`、`SignValidInterceptor`、`RateLimitConfig`、`GlobeExceptionHandler`、自定义参数解析器（`@RequestShId`、`@RequestUser`、`@LoginInfo`）及 `shId` 多租户路由。
- **原始盘点数据**：见 [xhy-5.11-env-audit.json](file:///e:/CodeToSummary/contract-analyzer/reports/xhy-5.11-env-audit.json)。
