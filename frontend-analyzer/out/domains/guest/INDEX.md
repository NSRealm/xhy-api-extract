# 菜单域索引与确定性导航图：`guest`

- 路由总数：**21**（page=20 / layout=1 / redirect=0）
- 跨页跳转边：**34**（已解析目标路由：22）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `guest` | `layout` | `/guest` | 用户管理 | `BRANCHED` | 0 | 1 | 0/0 |
| `guest__companyList` | `page` | `/guest/companyList` | 用户管理 > 单位列表 | `COMPLEX` | 9 | 2 | 1/6 |
| `guest__companyParty` | `page` | `/guest/companyParty` | 用户管理 > 党支部信息 | `BRANCHED` | 5 | 0 | 1/1 |
| `guest__companyPractitionerWrapper` | `page` | `/guest/companyPractitionerWrapper` | 用户管理 > 单位从业人员 | `BRANCHED` | 0 | 1 | 1/1 |
| `guest__companyUpdate` | `page` | `/guest/companyUpdate` | 用户管理 > 单位编辑 | `BRANCHED` | 3 | 3 | 1/0 |
| `guest__personalReview` | `page` | `/guest/personalReview` | 用户管理 > 从业人员评价 | `BRANCHED` | 2 | 1 | 2/0 |
| `guest__practiceCompanyField` | `page` | `/guest/practiceCompanyField` | 用户管理 > 从业机构字段 | `BRANCHED` | 0 | 1 | 0/1 |
| `guest__practiceCompanyList` | `page` | `/guest/practiceCompanyList` | 用户管理 > 从业机构 | `BRANCHED` | 0 | 1 | 0/0 |
| `guest__practiceCompanyType` | `page` | `/guest/practiceCompanyType` | 用户管理 > 从业机构类型 | `BRANCHED` | 0 | 1 | 1/0 |
| `guest__practiceCompanyUpdate` | `page` | `/guest/practiceCompanyUpdate` | 用户管理 > 从业机构详情 | `COMPLEX` | 14 | 6 | 1/5 |
| `guest__practitionerChange` | `page` | `/guest/practitionerChange` | 用户管理 > 执业登记 | `COMPLEX` | 8 | 3 | 1/3 |
| `guest__practitionerFormTabs` | `page` | `/guest/practitionerFormTabs` | 用户管理 > 从业字段 | `BRANCHED` | 1 | 2 | 0/3 |
| `guest__practitionerList` | `page` | `/guest/practitionerList` | 用户管理 > 从业人员 | `COMPLEX` | 12 | 6 | 0/8 |
| `guest__practitionerType` | `page` | `/guest/practitionerType` | 用户管理 > 从业类型 | `COMPLEX` | 7 | 3 | 0/1 |
| `guest__practitionerUpdate` | `page` | `/guest/practitionerUpdate` | 用户管理 > 从业人员编辑 | `COMPLEX` | 6 | 5 | 2/0 |
| `guest__regType` | `page` | `/guest/regType` | 用户管理 > 执业岗位 | `BRANCHED` | 2 | 0 | 1/0 |
| `guest__registrationNoRule` | `page` | `/guest/registrationNoRule` | 用户管理 > 登记编号规则 | `BRANCHED` | 0 | 1 | 1/0 |
| `guest__reviewSettings` | `page` | `/guest/reviewSettings` | 用户管理 > 评价指标设置 | `BRANCHED` | 4 | 1 | 1/0 |
| `guest__staffList` | `page` | `/guest/staffList` | 用户管理 > 员工列表 | `BRANCHED` | 0 | 1 | 1/0 |
| `guest__userList` | `page` | `/guest/userList` | 用户管理 > 个人列表 | `COMPLEX` | 10 | 6 | 0/5 |
| `guest__userUpdate` | `page` | `/guest/userUpdate` | 用户管理 > 个人编辑 | `BRANCHED` | 3 | 3 | 2/0 |
