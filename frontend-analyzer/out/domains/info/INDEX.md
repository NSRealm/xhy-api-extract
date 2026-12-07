# 菜单域索引与确定性导航图：`info`

- 路由总数：**4**（page=3 / layout=1 / redirect=0）
- 跨页跳转边：**4**（已解析目标路由：1）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `info` | `layout` | `/info` | 协会信息 | `BRANCHED` | 0 | 1 | 0/0 |
| `info__operateRecord` | `page` | `/info/operateRecord` | 协会信息 > 操作日志 | `SIMPLE_CRUD` | 1 | 0 | 0/1 |
| `info__smsSendCollect` | `page` | `/info/smsSendCollect` | 协会信息 > 短信发送统计 | `BRANCHED` | 4 | 0 | 0/2 |
| `info__visitLog` | `page` | `/info/visitLog` | 协会信息 > 访问日志 | `BRANCHED` | 2 | 0 | 0/1 |
