package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclarationResultLogDao;
import com.declare.dao.XhyProjectDeclarationResultTypeDao;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.entity.bo.XhyProjectDeclarationResultLogBo;
import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.po.XhyProjectDeclarationResultType;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.service.ProjectResultTypeService;
import com.shy.common.dto.DeclareRecordResultLabelDto;
import com.shy.common.util.AssertUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 项目申报-评选结果类型表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@Service
public class ProjectResultTypeServiceImpl implements ProjectResultTypeService {

    @Autowired
    private XhyProjectDeclarationResultTypeDao projectDeclarationResultTypeDao;
    @Autowired
    private XhyProjectDeclarationResultLogDao resultLogDao;
    @Autowired
    private XhyProjectDeclareRecordDao recordDao;

    public static final String[] defaultResultTypes = {"通过", "淘汰", "待定"};

    @Override
    public List<XhyProjectDeclarationResultTypeBo> getByDeclarationId(Integer shId, Long declarationId, Long nodeId) {
        return projectDeclarationResultTypeDao.getByDeclarationId(shId, declarationId, nodeId);
    }

    @Override
    public boolean save(XhyProjectDeclarationResultTypeBo resultTypeBo) {
        checkDuplicate(resultTypeBo);
        resultTypeBo.create();
        return projectDeclarationResultTypeDao.save(resultTypeBo);
    }

