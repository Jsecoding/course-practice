package com.example.demo.entity;

/**
 * 部门实体。
 *
 * deptno 为部门编号（主键），dname 为部门名称，loc 为办公城市；
 * empCount 只用于部门列表返回人数，不是数据库表字段。
 */
public class Dept {

    private Integer deptno;
    private String dname;
    private String loc;
    private Integer empCount;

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

    public Integer getEmpCount() {
        return empCount;
    }

    public void setEmpCount(Integer empCount) {
        this.empCount = empCount;
    }
}
