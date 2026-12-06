# 七微服务路由清单对账报告

| 源码模块 | 本地服务名 | 端口 | Controller | 映射方法 | 路由条目 | ANY 动词 | 含占位符 | 路由冲突 |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| xhy-api | xhy-api | 8090 | 361 | 3381 | 3383 | 9 | 762 | 0 |
| xhy-super-admin | xhy-super-admin | 8088 | 31 | 229 | 229 | 3 | 0 | 0 |
| xhy-declare-service | xhy-declare | 8093 | 28 | 244 | 255 | 0 | 21 | 0 |
| xhy-info-service | xhy-info-service | 8096 | 29 | 253 | 253 | 6 | 205 | 0 |
| xhy-open-api | xhy-open-api | 8092 | 20 | 54 | 54 | 0 | 0 | 0 |
| xhy-resource-service | xhy-resource | 8095 | 3 | 9 | 9 | 4 | 0 | 0 |
| xhy-es | xhy-es | 8094 | 1 | 3 | 3 | 0 | 0 | 0 |
| **合计** | | | **473** | **4173** | **4186** | **22** | **988** | **0** |

## 占位符解析明细

- `xhy-api:${minaCp.name}->mina(external-nacos-inferred)`：762 条
- `xhy-declare-service:${minaCp.name}->mina(external-nacos-inferred)`：21 条
- `xhy-info-service:${application.prefix}->infoApp(local)`：205 条
- `xhy-info-service:${minaCp.name}->mina(external-nacos-inferred)`：23 条

## FeignClient 调用边匹配

- FeignClient 接口数：24，声明方法数：265
- 匹配统计：`{"MATCHED": 260, "UNMATCHED": 4, "EXTERNAL_URL": 1}`

### 未唯一匹配的 Feign 方法
- [UNMATCHED] `FormClient.updatePageDeleted(java.lang.Integer,java.lang.Long,java.lang.Boolean)` -> `xhy-api` `POST /server/form/updatePageDeleted` (`xhy-common/src/main/java/com/shy/common/client/FormClient.java#L81`)
- [UNMATCHED] `FormClient.upsertSingleFieldAns(com.shy.common.dto.SingleFieldAnswer)` -> `xhy-api` `POST /server/form/upsertSingleFieldAns` (`xhy-common/src/main/java/com/shy/common/client/FormClient.java#L96`)
- [UNMATCHED] `ProcessClient.rollbackExpertAudit(java.lang.Long)` -> `xhy-api` `POST /server/process/rollbackExpertAudit` (`xhy-common/src/main/java/com/shy/common/client/ProcessClient.java#L142`)
- [UNMATCHED] `ResourceClient.Images2pdf(java.lang.String)` -> `xhy-resource` `GET /resource/Images2pdf` (`xhy-common/src/main/java/com/shy/common/client/ResourceClient.java#L14`)
