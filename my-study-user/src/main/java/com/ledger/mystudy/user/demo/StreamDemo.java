package com.ledger.mystudy.user.demo;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Stream 入门：从最普通的字符串开始，一步一步加难度。
 * <p>
 * 【怎么看到输出】
 * 在 IDEA 里打开这个文件，点 main 方法左边的绿色三角 → Run 'StreamDemo.main()'，
 * 下面的 Run 窗口就是全部结果。不用启动服务、不用调接口。
 * 命令行也行：java -cp target/classes com.ledger.mystudy.user.demo.StreamDemo
 * <p>
 * 【为什么先讲字符串】
 * 字符串是你最熟的东西，"筛选、转换、排序"一看就懂，不会被实体类字段拦住。
 * 等字符串玩明白了，第 4 步换成对象集合，写法一模一样。
 * <p>
 * 【一句话原理】
 * stream() 是"打开水管"，filter/map/sorted 是"接在管子上的加工段"，
 * toList/forEach/count 是"最后的水龙头"——不打开水龙头，前面接多少段都不会流一滴水。
 */
public class StreamDemo {

    public static void main(String[] args) {
        // 想看哪一步就把哪一行前面的 // 去掉。现在只开着第 1 步
        step1_字符串流最基础();
//        step2_字符串常用操作();
//        step3_数字流();
//        step4_对象集合();
//        step5_一条规矩();
//        System.out.println();
//        System.out.println("全部演示结束。");
    }

    /**
     * 小节标题，让控制台输出有条理
     */
    private static void title(String text) {
        System.out.println();
        System.out.println("========== " + text + " ==========");
    }

    // ==================================================================
    // 第 1 步：字符串流，一个 filter 一个 forEach，就这两个
    // ==================================================================
    private static void step1_字符串流最基础() {
        title("第 1 步  字符串流最基础");
        // List.of(...)：快速造一个不可变的列表
        List<String> names = List.of("张三", "李四", "王五", "赵六");
        System.out.println("数据：4 个名字 " + names);

        // 老写法：for 循环 + if
        System.out.println();
        System.out.println("老写法（for 循环）—— 找姓张的：");
        // 增强 for：挨个把 names 里的元素取出来，每取一个叫它 name
        for (String name : names) {
            // startsWith("张")：判断这个字符串是不是以"张"开头，是就是姓张
            if (name.startsWith("张")) {
                System.out.println("    找到了 " + name);
            }
        }

        // 新写法：流。filter = 筛选条件，forEach = 对每个结果做什么
        System.out.println("新写法（流）—— 同样的活：");
        // name -> name.startsWith("张") 是 lambda：左边 name 是当前这个元素，右边是判断结果（true 留下 / false 丢掉）
        names.stream()
                .filter(name -> name.startsWith("张"))     // 留下姓张的
                .forEach(name -> System.out.println("    找到了 " + name));  // 每个都打印

        System.out.println("两段结果一模一样。流只是把\"筛选\"和\"打印\"分开写成两步，读起来像一句话。");

        // ---- 下面全是"同一个东西的另一种写法"，看不看都不影响理解 ----
        // 方法引用 :: 的规矩只有一条：把参数【原样】转给后面的方法。
        // 所以 name -> System.out.println(name) 可以写成 System.out::println，
        // 但 name -> System.out.println("找到了" + name) 不行——多了一步拼字符串，:: 不管这个。
        System.out.println();
        System.out.println("写法 2：拼接留在 map 里，打印用 System.out::println");
        // 这里打印的是名字本身（没拼"找到了"），所以参数能原样交给 println，才能用 ::
        names.stream()
                .filter(n -> n.startsWith("张"))
                .forEach(System.out::println);

        System.out.println("写法 3：连条件也写成方法，用 类名::方法名");
        // StreamDemo::姓张 指向下面那个 姓张(String) 方法，filter 对每个元素调它一次
        names.stream()
                .filter(StreamDemo::姓张)
                .forEach(System.out::println);
    }

