package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * 新增/修改部门请求。
 *
 * deptno 必填且为正整数；修改时按 deptno 定位记录，不修改主键。
 * dname 必填，最多 20 个字符；loc 可空，最多 20 个字符。
 */
public class DeptSaveRequest {

    @NotNull(message = "部门编号不能为空")
    @Positive(message = "部门编号必须为正整数")
    private Integer deptno;

    @NotBlank(message = "部门名称不能为空")
    @Size(max = 20, message = "部门名称最多 20 个字符")
    private String dname;

    @Size(max = 20, message = "部门地址最多 20 个字符")
    private String loc;

    public Integer getDeptno() {
        return deptno;
    }

    public void setDeptno(Integer deptno) {
        this.deptno = deptno;
    }

    public String getDname() {
        return dname;
    }

    public void setDname(String dname) {
        this.dname = dname;
    }

    public String getLoc() {
        return loc;
    }

    public void setLoc(String loc) {
        this.loc = loc;
    }
}
