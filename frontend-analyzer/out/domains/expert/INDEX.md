# 菜单域索引与确定性导航图：`expert`

- 路由总数：**16**（page=15 / layout=1 / redirect=0）
- 跨页跳转边：**24**（已解析目标路由：22）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `expert` | `layout` | `/expert` | 专家管理 | `BRANCHED` | 0 | 1 | 0/0 |
| `expert__auditExpect` | `page` | `/expert/auditExpect` | 专家管理 > 专家申请 | `BRANCHED` | 2 | 4 | 3/1 |
| `expert__expertApplyType` | `page` | `/expert/expertApplyType` | 专家管理 > 专家申请配置 | `COMPLEX` | 10 | 3 | 2/0 |
| `expert__expertClass` | `page` | `/expert/expertClass` | 专家管理 > 专家分类 | `BRANCHED` | 0 | 1 | 1/0 |
| `expert__expertDepartList` | `page` | `/expert/expertDepartList` | 专家管理 > 离库专家 | `BRANCHED` | 4 | 4 | 1/2 |
| `expert__expertDrawDetail` | `page` | `/expert/expertDrawDetail` | 专家管理 > 专家抽签详情 | `COMPLEX` | 9 | 0 | 1/2 |
| `expert__expertDrawList` | `page` | `/expert/expertDrawList` | 专家管理 > 专家抽签 | `BRANCHED` | 4 | 0 | 0/2 |
| `expert__expertDrawNumber` | `page` | `/expert/expertDrawNumber` | 专家管理 > 抽取编号 | `COMPLEX` | 7 | 0 | 1/1 |
| `expert__expertEdit` | `page` | `/expert/expertEdit` | 专家管理 > 专家详情 | `COMPLEX` | 9 | 5 | 5/1 |
| `expert__expertField` | `page` | `/expert/expertField` | 专家管理 > 专家字段 | `BRANCHED` | 1 | 2 | 0/0 |
| `expert__expertList` | `page` | `/expert/expertList` | 专家管理 > 专家库 | `COMPLEX` | 15 | 7 | 2/9 |
| `expert__expertNoRule` | `page` | `/expert/expertNoRule` | 专家管理 > 专家编号规则 | `COMPLEX` | 12 | 1 | 1/1 |
| `expert__expertStyle` | `page` | `/expert/expertStyle` | 专家管理 > 专家风采 | `COMPLEX` | 10 | 3 | 0/2 |
| `expert__expertStyleEdit` | `page` | `/expert/expertStyleEdit` | 专家管理 > 编辑专家风采 | `BRANCHED` | 3 | 4 | 2/0 |
| `expert__joinReview` | `page` | `/expert/joinReview` | 专家管理 > 入库审核 | `BRANCHED` | 4 | 2 | 0/3 |
| `expert__modifyAudit` | `page` | `/expert/modifyAudit` | 专家管理 > 修改信息审核 | `BRANCHED` | 1 | 3 | 3/0 |
