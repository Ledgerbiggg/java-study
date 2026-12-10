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
    // 切点表达式拆开看，从左到右五段：
    //   execution(   固定写法，表示"按方法执行来匹配"
    //   *            返回值任意
    //   com.ledger.mystudy..service..   包名：以 com.ledger.mystudy 开头，中间任意层级，里面要有 service 这一段
    //   *ServiceImpl  类名以 ServiceImpl 结尾
    //   .*(..)        任意方法名、任意个参数
    // 意思就是：所有服务里所有 XxxServiceImpl 的所有方法，调用时都会先进下面这个 logAround
    @Around("execution(* com.ledger.mystudy..service..*ServiceImpl.*(..))")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        // 记下进入时刻，方法执行完后用"现在 - start"算出耗时
        long start = System.currentTimeMillis();

        // pjp.getSignature()：拿到当前被拦截的是哪个方法（签名 = 哪个类、哪个方法、什么参数）
        // toShortString()：转成简短文字，比如 UserClient.getById(..)，打日志时比完整签名短
        String method = pjp.getSignature().toShortString();

        // pjp.getArgs()：拿到调用原方法时传进来的实参数组。不直接打，先过 safeArgs 把密码这类敏感值遮掉
        log.info("[AOP] 调用 {} args={}", method, safeArgs(pjp.getArgs()));

        try {
            // 【核心】去执行原方法。这一行之前 = 方法执行前，这一行之后 = 方法执行后
            // 原方法的返回值原样交给我们；如果原方法抛异常，会从这一行抛出来，进下面的 catch
            // 不写这一行，原方法就根本不会被执行
            Object result = pjp.proceed();

            // 能走到这里说明原方法正常返回了。记一下耗时，然后必须把结果原样 return 出去，
            // 否则调用方拿到的就是 null
            log.info("[AOP] 返回 {} cost={}ms", method, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable e) {
            // 异常也要记一笔再原样抛出去，让全局异常处理器去处理，不能在这里吞掉
            // e.getClass().getSimpleName()：异常类名，比如 BusinessException
            // e.getMessage()：异常带的提示文字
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
        // 没有参数就返回一个空数组，后面打日志时显示 args=[]，不会报空指针
        if (args == null) {
            return new Object[0];
        }
        // 不在原数组上改，另建一个一样长的数组装"处理后的参数"
        Object[] copy = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            // 每个参数单独判断一次：敏感的就换成遮掉的，不敏感的原样放进去
            copy[i] = maskIfSensitive(args[i]);
        }
        return copy;
    }

    /**
     * 判断一个参数是不是敏感参数：是就返回遮掉后的文字，不是就原样返回。
     */
    private Object maskIfSensitive(Object arg) {
        // 参数值可能是 null，null 不可能是敏感内容，直接原样返回
        if (arg == null) {
            return null;
        }
        // record：看它的组件名里有没有 password。有就只打类名，值一个都不打
        // 这一行同时在干两件事：instanceof Record 判断"这个参数是不是 record"；
        // 后面的 r 是"判断成立就把 arg 起名叫 r"，下面就能直接用 r
        if (arg instanceof Record r) {
            // record 的每个字段叫一个"组件"。getRecordComponents() 把所有字段拿到，挨个看名字
            for (var rc : r.getClass().getRecordComponents()) {
                // 字段名转全小写再判断，这样 Password / PASSWORD / password 都能认出来
                if (rc.getName().toLowerCase().contains("password")) {
                    // 只要有一个字段叫 password，整个参数的值就都不打，只返回"类名[password=******]"
                    return r.getClass().getSimpleName() + "[password=******]";
                }
            }
        }
        // 不是 record，或者 record 里没有 password 字段：不敏感，原样返回
        return arg;
    }
}
