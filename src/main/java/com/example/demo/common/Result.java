package com.example.demo.common;

/**
 * 统一响应对象。
 * code：0 成功，1 业务失败，401 未登录，500 系统异常。
 * flag：code == 0 时为 true。
 */
public class Result<T> {

    private Integer code;
    private Boolean flag;
    private String message;
    private T data;
    private Long count;

    public Result() {
    }

    public Result(Integer code, Boolean flag, String message, T data, Long count) {
        this.code = code;
        this.flag = flag;
        this.message = message;
        this.data = data;
        this.count = count;
    }

    public static <T> Result<T> success() {
        return new Result<>(0, true, "操作成功", null, null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(0, true, "操作成功", data, null);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(0, true, message, data, null);
    }

    public static <T> Result<T> page(T data, long count) {
        return new Result<>(0, true, "查询成功", data, count);
    }

    public static <T> Result<T> failure(String message) {
        return new Result<>(1, false, message, null, null);
    }

    public static <T> Result<T> failure(int code, String message) {
        return new Result<>(code, false, message, null, null);
    }

    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(401, false, message, null, null);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, false, message, null, null);
    }

    // 常用别名，方便 B/C/D 模块统一调用
    public static <T> Result<T> ok() {
        return success();
    }

    public static <T> Result<T> ok(T data) {
        return success(data);
    }

    public static <T> Result<T> ok(String message, T data) {
        return success(message, data);
    }

    public static <T> Result<T> fail(String message) {
        return failure(message);
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public Boolean getFlag() {
        return flag;
    }

    public void setFlag(Boolean flag) {
        this.flag = flag;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
