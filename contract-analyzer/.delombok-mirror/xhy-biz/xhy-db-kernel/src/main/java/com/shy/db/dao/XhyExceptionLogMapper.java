package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyExceptionLog;
import com.shy.db.vo.ExceptionLogListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 异常日志表数据访问层
 */
@Mapper
public interface XhyExceptionLogMapper extends CustomerMapper<XhyExceptionLog> {

    /**
     * 超管「异常日志」列表查询（配合 PageHelper 分页）
     * <p>
     * ① 只查展示必需列，message 取前 500 字符摘要：该列为 longtext（实测均行 11.6KB、最大 45KB），
     * 列表返回全文会把单页响应放大到百 KB 级，完整堆栈由详情接口返回；
     * ② 排序固定 create_time desc, id desc —— InnoDB 二级索引隐含主键，idx_create 可直接反向扫描满足排序，
     * 实测无 filesort；也因此不接受前端传排序字段，避免 ${} 注入面；
     * ③ 异常日志是平台级基础设施表（非按协会隔离的业务表），sh_id 允许为空（客户端上报可能无协会上下文），
     * 因此 sh_id 只作可选过滤条件，不强制加租户条件。
     *
     * @param startTime     创建时间起（Service 已保证非空并收敛跨度）
     * @param endTime       创建时间止
     * @param exceptionType 异常类型，可选（走 idx_exception_type_ref_id 前缀）
     * @param shId          协会ID，可选（走 idx_sh_id）
     * @param userId        用户ID，可选（走 idx_user_id）
     * @param traceId       异常日志id，可选（走主键）
     */
    List<ExceptionLogListVo> selectListByQuery(@Param("startTime") Date startTime,
                                              @Param("endTime") Date endTime,
                                              @Param("exceptionType") String exceptionType,
                                              @Param("shId") Integer shId,
                                              @Param("userId") Long userId,
                                              @Param("traceId") Long traceId);
}
