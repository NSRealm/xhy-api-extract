# 前端页面行为说明目录：`cert`

已渲染 **10** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [cert](cert.md) | `/cert` | 证书管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/cert`（菜单分组「证书管理」），挂载共享布局组件 `comp__views__Home`（`src/views/H |
| [cert__cert](cert__cert.md) | `/cert/cert` | 证书管理 > 资质提醒 | `BRANCHED` | `llm` | 3 | 「资质提醒」页（/cert/cert）位于「证书管理 -> 资质提醒」，用于按截止日期、证书类型、是否过期与关键词筛选会员单位证书的到期提醒 |
| [cert__certApplyRecords](cert__certApplyRecords.md) | `/cert/certApplyRecords` | 证书管理 > 证书申领 | `BRANCHED` | `llm` | 2 | 「证书申领」页（/cert/certApplyRecords）位于「证书管理 -> 证书申领」，用于查看会员提交的证书申领单（证书图片、申领 |
| [cert__certAudit](cert__certAudit.md) | `/cert/certAudit` | 证书管理 > 证书审核 | `BRANCHED` | `llm` | 3 | 「证书审核」页（/cert/certAudit）位于「证书管理 -> 证书审核」，用于按证书类型、审核状态与关键词（模板名称/提交人）筛选证 |
| [cert__certList](cert__certList.md) | `/cert/certList` | 证书管理 > 证书模板 | `COMPLEX` | `llm` | 16 | 「证书模板」页（/cert/certList）位于「证书管理 -> 证书模板」，是证书模板的列表与配置中枢：按证书类型（全部 / 单位证书  |
| [cert__certNoRule](cert__certNoRule.md) | `/cert/certNoRule` | 证书管理 > 证书编号规则 | `BRANCHED` | `llm` | 0 | 「证书编号规则」页（/cert/certNoRule）位于「证书管理 -> 证书编号规则」，是单个证书模板的编号分段规则配置入口。页面本身只 |
| [cert__certSet](cert__certSet.md) | `/cert/certSet` | 证书管理 > 配置证书模板 | `BRANCHED` | `llm` | 0 | 「配置证书模板」页（/cert/certSet）位于「证书管理 -> 配置证书模板」，是单个证书模板的字段配置壳页面：页面自身不发起任何后端 |
| [cert__certTag](cert__certTag.md) | `/cert/certTag` | 证书管理 > 证书分类 | `BRANCHED` | `llm` | 0 | 「证书分类」页（/cert/certTag）位于「证书管理 -> 证书分类」，入口组件只有 17 行壳代码：模板一次性挂载共享组件 Tag  |
| [cert__certTemEdit](cert__certTemEdit.md) | `/cert/certTemEdit` | 证书管理 > 编辑证书 | `BRANCHED` | `llm` | 4 | 「编辑证书」页（/cert/certTemEdit）位于「证书管理 -> 编辑证书」，是证书模板的新增/编辑双态表单页：由证书列表页顶部「添 |
| [cert__credentials](cert__credentials.md) | `/cert/credentials` | 证书管理 > 证书列表 | `COMPLEX` | `llm` | 20 | 「证书列表」页（/cert/credentials，左侧菜单「证书管理 -> 证书列表」）是人员证书与单位证书的集中管理台：顶部「人员 /  |
