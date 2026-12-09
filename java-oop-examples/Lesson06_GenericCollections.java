import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 第 6 课：泛型和常用集合。
 *
 * 本课重点：
 * 1. List 是有序、可重复的集合，常用实现是 ArrayList。
 * 2. Map 保存“键 -> 值”，常用实现是 HashMap。
 * 3. 泛型 <T> 在编译期限制元素类型，减少强制转换和类型错误。
 * 4. Java 集合不能直接保存基本类型，会用 Integer、Double 等包装类型。
 * 5. Comparator 可以独立定义排序规则，不需要让 Student 只会按一种方式排序。
 */
public class Lesson06_GenericCollections {

    public static void main(String[] args) {
        System.out.println("===== 1. List：有序、可重复 =====");

        // <Student> 表示这个列表只接受 Student 对象。
        List<Student> students = new ArrayList<>();
        students.add(new Student("小明", 88));
        students.add(new Student("小红", 95));
        students.add(new Student("小刚", 76));
        students.add(new Student("小明", 90)); // 同名对象可以重复加入

        for (Student student : students) {
            System.out.println(student);
        }

        System.out.println("\n===== 2. Comparator：按指定规则排序 =====");

        /*
         * Comparator<Student> 是一个接口对象，实现 compare 方法。
         * 这里使用匿名类，先看清楚“排序行为也是对象”。
         * 第 9 课会把这段简化成 Lambda 表达式。
         */
        Comparator<Student> byScoreDescending = new Comparator<Student>() {
            @Override
            public int compare(Student left, Student right) {
                // 返回负数表示 left 排在 right 前，正数表示排在后面。
                return Double.compare(right.getScore(), left.getScore());
            }
        };

        Collections.sort(students, byScoreDescending);
        for (Student student : students) {
            System.out.println(student);
        }

        System.out.println("\n===== 3. Map：通过键快速查找值 =====");

        Map<String, Student> studentByName = new HashMap<>();
        // 这里重新创建映射数据，避免把“排序后的下标”误当成固定姓名位置。
        studentByName.put("小明", new Student("小明", 90));
        studentByName.put("小红", new Student("小红", 95));

        Student found = studentByName.get("小红");
        System.out.println("查找到: " + found);

        // 访问不存在的键时，Map.get 返回 null。
        System.out.println("不存在的键: " + studentByName.get("不存在"));

        // 重复 put 相同键会覆盖旧值，而不是自动保留两个值。
        Student newXiaoming = new Student("小明", 92);
        studentByName.put("小明", newXiaoming);
        System.out.println("覆盖后的小明: " + studentByName.get("小明"));
        System.out.println("Map 中键值对数量: " + studentByName.size());

        System.out.println("\n===== 4. 遍历 Map =====");

        for (Map.Entry<String, Student> entry : studentByName.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }

        System.out.println("\n===== 5. 自定义泛型类 =====");

        Box<Student> studentBox = new Box<>(students.get(0));
        Box<Integer> integerBox = new Box<>(100);
        System.out.println("学生盒子: " + studentBox.getItem());
        System.out.println("整数盒子: " + integerBox.getItem());

        // studentBox.setItem("字符串"); // 编译错误：Box<Student> 只能保存 Student
        // List<int> numbers;          // 编译错误：泛型参数不能使用基本类型
        // List<Integer> numbers;       // 正确：使用包装类型 Integer

        System.out.println("\n===== 6. 删除与清空 =====");

        System.out.println("删除前: " + students.size());
        students.remove(students.size() - 1); // 按下标删除最后一个元素
        System.out.println("删除后: " + students.size());
    }
}

/**
 * 泛型类：T 是类型参数，创建对象时再决定它是 Student、Integer 还是其他类型。
 */
class Box<T> {
    private T item;

    public Box(T item) {
        this.item = item;
    }

    public T getItem() {
        return item;
    }

    public void setItem(T item) {
        this.item = item;
    }
}

class Student {
    private final String name;
    private final double score;

    public Student(String name, double score) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("学生姓名不能为空");
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("分数必须在 0 到 100 之间");
        }
        this.name = name.trim();
        this.score = score;
    }

    public String getName() {
        return name;
    }

    public double getScore() {
        return score;
    }

    @Override
    public String toString() {
        return name + "：" + score + " 分";
    }
}
