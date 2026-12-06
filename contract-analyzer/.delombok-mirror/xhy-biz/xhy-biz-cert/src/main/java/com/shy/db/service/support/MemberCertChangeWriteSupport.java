package com.shy.db.service.support;

import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.CertAnswerVo;
import com.shy.db.dao.XhyCertChangeResultMapper;
import com.shy.db.dao.XhyMemberCertChangeMapper;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.XhyCertChangeResult;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyMemberCertChange;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.service.FormService;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会员证书变更记录写支撑（xhy_member_cert_change / xhy_cert_change_result）：
 * 只依赖 4 个 mapper、FormService 与表单字段只读支撑，不注入任何 cert 域 Service。
 *
 * <p>方法体整段搬自 {@code MemberCertChangeServiceImpl#addMemberCertChangeRecord} /
 * {@code updateMemberCertChangeAuditResult} 及其私有助手（原处改为转发）。
 * 拆出来的原因：MemberCertLifecycleSupport 原先直接注入 MemberCertChangeService 做这两处写，
 * 而 MemberCertChangeServiceImpl 又反向依赖 MemberCertService（其转发又回到该 Support），
 * 三者互注成环、靠 MemberCertChangeServiceImpl 上那处 @Lazy 遮蔽；把写撑到本类后，
 * Support → Change 这条 eager 边消失，@Lazy 即可删除（xhy Bean 循环依赖治理 #4049 环1）。</p>
 *
 * <p>写路径与事务口径不变：两个方法自带 @Transactional，作为外层事务的参与方执行。</p>
 */
@Component
public class MemberCertChangeWriteSupport {

    @Resource
    private ZpMemberCertMapper memberCertMapper;
    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private XhyMemberCertChangeMapper memberCertChangeMapper;
    @Resource
    private XhyCertChangeResultMapper certChangeResultMapper;
    @Resource
    private FormService formService;
    @Resource
    private MemberCertFormFieldSupport memberCertFormFieldSupport;

    @Transactional(rollbackFor = Exception.class)
    public Long addMemberCertChangeRecord(Integer shId, Integer operateType, MemberCertDto certDto) {
        XhyFormAnswer auditResults = new XhyFormAnswer();
        auditResults.setAnswers(memberCertFormFieldSupport.resolveFormFields(certDto));

        Long mcId = certDto.getMemberCertId();
        Date date = new Date();
        XhyMemberCertChange change = new XhyMemberCertChange();
        change.setId(SequenceUtils.getLongSequence());
        change.setShId(shId);
        change.setMcId(mcId);
        change.setCreateTime(date);
        change.setUpdateTime(date);
        change.setAuditResultId(SequenceUtils.getLongSequence());

        XhyCertChangeResult certChangeResult = new XhyCertChangeResult();
        certChangeResult.setId(SequenceUtils.getLongSequence());
        certChangeResult.setCertChangeId(change.getAuditResultId());
        certChangeResult.setCreateTime(date);
        certChangeResult.setUpdateTime(date);
        certChangeResult.setResult(fieldBo2Result(auditResults));
        certChangeResultMapper.insertSelective(certChangeResult);

        if (operateType == 2) {
            change.setOriginResultId(SequenceUtils.getLongSequence());
            XhyFormAnswer originResults = getResultsByMcId(mcId);
            certChangeResult = new XhyCertChangeResult();
            certChangeResult.setId(SequenceUtils.getLongSequence());
            certChangeResult.setCertChangeId(change.getOriginResultId());
            certChangeResult.setCreateTime(date);
            certChangeResult.setUpdateTime(date);
            certChangeResult.setResult(fieldBo2Result(originResults));
            certChangeResultMapper.insertSelective(certChangeResult);
        }

        memberCertChangeMapper.insertSelective(change);
        return change.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMemberCertChangeAuditResult(Long changeId, MemberCertDto certDto) {
        XhyMemberCertChange change = memberCertChangeMapper.selectByPrimaryKey(changeId);
        AssertUtils.error(change == null || Boolean.TRUE.equals(change.getDeleted()), "未找到审核记录");
        AssertUtils.error(change.getAuditResultId() == null, "未找到待审核快照");

        XhyFormAnswer auditResults = new XhyFormAnswer();
        auditResults.setAnswers(memberCertFormFieldSupport.resolveFormFields(certDto));

        XhyCertChangeResult certChangeResult = getResultsByMccId(change.getAuditResultId());
        AssertUtils.error(certChangeResult == null, "未找到待审核快照");

        Date now = new Date();
        certChangeResult.setResult(fieldBo2Result(auditResults));
        certChangeResult.setUpdateTime(now);
        certChangeResultMapper.updateByPrimaryKeySelective(certChangeResult);

        change.setUpdateTime(now);
        memberCertChangeMapper.updateByPrimaryKeySelective(change);
    }

    /**
     * 按快照 id 取变更结果（原 MemberCertChangeServiceImpl 私有助手；getAuditPermitsWithResult 也用它）
     */
    public XhyCertChangeResult getResultsByMccId(Long mccId) {
        ZPExample example = new ZPExample(XhyCertChangeResult.class);
        example.or().andEqualTo("certChangeId", mccId).andEqualTo("deleted", 0);
        return certChangeResultMapper.selectByExampleLimitOne(example);
    }

    private List<CertAnswerVo> fieldBo2Result(XhyFormAnswer auditResults) {
        return auditResults.getAnswers().stream().map(e -> {
            CertAnswerVo certAnswerVo = new CertAnswerVo();
            certAnswerVo.setPermitId(e.getId());
            certAnswerVo.setAnswer(e.getAnswer());
            // r41531（修复证书审核多图片展示）：多选/图片字段的完整答案项要一起存快照
            certAnswerVo.setAnswerItems(e.getAnswerItems());
            return certAnswerVo;
        }).collect(Collectors.toList());
    }

    private XhyFormAnswer getResultsByMcId(Long mcId) {
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(mcId);
        AssertUtils.error(memberCert == null, "未找到证书信息！");
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        return formService.getAnsByRecordIdLimitOne(memberCert.getShId(), cert.getFormId(), mcId);
    }
}
