package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyProjectDeclaration;

import java.util.List;

/**
 * <p>
 * 项目申报表 服务类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface XhyProjectDeclarationDao extends XhyBaseDao<XhyProjectDeclaration, XhyProjectDeclarationBo> {

    XhyPage<XhyProjectDeclarationBo> getList(Integer shId, String title, Boolean publishStatus, Boolean isMember,
                                             Integer branchId, Integer page, Integer size);

    /**
     * 列表查询（带管理部门可见性过滤）。
     *
     * @param manageDeptIds null = 不加部门条件（MMS/小程序/高管/按分支筛选）；空集合 = 只看「分支机构 + 不限部门」；
     *                      非空 = 再看「管理部门 ∈ 我的部门」
     */
    XhyPage<XhyProjectDeclarationBo> getList(Integer shId, String title, Boolean publishStatus, Boolean isMember,
                                             Integer branchId, List<Long> manageDeptIds, Integer page, Integer size);

    List<XhyProjectDeclarationBo> getByShId(Integer shId);

    XhyPage<XhyProjectDeclarationBo> getByIds(Integer shId, List<Long> declarationIds, Integer pageNum, Integer pageSize);

    /**
     * 更新项目申报对象，支持endTime、resubmitDeadlineTime字段设置为null
     *
     * @param projectDeclaration 项目申报对象
     * @return 是否更新成功
     */
    boolean updateProjectDeclaration(XhyProjectDeclaration projectDeclaration);

    List<Long> getAllDecIds(Integer shId, Boolean publishStatus, Boolean isMember);

    List<Long> getAllDecIds(Integer shId, Boolean publishStatus, Boolean isMember, Integer branchId);

    /** 按列表同口径（含管理部门过滤）取全部申报主题 ID；manageDeptIds 语义见 getList 重载。 */
    List<Long> getAllDecIds(Integer shId, Boolean publishStatus, Boolean isMember, Integer branchId, List<Long> manageDeptIds);

    /** 按列表相同条件查询全部申报主题 ID，用于卡片统计保持与列表一致。 */
    List<Long> getAllDecIds(Integer shId, String title, Boolean publishStatus, Boolean isMember);

    List<Long> getAllDecIds(Integer shId, String title, Boolean publishStatus, Boolean isMember, Integer branchId);

    /**
     * 统计某协会下「管理部门 = deptId」的未删除申报条数（含已下线申报）。
     * 供部门删除前校验引用，@TableLogic 自动补 deleted = 0。
     */
    long countByManageDept(Integer shId, Long deptId);

    XhyProjectDeclarationBo getByTitle(Integer shId, String decTitle);
}
