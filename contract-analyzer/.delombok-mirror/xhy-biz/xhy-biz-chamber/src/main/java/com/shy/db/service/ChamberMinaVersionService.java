package com.shy.db.service;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.ZpChamberVersionMapper;
import com.shy.db.entity.*;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * @author tanglc
 */
@Service
public class ChamberMinaVersionService {

    @Resource
    private ZpChamberVersionMapper chamberVersionMapper;
    @Autowired
    private TkChamberMapper chamberMapper;

    public void updateChamberVersion(ZpChamberVersion version) {
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", version.getShId());
        chamberVersionMapper.updateByExampleSelective(version, example);
    }

    public List<ZpChamberVersion> getAllVersionList(XhyPrincipal admin, String name, String version, Integer page, Integer limit, Integer auditStatus, String orderBy, String sortOrder) {
        Long saleId = 0L;
        Long supportId = 0L;
        //判断当前用户是否为超管 超管拥有所有查询权限
        if(AdminTypeEnum.SUPER_ADMIN.getKey() == admin.getIsAdmin()){
            saleId = 9999L;
            supportId = 9999L;
        }else if(AdminTypeEnum.TECH_SUPPORT.getKey() == admin.getIsAdmin()){
            //判断当前用户是否为技术支持 技术支持仅允许查看自己的客户
            saleId = 9999L;
            supportId = admin.getUserId();
        }else if(AdminTypeEnum.SENIOR_ADMIN.getKey() == admin.getIsAdmin()){
            //判断当前用户是否为销售 销售仅允许查看自己的客户
            saleId = admin.getUserId();
            supportId = 9999L;
        }
        PageHelper.startPage(page, limit);
        return chamberVersionMapper.getAllVersionList(saleId, name, version, supportId, auditStatus, resolveShIdOrder(orderBy, sortOrder));
    }

    /**
     * 只接受协会 id 升序或降序。排序字段在 SQL 里写死，避免把请求参数拼进语句。
     */
    private String resolveShIdOrder(String orderBy, String sortOrder) {
        if (!"shId".equals(orderBy) || sortOrder == null) {
            return null;
        }
        if ("asc".equalsIgnoreCase(sortOrder)) {
            return "asc";
        }
        if ("desc".equalsIgnoreCase(sortOrder)) {
            return "desc";
        }
        return null;
    }

    public void updateAdminNote(Integer id, String adminNote) {
        ZpChamberVersion zpChamberVersion = new ZpChamberVersion();
        zpChamberVersion.setId(id);
        zpChamberVersion.setAdminNote(adminNote);
        chamberVersionMapper.updateByPrimaryKeySelective(zpChamberVersion);
    }

    public ZpChamberVersion getChamberVersion(Integer shId) {
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", shId);
        return chamberVersionMapper.selectByExampleLimitOne(example);
    }

    public List<ZpChamberVersion> getChamberVersionByAppId(String appId) {
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("appId", appId);
        return chamberVersionMapper.selectByExample(example);
    }

    public void updateAuditStatus(Integer shId, Integer status, String reason) {
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", shId);
        ZpChamberVersion record = new ZpChamberVersion();
        record.setAuditStatus(status == 0 ? 2 : status == 1 ? -1 : status == 2 ? 1 : status == 3 ? 4 : 0);
        record.setUpdateTime(new Date());
        record.setAuditFailReason(reason);
        chamberVersionMapper.updateByExampleSelective(record, example);
    }

    public ZpChamberVersion addOrUpdateChamberVersion(Integer shId, String wxVersion, Integer orgType, String orgName) {
        ZpChamberVersion chamberVersion = getChamberVersion(shId);
        Date now = new Date();
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (chamber == null) {
            throw new ValidateException("未找到协会信息！");
        }
        if (chamberVersion == null) {
            chamberVersion = new ZpChamberVersion();
            chamberVersion.setShId(shId);
            chamberVersion.setAppId(chamber.getAppid());
            chamberVersion.setShName(chamber.getName());
            chamberVersion.setSubmitVersion(wxVersion);
            chamberVersion.setOrgType(orgType);
            chamberVersion.setOrgName(orgName);
            chamberVersion.setUpdateTime(now);
            chamberVersion.setCreateTime(now);
            chamberVersion.setAuditStatus(0);
            chamberVersionMapper.insertSelective(chamberVersion);
        } else {
            chamberVersion.setAppId(chamber.getAppid());
            chamberVersion.setShName(chamber.getName());
            chamberVersion.setAuditStatus(0);
            chamberVersion.setSubmitVersion(wxVersion);
            chamberVersion.setOrgType(orgType);
            chamberVersion.setOrgName(orgName);
            chamberVersion.setUpdateTime(now);
            chamberVersionMapper.updateByPrimaryKeySelective(chamberVersion);
        }
        return chamberVersion;
    }

