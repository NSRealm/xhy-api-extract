package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.MemberCertImgDto;
import com.shy.db.dao.XhyCertAutoGenRecordMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.entity.XhyCertAutoGenRecord;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.CertAutoGenTaskSourceEnum;
import com.shy.db.service.CertAutoGenService;
import com.shy.db.service.CertTemplateService;
import com.shy.db.service.support.MemberCertImgWriteSupport;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CertAutoGenServiceImpl implements CertAutoGenService {

    @Resource
    private XhyCertAutoGenRecordMapper autoGenRecordMapper;
    @Resource
    private ZpMemberCertMapper memberCertMapper;
    @Autowired
    private CertTemplateService certTemplateService;
    @Autowired
    private MemberCertImgWriteSupport memberCertImgWriteSupport;

    @Override
    public void certAutoGenerateImg(Integer shId, Integer certId, List<ZpMemberCert> memberCerts) {
        certAutoGenerateImg(shId, certId, memberCerts, CertAutoGenTaskSourceEnum.MANUAL.getCode());
    }

    @Override
    public void certAutoGenerateImg(Integer shId, Integer certId, List<ZpMemberCert> memberCerts, Integer taskSource) {
        if (CollUtil.isEmpty(memberCerts)) {
            return;
        }
        List<Long> mcIds = memberCerts.stream().map(ZpMemberCert::getId).collect(Collectors.toList());

        XhyCertAutoGenRecord record = new XhyCertAutoGenRecord();
        record.setCertId(certId);
        record.setTotalCount(mcIds.size());
        record.setProceedStatus(0);
        record.setTaskSource(CertAutoGenTaskSourceEnum.normalize(taskSource));
        record.setMcIds(mcIds);
        record.setShId(shId);
        record.setCreateTime(new Date());
        autoGenRecordMapper.insertSelective(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void certAutoGenerateImg(Integer shId, Integer certId) {
        List<ZpMemberCert> mc = getMemberCertHasNoImages(shId, certId);
        if (mc.isEmpty()) {
            throw new ValidateException("暂无需要生成的证书！");
        }
        certAutoGenerateImg(shId, certId, mc);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void certAutoGenerateImgById(Integer shId, Integer certId, List<Long> memberCertIds) {
        List<ZpMemberCert> mc = getMemberCertHasNoImages(shId, certId, memberCertIds);
        if (mc.isEmpty()) {
            throw new ValidateException("暂无需要生成的证书！");
        }
        certAutoGenerateImg(shId, certId, mc);
    }

    @Override
    public void certImgTaskComplete(Integer certId, Integer recordId) {
        XhyCertAutoGenRecord record = new XhyCertAutoGenRecord();
        record.setId(recordId);
        record.setUpdateTime(new Date());
        record.setProceedStatus(2);
        autoGenRecordMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAutoCertImg(MemberCertImgDto dto) {
        // 落库改走 mapper-only 写支撑，不再注入 MemberCertService（本类反向注入它、它反向依赖本类，互注成环；
        // #4049 环1，原先靠 MemberCertService 字段上的 @Lazy 遮蔽）
        memberCertImgWriteSupport.saveCertImg(dto.getMemberCertId(), String.join(",", dto.getCertImages()));
        autoGenRecordMapper.incGeneratedCount(dto.getRecordId());
    }

    @Override
    public Map<String, Object> certAutoGenerateRecord(Integer shId, Integer page, Integer size) {
        ZPExample example = new ZPExample(XhyCertAutoGenRecord.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<XhyCertAutoGenRecord> certAutoGenRecords = autoGenRecordMapper.selectByExample(example);
        setCertInfo(certAutoGenRecords);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(certAutoGenRecords).getTotal()));
        map.put("list", certAutoGenRecords);
        return map;
    }

    @Override
    public XhyCertAutoGenRecord getCertGenTodoRecord(Integer taskSource) {
        int source = CertAutoGenTaskSourceEnum.normalize(taskSource);
        ZPExample example = new ZPExample(XhyCertAutoGenRecord.class);
        example.and().andEqualTo("proceedStatus", 0)
                .andEqualTo("taskSource", source)
                .andEqualTo("deleted", 0)
                .andBetween("createTime", DateUtil.offsetDay(new Date(), -7), new Date());
        example.setOrderByClause("create_time");
        return autoGenRecordMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updateCertGenRecord(XhyCertAutoGenRecord certGenRecord) {
        autoGenRecordMapper.updateByPrimaryKeySelective(certGenRecord);
    }

    private List<ZpMemberCert> getMemberCertHasNoImages(Integer shId, Integer certId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("shId", shId).andEqualTo("certId", certId)
                .andEqualTo("auditStatus", 1).andEqualTo("certImg", "")
                .andEqualTo("deleted", 0);
        return memberCertMapper.selectByExample(example);
    }

    private List<ZpMemberCert> getMemberCertHasNoImages(Integer shId, Integer certId, List<Long> memberCertIds) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("shId", shId).andEqualTo("certId", certId)
                .andEqualTo("auditStatus", 1).andEqualTo("certImg", "")
                .andEqualTo("deleted", 0).andIn("id", memberCertIds);
        return memberCertMapper.selectByExample(example);
    }

    private void setCertInfo(List<XhyCertAutoGenRecord> certAutoGenRecords) {
        if (certAutoGenRecords.isEmpty()) {
            return;
        }
        List<Integer> certIds = certAutoGenRecords.stream().map(XhyCertAutoGenRecord::getCertId).distinct().collect(Collectors.toList());
        Map<Integer, ZpCert> certMap = certTemplateService.getCertByIds(certIds);
        certAutoGenRecords.forEach(e -> {
            ZpCert cert = certMap.getOrDefault(e.getCertId(), new ZpCert());
            e.setCertName(cert.getCertName());
            e.setCertType(cert.getType());
        });
    }
}
