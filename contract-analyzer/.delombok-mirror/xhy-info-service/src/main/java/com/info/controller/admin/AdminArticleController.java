package com.info.controller.admin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyArticlePublishRecordBo;
import com.info.entity.dto.ArticleUpdateDto;
import com.info.service.*;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.AuthContext;
import com.shy.common.dto.ArticleSearchDto;
import com.shy.common.dto.WxArticleInfoDto;
import com.shy.common.dto.WxSendSubDto;
import com.shy.common.dto.export.ArticleExportDto;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.enums.Constants;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/${application.prefix}/article")
@Tag(name= "文章api")
public class AdminArticleController {

    @Resource
    private ArticleService articleService;
    @Resource
    private ArticlePublishRecordService publishRecordService;
    @Resource
    private WxMpNewsService wxMpNewsService;
    @Resource
    private WxMaterialService wxMaterialService;
    @Resource
    private ExportTaskService exportTaskService;

    @PostMapping("/list")
    @Operation(summary = "获取文章列表")
    public Object getList(@RequestShId Integer shId, @RequestBody ArticleSearchDto articleSearchDto) {
        // 租户取登录态，覆盖请求体里的 shId；查询 SQL 已按 sh_id 过滤
        articleSearchDto.setShId(shId);
        Map<String, Object> map = articleService.getListByTitle(articleSearchDto);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/getDistinctList")
    @Operation(summary="获取不重复的文章")
    public Object getDistinctList(@RequestShId Integer shId, String title, Integer publishStatus,
                                  Integer branchId,
                                  @RequestParam(defaultValue = "1") Integer page) {
        return ResponseUtil.ok(articleService.getDistinctListByTitle(shId, title, page, 10, publishStatus, branchId));
    }

    @GetMapping("/sourceList")
    @Operation(summary = "获取文章来源列表")
    public Object sourceList(String source, @RequestShId Integer shId) {
        return ResponseUtil.ok(articleService.getSourceList(source, shId));
    }

    @Operation(summary="根据文章id查询文章信息")
    @GetMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        return ResponseUtil.ok(articleService.getDetail(shId, id, true, true, true, true));
    }

    /**
     * @param shId
     * @return
     * @desc 删除
     */
    @PostMapping("/{id}/delete")
    @AdminOperateLog(AdminOperateEnum.DELETE_NEWS)
    public Object delete(@PathVariable Integer id) {
        // 租户取登录态，不信前端传参；删除 SQL 已带 sh_id 条件
        int result = articleService.delete(AuthContext.current().requireShId(), id);
        return ResponseUtil.ok(result);
    }

    @Operation(summary="新闻动态批量删除")
    @PostMapping("batchDelete")
    public Object batchDelete(@RequestShId Integer shId, @RequestBody ArticleUpdateDto articleUpdateDto) {
        // 租户取登录态，覆盖请求体里的 shId；批量删除 SQL 已按 sh_id 过滤
        articleUpdateDto.setShId(shId);
        List<Integer> ids = articleUpdateDto.getArticleIds();
        Integer isReference = articleUpdateDto.getIsReference();
        Integer categorySn = articleUpdateDto.getCategorySn();
        if (isReference == 1 && categorySn == null) {
            return ResponseUtil.fail(456, "请先选择左上方栏目！");
        }
        articleService.batchDelete(shId, ids);
        return ResponseUtil.ok();
    }

    @Operation(summary = "新闻批量修改标题配图")
    @PostMapping("batchModifyThumbImg")
    public Object batchModifyThumbImg(@RequestShId Integer shId, @RequestBody ArticleUpdateDto articleUpdateDto) {
        // 租户取登录态，覆盖请求体里的 shId
        articleUpdateDto.setShId(shId);
        if (CollUtil.isEmpty(articleUpdateDto.getArticleIds())) {
            return ResponseUtil.fail(456, "请先选择需要修改的文章！");
        }
        articleService.batchModifyThumbImg(articleUpdateDto);
        return ResponseUtil.ok();
    }


    /**
     * @desc 编辑
     */
    @PostMapping("/update")
    @AdminOperateLog(AdminOperateEnum.EDIT_NEWS)
    public Object update(@RequestShId Integer shId, @RequestBody XhyArticleBo articleBo, HttpServletRequest request) {
        // 租户取登录态，覆盖请求体里的 shId；服务层会再校验文章归属
        articleBo.setShId(shId);
        if (articleBo.getShId() == null || articleBo.getId() == null) {
            return ResponseUtil.badArgument();
        }

        if(CollUtil.isEmpty(articleBo.getCategoryIds())){
            return ResponseUtil.fail(456, "请先选择栏目！");
        }

        articleService.update(articleBo, request, false);
        return ResponseUtil.ok();
    }

