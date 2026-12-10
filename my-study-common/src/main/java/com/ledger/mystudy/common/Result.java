package com.ledger.mystudy.common;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 统一返回结构：{ code, msg, data }
 *
 * 为什么要统一：前端拿到任何接口的响应都是同一个形状，先看 code —— 200 就取 data，不是 200 就把 msg 弹给用户。
 * 不然每个接口返回的东西都不一样（有的返回实体、有的返回字符串、出错返回一个 500 页面），前端每调一个接口都得单独写解析。
 *
 * 【知识点】record：Java 16+ 的"不可变数据类"，专门用来装数据。
 * 只写下面这一行声明，编译器就自动生成：全参构造器、访问器 code() / msg() / data()（注意是 code() 不是 getCode()）、
 * equals / hashCode / toString。字段是 final 的，创建后改不了，所以下面的方法都是 new 一个新的返回。
 */
@Schema(description = "统一返回结构")  // 这个注解只影响 Swagger 文档里对该类的说明，不影响代码行为
public record Result<T>(
        @Schema(description = "业务码：200 成功，500 失败") int code,
        @Schema(description = "提示信息") String msg,
        @Schema(description = "业务数据") T data
) {

    /** 成功，带数据。最常用的一个：return Result.success(user); */
    public static <T> Result<T> success(T data) {
        // 方法名前面的 <T> 是方法级泛型：由传进来的 data 是什么类型，推断出返回的 Result<T> 是什么。
        // 比如传 UserVO 就返回 Result<UserVO>，调用方拿到的 data 就是具体类型，不用强转
        return new Result<>(200, "success", data);
    }

    /** 成功，但想自定义提示语（比如 "删除成功"）时用这个 */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    /** 失败，业务码固定 500。没定义专门业务码的场合用它 */
    public static <T> Result<T> fail(String msg) {
        // 失败时没有数据可返回，所以 data 传 null
        return new Result<>(500, msg, null);
    }

    /** 失败，指定业务码（比如 4001）。前端可以按 code 做不同处理，比如 401 跳登录页、4001 提示重新输入 */
    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }
}
