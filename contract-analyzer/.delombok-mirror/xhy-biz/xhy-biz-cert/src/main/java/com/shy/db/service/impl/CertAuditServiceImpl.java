package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyCertAuditMapper;
import com.shy.db.entity.XhyCertAudit;
import com.shy.db.service.CertAuditService;
import com.shy.db.service.UserPointService;
import com.shy.db.vo.CertAuditPageVo;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CertAuditServiceImpl implements CertAuditService {

    @Resource
    private XhyCertAuditMapper certAuditMapper;
    @Autowired
    private UserPointService userPointService;

    @Override
    public CertAuditPageVo getList(Integer shId, Integer auditType, Integer certType, Integer page, Integer limit) {
        PageHelper.startPage(page, limit);
        List<XhyCertAudit> list = certAuditMapper.getList(shId, auditType, certType);
        CertAuditPageVo pageVo = new CertAuditPageVo();
        pageVo.setList(list);
        pageVo.setCount((int) PageInfo.of(list).getTotal());
        return pageVo;
    }

    private void checkCertExist(Integer certId, Integer type, Integer id) {
        ZPExample example = new ZPExample(XhyCertAudit.class);
        Example.Criteria criteria = example.and().andEqualTo("certId", certId).andEqualTo("type", type).andEqualTo("deleted", false);
        if (id != null) {
            criteria.andNotEqualTo("id", id);
        }
        XhyCertAudit certAudit = certAuditMapper.selectByExampleLimitOne(example);
        AssertUtils.error(certAudit != null, "当前证书模板已添加，请勿重复添加");
    }

    @Override
    public void insertCertAudit(XhyCertAudit certAudit) {
        checkCertExist(certAudit.getCertId(), certAudit.getType(), certAudit.getId());
        certAuditMapper.insertSelective(certAudit);
        userPointService.addPointRelation(certAudit.getPointRule(), certAudit.getCertId().longValue(), UserPointEnum.CERT_COMMIT);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCertAudit(XhyCertAudit certAudit) {
        checkCertExist(certAudit.getCertId(), certAudit.getType(), certAudit.getId());
        certAuditMapper.updateByIdWithNull(certAudit);
        userPointService.addPointRelation(certAudit.getPointRule(), certAudit.getCertId().longValue(), UserPointEnum.CERT_COMMIT);
    }

    @Override
    public void deleteCertAudit(Integer id) {
        certAuditMapper.logicDeleteById(id);
    }

    @Override
    public XhyCertAudit getByCertId(Integer shId, Integer certId, Integer type) {
        ZPExample example = new ZPExample(XhyCertAudit.class);
        example.and().andEqualTo("certId", certId).andEqualTo("type", type).andEqualTo("deleted", false);
        return certAuditMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyCertAudit> findByType(Integer shId, int type) {
        ZPExample example = new ZPExample(XhyCertAudit.class);
        example.and().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("deleted", false);
        return certAuditMapper.selectByExample(example);
    }

    @Override
    public Map<Integer, List<XhyCertAudit>> getByCertIds(Integer shId, List<Integer> certIds) {
        if (certIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyCertAudit.class);
        example.and().andIn("certId", certIds)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", false);
        List<XhyCertAudit> certAudits = certAuditMapper.selectByExample(example);
        if (certAudits.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Integer> map = userPointService.findBySubjectIds(certIds, UserPointEnum.CERT_COMMIT.getAutoType());
        certAudits.forEach(e -> e.setPointRule(map.get(e.getCertId().longValue())));

        return certAudits.stream().collect(Collectors.groupingBy(XhyCertAudit::getCertId));
    }
}