    /**
     * @desc 上下线
     */
    @PostMapping("/online")
    public Object online(@RequestShId Integer shId, @RequestParam Integer id, Integer online) {
        int num = articleService.online(shId, id, online);
        return ResponseUtil.ok(num);
    }

    @Operation(summary="新闻动态批量上下线")
    @PostMapping("/batchOnline")
    public Object batchOnline(@RequestShId Integer shId, @RequestBody ArticleUpdateDto articleUpdateDto) {
        // 租户取登录态，覆盖请求体里的 shId；服务层会校验所有文章归属
        articleUpdateDto.setShId(shId);
        List<Integer> ids = articleUpdateDto.getArticleIds();
        Integer online = articleUpdateDto.getOnline();
        articleService.batchOnline(ids, online, articleUpdateDto.getShId());
        return ResponseUtil.ok();
    }

    @PostMapping("/{id}/onTop")
    public Object top(@RequestShId Integer shId, @PathVariable Integer id, @RequestParam Integer top) {
        int num = articleService.setIsTop(shId, top, id);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/add")
    @AdminOperateLog(AdminOperateEnum.PUBLISH_NEWS)
    @Idempotent
    public Object add(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) XhyArticleBo article, HttpServletRequest request) {
        // 租户取登录态，覆盖请求体里的 shId
        article.setShId(shId);
        int articleId = articleService.add(article, request, false);
        return ResponseUtil.ok(articleId);
    }

    /**
     * 修改发布终端
     */
    @PostMapping("updatePublishTerm")
    public Object updatePublishTerm(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer visible) {
        int result = articleService.updatePublishTerm(shId, id, visible);
        return ResponseUtil.ok(result);
    }

    /**
     * 修改文章外链
     */
    @PostMapping("updateOuterLink")
    public Object updateOuterLink(@RequestShId Integer shId, Integer id, String remoteUrl) {
        int num = articleService.updateOuterLink(shId, id, remoteUrl);
        return ResponseUtil.ok("更新成功条数", num);
    }


    @PostMapping("updateCategorySn")
    public Object updateCategorySn(@RequestShId Integer shId, @RequestParam List<Integer> articleIds, @RequestParam(defaultValue = "") List<Integer> categoryIds) {
        articleService.updateCategorySn(shId, articleIds, categoryIds);
        return ResponseUtil.ok();
    }

    @GetMapping("recentNews")
    public Object recentNews(@RequestShId Integer shId, String title, Integer otherShId, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseUtil.ok(articleService.getRecentNews(shId, title, otherShId, page, size));
    }

    @PostMapping("copyNews")
    public Object copyNews(@RequestShId Integer shId, @RequestParam Integer articleId, @RequestParam List<Integer> categoryIds,
                           @RequestParam(defaultValue = "1") Integer publishStatus) {
        articleService.copyNews(shId, articleId, categoryIds, publishStatus);
        return ResponseUtil.ok();
    }

    @PostMapping("sendWxSub")
    @Operation(summary = "同步或预览文章到公众号")
    @AdminOperateLog(AdminOperateEnum.MP_SYNC)
    public Object sendPreview(@RequestShId Integer shId, @RequestBody @Validated WxSendSubDto wxSendSubDto) {
        // 租户取登录态，覆盖请求体里的 shId
        wxSendSubDto.setShId(shId);
        if (wxSendSubDto.getPreview() == 1 && StringUtils.isBlank(wxSendSubDto.getOpenId())) {
            return ResponseUtil.badArgumentValue();
        }
        List<WxArticleInfoDto> articleInfoList = wxSendSubDto.getArticleInfoList();
        if (CollUtil.isEmpty(articleInfoList)) {
            return ResponseUtil.fail(456, "请选择需要同步的文章！");
        }

        int syncId = wxMpNewsService.insertSyncRecord(wxSendSubDto);

        if (wxSendSubDto.getSendTime() != null && wxSendSubDto.getSendTime().before(DateUtil.offsetMinute(new Date(), 5))) {
            return ResponseUtil.fail(456, "定时发送时间必须在5分钟后！");
        }
        //定时发送，直接返回
        if (wxSendSubDto.getSendTime() != null) {
            List<Integer> articleIds = articleInfoList.stream().map(WxArticleInfoDto::getArticleId).distinct().collect(Collectors.toList());
            articleService.checkSyncArticle(shId, articleIds);
            return ResponseUtil.ok();
        }

        wxMaterialService.sendWxMpNews(wxSendSubDto.getShId(), wxSendSubDto.getAppId(), articleInfoList,
                wxSendSubDto.getOpenId(), wxSendSubDto.getArticleType(), wxSendSubDto.getPreview(), wxSendSubDto.getSaveMt(),
                wxSendSubDto.getMpThumb(), syncId, wxSendSubDto.getPicCrop11(), wxSendSubDto.getPicCrop2351());

        return ResponseUtil.ok();
    }

