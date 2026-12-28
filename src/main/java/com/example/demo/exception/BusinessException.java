package com.example.demo.exception;

/**
 * 业务异常。默认 code=1，表示业务失败。
 * 需要返回 HTTP 401 时，可传入 code=401。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(1, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
