package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.bo.CategoryBo;
import com.shy.common.client.InfoClient;
import com.shy.common.enums.Constants;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.dao.XhyCompressUrlMapper;
import com.shy.db.dao.ZpOnlineClassroomMapper;
import com.shy.db.entity.XhyCompressUrl;
import com.shy.db.entity.ZpArticleInteractive;
import com.shy.db.entity.ZpOnlineClassroom;
import com.shy.db.entity.ZpTencentMeeting;
import com.shy.db.service.ArticleInteractiveService;
import com.shy.db.service.OnlineClassroomService;
import com.shy.db.service.TencentMeetingService;
import com.shy.db.spi.training.CourseContentSourceSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/10
 */
@Service
public class OnlineClassroomServiceImpl implements OnlineClassroomService, SortDragEnable {

    @Autowired
    private ZpOnlineClassroomMapper onlineClassroomMapper;
    @Autowired
    private InfoClient infoClient;
    @Autowired
    private TencentMeetingService tencentMeetingService;
    @Resource
    private XhyCompressUrlMapper compressUrlMapper;
    @Value("${video.compress.size:314572800}")
    private Long videoCompressSize;
    @Resource
    private ArticleInteractiveService articleInteractiveService;
    // content 域不直接读 training 表：内容引用解析走 SPI
    @Resource
    private CourseContentSourceSpi courseContentSourceSpi;

    @Override
    public Map<String, Object> getList(Integer shId, Integer categorySn, String title, Integer publishStatus,
                                       Long courseId, Long userId, Integer page, Integer size, Integer type, Long sectionId) {

        List<ZpOnlineClassroom> onlineClassrooms = getOnlineClassrooms(shId, categorySn, sectionId, title, publishStatus, courseId, type, page, size);

        Map<String, Object> map = new HashMap<>();

        if (onlineClassrooms.isEmpty()) {
            return map;
        }

        if (courseId == 0L) {
            List<Integer> categorySns = onlineClassrooms.stream().map(ZpOnlineClassroom::getCategorySn).collect(Collectors.toList());
            Map<Integer, CategoryBo> categoryMap = infoClient.getByCategorySns(shId, categorySns, 0, 2);
            onlineClassrooms.forEach(e -> e.setCategoryName(categoryMap.getOrDefault(e.getCategorySn(), new CategoryBo()).getCategoryName()));
        }

        List<Long> subjectIds = onlineClassrooms.stream().map(ZpOnlineClassroom::getId).collect(Collectors.toList());
        if (userId == 0) {
            Map<Long, ArticleInteractiveData> interactiveDataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 7, subjectIds);
            onlineClassrooms.forEach(e -> e.setViewCount(interactiveDataMap.getOrDefault(e.getId(),new ArticleInteractiveData()).getViews()));
        }
        //查询视频已观看时长
        if (userId > 0) {
            // 模型 2：观看进度按「学员报名课程 + 课时」隔离，同一课时在引用课程里要各记一份
            Map<Long, ZpArticleInteractive> viewsMap = articleInteractiveService.getByArticleIdsAndUserId(
                    subjectIds, userId, shId, 7, courseId);
            onlineClassrooms.forEach(e -> {
                ZpArticleInteractive views = viewsMap.getOrDefault(e.getId(), new ZpArticleInteractive());
                e.setDuration(views.getDuration());
                e.setHoursAdd(views.getHoursAdd());
            });
        }

