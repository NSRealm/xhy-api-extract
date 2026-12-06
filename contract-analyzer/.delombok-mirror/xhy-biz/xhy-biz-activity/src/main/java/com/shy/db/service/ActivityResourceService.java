package com.shy.db.service;

import com.shy.common.vo.ActivityResourceVo;
import com.shy.db.entity.ZpActivityResource;
import com.shy.db.entity.ZpActivityResourceGroup;
import com.shy.db.entity.ZpActivityResourceUser;
import com.shy.db.vo.ActivityResourceMsgVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/26
 */
public interface ActivityResourceService {

    /**
     * 宾客列表（资源分配，可分页）
     *
     * <p>会员/嘉宾分栏已下线，一律查全部宾客；按会员等级筛选用 {@code jobId}。</p>
     *
     * @param jobId 会员等级 id，为空表示不按会员等级筛选
     */
    Object getCustomerList(Integer activityId, Boolean seated, Integer shId, Integer page, Integer size,
                           String username, Integer resourceId, Integer sortType, Integer sortFiled, Integer jobId);

    void createGroup(ZpActivityResourceGroup table);

    Object getGroupList(Integer activityId, Integer page, Integer size, Integer resourceId);

    int seat(ZpActivityResourceUser user);

    void moveUser(Long id, Integer sortOrder);

    void moveTable(Integer tableId, Integer sortOrder);

    String export(Integer activityId, Integer resourceId);

    void updateGroup(ZpActivityResourceGroup group);

    Object groupUsers(Integer groupId, Integer activityId);

    List<ZpActivityResourceUser> getResourceGroupUsers(Integer shId, Integer resourceId, Integer tableId, String keyword);

    List<ZpActivityResourceGroup> getResourceGroups(Integer shId, Integer activityId, Integer resourceId);

    List<ZpActivityResourceUser> getTableUser(Integer tableId);

    List<ZpActivityResourceUser> removeGroupInsideVisUser(List<ZpActivityResourceUser> resourceUserList, Long userId);

    List<ZpActivityResourceGroup> getTableByActUserId(Long id);

    void deleteByActUserId(Integer shId, Long id);

    List<ZpActivityResource> getResourceList(Integer shId, Integer activityId);

    void initActivityResource(Integer shId, Integer activityId);

    void updateResource(ZpActivityResource resource);

    void createResource(ZpActivityResource resource);

    void updateUnallocatedSeat(Integer resourceId, String unallocatedSeat);

    ZpActivityResource getResourceById(Integer resourceId);

    ZpActivityResource getResourceById(Integer resourceId, Integer shId);

    ZpActivityResourceGroup getResourceGroupById(Integer groupId, Integer shId);

    ZpActivityResourceUser getResourceUserById(Long id, Integer shId);

    void sendNotice(Integer shId, Integer resourceId);

    void deleteByActUserIds(Integer xhId, List<Long> actUserIds);

    /**
     * 导入资源组用户的分配
     *
     * @param shId       商户id
     * @param activityId 活动id
     * @param resourceId 资源id
     * @param file       导入文件
     * @return 导入结果
     */
    Map<String, Object> importResourceUser(Integer shId, Integer activityId, Integer resourceId, MultipartFile file);

    void updateGroupNo(Long resourceUserId, String groupNo);

    List<ActivityResourceMsgVo> getMsgVarInfo(Integer shId, Integer resourceId);

    void autoSeat(Integer activityId, Integer resourceId);

    List<ActivityResourceVo> getSignUserAllocateResource(Integer shId, Integer activityId, Long signUserId);
}
