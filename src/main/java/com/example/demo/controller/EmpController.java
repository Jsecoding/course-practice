package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.BatchDeleteRequest;
import com.example.demo.dto.EmpOption;
import com.example.demo.dto.EmpQuery;
import com.example.demo.dto.EmpSaveRequest;
import com.example.demo.dto.PageResult;
import com.example.demo.entity.Emp;
import com.example.demo.service.EmpService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 员工管理控制层。
 *
 * 只负责接收参数、触发校验、调用 Service 并包装统一响应；鉴权由 A 的拦截器统一处理。
 */
@RestController
@RequestMapping("/api/emp")
public class EmpController {

    private final EmpService empService;

    public EmpController(EmpService empService) {
        this.empService = empService;
    }

    /** 分页与多条件查询。 */
    @PostMapping("/page")
    public Result<PageResult<Emp>> page(@RequestBody(required = false) EmpQuery query) {
        PageResult<Emp> page = empService.page(query);
        Result<PageResult<Emp>> result = Result.success(page);
        result.setCount(page.getTotal());
        return result;
    }

    /** 员工下拉选项。 */
    @GetMapping("/options")
    public Result<List<EmpOption>> options() {
        return Result.success(empService.options());
    }

    /** 员工详情。 */
    @GetMapping("/{empno}")
    public Result<Emp> detail(@PathVariable("empno") Integer empno) {
        return Result.success(empService.detail(empno));
    }

    /** 新增员工。 */
    @PostMapping("/add")
    public Result<Emp> add(@Valid @RequestBody EmpSaveRequest request) {
        return Result.success("新增成功", empService.add(request));
    }

    /** 修改员工。 */
    @PostMapping("/update")
    public Result<Void> update(@Valid @RequestBody EmpSaveRequest request) {
        empService.update(request);
        return Result.success("修改成功", null);
    }

    /** 删除员工。 */
    @PostMapping("/delete/{empno}")
    public Result<Void> delete(@PathVariable("empno") Integer empno) {
        empService.delete(empno);
        return Result.success("删除成功", null);
    }

    /** 批量删除员工，任意一条失败则整批失败。 */
    @PostMapping("/batchDelete")
    public Result<Void> batchDelete(@RequestBody BatchDeleteRequest request) {
        empService.batchDelete(request);
        return Result.success("批量删除成功", null);
    }
}