        map.put("list", onlineClassrooms);
        map.put("total", ((int) PageInfo.of(onlineClassrooms).getTotal()));
        return map;
    }

    @Override
    public List<ZpOnlineClassroom> getOnlineClassrooms(Integer shId, Integer categorySn, Long sectionId, String title,
                                                       Integer publishStatus, Long courseId, Integer type,
                                                       Integer page, Integer size) {
        // 引用课程按「内容源课程」取课时，入参仍是调用方手里的原课程 id
        Long queryCourseId = courseId;
        if (queryCourseId != null && queryCourseId > 0) {
            queryCourseId = courseContentSourceSpi.resolveContentCourseId(shId, queryCourseId);
        }
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("courseId", queryCourseId)
                .andEqualTo("deleted", 0);
        boolean isLeave = courseId > 0;
        if (categorySn != null) {
            List<Integer> leaveList = infoClient.getLeaveList(shId, 0, Constants.PUBLISH_TERM_ALL,
                    categorySn, 2);
            CategoryBo categoryBo = infoClient.getByCategorySn(shId, categorySn, 0, 2);
            isLeave = categoryBo == null || categoryBo.getIsList() == 1;

            // 如果查不出其下级 就只查他自己
            if (leaveList == null || leaveList.isEmpty()) {
                leaveList = Collections.singletonList(categorySn);
            }
            criteria.andIn("categorySn", leaveList);
        }
        if (sectionId != null) {
            criteria.andEqualTo("sectionId", sectionId);
        }
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        //小程序端视频号和视频在同一列表展示，排除文件类型
        if (type != null) {
            criteria.andEqualTo("type", type);
        }else {
            criteria.andNotEqualTo("type", 4);
        }

        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus);
        }
        if (isLeave) {
            example.setOrderByClause("sort_order,  publish_time desc,id");
        } else {
            example.setOrderByClause("publish_time desc,id");
        }
        if(page != null && size != null) {
            PageHelper.startPage(page, size);
        }
        return onlineClassroomMapper.selectByExample(example);
    }

    @Override
    public void insert(ZpOnlineClassroom onlineClassroom) {
        // 写入穿透：从引用方入口新增课时，实际落到内容源课程，所有引用课程同步可见
        onlineClassroom.setCourseId(resolveWriteCourseId(onlineClassroom.getShId(), onlineClassroom.getCourseId()));
        onlineClassroom.setId(SequenceUtils.getLongSequence());
        Date now = new Date();
        onlineClassroom.setCreateTime(now);
        onlineClassroom.setUpdateTime(now);
        if (onlineClassroom.getPublishStatus() && onlineClassroom.getPublishTime() == null) {
            onlineClassroom.setPublishTime(now);
        }

        // 给在线课程的内容设置当前最大的排序号
        setMaxSortOrder(onlineClassroom);

        int count = onlineClassroomMapper.insertSelective(onlineClassroom);
        //新增的在线课堂需要排在首位 bug 6292
        if (onlineClassroom.getCourseId() == null || onlineClassroom.getCourseId() == 0) {
            moveOnlineClassroom(onlineClassroom.getId(), 1, onlineClassroom.getShId());
        }
        //如果视频大于1G则进入待压缩表 目前配置为300M
        if (count > 0 && onlineClassroom.getVideoSize() != null && onlineClassroom.getVideoSize() >= videoCompressSize) {
            XhyCompressUrl compressUrl = getCompressUrl(onlineClassroom);
            insertCompressUrl(compressUrl);
        }
    }

    private XhyCompressUrl getCompressUrl(ZpOnlineClassroom onlineClassroom) {
        XhyCompressUrl compressUrl = new XhyCompressUrl();
        compressUrl.setSourceUrl(onlineClassroom.getVideoUrl());
        compressUrl.setShId(onlineClassroom.getShId());
        compressUrl.setStatus(0);
        compressUrl.setTableName("zp_online_classroom");
        compressUrl.setTableId(onlineClassroom.getId());
        compressUrl.setFileSize(onlineClassroom.getVideoSize());
        compressUrl.setCreateTime(onlineClassroom.getCreateTime());
        compressUrl.setUpdateTime(onlineClassroom.getCreateTime());
        return compressUrl;
    }


    /**
     * 给在线课程的内容设置当前最大的排序号
     */
    private void setMaxSortOrder(ZpOnlineClassroom onlineClassroom) {
        Long courseId = onlineClassroom.getCourseId();
        Integer categorySn = onlineClassroom.getCategorySn();
        if (courseId == null) {
            courseId = 0L;
        }
        // 如果不是培训课程 且没有分配栏目
        if (courseId == 0 && categorySn == null) {
            throw new ValidateException("请选择所属栏目或者课程！");
        }

        if (onlineClassroom.getType() == null) {
            return;
        }
        // 查询当前课程内容类型最大的 sortOrder
        Integer maxSortOrder = onlineClassroomMapper.getMaxSortOrder(onlineClassroom.getShId(),
                courseId, onlineClassroom.getType(), categorySn);
        onlineClassroom.setSortOrder(maxSortOrder + 1);
    }

    public void insertCompressUrl(XhyCompressUrl compressUrl) {
        compressUrlMapper.insertSelective(compressUrl);
    }

    @Override
    public void update(ZpOnlineClassroom onlineClassroom, Integer loginShId) {
        ZpOnlineClassroom exist = onlineClassroomMapper.selectByPrimaryKeyWithTenant(onlineClassroom.getId(), loginShId);
        if (exist == null) {
            throw new ValidateException("保存失败，未找到课程信息！");
        }
        // 课程归属校验不能用请求体 shId（可伪造），统一取库里这条课时的协会
        if (onlineClassroom.getCourseId() != null && onlineClassroom.getCourseId() > 0) {
            onlineClassroom.setCourseId(resolveWriteCourseId(exist.getShId(), onlineClassroom.getCourseId()));
        }
        // shId 不允许由请求体改（selective 跳过 null），避免顺手把课时挪到别的协会
        onlineClassroom.setShId(null);

        if (onlineClassroom.getDeleted() != null && onlineClassroom.getDeleted()) {
            onlineClassroomMapper.logicDeleteById(onlineClassroom.getId());
            return;
        }

        onlineClassroom.setUpdateTime(new Date());
        if (onlineClassroom.getFreeViewTime() == null) {
            onlineClassroom.setFreeViewTime(300);
        }

        int count = onlineClassroomMapper.updateByPrimaryKeySelective(onlineClassroom);
        //如果视频大于1G则进入待压缩表 目前配置为300M
        if (count > 0 && onlineClassroom.getVideoSize() != null && onlineClassroom.getVideoSize() >= videoCompressSize) {

            String newVideoUrl = onlineClassroom.getVideoUrl();
            Long videoSize = onlineClassroom.getVideoSize();
            String tableName = "zp_online_classroom";
            Long tableId = exist.getId();

            // 保证一个视频只有一条压缩记录（每个 tableId 对应一条）
            ZPExample example = new ZPExample(XhyCompressUrl.class);
            example.and().andEqualTo("tableName", tableName).andEqualTo("tableId", tableId).andEqualTo("deleted", false);
            XhyCompressUrl existing = compressUrlMapper.selectByExampleLimitOne(example);

            if (existing != null) {
                // 已存在则更新
                XhyCompressUrl update = new XhyCompressUrl();
                update.setId(existing.getId());
                update.setSourceUrl(newVideoUrl);
                update.setFileSize(videoSize);
                update.setStatus(0);
                update.setUpdateTime(new Date());
                compressUrlMapper.updateByPrimaryKeySelective(update);
            } else {
                // 不存在则新增
                XhyCompressUrl compressUrl = new XhyCompressUrl();
                compressUrl.setSourceUrl(newVideoUrl);
                compressUrl.setShId(exist.getShId());
                compressUrl.setTableName(tableName);
                compressUrl.setTableId(tableId);
                compressUrl.setStatus(0);
                compressUrl.setFileSize(videoSize);
                compressUrl.setCreateTime(exist.getCreateTime());
                compressUrl.setUpdateTime(new Date());
                insertCompressUrl(compressUrl);
            }
        }
    }

    @Override
    public ZpOnlineClassroom getDetail(Long id, Long userId) {
        return getDetail(id, userId, null);
    }

    @Override
    public ZpOnlineClassroom getById(Long id) {
        return onlineClassroomMapper.selectByPrimaryKey(id);
    }

    @Override
    public ZpOnlineClassroom getDetail(Long id, Long userId, Long courseId) {
        return getDetail(id, userId, courseId, null);
    }

    @Override
    public ZpOnlineClassroom getDetail(Long id, Long userId, Long courseId, Integer shId) {
        ZpOnlineClassroom onlineClassroom = shId == null
                ? onlineClassroomMapper.selectByPrimaryKey(id)
                : onlineClassroomMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (onlineClassroom == null) {
            throw new ValidateException("未找到视频信息！");
        }

        if (onlineClassroom.getCategorySn() != null && onlineClassroom.getCourseId() == 0) {
            Map<Integer, CategoryBo> categoryBoMap = infoClient.getByCategorySns(onlineClassroom.getShId(), Collections.singletonList(onlineClassroom.getCategorySn()), 0, 2);
            onlineClassroom.setCategoryName(categoryBoMap.containsKey(onlineClassroom.getCategorySn()) ? categoryBoMap.get(onlineClassroom.getCategorySn()).getCategoryName() : null);
        }
        //浏览量
        ArticleInteractiveData articleInteractiveData = articleInteractiveService.getArticleInteractiveData(onlineClassroom.getShId(), id, 7);
        onlineClassroom.setViewCount(articleInteractiveData.getViews());

        if (userId != null && userId > 0) {
            // 模型 2：观看进度按「学员报名课程」查；未传课程时按课时自身课程兜底（兼容旧客户端）
            Long progressCourseId = courseId;
            if (progressCourseId == null) {
                progressCourseId = onlineClassroom.getCourseId();
            }
            ZpArticleInteractive articleInteractive = articleInteractiveService.getInteractiveByUserId(
                    onlineClassroom.getShId(), id, userId, 7, progressCourseId);
            if (articleInteractive != null) {
                onlineClassroom.setDuration(articleInteractive.getDuration());
                onlineClassroom.setHoursAdd(articleInteractive.getHoursAdd());
            }
        }
        return onlineClassroom;
    }

    @Override
    public Float getTotalHoursByCourseId(Integer shId, Long courseId) {
        // 引用课程的总学时取内容源课程；入参仍是原课程 id
        Long contentCourseId = courseId == null || courseId <= 0
                ? courseId : courseContentSourceSpi.resolveContentCourseId(shId, courseId);
        return onlineClassroomMapper.getTotalHoursByCourseId(shId, contentCourseId);
    }

    @Override
    public int countByCourseId(Integer shId, Long courseId) {
        // 课程引用校验用：传的是「内容课程 id」，统计全部未删除课时（不管下架/文件类型），漏判会让原内容变孤儿
        if (shId == null || courseId == null || courseId <= 0) {
            return 0;
        }
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        example.or().andEqualTo("shId", shId).andEqualTo("courseId", courseId).andEqualTo("deleted", 0);
        return onlineClassroomMapper.selectCountByExample(example);
    }

    @Override
    public List<Integer> getTrainingCourseTabs(Integer shId, Long courseId, Long sectionId) {
        // 页签探测同样按内容源课程查课时
        Long contentCourseId = courseId == null || courseId <= 0
                ? courseId : courseContentSourceSpi.resolveContentCourseId(shId, courseId);
        List<Integer> result = new ArrayList<>(4);
        for (int i = 1; i < 5; i++) {
            if (i == 2) {
                continue;
            }
            ZpOnlineClassroom onlineClassroom = getExistByType(shId, contentCourseId, i, sectionId);
            if (onlineClassroom != null) {
                result.add(i);
            }
        }

        ZpTencentMeeting tencentMeeting = tencentMeetingService.getExistBySubjectId(contentCourseId, 1, 1, sectionId);
        if (tencentMeeting != null) {
            result.add(2);
        }
        return result;
    }

    @Override
    public List<SearchResultVO> searchTitle(Integer shId, String keyword) {
        List<Integer> onlineCategory = infoClient.getOnlineCategory(shId, 2);
        if (CollUtil.isEmpty(onlineCategory)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("courseId", 0).andEqualTo("publishStatus", 1)
                .andLike("title", "%" + keyword + "%").andIn("categorySn", onlineCategory);
        List<ZpOnlineClassroom> onlineClassrooms = onlineClassroomMapper.selectByExample(example);
        return onlineClassrooms.stream().map(e -> {
            SearchResultVO vo = new SearchResultVO();
            vo.setTitle(e.getTitle());
            vo.setId(e.getId());
            vo.setResultType(7);
            vo.setThumbImg(e.getThumbImg());
            if (e.getType() == 5) {
                vo.setRemoteUrl(e.getCourseLink());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    private ZpOnlineClassroom getExistByType(Integer shId, Long courseId, int type, Long sectionId) {
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("publishStatus", 1)
                .andEqualTo("type", type)
                .andEqualTo("courseId", courseId)
                .andEqualTo("deleted", 0);
        if (sectionId != null) {
            criteria.andEqualTo("sectionId", sectionId);
        }
        return onlineClassroomMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void moveOnlineClassroom(Long onlineClassroomId, Integer sortOrder, Integer shId) {
        ZpOnlineClassroom onlineClassroom = requireClassroom(onlineClassroomId, shId);
        //在线课堂不区分类型展示，所以排序的时候不用区分type
        Integer type = onlineClassroom.getCourseId() == 0 ? null : onlineClassroom.getType();

        List<ZpOnlineClassroom> onlineClassrooms = getOnlineClassrooms(onlineClassroom.getShId(), onlineClassroom.getCategorySn(),
                onlineClassroom.getSectionId(), null, null,
                onlineClassroom.getCourseId(), type, 1, 100000);

        arrangeSort(onlineClassrooms, sortOrder, onlineClassroomId);
        onlineClassroomMapper.batchUpdateSelective(onlineClassrooms);
    }

    @Override
    public Float getPartakeHours(Integer shId, Long userId, Long courseId) {
        // shId 来自已校验课程对象，课堂与学时流水必须使用同一租户条件。
        return onlineClassroomMapper.getPartakeHours(shId, userId, courseId);
    }

    @Override
    public void bindingSection(List<Long> classRoomIds, Long sectionId, Integer shId) {
        requireClassrooms(classRoomIds, shId);
        List<ZpOnlineClassroom> classroomList = classRoomIds.stream().map(e -> {
            ZpOnlineClassroom classroom = new ZpOnlineClassroom();
            classroom.setId(e);
            classroom.setSectionId(sectionId);
            return classroom;
        }).collect(Collectors.toList());
        onlineClassroomMapper.batchUpdateSelective(classroomList);
    }

    /**
     * 复制在线课堂
     * @param id
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ZpOnlineClassroom copy(Long id, Integer shId) {
        //查询已有信息，管理端必须限定当前租户
        ZpOnlineClassroom onlineClassroom = requireClassroom(id, shId);

        //复制在线课堂内容
        onlineClassroom.setId(SequenceUtils.getLongSequence());
        Date now = new Date();
        onlineClassroom.setCreateTime(now);
        onlineClassroom.setUpdateTime(now);
        onlineClassroom.setPublishStatus(false);
        onlineClassroom.setPublishTime(null);
        onlineClassroom.setTitle(onlineClassroom.getTitle() + "-复制");
        // 给在线课程的内容设置当前最大的排序号
        setMaxSortOrder(onlineClassroom);

        onlineClassroomMapper.insertSelective(onlineClassroom);

        return onlineClassroom;
    }

    @Override
    public void batchDelete(List<Long> ids, Integer shId) {
        requireClassrooms(ids, shId);
        List<ZpOnlineClassroom> classroomList = ids.stream().map(e -> {
            ZpOnlineClassroom onlineClassroom = new ZpOnlineClassroom();
            onlineClassroom.setId(e);
            onlineClassroom.setDeleted(true);
            return onlineClassroom;
        }).collect(Collectors.toList());
        onlineClassroomMapper.batchUpdateSelective(classroomList);
    }

    /**
     * 管理端按 id + 登录租户查回课时，不存在或已删除均视为不可操作。
     */
    private ZpOnlineClassroom requireClassroom(Long id, Integer shId) {
        ZpOnlineClassroom classroom = onlineClassroomMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(classroom == null || Boolean.TRUE.equals(classroom.getDeleted()), "未找到课程信息！");
        return classroom;
    }

    /**
     * 批量入口先确认所有 id 都属于当前租户，避免只改一部分数据。
     */
    private void requireClassrooms(List<Long> ids, Integer shId) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        Set<Long> uniqueIds = ids.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (uniqueIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        example.createCriteria().andIn("id", uniqueIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        List<ZpOnlineClassroom> classrooms = onlineClassroomMapper.selectByExample(example);
        AssertUtils.error(classrooms.size() != uniqueIds.size(), "未找到课程信息！");
    }

    @Override
    public void batchInsert(List<ZpOnlineClassroom> classroomList) {
        onlineClassroomMapper.batchInsertSelectiveWithoutGeneratedKeys(classroomList);
    }

    /**
     * 写入课时/章节时把引用课程 id 解析成内容源课程 id：
     * 从引用方入口的改动落到源内容，所有引用同一内容的课程同步变化。
     * 在线课堂课时（courseId 为空或 0）原样返回。
     */
    private Long resolveWriteCourseId(Integer shId, Long courseId) {
        if (courseId == null || courseId <= 0) {
            return courseId;
        }
        // 写链路必须严格校验：SPI 读链路对不存在/跨协会课程会原样返回 id，照抄会把课时挂到引用课程 id 上
        AssertUtils.error(shId == null, "协会不存在");
        return courseContentSourceSpi.requireContentCourseId(shId, courseId);
    }

    @Override
    public void batchUpdateOnline(List<Long> ids, Boolean isOnline, Integer shId){
        if(CollUtil.isEmpty(ids) || isOnline == null){
            return;
        }
        requireClassrooms(ids, shId);
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        example.createCriteria().andIn("id", ids).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        ZpOnlineClassroom classroom = new ZpOnlineClassroom();
        classroom.setPublishStatus(isOnline);
        onlineClassroomMapper.updateByExampleSelective(classroom, example);
    }

    @Override
    public void batchUpdateChoice(List<Long> ids, Boolean isChoice, Integer shId){
        if(CollUtil.isEmpty(ids) || isChoice == null){
            return;
        }
        requireClassrooms(ids, shId);
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        example.createCriteria().andIn("id", ids).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        ZpOnlineClassroom classroom = new ZpOnlineClassroom();
        classroom.setIsChoice(isChoice);
        // 选修不计学时，与单个编辑保存逻辑保持一致
        if (Boolean.TRUE.equals(isChoice)) {
            classroom.setClassHours(0f);
        }
        onlineClassroomMapper.updateByExampleSelective(classroom, example);
    }

}
