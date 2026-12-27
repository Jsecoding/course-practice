package com.example.demo.service;

import com.example.demo.dto.BatchDeleteRequest;
import com.example.demo.dto.EmpOption;
import com.example.demo.dto.EmpQuery;
import com.example.demo.dto.EmpSaveRequest;
import com.example.demo.dto.PageResult;
import com.example.demo.entity.Emp;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.DeptMapper;
import com.example.demo.mapper.EmpMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 员工管理业务层：查询条件归一化、分页、部门/上级校验、工号生成、删除保护与批量删除事务。
 */
@Service
public class EmpService {

    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 8;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_BATCH_SIZE = 100;

    private final EmpMapper empMapper;
    private final DeptMapper deptMapper;

    public EmpService(EmpMapper empMapper, DeptMapper deptMapper) {
        this.empMapper = empMapper;
        this.deptMapper = deptMapper;
    }

    /**
     * 分页与多条件查询。先 COUNT 再 LIMIT；页码超过最后一页时自动调整到最后一页。
     */
    public PageResult<Emp> page(EmpQuery query) {
        EmpQuery q = query == null ? new EmpQuery() : query;
        q.setEname(trimToNull(q.getEname()));
        q.setJob(trimToNull(q.getJob()));

        int pageNum = q.getPageNum() == null || q.getPageNum() < 1 ? DEFAULT_PAGE_NUM : q.getPageNum();
        int pageSize = q.getPageSize() == null || q.getPageSize() < 1 ? DEFAULT_PAGE_SIZE : q.getPageSize();
        if (pageSize > MAX_PAGE_SIZE) {
            pageSize = MAX_PAGE_SIZE;
        }

        if (q.getMinSal() != null && q.getMaxSal() != null
                && q.getMinSal().compareTo(q.getMaxSal()) > 0) {
            throw new BusinessException("最低工资不能大于最高工资");
        }

        long total = empMapper.countPage(q);
        int totalPages = total == 0 ? 1 : (int) ((total + pageSize - 1) / pageSize);
        if (pageNum > totalPages) {
            pageNum = totalPages;
        }

        List<Emp> list;
        if (total == 0) {
            list = Collections.emptyList();
        } else {
            long offset = (long) (pageNum - 1) * pageSize;
            list = empMapper.selectPage(q, offset, pageSize);
        }
        return new PageResult<>(list, total, pageNum, pageSize);
    }

    /** 员工下拉选项。 */
    public List<EmpOption> options() {
        return empMapper.selectOptions();
    }

    /** 员工详情。 */
    public Emp detail(Integer empno) {
        if (empno == null) {
            throw new BusinessException("工号不能为空");
        }
        Emp emp = empMapper.selectById(empno);
        if (emp == null) {
            throw new BusinessException("员工不存在");
        }
        return emp;
    }

    /**
     * 新增员工：empno 为空时自动取当前最大工号 + 1；校验工号唯一、部门存在、上级存在且不是本人。
     */
    @Transactional(rollbackFor = Exception.class)
    public Emp add(EmpSaveRequest request) {
        if (request == null) {
            throw new BusinessException("请求数据不能为空");
        }
        checkDepartment(request.getDeptno());

        Integer empno = request.getEmpno();
        if (empno == null) {
            empno = nextEmpno();
        } else if (empMapper.selectById(empno) != null) {
            throw new BusinessException("工号已存在");
        }

        checkManager(request.getMgr(), empno);

        Emp emp = toEmp(request, empno);
        try {
            empMapper.insert(emp);
        } catch (DuplicateKeyException e) {
            // 并发新增时可能同时拿到相同工号，由主键约束兜底。
            throw new BusinessException("工号已存在，请重试");
        }
        return detail(empno);
    }

    /**
     * 修改员工：empno 必填且必须存在；不允许修改主键；校验部门、上级。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(EmpSaveRequest request) {
        if (request == null) {
            throw new BusinessException("请求数据不能为空");
        }
        if (request.getEmpno() == null) {
            throw new BusinessException("工号不能为空");
        }
        if (empMapper.selectById(request.getEmpno()) == null) {
            throw new BusinessException("员工不存在");
        }
        checkDepartment(request.getDeptno());
        checkManager(request.getMgr(), request.getEmpno());

        Emp emp = toEmp(request, request.getEmpno());
        if (empMapper.update(emp) == 0) {
            throw new BusinessException("员工不存在");
        }
    }

    /**
     * 删除员工：员工必须存在；有直接下属时拒绝删除。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer empno) {
        if (empno == null) {
            throw new BusinessException("工号不能为空");
        }
        if (empMapper.selectById(empno) == null) {
            throw new BusinessException("员工不存在");
        }
        int children = empMapper.countChildren(empno);
        if (children > 0) {
            throw new BusinessException("该员工下还有 " + children + " 名下属，不能删除");
        }
        if (empMapper.deleteById(empno) == 0) {
            throw new BusinessException("员工不存在");
        }
    }

    /**
     * 批量删除：去重后最多 100 条；任意一条不存在或有下属，整批失败并回滚。
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(BatchDeleteRequest request) {
        if (request == null || request.getEmpnos() == null || request.getEmpnos().isEmpty()) {
            throw new BusinessException("批量删除列表不能为空");
        }
        List<Integer> empnos = new ArrayList<>(new LinkedHashSet<>(request.getEmpnos()));
        if (empnos.size() > MAX_BATCH_SIZE) {
            throw new BusinessException("批量删除最多 100 条");
        }
        for (Integer empno : empnos) {
            if (empno == null || empMapper.selectById(empno) == null) {
                throw new BusinessException("批量删除数据中存在不存在的员工");
            }
            int children = empMapper.countChildren(empno);
            if (children > 0) {
                throw new BusinessException("工号 " + empno + " 下还有 " + children + " 名下属，不能删除");
            }
        }
        empMapper.deleteBatch(empnos);
    }

    private void checkDepartment(Integer deptno) {
        if (deptno == null) {
            throw new BusinessException("部门不能为空");
        }
        if (deptMapper.selectByDeptno(deptno) == null) {
            throw new BusinessException("部门不存在");
        }
    }

    private void checkManager(Integer mgr, Integer empno) {
        if (mgr == null) {
            return;
        }
        if (mgr.equals(empno)) {
            throw new BusinessException("上级不能是本人");
        }
        if (empMapper.selectById(mgr) == null) {
            throw new BusinessException("上级员工不存在");
        }
    }

    private Integer nextEmpno() {
        Integer max = empMapper.selectMaxEmpno();
        return (max == null ? 0 : max) + 1;
    }

    private Emp toEmp(EmpSaveRequest request, Integer empno) {
        Emp emp = new Emp();
        emp.setEmpno(empno);
        emp.setEname(request.getEname());
        emp.setJob(request.getJob());
        emp.setMgr(request.getMgr());
        emp.setHiredate(request.getHiredate());
        emp.setSal(request.getSal());
        emp.setComm(request.getComm());
        emp.setDeptno(request.getDeptno());
        return emp;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
