/**
 * 第 7 课：异常处理。
 *
 * 本课重点：
 * 1. throw 用来主动抛出异常，throws 用来声明方法可能抛出的受检异常。
 * 2. RuntimeException 不强制捕获；受检异常必须处理或继续声明。
 * 3. 自定义异常可以携带业务信息，让调用方准确处理问题。
 * 4. finally 通常执行收尾工作；try-with-resources 可自动关闭资源。
 * 5. 捕获异常后要有合理处理，不能只写一个空 catch 把问题吞掉。
 */
public class Lesson07_ExceptionHandling {

    public static void main(String[] args) {
        System.out.println("===== 1. 受检异常：余额不足 =====");

        Wallet wallet = new Wallet(100.0);
        try {
            wallet.withdraw(150.0);
        } catch (InsufficientBalanceException exception) {
            // 自定义异常携带余额和请求金额，调用方可据此决定下一步。
            System.out.println("取款失败: " + exception.getMessage());
            System.out.println("当前余额: " + exception.getBalance());
            System.out.println("缺少金额: " + exception.getMissingAmount());
        } finally {
            // 无论上面是否发生异常，finally 都会执行。
            System.out.println("本次取款流程结束，钱包余额: " + wallet.getBalance());
        }

        System.out.println("\n===== 2. 运行时异常通常表示调用错误 =====");

        try {
            wallet.withdraw(-20.0); // 负数不是合法业务参数
        } catch (IllegalArgumentException exception) {
            System.out.println("参数错误: " + exception.getMessage());
        }

        System.out.println("\n===== 3. 正常执行路径 =====");

        try {
            wallet.withdraw(40.0);
            System.out.println("取款成功，余额: " + wallet.getBalance());
        } catch (InsufficientBalanceException exception) {
            System.out.println("理论上不会执行到这里: " + exception.getMessage());
        }

        System.out.println("\n===== 4. 多个 catch 的处理顺序 =====");

        /*
         * 捕获更具体的异常应放在更一般的异常之前。
         * 例如先 catch ArithmeticException，再 catch Exception。
         * 如果反过来，前面的 Exception 会拦截所有异常，编译器会报告不可达的 catch。
         */
        try {
            int result = 10 / 0;
            System.out.println(result);
        } catch (ArithmeticException exception) {
            System.out.println("算术错误: " + exception.getMessage());
        } catch (Exception exception) {
            System.out.println("其他错误: " + exception.getMessage());
        }

        System.out.println("\n===== 5. try-with-resources 自动关闭资源 =====");

        /*
         * 离开 try 块时，Java 会自动调用 resource.close()，
         * 即使 try 块中发生异常也会关闭。
         * 文件、数据库连接、网络流等资源都适合用这种方式管理。
         */
        try (DemoResource resource = new DemoResource("演示资源")) {
            resource.use();
        }
    }
}

/**
 * 自定义受检异常：继承 Exception。
 * 调用 withdraw 时必须处理它，或让当前方法继续声明 throws。
 */
class InsufficientBalanceException extends Exception {
    private final double balance;
    private final double requestedAmount;

    public InsufficientBalanceException(double balance, double requestedAmount) {
        super(String.format("余额不足：需要 %.2f，现有 %.2f", requestedAmount, balance));
        this.balance = balance;
        this.requestedAmount = requestedAmount;
    }

    public double getBalance() {
        return balance;
    }

    public double getMissingAmount() {
        return requestedAmount - balance;
    }
}

class Wallet {
    private double balance;

    public Wallet(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("初始余额不能为负数");
        }
        this.balance = balance;
    }

    /*
     * throws 是方法契约的一部分：告诉调用者“可能发生余额不足”。
     * 方法内部并不一定要在这里 throw，因为余额检查后才会真正抛出。
     */
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0) {
            // IllegalArgumentException 是 RuntimeException，不会被编译器强制 catch。
            throw new IllegalArgumentException("取款金额必须大于 0");
        }
        if (amount > balance) {
            throw new InsufficientBalanceException(balance, amount);
        }
        balance -= amount;
    }

    public double getBalance() {
        return balance;
    }
}

/**
 * 一个不依赖外部文件的示范资源。
 * AutoCloseable 让它可以出现在 try-with-resources 的圆括号中。
 */
class DemoResource implements AutoCloseable {
    private final String name;
    private boolean closed;

    public DemoResource(String name) {
        this.name = name;
        System.out.println("打开" + name);
    }

    public void use() {
        if (closed) {
            throw new IllegalStateException("资源已经关闭");
        }
        System.out.println("正在使用" + name);
    }

    @Override
    public void close() {
        closed = true;
        System.out.println("自动关闭" + name);
    }
}
