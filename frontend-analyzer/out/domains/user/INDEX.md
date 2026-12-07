# 菜单域索引与确定性导航图：`user`

- 路由总数：**59**（page=57 / layout=1 / redirect=1）
- 跨页跳转边：**102**（已解析目标路由：74）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `user` | `layout` | `/user` | 会员管理 | `BRANCHED` | 0 | 1 | 0/1 |
| `user__AuditUser` | `page` | `/user/AuditUser` | 会员管理 > 会员申请 | `BRANCHED` | 5 | 3 | 4/0 |
| `user__JobSetting` | `page` | `/user/JobSetting` | 会员管理 > 会员等级 | `COMPLEX` | 15 | 2 | 0/5 |
| `user__JoinReview` | `page` | `/user/JoinReview` | 会员管理 > 入会审核 | `COMPLEX` | 10 | 6 | 0/8 |
| `user__MemberAdd` | `page` | `/user/MemberAdd` | 会员管理 > 添加会员 | `COMPLEX` | 6 | 4 | 1/4 |
| `user__MemberField` | `page` | `/user/MemberField` | 会员管理 > 会员字段 | `BRANCHED` | 1 | 2 | 2/0 |
| `user__MemberList` | `page` | `/user/MemberList` | 会员管理 > 会员列表 | `COMPLEX` | 33 | 12 | 3/7 |
| `user__MemberMap` | `page` | `/user/MemberMap` | 会员管理 > 会员地图 | `BRANCHED` | 5 | 1 | 0/0 |
| `user__MemberNo` | `page` | `/user/MemberNo` | 会员管理 > 会员编号 | `COMPLEX` | 17 | 1 | 2/2 |
| `user__MemberNoTag` | `page` | `/user/MemberNoTag` | 会员管理 > 编号标签 | `BRANCHED` | 0 | 1 | 1/0 |
| `user__OrgModify` | `page` | `/user/OrgModify` | 会员管理 > 编辑组织架构 | `BRANCHED` | 4 | 0 | 12/0 |
| `user__OrgSetting` | `page` | `/user/OrgSetting` | 会员管理 > 会员大会 | `COMPLEX` | 13 | 1 | 0/9 |
| `user__active` | `page` | `/user/active` | 会员管理 > 会员积分 | `BRANCHED` | 2 | 2 | 0/3 |
| `user__activeDetail` | `page` | `/user/activeDetail` | 会员管理 > 积分详情 | `COMPLEX` | 7 | 1 | 1/1 |
| `user__applyOfferFormList` | `page` | `/user/applyOfferFormList` | 会员管理 > 任职申请字段 | `BRANCHED` | 4 | 1 | 2/0 |
| `user__archives` | `page` | `/user/archives` | 会员管理 > 会员档案 | `BRANCHED` | 2 | 0 | 1/0 |
| `user__assessList` | `page` | `/user/assessList` | 会员管理 > 会员诚信 | `BRANCHED` | 2 | 1 | 0/3 |
| `user__assessNorm` | `page` | `/user/assessNorm` | 会员管理 > 评审指标 | `COMPLEX` | 10 | 0 | 1/1 |
| `user__assessResult` | `page` | `/user/assessResult` | 会员管理 > 评审结果 | `SIMPLE_CRUD` | 1 | 0 | 1/2 |
| `user__auditDepartApply` | `page` | `/user/auditDepartApply` | 会员管理 > 退会申请 | `BRANCHED` | 2 | 3 | 2/1 |
| `user__auditMemberChange` | `page` | `/user/auditMemberChange` | 会员管理 > 变更审核 | `COMPLEX` | 7 | 1 | 0/1 |
| `user__auditMemberOffer` | `page` | `/user/auditMemberOffer` | 会员管理 > 任职申请 | `COMPLEX` | 5 | 7 | 0/4 |
| `user__auditOffer` | `page` | `/user/auditOffer` | 会员管理 > 任职申请详细 | `BRANCHED` | 2 | 4 | 8/0 |
| `user__branchDetail` | `page` | `/user/branchDetail` | 会员管理 > 分支机构详情 | `COMPLEX` | 11 | 0 | 0/3 |
| `user__classHourDetail` | `page` | `/user/classHourDetail` | 会员管理 > 学时详情 | `BRANCHED` | 5 | 1 | 0/1 |
| `user__committeeUserList` | `page` | `/user/committeeUserList` | 会员管理 > 专委会关注 | `BRANCHED` | 3 | 3 | 1/0 |
| `user__contactsTag` | `page` | `/user/contactsTag` | 会员管理 > 联络人分类 | `BRANCHED` | 0 | 1 | 0/0 |
| `user__depart` | `page` | `/user/depart` | 会员管理 > 退会会员 | `COMPLEX` | 6 | 1 | 0/1 |
| `user__departExList` | `page` | `/user/departExList` | 会员管理 > 退会字段配置 | `COMPLEX` | 10 | 1 | 1/1 |
| `user__departPreface` | `page` | `/user/departPreface` | 会员管理 > 退会申请前言 | `BRANCHED` | 1 | 1 | 1/0 |
| `user__industry` | `page` | `/user/industry` | 会员管理 > 行业列表 | `BRANCHED` | 0 | 1 | 4/0 |
| `user__joinExList` | `page` | `/user/joinExList` | 会员管理 > 入会申请配置 | `COMPLEX` | 10 | 1 | 1/1 |
| `user__joinList` | `page` | `/user/joinList` | 会员管理 > 参评人员 | `BRANCHED` | 2 | 0 | 1/1 |
| `user__latestNews` | `page` | `/user/latestNews` | 会员管理 > 最新动态 | `BRANCHED` | 2 | 0 | 0/0 |
| `user__memberFollowList` | `page` | `/user/memberFollowList` | 会员管理 > 跟进记录 | `BRANCHED` | 5 | 4 | 0/3 |
| `user__memberFollowType` | `page` | `/user/memberFollowType` | 会员管理 > 跟进分类 | `BRANCHED` | 3 | 0 | 6/1 |
| `user__memberFollowUserList` | `page` | `/user/memberFollowUserList` | 会员管理 > 跟进记录历史 | `BRANCHED` | 3 | 2 | 4/2 |
| `user__memberLabel` | `page` | `/user/memberLabel` | 会员管理 > 会员标签 | `BRANCHED` | 0 | 1 | 0/0 |
| `user__memberOfferAdd` | `page` | `/user/memberOfferAdd` | 会员管理 > 添加任职 | `BRANCHED` | 3 | 3 | 2/3 |
| `user__memberOfferField` | `redirect` | `/user/memberOfferField` | 会员管理 > 任职字段 | `TRIVIAL` | 0 | 0 | 0/1 |
| `user__memberOfferList` | `page` | `/user/memberOfferList` | 会员管理 > 任职列表 | `COMPLEX` | 12 | 6 | 0/5 |
| `user__memberOfferView` | `page` | `/user/memberOfferView` | 会员管理 > 任职视图 | `COMPLEX` | 7 | 5 | 4/5 |
| `user__memberSupplementAudit` | `page` | `/user/memberSupplementAudit` | 会员管理 > 会员信息补录审核 | `BRANCHED` | 3 | 2 | 1/0 |
| `user__memberView` | `page` | `/user/memberView` | 会员管理 > 会员视图 | `COMPLEX` | 15 | 20 | 9/8 |
| `user__modifyrecord` | `page` | `/user/modifyrecord` | 会员管理 > 修改记录 | `BRANCHED` | 3 | 0 | 1/1 |
| `user__offerNoRule` | `page` | `/user/offerNoRule` | 会员管理 > 任职编号规则 | `BRANCHED` | 0 | 1 | 2/0 |
| `user__pastMember` | `page` | `/user/pastMember` | 会员管理 > 历届会员 | `COMPLEX` | 5 | 3 | 1/5 |
| `user__pastMemberAdd` | `page` | `/user/pastMemberAdd` | 会员管理 > 历届会员编辑 | `COMPLEX` | 7 | 0 | 2/0 |
| `user__pastMemberCat` | `page` | `/user/pastMemberCat` | 会员管理 > 历届会员查看 | `COMPLEX` | 7 | 0 | 1/0 |
| `user__pointRules` | `page` | `/user/pointRules` | 会员管理 > 积分规则 | `BRANCHED` | 3 | 0 | 1/0 |
| `user__preface` | `page` | `/user/preface` | 会员管理 > 入会申请前言 | `BRANCHED` | 2 | 1 | 1/0 |
| `user__relationList` | `page` | `/user/relationList` | 会员管理 > 会员关系 | `BRANCHED` | 5 | 1 | 0/0 |
| `user__remind` | `page` | `/user/remind` | 会员管理 > 生日提醒 | `BRANCHED` | 5 | 1 | 0/1 |
| `user__roleList` | `page` | `/user/roleList` | 会员管理 > 角色权限 | `COMPLEX` | 6 | 0 | 1/0 |
| `user__sessionSet` | `page` | `/user/sessionSet` | 会员管理 > 届数设置 | `COMPLEX` | 4 | 0 | 11/4 |
| `user__setDepartEx` | `page` | `/user/setDepartEx` | 会员管理 > 退会字段配置 | `COMPLEX` | 6 | 1 | 0/1 |
| `user__setJoinEx` | `page` | `/user/setJoinEx` | 会员管理 > 入会申请配置 | `COMPLEX` | 6 | 1 | 1/1 |
| `user__userChangelogs` | `page` | `/user/userChangelogs` | 会员管理 > 用户更新日志 | `BRANCHED` | 3 | 1 | 0/1 |
| `user__visitQuestion` | `page` | `/user/visitQuestion` | 会员管理 > 题目配置 | `BRANCHED` | 1 | 1 | 0/0 |
