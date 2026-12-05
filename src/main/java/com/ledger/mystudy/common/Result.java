package com.ledger.mystudy.common;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 统一返回结构：{ code, msg, data }
 */
@Schema(description = "统一返回结构")
public record Result<T>(
        @Schema(description = "业务码：200 成功，500 失败") int code,
        @Schema(description = "提示信息") String msg,
        @Schema(description = "业务数据") T data
) {

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    public static <T> Result<T> fail(String msg) {
        return new Result<>(500, msg, null);
    }

    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }
}
