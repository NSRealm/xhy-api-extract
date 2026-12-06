package com.shy.superAdmin.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.exception.NoAuthorityException;
import com.shy.db.dao.XhyExceptionLogMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyExceptionLog;
import com.shy.db.service.AdminService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.XhyExceptionLogService;
import com.shy.db.vo.ExceptionLogListVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 超管：异常日志查询（只读）
 * <p>
 * 数据源为平台级基础设施表 xhy_exception_log（各端异常上报汇聚，非按协会隔离的业务表）。
 * 鉴权、分页、时间窗护栏与协会名回填都在这里，Controller 只做参数透传与响应包装。
 * 与同包 SuperChamberService、SupportWorkbenchService 一致，采用具体类而非 interface/impl 拆分。
 */
@Service
public class SuperExceptionLogService {

    /**
     * 未传时间条件时默认查询的天数。
     * 取 7 天是为了让查询稳定走 idx_create 的范围扫描，而不是退化成全索引扫描
     */
    private static final int DEFAULT_RANGE_DAYS = 7;

    /**
     * 查询时间跨度上限（天）。异常日志表单行约 18KB 且无归档清理，
     * 放开到月级会把 count 与列表的扫描行数放大一个量级
     */
    private static final int MAX_RANGE_DAYS = 31;

    /**
     * 单页条数上限。单行约 18KB，放开条数会让单页响应与序列化开销成倍放大
     */
    private static final int MAX_LIMIT = 100;

    private static final long DAY_MILLIS = 24L * 60 * 60 * 1000;

    @Autowired
    private XhyExceptionLogMapper exceptionLogMapper;

    @Autowired
    private ChamberService chamberService;

    @Autowired
    private XhyExceptionLogService xhyExceptionLogService;

    @Autowired
    private AdminService adminService;

    /**
     * 异常日志分页列表（仅超管/技术支持可查）
     * <p>
     * 时间窗由本方法收敛：两端都不传时默认查最近 DEFAULT_RANGE_DAYS 天；跨度超过 MAX_RANGE_DAYS 天直接拒绝。
     * 原因：该表无归档清理机制且单行约 18KB，放开窗口会让「反向扫 idx_create 再过滤」退化为整条索引扫描。
     *
     * @param operatorUserId 当前登录人，仅用于鉴权（不是被查日志的归属用户）
     * @param startTime      创建时间起，可选
     * @param endTime        创建时间止，可选
     * @param exceptionType  异常类型，可选（精确匹配）
     * @param shId           协会ID，可选
     * @param userId         被查日志的归属用户ID，可选
     * @param traceId        异常日志id（即 traceId），可选
     * @param page           页码
     * @param limit          每页条数，上限 100
     * @return 含 total（总条数）与 list（列表 VO）的 Map
     */
    public Map<String, Object> pageList(Long operatorUserId, Date startTime, Date endTime, String exceptionType,
                                        Integer shId, Long userId, Long traceId, Integer page, Integer limit) {
        checkSuperAdmin(operatorUserId);
        int safePage = page == null || page < 1 ? 1 : page;
        int safeLimit = limit == null || limit < 1 ? 20 : Math.min(limit, MAX_LIMIT);
        Date[] range = resolveTimeRange(startTime, endTime);

        // PageHelper 必须紧邻 Mapper 调用：中间不要再插其它查询，否则分页会被带偏
        PageHelper.startPage(safePage, safeLimit);
        List<ExceptionLogListVo> list = exceptionLogMapper.selectListByQuery(
                range[0], range[1], exceptionType, shId, userId, traceId);
        long count = PageInfo.of(list).getTotal();

        fillChamberName(list);

        Map<String, Object> result = new HashMap<>(2);
        // 与同模块 SuperChamberService / SuperAdminController 的列表返回结构保持一致：{ total, list }
        // 字段名必须叫 total：xhy-common 的 CustomLongSerializer 把 Long 一律序列化成字符串（避免 17 位雪花 id 在 JS 丢精度），
        // 只有当前字段名是 total 时才走默认的数字序列化 —— 改名会让分页拿到的 total 变成字符串
        result.put("total", count);
        result.put("list", list);
        return result;
    }

