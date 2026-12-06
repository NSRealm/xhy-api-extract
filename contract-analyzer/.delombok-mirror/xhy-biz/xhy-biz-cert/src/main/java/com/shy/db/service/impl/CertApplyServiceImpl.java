package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyCertApplyMapper;
import com.shy.db.entity.XhyCertApply;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.service.CertApplyService;
import com.shy.db.service.MemberCertService;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.db.spi.order.ShipAddressSpi;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CertApplyServiceImpl implements CertApplyService {

    @Resource
    private XhyCertApplyMapper certApplyMapper;
    @Resource
    private MemberCertService memberCertService;
    @Resource
    private ShipAddressSpi shipAddressSpi;

    @Override
    public void addApplyRecord(Integer shId, Long mcId, Long userId, Integer addressId, Integer payId) {
        XhyCertApply certApply = new XhyCertApply();
        certApply.setShId(shId);
        certApply.setUserId(userId);
        certApply.setMcId(mcId);
        certApply.setPayId(payId);
        certApply.setEffective(payId == 0);
        certApply.setId(SequenceUtils.getLongSequence());
        certApply.setAddressId(addressId);
        certApply.setCreateTime(new Date());
        certApply.setUpdateTime(new Date());
        certApplyMapper.insertSelective(certApply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freeApply(ShipAddressCmd address, Long userId) {
        ZpMemberCert memberCert = memberCertService.getMemberCertByMcId(address.getMcId());
        AssertUtils.error(memberCert == null, "未找到证书信息！");
        BigDecimal memberCertFee = memberCertService.getMemberCertFee(memberCert.getId());
        AssertUtils.error(memberCertFee.doubleValue() != 0, "该证书申领需支付费用！");

        shipAddressSpi.addOrUpdate(address, userId, memberCert.getShId());

        addApplyRecord(memberCert.getShId(), address.getMcId(), userId, address.getId(), 0);
    }

    @Override
    public void updateApplyEffective(Integer shId, Integer payId, boolean effective) {
        ZPExample example = new ZPExample(XhyCertApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("payId", payId);
        XhyCertApply certApply = new XhyCertApply();
        certApply.setEffective(effective);
        certApply.setUpdateTime(new Date());
        certApplyMapper.updateByExampleSelective(certApply, example);
    }

    @Override
    public void deleteApplyRecord(Integer shId, Integer payId) {
        ZPExample example = new ZPExample(XhyCertApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("payId", payId);
        XhyCertApply certApply = new XhyCertApply();
        certApply.setDeleted(true);
        certApply.setUpdateTime(new Date());
        certApplyMapper.updateByExampleSelective(certApply, example);
    }

    @Override
    public Map<String, Object> getApplyRecordsByShId(Integer shId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyCertApply> certApplies = certApplyMapper.getApplyRecordsByShId(shId);
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(certApplies).getTotal()));
        map.put("list", certApplies);
        return map;
    }

    @Override
    public void updateExpressNo(Long applyId, String expressNo, Integer shId) {
        // 以 id + shId 为更新条件，跨租户 applyId 直接更新不到，不在内存里做归属判断
        ZPExample example = new ZPExample(XhyCertApply.class);
        example.and().andEqualTo("id", applyId).andEqualTo("shId", shId);
        XhyCertApply certApply = new XhyCertApply();
        certApply.setExpressNo(expressNo);
        certApply.setUpdateTime(new Date());
        int rows = certApplyMapper.updateByExampleSelective(certApply, example);
        // 带租户条件仍更新不到，说明记录不存在或不属于当前协会，不能静默成功
        AssertUtils.error(rows == 0, "未找到申请记录！");
    }

    @Override
    public List<XhyCertApply> getApplyRecordsByMcId(Integer shId, Long userId, Long mcId) {
        return certApplyMapper.getApplyRecordsByMcId(shId, userId, mcId);
    }
}
