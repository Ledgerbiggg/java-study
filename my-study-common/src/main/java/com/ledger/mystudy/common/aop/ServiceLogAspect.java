package com.ledger.mystudy.common.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.stereotype.Component;

/**
 * 【知识点】AOP 面向切面 —— 把"每个方法都要做的那件事"抽出来写一处。
 *
 * 场景：想知道每个 service 方法跑了多久、传了什么参数。不用 AOP 就得在每个方法开头结尾手写日志，
 * 几十个方法就复制几十遍，而且业务代码里混满了日志。
 *
 * 用 AOP：写一个"切面"，声明"凡是满足这个表达式的方法，执行前后都插一段我的代码"。业务方法一行都不用改。
 *
 * 几个词（面试常问）：
 *   - 切点 Pointcut     ：切在哪里。下面的 execution(* com.ledger.mystudy..service..*ServiceImpl.*(..))
 *                          意思是"返回值任意 + 包名匹配 ..service.. + 类名以 ServiceImpl 结尾 + 方法任意 + 参数任意"
 *   - 通知 Advice       ：什么时候干。@Before 前置 / @After 后置 / @AfterReturning 正常返回后 /
 *                          @AfterThrowing 抛异常后 / @Around 环绕（最强大，能自己控制要不要执行原方法）
 *   - 切面 Aspect       ：切点 + 通知 组合起来的这个类
 *
 * 实际项目里 AOP 最常见的用途：事务(@Transactional 就是用 AOP 实现的)、日志、权限校验、接口限流、分布式锁。
 *
 * 依赖：spring-boot-starter-aop（里面带 aspectjweaver）。没有这个依赖 @Aspect 不会生效。
 */
@Aspect
@Component
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ServiceLogAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceLogAspect.class);

    /**
     * @Around = 环绕通知，方法签名固定是这个形状：
     *   返回 Object（原方法返回什么就返回什么）、参数是 ProceedingJoinPoint、必须抛 Throwable。
     *
     * pjp.proceed() 就是"去执行原方法"，这一行前后的代码就是插进去的逻辑。
     */
    @Around("execution(* com.ledger.mystudy..service..*ServiceImpl.*(..))")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().toShortString();
        long start = System.currentTimeMillis();

        log.info("[AOP] 调用 {} args={}", method, safeArgs(pjp.getArgs()));

        try {
            Object result = pjp.proceed();
            log.info("[AOP] 返回 {} cost={}ms", method, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable e) {
            // 异常也要记一笔再原样抛出去，让全局异常处理器去处理，不能在这里吞掉
            log.warn("[AOP] 异常 {} {} -> {}", method, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * 【重要】打印参数前必须脱敏。
     * 刚才直接打 Arrays.toString(args)，日志里出现了  LoginRequest[username=admin, password=123456]  —— 明文密码！
     * 日志会被采集到 ELK、归档、很多人能看，密码、token、身份证、手机号这类字段一旦进日志就是信息泄漏事故。
     *
     * 做法：参数里凡是有 password 字段的，值一律不打。真实项目通常：
     *   - 定义一个 @Sensitive 注解标在字段上，切面里统一按注解脱敏
     *   - 或者只打参数类型不打值
     * 这里用最简单的"按字段名判断"，够演示用。
     */
    private Object[] safeArgs(Object[] args) {
        if (args == null) {
            return new Object[0];
        }
        Object[] copy = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            copy[i] = maskIfSensitive(args[i]);
        }
        return copy;
    }

    private Object maskIfSensitive(Object arg) {
        if (arg == null) {
            return null;
        }
        // record：看它的组件名里有没有 password。有就只打类名，值一个都不打
        if (arg instanceof Record r) {
            for (var rc : r.getClass().getRecordComponents()) {
                if (rc.getName().toLowerCase().contains("password")) {
                    return r.getClass().getSimpleName() + "[password=******]";
                }
            }
        }
        return arg;
    }
}