    /**
     * 给 StreamDemo::姓张 用的：判断是不是姓张
     */
    // 方法名可以用中文，是合法的 Java 标识符
    private static boolean 姓张(String name) {
        return name.startsWith("张");
    }

    /**
     * 给 StreamDemo::printFound 用的：打印一条找到的
     */
    // 目前上面的代码没有引用它，留着当"类名::方法名"写法的备选例子
    private static void printFound(String name) {
        System.out.println("    找到了 " + name);
    }

    // ==================================================================
    // 第 2 步：字符串常用操作，每行一个操作 + 打印结果，边看边对
    // ==================================================================
    private static void step2_字符串常用操作() {
        title("第 2 步  字符串常用操作（每行都能单独用）");
        List<String> names = List.of("张三", "李四", "王五", "赵六", "张三丰");
        System.out.println("数据：" + names);

        // filter：按条件留
        System.out.println("filter 只要姓张的      -> "
                + names.stream().filter(n -> n.startsWith("张")).toList());

        // map：把每个元素变成另一样东西（这里名字 → 几个字）
        System.out.println("map 每个名字几个字      -> "
                + names.stream().map(String::length).toList());

        // distinct：去重
        System.out.println("distinct 去重           -> "
                + names.stream().distinct().toList());

        // sorted：排序（默认字典序）
        System.out.println("sorted 字典序           -> "
                + names.stream().sorted().toList());

        // sorted + Comparator：按自己的规则排（字数少的在前）
        System.out.println("sorted 按字数排         -> "
                + names.stream().sorted(Comparator.comparingInt(String::length)).toList());

        // limit / skip：取前几个 / 跳过前几个
        System.out.println("limit 取前 2 个         -> " + names.stream().limit(2).toList());
        System.out.println("skip 跳过前 2 个        -> " + names.stream().skip(2).toList());

        // count：算个数
        System.out.println("count 一共几个          -> " + names.stream().count());

        // anyMatch / allMatch：判断"有没有" / "是不是都"
        System.out.println("anyMatch 有姓张的吗     -> " + names.stream().anyMatch(n -> n.startsWith("张")));
        System.out.println("allMatch 都姓张吗       -> " + names.stream().allMatch(n -> n.startsWith("张")));

        // joining：拼成一个字符串，第二个参数是中间的分隔符
        System.out.println("joining 拼起来          -> "
                + names.stream().collect(Collectors.joining("、", "【", "】")));

        // 串起来：筛选 → 去重 → 排序 → 收集，这就是真实项目里的写法
        System.out.println("串起来 filter+distinct+sorted -> "
                + names.stream()
                .filter(n -> n.length() >= 2)
                .distinct()
                .sorted()
                .toList());
    }

    // ==================================================================
    // 第 3 步：数字。为什么金额不能用 double
    // ==================================================================
    private static void step3_数字流() {
        title("第 3 步  数字流：求和 / 最大 / 平均 / 金额精度");
        List<Integer> nums = List.of(3, 1, 4, 1, 5, 9, 2, 6);
        System.out.println("数据：" + nums);

        // mapToInt：把 Stream<Integer> 变成 IntStream（专门装 int 的流），这样才有 sum/max/average 这些方法
        // max / average 返回的是 Optional（"可能有值也可能没有"，比如流是空的），orElse(0) = 没有就取 0
        System.out.println("sum 求和        -> " + nums.stream().mapToInt(Integer::intValue).sum());
        System.out.println("max 最大值      -> " + nums.stream().mapToInt(Integer::intValue).max().orElse(0));
        System.out.println("average 平均    -> " + nums.stream().mapToInt(Integer::intValue).average().orElse(0));
        // range(1, 5) 生成 1,2,3,4（含头不含尾）；boxed() 把 int 包回 Integer 才能放进 List
        System.out.println("IntStream.range(1,5) 造 1~4 -> " + IntStream.range(1, 5).boxed().toList());

        System.out.println();
        System.out.println("金额为什么不能用 double：");
        // mapToDouble：把流变成专门装 double 的流，这样才有 sum()。结果本该是 0.6，实际是 0.6000000000000001
        double d = List.of(0.1, 0.2, 0.3).stream().mapToDouble(Double::doubleValue).sum();
        System.out.println("    double 相加 0.1+0.2+0.3 -> " + d + "    <- 见鬼了吧");
        // reduce(起始值, 怎么合并)：从 BigDecimal.ZERO（0）开始，每次拿"累计值"和"当前金额"相加。
        // BigDecimal::add 就是 (a, b) -> a.add(b)。注意 BigDecimal 一定要用字符串构造，用 new BigDecimal(0.1) 一样有误差
        BigDecimal b = List.of(new BigDecimal("0.1"), new BigDecimal("0.2"), new BigDecimal("0.3"))
                .stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("    BigDecimal 相加         -> " + b);
        System.out.println("    结论：金额一律 BigDecimal，求和用 reduce(BigDecimal.ZERO, BigDecimal::add)");
    }

