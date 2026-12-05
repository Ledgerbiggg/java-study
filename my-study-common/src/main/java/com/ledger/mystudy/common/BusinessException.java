package com.ledger.mystudy.common;

/**
 * 业务异常：由业务代码主动抛出，消息会原样返回给前端。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(500, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
