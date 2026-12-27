package com.example.demo.mapper;

import com.example.demo.entity.Dept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 部门 Mapper（临时桩）。
 *
 * TODO(C 临时桩): 正式 Mapper 由 C 负责。B 只使用 selectByDeptno 校验部门是否存在，
 * 合并前应替换为 C 的真实 DeptMapper（含 XML）。
 */
@Mapper
public interface DeptMapper {

    @Select("SELECT deptno, dname, loc FROM dept WHERE deptno = #{deptno}")
    Dept selectByDeptno(@Param("deptno") Integer deptno);
}
