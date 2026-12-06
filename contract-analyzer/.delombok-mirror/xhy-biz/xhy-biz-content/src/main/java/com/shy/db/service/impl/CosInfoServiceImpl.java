package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.FileTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.FileUtils;
import com.shy.common.util.CdnFlowStatUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.dao.ZpCosInfoMapper;
import com.shy.db.dao.ZpCosVideoMapper;
import com.shy.db.dto.CosInfoDto;
import com.shy.db.entity.ZpCosInfo;
import com.shy.db.entity.ZpCosVideo;
import com.shy.db.service.CdnDomainService;
import com.shy.db.service.CosInfoService;
import com.shy.db.util.ZPExample;
import com.tencentcloudapi.monitor.v20180724.models.Dimension;
import com.tencentcloudapi.monitor.v20180724.models.GetMonitorDataRequest;
import com.tencentcloudapi.monitor.v20180724.models.GetMonitorDataResponse;
import com.tencentcloudapi.monitor.v20180724.models.Instance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CosInfoServiceImpl implements CosInfoService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CosInfoServiceImpl.class);
    @Resource
    private ZpCosInfoMapper zpCosInfoMapper;
    @Resource
    private ZpCosVideoMapper zpCosVideoMapper;
    @Autowired
    private CdnFlowStatUtil cdnFlowStatUtil;
    @Autowired
    private CdnDomainService cdnDomainService;
    @Value("${common.pic.maxNum}")
    private Integer maxCommonNum;
    @Value("${cos.videoCdnAddress}")
    private String videoCdnAddress;
    @Autowired
    private RedisUtil redisUtil;
    //1GB = 1024 * 1024 * 1024 Byte
    private static final Float GB = 1.07374182E9F;
    private static float cosFileSize = 0.0F;
    private static Long cosFileSizeStartTime = 0L;

    @Override
    public void insertCosInfo(CosInfoDto dto) {
        String cosUrl = getCosPath(dto.getUrl());
        if (cosUrl != null) {
            //获取图片文件扩展名
            String imgSuffix = FileUtils.checkFileTypeByUrl(cosUrl);
            if (imgSuffix != null) {
                ZpCosInfo zpCosInfo = new ZpCosInfo();
                BeanUtil.copyProperties(dto, zpCosInfo);
                zpCosInfo.setUrl(cosUrl);
                zpCosInfo.setResourceType(FileUtils.getResourceTypeByUrl(cosUrl));
                zpCosInfo.setUrlHash(cosUrl.hashCode());
                Date nowTime = new Date();
                zpCosInfo.setCreateTime(nowTime);
                zpCosInfo.setUpdateTime(nowTime);
                zpCosInfo.setSuffix(imgSuffix);
                if (zpCosInfo.getLastModified() == null) {
                    zpCosInfo.setLastModified(nowTime);
                }
                zpCosInfoMapper.insert(zpCosInfo);
                if (Arrays.asList(FileUtils.VIDEO_SUFFIXES).contains(imgSuffix.toUpperCase())) {
                    ZpCosVideo video = new ZpCosVideo();
                    BeanUtil.copyProperties(dto, video);
                    video.setUrl(cosUrl);
                    video.setResourceType(FileTypeEnum.VIDEO.getType());
                    video.setUrlHash(cosUrl.hashCode());
                    video.setSuffix(imgSuffix);
                    video.setCreateTime(nowTime);
                    video.setUpdateTime(nowTime);
                    if (video.getLastModified() == null) {
                        video.setLastModified(nowTime);
                    }
                    zpCosVideoMapper.insert(video);
                }
            }
        }
    }

    @Override
    public Object getCosFileSize() {
        Long nowTime = System.currentTimeMillis();
        long cosFileSizeExpireTime = 86400000L;
        if (nowTime - cosFileSizeStartTime >= cosFileSizeExpireTime) {
            try {
                cosFileSize = getSize();
            } catch (Exception e) {
                log.error(e.getMessage());
            }
            cosFileSizeStartTime = System.currentTimeMillis();
        }
        return BigDecimal.valueOf(cosFileSize / 1024).setScale(2, RoundingMode.HALF_UP).floatValue();
    }

    @Override
    public Float getCosFileSizeByShId(Integer shId) {
        String pref = "COS_FILE_SIZE_CACHE_KEY:";
        if (redisUtil.hasKey(pref + shId)) {
            return Float.valueOf(redisUtil.get(pref + shId).toString());
        }
        float shCosFileSize = zpCosInfoMapper.getCosFileSizeByShId(shId);
        float size = BigDecimal.valueOf(shCosFileSize / GB).setScale(2, RoundingMode.HALF_UP).floatValue();
        redisUtil.set(pref + shId, size, 60 * 60 * 12);
        return size;
    }

    @Override
    public Map<String, Object> getFileListByShId(Integer shId, String remark, Byte commonlyUsed, Integer page, Integer size) {
        ZPExample example = new ZPExample(ZpCosInfo.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("resourceType", 0);
        if (!CommonUtil.isBlank(remark)) {
            criteria.andLike("remark", "%" + remark + "%");
        }
        //所有图片
        if (commonlyUsed == null || commonlyUsed == 0) {
            example.setOrderByClause("last_modified DESC");
        } else {
            criteria.andEqualTo("commonlyUsed", commonlyUsed);
            example.setOrderByClause("last_used_time DESC, join_comm_time DESC");
        }
        PageHelper.startPage(page, size);
        List<ZpCosInfo> cosInfoList = zpCosInfoMapper.selectByExample(example);
        //获取随机的CDN加速域名
        String imgCdnAddress = cdnDomainService.getRandomDomain(0);
        cosInfoList.forEach(e -> e.setUrl("https://" + imgCdnAddress + "/" + e.getUrl()));
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(cosInfoList).getTotal()));
        map.put("list", cosInfoList);
        return map;
    }

    @Override
    public void addCommonlyUsedList(Integer shId, Integer[] ids) {
        //判断常用图片数量是否达到上线
        ZpCosInfo cosInfo = new ZpCosInfo();
        cosInfo.setCommonlyUsed((byte) 1);
        cosInfo.setShId(shId);
        int count = zpCosInfoMapper.selectCount(cosInfo);
        if (count + ids.length <= maxCommonNum) {
            cosInfo.setCommonlyUsed((byte) 1);
            cosInfo.setJoinCommTime(new Date());
            ZPExample updateExample = new ZPExample(ZpCosInfo.class);
            updateExample.and().andIn("id", Arrays.asList(ids));
            zpCosInfoMapper.updateByExampleSelective(cosInfo, updateExample);
        } else {
            throw new ValidateException("常用图片数量已达上线！");
        }
    }

    @Override
    public void removeCommonlyUsedList(Integer shId, Integer[] ids) {
        zpCosInfoMapper.batchUpdateCommonlyUsedFile(shId, Arrays.asList(ids));
    }

    @Override
    public void updateRemark(Integer id, String remark, Integer shId) {
        // 修改备注前按 id + 登录租户校验归属
        ZpCosInfo exist = zpCosInfoMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (exist == null) {
            throw new ValidateException("未找到文件信息！");
        }
        zpCosInfoMapper.updateRemark(id, remark);
    }

    @Override
    public String getFileName(String url) {
        //去除水印标识
        if (url.contains("_watermark")) {
            url = url.replace("_watermark", "");
        }
        ZPExample example = new ZPExample(ZpCosInfo.class);
        example.and().andEqualTo("urlHash", url.hashCode()).andEqualTo("url", url);
        ZpCosInfo cosInfo = zpCosInfoMapper.selectByExampleLimitOne(example);
        return cosInfo == null ? null : cosInfo.getFileName();
    }

    @Override
    public ZpCosInfo getFileInfo(String url) {
        //去除水印标识
        if (url.contains("_watermark")) {
            url = url.replace("_watermark", "");
        }
        ZPExample example = new ZPExample(ZpCosInfo.class);
        example.and().andEqualTo("urlHash", url.hashCode()).andEqualTo("url", url);
        return zpCosInfoMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, String> getFileNames(List<String> urls) {
        if (CollectionUtils.isEmpty(urls)) {
            return new HashMap<>();
        }
        //去除水印标识
        urls = urls.stream().map(url -> url.replace("_watermark", "")).collect(Collectors.toList());
        //获取hash值
        Map<Integer, List<String>> urlHashMap = urls.stream().collect(Collectors.groupingBy(String::hashCode));
        //查询
        ZPExample example = new ZPExample(ZpCosInfo.class);
        example.and().andIn("urlHash", urlHashMap.keySet());
        List<ZpCosInfo> cosInfos = zpCosInfoMapper.selectByExample(example);
        //过滤url一致的数据
        return cosInfos.stream().filter(e -> e.getFileName() != null).filter(e -> urlHashMap.getOrDefault(e.getUrlHash(), new ArrayList<>()).contains(e.getUrl())).collect(Collectors.toMap(ZpCosInfo::getUrl, ZpCosInfo::getFileName, (o1, o2) -> o1));
    }

    @Override
    public Map<String, Object> getVideoList(Integer shId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpCosVideo.class);
        example.and().andEqualTo("shId", shId);
        example.setOrderByClause(" id desc ");
        List<ZpCosVideo> list = zpCosVideoMapper.selectByExample(example);
        list.forEach(e -> {
            if (CommonUtil.isNotBlank(e.getUrl())) {
                e.setUrl(videoCdnAddress + e.getUrl());
            }
        });
        Map<String, Object> result = new HashMap<>();
        result.put("total", ((int) PageInfo.of(list).getTotal()));
        result.put("list", list);
        return result;
    }

    /**
     * https://console.cloud.tencent.com/api/explorer?Product=monitor&Version=2018-07-24&Action=GetMonitorData&SignVersion=
     * 从腾讯云获取获取总存储
     *
     * @return float
     */
    private float getSize() {
        GetMonitorDataResponse dataResponse = getMonitorData();
        Long[] timestamps = dataResponse.getDataPoints()[0].getTimestamps();
        Float[] values = dataResponse.getDataPoints()[0].getValues();
        if (timestamps.length >= 2) {
            //时间升序的情况
            if (timestamps[0] < timestamps[1]) {
                return values[values.length - 1];
            } else 
            //时间降序的情况
            {
                return values[0];
            }
        } else if (timestamps.length == 1) {
            return values[0];
        }
        return 0.0F;
    }

    private GetMonitorDataResponse getMonitorData() {
        GetMonitorDataRequest request = new GetMonitorDataRequest();
        request.set("Namespace", "QCE/COS");
        request.set("MetricName", "StdStorage");
        Dimension dimension = new Dimension();
        dimension.setName("bucket");
        if (Constants.isProd()) {
            dimension.setValue("shy-prod-1-1256800999");
        } else {
            dimension.setValue("shy-dep-1-1256800999");
        }
        Dimension[] dimensionArray = {dimension};
        Instance instances = new Instance();
        instances.setDimensions(dimensionArray);
        Instance[] instancesArray = {instances};
        request.setInstances(instancesArray);
        return cdnFlowStatUtil.getMonitorData(request);
    }

    private String getCosPath(String url) {
        if (CommonUtil.isBlank(url) || !url.contains("shy/")) {
            return null;
        }
        if (url.startsWith("shy/")) {
            return url;
        }
        return url.substring(url.indexOf("shy/"));
    }
}
