package com.example.demo.exception;

/**
 * 业务异常。
 *
 * TODO(A 临时桩): 正式实现由 A 负责，合并前替换为 A 的统一异常体系。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
