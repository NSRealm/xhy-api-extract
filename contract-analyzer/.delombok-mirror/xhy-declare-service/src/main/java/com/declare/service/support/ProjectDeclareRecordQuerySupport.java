package com.declare.service.support;

import com.declare.dao.XhyProjectDeclareRecordCompanyDao;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.dao.XhyProjectDeclareRecordUserDao;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectDeclareRecordCompanyBo;
import com.declare.entity.bo.XhyProjectDeclareRecordUserBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 项目申报记录（含关联申报单位 / 申报人员）查询支撑（declare 域，只依赖 3 个 DAO）。
 * <p>
 * 由 {@code ProjectDeclarationServiceImpl#batchGetRecordWithRelation} 原样下沉而来（逻辑逐行一致）：
 * 原先该方法被 {@code ExpertGroupServiceImpl} 直接调用，形成
 * {@code ProjectDeclarationServiceImpl ⇄ ExpertGroupServiceImpl} 的循环依赖。
 * 下沉为支撑类后双方都只依赖本类，依赖方向回到无环（xhy Bean 循环依赖治理 #4049 环7）。
 * <p>
 * 约束：本类只允许注入 DAO / 公共工具，**不得注入任何业务 Service**，否则环会以更长的形式重现。
 */
@Component
public class ProjectDeclareRecordQuerySupport {

    @Autowired
    private XhyProjectDeclareRecordDao projectDeclareRecordDao;
    @Autowired
    private XhyProjectDeclareRecordCompanyDao projectDeclareRecordCompanyDao;
    @Autowired
    private XhyProjectDeclareRecordUserDao projectDeclareRecordUserDao;

    /**
     * 查询申报记录，并回填关联的申报单位与申报人员（与原 ProjectDeclarationServiceImpl 同名方法等价）
     */
    public List<XhyProjectDeclareRecordBo> batchGetRecordWithRelation(Integer shId, List<Long> recordIds) {
        //查询申报记录
        List<XhyProjectDeclareRecordBo> recordBos = projectDeclareRecordDao.findByRecordIds(shId, recordIds);
        //获取关联的申报单位和申报人员数据
        Map<Long, List<XhyProjectDeclareRecordCompanyBo>> recordCompanyMap =
                projectDeclareRecordCompanyDao.findByRecordIds(recordIds, 1);
        Map<Long, List<XhyProjectDeclareRecordUserBo>> recordUserMap =
                projectDeclareRecordUserDao.findByRecordIds(recordIds, 1);
        for (XhyProjectDeclareRecordBo recordBo : recordBos) {
            recordBo.setRefRecordCompanies(recordCompanyMap.getOrDefault(recordBo.getId(), new ArrayList<>()));
            recordBo.setRefRecordUsers(recordUserMap.getOrDefault(recordBo.getId(), new ArrayList<>()));
        }
        return recordBos;
    }
}
