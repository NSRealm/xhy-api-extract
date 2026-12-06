package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyProjectDeclaration;
import com.declare.mapper.XhyProjectDeclarationMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 项目申报表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@Service
public class XhyProjectDeclarationDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclarationMapper, XhyProjectDeclaration, XhyProjectDeclarationBo> implements XhyProjectDeclarationDao {

    @Override
    public XhyPage<XhyProjectDeclarationBo> getList(Integer shId, String title, Boolean publishStatus, Boolean isMember,
                                                    Integer branchId, Integer page, Integer size) {
        // 原签名委托新方法：manageDeptIds 传 null 表示不加部门条件，保证老调用方行为完全不变
        return getList(shId, title, publishStatus, isMember, branchId, null, page, size);
    }

    @Override
    public XhyPage<XhyProjectDeclarationBo> getList(Integer shId, String title, Boolean publishStatus, Boolean isMember,
                                                    Integer branchId, List<Long> manageDeptIds, Integer page, Integer size) {
        LambdaQueryWrapper<XhyProjectDeclaration> wrapper = getQueryWrapper(shId, publishStatus, isMember, branchId, manageDeptIds);
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(XhyProjectDeclaration::getTitle, title);
        }
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public List<XhyProjectDeclarationBo> getByShId(Integer shId) {
        LambdaQueryWrapper<XhyProjectDeclaration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclaration::getShId, shId);
        return this.selectList(wrapper);
    }

    @Override
    public XhyPage<XhyProjectDeclarationBo> getByIds(Integer shId, List<Long> declarationIds, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<XhyProjectDeclaration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclaration::getShId, shId).in(XhyProjectDeclaration::getId, declarationIds);
        wrapper.orderByDesc(XhyProjectDeclaration::getPublishTime);
        return this.selectPage(pageNum, pageSize, wrapper);
    }

    @Override
    public boolean updateProjectDeclaration(XhyProjectDeclaration projectDeclaration) {
        if (projectDeclaration == null || projectDeclaration.getId() == null) {
            return false;
        }

        LambdaUpdateWrapper<XhyProjectDeclaration> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(XhyProjectDeclaration::getId, projectDeclaration.getId());

        // 设置需要更新的字段
        if (projectDeclaration.getShId() != null) {
            updateWrapper.set(XhyProjectDeclaration::getShId, projectDeclaration.getShId());
        }
        if (projectDeclaration.getExpertAcceptanceForm() != null) {
            updateWrapper.set(XhyProjectDeclaration::getExpertAcceptanceForm, projectDeclaration.getExpertAcceptanceForm());
        }
        if (projectDeclaration.getEnableMultiWorkGroup() != null) {
            updateWrapper.set(XhyProjectDeclaration::getEnableMultiWorkGroup, projectDeclaration.getEnableMultiWorkGroup());
        }
        if (projectDeclaration.getBlindReviewEnabled() != null) {
            updateWrapper.set(XhyProjectDeclaration::getBlindReviewEnabled, projectDeclaration.getBlindReviewEnabled());
        }
        if (projectDeclaration.getCommentEditable() != null) {
            updateWrapper.set(XhyProjectDeclaration::getCommentEditable, projectDeclaration.getCommentEditable());
        }
        // 申报合并开关：前端主题编辑页整包提交，null 表示本次未提交（不改列），避免旧前端把已有配置刷回 NULL
        if (projectDeclaration.getEnableMerge() != null) {
            updateWrapper.set(XhyProjectDeclaration::getEnableMerge, projectDeclaration.getEnableMerge());
        }
        if (projectDeclaration.getShowProcess() != null) {
            updateWrapper.set(XhyProjectDeclaration::getShowProcess, projectDeclaration.getShowProcess());
        }
        if (projectDeclaration.getHideLastExpertName() != null) {
            updateWrapper.set(XhyProjectDeclaration::getHideLastExpertName, projectDeclaration.getHideLastExpertName());
        }
        if (projectDeclaration.getFormId() != null) {
            updateWrapper.set(XhyProjectDeclaration::getFormId, projectDeclaration.getFormId());
        }
        if (projectDeclaration.getTitle() != null) {
            updateWrapper.set(XhyProjectDeclaration::getTitle, projectDeclaration.getTitle());
        }
        if (projectDeclaration.getThumbImg() != null) {
            updateWrapper.set(XhyProjectDeclaration::getThumbImg, projectDeclaration.getThumbImg());
        }
        if (projectDeclaration.getDeclarationSubject() != null) {
            updateWrapper.set(XhyProjectDeclaration::getDeclarationSubject, projectDeclaration.getDeclarationSubject());
        }
        if (projectDeclaration.getPublishStatus() != null) {
            updateWrapper.set(XhyProjectDeclaration::getPublishStatus, projectDeclaration.getPublishStatus());
        }
        if (projectDeclaration.getPublishTime() != null) {
            updateWrapper.set(XhyProjectDeclaration::getPublishTime, projectDeclaration.getPublishTime());
        }
        if (projectDeclaration.getCommitLimit() != null) {
            updateWrapper.set(XhyProjectDeclaration::getCommitLimit, projectDeclaration.getCommitLimit());
        }

        // 特殊处理endTime字段，支持设置为null
        updateWrapper.set(XhyProjectDeclaration::getEndTime, projectDeclaration.getEndTime());
        // 特殊处理resubmitDeadlineTime字段，支持设置为null
        updateWrapper.set(XhyProjectDeclaration::getResubmitDeadlineTime, projectDeclaration.getResubmitDeadlineTime());

        if (projectDeclaration.getPartakePoint() != null) {
            updateWrapper.set(XhyProjectDeclaration::getPartakePoint, projectDeclaration.getPartakePoint());
        }
        if (projectDeclaration.getNote() != null) {
            updateWrapper.set(XhyProjectDeclaration::getNote, projectDeclaration.getNote());
        }
        if (projectDeclaration.getContentId() != null) {
            updateWrapper.set(XhyProjectDeclaration::getContentId, projectDeclaration.getContentId());
        }
        if (projectDeclaration.getApplySubmitCheck() != null) {
            updateWrapper.set(XhyProjectDeclaration::getApplySubmitCheck, projectDeclaration.getApplySubmitCheck());
        }
        if (projectDeclaration.getOpenWaterMark() != null) {
            updateWrapper.set(XhyProjectDeclaration::getOpenWaterMark, projectDeclaration.getOpenWaterMark());
        }
        if (projectDeclaration.getWaterMark() != null) {
            updateWrapper.set(XhyProjectDeclaration::getWaterMark, projectDeclaration.getWaterMark());
        }
        if (projectDeclaration.getContentUrl() != null) {
            updateWrapper.set(XhyProjectDeclaration::getContentUrl, projectDeclaration.getContentUrl());
        }
        if (projectDeclaration.getCanResubmit() != null) {
            updateWrapper.set(XhyProjectDeclaration::getCanResubmit, projectDeclaration.getCanResubmit());
        }
        if (projectDeclaration.getProcessTemplateId() != null) {
            updateWrapper.set(XhyProjectDeclaration::getProcessTemplateId, projectDeclaration.getProcessTemplateId());
        }
        if (projectDeclaration.getApplyCompanyCheck() != null) {
            updateWrapper.set(XhyProjectDeclaration::getApplyCompanyCheck, projectDeclaration.getApplyCompanyCheck());
        }
        if (projectDeclaration.getApplyUserCheck() != null) {
            updateWrapper.set(XhyProjectDeclaration::getApplyUserCheck, projectDeclaration.getApplyUserCheck());
        }
        if (projectDeclaration.getIsDistinctUser() != null) {
            updateWrapper.set(XhyProjectDeclaration::getIsDistinctUser, projectDeclaration.getIsDistinctUser());
        }
        if (projectDeclaration.getIsTrimMean() != null) {
            updateWrapper.set(XhyProjectDeclaration::getIsTrimMean, projectDeclaration.getIsTrimMean());
        }
        if (projectDeclaration.getIsCheckRepeat() != null) {
            updateWrapper.set(XhyProjectDeclaration::getIsCheckRepeat, projectDeclaration.getIsCheckRepeat());
        }
        if (projectDeclaration.getCertId() != null) {
            updateWrapper.set(XhyProjectDeclaration::getCertId, projectDeclaration.getCertId());
        }
        if (projectDeclaration.getBranchId() != null) {
            updateWrapper.set(XhyProjectDeclaration::getBranchId, projectDeclaration.getBranchId());
        }

        // 管理部门三态：null = 本次未提交（不改该列）；0 = 前端「清空」指令，显式 set(NULL)；
        // 大于 0 = 写入已校验的部门 id。禁止把 0 落库：列表过滤把非空 manage_dept_id 当成「已指定部门」，
        // 落 0 会让该申报对普通管理员全员不可见，故在这里把 0（及非法负值）统一翻译成 NULL。
        Long manageDeptId = projectDeclaration.getManageDeptId();
        if (manageDeptId != null) {
            updateWrapper.set(XhyProjectDeclaration::getManageDeptId, manageDeptId > 0 ? manageDeptId : null);
        }

        // 设置更新时间
        updateWrapper.set(XhyProjectDeclaration::getUpdateTime, new Date());

        return this.update(updateWrapper);
    }

    @Override
    public List<Long> getAllDecIds(Integer shId, Boolean publishStatus, Boolean isMember) {
        return getAllDecIds(shId, publishStatus, isMember, null, null);
    }

    @Override
    public List<Long> getAllDecIds(Integer shId, Boolean publishStatus, Boolean isMember, Integer branchId) {
        // 原签名委托新方法：manageDeptIds 传 null 表示不加部门条件，保证老调用方行为完全不变
        return getAllDecIds(shId, publishStatus, isMember, branchId, null);
    }

    @Override
    public List<Long> getAllDecIds(Integer shId, Boolean publishStatus, Boolean isMember, Integer branchId, List<Long> manageDeptIds) {
        LambdaQueryWrapper<XhyProjectDeclaration> wrapper = getQueryWrapper(shId, publishStatus, isMember, branchId, manageDeptIds);
        return this.selectList(wrapper).stream().map(XhyProjectDeclaration::getId).collect(Collectors.toList());
    }

    @Override
    public List<Long> getAllDecIds(Integer shId, String title, Boolean publishStatus, Boolean isMember) {
        return getAllDecIds(shId, title, publishStatus, isMember, null);
    }

    @Override
    public List<Long> getAllDecIds(Integer shId, String title, Boolean publishStatus, Boolean isMember, Integer branchId) {
        LambdaQueryWrapper<XhyProjectDeclaration> wrapper = getQueryWrapper(shId, publishStatus, isMember, branchId, null);
        // 卡片统计复用列表标题条件，避免筛选后用当前页总数减全量记录数。
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(XhyProjectDeclaration::getTitle, title);
        }
        return this.selectList(wrapper).stream().map(XhyProjectDeclaration::getId).collect(Collectors.toList());
    }

    @Override
    public long countByManageDept(Integer shId, Long deptId) {
        // 入参缺失时没有可统计维度，直接返回 0；调用方（部门删除）对接口异常另有保守拒绝逻辑
        if (shId == null || deptId == null) {
            return 0L;
        }
        LambdaQueryWrapper<XhyProjectDeclaration> wrapper = new LambdaQueryWrapper<>();
        // sh_id 必带防跨协会统计；deleted 由 @TableLogic 自动补 deleted = 0（已下线申报仍占用部门，也计入）
        wrapper.eq(XhyProjectDeclaration::getShId, shId).eq(XhyProjectDeclaration::getManageDeptId, deptId);
        return this.count(wrapper);
    }

    @Override
    public XhyProjectDeclarationBo getByTitle(Integer shId, String decTitle) {
        LambdaQueryWrapper<XhyProjectDeclaration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclaration::getShId, shId).eq(XhyProjectDeclaration::getTitle, decTitle.trim());
        return selectLimitOne(wrapper);
    }

    private LambdaQueryWrapper<XhyProjectDeclaration> getQueryWrapper(Integer shId, Boolean publishStatus, Boolean isMember,
                                                                     Integer branchId, List<Long> manageDeptIds) {
        LambdaQueryWrapper<XhyProjectDeclaration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclaration::getShId, shId);
        if (publishStatus != null) {
            wrapper.eq(XhyProjectDeclaration::getPublishStatus, publishStatus);
        }
        if (branchId != null) {
            wrapper.eq(XhyProjectDeclaration::getBranchId, branchId);
        }
        //如果是非会员，只显示允许非会员申报的项目，否则显示全部
        if (!isMember) {
            wrapper.eq(XhyProjectDeclaration::getApplySubmitCheck, 0);
        }
        // 管理部门可见性过滤：null = 调用方不需要（MMS/小程序/高管/按分支筛选），不加条件；
        // 空集合 = 普通管理员不属于任何部门，只放行「分支机构 + 不限部门」；
        // 非空 = 再并上「管理部门 ∈ 我的部门」。
        // 这些 OR 条件必须用 and(w -> ...) 包成一个括号分组：裸 .or() 会与外层 sh_id、上下线等条件平级，
        // 拼出 (sh_id = ? AND ...) OR manage_dept_id IN (...) 的形状，反而把其它协会的申报放进来（跨协会越权）。
        if (manageDeptIds != null) {
            wrapper.and(w -> {
                w.gt(XhyProjectDeclaration::getBranchId, 0).or().isNull(XhyProjectDeclaration::getManageDeptId);
                if (!manageDeptIds.isEmpty()) {
                    w.or().in(XhyProjectDeclaration::getManageDeptId, manageDeptIds);
                }
            });
        }
        wrapper.orderByDesc(XhyProjectDeclaration::getPublishTime);
        return wrapper;
    }
}
