package com.shy.db.vo;

/**
 * 类型接口的返回对象 。
 * <p>
 * 比服务层模型 {@link ActorTypeVo} 只多 <b>一个纯兼容字段</b> {@code registrationEnable}，
 * 取值 = {@code registrationActive}（当前要不要登记 = 有未软删配置行），**不查库**。
 * <p>
 * 为什么要留这个字段：拆表后「要不要登记」由「有无未软删配置行」表达，后端已不再有任何逻辑读它，
 * 但前端有三处在用它，删掉就会改变行为、还要被迫发版：
 * <ul>
 *   <li>console：登记开关页（渲染开关 + 点击取反后提交）、类型编辑弹窗（表单初始值 + 整表单提交）、
 *       从业列表的 sub-type 判定</li>
 *   <li>mina（小程序）：从业页「是否走登记流程」、从业机构注册页的类型过滤</li>
 *   <li>MMS：从业机构列表与专业机构页的类型过滤</li>
 * </ul>
 * 本字段与旧库 {@code registration_enable} 的值**逐值相等**（迁移时配置行的 {@code deleted}
 * 就是按旧的 {@code registration_enable} 算出来的），所以上述 console 两处"把它当状态用"的地方行为不变；
 * mina / MMS 那两个端侧接口已经服务端过滤成"有配置行"的类型，取到的值恒为 true，
 * 与旧库前端自己按该字段过滤的结果逐个一致 —— 三端前端一行都不用改。
 */
public class ActorTypeResp extends ActorTypeVo {
    /**
     * 兼容字段：当前是否要登记 = {@link #getRegistrationActive()}。
     * <p>
     * <b>不能硬编码 true</b>：console 的 {@code registrationSettings.vue}（开关渲染、点击取反后提交）与
     * {@code practitionerType.vue}（编辑弹窗初始值、整表单提交）把它当**状态**用 —— 恒 true 会让
     * "已关闭登记"的类型显示成开启、保存时又把登记打开，且开关页再也无法把登记开启回来。
     * <p>
     * 只读派生属性：没有 setter、不进库、也不参与 equals/hashCode（由父类的 {@code registrationActive} 承载）；
     * 后端业务逻辑不要读它，判"要不要登记"请用 {@link #getRegistrationActive()}。
     */
    public Boolean getRegistrationEnable() {
        return getRegistrationActive();
    }

    public ActorTypeResp() {
    }

    @Override
    public String toString() {
        return "ActorTypeResp()";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActorTypeResp)) return false;
        final ActorTypeResp other = (ActorTypeResp) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActorTypeResp;
    }

    @Override
    public int hashCode() {
        final int result = super.hashCode();
        return result;
    }
}