    /**
     * 检验待上传的图文是否合法 以及是否含有视频
     *
     * @param articleId 文章id
     * @return
     */
    @GetMapping("checkSyncArticle")
    public Object checkSyncArticle(@RequestShId Integer shId, @RequestParam List<Integer> articleId) {
        List<Integer> idx = articleService.checkSyncArticle(shId, articleId);
        return ResponseUtil.ok(idx);
    }

    @GetMapping("mpNewsSyncRecords")
    public Object mpNewsSyncRecords(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseUtil.ok(wxMpNewsService.getMpNewsSyncRecords(shId, page, size));
    }

    @PostMapping("syncCancel")
    public Object syncCancel(@RequestShId Integer shId, @RequestParam Integer id) {
        wxMpNewsService.syncCancel(shId, id);
        return ResponseUtil.ok();
    }

    /**
     * 仅限dep环境开放
     */
    @PostMapping("/clearArticlesImg")
    public Object clearArticlesImg(@RequestShId Integer shId, @RequestParam Integer[] articleIds,
                                   @RequestParam(required = false, defaultValue = "0") Integer delCos) {
        if (Constants.isProd()) {
            return ResponseUtil.ok();
        }
        List<Integer> idLit = Arrays.asList(articleIds);
        int articleCount = articleService.clearArticlesImg(shId, idLit);
        Map<String, Object> map = new HashMap<>(4);
        map.put("status", 1);
        //文章的受影响数量
        map.put("articleCount", articleCount);
        //COS的影响数量
        map.put("cosCount", 0);
        return ResponseUtil.ok(map);
    }


    @GetMapping("getListByIds")
    public Object getListByIds(@RequestShId Integer shId, @RequestParam List<Integer> ids) {
        if (ids.isEmpty()) {
            return ResponseUtil.ok();
        }
        return ResponseUtil.ok(articleService.getHomeItemList(shId, ids));
    }

    @GetMapping("getArticleRecordList")
    @Operation(summary = "获取文章发布记录列表",parameters = {
            @Parameter(name = "year", description = "按年筛选"),
            @Parameter(name = "month", description = "按月筛选，年也需要传"),
            @Parameter(name = "title", description = "按文章标题筛选")
    })
    public Object getArticleRecordList(@RequestShId Integer shId,
                                       @RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) Date startTime,
                                        @RequestParam(required = false) Date endTime,
                                       Integer year, Integer month, String title) {
        return ResponseUtil.ok(publishRecordService.getList(shId, page, size, year, month, title, startTime, endTime));
    }

    @PostMapping("addArticleRecord")
    @Operation(summary = "添加文章发布记录")
    public Object addArticleRecord(@RequestShId Integer shId, @RequestBody XhyArticlePublishRecordBo record) {
        // 租户取登录态，覆盖请求体里的 shId
        record.setShId(shId);
        publishRecordService.addOrUpdatePublishRecord(record);
        return ResponseUtil.ok();
    }

    @GetMapping("exportArticleRecord")
    @Operation(summary = "导出文章发布记录",parameters = {
            @Parameter(name = "year", description = "按年筛选"),
            @Parameter(name = "month", description = "按月筛选，年也需要传"),
            @Parameter(name = "title", description = "按文章标题筛选")
    })
    public Object exportArticleRecord(@RequestShId Integer shId,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "9999") Integer size,
                                       @RequestParam(required = false) Date startTime,
                                       @RequestParam(required = false) Date endTime,
                                      Integer year, Integer month, String title) {
        String fileName = publishRecordService.export(shId, page, size, year, month, title, startTime, endTime);
        return ResponseUtil.ok(fileName);
    }

    @GetMapping("exportArticles")
    @Operation(summary = "导出文章")
    public Object exportArticles(@RequestShId Integer shId, @Validated ArticleExportDto articleExportDto, HttpServletRequest request) {
        // 租户取登录态，覆盖请求体里的 shId
        articleExportDto.setShId(shId);
        exportTaskService.addTask(articleExportDto.getShId(), JsonUtils.objectToJson(articleExportDto), articleExportDto.getExportTitle(),
                TaskTypeEnum.ARTICLE_EXPORT, request);
        return ResponseUtil.ok();
    }
}
