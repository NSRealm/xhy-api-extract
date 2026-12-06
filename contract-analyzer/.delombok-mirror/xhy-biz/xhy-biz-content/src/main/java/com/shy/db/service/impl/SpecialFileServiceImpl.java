package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.bo.MemberBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.event.TagDeleteEvent;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.client.InfoClient;
import com.shy.db.dao.ZpSpecialFileMapper;
import com.shy.db.entity.*;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.member.ResourcePermissionSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/9/30
 */
@Service
public class SpecialFileServiceImpl implements SpecialFileService, SortDragEnable {

    @Resource
    private ZpSpecialFileMapper specialFileMapper;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ResourcePermissionSpi resourcePermissionSpi;
    @Autowired
    private RoleService roleService;
    @Resource
    private ArticleInteractiveService articleInteractiveService;
    @Resource
    private MemberUserSpi memberUserSpi;
    @Resource
    private TagService tagService;

    @Override
    public Map<String, Object> getList(Integer shId, Integer page, Integer size, Integer tagId, String keyword) {
        Map<String, Object> map = new HashMap<>();

        ZPExample example = new ZPExample(ZpSpecialFile.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);

        if (tagId != null) {
            example.and().andEqualTo("tagId", tagId);
        }
        if (StringUtils.isNotBlank(keyword)) {
            example.and().andLike("fileName", "%" + keyword + "%");
        }
        example.setOrderByClause("sort_order asc, create_time desc");
        PageHelper.startPage(page, size);
        List<ZpSpecialFile> list = specialFileMapper.selectByExample(example);
        if (list.isEmpty()) {
            return map;
        }
        List<Long> fileIds = list.stream().map(e -> e.getId().longValue()).collect(Collectors.toList());
        Map<Long, ArticleInteractiveData> interactiveDataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 8, fileIds);
        list.forEach(e -> e.setViewCount(interactiveDataMap.getOrDefault(e.getId().longValue(),new ArticleInteractiveData()).getViews()));
        setFilePermission(shId, list);

        map.put("total", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    private void setFilePermission(Integer shId, List<ZpSpecialFile> list) {
        List<ZpRole> roleList = roleService.getList(shId);
        Map<Integer, String> roleNameMap = roleList.stream().filter(e -> e.getRoleCode() < 4)
                .collect(Collectors.toMap(ZpRole::getRoleCode, ZpRole::getRoleName));
        List<Integer> tagIds = list.stream()
                .filter(e -> Objects.equals(e.getPermissionType(), ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))
                .map(ZpSpecialFile::getPermissionTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, String> tagNameMap = tagService.getTagByIds(tagIds).stream()
                .filter(e -> Objects.equals(shId, e.getShId()))
                .collect(Collectors.toMap(XhyTag::getId, XhyTag::getTagName));
        list.forEach(e -> {
            // permission 是各端共用的展示名称，等级与标签都只返回名称本身，避免各端再裁剪前缀
            if (Objects.equals(e.getPermissionType(), ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) {
                e.setPermission(tagNameMap.getOrDefault(e.getPermissionTagId(), "已删除"));
            } else {
                e.setPermission(roleNameMap.getOrDefault(e.getRoleCode(), RoleLevelEnum.VISITOR.getDesc()));
            }
        });
    }

    private List<Integer> getReadableMemberTagIds(Integer shId, Long userId) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
        if (user == null || !Boolean.FALSE.equals(user.getDeleted()) || !Objects.equals(shId, user.getShId())) {
            return Collections.emptyList();
        }
        // 按登录人的全部会员关系授权；会费到期不影响标签权限。
        List<Long> memberIds = user.getMemberInfos().stream()
                .filter(e -> Objects.equals(shId, e.getShId()) && Boolean.FALSE.equals(e.getDeleted()))
                .filter(e -> isMemberReader(e, userId))
                .map(MemberBo::getId).distinct().collect(Collectors.toList());
        // 普通员工不在代表人、联络人会籍中，仅在员工权限配置允许时继承所属单位的标签。
        memberIds.addAll(resourcePermissionSpi.getEmployeeTagMemberIds(shId, user.getCompanyId(),
                user.getAuthStatus(), EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId()));
        List<Integer> tagIds = tagService.getTagIdsBySubjectIds(shId, memberIds, 1).values().stream()
                .flatMap(Collection::stream).distinct().collect(Collectors.toList());
        return tagService.getTagByIds(tagIds).stream()
                .filter(e -> Objects.equals(shId, e.getShId()))
                .map(XhyTag::getId).collect(Collectors.toList());
    }

    private boolean isMemberReader(MemberBo member, Long userId) {
        if (Objects.equals(member.getMemberType(), MemberTypeEnum.PERSONAL.getMemberType())) {
            return Objects.equals(member.getUserId(), userId);
        }
        if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())
                || Objects.equals(member.getMemberType(), MemberTypeEnum.TEAM.getMemberType())) {
            return Objects.equals(member.getUserId(), userId) || Objects.equals(member.getUserType(), 3);
        }
        return false;
    }