    /**
     * 按 traceId 查单条异常日志（仅超管/技术支持可查）
     *
     * @param operatorUserId 当前登录人，仅用于鉴权
     * @param id             异常日志id（即 traceId）
     * @return 完整异常日志（含 message 全文与请求参数/客户端参数，列表只有摘要）
     */
    public XhyExceptionLog detail(Long operatorUserId, Long id) {
        checkSuperAdmin(operatorUserId);
        XhyExceptionLog exceptionLog = xhyExceptionLogService.getById(id);
        if (exceptionLog == null) {
            // 沿用原 Controller 的 445「未找到异常日志！」（errno 不变）。
            // 差别：走全局异常处理后，errmsg 会按项目统一格式追加「【traceId:xxx】」，该次失败也会记一条异常日志
            throw new ValidateException(445, "未找到异常日志！");
        }
        return exceptionLog;
    }

    /**
     * 超管校验：异常日志是全平台数据，只有超管（含技术支持）能查。
     * <p>
     * 无权限统一抛 NoAuthorityException —— GlobeExceptionHandler 会把它转成 ResponseUtil.noResource()
     * （errno 426「无访问权限！」，与原先 Controller 里直接 return noResource() 的响应逐字节一致）；
     * 差别只在：无权限现在会经全局异常处理记一条异常日志 —— 业务失败走异常通道是本项目既有约定。
     * 鉴权属业务规则，放 Service 层，Controller 只做参数透传与响应包装。
     *
     * @param operatorUserId 当前登录人；形参特意不叫 userId —— pageList/detail 里也有个 userId，
     *                       含义是「被查日志的归属用户」，两者传反照样能编译，名字必须区分开
     */
    private void checkSuperAdmin(Long operatorUserId) {
        XhyAdmin admin = adminService.getByUserId(operatorUserId);
        if (admin == null || admin.getIsAdmin() == null || !AdminTypeEnum.isSuper(admin.getIsAdmin())) {
            throw new NoAuthorityException();
        }
    }

    /**
     * 归一化查询时间窗：
     * 两端都没传 → 默认最近 DEFAULT_RANGE_DAYS 天；只传一端 → 另一端补当前时间或往前推默认天数；
     * 起止颠倒或跨度超过 MAX_RANGE_DAYS 直接拒绝，避免前端放开时间窗把大表扫穿。
     */
    private Date[] resolveTimeRange(Date startTime, Date endTime) {
        Date now = new Date();
        Date start = startTime;
        Date end = endTime;
        if (start == null && end == null) {
            end = now;
            start = new Date(now.getTime() - DEFAULT_RANGE_DAYS * DAY_MILLIS);
        } else if (start == null) {
            start = new Date(end.getTime() - DEFAULT_RANGE_DAYS * DAY_MILLIS);
        } else if (end == null) {
            end = now;
        }
        if (start.after(end)) {
            throw new ValidateException("查询开始时间不能晚于结束时间");
        }
        if (end.getTime() - start.getTime() > MAX_RANGE_DAYS * DAY_MILLIS) {
            throw new ValidateException("查询时间跨度不能超过 " + MAX_RANGE_DAYS + " 天");
        }
        return new Date[]{start, end};
    }

    /**
     * 批量回填协会名称：单页最多 100 行，去重后一次 IN 查询即可（远小于 IN 上限，无需 BatchExecutor）。
     * 异常日志的 sh_id 允许为空（客户端上报可能没有协会上下文）；关联不到协会名时置空串，前端只展示 sh_id。
     */
    private void fillChamberName(List<ExceptionLogListVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Integer> shIds = new ArrayList<>();
        for (ExceptionLogListVo vo : list) {
            if (vo.getShId() != null && !shIds.contains(vo.getShId())) {
                shIds.add(vo.getShId());
            }
        }
        // getNameByIds 内部是 IN 查询，空集合会拼出非法 SQL，这里必须先挡掉
        if (shIds.isEmpty()) {
            return;
        }
        Map<Integer, TkChamber> chamberMap = chamberService.getNameByIds(shIds);
        for (ExceptionLogListVo vo : list) {
            if (vo.getShId() == null) {
                continue;
            }
            TkChamber chamber = chamberMap.get(vo.getShId());
            vo.setShName(chamber == null || chamber.getName() == null ? "" : chamber.getName());
        }
    }
}
