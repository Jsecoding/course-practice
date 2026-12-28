package com.example.demo.mapper;

import com.example.demo.dto.DeptStat;
import com.example.demo.dto.StatOverview;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 数据统计 Mapper。
 *
 * 只提供只读统计查询，SQL 全部写在 resources/mapper/StatMapper.xml 中。
 */
@Mapper
public interface StatMapper {

    /** 人员总览：员工数、部门数以及平均/最高/最低/总工资。 */
    StatOverview selectOverview();

    /** 部门统计：每个部门一行，包含没有员工的部门。 */
    List<DeptStat> selectDeptStats();
}
