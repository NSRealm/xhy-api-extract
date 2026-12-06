package com.shy.db.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

public class MmsRouteListVo {
    private Integer shId;
    @NotNull(message = "mms路由列表不能为空！")
    private List<MmsRouteDto> mmsRouteList;

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMmsRouteList(final List<MmsRouteDto> mmsRouteList) {
        this.mmsRouteList = mmsRouteList;
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<MmsRouteDto> getMmsRouteList() {
        return this.mmsRouteList;
    }
}