    @EventListener(TagDeleteEvent.class)
    public void cleanTag(TagDeleteEvent event) {
        if (!event.getType().equals(ClassificationTypeEnum.SPECIAL_FILE.getType())) {
            return;
        }
        ZPExample example = new ZPExample(ZpSpecialFile.class);
        example.or().andEqualTo("shId", event.getShId()).andEqualTo("tagId", event.getTagId())
                .andEqualTo("deleted", 0);
        List<ZpSpecialFile> files = specialFileMapper.selectByExample(example);
        if (!files.isEmpty()) {
            files.forEach(e -> e.setTagId(null));
            specialFileMapper.batchUpdate(files);
        }
    }

    private List<ZpSpecialFile> getSpecialFilesWithRoleCode(Integer shId, Integer page, Integer size, Integer roleCode,
                                                         Long userId, Integer tagId, String keyword) {
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting == null) {
            throw new ValidateException("invalid argument!");
        }
        boolean showAll = Boolean.TRUE.equals(chamberSetting.getFileShowAll());
        List<Integer> memberTagIds = showAll ? Collections.emptyList() : getReadableMemberTagIds(shId, userId);
        // 权限条件在分页前执行，避免总数和翻页结果不一致。
        PageHelper.startPage(page, size);
        return specialFileMapper.getListWithPermission(shId, roleCode, memberTagIds, showAll, tagId, keyword);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(ZpSpecialFile specialFile) {
        if (specialFile == null || specialFile.getShId() == null || specialFile.getShId() <= 0) {
            throw new ValidateException("协会参数错误");
        }
        specialFile.setUpdateTime(new Date());
        if (specialFile.getId() == null) {
            preparePermission(specialFile, null);
            if (specialFile.getPublishStatus() != null && specialFile.getPublishStatus()) {
                specialFile.setPublishTime(new Date());
            }
            specialFile.setCreateTime(new Date());
            // 新文件排在最前面：将已有文件 sort_order 后移，新文件设为 1
            specialFileMapper.increaseSortOrder(specialFile.getShId(), 1);
            specialFile.setSortOrder(1);
            specialFileMapper.insertSelective(specialFile);
        } else {
            ZpSpecialFile dbFile = specialFileMapper.selectByPrimaryKey(specialFile.getId());
            if (dbFile == null || !Boolean.FALSE.equals(dbFile.getDeleted())
                    || !Objects.equals(specialFile.getShId(), dbFile.getShId())) {
                throw new ValidateException("文件不存在或无权操作");
            }
            preparePermission(specialFile, dbFile);
            if (specialFile.getPublishStatus() != null && specialFile.getPublishStatus() && !dbFile.getPublishStatus()) {
                specialFile.setPublishTime(new Date());
            }
            specialFileMapper.updateByPrimaryKeySelective(specialFile);
        }
    }

