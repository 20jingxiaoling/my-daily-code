/**
 * 第 4 课：抽象类与接口。
 *
 * 本课重点：
 * 1. abstract class 表达“不完整的父类”，不能直接创建对象。
 * 2. 抽象方法只有声明，由具体子类实现。
 * 3. interface 表达一组能力或行为约定，一个类可以实现多个接口。
 * 4. Java 8 起接口可以有 default 方法，提供默认实现。
 * 5. 面向接口编程后，调用方只依赖能力，不必依赖具体类。
 */
public class Lesson04_AbstractClassAndInterface {

    public static void main(String[] args) {
        System.out.println("===== 1. 抽象类的共同流程 =====");

        // Shape 是抽象类，不能写 new Shape(...)；只能创建具体子类。
        Shape circle = new Circle("圆形", 2.0);
        Shape rectangle = new Rectangle("长方形", 4.0, 3.0);

        System.out.println(circle.describe());
        System.out.println(rectangle.describe());

        /*
         * 两个子类都不需要重复写 describe。
         * 父类负责“统一描述”这一流程，子类只负责提供面积 area()。
         */

        System.out.println("\n===== 2. 通过接口操作对象 =====");

        Shape[] shapes = {circle, rectangle};

        // Drawable 只关心“能否绘制”，不关心它到底是什么图形。
        Drawable[] drawables = shapes;
        for (Drawable drawable : drawables) {
            drawable.draw();
        }

        System.out.println("\n===== 3. 接口默认方法 =====");

        // greeting 来自 Nameable 接口的默认实现，两个图形都自动拥有该能力。
        for (Shape shape : shapes) {
            System.out.println(shape.greeting());
        }

        System.out.println("\n===== 4. 总流程由父类统一，差异由子类提供 =====");

        double totalArea = 0;
        for (Shape shape : shapes) {
            totalArea += shape.area(); // 多态：调用各自真正实现的 area
        }
        System.out.printf("图形总面积: %.2f%n", totalArea);
    }
}

/**
 * 接口表达“拥有名称”的能力。
 * 接口中的普通方法若不写访问修饰符，默认是 public。
 */
interface Nameable {
    String displayName();

    // default 方法有实现，实现类不强制重写。
    default String greeting() {
        return "你好，我是" + displayName();
    }
}

/**
 * 接口表达“可以绘制”的能力。
 * 一个类型可以实现多个彼此独立的能力接口。
 */
interface Drawable {
    void draw();
}

/**
 * 抽象类既可有字段和构造器，也可混合“已实现方法”和“抽象方法”。
 * 它负责保存所有图形的共同状态，并规定子类必须提供 area。
 */
abstract class Shape implements Nameable, Drawable {
    private final String name;

    protected Shape(String name) {
        // protected 构造器表示主要供子类调用。
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("图形名称不能为空");
        }
        this.name = name.trim();
    }

    @Override
    public final String displayName() {
        // final 防止子类改变“名称”的读取规则。
        return name;
    }

    // 抽象方法没有方法体，所有具体子类必须给出自己的面积计算方式。
    public abstract double area();

    // 这是模板式方法：固定描述格式，具体数值委托给 area 抽象方法。
    public String describe() {
        return String.format("%s的面积是 %.2f", displayName(), area());
    }
}

class Circle extends Shape {
    private final double radius;

    public Circle(String name, double radius) {
        super(name);
        if (radius <= 0) {
            throw new IllegalArgumentException("半径必须大于 0");
        }
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public void draw() {
        System.out.println("绘制一个半径为 " + radius + " 的" + displayName());
    }
}

class Rectangle extends Shape {
    private final double width;
    private final double height;

    public Rectangle(String name, double width, double height) {
        super(name);
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("长和宽必须大于 0");
        }
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public void draw() {
        System.out.println("绘制一个 " + width + " x " + height + " 的" + displayName());
    }
}

/*
 * 选择抽象类还是接口的简单判断：
 * - 多个类共享字段、构造逻辑和一套主要实现时，优先考虑抽象类。
 * - 想表达一个可以由很多无关类型共同实现的“能力”时，优先考虑接口。
 * - Java 类只能 extends 一个父类，但可以 implements 多个接口。
 */
