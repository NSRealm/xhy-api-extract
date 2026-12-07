# 菜单域索引与确定性导航图：`cert`

- 路由总数：**10**（page=9 / layout=1 / redirect=0）
- 跨页跳转边：**12**（已解析目标路由：10）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `cert` | `layout` | `/cert` | 证书管理 | `BRANCHED` | 0 | 1 | 0/0 |
| `cert__cert` | `page` | `/cert/cert` | 证书管理 > 资质提醒 | `BRANCHED` | 3 | 0 | 0/2 |
| `cert__certApplyRecords` | `page` | `/cert/certApplyRecords` | 证书管理 > 证书申领 | `BRANCHED` | 2 | 0 | 0/0 |
| `cert__certAudit` | `page` | `/cert/certAudit` | 证书管理 > 证书审核 | `BRANCHED` | 3 | 3 | 0/0 |
| `cert__certList` | `page` | `/cert/certList` | 证书管理 > 证书模板 | `COMPLEX` | 12 | 5 | 7/6 |
| `cert__certNoRule` | `page` | `/cert/certNoRule` | 证书管理 > 证书编号规则 | `BRANCHED` | 0 | 1 | 1/0 |
| `cert__certSet` | `page` | `/cert/certSet` | 证书管理 > 配置证书模板 | `BRANCHED` | 0 | 1 | 1/1 |
| `cert__certTag` | `page` | `/cert/certTag` | 证书管理 > 证书分类 | `BRANCHED` | 0 | 1 | 2/0 |
| `cert__certTemEdit` | `page` | `/cert/certTemEdit` | 证书管理 > 编辑证书 | `BRANCHED` | 2 | 4 | 2/1 |
| `cert__credentials` | `page` | `/cert/credentials` | 证书管理 > 证书列表 | `COMPLEX` | 20 | 8 | 1/2 |
