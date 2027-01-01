package com.example.demo.mapper;

import com.example.demo.dto.EmpOption;
import com.example.demo.dto.EmpQuery;
import com.example.demo.entity.Emp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 员工数据访问接口。
 */
@Mapper
public interface EmpMapper {

    /** 按查询条件统计总数。 */
    long countPage(@Param("q") EmpQuery query);

    /** 分页查询，联表带出部门名和上级姓名。 */
    List<Emp> selectPage(@Param("q") EmpQuery query,
                         @Param("offset") long offset,
                         @Param("pageSize") int pageSize);

    /** 按工号查询详情，联表带出部门名和上级姓名。 */
    Emp selectById(@Param("empno") Integer empno);

    /** 查询员工下拉选项。 */
    List<EmpOption> selectOptions();

    /** 查询当前最大工号，表为空时返回 0。 */
    Integer selectMaxEmpno();

    /** 新增员工。 */
    int insert(Emp emp);

    /** 修改员工（按 empno 定位，不改主键）。 */
    int update(Emp emp);

    /** 按工号删除。 */
    int deleteById(@Param("empno") Integer empno);

    /** 批量按工号删除。 */
    int deleteBatch(@Param("empnos") List<Integer> empnos);

    /** 统计以该工号为上级的直接下属数量。 */
    int countChildren(@Param("empno") Integer empno);
}
