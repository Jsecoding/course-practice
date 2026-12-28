package com.example.demo.service;

import com.example.demo.dto.DeptSaveRequest;
import com.example.demo.entity.Dept;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.DeptMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 部门管理 Service 单元测试。
 *
 * 测试不启动 Spring 容器和数据库，使用 Mockito 替代 Mapper，
 * 覆盖列表、编号唯一性、名称/地址校验、修改与删除保护。
 */
@ExtendWith(MockitoExtension.class)
class DeptServiceTest {

    @Mock
    private DeptMapper deptMapper;

    @InjectMocks
    private DeptService deptService;

    /* ---------------- 部门列表 ---------------- */

    @Test
    void listShouldReturnDepartmentsWithEmpCount() {
        Dept finance = dept(10, "财务部", "北京", 3);
        Dept research = dept(20, "研发部", "上海", 5);
        Dept operation = dept(40, "运营部", "深圳", 0);
        when(deptMapper.selectListWithCount()).thenReturn(List.of(finance, research, operation));

        List<Dept> list = deptService.list();

        assertThat(list).hasSize(3);
        assertThat(list.get(0).getEmpCount()).isEqualTo(3);
        assertThat(list.get(2).getEmpCount()).isZero();
        verify(deptMapper).selectListWithCount();
    }

    /* ---------------- 新增部门 ---------------- */

    @Test
    void addShouldInsertAndReturnDetail() {
        DeptSaveRequest request = request(50, "  测试部  ", "  杭州  ");
        when(deptMapper.selectByDeptno(50)).thenReturn(null, dept(50, "测试部", "杭州", 0));

        Dept result = deptService.add(request);

        ArgumentCaptor<Dept> captor = ArgumentCaptor.forClass(Dept.class);
        verify(deptMapper).insert(captor.capture());
        assertThat(captor.getValue().getDeptno()).isEqualTo(50);
        assertThat(captor.getValue().getDname()).isEqualTo("测试部");
        assertThat(captor.getValue().getLoc()).isEqualTo("杭州");
        assertThat(result.getDname()).isEqualTo("测试部");
    }

    @Test
    void addShouldStoreNullWhenLocIsBlank() {
        DeptSaveRequest request = request(50, "测试部", "   ");
        when(deptMapper.selectByDeptno(50)).thenReturn(null, dept(50, "测试部", null, 0));

        deptService.add(request);

        ArgumentCaptor<Dept> captor = ArgumentCaptor.forClass(Dept.class);
        verify(deptMapper).insert(captor.capture());
        assertThat(captor.getValue().getLoc()).isNull();
    }

