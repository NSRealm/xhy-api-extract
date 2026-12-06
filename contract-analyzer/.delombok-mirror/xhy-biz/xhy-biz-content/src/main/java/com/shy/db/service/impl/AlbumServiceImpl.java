package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.event.AlbumDeleteEvent;
import com.shy.common.event.TagDeleteEvent;
import com.shy.db.bo.ZpAlbumDetail;
import com.shy.db.dao.TkAlbumMapper;
import com.shy.db.dao.TkAlbumPhotoMapper;
import com.shy.db.entity.TkAlbum;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.AlbumPhotoService;
import com.shy.db.service.AlbumService;
import com.shy.db.service.ClassificationService;
import com.shy.db.util.ZPExample;
import cn.hutool.core.date.DateUtil;
import com.shy.common.vo.HomeModuleItem;
import com.shy.db.enums.CategoryEnum;
import com.shy.db.vo.ZpAlbumPublishTime;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
@Service
public class AlbumServiceImpl implements AlbumService {

    @Autowired
    private TkAlbumMapper albumMapper;
    @Autowired
    private AlbumPhotoService albumPhotoService;
    @Resource
    private TkAlbumPhotoMapper albumPhotoMapper;
    @Autowired
    private ClassificationService classificationService;
    @Resource
    private ApplicationContext applicationContext;

