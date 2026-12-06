package com.shy.db.spi.process;

import com.shy.db.dao.XhyProcessNodeMapper;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * {@link ProcessNodeRefReadSpi} 实现（禅道 #4063）：由 {@code xhy-biz-process} 提供，供部门域调用。
 * <p>
 * 叶子约束（设计说明书 §4）：本类**只注入 Mapper**，不要注入 ProcessTemplateService 等重 Service ——
 * 否则一旦部门域被 admin 侧其他 Service 依赖，就会形成
 * 「部门Service → 本类 → ProcessTemplateService → AdminService → 部门Service」的 bean 环。
 */
@Component
public class ProcessNodeRefReadSpiImpl implements ProcessNodeRefReadSpi {

    @Resource
    private XhyProcessNodeMapper processNodeMapper;

    @Override
    public boolean existsNodeUsingOperateUser(Integer shId, String operateUserType, Long operateUserId) {
        if (operateUserType == null || operateUserId == null) {
            return false;
        }
        return processNodeMapper.countNodeByOperateUser(shId, operateUserType, operateUserId) > 0;
    }

    @Override
    public int updateNodeOperateUserName(Integer shId, String operateUserType, Long operateUserId,
                                         String operateUserName) {
        if (operateUserType == null || operateUserId == null) {
            return 0;
        }
        XhyProcessNode update = new XhyProcessNode();
        update.setOperateUserName(operateUserName);
        update.setUpdateTime(new Date());
        ZPExample example = new ZPExample(XhyProcessNode.class);
        example.and().andEqualTo("shId", shId).andEqualTo("operateUserType", operateUserType)
                .andEqualTo("operateUserId", operateUserId).andEqualTo("deleted", false);
        // 一条 UPDATE 同步该协会下所有引用它的节点，不循环
        return processNodeMapper.updateByExampleSelective(update, example);
    }
}