    @Test
    void addShouldRejectDuplicateDeptno() {
        DeptSaveRequest request = request(10, "新财务部", "北京");
        when(deptMapper.selectByDeptno(10)).thenReturn(dept(10, "财务部", "北京", 3));

        assertThatThrownBy(() -> deptService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门编号已存在");
        verify(deptMapper, never()).insert(any());
    }

    @Test
    void addShouldConvertDuplicateKeyToBusinessError() {
        DeptSaveRequest request = request(50, "测试部", "杭州");
        when(deptMapper.selectByDeptno(50)).thenReturn(null);
        when(deptMapper.insert(any())).thenThrow(new DuplicateKeyException("Duplicate entry"));

        assertThatThrownBy(() -> deptService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门编号已存在，请重试");
    }

    @Test
    void addShouldRejectNullRequest() {
        assertThatThrownBy(() -> deptService.add(null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("请求数据不能为空");
    }

    @Test
    void addShouldRejectNullDeptno() {
        DeptSaveRequest request = request(null, "测试部", "杭州");

        assertThatThrownBy(() -> deptService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门编号不能为空");
    }

    @Test
    void addShouldRejectNonPositiveDeptno() {
        DeptSaveRequest request = request(0, "测试部", "杭州");

        assertThatThrownBy(() -> deptService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门编号必须为正整数");
    }

    @Test
    void addShouldRejectBlankDname() {
        DeptSaveRequest request = request(50, "   ", "杭州");

        assertThatThrownBy(() -> deptService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门名称不能为空");
    }

    @Test
    void addShouldRejectDnameLongerThanTwenty() {
        DeptSaveRequest request = request(50, "一二三四五六七八九十一二三四五六七八九十一", "杭州");

        assertThatThrownBy(() -> deptService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门名称最多 20 个字符");
    }

    @Test
    void addShouldRejectLocLongerThanTwenty() {
        DeptSaveRequest request = request(50, "测试部", "一二三四五六七八九十一二三四五六七八九十一");

        assertThatThrownBy(() -> deptService.add(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门地址最多 20 个字符");
    }

    /* ---------------- 修改部门 ---------------- */

    @Test
    void updateShouldModifyDnameAndLoc() {
        DeptSaveRequest request = request(50, "  新测试部  ", "  宁波  ");
        when(deptMapper.selectByDeptno(50)).thenReturn(dept(50, "测试部", "杭州", 0));
        when(deptMapper.update(any(Dept.class))).thenReturn(1);

        deptService.update(request);

        ArgumentCaptor<Dept> captor = ArgumentCaptor.forClass(Dept.class);
        verify(deptMapper).update(captor.capture());
        assertThat(captor.getValue().getDeptno()).isEqualTo(50);
        assertThat(captor.getValue().getDname()).isEqualTo("新测试部");
        assertThat(captor.getValue().getLoc()).isEqualTo("宁波");
    }

    @Test
    void updateShouldRejectMissingDept() {
        DeptSaveRequest request = request(999, "不存在部", "北京");
        when(deptMapper.selectByDeptno(999)).thenReturn(null);

        assertThatThrownBy(() -> deptService.update(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门不存在");
        verify(deptMapper, never()).update(any());
    }

    @Test
    void updateShouldRejectBlankDname() {
        DeptSaveRequest request = request(50, " ", "杭州");

        assertThatThrownBy(() -> deptService.update(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门名称不能为空");
        verify(deptMapper, never()).update(any());
    }

    /* ---------------- 删除部门 ---------------- */

    @Test
    void deleteShouldDeleteEmptyDept() {
        when(deptMapper.selectByDeptno(50)).thenReturn(dept(50, "测试部", "杭州", 0));
        when(deptMapper.countEmpByDeptno(50)).thenReturn(0);
        when(deptMapper.deleteByDeptno(50)).thenReturn(1);

        deptService.delete(50);

        verify(deptMapper).deleteByDeptno(50);
    }

    @Test
    void deleteShouldRejectDeptWithEmployees() {
        when(deptMapper.selectByDeptno(10)).thenReturn(dept(10, "财务部", "北京", 3));
        when(deptMapper.countEmpByDeptno(10)).thenReturn(3);

        assertThatThrownBy(() -> deptService.delete(10))
                .isInstanceOf(BusinessException.class)
                .hasMessage("该部门下还有 3 名员工，不能删除");
        verify(deptMapper, never()).deleteByDeptno(any());
    }

    @Test
    void deleteShouldRejectMissingDept() {
        when(deptMapper.selectByDeptno(999)).thenReturn(null);

        assertThatThrownBy(() -> deptService.delete(999))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门不存在");
        verify(deptMapper, never()).deleteByDeptno(any());
    }

    @Test
    void deleteShouldRejectNullDeptno() {
        assertThatThrownBy(() -> deptService.delete(null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门编号不能为空");
        verify(deptMapper, never()).deleteByDeptno(any());
    }

    @Test
    void deleteShouldRejectNonPositiveDeptno() {
        assertThatThrownBy(() -> deptService.delete(-1))
                .isInstanceOf(BusinessException.class)
                .hasMessage("部门编号必须为正整数");
        verify(deptMapper, never()).deleteByDeptno(any());
    }

    private DeptSaveRequest request(Integer deptno, String dname, String loc) {
        DeptSaveRequest request = new DeptSaveRequest();
        request.setDeptno(deptno);
        request.setDname(dname);
        request.setLoc(loc);
        return request;
    }

    private Dept dept(Integer deptno, String dname, String loc, Integer empCount) {
        Dept dept = new Dept();
        dept.setDeptno(deptno);
        dept.setDname(dname);
        dept.setLoc(loc);
        dept.setEmpCount(empCount);
        return dept;
    }
}
