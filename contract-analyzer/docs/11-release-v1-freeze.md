# `xhy-5.11` 全量接口调用契约与行为说明 v1 冻结记录

- **发布版本**：`v1.0.0`（`FROZEN`）
- **目标业务仓库**：`xhy-5.11/xhy`（7 个微服务，严格只读未改动）
- **冻结清单（含 SHA-256 校验和）**：[out/RELEASE-v1.json](../out/RELEASE-v1.json)

---

## 一、冻结交付物清单

| 交付物 | 路径 | 覆盖规模 |
| --- | --- | --- |
| 公开标准 HTTP 契约快照（`0.2.1`） | [out/http-contracts/latest.json](../out/http-contracts/latest.json)（快照 `58a58908db71054092c56811f588a9467e19b57b5fae68db74dc34d9dffc7e02`） | **4,186 / 4,186** 路由 |
| 内部契约与确定性行为闭包（`xhy-contract/0.3`） | `out/contracts/<service>/routes/<routeId>.json` | **4,186 / 4,186** 路由 |
| 全量 LLM 行为说明 JSON（Draft 2020-12） | `out/contracts/<service>/narratives/<routeId>.json` | **4,186 / 4,186** 路由 |
| 人类可读接口行为 Markdown 文档与索引 | [out/contracts/README.md](../out/contracts/README.md) 及 7 份 `CATALOG.md` + 4,186 份逐路由文档 | **4,186 / 4,186** 路由 |
| 43 条横切规则库 | [out/rules-merged.json](../out/rules-merged.json) | 7 个服务全量映射 |
| 权威校验 Schema | [07-http-contract.schema.json](07-http-contract.schema.json) · [10-behavior-narrative.schema.json](10-behavior-narrative.schema.json) | 离线 `jschon` 强校验 |
| Golden-100 与 Canary L2 评测报告 | [reports/golden-100/evaluation.md](../reports/golden-100/evaluation.md) · [out/canary-eval/deepseek/l2-eval.json](../out/canary-eval/deepseek/l2-eval.json) | 100 黄金样本 / 30 L2 样本（54 断言） |

---

## 二、分服务覆盖明细

| 微服务 | 路由契约 | 行为说明 | Markdown 文档 |
| --- | ---: | ---: | ---: |
| `xhy-api` | 3,383 | 3,383 | 3,383 |
| `xhy-declare-service` | 255 | 255 | 255 |
| `xhy-info-service` | 253 | 253 | 253 |
| `xhy-super-admin` | 229 | 229 | 229 |
| `xhy-open-api` | 54 | 54 | 54 |
| `xhy-resource-service` | 9 | 9 | 9 |
| `xhy-es` | 3 | 3 | 3 |
| **合计** | **4,186** | **4,186** | **4,186** |

---

## 三、冻结门禁基线

- **全量行为说明严格核验**：`checked=4186 passed=4186 failed=0 missing=0 extra=0 condition_conflicts=0`
- **公开 HTTP 契约导出与关系检查**：`PASS: 4186 public HTTP contracts`
- **回归测试套**：`test_verify_narratives` 14/14、`test_golden_behavior` 10/10、`test_narrative_conditions` 7/7、`test_mybatis_update_targets` 6/6、`verify_pilots` 7/7
- **Golden-100 五维指标**：路由 `100%/100%`、输入 `100%/100%`、响应主正文类型 `100%/100%`、关键横切注解 `100%/100%`、响应业务码 `90.6%/86.0%`、跨服务 Feign `92.5%/91.4%`、数据库读表 `78.6%/83.1%`、数据库写表 `80.3%/81.5%`
- **L2 条件与执行顺序断言（30 接口 / 54 条）**：基线 `100.0% P / 74.1% R`（40/54, 0 错）；DeepSeek 独立准入试跑 `100.0% P / 75.9% R`（41/54, 0 错）

---

## 四、随时复验 v1 完整性的命令（PowerShell 5.1）

```powershell
python scripts/verify_narratives.py --strict --quiet
python scripts/export_http_contracts.py --check
python benchmark/test_mybatis_update_targets.py
python benchmark/test_narrative_conditions.py
python benchmark/test_verify_narratives.py
python benchmark/test_golden_behavior.py
python benchmark/verify_pilots.py
```
