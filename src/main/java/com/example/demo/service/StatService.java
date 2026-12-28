package com.example.demo.service;

import com.example.demo.dto.DeptStat;
import com.example.demo.dto.StatOverview;
import com.example.demo.mapper.StatMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据统计业务层：只读查询人员总览和部门统计，不修改任何业务数据，也不缓存结果。
 */
@Service
public class StatService {

    private final StatMapper statMapper;

    public StatService(StatMapper statMapper) {
        this.statMapper = statMapper;
    }

    /** 查询人员总览。 */
    public StatOverview getOverview() {
        return statMapper.selectOverview();
    }

    /** 查询各部门人数和工资统计，结果中包含空部门。 */
    public List<DeptStat> listDeptStats() {
        return statMapper.selectDeptStats();
    }
}