    private void preparePermission(ZpSpecialFile file, ZpSpecialFile dbFile) {
        // 上下线等部分更新不携带权限字段，必须保留已保存的权限。
        if (dbFile != null && file.getPermissionType() == null
                && file.getPermissionTagId() == null && file.getRoleCode() == null) {
            return;
        }
        Integer permissionType = file.getPermissionType();
        if (permissionType == null) {
            permissionType = dbFile == null || dbFile.getPermissionType() == null
                    ? ZpSpecialFile.PERMISSION_BY_ROLE : dbFile.getPermissionType();
        }
        if (permissionType == ZpSpecialFile.PERMISSION_BY_MEMBER_TAG) {
            Integer tagId = file.getPermissionTagId();
            if (tagId == null && file.getPermissionType() == null && dbFile != null) {
                tagId = dbFile.getPermissionTagId();
            }
            if (tagId == null || tagId <= 0 || tagService.getTagByIds(Collections.singletonList(tagId)).stream()
                    .noneMatch(e -> Objects.equals(file.getShId(), e.getShId()))) {
                throw new ValidateException("请选择本协会有效的会员标签");
            }
            file.setPermissionTagId(tagId);
            // 标签文件不参与等级授权，旧等级判断也应拒绝提供链接。
            file.setRoleCode(RoleLevelEnum.CHAIRMAN.getRoleCode() - 1);
        } else if (permissionType == ZpSpecialFile.PERMISSION_BY_ROLE) {
            Integer roleCode = file.getRoleCode() != null ? file.getRoleCode() : dbFile == null ? null : dbFile.getRoleCode();
            boolean unchangedRole = dbFile != null
                    && (dbFile.getPermissionType() == null || dbFile.getPermissionType() == ZpSpecialFile.PERMISSION_BY_ROLE)
                    && Objects.equals(roleCode, dbFile.getRoleCode());
            if (roleCode == null || (!unchangedRole && !Objects.equals(roleCode, RoleLevelEnum.VISITOR.getRoleCode())
                    && (roleCode < RoleLevelEnum.CHAIRMAN.getRoleCode() || roleCode >= RoleLevelEnum.GUEST.getRoleCode()
                    || roleService.getByRoleCode(file.getShId(), roleCode) == null))) {
                throw new ValidateException("请选择有效的会员等级");
            }
            file.setRoleCode(roleCode);
            file.setPermissionTagId(0);
        } else {
            throw new ValidateException("阅读权限方式错误");
        }
        file.setPermissionType(permissionType);
    }

