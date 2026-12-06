package com.shy.db.dto;

import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.Column;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 技术支持-协会关联关系 dto
 * @author ：ZhaoYuhao
 * @date   ：2025/5/28 11:55
 */
@Schema(description = "技术支持-协会关联关系 dto")
public class TechSupportChamberDto implements Serializable {
    /**
     * 技术支持用户ID，关联xhy_user表
     */
    @Column(name = "user_id")
    @Schema(description = "技术支持用户ID")
    @NotNull(groups = Valid.Create.class, message = "技术支持用户ID不能为空")
    private Long userId;
    /**
     * 技术支持用户名称
     */
    @Column(name = "user_name")
    @Schema(description = "技术支持用户名称")
    @NotNull(groups = Valid.Create.class, message = "技术支持用户名称不能为空")
    private String userName;

    public TechSupportChamberDto() {
    }

    /**
     * 技术支持用户ID，关联xhy_user表
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 技术支持用户名称
     */
    public String getUserName() {
        return this.userName;
    }

    /**
     * 技术支持用户ID，关联xhy_user表
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 技术支持用户名称
     */
    public void setUserName(final String userName) {
        this.userName = userName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TechSupportChamberDto)) return false;
        final TechSupportChamberDto other = (TechSupportChamberDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TechSupportChamberDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TechSupportChamberDto(userId=" + this.getUserId() + ", userName=" + this.getUserName() + ")";
    }
}
