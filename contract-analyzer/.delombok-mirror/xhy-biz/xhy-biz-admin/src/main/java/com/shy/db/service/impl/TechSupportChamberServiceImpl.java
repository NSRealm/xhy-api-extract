package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ChamberBo;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.TokenUtils;
import com.shy.db.dao.TechSupportChamberMapper;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.XhyTechSupportFollowMapper;
import com.shy.db.dto.TechSupportChamberDto;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyTechSupportChamber;
import com.shy.db.entity.XhyTechSupportFollow;
import com.shy.db.service.TechSupportChamberService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.SupportRelationReqVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 技术支持service实现类
 * @author ：ZhaoYuhao
 * @date   ：2025/5/23 17:33
 */
@Service
public class TechSupportChamberServiceImpl implements TechSupportChamberService {

    @Autowired
    private TechSupportChamberMapper techSupportChamberMapper;
    @Autowired
    private XhyTechSupportFollowMapper followMapper;
    @Autowired
    private TkChamberMapper chamberMapper;

    /**
     * 保存技术支持-协会关联关系
     * @return
     */
    @EventListener(ChamberInitEvent.class)
    public void bindingTechSupport(ChamberInitEvent event){
        ChamberBo chamberBo = event.getChamberBo();
        XhyPrincipal principal = event.getPrincipal();
        //如当前用户为技术支持 添加和协会的关联关系
        if(AdminTypeEnum.TECH_SUPPORT.getKey() == principal.getIsAdmin()){
            XhyTechSupportChamber techSupportChamber = new XhyTechSupportChamber();
            techSupportChamber.setShId(chamberBo.getId());
            techSupportChamber.setUserId(principal.getUserId());
            techSupportChamber.setIsPrimary(true);
            techSupportChamber.setDeleted(false);
            techSupportChamber.setUserName(principal.getUsername());
            techSupportChamberMapper.insertSelective(techSupportChamber);
        }
    }

    /**
     * 保存技术支持-协会关联关系
     * @param reqVo
     * @return
     */
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public boolean batchInsert(SupportRelationReqVo reqVo){
        //删除已存在的关联记录
        logicDeleteByShId(reqVo.getShIds());
        //生成新的关联记录
        List<XhyTechSupportChamber> saveList = new ArrayList<>();
        saveList.addAll(buildSupportChamber(Collections.singletonList(reqVo.getPrimarySupport()), true, reqVo.getShIds()));
        saveList.addAll(buildSupportChamber(reqVo.getSubSupportList(), false, reqVo.getShIds()));
        return techSupportChamberMapper.batchInsertSelective(saveList)>0;
    }

    /**
     * 根据协会id逻辑删除
     * @return
     */
    private boolean logicDeleteByShId(List<Integer> shIds){
        if(CollUtil.isEmpty(shIds)){
            return false;
        }
        ZPExample example = new ZPExample(XhyTechSupportChamber.class);
        example.createCriteria().andIn("shId", shIds);
        XhyTechSupportChamber supportChamber = new XhyTechSupportChamber();
        supportChamber.setDeleted(true);
        return techSupportChamberMapper.updateByExampleSelective(supportChamber, example)>0;
    }

    /**
     * 构造入库对象
     */
    private List<XhyTechSupportChamber> buildSupportChamber(List<TechSupportChamberDto> dtoList, boolean isPrimary, List<Integer> shIds){
        if(dtoList == null){
            return null;
        }
        List<XhyTechSupportChamber> resList = new ArrayList<>();
        for (TechSupportChamberDto dto : dtoList) {
            for(Integer shId : shIds){
                XhyTechSupportChamber supportChamber = new XhyTechSupportChamber();
                supportChamber.setUserName(dto.getUserName());
                supportChamber.setUserId(dto.getUserId());
                supportChamber.setIsPrimary(isPrimary);
                supportChamber.setShId(shId);
                resList.add(supportChamber);
            }
        }
        return resList;
    }

    /**
     * 批量查询技术支持-协会关联关系list
     */
    @Override
    public List<XhyTechSupportChamber> batchSelect(List<Integer> shIds){
        ZPExample example = new ZPExample(XhyTechSupportChamber.class);
        example.createCriteria()
                .andIn("shId", shIds)
                .andEqualTo("deleted", false);
        return techSupportChamberMapper.selectByExample(example);
    }

