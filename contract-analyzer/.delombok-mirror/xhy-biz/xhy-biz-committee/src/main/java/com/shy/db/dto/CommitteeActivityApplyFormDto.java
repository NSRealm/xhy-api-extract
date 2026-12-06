package com.shy.db.dto;

import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 专委会活动-申请表单回填 DTO（设计说明书**附录 B** 的 7 个约定字段）。
 * <p>
 * 字段名与 {@code XhyCommitteeActivity} 的 7 个业务列**同名**：复用
 * {@link BizFormDtoToFieldAnswer#fillPropertyValues()} 填好后，由 Spring {@code BeanUtils.copyProperties} 直拷到实体。
 * <p>
 * <b>为什么用 DTO，而不是让 {@code XhyCommitteeActivity} 直接实现 {@link BizFormDtoToFieldAnswer}</b>：
 * 该接口要求实现方挂一个 {@code formAnswers}（表单答案）字段，而它只是"回填过程的输入"，不是业务列 ——
 * {@code xhy/AGENTS.md} 红线规定"**实体只存 DB 字段**"，故用本 DTO 承载回填过程，实体保持干净。
 * （参考既有做法：{@code com.shy.common.dto.bizForm.MemberFormDto} 同样是 {@code @Data} +
 * {@code @Ignore formAnswers}，不手写 getter，lombok 生成的 {@code getFormAnswers()} 即满足接口。）
 * <p>
 * <b>为什么 {@code plannedScale} 故意声明成 {@code String}</b>：{@code fillPropertyValues()} 对**普通（未标
 * {@code @BizField}）字段**走的是 {@code e.set(this, answer)} —— 把 String 答案塞进 Integer 字段会抛
 * {@code IllegalArgumentException}，被该方法内部的 try/catch 吃掉 → **字段静默为空、只留一行 error 日志**；
 * 只有标了 {@code @BizField} 才会走"bizValue 数字解析"分支。而我们的字段不属于任何
 * {@code BizField.BizType}（那是会员/单位等通用字段用的），所以这里用 String 把答案原样收下来，
 * 再由业务侧 {@code CommitteeActivityFieldMapping#parseScale} 显式转 Integer（非法值 warn + 落 null，
 * 与原实现口径一致）。
 */
public class CommitteeActivityApplyFormDto implements BizFormDtoToFieldAnswer, Serializable {
    /**
     * 活动主题（← 约定字段 caTitle，必填）
     */
    private String title;
    /**
     * 活动类型名称（← caActivityType，必填）：取答案的 answer（如"培训"），**不是** bizValue（如 2）
     */
    private String activityTypeName;
    /**
     * 开始时间（← caStartTime，必填）：日期字段由 fillPropertyValues 走 DateUtils.parseDate 解析
     */
    private Date startTime;
    /**
     * 结束时间（← caEndTime，必填）
     */
    private Date endTime;
    /**
     * 活动地点（← caAddress，选填）
     */
    private String address;
    /**
     * 预计规模（人）（← caPlannedScale，选填）：**故意用 String**，原因见类注释
     */
    private String plannedScale;
    /**
     * 负责人（← caLeaderName，选填；为空时业务侧取发起人姓名）
     */
    private String leaderName;
    /**
     * 翻译后的表单答案（入参，字段名已从 caXxx 翻成上面的 DTO 字段名）。
     * {@code @Ignore} 让它不参与 fillPropertyValues 的字段遍历；lombok 生成的 getter 即接口要求的 {@code getFormAnswers()}。
     */
    @Ignore
    private List<FormFieldBo> formAnswers;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityApplyFormDto() {
    }

    /**
     * 活动主题（← 约定字段 caTitle，必填）
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 活动类型名称（← caActivityType，必填）：取答案的 answer（如"培训"），**不是** bizValue（如 2）
     */
    public String getActivityTypeName() {
        return this.activityTypeName;
    }

    /**
     * 开始时间（← caStartTime，必填）：日期字段由 fillPropertyValues 走 DateUtils.parseDate 解析
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 结束时间（← caEndTime，必填）
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 活动地点（← caAddress，选填）
     */
    public String getAddress() {
        return this.address;
    }

    /**
     * 预计规模（人）（← caPlannedScale，选填）：**故意用 String**，原因见类注释
     */
    public String getPlannedScale() {
        return this.plannedScale;
    }

    /**
     * 负责人（← caLeaderName，选填；为空时业务侧取发起人姓名）
     */
    public String getLeaderName() {
        return this.leaderName;
    }

    /**
     * 翻译后的表单答案（入参，字段名已从 caXxx 翻成上面的 DTO 字段名）。
     * {@code @Ignore} 让它不参与 fillPropertyValues 的字段遍历；lombok 生成的 getter 即接口要求的 {@code getFormAnswers()}。
     */
    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    /**
     * 活动主题（← 约定字段 caTitle，必填）
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 活动类型名称（← caActivityType，必填）：取答案的 answer（如"培训"），**不是** bizValue（如 2）
     */
    public void setActivityTypeName(final String activityTypeName) {
        this.activityTypeName = activityTypeName;
    }

    /**
     * 开始时间（← caStartTime，必填）：日期字段由 fillPropertyValues 走 DateUtils.parseDate 解析
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 结束时间（← caEndTime，必填）
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 活动地点（← caAddress，选填）
     */
    public void setAddress(final String address) {
        this.address = address;
    }

    /**
     * 预计规模（人）（← caPlannedScale，选填）：**故意用 String**，原因见类注释
     */
    public void setPlannedScale(final String plannedScale) {
        this.plannedScale = plannedScale;
    }

    /**
     * 负责人（← caLeaderName，选填；为空时业务侧取发起人姓名）
     */
    public void setLeaderName(final String leaderName) {
        this.leaderName = leaderName;
    }

    /**
     * 翻译后的表单答案（入参，字段名已从 caXxx 翻成上面的 DTO 字段名）。
     * {@code @Ignore} 让它不参与 fillPropertyValues 的字段遍历；lombok 生成的 getter 即接口要求的 {@code getFormAnswers()}。
     */
    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityApplyFormDto)) return false;
        final CommitteeActivityApplyFormDto other = (CommitteeActivityApplyFormDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$activityTypeName = this.getActivityTypeName();
        final Object other$activityTypeName = other.getActivityTypeName();
        if (this$activityTypeName == null ? other$activityTypeName != null : !this$activityTypeName.equals(other$activityTypeName)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$plannedScale = this.getPlannedScale();
        final Object other$plannedScale = other.getPlannedScale();
        if (this$plannedScale == null ? other$plannedScale != null : !this$plannedScale.equals(other$plannedScale)) return false;
        final Object this$leaderName = this.getLeaderName();
        final Object other$leaderName = other.getLeaderName();
        if (this$leaderName == null ? other$leaderName != null : !this$leaderName.equals(other$leaderName)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityApplyFormDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $activityTypeName = this.getActivityTypeName();
        result = result * PRIME + ($activityTypeName == null ? 43 : $activityTypeName.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $plannedScale = this.getPlannedScale();
        result = result * PRIME + ($plannedScale == null ? 43 : $plannedScale.hashCode());
        final Object $leaderName = this.getLeaderName();
        result = result * PRIME + ($leaderName == null ? 43 : $leaderName.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityApplyFormDto(title=" + this.getTitle() + ", activityTypeName=" + this.getActivityTypeName() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", address=" + this.getAddress() + ", plannedScale=" + this.getPlannedScale() + ", leaderName=" + this.getLeaderName() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
