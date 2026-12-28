package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.DeptStat;
import com.example.demo.dto.StatOverview;
import com.example.demo.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据统计控制层。
 *
 * 只提供两个只读 GET 接口；鉴权由 A 的拦截器统一处理。
 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    /** 人员/工资总览。 */
    @GetMapping("/overview")
    public Result<StatOverview> overview() {
        return Result.success(statService.getOverview());
    }

    /** 各部门人数和工资统计，包含没有员工的部门。 */
    @GetMapping("/dept")
    public Result<List<DeptStat>> deptStats() {
        return Result.success(statService.listDeptStats());
    }
}