    @Override
    public XhyTechSupportChamber findPrimaryByShId(Integer shId) {
        if (shId == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyTechSupportChamber.class);
        example.createCriteria()
                .andEqualTo("shId", shId)
                .andEqualTo("isPrimary", true)
                .andEqualTo("deleted", false);
        return techSupportChamberMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyTechSupportChamber> listPrimary() {
        ZPExample example = new ZPExample(XhyTechSupportChamber.class);
        example.createCriteria()
                .andEqualTo("isPrimary", true)
                .andEqualTo("deleted", false);
        return techSupportChamberMapper.selectByExample(example);
    }

    @Override
    public XhyTechSupportChamber findByUserIdAndShId(Long userId, Integer shId) {
        if (userId == null || shId == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyTechSupportChamber.class);
        example.createCriteria()
                .andEqualTo("userId", userId)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", false);
        return techSupportChamberMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<Long> getByShId(Integer id) {
        ZPExample example = new ZPExample(XhyTechSupportChamber.class);
        example.createCriteria()
                .andEqualTo("shId", id)
                .andEqualTo("deleted", false);
        return techSupportChamberMapper.selectByExample(example).stream().map(XhyTechSupportChamber::getUserId).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> followList(Integer shId, Integer page, Integer size) {
        Map<String, Object> map = new HashMap<>();
        ZPExample example = new ZPExample(XhyTechSupportFollow.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<XhyTechSupportFollow> supportFollows = followMapper.selectByExample(example);
        map.put("list", supportFollows);
        map.put("total", ((int) PageInfo.of(supportFollows).getTotal()));
        return map;
    }

    @Override
    public void addChamberFollow(Integer shId, String content, XhyPrincipal principal) {
        addChamberFollow(shId, content, principal, null, null);
    }

    @Override
    public void addChamberFollow(Integer shId, String content, XhyPrincipal principal, String handlerIds, String handlerNames) {
        addChamberFollow(shId, content, principal, handlerIds, handlerNames, null);
    }

    @Override
    public void addChamberFollow(Integer shId, String content, XhyPrincipal principal, String handlerIds, String handlerNames, String attachments) {
        insertFollow(shId, content, 0, null, handlerIds, handlerNames, attachments, principal);
    }

    @Override
    public void addChamberTodo(Integer shId, String content, String todoId, XhyPrincipal principal) {
        insertFollow(shId, content, 1, todoId, null, null, null, principal);
    }

    @Override
    public void completeFollow(Long id) {
        if (id == null) {
            throw new ValidateException("跟进记录不存在");
        }
        XhyTechSupportFollow follow = followMapper.selectByPrimaryKey(id);
        if (follow == null || Boolean.TRUE.equals(follow.getDeleted())) {
            throw new ValidateException("跟进记录不存在");
        }
        follow.setTodoStatus(1);
        follow.setUpdateTime(new Date());
        followMapper.updateByPrimaryKeySelective(follow);
    }

    @Override
    public List<XhyTechSupportFollow> listTodosByUserIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyTechSupportFollow.class);
        example.or().andIn("userId", userIds).andEqualTo("recordType", 1).andEqualTo("deleted", 0).andEqualTo("todoStatus", 0);
        example.setOrderByClause("create_time desc");
        List<XhyTechSupportFollow> list = followMapper.selectByExample(example);
        return list == null ? Collections.emptyList() : list;
    }

    @Override
    public List<XhyTechSupportFollow> listAssignedFollows() {
        ZPExample example = new ZPExample(XhyTechSupportFollow.class);
        example.or().andIsNotNull("handlerIds").andNotEqualTo("handlerIds", "")
                .andEqualTo("deleted", 0).andEqualTo("todoStatus", 0);
        example.setOrderByClause("create_time desc");
        List<XhyTechSupportFollow> list = followMapper.selectByExample(example);
        return list == null ? Collections.emptyList() : list;
    }

    private void insertFollow(Integer shId, String content, Integer recordType, String todoId,
                              String handlerIds, String handlerNames, String attachments, XhyPrincipal principal) {
        XhyTechSupportFollow follow = new XhyTechSupportFollow();
        follow.setShId(shId);
        follow.setContent(content);
        follow.setRecordType(recordType);
        follow.setTodoId(todoId);
        follow.setHandlerIds(handlerIds);
        follow.setHandlerNames(handlerNames);
        follow.setAttachments(attachments);
        follow.setTodoStatus(0);
        follow.setUserId(principal.getUserId());
        follow.setUserName(principal.getUsername());
        followMapper.insertSelective(follow);

        TkChamber chamber = new TkChamber();
        chamber.setId(shId);
        chamber.setLastFollowTime(new Date());
        chamberMapper.updateByPrimaryKeySelective(chamber);
    }

}
