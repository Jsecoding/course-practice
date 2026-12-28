package com.example.demo.service;

import com.example.demo.dto.DeptStat;
import com.example.demo.dto.StatOverview;
import com.example.demo.mapper.StatMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * 数据统计 Service 单元测试。
 *
 * 使用 Mockito 替代 Mapper，不启动 Spring 容器和数据库；SQL 与真实数据库结果由独立联调验证。
 */
@ExtendWith(MockitoExtension.class)
class StatServiceTest {

    @Mock
    private StatMapper statMapper;

    @InjectMocks
    private StatService statService;

    @Test
    void getOverviewShouldReturnAllSeedMetrics() {
        StatOverview overview = overview(14L, 4L, "13071.43", "35000.00", "6000.00", "183000.00");
        when(statMapper.selectOverview()).thenReturn(overview);

        StatOverview result = statService.getOverview();

        assertThat(result).isSameAs(overview);
        assertThat(result.getTotalEmp()).isEqualTo(14L);
        assertThat(result.getTotalDept()).isEqualTo(4L);
        assertThat(result.getAvgSal()).isEqualByComparingTo("13071.43");
        assertThat(result.getMaxSal()).isEqualByComparingTo("35000.00");
        assertThat(result.getMinSal()).isEqualByComparingTo("6000.00");
        assertThat(result.getTotalSalary()).isEqualByComparingTo("183000.00");
        verify(statMapper).selectOverview();
        verifyNoMoreInteractions(statMapper);
    }

    @Test
    void getOverviewShouldPreserveNullSalaryWhenThereAreNoEmployees() {
        StatOverview overview = overview(0L, 4L, null, null, null, null);
        when(statMapper.selectOverview()).thenReturn(overview);

        StatOverview result = statService.getOverview();

        assertThat(result.getTotalEmp()).isZero();
        assertThat(result.getTotalDept()).isEqualTo(4L);
        assertThat(result.getAvgSal()).isNull();
        assertThat(result.getMaxSal()).isNull();
        assertThat(result.getMinSal()).isNull();
        assertThat(result.getTotalSalary()).isNull();
        verify(statMapper).selectOverview();
    }

    @Test
    void getOverviewShouldQueryAgainAfterSalaryChanges() {
        StatOverview before = overview(14L, 4L, "13071.43", "35000.00", "6000.00", "183000.00");
        StatOverview after = overview(14L, 4L, "13142.86", "35000.00", "6000.00", "184000.00");
        when(statMapper.selectOverview()).thenReturn(before, after);

        StatOverview first = statService.getOverview();
        StatOverview second = statService.getOverview();

        assertThat(first.getTotalSalary()).isEqualByComparingTo("183000.00");
        assertThat(second.getTotalSalary()).isEqualByComparingTo("184000.00");
        assertThat(second.getAvgSal()).isEqualByComparingTo("13142.86");
        verify(statMapper, times(2)).selectOverview();
        verifyNoMoreInteractions(statMapper);
    }

    @Test
    void listDeptStatsShouldKeepAllFourDepartmentsIncludingEmptyOne() {
        DeptStat finance = dept(10, "财务部", "北京", 3L,
                "20266.67", "35000.00", "6800.00", "60800.00");
        DeptStat research = dept(20, "研发部", "上海", 5L,
                "12300.00", "18000.00", "6000.00", "61500.00");
        DeptStat sales = dept(30, "销售部", "广州", 6L,
                "10116.67", "20000.00", "6200.00", "60700.00");
        DeptStat operation = dept(40, "运营部", "深圳", 0L, null, null, null, null);
        when(statMapper.selectDeptStats()).thenReturn(List.of(finance, research, sales, operation));

        List<DeptStat> result = statService.listDeptStats();

        assertThat(result).hasSize(4);
        assertThat(result).extracting(DeptStat::getDeptno).containsExactly(10, 20, 30, 40);
        assertThat(result.get(0).getTotalSal()).isEqualByComparingTo("60800.00");
        assertThat(result.get(1).getTotalSal()).isEqualByComparingTo("61500.00");
        assertThat(result.get(2).getTotalSal()).isEqualByComparingTo("60700.00");
        assertThat(result.get(1).getAvgSal()).isEqualByComparingTo("12300.00");
        verify(statMapper).selectDeptStats();
        verifyNoMoreInteractions(statMapper);
    }

    @Test
    void listDeptStatsShouldPreserveZeroCountAndNullSalaryForEmptyDepartment() {
        DeptStat operation = dept(40, "运营部", "深圳", 0L, null, null, null, null);
        when(statMapper.selectDeptStats()).thenReturn(List.of(operation));

        DeptStat result = statService.listDeptStats().get(0);

        assertThat(result.getEmpCount()).isZero();
        assertThat(result.getAvgSal()).isNull();
        assertThat(result.getMaxSal()).isNull();
        assertThat(result.getMinSal()).isNull();
        assertThat(result.getTotalSal()).isNull();
        verify(statMapper).selectDeptStats();
    }

    @Test
    void listDeptStatsShouldReturnEmptyListWhenThereAreNoDepartments() {
        when(statMapper.selectDeptStats()).thenReturn(List.of());

        List<DeptStat> result = statService.listDeptStats();

        assertThat(result).isEmpty();
        verify(statMapper).selectDeptStats();
        verifyNoMoreInteractions(statMapper);
    }

    private static StatOverview overview(Long totalEmp, Long totalDept, String avgSal,
                                          String maxSal, String minSal, String totalSalary) {
        StatOverview overview = new StatOverview();
        overview.setTotalEmp(totalEmp);
        overview.setTotalDept(totalDept);
        overview.setAvgSal(decimal(avgSal));
        overview.setMaxSal(decimal(maxSal));
        overview.setMinSal(decimal(minSal));
        overview.setTotalSalary(decimal(totalSalary));
        return overview;
    }

    private static DeptStat dept(Integer deptno, String dname, String loc, Long empCount,
                                 String avgSal, String maxSal, String minSal, String totalSal) {
        DeptStat deptStat = new DeptStat();
        deptStat.setDeptno(deptno);
        deptStat.setDname(dname);
        deptStat.setLoc(loc);
        deptStat.setEmpCount(empCount);
        deptStat.setAvgSal(decimal(avgSal));
        deptStat.setMaxSal(decimal(maxSal));
        deptStat.setMinSal(decimal(minSal));
        deptStat.setTotalSal(decimal(totalSal));
        return deptStat;
    }

    private static BigDecimal decimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
