package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.event.TrainingStudentChangedEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpArticleInteractiveMapper;
import com.shy.db.dao.ZpOnlineClassroomMapper;
import com.shy.db.entity.ZpArticleInteractive;
import com.shy.db.entity.ZpOnlineClassroom;
import com.shy.db.service.ArticleInteractiveService;
import com.shy.db.service.CommentService;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.training.CourseContentSourceSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArticleInteractiveServiceImpl implements ArticleInteractiveService {

    @Resource
    private ZpArticleInteractiveMapper articleInteractiveMapper;
    // 课时观看记录要以课时（content 域自己的表）所属协会为准，不能信任请求体 shId
    @Resource
    private ZpOnlineClassroomMapper onlineClassroomMapper;
    // 旧版上报（不带 courseId）兜底前要判断内容课程是否被引用：content 域不直接读 training 表
    @Resource
    private CourseContentSourceSpi courseContentSourceSpi;
    @Autowired
    private CommentService commentService;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public Map<String, Object> getStatisticsByArticleId(Integer shId, Long articleId, String openId, Integer type,Long userId) {
        ArticleInteractiveData data = articleInteractiveMapper.getArticleInteractiveData(shId, articleId, type);

        Map<String, Object> map = new HashMap<>();
        map.put("collects", data.getCollects());
        map.put("likes", data.getLikes());
        map.put("likeDisplay", data.getLikes());
        map.put("views", data.getViews());
        map.put("viewDisplay", data.getViews());
        map.put("forwards", data.getForwards());
        ZpArticleInteractive myInteractive;
        if (userId == null || userId == 0) {
            myInteractive = openId == null ? null : getInteractiveByOpenId(shId, articleId, openId, type);
        } else {
            myInteractive = getInteractiveByUserId(shId, articleId, userId, type);
        }
        map.put("myInteractive", myInteractive);

        if (type == 2 || type == 6) {
            int commentCount = commentService.getCountBySubjectId(articleId, type == 2 ? 3 : 6);
            map.put("commentCount", commentCount);
        }

        return map;
    }

    private ZpArticleInteractive getInteractiveByOpenId(Integer shId, Long articleId, String openId, Integer type) {
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        example.or().andEqualTo("shId", shId).andEqualTo("articleId", articleId).andEqualTo("deleted", 0)
                .andEqualTo("type", type).andEqualTo("openId", openId);
        return articleInteractiveMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void addInteractive(ZpArticleInteractive record) {
        // 口径统一：只有课时观看（type=7）允许写课程维度，其它互动一律 course_id = NULL，避免判重时串到课时记录
        if (!isLessonInteractive(record.getType())) {
            record.setCourseId(null);
        } else {
            // 跨租户防护：课时观看记录的 shId 一律以课时所属协会为准，忽略请求体传入的 shId，
            // 否则可以伪造 shId 把进度写到别的协会（/wx、/mms 两个入口最终都走这里）
            AssertUtils.error(record.getArticleId() == null, "课时不存在");
            ZpOnlineClassroom lesson = onlineClassroomMapper.selectByPrimaryKey(record.getArticleId());
            AssertUtils.error(lesson == null, "课时不存在");
            record.setShId(lesson.getShId());
            // 客户端带的课程必须真的包含该课时：否则可以伪造「某课程已学」，也会把进度记到别的课程下。
            // 只做内容归属校验（不校验报名），试看/未报名用户的播放进度仍要能记；报名与发学时由各自服务端校验。
            // courseId = 0 表示独立视频/在线课堂课时，没有课程可校验，跳过
            if (record.getCourseId() != null && record.getCourseId() > 0) {
                Long contentCourseId = courseContentSourceSpi.resolveContentCourseId(lesson.getShId(),
                        record.getCourseId());
                AssertUtils.error(!Objects.equals(contentCourseId, lesson.getCourseId()), "课程与课时不匹配");
            }
            // 旧版小程序（发布到强制更新之间）上报进度不带 courseId：
            // · 独立视频（课时 course_id = 0）：写 0，与回填口径一致；
            // · 内容课程没有被任何课程引用：课时所属课程就是学员报名课程，可直接兜底，进度立刻可读；
            // · 内容课程已被引用：无法判断学员在看源课程还是某门引用课程，宁可不写也不串进度（读侧按报名课程严格匹配）
            if (record.getCourseId() == null) {
                Long lessonCourseId = lesson.getCourseId() == null ? 0L : lesson.getCourseId();
                if (lessonCourseId == 0L
                        || courseContentSourceSpi.countReferences(lesson.getShId(), lessonCourseId) == 0) {
                    record.setCourseId(lessonCourseId);
                }
            }
        }
        ZpArticleInteractive exist;
        if (record.getUserId() != null && record.getUserId() > 0) {
            // 模型 2：课时观看按「课程 + 课时」判重，同一课时在引用课程里各能加一次学时
            exist = getInteractiveByUserId(record.getShId(), record.getArticleId(), record.getUserId(),
                    record.getType(), record.getCourseId());
        } else if (StrUtil.isNotBlank(record.getOpenId())) {
            exist = getInteractiveByOpenId(record.getShId(), record.getArticleId(), record.getOpenId(), record.getType());
        } else {
            exist = getInteractiveByUserId(record.getShId(), record.getArticleId(), 0L, record.getType(), record.getCourseId());
        }
        if (exist != null) {
            if (exist.getHoursAdd() && record.getHoursAdd() != null && record.getHoursAdd()) {
                throw new ValidateException("请勿重复添加学时！");
            }
            record.setId(exist.getId());
            record.setViews(exist.getViews() + 1);
            record.setUpdateTime(new Date());
            articleInteractiveMapper.updateByPrimaryKeySelective(record);
        } else {
            record.setId(SequenceUtils.getLongSequence());
            articleInteractiveMapper.insertSelective(record);
        }
        // 事件只认库里的最终行：调用方入参可能缺 type，按主键回读后再发，避免把非观看互动误记为学习。
        publishStudyTimeChanged(articleInteractiveMapper.selectByPrimaryKey(record.getId()));
    }

    @Override
    public ZpArticleInteractive getInteractiveByUserId(Integer shId, Long articleId, Long userId, Integer type) {
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        example.or().andEqualTo("shId", shId).andEqualTo("articleId", articleId).andEqualTo("deleted", 0)
                .andEqualTo("type", type).andEqualTo("userId", userId);
        return articleInteractiveMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpArticleInteractive getInteractiveByUserId(Integer shId, Long articleId, Long userId, Integer type, Long courseId) {
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("articleId", articleId)
                .andEqualTo("deleted", 0).andEqualTo("type", type).andEqualTo("userId", userId);
        // 课时观看记录用报名课程 id（在线课堂课时为 0）；非课时类互动固定 course_id IS NULL，避免串到课时记录
        if (isLessonInteractive(type)) {
            if (courseId == null) {
                criteria.andIsNull("courseId");
            } else {
                criteria.andEqualTo("courseId", courseId);
            }
        } else {
            criteria.andIsNull("courseId");
        }
        return articleInteractiveMapper.selectByExampleLimitOne(example);
    }

    /**
     * 是否为课时观看记录（type=7），只有这类记录参与课程维度隔离。
     */
    private boolean isLessonInteractive(Integer type) {
        return Objects.equals(7, type);
    }

    @Override
    public List<ZpArticleInteractive> getInteractiveByArticleIds(Integer shId, List<Long> articleIds, Long userId, Integer type) {
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        example.or().andEqualTo("shId", shId)
                .andIn("articleId", articleIds)
                .andEqualTo("deleted", 0)
                .andEqualTo("type", type)
                .andEqualTo("userId", userId);
        return articleInteractiveMapper.selectByExample(example);
    }

    @Override
    public List<ZpArticleInteractive> getInteractiveByArticleIds(Integer shId, List<Long> articleIds, Long userId,
                                                                 Integer type, Long courseId) {
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andIn("articleId", articleIds)
                .andEqualTo("deleted", 0)
                .andEqualTo("type", type)
                .andEqualTo("userId", userId);
        // 换人迁移只处理本课程下的观看记录，别把同一课时在其它课程里的进度一起改掉
        if (courseId != null) {
            criteria.andEqualTo("courseId", courseId);
        }
        return articleInteractiveMapper.selectByExample(example);
    }

    @Override
    public void updateById(ZpArticleInteractive interactive, XhyPrincipal principal) {
        if (interactive.getViews() != null) {
            articleInteractiveMapper.addView(interactive.getId());
        } else {
            interactive.setUpdateTime(new Date());
            articleInteractiveMapper.updateByPrimaryKeySelective(interactive);
        }
        if (interactive.getDuration() != null || interactive.getHoursAdd() != null) {
            // 进度更新参数不一定携带 type/userId，按主键补齐后再发事件，避免把普通文章互动误记为学习。
            ZpArticleInteractive updated = articleInteractiveMapper.selectByPrimaryKey(interactive.getId());
            publishStudyTimeChanged(updated);
        }

        //新闻活动点赞加积分（无登录/匿名 principal 时 addUserPoint 内部会直接 return）
        if (interactive.getHasLike() != null && interactive.getHasLike() == 1 && principal != null) {
            ZpArticleInteractive exist = articleInteractiveMapper.selectByPrimaryKey(interactive.getId());
            if (exist != null && (exist.getType() == 1 || exist.getType() == 3)) {
                userPointAutoGrantService.addUserPoint(exist.getShId(), principal.getMemberId(), principal.getUserId(),
                        exist.getArticleId(), UserPointEnum.ARTICLE_LIKES);
            }
        }
    }

    @Override
    public void addOrUpdateInteractive(Integer shId, Long articleId, Long userId, Integer type) {
        //获取访问记录
        ZpArticleInteractive interactive;
        if (userId != null && userId > 0) {
            //根据userId查询
            interactive = getInteractiveByUserId(shId, articleId, userId, type);
        } else {
            //使用访客记录 避免访客记录过多
            interactive = getInteractiveByUserId(shId, articleId, 0L, type);
        }

        if (interactive == null) {
            interactive = new ZpArticleInteractive();
            interactive.setArticleId(articleId);
            interactive.setShId(shId);
            interactive.setViews(1);
            interactive.setUserId(userId);
            interactive.setType(type);
            interactive.setId(SequenceUtils.getLongSequence());
            articleInteractiveMapper.insertSelective(interactive);
        } else {
            interactive.setViews(interactive.getViews() + 1);
            articleInteractiveMapper.updateByPrimaryKeySelective(interactive);
        }
    }

    @Override
    public ArticleInteractiveData getArticleInteractiveData(Integer shId, Long articleId, int type) {
        return articleInteractiveMapper.getArticleInteractiveData(shId, articleId, type);
    }

    @Override
    public Map<Long, ArticleInteractiveData> getDataByTypeAndArticleIds(Integer shId, int type, List<Long> ids) {
        //所有浏览和点赞数据
        List<ArticleInteractiveData> dataList = articleInteractiveMapper.getArticleInteractiveDataByTypeAndIds(shId, ids, type);
        //虚构的浏览和点赞数据，console手动调整数据时会生成
        List<ArticleInteractiveData> difData = articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds(shId, ids, type);
        Map<Long, ArticleInteractiveData> difMap = difData.stream().collect(Collectors.toMap(ArticleInteractiveData::getArticleId, e -> e));
        dataList.forEach(e -> {
            ArticleInteractiveData dif = difMap.get(e.getArticleId());
            //设置实际数据
            //浏览和点赞数据减去虚构数据 = 实际数据
            e.setViews(e.getViewsDisplay());
            e.setLikes(e.getLikesDisplay());
            if (dif != null) {
                e.setViews(e.getViews() - dif.getViewDif());
                e.setLikes(e.getLikes() - dif.getLikesDif());
            }
        });
        return dataList.stream().collect(Collectors.toMap(ArticleInteractiveData::getArticleId, e -> e));
    }

    @Override
    public void updateInteractiveDisplay(Long subjectId, Integer shId, Integer viewDisplay, int type, Integer likeNum) {
        //已有浏览点赞数
        ArticleInteractiveData data = getArticleInteractiveData(shId, subjectId, type);
        //已有虚拟浏览点赞数
        List<ArticleInteractiveData> dif = articleInteractiveMapper.getArticleInteractiveDifDataByTypeAndIds(shId, Collections.singletonList(subjectId), type);
        if (dif.isEmpty()) {
            //不存在虚拟数据，写入一条新的
            ZpArticleInteractive interactive = new ZpArticleInteractive();
            interactive.setShId(shId);
            interactive.setArticleId(subjectId);
            interactive.setType(type);
            interactive.setId(SequenceUtils.getLongSequence());
            //虚拟数据的浏览数 = 修改的浏览数 - 已有浏览数
            interactive.setViews(viewDisplay - data.getViews());
            if (likeNum != null) {
                //虚拟数据的点赞数 = 修改的点赞数 - 已有点赞数
                interactive.setHasLike(likeNum - data.getLikes());
            }
            interactive.setUserId(-1L);
            articleInteractiveMapper.insertSelective(interactive);
        } else {
            //存在虚拟数据，需要更新虚拟数据的值
            ArticleInteractiveData difData = dif.get(0);
            ZpArticleInteractive interactive = new ZpArticleInteractive();
            interactive.setId(difData.getId());
            //改后虚拟值 + 已有总值 = 改后总值  + 已有虚拟值
            interactive.setViews(viewDisplay - data.getViews() + difData.getViewDif());
            if (likeNum != null) {
                interactive.setHasLike(likeNum - data.getLikes() + difData.getLikesDif());
            }
            articleInteractiveMapper.updateByPrimaryKeySelective(interactive);
        }
    }

    @Override
    public Map<Long, ZpArticleInteractive> getByArticleIdsAndUserId(List<Long> subjectIds, Long userId, Integer shId, int type) {
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("userId", userId)
                .andIn("articleId", subjectIds).andEqualTo("type", type);
        return articleInteractiveMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpArticleInteractive::getArticleId, e -> e, (a, b) -> a));
    }

    @Override
    public Map<Long, ZpArticleInteractive> getByArticleIdsAndUserId(List<Long> subjectIds, Long userId, Integer shId,
                                                                   int type, Long courseId) {
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("userId", userId).andIn("articleId", subjectIds).andEqualTo("type", type);
        // 模型 2：按学员报名课程取进度（0 = 在线课堂课时），同一课时在引用课程里显示各自进度
        if (courseId != null) {
            criteria.andEqualTo("courseId", courseId);
        }
        return articleInteractiveMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpArticleInteractive::getArticleId, e -> e, (a, b) -> a));
    }

    private void publishStudyTimeChanged(ZpArticleInteractive interactive) {
        if (interactive == null || !Objects.equals(interactive.getType(), 7)
                || interactive.getUserId() == null || interactive.getUserId() <= 0) {
            return;
        }
        Date studyTime = interactive.getUpdateTime() == null ? new Date() : interactive.getUpdateTime();
        // 内容域只描述观看事实，培训域在提交后维护学员表，避免形成 content -> training 依赖。
        eventPublisher.publishEvent(TrainingStudentChangedEvent.studyTime(
                interactive.getShId(), interactive.getUserId(), studyTime));
    }

    @Override
    public List<ZpArticleInteractive> getViewList(Long articleId, Integer shId, int type) {
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        example.or().andEqualTo("articleId", articleId)
                .andEqualTo("type", type)
                .andGreaterThan("userId", 0)
                .andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("update_time desc");
        List<ZpArticleInteractive> viewList = articleInteractiveMapper.selectByExample(example);
        fillViewListUserInfo(viewList);
        return viewList;
    }

    @Override
    public Map<String, Object> getViewListWithPage(Integer shId, Long subjectId, Integer type, Integer page, Integer size,
                                                   Boolean excludeSignedUp) {
        PageHelper.startPage(page, size);
        List<ZpArticleInteractive> viewList;
        // type=3 活动：excludeSignedUp 时与看板「意向」一致，排除已有报名请求的用户
        if (Boolean.TRUE.equals(excludeSignedUp) && type != null && type == 3) {
            viewList = articleInteractiveMapper.getViewListExcludeSignedUp(shId, subjectId, type);
            fillViewListUserInfo(viewList);
        } else {
            viewList = getViewList(subjectId, shId, type);
        }

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", viewList);
        map.put("total", ((int) PageInfo.of(viewList).getTotal()));
        return map;
    }

    /** 浏览列表补充用户姓名、职务、单位等信息 */
    private void fillViewListUserInfo(List<ZpArticleInteractive> viewList) {
        if (viewList == null || viewList.isEmpty()) {
            return;
        }
        List<Long> userIds = viewList.stream().map(ZpArticleInteractive::getUserId).distinct().collect(Collectors.toList());
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        viewList.forEach(e -> {
            UserBo user = userMap.getOrDefault(e.getUserId(), new UserBo());
            e.setUsername(user.getUsername());
            e.setUserImg(user.getOwnAvatar());
            e.setUserJob(user.getJobName());
            e.setCompanyName(user.getCompanyName());
            e.setCompanyJob(user.getCompanyJob());
        });
    }

    @Override
    public void batchUpdate(List<ZpArticleInteractive> articleInteractiveList){
        articleInteractiveMapper.batchUpdateSelective(articleInteractiveList);
    }

}
