package com.shy.admin.aop;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.AuditOperate;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.AuditSubjectOperateEnum;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.TokenUtils;
import com.shy.db.dao.XhyAuditRecordMapper;
import com.shy.db.dto.AuditDto;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyAuditRecord;
import com.shy.db.service.XhyAuditRecordService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.Objects;

/**
 * 记录审核操作aop
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/20
 */
@Aspect
@Component
public class AuditRecordInterceptor {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuditRecordInterceptor.class);
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private XhyAuditRecordMapper auditRecordMapper;
    @Autowired
    private XhyAuditRecordService xhyAuditRecordService;

    @Pointcut("@annotation(com.shy.common.annotation.AuditOperate)")
    public void pointcut() {
    }

    @Around("pointcut()")
    public Object auditRecord(ProceedingJoinPoint jp) throws Throwable {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null) {
            return jp.proceed();
        }
        // 根据请求中的参数获取发请求用户的信息 拿到提交人信息
        HttpServletRequest request = requestAttributes.getRequest();
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        MethodSignature signature = (MethodSignature) jp.getSignature();
        AuditOperate auditOperate = signature.getMethod().getAnnotation(AuditOperate.class);
        // 获取注解的属性值
        AuditSubjectOperateEnum value = auditOperate.value();
        // 获取方法的参数
        Object[] args = jp.getArgs();
        XhyAuditRecord record;
        if (value.getSubjectType() == 3) {
            // 活动操作
            record = addActivityAuditRecord(principal, value, args);
        } else {
            throw new UnsupportedOperationException();
        }
        //处理业务主体id为空的情况
        if (record != null && record.getSubjectId() == null) {
            //新增文章/活动时没有id，需要后置处理
            //实际业务处理逻辑
            Object result = jp.proceed();
            long subjectId = ((XhyActivity) args[0]).getId().longValue();
            record.setSubjectId(subjectId);
            auditRecordMapper.insertSelective(record);
            return result;
        }
        return jp.proceed();
    }

    /**
     * 添加活动审核记录
     *
     * @param principal 主体
     * @param value     操作值 1 发布 4审核
     * @param args      参数
     */
    private XhyAuditRecord addActivityAuditRecord(XhyPrincipal principal, AuditSubjectOperateEnum value, Object[] args) {
        XhyAuditRecord auditRecord = null;
        if (AuditSubjectOperateEnum.ACTIVITY_ADD.equals(value)) {
            XhyActivity activity = (XhyActivity) args[0];
            boolean needAudit = needAudit(activity, principal);
            //设置活动状态
            activity.setAuditStatus(needAudit ? 0 : 1);
            // 需要审核就添加审核记录
            if (needAudit) {
                //构造审核记录
                auditRecord = buildAuditRecord(activity, principal, value);
            }
        } else if (AuditSubjectOperateEnum.ACTIVITY_UPDATE.equals(value)) {
            XhyActivity activity = (XhyActivity) args[0];
            boolean needAudit = needAudit(activity, principal);
            // 需要审核就添加审核记录
            if (needAudit) {
                //获取已存在的审核记录
                auditRecord = xhyAuditRecordService.getLatestAuditRecord(principal.getShId(), activity.getId().longValue(), value.getSubjectType());
                if (auditRecord != null) {
                    //已存在通过的审核记录 不需要再次审核
                    if (auditRecord.getAuditStatus() == 1) {
                        return null;
                    } else {
                        //其它状态改为待审核
                        auditRecord.setAuditStatus(0);
                        auditRecord.setUpdateTime(new Date());
                        auditRecordMapper.updateByPrimaryKeySelective(auditRecord);
                    }
                }
                //不存在则构造审核记录
                if (auditRecord == null) {
                    auditRecord = buildAuditRecord(activity, principal, value);
                }
                //设置活动状态为需要审核
                activity.setAuditStatus(0);
            }
        } else if (AuditSubjectOperateEnum.ACTIVITY_AUDIT.equals(value)) {
            AuditDto auditDto = (AuditDto) args[0];
            //文章审核 根据是否携带 auditId 审核记录表的 id 来判断从哪个入口审核的
            Long auditId = auditDto.getAuditId();
            auditRecord = auditRecordMapper.selectByPrimaryKey(auditId);
            // 审核记录必须属于当前租户且与请求活动一致，避免仅凭 auditId 越权修改其他协会的审核状态
            if (auditRecord == null || !Objects.equals(auditRecord.getShId(), principal.getShId()) || !Objects.equals(auditRecord.getSubjectId(), auditDto.getActivityId())) {
                throw new ValidateException("活动不存在或无权审核！");
            }
            if (auditRecord.getAuditStatus() != 0) {
                throw new ValidateException("活动已审核！");
            }
            auditRecord.setAuditUser(principal.getUserId());
            auditRecord.setAuditStatus(auditDto.getAuditStatus());
            auditRecord.setRejectReason(auditDto.getRejectReason());
            auditRecord.setUpdateTime(new Date());
            auditRecordMapper.updateByPrimaryKeySelective(auditRecord);
        }
        return auditRecord;
    }

    /**
     * 构造审核记录
     * @return
     */
    private XhyAuditRecord buildAuditRecord(XhyActivity activity, XhyPrincipal principal, AuditSubjectOperateEnum value) {
        Date time = new Date();
        XhyAuditRecord auditRecord = new XhyAuditRecord();
        auditRecord.setShId(activity.getShId());
        auditRecord.setCommitUser(principal.getUserId());
        auditRecord.setAuditStatus(0);
        auditRecord.setId(SequenceUtils.getLongSequence());
        auditRecord.setBranchId(principal.getAdminBranch());
        auditRecord.setSubjectType(value.getSubjectType());
        auditRecord.setOperateType(value.getOperate());
        auditRecord.setTitle(activity.getTitle());
        auditRecord.setCreateTime(time);
        auditRecord.setUpdateTime(time);
        return auditRecord;
    }

    /**
     * 判断是否需要进行审核
     */
    private boolean needAudit(XhyActivity activity, XhyPrincipal principal) {
        if (principal.getAdminBranch() > 0 && !Objects.equals(activity.getBranchId(), principal.getAdminBranch())) {
            throw new ValidateException("无操作权限！");
        }
        //保存操作不进行审核
        if (activity.getPublishStatus() == null || activity.getPublishStatus() == 0) {
            return false;
        }
        // 分会管理员，发布活动需审核
        return principal.getAdminBranch() > 0;
    }
}