    @Override
    public boolean updateById(XhyProjectDeclarationResultTypeBo resultTypeBo) {
        // 先按 id 取库中记录确认归属，防止把其他协会的结果类型改到自己协会名下
        XhyProjectDeclarationResultType exist = projectDeclarationResultTypeDao.getById(resultTypeBo.getId());
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), resultTypeBo.getShId()),
                "评选结果类型不存在或无操作权限");
        checkDuplicate(resultTypeBo);
        resultTypeBo.update();
        return projectDeclarationResultTypeDao.updateById(resultTypeBo);
    }

    /**
     * 校验是否已存在相同结果配置项
     */
    private void checkDuplicate(XhyProjectDeclarationResultTypeBo resultTypeBo){
        List<XhyProjectDeclarationResultTypeBo> resultTypeBos = getByDeclarationId(resultTypeBo.getShId(), resultTypeBo.getDeclarationId(), resultTypeBo.getNodeId());
        boolean isExist = resultTypeBos.stream().anyMatch(e -> Objects.equals(resultTypeBo.getName(), e.getName()) && !Objects.equals(resultTypeBo.getId(), e.getId()));
        AssertUtils.error(isExist, "已存在同名配置项，请勿重复配置！");
    }

    @Override
    public boolean deleteById(Integer shId, Long id) {
        // 删除前按 id 取库中记录确认归属，禁止跨协会删除
        XhyProjectDeclarationResultType exist = projectDeclarationResultTypeDao.getById(id);
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), shId),
                "评选结果类型不存在或无操作权限");
        return projectDeclarationResultTypeDao.removeById(id);
    }

    @Override
    public void initDefaultType(Integer shId, Long declareId, Long nodeId){
        List<XhyProjectDeclarationResultTypeBo> resultTypeBos = projectDeclarationResultTypeDao.getByDeclarationId(shId, declareId, nodeId);
        //已存在则不进行初始化
        if(CollUtil.isEmpty(resultTypeBos)){
            List<XhyProjectDeclarationResultTypeBo> saves = new ArrayList<>();
            for (String resultType : defaultResultTypes) {
                XhyProjectDeclarationResultTypeBo resultTypeBo = new XhyProjectDeclarationResultTypeBo();
                resultTypeBo.setShId(shId);
                resultTypeBo.setDeclarationId(declareId);
                resultTypeBo.setNodeId(nodeId);
                resultTypeBo.setName(resultType);
                resultTypeBo.create();
                saves.add(resultTypeBo);
            }
            projectDeclarationResultTypeDao.batchInsert(saves);
        }
    }

    @Override
    public XhyProjectDeclarationResultTypeBo findById(Long id){
        return projectDeclarationResultTypeDao.findById(id);
    }

    @Override
    public List<XhyProjectDeclarationResultTypeBo> findByIds(List<Long> ids){
        return projectDeclarationResultTypeDao.findByIds(ids);
    }

    /**
     * 复制评审结果类型
     */
    @Override
    public void copy(Integer shId, Long sourceDeclareId, Long newDeclareId, Map<Long, Long> nodeIdMap){
        //获取所有结果类型
        List<XhyProjectDeclarationResultTypeBo> resultTypeBos = projectDeclarationResultTypeDao.getWithAllNode(shId, sourceDeclareId);
        for (XhyProjectDeclarationResultTypeBo resultTypeBo : resultTypeBos) {
            resultTypeBo.setDeclarationId(newDeclareId);
            if(resultTypeBo.getNodeId() != null){
                resultTypeBo.setNodeId(nodeIdMap.get(resultTypeBo.getNodeId()));
            }
            resultTypeBo.create();
        }
        projectDeclarationResultTypeDao.batchInsert(resultTypeBos);
    }

    /**
     * 获取和申报记录关联的结果对象
     * @return
     */
    @Override
    public Map<Long, XhyProjectDeclarationResultTypeBo> getRelResultType(List<Long> recordIds, Long nodeId){
        if (CollUtil.isEmpty(recordIds)) {
            return Collections.emptyMap();
        }
        //不指定节点，nodeId 传 null 查全局
        if (nodeId == null) {
            List<XhyProjectDeclareRecordBo> recordBoList = recordDao.findByIds(recordIds);
            List<Long> typeIds = recordBoList.stream().map(XhyProjectDeclareRecord::getResultTypeId).filter(Objects::nonNull).collect(Collectors.toList());
            List<XhyProjectDeclarationResultTypeBo> typeBos = projectDeclarationResultTypeDao.findByIds(typeIds);
            Map<Long, XhyProjectDeclarationResultTypeBo> typeMap = typeBos.stream()
                    .collect(Collectors.toMap(XhyProjectDeclarationResultTypeBo::getId, e -> e, (a, b) -> a));
            return recordBoList.stream().filter(e -> typeMap.containsKey(e.getResultTypeId()))
                    .collect(Collectors.toMap(XhyProjectDeclareRecord::getId, e -> typeMap.get(e.getResultTypeId())));
        }

        // 获取这些记录的最新结果日志（）
        List<XhyProjectDeclarationResultLogBo> resultLogs = resultLogDao.getResultLogs(recordIds, nodeId);
        if (CollUtil.isEmpty(resultLogs)) {
            return Collections.emptyMap();
        }
        // 提取结果类型ID
        List<Long> resultTypeIds = resultLogs.stream()
                .map(XhyProjectDeclarationResultLogBo::getResultTypeId)
                .distinct()
                .collect(Collectors.toList());
        List<XhyProjectDeclarationResultTypeBo> typeBos = projectDeclarationResultTypeDao.findByIds(resultTypeIds);
        if (CollUtil.isEmpty(typeBos)) {
            return Collections.emptyMap();
        }
        Map<Long, XhyProjectDeclarationResultTypeBo> typeMap = typeBos.stream()
                .collect(Collectors.toMap(XhyProjectDeclarationResultTypeBo::getId, e -> e, (a, b) -> a));
        // 返回 recordId -> 对应结果类型对象 的映射（如有多条日志，取第一条）
        return resultLogs.stream()
                .filter(e -> typeMap.containsKey(e.getResultTypeId()))
                .collect(Collectors.toMap(
                        XhyProjectDeclarationResultLogBo::getRecordId,
                        e -> typeMap.get(e.getResultTypeId()),
                        (a, b) -> a
                ));
    }

    @Override
    public List<DeclareRecordResultLabelDto> getDeclareResultDisplayNamesByRecordIds(List<Long> recordIds,
                                                                                    Long processNodeId) {
        if (CollUtil.isEmpty(recordIds)) {
            return Collections.emptyList();
        }
        List<Long> ids = recordIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, XhyProjectDeclarationResultTypeBo> globalMap = getRelResultType(ids, null);
        Map<Long, XhyProjectDeclarationResultTypeBo> nodeMap =
                processNodeId == null ? Collections.emptyMap() : getRelResultType(ids, processNodeId);
        List<DeclareRecordResultLabelDto> out = new ArrayList<>();
        for (Long rid : ids) {
            XhyProjectDeclarationResultTypeBo t = nodeMap.get(rid);
            if (t == null) {
                t = globalMap.get(rid);
            }
            if (t == null || StrUtil.isBlank(t.getName())) {
                continue;
            }
            DeclareRecordResultLabelDto dto = new DeclareRecordResultLabelDto();
            dto.setRecordId(rid);
            dto.setResultLabel(t.getName());
            out.add(dto);
        }
        return out;
    }

    @Override
    public Map<Long, String> getByIds(List<Long> resultTypeIds) {
        if (CollUtil.isEmpty(resultTypeIds)) {
            return new HashMap<>(0);
        }
        return projectDeclarationResultTypeDao.findByIds(resultTypeIds).stream()
                .collect(Collectors.toMap(XhyProjectDeclarationResultType::getId, XhyProjectDeclarationResultType::getName));
    }

}
