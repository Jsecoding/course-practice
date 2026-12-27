package com.example.demo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 新增/修改员工请求。
 *
 * 按总文档：ename、job、hiredate、deptno 必填；sal、comm 不能为负，最多 5 位整数、2 位小数。
 * sal、comm 是否必填文档没有明确要求，这里不额外加必填约束。
 * empno 在新增时可为空（自动生成），修改时必填（由 Service 校验）。
 */
public class EmpSaveRequest {

    private Integer empno;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 20, message = "姓名最多 20 个字符")
    private String ename;

    @NotBlank(message = "岗位不能为空")
    @Size(max = 20, message = "岗位最多 20 个字符")
    private String job;

    private Integer mgr;

    @NotNull(message = "入职日期不能为空")
    private LocalDate hiredate;

    @DecimalMin(value = "0", message = "工资不能为负")
    @Digits(integer = 5, fraction = 2, message = "工资最多 5 位整数、2 位小数")
    private BigDecimal sal;

    @DecimalMin(value = "0", message = "奖金不能为负")
    @Digits(integer = 5, fraction = 2, message = "奖金最多 5 位整数、2 位小数")
    private BigDecimal comm;

    @NotNull(message = "部门不能为空")
    private Integer deptno;

    public Integer getEmpno() {
        return empno;
    }

    public void setEmpno(Integer empno) {
        this.empno = empno;
    }

    public String getEname() {
        return ename;
    }

    public void setEname(String ename) {
        this.ename = ename;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public Integer getMgr() {
        return mgr;
    }

    public void setMgr(Integer mgr) {
        this.mgr = mgr;
    }

    public LocalDate getHiredate() {
        return hiredate;
    }

    public void setHiredate(LocalDate hiredate) {
        this.hiredate = hiredate;
    }

    public BigDecimal getSal() {
        return sal;
    }

    public void setSal(BigDecimal sal) {
        this.sal = sal;
    }

    public BigDecimal getComm() {
        return comm;
    }

    public void setComm(BigDecimal comm) {
        this.comm = comm;
    }

    public Integer getDeptno() {
        return deptno;
    }

    public void setDeptno(Integer deptno) {
        this.deptno = deptno;
    }
}
