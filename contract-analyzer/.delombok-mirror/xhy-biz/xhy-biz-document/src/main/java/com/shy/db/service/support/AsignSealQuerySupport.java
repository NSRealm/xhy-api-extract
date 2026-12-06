package com.shy.db.service.support;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.prop.AiQianProperties;
import com.shy.common.util.AssertUtils;
import com.shy.db.asign.AiQianClient;
import com.shy.db.asign.AiQianException;
import com.shy.db.bo.DocumentSealUsageBo;
import com.shy.db.dao.XhyOfficialDocumentTemplateMapper;
import com.shy.db.service.DocumentAsignAuthService;
import com.shy.db.vo.AsignSealVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 爱签印章实时查询（印章数据**不落本地库**）。
 * <p>
 * 为什么不做本地快照：印章名称/状态/图片都在爱签侧变化，图片地址还带鉴权且 7 天失效 —— 存副本必然过期，
 * 过期副本比没有更危险（用户以为能盖、实际盖不出来）。
 */
@Component
public class AsignSealQuerySupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AsignSealQuerySupport.class);
    /**
     * 爱签印章列表接口
     */
    private static final String PATH_SEAL_USERS = "/company/sealUsers";
    @Resource
    private AiQianClient aiQianClient;
    @Resource
    private AiQianProperties aiQianProperties;
    @Resource
    private DocumentAsignAuthService documentAsignAuthService;
    @Resource
    private XhyOfficialDocumentTemplateMapper templateMapper;

    /**
     * 印章列表（接口 5）：未认证/爱签不可用直接抛可读文案，不展示可能过期的副本（R8）。
     */
    public List<AsignSealVo> getSealListOrThrow(Integer shId) {
        AssertUtils.error(!aiQianProperties.isConfigured(), "爱签电子签章未配置（缺少 host / app-id / api-secret），请联系平台运营");
        String companyId = documentAsignAuthService.getAsignCompanyId(shId);
        AssertUtils.error(StringUtils.isBlank(companyId), "尚未完成企业认证，请先认证");
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("companyId", companyId);
            // sealUsers 的 data 是数组（每个印章一条），不是对象：按数组取，兼容个别版本的对象外壳
            JSONArray seals = aiQianClient.asArray(aiQianClient.postData(PATH_SEAL_USERS, body), "sealUsers", "list", "records");
            return parseSeals(shId, seals);
        } catch (AiQianException e) {
            // 把爱签原始原因带上，运维才能判断是授权过期还是网络问题
            throw new AiQianException(e.getCode(), "印章信息获取失败（" + e.getMessage() + "），请检查爱签授权");
        }
    }

    /**
     * 单个印章：查不到返回 null（详情页展示用，不能因为查印章失败就整页报错）
     */
    public AsignSealVo getSealQuietly(Integer shId, String sealId) {
        if (StringUtils.isBlank(sealId)) {
            return null;
        }
        try {
            for (AsignSealVo seal : getSealListOrThrow(shId)) {
                if (sealId.equals(seal.getAsignSealId())) {
                    return seal;
                }
            }
        } catch (Exception e) {
            // 详情页的印章名称属"锦上添花"，失败留空即可，不影响主体信息
            log.warn("查询爱签印章失败 shId={} sealId={}", shId, sealId, e);
        }
        return null;
    }

    /**
     * 印章名称：查失败留空串，供模板列表/详情直接展示
     */
    public String getSealNameQuietly(Integer shId, String sealId) {
        AsignSealVo seal = getSealQuietly(shId, sealId);
        return seal == null ? "" : StringUtils.defaultString(seal.getSealName());
    }

    /**
     * 印章状态文案：审核中要给灰字提示（可选但盖不出来）
     */
    public static String statusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
        case 1: 
            return "正常";
        case 2: 
            return "审核中";
        case 0: 
            return "无效";
        case -1: 
            return "审核不通过";
        default: 
            return "未知";
        }
    }

    /**
     * 解析印章列表：入参已是归一好的数组（data 直接是数组，或对象外壳里的 list/records/sealUsers）。
     * 元素字段按爱签文档取 sealId/sealName/sealImageUrl/status，缺字段留空不影响列表展示。
     */
    private List<AsignSealVo> parseSeals(Integer shId, JSONArray array) {
        Map<String, Integer> usageMap = countTemplateUsage(shId);
        List<AsignSealVo> result = new ArrayList<>();
        if (array == null || array.isEmpty()) {
            return result;
        }
        for (int i = 0; i < array.size(); i++) {
            JSONObject item = array.getJSONObject(i);
            if (item == null) {
                continue;
            }
            AsignSealVo vo = new AsignSealVo();
            vo.setAsignSealId(StringUtils.defaultString(item.getString("sealId")));
            vo.setSealName(StringUtils.defaultString(item.getString("sealName")));
            vo.setSealImageUrl(StringUtils.defaultString(item.getString("sealImageUrl")));
            Integer status = item.getInteger("status");
            vo.setAsignSealStatus(status);
            vo.setAsignSealStatusText(statusText(status));
            vo.setUsedByTemplateCount(usageMap.getOrDefault(vo.getAsignSealId(), 0));
            result.add(vo);
        }
        return result;
    }

    /**
     * 模板引用计数：一次分组查询取回（不按印章逐个查库）
     */
    private Map<String, Integer> countTemplateUsage(Integer shId) {
        List<DocumentSealUsageBo> list = templateMapper.countUsedSealIds(shId);
        Map<String, Integer> map = new HashMap<>(Math.max(4, list == null ? 0 : list.size()));
        if (list != null) {
            for (DocumentSealUsageBo bo : list) {
                if (bo != null && StringUtils.isNotBlank(bo.getAsignSealId())) {
                    map.put(bo.getAsignSealId(), bo.getUsedCount() == null ? 0 : bo.getUsedCount());
                }
            }
        }
        return map;
    }
}
