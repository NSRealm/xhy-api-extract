# 菜单域索引与确定性导航图：`stat`

- 路由总数：**8**（page=7 / layout=1 / redirect=0）
- 跨页跳转边：**6**（已解析目标路由：4）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `stat` | `layout` | `/stat` | 统计报表 | `BRANCHED` | 0 | 1 | 0/0 |
| `stat__dynamicMemberFee` | `page` | `/stat/dynamicMemberFee` | 统计报表 > 会费动态统计 | `BRANCHED` | 2 | 0 | 0/0 |
| `stat__memberIndustry` | `page` | `/stat/memberIndustry` | 统计报表 > 会员行业 | `SIMPLE_CRUD` | 1 | 0 | 0/0 |
| `stat__operations` | `page` | `/stat/operations` | 统计报表 > 运营统计 | `BRANCHED` | 5 | 0 | 0/3 |
| `stat__statActivity` | `page` | `/stat/statActivity` | 统计报表 > 活动标签统计 | `SIMPLE_CRUD` | 1 | 0 | 1/0 |
| `stat__statMember` | `page` | `/stat/statMember` | 统计报表 > 会员统计 | `BRANCHED` | 2 | 0 | 0/0 |
| `stat__statMemberFee` | `page` | `/stat/statMemberFee` | 统计报表 > 会费统计 | `COMPLEX` | 10 | 1 | 1/2 |
| `stat__tagActivity` | `page` | `/stat/tagActivity` | 统计报表 > 活动统计 | `BRANCHED` | 3 | 0 | 0/1 |
