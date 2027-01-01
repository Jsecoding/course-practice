package com.example.demo.mapper;

import com.example.demo.entity.Dept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部门 Mapper。
 *
 * selectByDeptno 同时供员工模块校验部门是否存在。
 * SQL 全部写在 resources/mapper/DeptMapper.xml 中。
 */
@Mapper
public interface DeptMapper {

    /** 部门列表，带每个部门的员工人数（LEFT JOIN emp 统计）。 */
    List<Dept> selectListWithCount();

    /** 按部门编号查询，供修改、删除和员工模块校验部门是否存在使用。 */
    Dept selectByDeptno(@Param("deptno") Integer deptno);

    /** 统计某部门下的员工人数，用于删除保护。 */
    int countEmpByDeptno(@Param("deptno") Integer deptno);

    /** 新增部门。 */
    int insert(Dept dept);

    /** 修改部门名称和地址，不修改部门编号。 */
    int update(Dept dept);

    /** 按部门编号删除部门。 */
    int deleteByDeptno(@Param("deptno") Integer deptno);
}
