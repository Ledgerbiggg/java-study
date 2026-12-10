package com.ledger.mystudy.common;

/**
 * 业务异常：由业务代码主动抛出，消息会原样返回给前端。
 *
 * 怎么用：在 Controller / Service 里写 throw new BusinessException(4001, "名称不允许为 admin");
 * 抛出后当前方法立刻结束，异常一路向上冒，直到被 GlobalExceptionHandler 接住，转成 Result.fail(code, msg) 返回给前端。
 *
 * 为什么继承 RuntimeException（非受检异常）而不是 Exception：
 *   - 抛它的方法不用声明 throws，调用方也不用强制 try-catch，业务代码干净
 *   - @Transactional 默认只对 RuntimeException 和 Error 回滚
 */
public class BusinessException extends RuntimeException {

    // 业务码，会原样放进 Result.code，前端按它区分不同的错误（比如 4001、4004）
    private final int code;

    /** 只给消息时用这个，业务码默认 500 */
    public BusinessException(String message) {
        // this(...) 是调用本类的另一个构造器，这样 super(message) 那段逻辑只写一遍
        this(500, message);
    }

    /** 同时指定业务码和消息 */
    public BusinessException(int code, String message) {
        // 把消息交给父类（Throwable）保存，之后用 e.getMessage() 取
        super(message);
        this.code = code;
    }

    /** 给全局异常处理器取业务码用，它要把这个码写进 Result.code */
    public int getCode() {
        return code;
    }
}
