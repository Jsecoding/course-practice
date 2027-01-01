package com.example.demo.service;

import com.example.demo.dto.BatchDeleteRequest;
import com.example.demo.dto.EmpOption;
import com.example.demo.dto.EmpQuery;
import com.example.demo.dto.EmpSaveRequest;
import com.example.demo.dto.PageResult;
import com.example.demo.entity.Dept;
import com.example.demo.entity.Emp;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.DeptMapper;
import com.example.demo.mapper.EmpMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 员工管理 Service 单元测试。
 *
 * 测试不启动 Spring 容器和数据库，使用 Mockito 替代 Mapper，
 * 覆盖分页、自动工号、部门/上级校验、删除保护与批量删除等核心逻辑。
 */
@ExtendWith(MockitoExtension.class)
class EmpServiceTest {

    @Mock
    private EmpMapper empMapper;

    @Mock
    private DeptMapper deptMapper;

    @InjectMocks
    private EmpService empService;

    /* ---------------- 分页查询 ---------------- */

    @Test
    void pageShouldUseDefaultsAndReturnEmptyListWhenNoData() {
        EmpQuery query = new EmpQuery();
        when(empMapper.countPage(query)).thenReturn(0L);

        PageResult<Emp> page = empService.page(query);

        assertThat(page.getPageNum()).isEqualTo(1);
        assertThat(page.getPageSize()).isEqualTo(8);
        assertThat(page.getTotal()).isZero();
        assertThat(page.getList()).isEmpty();
        verify(empMapper).countPage(query);
        verify(empMapper, never()).selectPage(any(), anyLong(), anyInt());
    }

    @Test
    void pageShouldUseDefaultQueryWhenRequestBodyIsNull() {
        when(empMapper.countPage(any(EmpQuery.class))).thenReturn(0L);

        PageResult<Emp> page = empService.page(null);

        assertThat(page.getPageNum()).isEqualTo(1);
        assertThat(page.getPageSize()).isEqualTo(8);
    }

    @Test
    void pageShouldTrimNameAndJobConditions() {
        EmpQuery query = new EmpQuery();
        query.setEname("  张  ");
        query.setJob("  文员  ");
        when(empMapper.countPage(query)).thenReturn(0L);

        empService.page(query);

        assertThat(query.getEname()).isEqualTo("张");
        assertThat(query.getJob()).isEqualTo("文员");
    }

    @Test
    void pageShouldMoveToLastPageWhenRequestedPageIsOutOfRange() {
        EmpQuery query = new EmpQuery();
        query.setPageNum(5);
        query.setPageSize(8);
        when(empMapper.countPage(query)).thenReturn(14L);
        when(empMapper.selectPage(query, 8L, 8)).thenReturn(List.of(employee(1001, "张三", 10)));

        PageResult<Emp> page = empService.page(query);

        assertThat(page.getPageNum()).isEqualTo(2);
        assertThat(page.getList()).hasSize(1);
        verify(empMapper).selectPage(query, 8L, 8);
    }

    @Test
    void pageShouldCapPageSizeAtOneHundred() {
        EmpQuery query = new EmpQuery();
        query.setPageSize(200);
        when(empMapper.countPage(query)).thenReturn(0L);

        PageResult<Emp> page = empService.page(query);

        assertThat(page.getPageSize()).isEqualTo(100);
    }

    @Test
    void pageShouldRejectMinSalaryGreaterThanMaxSalary() {
        EmpQuery query = new EmpQuery();
        query.setMinSal(new BigDecimal("16000"));
        query.setMaxSal(new BigDecimal("10000"));

        assertThatThrownBy(() -> empService.page(query))
                .isInstanceOf(BusinessException.class)
                .hasMessage("最低工资不能大于最高工资");
        verify(empMapper, never()).countPage(any());
    }

    /* ---------------- 下拉选项与详情 ---------------- */

