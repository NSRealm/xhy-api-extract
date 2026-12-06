package com.info.entity.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class XhyPage<T> extends Page<T> {

    protected List<T> list;

    protected Integer count;

    public XhyPage() {
    }

    public XhyPage(long current, long size) {
        super(current, size);
    }

    public List<T> getList() {
        return records;
    }

    public Integer getCount() {
        return (int) total;
    }

    @JsonIgnore
    public List<T> getRecords() {
        return records;
    }
}
