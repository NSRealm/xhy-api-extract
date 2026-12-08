# 前后端契约对账与漂移审计报告（Phase 1 确定性基线）

- **前端源码指纹**：`sha256:8fb2625c92a58d72a9e22191699329ae955171ea5bb79e4f59c322fbe896130e`
- **后端锁定快照**：`v1.0.0` / `58a58908db71054092c56811f588a9467e19b57b5fae68db74dc34d9dffc7e02`（4186 条路由，SHA-256 校验通过）

## 一、总览统计

| 指标 | 数值 |
| --- | ---: |
| 命中后端路由数（去重 `routeId`） | **1737** / 4186 |
| 后端 `/admin/*` 未被 console-main 调用数 | 300 / 2027 |
| 死 API 封装数（`src/api/*.js` 零引用） | **88** |
| 契约漂移告警数（方法/Content-Type/缺参/多候选） | **2** |
| 前端悬空调用（`UNMATCHED_FRONTEND_ONLY`） | **62** |
| 未解析动态 URL（`UNRESOLVED_DYNAMIC_URL`） | **3** |
| 外部非受管调用（`EXTERNAL`） | 1 |

### 按调用对账状态分布

| 状态 | 调用点数 |
| --- | ---: |
| `EXTERNAL` | 1 |
| `MATCHED_ENUM_EXPANDED` | 1 |
| `MATCHED_EXACT` | 3142 |
| `MATCHED_TEMPLATE` | 96 |
| `UNMATCHED_FRONTEND_ONLY` | 62 |
| `UNRESOLVED_DYNAMIC_URL` | 3 |

## 二、死 API 封装样本（前 20 条）

| 导出引用 | 方法 | 基址来源 | 归一化路径 |
| --- | --- | --- | --- |
| `src/api/activity.js#getPeopleList` | `GET` | `default_root_url` | `/admin/user/getBeforeGuestUserList` |
| `src/api/activity.js#companyMembers` | `GET` | `default_root_url` | `/admin/activity_user/companyMembers` |
| `src/api/adminBenefit.js#providerApplyList` | `GET` | `default_root_url` | `/admin/adminBenefit/providerApplyList` |
| `src/api/adminBenefit.js#reviewApplication` | `POST` | `default_root_url` | `/admin/adminBenefit/reviewApplication` |
| `src/api/adminBenefit.js#providerList` | `GET` | `default_root_url` | `/admin/adminBenefit/providerList` |
| `src/api/adminBenefit.js#changeContract` | `POST` | `default_root_url` | `/admin/adminBenefit/changeContract` |
| `src/api/adminBenefit.js#providerPublish` | `GET` | `default_root_url` | `/admin/adminBenefit/providerPublishListByShId` |
| `src/api/adminBenefit.js#serviceByProvider` | `GET` | `default_root_url` | `/admin/adminBenefit/providerPublishes` |
| `src/api/adminBenefit.js#benefitMemberList` | `GET` | `default_root_url` | `/admin/adminBenefit/benefitMemberListByPublishId` |
| `src/api/adminBenefit.js#addBenefitMember` | `POST` | `default_root_url` | `/admin/adminBenefit/addBenefitMember` |
| `src/api/adminBenefit.js#updateBenefitMember` | `POST` | `default_root_url` | `/admin/adminBenefit/updateBenefitMember` |
| `src/api/adminBenefit.js#changeServiceStatus` | `POST` | `default_root_url` | `/admin/adminBenefit/changeServiceStatus` |
| `src/api/adminBenefit.js#consumerList` | `GET` | `default_root_url` | `/admin/adminBenefit/consumerList` |
| `src/api/adminBenefit.js#getRegisterStatus` | `GET` | `default_root_url` | `/admin/adminBenefit/getProviderByPhoneOrName` |
| `src/api/adminBenefit.js#settleIn` | `POST` | `default_root_url` | `/admin/adminBenefit/settleIn` |
| `src/api/adminBenefit.js#signAndSettleIn` | `POST` | `default_root_url` | `/admin/adminBenefit/signAndSettleIn` |
| `src/api/adminBenefit.js#publishProvider` | `POST` | `default_root_url` | `/admin/adminBenefit/publishProvider` |
| `src/api/adminBenefit.js#publishDetail` | `GET` | `default_root_url` | `/admin/adminBenefit/publishDetail` |
| `src/api/adminBenefit.js#updatePublish` | `POST` | `default_root_url` | `/admin/adminBenefit/updatePublish` |
| `src/api/album.js#insertCosInfo` | `POST` | `default_root_url` | `/admin/CosInfo/insertCosInfo` |
