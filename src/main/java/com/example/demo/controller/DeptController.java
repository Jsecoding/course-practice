package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.DeptSaveRequest;
import com.example.demo.entity.Dept;
import com.example.demo.service.DeptService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 部门管理控制层。
 *
 * 只负责接收参数、触发校验、调用 Service 并包装统一响应；鉴权由 A 的拦截器统一处理。
 */
@RestController
@RequestMapping("/api/dept")
public class DeptController {

    private final DeptService deptService;

    public DeptController(DeptService deptService) {
        this.deptService = deptService;
    }

    /** 部门列表，带每个部门的员工人数。 */
    @GetMapping("/list")
    public Result<List<Dept>> list() {
        return Result.success(deptService.list());
    }

    /** 新增部门。 */
    @PostMapping("/add")
    public Result<Dept> add(@Valid @RequestBody DeptSaveRequest request) {
        return Result.success("新增成功", deptService.add(request));
    }

    /** 修改部门名称和地址。 */
    @PostMapping("/update")
    public Result<Void> update(@Valid @RequestBody DeptSaveRequest request) {
        deptService.update(request);
        return Result.success("修改成功", null);
    }

    /** 删除部门；部门下有员工时拒绝删除。 */
    @PostMapping("/delete/{deptno}")
    public Result<Void> delete(@PathVariable("deptno") Integer deptno) {
        deptService.delete(deptno);
        return Result.success("删除成功", null);
    }
}
