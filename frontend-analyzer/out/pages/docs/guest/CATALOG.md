# 前端页面行为说明目录：`guest`

已渲染 **21** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [guest](guest.md) | `/guest` | 用户管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/guest`（菜单分组「用户管理」），挂载共享布局组件 `comp__views__Home`（`src/views/ |
| [guest__companyList](guest__companyList.md) | `/guest/companyList` | 用户管理 > 单位列表 | `COMPLEX` | `llm` | 9 | 「单位列表」页（/guest/companyList）挂在「用户管理 -> 单位列表」下，是秘书处维护单位会员与非会员单位基础数据的列表工作 |
| [guest__companyParty](guest__companyParty.md) | `/guest/companyParty` | 用户管理 > 党支部信息 | `COMPLEX` | `llm` | 7 | 「党支部信息」页（/guest/companyParty）位于「用户管理 -> 党支部信息」，用于按协会维度维护单位党支部（党支部名称、所属 |
| [guest__companyPractitionerWrapper](guest__companyPractitionerWrapper.md) | `/guest/companyPractitionerWrapper` | 用户管理 > 单位从业人员 | `BRANCHED` | `llm` | 0 | 「单位从业人员」页（/guest/companyPractitionerWrapper）位于「用户管理 -> 单位从业人员」，是单位维度从业 |
| [guest__companyUpdate](guest__companyUpdate.md) | `/guest/companyUpdate` | 用户管理 > 单位编辑 | `BRANCHED` | `llm` | 3 | 「单位编辑」页（/guest/companyUpdate，路由名 companyUpdate）挂在「用户管理 -> 单位编辑」下，是协会后台 |
| [guest__personalReview](guest__personalReview.md) | `/guest/personalReview` | 用户管理 > 从业人员评价 | `BRANCHED` | `llm` | 2 | 「从业人员评价」页（/guest/personalReview，路由名 personalReview）位于「用户管理 -> 从业人员评价」， |
| [guest__practiceCompanyField](guest__practiceCompanyField.md) | `/guest/practiceCompanyField` | 用户管理 > 从业机构字段 | `BRANCHED` | `llm` | 0 | 「从业机构字段」页（/guest/practiceCompanyField，路由名 practiceCompanyField）位于「用户管理 |
| [guest__practiceCompanyList](guest__practiceCompanyList.md) | `/guest/practiceCompanyList` | 用户管理 > 从业机构 | `BRANCHED` | `llm` | 0 | 「从业机构」页（/guest/practiceCompanyList）位于「用户管理 → 从业机构」，是一个薄壳容器页：本页模板只有一行 < |
| [guest__practiceCompanyType](guest__practiceCompanyType.md) | `/guest/practiceCompanyType` | 用户管理 > 从业机构类型 | `BRANCHED` | `llm` | 0 | 「从业机构类型」页（/guest/practiceCompanyType）位于「用户管理 → 从业机构类型」，是薄壳容器页：本页模板只有一行 |
| [guest__practiceCompanyUpdate](guest__practiceCompanyUpdate.md) | `/guest/practiceCompanyUpdate` | 用户管理 > 从业机构详情 | `COMPLEX` | `llm` | 14 | 「从业机构详情」页（/guest/practiceCompanyUpdate）位于「用户管理 → 从业机构详情」，一个路由同时承担从业机构的 |
| [guest__practitionerChange](guest__practitionerChange.md) | `/guest/practitionerChange` | 用户管理 > 执业登记 | `COMPLEX` | `llm` | 8 | 「执业登记」页（/guest/practitionerChange，菜单归属「用户管理 -> 执业登记」）是执业人员从业登记记录的管理工作台 |
| [guest__practitionerFormTabs](guest__practitionerFormTabs.md) | `/guest/practitionerFormTabs` | 用户管理 > 从业字段 | `BRANCHED` | `llm` | 1 | 「从业字段」页（/guest/practitionerFormTabs，菜单归属「用户管理 -> 从业字段」）是配置从业类型字段的表单容器： |
| [guest__practitionerList](guest__practitionerList.md) | `/guest/practitionerList` | 用户管理 > 从业人员 | `COMPLEX` | `llm` | 12 | 「从业人员」页（/guest/practitionerList）位于左侧导航「用户管理 -> 从业人员」，该 .vue 为 /guest/p |
| [guest__practitionerType](guest__practitionerType.md) | `/guest/practitionerType` | 用户管理 > 从业类型 | `COMPLEX` | `llm` | 9 | 「从业类型」页（/guest/practitionerType）位于左侧导航「用户管理 -> 从业类型」，维护从业域的人员/机构类型及其从业 |
| [guest__practitionerUpdate](guest__practitionerUpdate.md) | `/guest/practitionerUpdate` | 用户管理 > 从业人员编辑 | `COMPLEX` | `llm` | 6 | 「从业人员编辑」页（/guest/practitionerUpdate，菜单归属「用户管理 -> 从业人员编辑」）是单个从业人员的资料与执业 |
| [guest__registrationNoRule](guest__registrationNoRule.md) | `/guest/registrationNoRule` | 用户管理 > 登记编号规则 | `BRANCHED` | `llm` | 0 | 「登记编号规则」页（/guest/registrationNoRule，菜单归属「用户管理 -> 登记编号规则」）是空壳路由页：模板仅一行  |
| [guest__regType](guest__regType.md) | `/guest/regType` | 用户管理 > 执业岗位 | `BRANCHED` | `llm` | 4 | 「执业岗位」页（/guest/regType，菜单归属「用户管理 -> 执业岗位」）是某一从业类型下执业岗位（登记类型）的维护列表：顶部展示 |
| [guest__reviewSettings](guest__reviewSettings.md) | `/guest/reviewSettings` | 用户管理 > 评价指标设置 | `BRANCHED` | `llm` | 4 | 「评价指标设置」页（/guest/reviewSettings）位于「用户管理 -> 评价指标设置」，用于给每个从业类型绑定评价指标表单并维 |
| [guest__staffList](guest__staffList.md) | `/guest/staffList` | 用户管理 > 员工列表 | `BRANCHED` | `llm` | 0 | 「员工列表」页（/guest/staffList）位于「用户管理 -> 员工列表」，是查询单个单位下员工清单的壳页面：本页自身不发起任何后端 |
| [guest__userList](guest__userList.md) | `/guest/userList` | 用户管理 > 个人列表 | `COMPLEX` | `llm` | 10 | 「个人列表」页（/guest/userList）位于「用户管理 -> 个人列表」，是协会个人用户（会员 / 专家 / 非会员 / 员工身份） |
| [guest__userUpdate](guest__userUpdate.md) | `/guest/userUpdate` | 用户管理 > 个人编辑 | `BRANCHED` | `llm` | 3 | 「个人编辑」页（/guest/userUpdate）位于「用户管理 -> 个人编辑」，是秘书处录入或修改个人会员资料的表单页。同一个路由用  |