    @Test
    void optionsShouldDelegateToMapper() {
        EmpOption option = new EmpOption();
        option.setEmpno(7369);
        option.setEname("张三");
        when(empMapper.selectOptions()).thenReturn(List.of(option));

        assertThat(empService.options()).containsExactly(option);
    }

    @Test
    void detailShouldReturnEmployee() {
        Emp emp = employee(7369, "张三", 10);
        when(empMapper.selectById(7369)).thenReturn(emp);

        assertThat(empService.detail(7369)).isSameAs(emp);
    }

    @Test
    void detailShouldRejectNullEmpno() {
        assertThatThrownBy(() -> empService.detail(null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("工号不能为空");
    }

    @Test
    void detailShouldThrowWhenEmployeeDoesNotExist() {
        when(empMapper.selectById(999999)).thenReturn(null);

        assertThatThrownBy(() -> empService.detail(999999))
                .isInstanceOf(BusinessException.class)
                .hasMessage("员工不存在");
    }

    /* ---------------- 新增员工 ---------------- */

    @Test
    void addShouldGenerateEmpnoAndReturnCreatedEmployee() {
        EmpSaveRequest request = saveRequest(null, "李四", 20, 8000);
        when(deptMapper.selectByDeptno(20)).thenReturn(dept(20));
        when(empMapper.selectMaxEmpno()).thenReturn(100);
        when(empMapper.insert(any(Emp.class))).thenReturn(1);
        Emp created = employee(101, "李四", 20);
        when(empMapper.selectById(101)).thenReturn(created);

        Emp result = empService.add(request);

        assertThat(result).isSameAs(created);
        ArgumentCaptor<Emp> captor = ArgumentCaptor.forClass(Emp.class);
        verify(empMapper).insert(captor.capture());
        Emp inserted = captor.getValue();
        assertThat(inserted.getEmpno()).isEqualTo(101);
        assertThat(inserted.getEname()).isEqualTo("李四");
        assertThat(inserted.getJob()).isEqualTo("文员");
        assertThat(inserted.getDeptno()).isEqualTo(20);
    }

    @Test
    void addShouldRejectDuplicateExplicitEmpno() {
        EmpSaveRequest request = saveRequest(7566, "李四", 20, 8000);
        when(deptMapper.selectByDeptno(20)).thenReturn(dept(20));
        when(empMapper.selectById(7566)).thenReturn(employee(7566, "旧员工", 20));

        assertThatThrownBy(() -> empService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("工号已存在");
        verify(empMapper, never()).insert(any());
    }

    @Test
    void addShouldRejectMissingDepartment() {
        EmpSaveRequest request = saveRequest(null, "李四", 999, 8000);
        when(deptMapper.selectByDeptno(999)).thenReturn(null);

        assertThatThrownBy(() -> empService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门不存在");
        verify(empMapper, never()).insert(any());
    }

    @Test
    void addShouldRejectManagerEqualToSelf() {
        EmpSaveRequest request = saveRequest(5, "李四", 20, 8000);
        request.setMgr(5);
        when(deptMapper.selectByDeptno(20)).thenReturn(dept(20));
        when(empMapper.selectById(5)).thenReturn(null);

        assertThatThrownBy(() -> empService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("上级不能是本人");
    }

    @Test
    void addShouldRejectMissingManager() {
        EmpSaveRequest request = saveRequest(null, "李四", 20, 8000);
        request.setMgr(999999);
        when(deptMapper.selectByDeptno(20)).thenReturn(dept(20));
        when(empMapper.selectMaxEmpno()).thenReturn(100);
        when(empMapper.selectById(999999)).thenReturn(null);

        assertThatThrownBy(() -> empService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("上级员工不存在");
    }

    @Test
    void addShouldConvertDuplicateKeyExceptionToBusinessError() {
        EmpSaveRequest request = saveRequest(null, "李四", 20, 8000);
        when(deptMapper.selectByDeptno(20)).thenReturn(dept(20));
        when(empMapper.selectMaxEmpno()).thenReturn(100);
        when(empMapper.insert(any(Emp.class))).thenThrow(new DuplicateKeyException("duplicate"));

        assertThatThrownBy(() -> empService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("工号已存在，请重试");
    }

    /* ---------------- 修改员工 ---------------- */

    @Test
    void updateShouldRejectNullRequest() {
        assertThatThrownBy(() -> empService.update(null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("请求数据不能为空");
    }

    @Test
    void updateShouldRejectMissingEmpno() {
        EmpSaveRequest request = saveRequest(null, "李四", 20, 8000);

        assertThatThrownBy(() -> empService.update(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("工号不能为空");
    }

    @Test
    void updateShouldRejectMissingEmployee() {
        EmpSaveRequest request = saveRequest(1, "李四", 20, 8000);
        when(empMapper.selectById(1)).thenReturn(null);

        assertThatThrownBy(() -> empService.update(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("员工不存在");
    }

    @Test
    void updateShouldPersistEmployee() {
        EmpSaveRequest request = saveRequest(7566, "王五", 20, 12000);
        when(empMapper.selectById(7566)).thenReturn(employee(7566, "王五", 20));
        when(deptMapper.selectByDeptno(20)).thenReturn(dept(20));
        when(empMapper.update(any(Emp.class))).thenReturn(1);

        empService.update(request);

        ArgumentCaptor<Emp> captor = ArgumentCaptor.forClass(Emp.class);
        verify(empMapper).update(captor.capture());
        assertThat(captor.getValue().getEmpno()).isEqualTo(7566);
        assertThat(captor.getValue().getEname()).isEqualTo("王五");
        assertThat(captor.getValue().getSal()).isEqualByComparingTo("12000");
    }

    @Test
    void updateShouldThrowWhenAffectedRowsIsZero() {
        EmpSaveRequest request = saveRequest(7566, "王五", 20, 12000);
        when(empMapper.selectById(7566)).thenReturn(employee(7566, "王五", 20));
        when(deptMapper.selectByDeptno(20)).thenReturn(dept(20));
        when(empMapper.update(any(Emp.class))).thenReturn(0);

        assertThatThrownBy(() -> empService.update(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("员工不存在");
    }

    /* ---------------- 删除员工 ---------------- */

    @Test
    void deleteShouldRejectNullEmpno() {
        assertThatThrownBy(() -> empService.delete(null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("工号不能为空");
    }

    @Test
    void deleteShouldRejectMissingEmployee() {
        when(empMapper.selectById(999999)).thenReturn(null);

        assertThatThrownBy(() -> empService.delete(999999))
                .isInstanceOf(BusinessException.class)
                .hasMessage("员工不存在");
    }

    @Test
    void deleteShouldRejectEmployeeWithSubordinates() {
        when(empMapper.selectById(7566)).thenReturn(employee(7566, "经理", 20));
        when(empMapper.countChildren(7566)).thenReturn(3);

        assertThatThrownBy(() -> empService.delete(7566))
                .isInstanceOf(BusinessException.class)
                .hasMessage("该员工下还有 3 名下属，不能删除");
        verify(empMapper, never()).deleteById(anyInt());
    }

    @Test
    void deleteShouldRemoveEmployeeWithoutSubordinates() {
        when(empMapper.selectById(7369)).thenReturn(employee(7369, "张三", 10));
        when(empMapper.countChildren(7369)).thenReturn(0);
        when(empMapper.deleteById(7369)).thenReturn(1);

        empService.delete(7369);

        verify(empMapper).deleteById(7369);
    }

    /* ---------------- 批量删除 ---------------- */

    @Test
    void batchDeleteShouldRejectNullRequest() {
        assertThatThrownBy(() -> empService.batchDelete(null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("批量删除列表不能为空");
    }

    @Test
    void batchDeleteShouldRejectEmptyList() {
        BatchDeleteRequest request = new BatchDeleteRequest();
        request.setEmpnos(Collections.emptyList());

        assertThatThrownBy(() -> empService.batchDelete(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("批量删除列表不能为空");
    }

    @Test
    void batchDeleteShouldRejectMoreThanOneHundredEmployees() {
        BatchDeleteRequest request = new BatchDeleteRequest();
        List<Integer> empnos = new ArrayList<>();
        for (int i = 1; i <= 101; i++) {
            empnos.add(i);
        }
        request.setEmpnos(empnos);

        assertThatThrownBy(() -> empService.batchDelete(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("批量删除最多 100 条");
        verify(empMapper, never()).deleteBatch(any());
    }

    @Test
    void batchDeleteShouldDeduplicateEmpnos() {
        BatchDeleteRequest request = new BatchDeleteRequest();
        request.setEmpnos(List.of(1, 1, 2));
        when(empMapper.selectById(1)).thenReturn(employee(1, "甲", 10));
        when(empMapper.selectById(2)).thenReturn(employee(2, "乙", 10));
        when(empMapper.countChildren(1)).thenReturn(0);
        when(empMapper.countChildren(2)).thenReturn(0);

        empService.batchDelete(request);

        verify(empMapper).deleteBatch(List.of(1, 2));
    }

    @Test
    void batchDeleteShouldFailAndNotDeleteWhenAnyEmployeeIsMissing() {
        BatchDeleteRequest request = new BatchDeleteRequest();
        request.setEmpnos(List.of(1, 2));
        when(empMapper.selectById(1)).thenReturn(employee(1, "甲", 10));
        when(empMapper.countChildren(1)).thenReturn(0);
        when(empMapper.selectById(2)).thenReturn(null);

        assertThatThrownBy(() -> empService.batchDelete(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("批量删除数据中存在不存在的员工");
        verify(empMapper, never()).deleteBatch(any());
    }

    @Test
    void batchDeleteShouldFailAndNotDeleteWhenAnyEmployeeHasSubordinates() {
        BatchDeleteRequest request = new BatchDeleteRequest();
        request.setEmpnos(List.of(1, 2));
        when(empMapper.selectById(1)).thenReturn(employee(1, "甲", 10));
        when(empMapper.countChildren(1)).thenReturn(0);
        when(empMapper.selectById(2)).thenReturn(employee(2, "乙", 10));
        when(empMapper.countChildren(2)).thenReturn(2);

        assertThatThrownBy(() -> empService.batchDelete(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("工号 2 下还有 2 名下属，不能删除");
        verify(empMapper, never()).deleteBatch(any());
    }

    @Test
    void batchDeleteShouldDeleteEmployeesWithoutSubordinates() {
        BatchDeleteRequest request = new BatchDeleteRequest();
        request.setEmpnos(List.of(1, 2));
        when(empMapper.selectById(1)).thenReturn(employee(1, "甲", 10));
        when(empMapper.selectById(2)).thenReturn(employee(2, "乙", 10));
        when(empMapper.countChildren(1)).thenReturn(0);
        when(empMapper.countChildren(2)).thenReturn(0);

        empService.batchDelete(request);

        verify(empMapper).deleteBatch(List.of(1, 2));
    }

    /* ---------------- 测试数据构造 ---------------- */

    private Emp employee(int empno, String ename, int deptno) {
        Emp emp = new Emp();
        emp.setEmpno(empno);
        emp.setEname(ename);
        emp.setJob("文员");
        emp.setDeptno(deptno);
        emp.setHiredate(LocalDate.of(2026, 1, 15));
        emp.setSal(new BigDecimal("8000.00"));
        return emp;
    }

    private Dept dept(int deptno) {
        Dept dept = new Dept();
        dept.setDeptno(deptno);
        dept.setDname("测试部门");
        return dept;
    }

    private EmpSaveRequest saveRequest(Integer empno, String ename, int deptno, Integer sal) {
        EmpSaveRequest request = new EmpSaveRequest();
        request.setEmpno(empno);
        request.setEname(ename);
        request.setJob("文员");
        request.setHiredate(LocalDate.of(2026, 1, 15));
        request.setSal(sal == null ? null : new BigDecimal(sal));
        request.setDeptno(deptno);
        return request;
    }
}
