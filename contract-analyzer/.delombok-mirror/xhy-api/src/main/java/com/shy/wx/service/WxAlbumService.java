package com.shy.wx.service;


import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.shy.db.dao.TkAlbumMapper;
import com.shy.db.dao.TkAlbumPhotoMapper;
import com.shy.db.entity.TkAlbum;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.service.ClassificationService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ZpAlbumPublishTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example.Criteria;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class WxAlbumService {

    @Resource
    private TkAlbumMapper albumMapper;
    @Resource
    private TkAlbumPhotoMapper albumPhotoMapper;

    @Autowired
    private ClassificationService classificationService;

    public Map<String, Object> getListV2(Integer shId, Integer type, int start, int rows, List<Integer> tagId) {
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

        List<TkAlbum> list = albumMapper.selectListByType(shId, type, start, rows, tagId);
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


    public Map<String, Object> getPhotosOrVideoListByShootingTime(Integer shId, Integer type, String shootingTime, Integer tagId) {
        int allCount = getAlbumCountByType(shId, type, null);

        ZPExample example = new ZPExample(TkAlbum.class);
        Criteria criteria = example.or();
        criteria.andEqualTo("shId", shId).andEqualTo("deleted", 0)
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


    public Integer getAlbumCountByType(int shId, Integer type, Date shootingTime) {
        ZPExample example = new ZPExample(TkAlbum.class);
        Criteria criteria = example.or();
        criteria.andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("publishStatus", 1);
        if (null != type) {
            if (type == 2) {
                criteria.andIn("type", Arrays.asList(2, 3));
            } else {
                criteria.andEqualTo("type", type);
            }
        }
        if (shootingTime != null) {
            criteria.andGreaterThan("shootingTime", shootingTime);
        }

        return albumMapper.selectCountByExample(example);
    }
}
