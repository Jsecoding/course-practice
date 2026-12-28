package com.example.demo.service;

import com.example.demo.dto.DeptSaveRequest;
import com.example.demo.entity.Dept;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.DeptMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 部门管理业务层：编号唯一性、名称校验、删除保护。
 */
@Service
public class DeptService {

    private final DeptMapper deptMapper;

    public DeptService(DeptMapper deptMapper) {
        this.deptMapper = deptMapper;
    }

    /** 部门列表，带每个部门的员工人数。 */
    public List<Dept> list() {
        return deptMapper.selectListWithCount();
    }

    /**
     * 新增部门：部门编号必须唯一，部门名称必填。
     */
    @Transactional(rollbackFor = Exception.class)
    public Dept add(DeptSaveRequest request) {
        Dept dept = toDept(request);
        if (deptMapper.selectByDeptno(dept.getDeptno()) != null) {
            throw new BusinessException("部门编号已存在");
        }
        try {
            deptMapper.insert(dept);
        } catch (DuplicateKeyException e) {
            // 并发新增时可能同时通过上面的存在性检查，由主键约束兜底。
            throw new BusinessException("部门编号已存在，请重试");
        }
        return deptMapper.selectByDeptno(dept.getDeptno());
    }

    /**
     * 修改部门：只能修改名称和地址，不能修改部门编号；部门必须存在。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(DeptSaveRequest request) {
        Dept dept = toDept(request);
        if (deptMapper.selectByDeptno(dept.getDeptno()) == null) {
            throw new BusinessException("部门不存在");
        }
        if (deptMapper.update(dept) == 0) {
            throw new BusinessException("部门不存在");
        }
    }

    /**
     * 删除部门：部门必须存在；部门下还有员工时拒绝删除。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer deptno) {
        if (deptno == null) {
            throw new BusinessException("部门编号不能为空");
        }
        if (deptno <= 0) {
            throw new BusinessException("部门编号必须为正整数");
        }
        if (deptMapper.selectByDeptno(deptno) == null) {
            throw new BusinessException("部门不存在");
        }
        int empCount = deptMapper.countEmpByDeptno(deptno);
        if (empCount > 0) {
            throw new BusinessException("该部门下还有 " + empCount + " 名员工，不能删除");
        }
        if (deptMapper.deleteByDeptno(deptno) == 0) {
            throw new BusinessException("部门不存在");
        }
    }

    /** 校验请求并转换为实体；dname 去首尾空格，loc 为空时存 null。 */
    private Dept toDept(DeptSaveRequest request) {
        if (request == null) {
            throw new BusinessException("请求数据不能为空");
        }
        Integer deptno = request.getDeptno();
        if (deptno == null) {
            throw new BusinessException("部门编号不能为空");
        }
        if (deptno <= 0) {
            throw new BusinessException("部门编号必须为正整数");
        }

        String dname = request.getDname() == null ? null : request.getDname().trim();
        if (dname == null || dname.isEmpty()) {
            throw new BusinessException("部门名称不能为空");
        }
        if (dname.length() > 20) {
            throw new BusinessException("部门名称最多 20 个字符");
        }

        String loc = request.getLoc() == null ? null : request.getLoc().trim();
        if (loc != null && loc.isEmpty()) {
            loc = null;
        }
        if (loc != null && loc.length() > 20) {
            throw new BusinessException("部门地址最多 20 个字符");
        }

        Dept dept = new Dept();
        dept.setDeptno(deptno);
        dept.setDname(dname);
        dept.setLoc(loc);
        return dept;
    }
}
