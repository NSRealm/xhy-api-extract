package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.db.dao.TkAlbumMapper;
import com.shy.db.dao.TkAlbumPhotoMapper;
import com.shy.db.entity.TkAlbum;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.service.AlbumPhotoService;
import com.shy.db.util.ZPExample;
import com.shy.common.vo.HomeModuleItem;
import com.shy.db.vo.PhotoWithComment;
import org.springframework.beans.factory.annotation.Autowired;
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
 * @since : 2020/8/10
 */
@Service
public class AlbumPhotoServiceImpl implements AlbumPhotoService {

    @Autowired
    private TkAlbumPhotoMapper photoMapper;

    @Resource
    private TkAlbumMapper albumMapper;

    @Override
    public List<TkAlbumPhoto> selectListByAlbum(Integer id, Integer shId, Boolean online) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("albumId", id).andEqualTo("deleted", 0);
        if (online != null && online) {
            criteria.andEqualTo("online", true);
        }
        example.setOrderByClause("sort_order");
        return photoMapper.selectByExample(example);
    }

    @Override
    public void deleteByIdList(List<Integer> photoIds) {
        deleteByIdList(photoIds, null);
    }

    @Override
    public void deleteByIdList(List<Integer> photoIds, Integer shId) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        Example.Criteria criteria = example.or().andIn("id", photoIds);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        TkAlbumPhoto record = new TkAlbumPhoto();
        record.setDeleted(1);
        photoMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void batchInsert(List<TkAlbumPhoto> photoList) {
        photoMapper.batchInsertSelective(photoList);
    }

    @Override
    public List<TkAlbumPhoto> findPhotosByAlbumIds(List<Integer> albumIds, Integer type) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        Example.Criteria criteria = example.or().andIn("albumId", albumIds).andEqualTo("deleted", 0);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        example.selectProperties("photo", "albumId", "subTitle");
        return photoMapper.selectByExample(example);
    }

    @Override
    public TkAlbumPhoto getPhotosByAlbumIds(Integer albumId, Integer type) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andEqualTo("albumId", albumId).andEqualTo("deleted", 0).andEqualTo("type", type);
        return photoMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<HomeModuleItem> getVideoByIds(Integer mappingShId, List<Integer> videoIds) {
        return photoMapper.getVideoWithTitle(mappingShId, videoIds).stream()
                .map(photo -> {
                    HomeModuleItem item = new HomeModuleItem();
                    item.setId(photo.getId().longValue());
                    item.setCategorySn(15);
                    item.setParentSn(15);
                    item.setTitle(photo.getTitle());
                    item.setThumbImg(photo.getThumbImg());
                    item.setVideo(photo.getPhoto());
                    return item;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getList(int shId, int albumId) {
        List<TkAlbumPhoto> list = selectListByAlbum(albumId, shId, null);

        if (null == list) {
            return null;
        }

        Map<String, Object> map = new HashMap<>();
        map.put("count", list.size());
        map.put("list", list);
        return map;
    }

    @Override
    public Map<String, Object> getList(int shId, int albumId, Integer page, Integer size, String sortBy) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andEqualTo("shId", shId).andEqualTo("albumId", albumId)
                .andEqualTo("online", true).andEqualTo("deleted", 0);
        if ("time".equals(sortBy)) {
            example.setOrderByClause("create_time desc,id desc");
        } else {
            example.setOrderByClause("sort_order");
        }
        List<TkAlbumPhoto> photoList = photoMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", photoList);
        map.put("total", (int) PageInfo.of(photoList).getTotal());
        return map;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int deleteLogic(int id, int shId, Integer albumId) {
        // 按租户查回照片，避免只凭 id 删除其他协会照片
        TkAlbumPhoto exist = photoMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (exist == null || Objects.equals(exist.getDeleted(), 1)) {
            return 0;
        }
        TkAlbumPhoto photo = new TkAlbumPhoto();
        photo.setId(id);
        photo.setDeleted(1);
        int result = photoMapper.updateByPrimaryKeySelective(photo);
        if (1 > result) {
            return 0;
        }

        if (null != albumId) {
            albumMapper.updatePhotoCount(shId, -1, albumId);
        }

        return result;
    }

    @Override
    public TkAlbumPhoto getDetail(Integer id) {
        return photoMapper.selectByPrimaryKey(id);
    }

    @Override
    public int update(TkAlbumPhoto photo) {
        return update(photo, null);
    }

    @Override
    public int update(TkAlbumPhoto photo, Integer shId) {
        // 管理端更新前校验照片归属，并强制使用登录租户
        if (shId != null) {
            requirePhoto(photo.getId(), shId);
            // 照片可以改挂相册，目标相册也必须属于当前租户
            if (photo.getAlbumId() != null) {
                requireAlbum(photo.getAlbumId(), shId);
            }
            photo.setShId(shId);
        }
        return photoMapper.updateByPrimaryKeySelective(photo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int add(TkAlbumPhoto photo) {
        return add(photo, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int add(TkAlbumPhoto photo, Integer shId) {
        if (shId != null) {
            // 新建相册是「先上传照片、保存相册时再挂载」，此时 albumId 为空属于正常场景；
            // 只有显式指定了相册才校验归属，避免通过 albumId 跨租户写入
            if (photo.getAlbumId() != null && photo.getAlbumId() > 0) {
                requireAlbum(photo.getAlbumId(), shId);
            }
            photo.setShId(shId);
        }
        if (null != photo.getAlbumId()) {
//            if (photo.getType() == 2) {
//                //相册视频只有一份
//                TkAlbumPhoto existVideo = getExistVideo(photo.getAlbumId());
//                if (existVideo != null) {
//                    existVideo.setPhoto(photo.getPhoto());
//                    photoMapper.updateByPrimaryKeySelective(existVideo);
//                    return existVideo.getId();
//                }
//            }
            if (photo.getType() == 1) {
                albumMapper.updatePhotoCount(photo.getShId(), 1, photo.getAlbumId());
            }
        }

        photoMapper.insertSelective(photo);
        return photo.getId();
    }

    private TkAlbumPhoto getExistVideo(Integer albumId) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andEqualTo("albumId", albumId).andEqualTo("deleted", 0);
        return photoMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void batchUpdateSelective(List<TkAlbumPhoto> list) {
        photoMapper.batchUpdateSelective(list);
    }

    @Override
    public void updateSort(List<TkAlbumPhoto> photos) {
        updateSort(photos, null);
    }

    @Override
    public void updateSort(List<TkAlbumPhoto> photos, Integer shId) {
        if (shId != null) {
            // 批量排序逐条校验归属，避免通过照片 id 修改其他协会数据
            for (TkAlbumPhoto photo : photos) {
                requirePhoto(photo.getId(), shId);
                photo.setShId(shId);
            }
        }
        photoMapper.batchUpdateSelective(photos);
    }

    @Override
    public List<TkAlbumPhoto> getByShId(Integer shId, Date startTime, Date endTime, Integer type, Boolean filter, List<Integer> albumIds) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("type", type).andIn("albumId", albumIds);
        if (startTime != null) {
            criteria.andBetween("createTime", startTime, endTime);
        }
        if (filter) {
            criteria.andEqualTo("online", 1);
        }
        example.setOrderByClause("create_time desc");
        List<TkAlbumPhoto> photos = photoMapper.selectByExample(example);
        if (type == 2) {
            ZPExample example1 = new ZPExample(TkAlbum.class);
            example1.or().andIn("id", albumIds);
            List<TkAlbum> albums = albumMapper.selectByExample(example1);
            Map<Integer, String> map = albums.stream().collect(Collectors.toMap(TkAlbum::getId, TkAlbum::getTitle));
            photos.forEach(e -> e.setTitle(map.get(e.getAlbumId())));
        }
        return photos;
    }

    @Override
    public int batchDelete(List<Integer> ids, Integer shId, Integer albumId) {
        if (null != albumId && shId != null) {
            requireAlbum(albumId, shId);
        }
        TkAlbumPhoto photo = new TkAlbumPhoto();
        photo.setDeleted(1);
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        Example.Criteria criteria = example.or().andIn("id", ids);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        int result = photoMapper.updateByExampleSelective(photo, example);

        if (null != albumId) {
            albumMapper.updatePhotoCount(shId, -result, albumId);
        }

        return result;
    }

    @Override
    public int batchOnline(List<Integer> ids, Integer online) {
        return batchOnline(ids, online, null);
    }

    @Override
    public int batchOnline(List<Integer> ids, Integer online, Integer shId) {
        TkAlbumPhoto photo = new TkAlbumPhoto();
        photo.setOnline(online);
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        Example.Criteria criteria = example.or().andIn("id", ids);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        return photoMapper.updateByExampleSelective(photo, example);
    }

    /**
     * 管理端照片归属校验：必须是当前租户且未删除。
     */
    private TkAlbumPhoto requirePhoto(Integer id, Integer shId) {
        TkAlbumPhoto photo = photoMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (photo == null || Objects.equals(photo.getDeleted(), 1)) {
            throw new ValidateException("照片不存在！");
        }
        return photo;
    }

    /**
     * 管理端相册归属校验：照片只能挂到当前租户相册下。
     */
    private TkAlbum requireAlbum(Integer albumId, Integer shId) {
        TkAlbum album = albumMapper.selectByPrimaryKeyWithTenant(albumId, shId);
        if (album == null || Objects.equals(album.getDeleted(), 1)) {
            throw new ValidateException("相册不存在！");
        }
        return album;
    }

    @Override
    public List<PhotoWithComment> getPhotosWithComment(Integer albumId, Integer shId) {
        return photoMapper.getPhotosWithComment(albumId, shId);
    }

    @Override
    public void updateOnlineByAlbumId(Integer albumId, Integer publishStatus) {
        TkAlbumPhoto photo = new TkAlbumPhoto();
        photo.setOnline(publishStatus);
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andEqualTo("albumId", albumId).andEqualTo("deleted", 0);
        photoMapper.updateByExampleSelective(photo, example);
    }

    @Override
    public int getOnlineCountByAlbumId(Integer albumId) {
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andEqualTo("albumId", albumId).andEqualTo("deleted", 0).andEqualTo("online", 1);
        return photoMapper.selectCountByExample(example);
    }

    @Override
    public int getOnlineCountByIds(String addPhotoList) {
        List<Integer> ids = Arrays.stream(addPhotoList.split(",")).map(Integer::parseInt).collect(Collectors.toList());
        ZPExample example = new ZPExample(TkAlbumPhoto.class);
        example.or().andIn("id", ids).andEqualTo("online", 1).andEqualTo("deleted", 0);
        return photoMapper.selectCountByExample(example);
    }

}
