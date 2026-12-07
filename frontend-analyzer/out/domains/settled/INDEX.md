# 菜单域索引与确定性导航图：`settled`

- 路由总数：**8**（page=7 / layout=1 / redirect=0）
- 跨页跳转边：**12**（已解析目标路由：9）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `settled` | `layout` | `/settled` | 商会入驻 | `BRANCHED` | 0 | 1 | 0/0 |
| `settled__editSettled` | `page` | `/settled/editSettled` | 商会入驻 > 编辑商会 | `BRANCHED` | 2 | 0 | 1/0 |
| `settled__settledBranch` | `page` | `/settled/settledBranch` | 商会入驻 > 商会入驻审核 | `BRANCHED` | 4 | 0 | 0/1 |
| `settled__settledClass` | `page` | `/settled/settledClass` | 商会入驻 > 商会分类 | `COMPLEX` | 7 | 1 | 1/1 |
| `settled__settledList` | `page` | `/settled/settledList` | 商会入驻 > 商会入驻列表 | `BRANCHED` | 2 | 0 | 0/1 |
| `settled__settledMemberAdd` | `page` | `/settled/settledMemberAdd` | 商会入驻 > 入驻商会会员编辑 | `BRANCHED` | 0 | 1 | 2/0 |
| `settled__settledMemberApply` | `page` | `/settled/settledMemberApply` | 商会入驻 > 企业入驻审核 | `BRANCHED` | 0 | 1 | 0/0 |
| `settled__settledMemberList` | `page` | `/settled/settledMemberList` | 商会入驻 > 企业入驻列表 | `COMPLEX` | 6 | 2 | 0/9 |
