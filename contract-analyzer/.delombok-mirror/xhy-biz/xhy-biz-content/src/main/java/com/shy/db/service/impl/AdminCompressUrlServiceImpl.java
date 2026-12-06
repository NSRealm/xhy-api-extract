package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.qcloud.cos.exception.CosServiceException;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.vo.CompressUrlListVo;
import com.shy.db.dao.XhyCompressUrlMapper;
import com.shy.db.dao.ZpOnlineClassroomMapper;
import com.shy.db.entity.XhyCompressUrl;
import com.shy.db.entity.ZpOnlineClassroom;
import com.shy.db.service.AdminCompressUrlService;
import com.shy.db.util.ZPExample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/6/19
 */
@Service
public class AdminCompressUrlServiceImpl implements AdminCompressUrlService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private XhyCompressUrlMapper compressUrlMapper;
    @Resource
    private ZpOnlineClassroomMapper onlineClassroomMapper;
    @Resource
    private COSClientUtils cosClientUtils;


    @Override
    public List<CompressUrlListVo> getList(Integer shId, Integer status, String title, String courseTitle) {
        return compressUrlMapper.selectListWithTitle(shId, status, title, courseTitle);
    }

    @Override
    public void startCompress(List<Integer> ids) {
        // 1. 获取待压缩的在线课程记录
        List<XhyCompressUrl> zpList = getPendingCompressList(ids);
        if (zpList.isEmpty()) {
            return;
        }
        // 2. 批量查询关联课程
        Map<Long, ZpOnlineClassroom> classroomMap = getClassroomMap(zpList);
        // 3. 提交 COS 转码任务并收集待更新数据
        List<XhyCompressUrl> toUpdate = new ArrayList<>();
        List<ZpOnlineClassroom> classroomToUpdate = new ArrayList<>();
        submitTranscodeAndCollectUpdates(zpList, classroomMap, toUpdate, classroomToUpdate);
        // 4. 批量更新压缩记录和课程文件大小
        batchUpdateCompressResult(toUpdate, classroomToUpdate);
    }

    /** 获取待压缩的在线课程记录（status=0，tableName=zp_online_classroom） */
    private List<XhyCompressUrl> getPendingCompressList(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ValidateException("请选择要压缩的记录！");
        }
        // 仅查询 status=0（待压缩）的记录
        ZPExample example = new ZPExample(XhyCompressUrl.class);
        example.and().andIn("id", ids).andEqualTo("status", 0);
        List<XhyCompressUrl> list = compressUrlMapper.selectByExample(example);
        if (list == null || list.isEmpty()) {
            throw new ValidateException("没有可压缩的记录，仅待压缩（status=0）状态可开始压缩！");
        }
        // 过滤出在线课程类型
        return list.stream().filter(c -> "zp_online_classroom".equals(c.getTableName())).collect(Collectors.toList());
    }

    /** 批量查询课程，返回 id -> 课程 映射 */
    private Map<Long, ZpOnlineClassroom> getClassroomMap(List<XhyCompressUrl> zpList) {
        // 提取压缩记录关联的 tableId（课程 id）
        List<Long> tableIds = zpList.stream().map(XhyCompressUrl::getTableId).distinct().collect(Collectors.toList());
        // 批量查询未删除的课程
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        example.and().andIn("id", tableIds).andEqualTo("deleted", false);
        List<ZpOnlineClassroom> classrooms = onlineClassroomMapper.selectByExample(example);
        return classrooms.stream().collect(Collectors.toMap(ZpOnlineClassroom::getId, c -> c));
    }

    /** 提交转码任务并收集待更新数据 */
    private void submitTranscodeAndCollectUpdates(List<XhyCompressUrl> zpList, Map<Long, ZpOnlineClassroom> classroomMap,
                                                  List<XhyCompressUrl> toUpdate, List<ZpOnlineClassroom> classroomToUpdate) {
        for (XhyCompressUrl compressUrl : zpList) {
            ZpOnlineClassroom onlineClassroom = classroomMap.get(compressUrl.getTableId());
            if (onlineClassroom == null) {
                throw new ValidateException("课程不存在，id={}", compressUrl.getTableId());
            }
            // 校验视频链接未变更
            if (!compressUrl.getSourceUrl().equals(onlineClassroom.getVideoUrl())) {
                throw new ValidateException("课程链接已经发生变化，id={}", compressUrl.getTableId());
            }
            // 从 sourceUrl 解析 COS 对象 key
            String key = COSClientUtils.getKey(compressUrl.getSourceUrl());
            try {
                // 提交转码任务，获取 jobId
                String jobId = cosClientUtils.transcodeUrl(key);
                XhyCompressUrl updateCompress = new XhyCompressUrl();
                updateCompress.setId(compressUrl.getId());
                updateCompress.setJobId(jobId);
                updateCompress.setStatus(1);
                toUpdate.add(updateCompress);

                // 获取文件大小并收集待更新的课程：传完整 URL，该方法以 /shy/ 判断是否本桶资源，传解析后的 key 会被判为外部资源返回 -1
                onlineClassroom.setVideoSize(cosClientUtils.getCosObjectContentLength(compressUrl.getSourceUrl()));
                classroomToUpdate.add(onlineClassroom);
            } catch (CosServiceException e) {
                logger.error("压缩任务提交失败 id={}", compressUrl.getId(), e);
                throw new ValidateException("压缩任务提交失败，id:{}, msg:{}", compressUrl.getId(), e.getErrorMessage());
            }
        }
    }

    /** 批量更新压缩记录和课程文件大小 */
    private void batchUpdateCompressResult(List<XhyCompressUrl> toUpdate, List<ZpOnlineClassroom> classroomToUpdate) {
        // 批量更新压缩记录状态为压缩中（status=1）
        if (!toUpdate.isEmpty()) {
            compressUrlMapper.batchUpdateSelective(toUpdate);
        }
        if (!classroomToUpdate.isEmpty()) {
            // 仅提取 id、videoSize 用于更新，避免覆盖其他字段
            List<ZpOnlineClassroom> classroomUpdates = classroomToUpdate.stream()
                    .map(c -> {
                        ZpOnlineClassroom item = new ZpOnlineClassroom();
                        item.setId(c.getId());
                        item.setVideoSize(c.getVideoSize());
                        return item;
                    })
                    .collect(Collectors.toList());
            onlineClassroomMapper.batchUpdateSelective(classroomUpdates);
        }
    }

    @Override
    public void modifySourceUrl(Integer id) {
        XhyCompressUrl compressUrl = compressUrlMapper.selectByPrimaryKey(id);
        if (compressUrl == null) {
            throw new ValidateException("参数错误！");
        }
        if (compressUrl.getStatus() != 2) {
            throw new ValidateException("状态不对！");
        }
        if ("zp_online_classroom".equals(compressUrl.getTableName())) {
            ZpOnlineClassroom onlineClassroom = onlineClassroomMapper.selectByPrimaryKey(compressUrl.getTableId());
            if (onlineClassroom == null || onlineClassroom.getDeleted()) {
                throw new ValidateException("课程不存在！");
            }
            if (!compressUrl.getSourceUrl().equals(onlineClassroom.getVideoUrl())) {
                throw new ValidateException("课程链接已经发生变化！");
            }
            if (CommonUtil.isNotBlank(compressUrl.getNewUrl())) {
                ZpOnlineClassroom updateItem = new ZpOnlineClassroom();
                updateItem.setId(onlineClassroom.getId());
                updateItem.setVideoUrl(compressUrl.getNewUrl());
                onlineClassroomMapper.updateByPrimaryKeySelective(updateItem);

                //更新压缩记录的状态
                compressUrl.setStatus(3);
                compressUrl.setUpdateTime(new Date());
                compressUrlMapper.updateByPrimaryKeySelective(compressUrl);
            }
        }
    }

    @Override
    public void deleteCompress(Integer id) {
        XhyCompressUrl compressUrl = compressUrlMapper.selectByPrimaryKey(id);
        if (compressUrl == null) {
            throw new ValidateException("参数错误！");
        }
        if (compressUrl.getStatus() != 3) {
            throw new ValidateException("状态不对！");
        }
        if (CommonUtil.isNotBlank(compressUrl.getSourceUrl())) {
            cosClientUtils.logicDeleteFile(compressUrl.getSourceUrl());

            //更新压缩记录的状态
            compressUrl.setStatus(4);
            compressUrl.setUpdateTime(new Date());
            compressUrlMapper.updateByPrimaryKeySelective(compressUrl);
        }
    }

    @Override
    public XhyCompressUrl findByJobId(String jobId) {
        ZPExample example = new ZPExample(XhyCompressUrl.class);
        example.and().andEqualTo("jobId", jobId);
        return compressUrlMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void update(XhyCompressUrl compressUrl) {
        compressUrlMapper.updateByPrimaryKeySelective(compressUrl);
    }
}
