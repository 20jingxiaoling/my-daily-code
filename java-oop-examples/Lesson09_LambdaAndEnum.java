import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 第 9 课：枚举、函数式接口、Lambda 与 Stream。
 *
 * 本课重点：
 * 1. enum 是类型安全的有限取值集合，比一组 int 常量更清晰。
 * 2. 函数式接口只有一个抽象方法，可以用 Lambda 表达式提供实现。
 * 3. Lambda 本质上仍是某个接口对象，并不是独立的新类型。
 * 4. 方法引用是 Lambda 的简写形式之一。
 * 5. Stream 适合表达“过滤、转换、排序、收集”的数据处理流水线。
 */
public class Lesson09_LambdaAndEnum {

    public static void main(String[] args) {
        System.out.println("===== 1. 枚举表示有限状态 =====");

        OrderStatus status = OrderStatus.PAID;
        System.out.println(status + " -> " + status.getChineseName());
        System.out.println("现在可以取消吗: " + status.canCancel());

        // switch 对枚举很清晰；不要写容易拼错的字符串常量。
        switch (status) {
            case PENDING:
                System.out.println("等待买家付款");
                break;
            case PAID:
                System.out.println("买家已付款，等待发货");
                break;
            case SHIPPED:
                System.out.println("商品运输中");
                break;
            case COMPLETED:
                System.out.println("订单已完成");
                break;
            default:
                System.out.println("未知状态");
        }

        // valueOf 根据枚举常量名查找；名称不匹配会抛 IllegalArgumentException。
        OrderStatus shipped = OrderStatus.valueOf("SHIPPED");
        System.out.println("valueOf 得到: " + shipped);

        System.out.println("\n===== 2. 自定义函数式接口 + Lambda =====");

        double originalPrice = 200.0;

        PriceRule noDiscount = price -> price;
        PriceRule studentRule = price -> price * 0.8;

        /*
         * Lambda 只写参数和方法体，接口名由目标类型 PriceRule 推断。
         * 等价于创建一个实现 PriceRule 匿名对象。
         */
        System.out.printf("原价: %.2f，学生价: %.2f%n",
                calculatePrice(originalPrice, noDiscount),
                calculatePrice(originalPrice, studentRule));

        // Lambda 捕获的局部变量必须是“实际不可变”的，即之后不再重新赋值。
        final double coupon = 20.0;
        PriceRule couponRule = price -> Math.max(0, price * 0.8 - coupon);
        System.out.printf("叠加优惠券后: %.2f%n", calculatePrice(originalPrice, couponRule));

        System.out.println("\n===== 3. Java 内置函数式接口 =====");

        // Predicate<T>：接收 T，返回 boolean。
        Predicate<Integer> isPassed = score -> score >= 60;
        System.out.println("85 分是否及格: " + isPassed.test(85));
        System.out.println("45 分是否及格: " + isPassed.test(45));

        System.out.println("\n===== 4. 方法引用 =====");

        List<String> names = Arrays.asList("小明", "小红", "小刚");

        // System.out::println 是 name -> System.out.println(name) 的简写。
        names.forEach(System.out::println);

        System.out.println("\n===== 5. Stream 处理集合 =====");

        List<Integer> scores = Arrays.asList(72, 95, 88, 60, 100, 88);

        List<Integer> result = scores.stream()
                .filter(score -> score >= 80)          // 保留 80 分及以上
                .map(score -> score + 5)               // 每人加 5 分
                .distinct()                             // 去掉重复结果
                .sorted(Comparator.reverseOrder())      // 从高到低排序
                .collect(Collectors.toList());          // 收集为新的 List

        System.out.println("原始成绩: " + scores);
        System.out.println("处理结果: " + result);
        // Stream 流水线不会修改原始集合，而是产生新的处理结果。
    }

    public static double calculatePrice(double originalPrice, PriceRule rule) {
        // calculatePrice 只依赖 PriceRule 这个行为接口，并不知道具体是哪种优惠。
        return rule.apply(originalPrice);
    }
}

/**
 * 枚举也可以拥有字段、构造器和方法。
 * 枚举常量必须写在最前面，每个常量都通过私有构造器初始化。
 */
enum OrderStatus {
    PENDING("待付款"),
    PAID("已付款"),
    SHIPPED("已发货"),
    COMPLETED("已完成");

    private final String chineseName;

    OrderStatus(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getChineseName() {
        return chineseName;
    }

    public boolean canCancel() {
        // 只有尚未付款或付款后尚未发货时可以取消。
        return this == PENDING || this == PAID;
    }
}

/**
 * @FunctionalInterface 要求接口恰好有一个抽象方法。
 * 这个注解不是创建 Lambda 的必要条件，但能让编译器帮助检查接口设计。
 */
@FunctionalInterface
interface PriceRule {
    double apply(double originalPrice);
}
