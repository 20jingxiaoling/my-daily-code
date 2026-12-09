/**
 * 第 5 课：组合（Composition）与委托。
 *
 * 本课重点：
 * 1. 继承表达 is-a（是一个）；组合表达 has-a（有一个）。
 * 2. 组合把复杂对象拆成职责清晰的小对象。
 * 3. Car 不重写 Engine.start，而是调用它，这称为委托。
 * 4. 通过构造器传入依赖，可明确对象创建时必须具备哪些部件。
 * 5. 很多场景下“组合 + 接口”比继承更灵活。
 */
import java.util.Arrays;

public class Lesson05_Composition {

    public static void main(String[] args) {
        System.out.println("===== 1. 组装一个由多个部件组成的对象 =====");

        Engine engine = new Engine("1.5T 发动机", 150);
        Wheel[] wheels = {
                new Wheel("左前轮"),
                new Wheel("右前轮"),
                new Wheel("左后轮"),
                new Wheel("右后轮")
        };

        // Car 和 Engine、Wheel 是 has-a 关系，不是 Car is-a Engine。
        Car car = new Car("小汽车", engine, wheels);
        car.start();
        car.drive(12.5);

        System.out.println("\n===== 2. 委托：Car 把具体工作交给部件 =====");

        Driver driver = new Driver("小明", car);
        driver.driveCar(8.0);

        /*
         * Driver 没有继承 Car，也没有复制 Car 的启动和行驶代码。
         * 它保存一个 Car 引用，并把行为委托给这个对象。
         */

        System.out.println("\n===== 3. 封装内部部件 =====");

        // 外部不能直接得到一个可修改的 Wheel[] 引用，避免绕过 Car 修改部件。
        System.out.println("车轮数量: " + car.getWheelCount());
        System.out.println(Arrays.toString(car.getWheelNames()));

        System.out.println("\n===== 4. 替换依赖，而不重写 Car =====");

        // Car 依赖“发动机的 start 行为”，更换一个引擎对象即可改变细节。
        Engine electricEngine = new Engine("电动机", 220);
        Car electricCar = new Car("电动车", electricEngine, wheels);
        electricCar.start();
    }
}

class Engine {
    private final String type;
    private final int horsepower;
    private boolean started;

    public Engine(String type, int horsepower) {
        this.type = type;
        this.horsepower = horsepower;
    }

    public void start() {
        if (!started) {
            started = true;
            System.out.println(type + "启动，马力为 " + horsepower);
        } else {
            System.out.println(type + "已经启动");
        }
    }

    public boolean isStarted() {
        return started;
    }
}

class Wheel {
    private final String position;

    public Wheel(String position) {
        this.position = position;
    }

    public String getPosition() {
        return position;
    }
}

/**
 * Car 把启动交给 Engine，把滚动交给 Wheel。
 * 它自己只负责协调这些部件，不重复实现 Engine 或 Wheel 的细节。
 */
class Car {
    private final String name;
    private final Engine engine;
    private final Wheel[] wheels;

    public Car(String name, Engine engine, Wheel[] wheels) {
        if (engine == null || wheels == null || wheels.length == 0) {
            throw new IllegalArgumentException("发动机和车轮不能为空");
        }
        this.name = name;
        this.engine = engine;

        // 复制数组，避免外部之后换掉其中的元素影响 Car 的内部状态。
        this.wheels = Arrays.copyOf(wheels, wheels.length);
    }

    public void start() {
        System.out.println(name + "准备启动");
        engine.start(); // 委托：实际启动行为属于 Engine
    }

    public void drive(double kilometers) {
        if (!engine.isStarted()) {
            System.out.println(name + "尚未启动，无法行驶");
            return;
        }
        System.out.printf("%s行驶了 %.1f 公里，%d 个车轮参与转动%n",
                name, kilometers, wheels.length);
    }

    public int getWheelCount() {
        return wheels.length;
    }

    public String[] getWheelNames() {
        String[] names = new String[wheels.length];
        for (int i = 0; i < wheels.length; i++) {
            names[i] = wheels[i].getPosition();
        }
        return names;
    }
}

class Driver {
    private final String name;
    private final Car car; // Driver has-a Car

    public Driver(String name, Car car) {
        this.name = name;
        this.car = car;
    }

    public void driveCar(double kilometers) {
        System.out.println(name + "开始驾驶");
        car.drive(kilometers); // 委托给 Car
    }
}
