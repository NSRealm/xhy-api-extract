package com.shy.db.service;

import com.shy.db.dto.GroupUserDto;
import com.shy.db.entity.ZpGroup;
import com.shy.db.vo.ReceiptSendUserVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/1/11
 * @desc
 */
public interface GroupService {

    List<ZpGroup> getGroupList(Integer shId, String groupName);

    Long createGroup(ZpGroup group);

    void updateGroup(ZpGroup group);

    /**
     * 管理端更新分组：先按 id + sh_id 校验归属，再覆盖租户。
     */
    void updateGroup(ZpGroup group, Integer shId);

    Map<String, Object> getGroupUsers(Long groupId);

    /**
     * 管理端查询分组用户：先校验分组属于当前租户。
     */
    Map<String, Object> getGroupUsers(Long groupId, Integer shId);

    void saveGroupUser(GroupUserDto groupUserDto);

    /**
     * 管理端保存分组用户：分组、成员与删除项均限制在当前租户内。
     */
    void saveGroupUser(GroupUserDto groupUserDto, Integer shId);

    void clearGroup(Long groupId);

    /**
     * 管理端清空分组用户：先校验分组属于当前租户。
     */
    void clearGroup(Long groupId, Integer shId);

    List<ReceiptSendUserVO> importUser(MultipartFile file, Long groupId, Integer shId) throws IOException;
}
