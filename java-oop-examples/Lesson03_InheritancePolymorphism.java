import java.util.ArrayList;
import java.util.List;

/**
 * 第 3 课：继承与多态。
 *
 * 本课重点：
 * 1. extends 表示“是一个（is-a）”关系。
 * 2. 子类构造器会先调用父类构造器，常用 super(...) 显式完成。
 * 3. 子类可以重写父类方法，@Override 让编译器帮助检查签名。
 * 4. 父类引用可以指向子类对象，这称为向上转型。
 * 5. 运行时根据真实对象类型选择重写后的方法，这叫动态绑定。
 */
public class Lesson03_InheritancePolymorphism {

    public static void main(String[] args) {
        System.out.println("===== 1. 父类与子类对象 =====");

        Animal genericAnimal = new Animal("普通动物");
        Dog dog = new Dog("旺财", "金毛");
        Cat cat = new Cat("咪咪", true);

        System.out.println(genericAnimal.describe());
        System.out.println(dog.describe());
        System.out.println(cat.describe());

        System.out.println("\n===== 2. 多态数组 =====");

        // Animal 类型的变量可以引用任意 Animal 子类对象。
        List<Animal> animals = new ArrayList<>();
        animals.add(dog);
        animals.add(cat);
        animals.add(genericAnimal);

        for (Animal animal : animals) {
            // animal 的编译时类型是 Animal，但 speak 的执行版本由真实对象类型决定。
            System.out.println(animal.getName() + ": " + animal.speak());
        }

        System.out.println("\n===== 3. 向下转型与 instanceof =====");

        for (Animal animal : animals) {
            /*
             * 只有 Dog 对象才拥有 fetchBall 方法。
             * 转型前先用 instanceof 判断，可以避免 ClassCastException。
             */
            if (animal instanceof Dog) {
                Dog currentDog = (Dog) animal;
                System.out.println(currentDog.getName() + " -> " + currentDog.fetchBall());
            }
        }

        System.out.println("\n===== 4. 父类不能直接访问子类独有方法 =====");

        // Animal onlyAnimal = dog;
        // onlyAnimal.fetchBall(); // 编译错误：编译时按 Animal 类型检查可调用方法

        Animal actualDog = dog;
        if (actualDog instanceof Dog) {
            System.out.println(((Dog) actualDog).fetchBall());
        }

        System.out.println("\n===== 5. 继承表达“是一个”而非单纯复用 =====");
        System.out.println("Dog 是 Animal 吗: " + (dog instanceof Animal));
        System.out.println("Animal 一定是 Dog 吗: " + (genericAnimal instanceof Dog));
    }
}

/**
 * 父类：保存所有动物共有的名称，并提供可被子类重写的行为。
 */
class Animal {
    private final String name;

    public Animal(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("名称不能为空");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public String speak() {
        return "发出某种声音";
    }

    public String describe() {
        // 这里调用 speak() 时会发生动态绑定，执行子类重写后的版本。
        return getClass().getSimpleName() + "[" + name + "]：" + speak();
    }
}

/**
 * Dog 继承 Animal，继承 name 的管理方式和 describe 等行为。
 * private 字段不能直接访问，因此子类通过 getName() 读取名称。
 */
class Dog extends Animal {
    private final String breed;

    public Dog(String name, String breed) {
        super(name); // 必须首先正确初始化父类部分
        this.breed = breed;
    }

    @Override
    public String speak() {
        return "汪汪，品种是" + breed;
    }

    // 这是 Dog 独有的行为，不属于所有 Animal。
    public String fetchBall() {
        return getName() + "把球叼回来了";
    }
}

/**
 * Cat 也继承 Animal，并以不同方式重写 speak。
 */
class Cat extends Animal {
    private final boolean likesSunshine;

    public Cat(String name, boolean likesSunshine) {
        super(name);
        this.likesSunshine = likesSunshine;
    }

    @Override
    public String speak() {
        String mood = likesSunshine ? "心情不错" : "只想待在阴影里";
        return "喵～" + mood;
    }
}
