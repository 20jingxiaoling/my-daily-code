import java.util.Arrays;

/**
 * 第 1 课：从 C 语言过渡到 Java 的基本观察点。
 *
 * 本课重点：
 * 1. Java 程序由类和对象组成，main 只是某个类的静态入口。
 * 2. Java 有 8 种基本类型，其余常见数据通常是对象引用。
 * 3. String 是不可变对象，和 C 的字符数组很不一样。
 * 4. 数组是对象，长度通过 .length 获取。
 * 5. Java 参数传递只有“值传递”，对象引用本身也是按值传递。
 */
public class Lesson01_FromCToJava {

    // static 字段属于类，而不是某个对象；所有对象共享同一份数据。
    private static int objectCount = 0;

    // final 表示这个引用不能再指向另一个对象，但对象内容是否可以修改要看对象自身。
    private final String label;

    public Lesson01_FromCToJava(String label) {
        this.label = label; // this 指当前对象，用来区分字段和同名的参数。
        objectCount++;      // 每创建一个对象，类级计数器增加 1。
    }

    public String getLabel() {
        return label;
    }

    // static 方法通过类名调用，不依赖具体对象。
    public static int getObjectCount() {
        return objectCount;
    }

    public static void main(String[] args) {
        System.out.println("===== 1. 基本类型与变量 =====");

        // Java 整数除法和 C 类似：两个 int 相除，小数部分会被截断。
        int a = 7;
        int b = 2;
        System.out.println("7 / 2 = " + (a / b));   // 结果是 3
        System.out.println("7 % 2 = " + (a % b));   // 取余，结果是 1
        System.out.println("7 / 2.0 = " + (a / 2.0)); // 至少一边是 double，才做小数除法

        // 变量必须先明确赋值或初始化，局部变量不会像某些 C 变量那样自动带随机值。
        boolean passed = true;
        char grade = 'A'; // Java 的 char 是 16 位 Unicode 字符，不是字符串
        System.out.println("passed = " + passed + ", grade = " + grade);

        System.out.println("\n===== 2. String 是不可变对象 =====");

        String original = "Java";
        String changed = original.concat(" OOP"); // concat 返回新字符串，没有修改 original
        System.out.println("original = " + original);
        System.out.println("changed  = " + changed);

        // == 比较两个引用是否指向同一个对象；比较字符串内容应使用 equals。
        String s1 = "Java";
        String s2 = new String("Java");
        System.out.println("s1 == s2       : " + (s1 == s2));       // false
        System.out.println("s1.equals(s2)  : " + s1.equals(s2));  // true

        System.out.println("\n===== 3. 数组是对象 =====");

        int[] numbers = {5, 2, 8, 1};
        System.out.println("数组长度: " + numbers.length); // 注意没有括号
        Arrays.sort(numbers);                               // Java 标准库提供排序
        System.out.println("排序后: " + Arrays.toString(numbers));

        // 增强 for 循环适合只读取每个元素，不直接修改数组中的基本类型值。
        int sum = 0;
        for (int number : numbers) {
            sum += number;
        }
        System.out.println("元素之和: " + sum);

        System.out.println("\n===== 4. Java 只做值传递 =====");

        int number = 10;
        changePrimitive(number);
        System.out.println("调用 changePrimitive 后: " + number); // 仍是 10

        MutableBox box = new MutableBox(100);
        reassignReference(box);
        System.out.println("调用 reassignReference 后: " + box.value); // 仍是 100

        mutateObject(box);
        System.out.println("调用 mutateObject 后: " + box.value); // 变成 200

        /*
         * 解释：
         * 传入对象时，复制的是“引用的值”。所以方法内能让 box 指向新对象，
         * 但不会改变调用方变量本身；方法也可以通过这个引用修改同一个对象的内容。
         * 这一点常被误称为“对象按引用传递”，更准确的说法是“引用按值传递”。
         */

        System.out.println("\n===== 5. 类、对象与 static =====");

        Lesson01_FromCToJava first = new Lesson01_FromCToJava("对象 A");
        Lesson01_FromCToJava second = new Lesson01_FromCToJava("对象 B");
        System.out.println(first.getLabel());
        System.out.println(second.getLabel());
        System.out.println("已创建对象数: " + Lesson01_FromCToJava.getObjectCount());

        // null 表示引用没有指向任何对象，和 C 的空指针概念相似，但解引用会抛异常。
        MutableBox empty = null;
        System.out.println("empty 是否为 null: " + (empty == null));
    }

    private static void changePrimitive(int value) {
        value = 999; // 只修改方法内的副本，不影响调用方
    }

    private static void reassignReference(MutableBox box) {
        box = new MutableBox(999); // 只修改引用的副本
    }

    private static void mutateObject(MutableBox box) {
        box.value = 200; // 通过复制的引用访问并修改原对象
    }
}

/**
 * 一个很小的可变对象，用来观察引用。
 * 它和主类在同一个文件中，但不是 public，因此文件名只要求匹配主类。
 */
class MutableBox {
    int value;

    MutableBox(int value) {
        this.value = value;
    }
}