    private Integer getCountByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpSpecialFile.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return specialFileMapper.selectCountByExample(example);
    }

    @Override
    public void delete(Integer id, Integer shId) {
        ZpSpecialFile theFile = specialFileMapper.selectByPrimaryKey(id);
        if (theFile == null || Boolean.TRUE.equals(theFile.getDeleted())
                || !Objects.equals(theFile.getShId(), shId)) {
            throw new ValidateException("文件不存在或无权操作");
        }
        specialFileMapper.logicDeleteById(id);
        // 修正排序号
        specialFileMapper.updateSortOrder(theFile.getShId(), theFile.getSortOrder());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(Integer shId, List<Integer> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }
        List<Integer> idList = fileIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        for (Integer id : idList) {
            ZpSpecialFile file = specialFileMapper.selectByPrimaryKey(id);
            if (file == null || Boolean.TRUE.equals(file.getDeleted())) {
                throw new ValidateException("文件不存在或已删除");
            }
            if (!shId.equals(file.getShId())) {
                throw new ValidateException("无权操作该文件");
            }
            delete(id, shId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpSpecialFile read(Integer shId, Integer id, Long memberId, Long userId) {
        ZpSpecialFile file = specialFileMapper.selectByPrimaryKey(id);

        if (file == null || !Objects.equals(shId, file.getShId())
                || !Boolean.FALSE.equals(file.getDeleted()) || !Boolean.TRUE.equals(file.getPublishStatus())) {
            throw new ValidateException("文件不存在或已失效！");
        }

        boolean canRead;
        if (Objects.equals(file.getPermissionType(), ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) {
            canRead = getReadableMemberTagIds(shId, userId).contains(file.getPermissionTagId());
        } else if (file.getPermissionType() == null || file.getPermissionType() == ZpSpecialFile.PERMISSION_BY_ROLE) {
            Integer roleCode = resourcePermissionSpi.getUserRoleCode(shId, userId, EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId());
            canRead = file.getRoleCode() != null && roleCode <= file.getRoleCode();
        } else {
            canRead = false;
        }
        if (!canRead) {
            file.setFileUrl(null);
        }
        setFilePermission(shId, Collections.singletonList(file));

        if (userId != null && userId > 0 && file.getFileUrl() != null) {
            ZpArticleInteractive viewRecords = new ZpArticleInteractive();
            viewRecords.setArticleId(Long.valueOf(id));
            viewRecords.setUserId(userId);
            viewRecords.setType(8);
            viewRecords.setShId(shId);
            articleInteractiveService.addInteractive(viewRecords);
        }

        return file;
    }

    @Override
    public ZpSpecialFile findById(Integer id) {
        return specialFileMapper.selectByPrimaryKey(id);
    }

    @Override
    public Map<String, Object> getListWithRoleCode(Integer shId, Integer page, Integer size, XhyPrincipal principal, Integer tagId, String keyword) {
        return getListWithRoleCode(shId, page, size, principal.getUserId(), principal.getMemberId(), tagId, keyword);
    }

    @Override
    public Map<String, Object> getListWithRoleCode(Integer shId, Integer page, Integer size, Long userId, Long memberId,
                                                   Integer tagId, String keyword) {
        //根据当前用户的userId memberId 和资源 去获取角色 roleCode
        Integer roleCode = resourcePermissionSpi.getUserRoleCode(shId, userId, EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId());

        //根据roleCode 获取文件库集合
        List<ZpSpecialFile> list = getSpecialFilesWithRoleCode(shId, page, size, roleCode, userId, tagId, keyword);

        //设置每一个文件的文件地址为空
        list.forEach(e -> {
            e.setFileUrl(null);
        });

        //设置文件许可
        setFilePermission(shId, list);

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);

        return map;
    }

    /**
     * 根据shId初始化文件库中的排序号
     */
    @Override
    public void initSort(Integer shId) {
        List<ZpSpecialFile> specialFileList = getAllByShId(shId);
        AtomicInteger index = new AtomicInteger(0);
        List<ZpSpecialFile> theCorrect = specialFileList.stream().peek(e -> {
            index.getAndIncrement();
            e.setSortOrder(index.get());
        }).collect(Collectors.toList());
        specialFileMapper.batchUpdateSelective(theCorrect);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        ZpSpecialFile specialFile = specialFileMapper.selectByPrimaryKey(id);
        if (specialFile == null || Boolean.TRUE.equals(specialFile.getDeleted())
                || !Objects.equals(specialFile.getShId(), shId)) {
            throw new ValidateException("参数错误，需要移动的数据不存在！");
        }
        List<ZpSpecialFile> specialFiles = getSpecialFilesMove(specialFile.getShId());

        arrangeSort(specialFiles, sortOrder, specialFile.getId());
        specialFileMapper.batchUpdateSelective(specialFiles);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSave(List<ZpSpecialFile> specialFiles) {
        if (specialFiles == null || specialFiles.isEmpty()) {
            return;
        }
        if (specialFiles.get(0) == null || specialFiles.get(0).getShId() == null || specialFiles.get(0).getShId() <= 0) {
            throw new ValidateException("协会参数错误");
        }
        Integer shId = specialFiles.get(0).getShId();
        for (ZpSpecialFile file : specialFiles) {
            if (file == null || file.getId() != null || !Objects.equals(shId, file.getShId())) {
                throw new ValidateException("批量文件必须属于同一协会且为新增文件");
            }
            preparePermission(file, null);
        }
        int count = specialFiles.size();
        // 新文件排在最前面：将已有文件 sort_order 后移，新文件设为 1, 2, 3...
        specialFileMapper.increaseSortOrder(shId, count);
        AtomicInteger index = new AtomicInteger(0);
        specialFiles.forEach(e -> {
            if (e.getPublishStatus() != null && e.getPublishStatus()) {
                e.setPublishTime(new Date());
            }
            e.setCreateTime(new Date());
            e.setSortOrder(index.incrementAndGet());
        });
        specialFileMapper.batchInsertSelective(specialFiles);
    }

    private List<ZpSpecialFile> getSpecialFilesMove(Integer shId) {
        ZPExample example = new ZPExample(ZpSpecialFile.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);

        example.setOrderByClause("sort_order");
        return specialFileMapper.selectByExample(example);
    }

    private List<ZpSpecialFile> getAllByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpSpecialFile.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause(" create_time desc ");
        return specialFileMapper.selectByExample(example);
    }
}
