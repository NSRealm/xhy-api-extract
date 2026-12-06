package com.shy.db.service.support;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.service.FormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.CERT_IMG;

/**
 * 会员证书图片写支撑（zp_member_cert / zp_cert + 表单静态字段答案）：只依赖 2 个 mapper 与 FormService，
 * 不注入任何 cert 域 Service。
 * <p>
 * 原流程是 CertAutoGenServiceImpl 生成证书图后回调 {@code MemberCertService#saveCertImg} 落库，而
 * MemberCertServiceImpl 反向依赖 CertAutoGenService —— 两边互注成环，靠 CertAutoGenServiceImpl 上那处
 * @Lazy 遮蔽。本类承接这段写路径后，CertAutoGenServiceImpl 不再依赖 MemberCertService，该 @Lazy 即可删除
 * （xhy Bean 循环依赖治理 #4049 环1；与 order 域 OrderWriteSupport 的 mapper-only 写支撑范式一致）。
 * <p>
 * 写路径与事务口径不变：本方法自带 @Transactional，作为外层事务的参与方执行（原来是 MemberCertServiceImpl
 * 的 @Transactional 方法，嵌套进调用方事务）。
 */
@Component
public class MemberCertImgWriteSupport {

    @Autowired
    private ZpMemberCertMapper memberCertMapper;
    @Autowired
    private ZpCertMapper certMapper;
    @Autowired
    private FormService formService;

    /**
     * 保存证书图片：写 cert_img / 清 cert_pdf / 置获奖状态，并同步表单静态字段答案。
     * 方法体整段搬自 MemberCertServiceImpl#saveCertImg（条件与语句逐字照搬）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveCertImg(Long memberCertId, String certImg) {
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(memberCertId);
        if (memberCert == null || memberCert.getDeleted()) {
            throw new ValidateException("证书不存在");
        }
        memberCert.setCertImg(certImg);
        memberCert.setCertPdf("");
        memberCert.setAwardStatus(1);
        memberCert.setUpdateTime(new Date());
        memberCertMapper.updateByPrimaryKeySelective(memberCert);
        List<FormAnswerItem> answerItemList = Arrays.stream(certImg.split(",")).map(FormAnswerItem::new).collect(Collectors.toList());
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        formService.upsertStaticFieldAnswer(memberCert.getShId(), cert.getFormId(), memberCertId, CERT_IMG, answerItemList);
    }
}
