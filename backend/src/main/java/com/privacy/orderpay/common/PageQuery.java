package com.privacy.orderpay.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/** 统一约束分页和搜索输入。仅由各查询服务决定允许检索的字段。 */
public record PageQuery(Integer page, Integer size, String q, String status) {
    public PageQuery {
        page = page == null ? 1 : page;
        size = size == null ? 10 : size;
        q = q == null ? "" : q.strip();
        status = status == null ? "" : status.strip();
    }

    private void validate() {
        if (page < 1 || size < 1 || size > 100 || q.length() > 64 || status.length() > 32) {
            throw new BusinessException("请检查页码、每页条数（1 至 100）和搜索条件");
        }
    }

    public record Result<T>(List<T> records, long total, long page, long size) {}

    public <T> Result<T> fetch(BaseMapper<T> mapper, LambdaQueryWrapper<T> filter) {
        validate();
        Page<T> result = mapper.selectPage(new Page<>(page, size), filter);
        return new Result<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
}
