import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 第 8 课：Object 类中最重要的三个方法。
 *
 * 本课重点：
 * 1. == 比较基本类型值或两个引用是否指向同一对象。
 * 2. equals 默认比较引用；重写后可以表达“业务内容相等”。
 * 3. 重写 equals 通常也必须重写 hashCode，并保持二者契约一致。
 * 4. hashCode 相同的对象不一定 equals，发生哈希冲突是正常现象。
 * 5. toString 决定对象转换为字符串时的可读形式。
 */
public class Lesson08_ObjectMethods {

    public static void main(String[] args) {
        System.out.println("===== 1. 引用比较与内容比较 =====");

        String first = new String("Java");
        String second = new String("Java");
        System.out.println("first == second       : " + (first == second));      // false
        System.out.println("first.equals(second)  : " + first.equals(second)); // true

        Course courseA = new Course("J001", "Java 面向对象");
        Course courseB = new Course("J001", "Java 面向对象");
        Course sameReference = courseA;

        System.out.println("courseA == courseB    : " + (courseA == courseB));       // false
        System.out.println("courseA == sameReference: " + (courseA == sameReference)); // true
        System.out.println("courseA.equals(courseB): " + courseA.equals(courseB));  // true

        System.out.println("\n===== 2. 重写 equals/hashCode 后可用于集合 =====");

        System.out.println("courseA.hashCode(): " + courseA.hashCode());
        System.out.println("courseB.hashCode(): " + courseB.hashCode());

        Set<Course> courseSet = new HashSet<>();
        System.out.println("加入 courseA: " + courseSet.add(courseA));
        System.out.println("加入 courseB: " + courseSet.add(courseB));
        // courseB 的内容和 courseA 相等，因此 HashSet 认为它们是同一个元素。
        System.out.println("集合大小: " + courseSet.size());

        Map<Course, String> teacherByCourse = new HashMap<>();
        teacherByCourse.put(courseA, "王老师");

        // 用另一个“内容相等”的对象作为键，也能找到相同的值。
        Course lookupKey = new Course("J001", "Java 面向对象");
        System.out.println("查找教师: " + teacherByCourse.get(lookupKey));
        System.out.println("是否包含等价课程: " + teacherByCourse.containsKey(lookupKey));

        System.out.println("\n===== 3. toString 提高输出可读性 =====");

        System.out.println(courseA);

        System.out.println("\n===== 4. 相等性契约 =====");

        // 自反性：对象应等于自身。
        System.out.println("courseA.equals(courseA): " + courseA.equals(courseA));

        // 对称性：A 等于 B 时，B 也应等于 A。
        System.out.println("courseB.equals(courseA): " + courseB.equals(courseA));

        // 与 null 比较必须安全地返回 false。
        System.out.println("courseA.equals(null): " + courseA.equals(null));

        /*
         * 如果 equals 认为两个对象相等，它们的 hashCode 必须相同。
         * 但 hashCode 相同不保证 equals 为 true：不同内容也可能落到同一个哈希桶。
         */
    }
}

/**
 * 不可变值对象：所有字段都是 final，创建后内容不会改变。
 * 这能让 equals/hashCode 使用的数据保持稳定，特别适合作为 Map 的键。
 */
final class Course {
    private final String code;
    private final String title;

    public Course(String code, String title) {
        this.code = Objects.requireNonNull(code, "课程编号不能为空");
        this.title = Objects.requireNonNull(title, "课程名称不能为空");
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public boolean equals(Object other) {
        // 同一引用直接相等，避免继续比较字段。
        if (this == other) {
            return true;
        }

        // getClass 要求两个对象属于完全相同的运行时类型。
        if (other == null || getClass() != other.getClass()) {
            return false;
        }

        Course that = (Course) other;
        return code.equals(that.code) && title.equals(that.title);
    }

    @Override
    public int hashCode() {
        // 只要参与 equals 的字段，也应参与 hashCode。
        return Objects.hash(code, title);
    }

    @Override
    public String toString() {
        return "Course{code='" + code + "', title='" + title + "'}";
    }
}
