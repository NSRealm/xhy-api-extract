# xhy-5.11 全量接口调用契约与行为说明总索引

- 覆盖七个微服务共 **4186** 条 HTTP 路由（含 LLM 行为说明：**4186** 条）
- 对外标准 HTTP 契约（`0.2.1`, 通过 `07-http-contract.schema.json` 全量校验）：[../http-contracts/latest.json](../http-contracts/latest.json)
- 统计总览：[summary.md](summary.md) · 横切规则：[../routes/crosscutting-summary.md](../routes/crosscutting-summary.md) · 对账报告：[../routes/reconciliation.md](../routes/reconciliation.md) · 100 黄金接口验收：[../../reports/golden-100/evaluation.md](../../reports/golden-100/evaluation.md)

| 微服务 | 路由数 | LLM 行为说明数 | 服务目录 |
| --- | ---: | ---: | --- |
| `xhy-api` | 3383 | 3383 | [xhy-api/CATALOG.md](xhy-api/CATALOG.md) |
| `xhy-super-admin` | 229 | 229 | [xhy-super-admin/CATALOG.md](xhy-super-admin/CATALOG.md) |
| `xhy-declare-service` | 255 | 255 | [xhy-declare-service/CATALOG.md](xhy-declare-service/CATALOG.md) |
| `xhy-info-service` | 253 | 253 | [xhy-info-service/CATALOG.md](xhy-info-service/CATALOG.md) |
| `xhy-open-api` | 54 | 54 | [xhy-open-api/CATALOG.md](xhy-open-api/CATALOG.md) |
| `xhy-resource-service` | 9 | 9 | [xhy-resource-service/CATALOG.md](xhy-resource-service/CATALOG.md) |
| `xhy-es` | 3 | 3 | [xhy-es/CATALOG.md](xhy-es/CATALOG.md) |