    @Override
    public Map<String, Object> getList(int shId, int page, int rows, Integer branchId, Integer type, Boolean online,
                                       Integer tagId, String keyword) {
        Map<String, Object> map = new HashMap<>();
        map.put("hasUnKnownTag", false);
        PageHelper.startPage(page, rows);
        List<TkAlbum> list = selectList(shId, branchId, type, online, tagId, keyword);

        setTagName(shId, list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    private void setTagName(Integer shId, List<TkAlbum> list) {
        Map<Integer, String> tagMap = classificationService.getIdTagNameMap(shId, ClassificationTypeEnum.ALBUM.getType());
        list.forEach(e -> {
            if (e.getTagId() != null) {
                e.setTagName(tagMap.get(e.getTagId()));
            }
        });
    }

    private List<TkAlbum> selectList(int shId, Integer branchId, Integer type, Boolean online, Integer tagId, String keyword) {
        ZPExample example = new ZPExample(TkAlbum.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        if (online != null) {
            criteria.andEqualTo("publishStatus", online);
        }
        if (tagId != null) {
            criteria.andEqualTo("tagId", tagId);
        }
        if (StringUtils.isNotBlank(keyword)) {
            criteria.andLike("title", "%" + keyword + "%");
        }
        example.setOrderByClause("shooting_time desc");
        return albumMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteLogic(int id, int shId) {
        // 管理端删除相册前先校验 id + sh_id，避免只凭 id 删除其他协会相册
        TkAlbum exist = albumMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (exist == null || Objects.equals(exist.getDeleted(), 1)) {
            throw new ValidateException("相册不存在！");
        }
        TkAlbum album = new TkAlbum();
        album.setId(id);
        album.setDeleted(1);
        albumMapper.updateByPrimaryKeySelective(album);

        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andEqualTo("albumId", id).andEqualTo("shId", shId);
        TkAlbumPhoto photo = new TkAlbumPhoto();
        photo.setDeleted(1);
        albumPhotoMapper.updateByExampleSelective(photo, example);

        applicationContext.publishEvent(new AlbumDeleteEvent(shId, id));
        return 1;
    }

    @Override
    public Map<String, Object> getDetail(Integer id, Integer shId, Boolean online) {
        // 管理端带 shId 时按租户查，公开端仍按主键读
        TkAlbum album = shId == null
                ? albumMapper.selectByPrimaryKey(id)
                : albumMapper.selectByPrimaryKeyWithTenant(id, shId);

        if (null == album || Objects.equals(album.getDeleted(), 1)) {
            return null;
        }
        if (online && album.getPublishStatus() != 1) {
            return null;
        }

        Map<String, Object> map = new HashMap<>();

        List<TkAlbumPhoto> list = albumPhotoService.selectListByAlbum(id, shId, online);

        int onlineCount = 0;
        for (TkAlbumPhoto photo : list) {
            if (1 == photo.getOnline()) {
                onlineCount++;
            }
        }

        map.put("album", album);
        map.put("photoList", list);
        map.put("uplineCount", onlineCount);

        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(ZpAlbumDetail albumDetail) {
        return update(albumDetail, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(ZpAlbumDetail albumDetail, Integer shId) {
        // 管理端编辑时先校验相册归属，并强制使用登录租户
        if (shId != null) {
            requireAlbum(albumDetail.getId(), shId);
            albumDetail.setShId(shId);
        }
        TkAlbum album = new TkAlbum();
        BeanUtils.copyProperties(albumDetail, album);
        int num = albumMapper.updateByPrimaryKeySelective(album);
        if (albumDetail.getTagId() == null) {
            albumMapper.clearTagById(album.getId());
        }

        String deletePhotoList = albumDetail.getDeletePhotoList();

        if (StringUtils.isNotBlank(deletePhotoList)) {

            String[] photos = deletePhotoList.split(",");

            List<Integer> photoIds = Arrays.stream(photos).map(Integer::parseInt).collect(Collectors.toList());

            // 带租户删除照片，避免通过伪造照片 id 删除其他协会的照片
            albumPhotoService.deleteByIdList(photoIds, shId);
        }

        String addPhotoList = albumDetail.getAddPhotoList();

        if (StringUtils.isBlank(addPhotoList)) {
            return num;
        }
        //视频号
        if (albumDetail.getType() != null && albumDetail.getType() == 3) {
            TkAlbumPhoto photo = albumPhotoService.getPhotosByAlbumIds(albumDetail.getId(), albumDetail.getType());
            if (photo != null) {
                TkAlbumPhoto updatePhoto = new TkAlbumPhoto();
                updatePhoto.setId(photo.getId());
                updatePhoto.setThumbImg(albumDetail.getThumbImg());
                updatePhoto.setPhoto(albumDetail.getAddPhotoList());
                updatePhoto.setUpdateTime(new Date());
                albumPhotoMapper.updateByPrimaryKeySelective(updatePhoto);
            }
        } else {
            String[] photoIds = addPhotoList.split(",");
            List<TkAlbumPhoto> photos = new ArrayList<>();
            for (int i = 0; i < photoIds.length; i++) {
                Integer photoId = Integer.parseInt(photoIds[i]);
                TkAlbumPhoto photo = new TkAlbumPhoto();
                photo.setId(photoId);
                photo.setSortOrder(i + 1);
                photo.setThumbImg(albumDetail.getThumbImg());
                photo.setAlbumId(albumDetail.getId());
                if (shId != null) {
                    // 追加到相册的照片也必须属于当前租户，避免通过照片 id 跨租户挂载
                    TkAlbumPhoto exist = albumPhotoMapper.selectByPrimaryKeyWithTenant(photoId, shId);
                    if (exist == null || Objects.equals(exist.getDeleted(), 1)) {
                        throw new ValidateException("照片不存在！");
                    }
                    photo.setShId(shId);
                }
                photos.add(photo);
            }
            albumPhotoService.batchUpdateSelective(photos);
        }


        return num;
    }

    @Override
    public int publish(TkAlbum album) {
        return publish(album, null);
    }

    @Override
    public int publish(TkAlbum album, Integer shId) {
        TkAlbum old;
        if (shId == null) {
            old = findById(album.getId());
        } else {
            old = requireAlbum(album.getId(), shId);
            album.setShId(shId);
        }

        int onlineCount = albumPhotoService.getOnlineCountByAlbumId(album.getId());
        if (onlineCount == 0 && album.getPublishStatus() == 1 && old.getType() == 1) {
            throw new ValidateException("相册暂无上线的内容，请先前往相册添加！");
        }
        album.setUpdateTime(new Date());
        albumMapper.updateByPrimaryKeySelective(album);
        return 1;
    }

    @Override
    public List<TkAlbum> findByShId(Integer shId, Date startTime, Date endTime, Integer type, Boolean filter) {
        ZPExample example = new ZPExample(TkAlbum.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0).andEqualTo("type", type);
        if (startTime != null) {
            criteria.andBetween("shootingTime", startTime, endTime);
        }
        if (filter) {
            criteria.andEqualTo("publishStatus", 1);
        }
        example.setOrderByClause("shooting_time DESC");
        example.selectProperties("id", "thumbImg", "title", "photoCount", "shootingTime");
        return albumMapper.selectByExample(example);
    }

    @Override
    public List<TkAlbumPhoto> findPhotosByAlbumIds(List<Integer> albumIds) {
        return albumPhotoService.findPhotosByAlbumIds(albumIds, null);
    }

    @Override
    public TkAlbum findById(Integer articleId) {
        return findById(articleId, null);
    }

    @Override
    public TkAlbum findById(Integer articleId, Integer shId) {
        return shId == null
                ? albumMapper.selectByPrimaryKey(articleId)
                : albumMapper.selectByPrimaryKeyWithTenant(articleId, shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer addV2(ZpAlbumDetail albumDetail) {
        return addV2(albumDetail, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer addV2(ZpAlbumDetail albumDetail, Integer shId) {
        // 管理端新增相册强制使用登录租户，避免请求体伪造 shId
        if (shId != null) {
            albumDetail.setShId(shId);
        }
        int count = getCountByAlbumTitle(albumDetail.getShId(), albumDetail.getTitle(), albumDetail.getType());
        if (0 < count) {
            throw new ValidateException("相册标题重复");
        }

        //如果非视频号合集
        if (albumDetail.getType() == null || albumDetail.getType() != 3) {
            int onlineCount = albumPhotoService.getOnlineCountByIds(albumDetail.getAddPhotoList());
            if (onlineCount == 0) {
                albumDetail.setPublishStatus(0);
            }
        }
        // 插入相册表得到相册id,如果发布状态为1给个发布时间
        if (albumDetail.getPublishStatus() != null && albumDetail.getPublishStatus() == 1
                && albumDetail.getPublishTime() == null) {
            albumDetail.setPublishTime(new Date());
        }

        albumDetail.setDeleted(0);
        TkAlbum album = new TkAlbum();
        BeanUtils.copyProperties(albumDetail, album);
        albumMapper.insertSelective(album);


        Integer albumId = album.getId();

        if (albumDetail.getType() == 3) {
            //保存视频号视频
            TkAlbumPhoto photo = new TkAlbumPhoto();
            photo.setAlbumId(albumId);
            photo.setSortOrder(0);
            photo.setShId(albumDetail.getShId());
            photo.setThumbImg(albumDetail.getThumbImg());
            photo.setPhoto(albumDetail.getAddPhotoList());
            photo.setType(albumDetail.getType());
            photo.setCreateTime(new Date());
            photo.setUpdateTime(new Date());
            albumPhotoService.add(photo);
        } else {
            String[] photos = (albumDetail.getAddPhotoList()).split(",");
            List<Integer> photoIds = Arrays.stream(photos).map(Integer::parseInt).collect(Collectors.toList());
            if (photoIds.isEmpty()) {
                return albumId;
            }

            List<TkAlbumPhoto> addPhotoList = new ArrayList<>();
            int order = 0;
            for (Integer photoId : photoIds) {
                order++;
                TkAlbumPhoto photo = new TkAlbumPhoto();
                photo.setId(photoId);
                photo.setAlbumId(albumId);
                photo.setSortOrder(order);
                photo.setThumbImg(albumDetail.getThumbImg());
                addPhotoList.add(photo);
            }

            albumPhotoMapper.batchUpdateSelective(addPhotoList);
        }
        return albumId;
    }

    // 同名的相册不能添加
    @Override
    public int getCountByAlbumTitle(Integer shId, String title, Integer type) {
        ZPExample example = new ZPExample(TkAlbum.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("shId", shId).andEqualTo("title", title).andEqualTo("type", type);
        return albumMapper.selectCountByExample(example);
    }

    @Override
    public Map<String, Object> getPcAlbumPhotoList(Integer shId, Integer albumId, Integer page, Integer limit) {
        TkAlbum album = albumMapper.selectByPrimaryKey(albumId);
        PageHelper.startPage(page, limit);
        List<TkAlbumPhoto> list = albumPhotoService.selectListByAlbum(albumId, shId, true);

        if (null == list) {
            return null;
        }

        ZpAlbumPublishTime publishTime = albumMapper.selectPublishTime(shId);

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        map.put("album", album);
        map.put("publishTime", publishTime);

        return map;
    }

    @Override
    public HashMap<Object, Object> getAllPhotosByTime(Integer shId, Date photoStartTime, Date photoEndTime, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<String> photos = albumPhotoMapper.getAllPhotosByTime(shId, photoStartTime, photoEndTime);
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put("total", ((int) PageInfo.of(photos).getTotal()));
        map.put("list", photos);
        return map;
    }

    @Override
    public TkAlbum getNext(Integer shId, Date shootingTime, Integer type, Integer next, Integer id, List<Integer> tagId) {
        ZPExample example = new ZPExample(TkAlbum.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("publishStatus", 1).andEqualTo("type", type).andNotEqualTo("id", id);
        if (next > 0) {
            criteria.andLessThanOrEqualTo("shootingTime", shootingTime);
            example.setOrderByClause("shooting_time desc");
        } else {
            criteria.andGreaterThanOrEqualTo("shootingTime", shootingTime);
            example.setOrderByClause("shooting_time");
        }
        if (tagId != null) {
            criteria.andIn("tagId", tagId);
        }
        TkAlbum album = albumMapper.selectByExampleLimitOne(example);
        if (album == null) {
            return null;
        }
        List<TkAlbumPhoto> photoList = getPhotosByAlbumIds(shId, Collections.singletonList(album.getId()));
        album.setPhotos(photoList);
        return album;
    }

    @Override
    public void updateOnlineWithPhotoCount(Integer albumId) {
        int onlineCount = albumPhotoService.getOnlineCountByAlbumId(albumId);
        if (onlineCount == 0) {
            TkAlbum album = new TkAlbum();
            album.setPublishStatus(0);
            album.setId(albumId);
            albumMapper.updateByPrimaryKeySelective(album);
        }
    }

    @Override
    public TkAlbum getMinaHome(Integer shId) {
        ZPExample example = new ZPExample(TkAlbum.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("minaHome", 1);
        return albumMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updateById(TkAlbum album) {
        albumMapper.updateByPrimaryKeySelective(album);
    }

    @Override
    public TkAlbumPhoto getVideoByAlbumId(Integer id) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andEqualTo("albumId", id).andEqualTo("deleted", 0);
        return albumPhotoMapper.selectByExampleLimitOne(example);
    }

    @EventListener(TagDeleteEvent.class)
    public void cleanTag(TagDeleteEvent event) {
        if (!event.getType().equals(ClassificationTypeEnum.ALBUM.getType())) {
            return;
        }
        ZPExample example = new ZPExample(TkAlbum.class);
        example.or().andEqualTo("shId", event.getShId()).andEqualTo("tagId", event.getTagId())
                .andEqualTo("deleted", 0);
        List<TkAlbum> albumList = albumMapper.selectByExample(example);
        if (!albumList.isEmpty()) {
            albumList.forEach(e -> e.setTagId(null));
            albumMapper.batchUpdate(albumList);
        }
    }

    @Override
    public List<XhyClassification> getAlbumTagList(Integer shId, Integer type) {
        List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.ALBUM.getType(), null);
        List<TkAlbum> list = selectList(shId, null, type, null, null, null);
        Stream<TkAlbum> albumStream = list.stream().filter(e -> e.getTagId() != null);
        if (type != null) {
            albumStream = albumStream.filter(e -> Objects.equals(e.getType(), type));
        }
        Map<Integer, List<TkAlbum>> tagAlbumMap = albumStream.collect(Collectors.groupingBy(TkAlbum::getTagId));
        Set<Integer> tagIds = tagAlbumMap.keySet();
        tagList = tagList.stream().filter(e -> tagIds.contains(e.getId())).collect(Collectors.toList());
        return tagList;
    }

    @Override
    public Map<String, Object> getAlbumListForPc(Integer mappingShId, Integer tagId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<TkAlbum> albums = selectAlbumListForPc(mappingShId, tagId);
        List<HomeModuleItem> list = albums.stream()
                .map(this::toHomeModuleItem)
                .collect(Collectors.toList());

        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(albums).getTotal()));
        map.put("list", list);
        return map;
    }

    @Override
    public Map<String, Object> getListForMina(Integer shId, Integer type, Integer start, Integer limit, List<Integer> tagId) {
        Map<String, Object> map = new HashMap<>();
        int count = getAlbumCountByType(shId, type, null);
        if (count < 1) {
            map.put("count", 0);
            map.put("list", new ArrayList<>());
            return map;
        }

        if (start < 0) {
            start = 0;
        }

        List<TkAlbum> list = albumMapper.selectListByType(shId, type, start, limit, tagId);
        if (null == list || list.isEmpty()) {
            map.put("count", 0);
            map.put("list", new ArrayList<>());
            return map;
        }

        List<Integer> albumIds = list.stream().map(TkAlbum::getId).collect(Collectors.toList());
        List<TkAlbumPhoto> photos = albumPhotoMapper.getByAlbumIdsWithGroup(shId, albumIds);
        Map<Integer, List<TkAlbumPhoto>> photoMap = photos.stream().collect(Collectors.groupingBy(TkAlbumPhoto::getAlbumId));
        list.forEach(e -> e.setList(photoMap.getOrDefault(e.getId(), Lists.newArrayList()).stream()
                .sorted(Comparator.comparing(TkAlbumPhoto::getSortOrder)).collect(Collectors.toList())));

        ZpAlbumPublishTime publishTime = albumMapper.selectPublishTime(shId);

        map.put("count", count);
        map.put("list", list);
        map.put("publishTime", publishTime);

        return map;
    }

    @Override
    public Map<String, Object> getPhotosOrVideoListByShootingTime(Integer shId, Integer type, String shootingTime, Integer tagId) {
        int allCount = getAlbumCountByType(shId, type, null);

        ZPExample example = new ZPExample(TkAlbum.class);
        Example.Criteria criteria = example.or();
        criteria.andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andIn("term", Arrays.asList(2, 3))
                .andEqualTo("publishStatus", 1);
        if (type != null) {
            if (type == 2) {
                criteria.andIn("type", Arrays.asList(2, 3));
            } else {
                criteria.andEqualTo("type", type);
            }
        }
        if (tagId != null && tagId != 0) {
            criteria.andEqualTo("tagId", tagId);
        }
        criteria.andLessThanOrEqualTo("shootingTime", shootingTime);
        example.setOrderByClause("shooting_time desc");

        PageHelper.startPage(1, 5);
        List<TkAlbum> list = albumMapper.selectByExample(example);
        if (null == list || list.isEmpty()) {
            return null;
        }

        List<Integer> albumIds = list.stream().map(TkAlbum::getId).collect(Collectors.toList());

        ZPExample photoExample = new ZPExample(TkAlbumPhoto.class);
        photoExample.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("online", 1).andIn("albumId", albumIds);

        List<TkAlbumPhoto> photoList = albumPhotoMapper.selectByExample(photoExample);
        if (null == photoList || photoList.isEmpty()) {
            return null;
        }

        Map<Integer, List<TkAlbumPhoto>> map = photoList.stream().collect(Collectors.groupingBy(TkAlbumPhoto::getAlbumId));
        for (TkAlbum album : list) {
            if (map.containsKey(album.getId())) {
                album.setList(map.get(album.getId()).stream().sorted(Comparator.comparing(TkAlbumPhoto::getSortOrder))
                        .collect(Collectors.toList()));
            }
        }

        int sort = getAlbumCountByType(shId, type, list.get(0).getShootingTime());

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("count", allCount);
        resultMap.put("list", list);
        resultMap.put("sort", sort);
        return resultMap;
    }

    @Override
    public void updateTerm(List<Integer> albumIds, Integer term) {
        updateTerm(albumIds, term, null);
    }

    @Override
    public void updateTerm(List<Integer> albumIds, Integer term, Integer shId) {
        // 管理端批量设置期数前逐条校验归属，避免通过 id 集合跨租户修改
        if (shId != null) {
            for (Integer albumId : albumIds) {
                requireAlbum(albumId, shId);
            }
        }
        List<TkAlbum> albumList = albumIds.stream().map(e -> {
            TkAlbum album = new TkAlbum();
            album.setId(e);
            album.setTerm(term);
            if (shId != null) {
                album.setShId(shId);
            }
            return album;
        }).collect(Collectors.toList());
        albumMapper.batchUpdateSelective(albumList);
    }

    /**
     * 管理端相册归属校验：必须是当前租户且未删除。
     */
    private TkAlbum requireAlbum(Integer id, Integer shId) {
        TkAlbum album = albumMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (album == null || Objects.equals(album.getDeleted(), 1)) {
            throw new ValidateException("相册不存在！");
        }
        return album;
    }


    private Integer getAlbumCountByType(int shId, Integer type, Date shootingTime) {
        ZPExample example = new ZPExample(TkAlbum.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andIn("term", Arrays.asList(2, 3))
                .andEqualTo("publishStatus", 1);
        if (null != type) {
            criteria.andEqualTo("type", type);
        }
        if (shootingTime != null) {
            criteria.andGreaterThan("shootingTime", shootingTime);
        }
        return albumMapper.selectCountByExample(example);
    }

    private List<TkAlbumPhoto> getPhotosByAlbumIds(Integer shId, List<Integer> albumIds) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andEqualTo("shId", shId).andIn("albumId", albumIds).andEqualTo("deleted", 0)
                .andEqualTo("online", 1);
        example.setOrderByClause("sort_order");
        return albumPhotoMapper.selectByExample(example);
    }

    private List<TkAlbum> selectAlbumListForPc(Integer shId, Integer tagId) {
        ZPExample example = new ZPExample(TkAlbum.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("publishStatus", 1)
                .andIn("term", Arrays.asList(1, 3))
                .andLessThan("shootingTime", new Date());
        if (tagId != null) {
            criteria.andEqualTo("tagId", tagId);
        }
        example.setOrderByClause("shooting_time DESC");
        return albumMapper.selectByExample(example);
    }

    private HomeModuleItem toHomeModuleItem(TkAlbum album) {
        HomeModuleItem item = new HomeModuleItem();
        item.setId(album.getId().longValue());
        item.setCategorySn(album.getTagId());
        item.setParentSn(CategoryEnum.ALBUM.getCategorySn());
        item.setTitle(album.getTitle());
        item.setPublishTime(album.getShootingTime());
        Date publishTime = item.getPublishTime();
        item.setIsNew(publishTime != null && DateUtil.betweenDay(publishTime, new Date(), false) <= 7);
        item.setThumbImg(album.getThumbImg());
        return item;
    }


}
