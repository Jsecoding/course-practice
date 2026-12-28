package com.example.demo.controller;

import com.example.demo.dto.DeptStat;
import com.example.demo.dto.StatOverview;
import com.example.demo.service.StatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 数据统计 Controller 单元测试。
 *
 * 使用 standalone MockMvc 验证路由、HTTP 方法和统一响应数据；登录拦截由 A 的拦截器及联调验证。
 */
@ExtendWith(MockitoExtension.class)
class StatControllerTest {

    @Mock
    private StatService statService;

    @InjectMocks
    private StatController statController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(statController).build();
    }

    @Test
    void getOverviewShouldReturnUnifiedResultWithSixMetrics() throws Exception {
        StatOverview overview = new StatOverview();
        overview.setTotalEmp(14L);
        overview.setTotalDept(4L);
        overview.setAvgSal(new BigDecimal("13071.43"));
        overview.setMaxSal(new BigDecimal("35000.00"));
        overview.setMinSal(new BigDecimal("6000.00"));
        overview.setTotalSalary(new BigDecimal("183000.00"));
        when(statService.getOverview()).thenReturn(overview);

        mockMvc.perform(get("/api/stat/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.flag").value(true))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data.totalEmp").value(14))
                .andExpect(jsonPath("$.data.totalDept").value(4))
                .andExpect(jsonPath("$.data.avgSal").value(13071.43))
                .andExpect(jsonPath("$.data.maxSal").value(35000.0))
                .andExpect(jsonPath("$.data.minSal").value(6000.0))
                .andExpect(jsonPath("$.data.totalSalary").value(183000.0))
                .andExpect(jsonPath("$.count").value(nullValue()));

        verify(statService).getOverview();
        verifyNoMoreInteractions(statService);
    }

    @Test
    void getDeptStatsShouldReturnAllDepartmentsAndPreserveNullSalaries() throws Exception {
        DeptStat finance = dept(10, "财务部", "北京", 3L,
                new BigDecimal("20266.67"), new BigDecimal("35000.00"),
                new BigDecimal("6800.00"), new BigDecimal("60800.00"));
        DeptStat research = dept(20, "研发部", "上海", 5L,
                new BigDecimal("12300.00"), new BigDecimal("18000.00"),
                new BigDecimal("6000.00"), new BigDecimal("61500.00"));
        DeptStat sales = dept(30, "销售部", "广州", 6L,
                new BigDecimal("10116.67"), new BigDecimal("20000.00"),
                new BigDecimal("6200.00"), new BigDecimal("60700.00"));
        DeptStat operation = dept(40, "运营部", "深圳", 0L, null, null, null, null);
        when(statService.listDeptStats()).thenReturn(List.of(finance, research, sales, operation));

        mockMvc.perform(get("/api/stat/dept"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.flag").value(true))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[0].deptno").value(10))
                .andExpect(jsonPath("$.data[0].empCount").value(3))
                .andExpect(jsonPath("$.data[0].avgSal").value(20266.67))
                .andExpect(jsonPath("$.data[2].totalSal").value(60700.0))
                .andExpect(jsonPath("$.data[3].deptno").value(40))
                .andExpect(jsonPath("$.data[3].dname").value("运营部"))
                .andExpect(jsonPath("$.data[3].loc").value("深圳"))
                .andExpect(jsonPath("$.data[3].empCount").value(0))
                .andExpect(jsonPath("$.data[3].avgSal").value(nullValue()))
                .andExpect(jsonPath("$.data[3].maxSal").value(nullValue()))
                .andExpect(jsonPath("$.data[3].minSal").value(nullValue()))
                .andExpect(jsonPath("$.data[3].totalSal").value(nullValue()))
                .andExpect(jsonPath("$.count").value(nullValue()));

        verify(statService).listDeptStats();
        verifyNoMoreInteractions(statService);
    }

    private static DeptStat dept(Integer deptno, String dname, String loc, Long empCount,
                                 BigDecimal avgSal, BigDecimal maxSal, BigDecimal minSal,
                                 BigDecimal totalSal) {
        DeptStat deptStat = new DeptStat();
        deptStat.setDeptno(deptno);
        deptStat.setDname(dname);
        deptStat.setLoc(loc);
        deptStat.setEmpCount(empCount);
        deptStat.setAvgSal(avgSal);
        deptStat.setMaxSal(maxSal);
        deptStat.setMinSal(minSal);
        deptStat.setTotalSal(totalSal);
        return deptStat;
    }
}
