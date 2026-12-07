# 前端页面行为说明目录：`set`

已渲染 **3** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [set](set.md) | `/set` | 设置管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/set`（菜单分组「设置管理」），挂载共享布局组件 `comp__views__Home`（`src/views/Ho |
| [set__fieldPool](set__fieldPool.md) | `/set/fieldPool` | 设置管理 > 字段池 | `BRANCHED` | `llm` | 1 | 「字段池」页面位于「设置管理 → 字段池」（路由 `/set/fieldPool`），用于维护当前协会的会员字段池、单位字段池与用户字段池三 |
| [set__minaStyle](set__minaStyle.md) | `/set/minaStyle` | 设置管理 > 界面设置 | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/set/minaStyle`（所属域 `set`），访问后由 Vue Router 自动重定向至 `() => ({pat |
