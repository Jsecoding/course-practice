package com.example.demo.dto;

import java.util.List;

/**
 * 批量删除请求。
 */
public class BatchDeleteRequest {

    private List<Integer> empnos;

    public List<Integer> getEmpnos() {
        return empnos;
    }

    public void setEmpnos(List<Integer> empnos) {
        this.empnos = empnos;
    }
}