    public void updateOrgType(Integer shId, Integer orgType, String orgName) {
        ZpChamberVersion version = new ZpChamberVersion();
        version.setOrgType(orgType);
        version.setOrgName(orgName);
        version.setUpdateTime(new Date());
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", shId);
        chamberVersionMapper.updateByExampleSelective(version, example);
    }

    /**
     * 写入微信认证同步 JSON（getAccountBasicInfo 拉取后落库）
     */
    public void updateWxAuthInfo(Integer shId, String wxAuthInfoJson) {
        ZpChamberVersion version = new ZpChamberVersion();
        version.setWxAuthInfo(wxAuthInfoJson);
        version.setUpdateTime(new Date());
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", shId);
        chamberVersionMapper.updateByExampleSelective(version, example);
    }

    public void updateIcpInfo(Integer shId, String icpInfo) {
        ZpChamberVersion version = new ZpChamberVersion();
        version.setIcpInfo(icpInfo);
        version.setUpdateTime(new Date());
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", shId);
        chamberVersionMapper.updateByExampleSelective(version, example);
    }

    /**
     * 合并写入 {@code zp_chamber_version.wx_progress_refs}（JSON 对象），不覆盖其它键。
     *
     * @param shId  商会 id
     * @param key   业务键，如 nicknameAuditId、codeAuditTaskId
     * @param value 与微信/内部查询接口一致的 id 或结构化值
     */
    public void mergeWxProgressRef(Integer shId, String key, Object value) {
        if (shId == null || StringUtils.isBlank(key)) {
            return;
        }
        JSONObject one = new JSONObject();
        one.put(key, value);
        mergeWxProgressRefs(shId, one);
    }

    /**
     * 批量合并写入 {@code wx_progress_refs}，一次读改写，避免多次 {@link #mergeWxProgressRef} 竞态与往返。
     *
     * @param additions 要并入的键值（会与已有 JSON 合并，同名键被覆盖）
     */
    public void mergeWxProgressRefs(Integer shId, JSONObject additions) {
        if (shId == null || additions == null || additions.isEmpty()) {
            return;
        }
        ZpChamberVersion cur = getChamberVersion(shId);
        JSONObject obj = new JSONObject();
        if (cur != null && StringUtils.isNotBlank(cur.getWxProgressRefs())) {
            try {
                JSONObject parsed = JSONObject.parseObject(cur.getWxProgressRefs());
                if (parsed != null) {
                    obj = parsed;
                }
            } catch (Exception ignored) {
                // 非法 JSON 时从头写入
            }
        }
        obj.putAll(additions);
        ZpChamberVersion version = new ZpChamberVersion();
        version.setWxProgressRefs(obj.toJSONString());
        version.setUpdateTime(new Date());
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", shId);
        chamberVersionMapper.updateByExampleSelective(version, example);
    }

    /**
     * 从 {@code zp_chamber_version.wx_progress_refs} 中移除指定键，其它键保留。
     */
    public void removeWxProgressRefKey(Integer shId, String key) {
        if (shId == null || StringUtils.isBlank(key)) {
            return;
        }
        ZpChamberVersion cur = getChamberVersion(shId);
        if (cur == null || StringUtils.isBlank(cur.getWxProgressRefs())) {
            return;
        }
        JSONObject obj;
        try {
            obj = JSONObject.parseObject(cur.getWxProgressRefs());
            if (obj == null || !obj.containsKey(key)) {
                return;
            }
        } catch (Exception ignored) {
            return;
        }
        obj.remove(key);
        ZpChamberVersion version = new ZpChamberVersion();
        version.setWxProgressRefs(obj.isEmpty() ? null : obj.toJSONString());
        version.setUpdateTime(new Date());
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", shId);
        chamberVersionMapper.updateByExampleSelective(version, example);
    }

    public List<String> getExistVersions() {
        return chamberVersionMapper.getExistVersions();
    }
}