    // ==================================================================
    // 第 4 步：对象集合。写法跟字符串完全一样，只是 lambda 里取字段
    // ==================================================================

    /**
     * 演示用订单：故意只留 3 个字段，别被真实实体那 30 个字段劝退
     */
    record Order(long userId, String product, BigDecimal amount) {
    }

    private static void step4_对象集合() {
        title("第 4 步  对象集合（订单），写法跟字符串一模一样");
        // 故意让 userId 为 1 和为 2 的各下两单，方便下面看分组求和
        List<Order> orders = List.of(
                new Order(1, "遮光窗帘", new BigDecimal("128.50")),
                new Order(1, "纱帘", new BigDecimal("68.00")),
                new Order(2, "遮光窗帘", new BigDecimal("128.50")),
                new Order(2, "罗马杆", new BigDecimal("39.90")));
        System.out.println("数据：4 条订单，2 个用户，\"遮光窗帘\"出现两次（故意留的重复）");

        // 筛选：跟字符串的 filter 一模一样，只是条件是取字段
        System.out.println("filter 只要 1 号用户的单 -> "
                + orders.stream().filter(o -> o.userId() == 1).map(Order::product).toList());

        // map 取某一列：相当于 SQL 的 SELECT product
        System.out.println("map 取出产品名这一列    -> "
                + orders.stream().map(Order::product).toList());

        // 按用户分组求和：这就是 SQL 的 GROUP BY userId + SUM(amount)
        Map<Long, BigDecimal> sumByUser = orders.stream().collect(Collectors.groupingBy(
                Order::userId,                                        // 按什么分组
                TreeMap::new,                                         // 结果用 TreeMap，key 有序
                Collectors.reducing(BigDecimal.ZERO, Order::amount, BigDecimal::add)));  // 组内干什么
        System.out.println("groupingBy 按用户求和   -> " + sumByUser);

        // 列表转 Map：产品名 → 金额。有重复 key 必须给第三个参数说明留哪个，否则抛异常
        // toMap(取什么当key, 取什么当value, key重复了怎么办)。(a, b) -> a = 留先出现的那条
        Map<String, BigDecimal> priceMap = orders.stream()
                .collect(Collectors.toMap(Order::product, Order::amount, (a, b) -> a));
        System.out.println("toMap 产品 -> 金额      -> " + priceMap);

        // 总金额：金额求和只有这一种写法是对的
        System.out.println("总金额                  -> "
                + orders.stream().map(Order::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    // ==================================================================
    // 第 5 步：只剩一条必须记住的规矩
    // ==================================================================
    private static void step5_一条规矩() {
        title("第 5 步  一条流只能用一次");
        List<String> names = List.of("张三", "李四");

        var stream = names.stream();
        // count() 是"终结操作"，流一到这一步就算用完了
        System.out.println("第一次 count -> " + stream.count());
        try {
            // 对同一个流再用一次终结操作 -> 抛 IllegalStateException，被下面接住
            System.out.println("第二次 count -> " + stream.count());
        } catch (IllegalStateException e) {
            System.out.println("第二次 count -> 报错：" + e.getMessage());
        }
        System.out.println("结论：流用完就报废，要再用就重新 names.stream()，别存成变量反复用。");
    }
}
