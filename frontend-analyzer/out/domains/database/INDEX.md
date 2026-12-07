# 菜单域索引与确定性导航图：`database`

- 路由总数：**3**（page=2 / layout=1 / redirect=0）
- 跨页跳转边：**3**（已解析目标路由：3）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `database` | `layout` | `/database` | 行业数据库 | `BRANCHED` | 0 | 1 | 0/0 |
| `database__productLib` | `page` | `/database/productLib` | 行业数据库 > 产品库 | `COMPLEX` | 6 | 5 | 1/2 |
| `database__productLibEdit` | `page` | `/database/productLibEdit` | 行业数据库 > 编辑产品 | `BRANCHED` | 4 | 2 | 1/1 |
