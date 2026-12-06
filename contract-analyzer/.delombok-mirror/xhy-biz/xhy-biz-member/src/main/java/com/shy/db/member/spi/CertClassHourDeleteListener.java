package com.shy.db.member.spi;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.event.MemberCertDeleteEvent;
import com.shy.db.service.MemberClassHourService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 证书删除时释放学时占用，避免学时永久锁定。
 */
@Component
public class CertClassHourDeleteListener {

    @Resource
    private MemberClassHourService memberClassHourService;

    /**
     * 证书删除时释放学时占用，避免学时永久锁定。
     * 批量删除证书会一次带多个 mcId，必须合并成一次带 sh_id 的批量更新，
     * 逐个证书更新会按 member_cert_id 全表扫描，把整表行锁住。
     */
    @EventListener(MemberCertDeleteEvent.class)
    public void releaseClassHoursOnCertDelete(MemberCertDeleteEvent event) {
        if (event == null || event.getShId() == null || CollUtil.isEmpty(event.getMcIds())) {
            return;
        }
        memberClassHourService.releaseClassHoursForCert(event.getShId(), event.getMcIds());
    }
}