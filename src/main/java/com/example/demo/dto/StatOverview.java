package com.example.demo.dto;

import java.math.BigDecimal;

/**
 * 人员总览统计结果。
 *
 * 工资字段均来源于 emp.sal，单位为元；计数使用 Long，金额使用 BigDecimal。
 */
public class StatOverview {

    private Long totalEmp;
    private Long totalDept;
    private BigDecimal avgSal;
    private BigDecimal maxSal;
    private BigDecimal minSal;
    private BigDecimal totalSalary;

    public Long getTotalEmp() {
        return totalEmp;
    }

    public void setTotalEmp(Long totalEmp) {
        this.totalEmp = totalEmp;
    }

    public Long getTotalDept() {
        return totalDept;
    }

    public void setTotalDept(Long totalDept) {
        this.totalDept = totalDept;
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

    public BigDecimal getTotalSalary() {
        return totalSalary;
    }

    public void setTotalSalary(BigDecimal totalSalary) {
        this.totalSalary = totalSalary;
    }
}
