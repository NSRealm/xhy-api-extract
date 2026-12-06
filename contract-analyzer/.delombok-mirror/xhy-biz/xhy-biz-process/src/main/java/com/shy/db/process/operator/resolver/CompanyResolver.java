package com.shy.db.process.operator.resolver;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.entity.XhyCompany;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolved;
import com.shy.db.process.operator.OperateUserResolver;
import com.shy.db.spi.company.CompanyAdminReadSpi;
import com.shy.db.service.CompanyService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * 单位管理员（{@code company}）：operate_user 是单位 id。
 *
 * <p>口径说明（两者刻意不同，不是笔误）：
 * <ul>
 *   <li><b>审批权</b>：该单位的全部用户 + 主管理员（{@link CompanyAdminReadSpi#getAdminIds}）；</li>
 *   <li><b>通知</b>：只发主管理员（{@code xhy_company.admin_id}），否则一个几百人的单位会一次推几百条待办。</li>
 * </ul>
 */
@Component
public class CompanyResolver implements OperateUserResolver {

    @Resource
    private CompanyService companyService;

    @Resource
    private CompanyAdminReadSpi companyAdminReadSpi;

    @Override
    public String type() {
        return ProcessUserTypeEnum.COMPANY.getType();
    }

    @Override
    public List<Long> resolveUserIds(OperateUserContext ctx) {
        Long companyId = ctx.getOperateUser();
        if (companyId == null || companyId <= 0 || ctx.getShId() == null) {
            return Collections.emptyList();
        }
        List<Long> userIds = companyAdminReadSpi.getAdminIds(ctx.getShId(), companyId);
        return userIds == null ? Collections.emptyList() : userIds;
    }

    @Override
    public String displayName(OperateUserContext ctx) {
        Long companyId = ctx.getOperateUser();
        if (companyId == null || companyId <= 0) {
            return "";
        }
        XhyCompany company = companyService.findById(companyId, false);
        return company == null || company.getCompanyName() == null ? "" : company.getCompanyName() + "单位管理员";
    }

    @Override
    public List<Long> notifyUserIds(OperateUserContext ctx) {
        Long companyId = ctx.getOperateUser();
        if (companyId == null || companyId <= 0) {
            return Collections.emptyList();
        }
        XhyCompany company = companyService.findById(companyId, false);
        if (company == null || company.getAdminId() == null || company.getAdminId() <= 0) {
            return Collections.emptyList();
        }
        return Collections.singletonList(company.getAdminId());
    }

    @Override
    public Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
        // 单位名一次 IN 预取；单位成员经 SPI 逐个取 —— SPI 没有批量口子，保持与改造前一致的行级查询
        List<Long> companyIds = new ArrayList<>(new LinkedHashSet<>(ctxList.stream()
                .map(OperateUserContext::getOperateUser)
                .filter(id -> id != null && id > 0)
                .collect(java.util.stream.Collectors.toList())));
        Map<Long, XhyCompany> companyMap = new HashMap<>(companyIds.size());
        if (CollUtil.isNotEmpty(companyIds)) {
            List<XhyCompany> companies = companyService.findByIds(companyIds);
            if (CollUtil.isNotEmpty(companies)) {
                for (XhyCompany company : companies) {
                    companyMap.put(company.getId(), company);
                }
            }
        }
        Map<Long, OperateUserResolved> result = new HashMap<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            Long companyId = ctx.getOperateUser();
            OperateUserResolved resolved = new OperateUserResolved();
            if (companyId != null && companyId > 0) {
                List<Long> userIds = ctx.getShId() == null ? null : companyAdminReadSpi.getAdminIds(ctx.getShId(), companyId);
                resolved.setUserIds(userIds == null ? Collections.emptyList() : userIds);
                XhyCompany company = companyMap.get(companyId);
                resolved.setDisplayName(company == null || company.getCompanyName() == null
                        ? "" : company.getCompanyName() + "单位管理员");
            }
            result.put(ctx.getProcessId(), resolved);
        }
        return result;
    }
}
