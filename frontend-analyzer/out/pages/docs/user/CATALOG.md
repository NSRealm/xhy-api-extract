# 前端页面行为说明目录：`user`

已渲染 **59** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [user](user.md) | `/user` | 会员管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/user`（菜单分组「会员管理」），挂载共享布局组件 `comp__views__Home`（`src/views/H |
| [user__active](user__active.md) | `/user/active` | 会员管理 > 会员积分 | `BRANCHED` | `llm` | 2 | 该页面为「会员管理 / 会员积分」列表页（`/user/active`），静态路由标记 `meta.hidden: true` 且受后端 ` |
| [user__activeDetail](user__activeDetail.md) | `/user/activeDetail` | 会员管理 > 积分详情 | `COMPLEX` | `llm` | 7 | 该页面为「会员管理 / 积分详情」子页（`/user/activeDetail`），静态配置 `meta.hidden: true` 不在左 |
| [user__applyOfferFormList](user__applyOfferFormList.md) | `/user/applyOfferFormList` | 会员管理 > 任职申请字段 | `BRANCHED` | `llm` | 4 | 该页面为「会员管理 / 任职申请字段」配置页（`/user/applyOfferFormList`），静态配置 `meta.hidden:  |
| [user__archives](user__archives.md) | `/user/archives` | 会员管理 > 会员档案 | `BRANCHED` | `llm` | 2 | 该页面为「会员管理 / 会员档案」隐藏子页（`/user/archives`），静态配置 `meta.hidden: true` 不展示在左 |
| [user__assessList](user__assessList.md) | `/user/assessList` | 会员管理 > 会员诚信 | `BRANCHED` | `llm` | 2 | 该页面为「会员管理 / 会员诚信」评审记录列表页（`/user/assessList`），左侧菜单显隐受后端 `res.path` 控制，路 |
| [user__assessNorm](user__assessNorm.md) | `/user/assessNorm` | 会员管理 > 评审指标 | `COMPLEX` | `llm` | 10 | 该页面为「会员管理 / 评审指标」配置页（`/user/assessNorm`），静态配置 `meta.hidden: true` 不在左侧 |
| [user__assessResult](user__assessResult.md) | `/user/assessResult` | 会员管理 > 评审结果 | `SIMPLE_CRUD` | `llm` | 1 | 该页面为「会员管理 / 评审结果」只读明细页（`/user/assessResult`），静态路由配置 `meta.hidden: true |
| [user__auditDepartApply](user__auditDepartApply.md) | `/user/auditDepartApply` | 会员管理 > 退会申请 | `BRANCHED` | `llm` | 2 | 该页面为「会员管理 / 退会申请」审核与详情查看页（`/user/auditDepartApply`），静态配置 `meta.hidden: |
| [user__auditMemberChange](user__auditMemberChange.md) | `/user/auditMemberChange` | 会员管理 > 变更审核 | `COMPLEX` | `llm` | 7 | 「变更审核」页面位于「会员管理 → 变更审核」（路由 `/user/auditMemberChange`），用于在左侧菜单隐藏态下审核会员提 |
| [user__auditMemberOffer](user__auditMemberOffer.md) | `/user/auditMemberOffer` | 会员管理 > 任职申请 | `COMPLEX` | `llm` | 5 | 该页面为「会员管理 / 任职申请」审核列表页（`/user/auditMemberOffer`），左侧菜单显隐受后端 `res.path`  |
| [user__auditOffer](user__auditOffer.md) | `/user/auditOffer` | 会员管理 > 任职申请详细 | `BRANCHED` | `llm` | 2 | 该页面为「会员管理 / 任职申请详细」审核与查看页（`/user/auditOffer`），静态路由配置 `meta.hidden: tru |
| [user__AuditUser](user__AuditUser.md) | `/user/AuditUser` | 会员管理 > 会员申请 | `BRANCHED` | `llm` | 5 | 该页面为「会员管理 / 会员申请」详情与审核页（`/user/AuditUser`），静态路由配置 `meta.hidden: true`  |
| [user__branchDetail](user__branchDetail.md) | `/user/branchDetail` | 会员管理 > 分支机构详情 | `COMPLEX` | `llm` | 11 | 该页面为「会员管理 / 分支机构详情」隐藏子页（`/user/branchDetail`），静态配置 `meta.hidden: true` |
| [user__classHourDetail](user__classHourDetail.md) | `/user/classHourDetail` | 会员管理 > 学时详情 | `BRANCHED` | `llm` | 5 | 该页面为「会员管理 / 学时详情」子页（`/user/classHourDetail`，同时支持通过 `embedded` prop 嵌入学 |
| [user__committeeUserList](user__committeeUserList.md) | `/user/committeeUserList` | 会员管理 > 专委会关注 | `BRANCHED` | `llm` | 3 | 该页面为「会员管理 / 专委会关注」（`/user/committeeUserList`），左侧菜单显隐受后端 `res.path` 控制， |
| [user__contactsTag](user__contactsTag.md) | `/user/contactsTag` | 会员管理 > 联络人分类 | `BRANCHED` | `llm` | 0 | 该页面为「会员管理 / 联络人分类」页面（`/user/contactsTag`），路由静态配置了 `meta.hidden: true`  |
| [user__depart](user__depart.md) | `/user/depart` | 会员管理 > 退会会员 | `COMPLEX` | `llm` | 6 | 该页面为「会员管理 / 退会会员」列表页（`/user/depart`），静态路由配置 `meta.hidden: true` 且受后端 ` |
| [user__departExList](user__departExList.md) | `/user/departExList` | 会员管理 > 退会字段配置 | `COMPLEX` | `llm` | 10 | 该页面为「会员管理 / 退会字段配置」列表页（`/user/departExList`），静态路由配置 `meta.hidden: true |
| [user__departPreface](user__departPreface.md) | `/user/departPreface` | 会员管理 > 退会申请前言 | `BRANCHED` | `llm` | 1 | 该页面为「会员管理 / 退会申请前言」（`/user/departPreface`），静态路由标记 `meta.hidden: true`  |
| [user__industry](user__industry.md) | `/user/industry` | 会员管理 > 行业列表 | `BRANCHED` | `llm` | 0 | 该页面为「会员管理 / 行业列表」隐藏子页（`/user/industry`），静态路由声明 `meta.hidden: true` 不在左 |
| [user__JobSetting](user__JobSetting.md) | `/user/JobSetting` | 会员管理 > 会员等级 | `COMPLEX` | `llm` | 15 | 「会员等级」页面位于「会员管理 → 会员等级」（路由 `/user/JobSetting`），与「任职职务」（`orgJobSetting` |
| [user__joinExList](user__joinExList.md) | `/user/joinExList` | 会员管理 > 入会申请配置 | `COMPLEX` | `llm` | 10 | 该页面为「会员管理 / 入会申请配置」（`/user/joinExList`），静态路由标记 `meta.hidden: true` 不在左 |
| [user__joinList](user__joinList.md) | `/user/joinList` | 会员管理 > 参评人员 | `BRANCHED` | `llm` | 2 | 该页面为「会员管理 / 参评人员」隐藏子页（`/user/joinList`），静态配置 `meta.hidden: true` 不在左侧导 |
| [user__JoinReview](user__JoinReview.md) | `/user/JoinReview` | 会员管理 > 入会审核 | `COMPLEX` | `llm` | 10 | 「入会审核」页面位于「会员管理 → 入会审核」（路由 `/user/JoinReview`），是协会及分支机构处理入会申请审批、多维筛选、代 |
| [user__latestNews](user__latestNews.md) | `/user/latestNews` | 会员管理 > 最新动态 | `BRANCHED` | `llm` | 2 | 该页面为「会员管理 / 最新动态」子页（`/user/latestNews`），静态配置 `meta.hidden: true` 不在左侧导 |
| [user__MemberAdd](user__MemberAdd.md) | `/user/MemberAdd` | 会员管理 > 添加会员 | `COMPLEX` | `llm` | 6 | 「添加会员」页（/user/MemberAdd）为隐藏路由页，通过上游页面携带 query 参数 memberType（1=个人会员、2=单 |
| [user__MemberField](user__MemberField.md) | `/user/MemberField` | 会员管理 > 会员字段 | `BRANCHED` | `llm` | 1 | 「会员字段」页（/user/MemberField）位于「会员管理 -> 会员字段」，是协会自定义个人会员与单位会员信息表单字段的壳容器页面 |
| [user__memberFollowList](user__memberFollowList.md) | `/user/memberFollowList` | 会员管理 > 跟进记录 | `BRANCHED` | `llm` | 5 | 该页面为「会员管理 / 跟进记录」管理列表页（`/user/memberFollowList`），静态路由配置 `meta.hidden:  |
| [user__memberFollowType](user__memberFollowType.md) | `/user/memberFollowType` | 会员管理 > 跟进分类 | `BRANCHED` | `llm` | 3 | 该页面为「会员管理 / 跟进分类」管理列表页（`/user/memberFollowType`），静态路由配置 `meta.hidden:  |
| [user__memberFollowUserList](user__memberFollowUserList.md) | `/user/memberFollowUserList` | 会员管理 > 跟进记录历史 | `BRANCHED` | `llm` | 3 | 该页面为「会员管理 / 跟进记录历史」子页（`/user/memberFollowUserList`），静态配置 `meta.hidden: |
| [user__memberLabel](user__memberLabel.md) | `/user/memberLabel` | 会员管理 > 会员标签 | `BRANCHED` | `llm` | 0 | 该页面为「会员管理 / 会员标签」纯包装页（`/user/memberLabel`），静态路由配置 `meta.hidden: true`  |
| [user__MemberList](user__MemberList.md) | `/user/MemberList` | 会员管理 > 会员列表 | `COMPLEX` | `llm` | 33 | 「会员列表」页面位于「会员管理 → 会员列表」（路由 `/user/MemberList`），是会员全生命周期运营核心列表页，集成折叠子组件 |
| [user__MemberMap](user__MemberMap.md) | `/user/MemberMap` | 会员管理 > 会员地图 | `BRANCHED` | `llm` | 5 | 该页面为「会员管理 / 会员地图」（`/user/MemberMap`），左侧菜单显隐受后端 `res.path` 动态控制，路由守卫不按后 |
| [user__MemberNo](user__MemberNo.md) | `/user/MemberNo` | 会员管理 > 会员编号 | `COMPLEX` | `llm` | 17 | 「会员编号」页（/user/MemberNo）位于「会员管理 -> 会员编号」，用于配置协会会员编号生成规则（个人单位统一编号或分开编号）， |
| [user__MemberNoTag](user__MemberNoTag.md) | `/user/MemberNoTag` | 会员管理 > 编号标签 | `BRANCHED` | `llm` | 0 | 该页面为「会员管理 / 编号标签」页面（`/user/MemberNoTag`），左侧菜单显隐受后端 `res.path` 控制，路由直达仅 |
| [user__memberOfferAdd](user__memberOfferAdd.md) | `/user/memberOfferAdd` | 会员管理 > 添加任职 | `BRANCHED` | `llm` | 3 | 该页面为「会员管理 / 添加任职」表单页（`/user/memberOfferAdd`），静态路由配置 `meta.hidden: true |
| [user__memberOfferField](user__memberOfferField.md) | `/user/memberOfferField` | 会员管理 > 任职字段 | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/user/memberOfferField`（所属域 `user`），访问后由 Vue Router 自动重定向至 `/f |
| [user__memberOfferList](user__memberOfferList.md) | `/user/memberOfferList` | 会员管理 > 任职列表 | `COMPLEX` | `llm` | 12 | 该页面为「会员管理 / 任职列表」综合管理页（`/user/memberOfferList`），左侧菜单显隐由后端 `res.path` 控 |
| [user__memberOfferView](user__memberOfferView.md) | `/user/memberOfferView` | 会员管理 > 任职视图 | `COMPLEX` | `llm` | 7 | 该页面为「会员管理 / 任职视图」详情与编辑页（`/user/memberOfferView`），静态路由配置 `meta.hidden:  |
| [user__memberSupplementAudit](user__memberSupplementAudit.md) | `/user/memberSupplementAudit` | 会员管理 > 会员信息补录审核 | `BRANCHED` | `llm` | 3 | 该页面为「会员管理 / 会员信息补录审核」列表页（`/user/memberSupplementAudit`），静态配置 `meta.hid |
| [user__memberView](user__memberView.md) | `/user/memberView` | 会员管理 > 会员视图 | `COMPLEX` | `llm` | 15 | 「会员视图」页（/user/memberView）为隐藏详情页（meta.hidden: true、meta.forceRefresh: t |
| [user__modifyrecord](user__modifyrecord.md) | `/user/modifyrecord` | 会员管理 > 修改记录 | `BRANCHED` | `llm` | 3 | 该页面为「会员管理 / 修改记录」隐藏子页（`/user/modifyrecord`），静态配置 `meta.hidden: true` 不 |
| [user__offerNoRule](user__offerNoRule.md) | `/user/offerNoRule` | 会员管理 > 任职编号规则 | `BRANCHED` | `llm` | 0 | 该页面为「会员管理 / 任职编号规则」隐藏子页（`/user/offerNoRule`），静态配置 `meta.hidden: true`  |
| [user__OrgModify](user__OrgModify.md) | `/user/OrgModify` | 会员管理 > 编辑组织架构 | `BRANCHED` | `llm` | 4 | 该页面为「会员管理 / 编辑组织架构」的新增与编辑表单页（`/user/OrgModify`），静态路由标记 `meta.hidden: t |
| [user__OrgSetting](user__OrgSetting.md) | `/user/OrgSetting` | 会员管理 > 会员大会 | `COMPLEX` | `llm` | 13 | 该页面为「会员管理 / 会员大会」（`/user/OrgSetting`），左侧菜单显隐受后端 `res.path` 控制，路由守卫不按后端 |
| [user__pastMember](user__pastMember.md) | `/user/pastMember` | 会员管理 > 历届会员 | `COMPLEX` | `llm` | 5 | 该页面为「会员管理 / 历届会员」列表页（`/user/pastMember`），左侧菜单显隐受后端 `res.path` 动态控制，路由直 |
| [user__pastMemberAdd](user__pastMemberAdd.md) | `/user/pastMemberAdd` | 会员管理 > 历届会员编辑 | `COMPLEX` | `llm` | 7 | 该页面为「会员管理 / 历届会员编辑」新增/编辑表单页（`/user/pastMemberAdd`），左侧菜单显隐受后端 `res.path |
| [user__pastMemberCat](user__pastMemberCat.md) | `/user/pastMemberCat` | 会员管理 > 历届会员查看 | `COMPLEX` | `llm` | 7 | 该页面为「会员管理 / 历届会员查看」只读详情页（`/user/pastMemberCat`），左侧菜单显隐由后端 `res.path` 控 |
| [user__pointRules](user__pointRules.md) | `/user/pointRules` | 会员管理 > 积分规则 | `BRANCHED` | `llm` | 3 | 「积分规则」页面位于「会员管理 → 积分规则」（路由 `/user/pointRules`），用于管理用户积分、会员积分与专家积分三类积分规 |
| [user__preface](user__preface.md) | `/user/preface` | 会员管理 > 入会申请前言 | `BRANCHED` | `llm` | 2 | 该页面为「会员管理 / 入会申请前言」（`/user/preface`），静态路由标记 `meta.hidden: true` 不在左侧导航 |
| [user__relationList](user__relationList.md) | `/user/relationList` | 会员管理 > 会员关系 | `BRANCHED` | `llm` | 5 | 该页面为「会员管理 / 会员关系」管理页（`/user/relationList`），左侧菜单显隐受后端 `res.path` 动态控制，路 |
| [user__remind](user__remind.md) | `/user/remind` | 会员管理 > 生日提醒 | `BRANCHED` | `llm` | 5 | 该页面为「会员管理 / 生日提醒」列表页（`/user/remind`），静态路由配置 `meta.hidden: true` 且受后端 ` |
| [user__roleList](user__roleList.md) | `/user/roleList` | 会员管理 > 角色权限 | `COMPLEX` | `llm` | 6 | 「角色权限」页（/user/roleList）位于「会员管理 -> 角色权限」，提供「会员权限」与「会员单位员工权限」两个主页签，分别配置小 |
| [user__sessionSet](user__sessionSet.md) | `/user/sessionSet` | 会员管理 > 届数设置 | `COMPLEX` | `llm` | 4 | 该页面为「会员管理 / 届数设置」管理页（`/user/sessionSet`），静态路由配置 `meta.hidden: true` 不在 |
| [user__setDepartEx](user__setDepartEx.md) | `/user/setDepartEx` | 会员管理 > 退会字段配置 | `COMPLEX` | `llm` | 6 | 该页面为「会员管理 / 退会字段配置」隐藏子页（`/user/setDepartEx`），静态配置 `meta.hidden: true`  |
| [user__setJoinEx](user__setJoinEx.md) | `/user/setJoinEx` | 会员管理 > 入会申请配置 | `COMPLEX` | `llm` | 6 | 该页面为「会员管理 / 入会申请配置」（`/user/setJoinEx`），静态路由标记 `meta.hidden: true` 不在左侧 |
| [user__userChangelogs](user__userChangelogs.md) | `/user/userChangelogs` | 会员管理 > 用户更新日志 | `BRANCHED` | `llm` | 3 | 该页面为「会员管理 / 用户更新日志」（`/user/userChangelogs`），静态路由标记 `meta.hidden: true` |
| [user__visitQuestion](user__visitQuestion.md) | `/user/visitQuestion` | 会员管理 > 题目配置 | `BRANCHED` | `llm` | 1 | 该页面为「会员管理 / 题目配置」走访表单配置包装页（`/user/visitQuestion`），静态路由配置 `meta.hidden: |
