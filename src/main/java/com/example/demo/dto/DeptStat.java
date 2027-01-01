package com.example.demo.dto;

import java.math.BigDecimal;

/**
 * 单个部门的人数与工资统计结果。
 *
 * 没有员工的部门仍返回一行：empCount 为 0，四个薪资字段为 null，不能补成 0。
 */
public class DeptStat {

    private Integer deptno;
    private String dname;
    private String loc;
    private Long empCount;
    private BigDecimal avgSal;
    private BigDecimal maxSal;
    private BigDecimal minSal;
    private BigDecimal totalSal;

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

    public Long getEmpCount() {
        return empCount;
    }

    public void setEmpCount(Long empCount) {
        this.empCount = empCount;
    }

    public BigDecimal getAvgSal() {
        return avgSal;
    }

    public void setAvgSal(BigDecimal avgSal) {
        this.avgSal = avgSal;
    }

    public BigDecimal getMaxSal() {
        return maxSal;
    }

    public void setMaxSal(BigDecimal maxSal) {
        this.maxSal = maxSal;
    }

    public BigDecimal getMinSal() {
        return minSal;
    }

    public void setMinSal(BigDecimal minSal) {
        this.minSal = minSal;
    }

    public BigDecimal getTotalSal() {
        return totalSal;
    }

    public void setTotalSal(BigDecimal totalSal) {
        this.totalSal = totalSal;
    }
}
